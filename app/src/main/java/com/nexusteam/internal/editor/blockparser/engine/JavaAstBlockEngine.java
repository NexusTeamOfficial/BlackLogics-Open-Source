package com.nexusteam.internal.editor.blockparser.engine;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.expr.CastExpr;
import com.github.javaparser.ast.expr.CharLiteralExpr;
import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.github.javaparser.ast.expr.EnclosedExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.BreakStmt;
import com.github.javaparser.ast.stmt.ContinueStmt;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.ast.stmt.ThrowStmt;
import com.github.javaparser.ast.stmt.TryStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.nexusteam.internal.editor.blockparser.model.BlockDefinition;
import com.nexusteam.internal.editor.blockparser.model.DetectedVariable;
import com.nexusteam.internal.editor.blockparser.model.ParsedBlock;
import com.nexusteam.internal.editor.blockparser.result.BlockConversionResult;
import com.nexusteam.internal.editor.blockparser.utils.BlockDefinitionRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Strong Java → Block converter.
 * - Strips comments before parse (comments no longer force Source blocks)
 * - int / long / double / float → setVarInt
 * - boolean true/false → setVarBoolean
 * - String → setVarString
 */
public class JavaAstBlockEngine {

    private final JavaParser javaParser;
    private final BlockDefinitionRegistry registry;
    private final MethodCallMatcher matcher;

    public JavaAstBlockEngine() {
        this.javaParser = new JavaParser();
        this.registry = BlockDefinitionRegistry.getInstance();
        this.matcher = new MethodCallMatcher(registry);
    }

    public static class EngineResult {
        public BlockConversionResult conversion;
        public List variables = new ArrayList();
        public List methodNames = new ArrayList();
        public String parseMode;
        public List warnings = new ArrayList();
    }

    public EngineResult convert(String javaCode) {
        EngineResult out = new EngineResult();
        if (javaCode == null || javaCode.trim().length() == 0) {
            out.conversion = BlockConversionResult.empty();
            out.parseMode = "failed";
            return out;
        }

        String cleaned = stripComments(javaCode);
        CompilationUnit cu = tryParse(cleaned, out);
        if (cu == null) {
            // last chance: line-by-line simple assignments without full parse
            List fallback = fallbackLineParse(cleaned);
            if (fallback.size() > 0) {
                out.variables = inferVarsFromBlocks(fallback);
                out.conversion = BlockConversionResult.partial(fallback, "Fallback line parser");
                out.parseMode = "fallback";
                return out;
            }
            out.conversion = BlockConversionResult.failed("JavaParser could not parse the code");
            out.parseMode = "failed";
            return out;
        }

        out.variables = VariableDetector.detect(cu);
        List roots = new ArrayList();

        List methods = cu.findAll(MethodDeclaration.class);
        for (int i = 0; i < methods.size(); i++) {
            MethodDeclaration md = (MethodDeclaration) methods.get(i);
            out.methodNames.add(md.getNameAsString());
            if (!md.getBody().isPresent()) continue;
            BlockStmt body = md.getBody().get();
            roots.addAll(convertStatements(body.getStatements()));
        }

        // If no methods, try statements from types - already wrapped usually
        List flat = flatten(roots);
        // Merge declared vars from assignments into variable list
        mergeAssignmentVars(flat, out.variables);

        int unmatched = 0;
        for (int i = 0; i < flat.size(); i++) {
            ParsedBlock b = (ParsedBlock) flat.get(i);
            if (b.getType() == ParsedBlock.TYPE_SOURCE || b.getType() == ParsedBlock.TYPE_UNKNOWN) {
                unmatched++;
            }
        }
        if (flat.size() == 0) {
            out.conversion = BlockConversionResult.failed("No convertible statements found");
        } else if (unmatched > 0 && unmatched < flat.size()) {
            out.conversion = BlockConversionResult.partial(flat,
                    unmatched + " statement(s) kept as Source blocks");
        } else if (unmatched == flat.size()) {
            out.conversion = BlockConversionResult.partial(flat, "No opcode matches - all Source blocks");
        } else {
            out.conversion = BlockConversionResult.success(flat);
        }
        return out;
    }

    /** Remove // and /* *\/ comments so they never become Source blocks. */
    public static String stripComments(String src) {
        if (src == null) return "";
        StringBuilder out = new StringBuilder(src.length());
        int i = 0;
        int n = src.length();
        while (i < n) {
            char c = src.charAt(i);
            char n1 = (i + 1 < n) ? src.charAt(i + 1) : 0;
            // string literal — keep intact
            if (c == '"') {
                out.append(c);
                i++;
                while (i < n) {
                    char ch = src.charAt(i);
                    out.append(ch);
                    if (ch == '\\' && i + 1 < n) {
                        out.append(src.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    if (ch == '"') {
                        i++;
                        break;
                    }
                    i++;
                }
                continue;
            }
            // char literal
            if (c == '\'') {
                out.append(c);
                i++;
                while (i < n) {
                    char ch = src.charAt(i);
                    out.append(ch);
                    if (ch == '\\' && i + 1 < n) {
                        out.append(src.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    if (ch == '\'') {
                        i++;
                        break;
                    }
                    i++;
                }
                continue;
            }
            // line comment
            if (c == '/' && n1 == '/') {
                i += 2;
                while (i < n && src.charAt(i) != '\n') i++;
                continue;
            }
            // block comment
            if (c == '/' && n1 == '*') {
                i += 2;
                while (i + 1 < n && !(src.charAt(i) == '*' && src.charAt(i + 1) == '/')) i++;
                if (i + 1 < n) i += 2;
                else i = n;
                out.append(' ');
                continue;
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    private CompilationUnit tryParse(String code, EngineResult out) {
        ParseResult r = javaParser.parse(code);
        if (r.isSuccessful() && r.getResult().isPresent()) {
            out.parseMode = "unit";
            return (CompilationUnit) r.getResult().get();
        }
        String wrapped =
                "public class __BL_Snippet__ extends android.app.Activity {\n"
                + "  void __run__() {\n"
                + code
                + "\n  }\n}\n";
        r = javaParser.parse(wrapped);
        if (r.isSuccessful() && r.getResult().isPresent()) {
            out.parseMode = "wrapped";
            return (CompilationUnit) r.getResult().get();
        }
        wrapped = "public class __BL_Snippet__ {\n void __run__() {\n" + code + "\n}\n}\n";
        r = javaParser.parse(wrapped);
        if (r.isSuccessful() && r.getResult().isPresent()) {
            out.parseMode = "wrapped";
            return (CompilationUnit) r.getResult().get();
        }
        out.parseMode = "failed";
        return null;
    }

    private List convertStatements(NodeList stmts) {
        List list = new ArrayList();
        if (stmts == null) return list;
        for (int i = 0; i < stmts.size(); i++) {
            ParsedBlock b = convertStatement((Statement) stmts.get(i));
            if (b != null) list.add(b);
        }
        return list;
    }

    private ParsedBlock convertStatement(Statement st) {
        if (st == null) return null;
        if (st instanceof ExpressionStmt) {
            return convertExpression(((ExpressionStmt) st).getExpression(), st.toString());
        }
        if (st instanceof IfStmt) return convertIf((IfStmt) st);
        if (st instanceof WhileStmt) return convertWhile((WhileStmt) st);
        if (st instanceof ForStmt) return convertFor((ForStmt) st);
        if (st instanceof ForEachStmt) return sourceBlock(st.toString(), "for-each");
        if (st instanceof SwitchStmt) return sourceBlock(st.toString(), "switch");
        if (st instanceof ReturnStmt) return sourceBlock(st.toString(), "return");
        if (st instanceof BreakStmt) return blockOf("break", "Break", ParsedBlock.TYPE_BUILT_IN);
        if (st instanceof ContinueStmt) return sourceBlock(st.toString(), "continue");
        if (st instanceof TryStmt) return sourceBlock(st.toString(), "try");
        if (st instanceof ThrowStmt) return sourceBlock(st.toString(), "throw");
        if (st instanceof BlockStmt) {
            ParsedBlock container = blockOf("source", "Block", ParsedBlock.TYPE_CONTAINER);
            container.setOriginalCode(st.toString());
            List kids = convertStatements(((BlockStmt) st).getStatements());
            for (int i = 0; i < kids.size(); i++) container.addChild((ParsedBlock) kids.get(i));
            return container;
        }
        return sourceBlock(st.toString(), "stmt");
    }

    private ParsedBlock convertIf(IfStmt ifs) {
        ParsedBlock b = blockOf("if", "If", ParsedBlock.TYPE_CONTAINER);
        b.addParameter("condition", ifs.getCondition().toString());
        b.setOriginalCode(ifs.toString());
        if (ifs.getThenStmt() instanceof BlockStmt) {
            List kids = convertStatements(((BlockStmt) ifs.getThenStmt()).getStatements());
            for (int i = 0; i < kids.size(); i++) b.addChild((ParsedBlock) kids.get(i));
        } else {
            ParsedBlock one = convertStatement(ifs.getThenStmt());
            if (one != null) b.addChild(one);
        }
        if (ifs.getElseStmt().isPresent()) {
            ParsedBlock elseB = blockOf("ifElse", "Else", ParsedBlock.TYPE_CONTAINER);
            Statement es = (Statement) ifs.getElseStmt().get();
            if (es instanceof BlockStmt) {
                List kids = convertStatements(((BlockStmt) es).getStatements());
                for (int i = 0; i < kids.size(); i++) elseB.addChild((ParsedBlock) kids.get(i));
            } else {
                ParsedBlock one = convertStatement(es);
                if (one != null) elseB.addChild(one);
            }
            b.addChild(elseB);
        }
        return b;
    }

    private ParsedBlock convertWhile(WhileStmt w) {
        if (w.getCondition() instanceof BooleanLiteralExpr
                && ((BooleanLiteralExpr) w.getCondition()).getValue()) {
            ParsedBlock b = blockOf("forever", "Forever", ParsedBlock.TYPE_CONTAINER);
            if (w.getBody() instanceof BlockStmt) {
                List kids = convertStatements(((BlockStmt) w.getBody()).getStatements());
                for (int i = 0; i < kids.size(); i++) b.addChild((ParsedBlock) kids.get(i));
            }
            return b;
        }
        ParsedBlock b = blockOf("repeat", "While", ParsedBlock.TYPE_CONTAINER);
        b.addParameter("condition", w.getCondition().toString());
        if (w.getBody() instanceof BlockStmt) {
            List kids = convertStatements(((BlockStmt) w.getBody()).getStatements());
            for (int i = 0; i < kids.size(); i++) b.addChild((ParsedBlock) kids.get(i));
        }
        return b;
    }

    private ParsedBlock convertFor(ForStmt f) {
        ParsedBlock b = blockOf("repeat", "Repeat", ParsedBlock.TYPE_CONTAINER);
        b.addParameter("times", f.toString());
        if (f.getBody() instanceof BlockStmt) {
            List kids = convertStatements(((BlockStmt) f.getBody()).getStatements());
            for (int i = 0; i < kids.size(); i++) b.addChild((ParsedBlock) kids.get(i));
        }
        return b;
    }

    private ParsedBlock convertExpression(Expression expr, String raw) {
        if (expr == null) return sourceBlock(raw, "expr");
        if (expr instanceof AssignExpr) return convertAssign((AssignExpr) expr, raw);
        if (expr instanceof VariableDeclarationExpr) {
            VariableDeclarationExpr vde = (VariableDeclarationExpr) expr;
            String typeStr = vde.getElementType().asString();
            List multi = new ArrayList();
            List vars = vde.getVariables();
            for (int i = 0; i < vars.size(); i++) {
                multi.add(convertDeclarator((VariableDeclarator) vars.get(i), typeStr, raw));
            }
            if (multi.size() == 1) return (ParsedBlock) multi.get(0);
            ParsedBlock wrap = blockOf("source", "Declarations", ParsedBlock.TYPE_CONTAINER);
            for (int i = 0; i < multi.size(); i++) wrap.addChild((ParsedBlock) multi.get(i));
            return wrap;
        }
        if (expr instanceof UnaryExpr) {
            UnaryExpr u = (UnaryExpr) expr;
            if (u.getOperator() == UnaryExpr.Operator.PREFIX_INCREMENT
                    || u.getOperator() == UnaryExpr.Operator.POSTFIX_INCREMENT) {
                ParsedBlock b = blockOf("increaseInt", "Increase", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", u.getExpression().toString());
                b.setMatched(true);
                return b;
            }
            if (u.getOperator() == UnaryExpr.Operator.PREFIX_DECREMENT
                    || u.getOperator() == UnaryExpr.Operator.POSTFIX_DECREMENT) {
                ParsedBlock b = blockOf("decreaseInt", "Decrease", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", u.getExpression().toString());
                b.setMatched(true);
                return b;
            }
        }
        if (expr instanceof MethodCallExpr) {
            ParsedBlock matched = matcher.match((MethodCallExpr) expr);
            if (matched != null) return matched;
        }
        return sourceBlock(raw, "expr");
    }

    private ParsedBlock convertAssign(AssignExpr a, String raw) {
        String target = a.getTarget().toString().trim();
        Expression value = unwrap(a.getValue());
        return buildSetVar(target, value, raw, null);
    }

    private ParsedBlock convertDeclarator(VariableDeclarator vd, String type, String raw) {
        String name = vd.getNameAsString();
        if (!vd.getInitializer().isPresent()) {
            // declare without value — still register as var via empty set
            int kind = VariableDetector.classify(type);
            String opcode = opcodeForKind(kind);
            ParsedBlock b = blockOf(opcode, "Declare", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", name);
            b.addParameter("value", defaultForKind(kind));
            b.setMatched(true);
            return b;
        }
        Expression value = unwrap(vd.getInitializer().get());
        return buildSetVar(name, value, raw, type);
    }

    private ParsedBlock buildSetVar(String target, Expression value, String raw, String declaredType) {
        // boolean true / false
        if (value instanceof BooleanLiteralExpr) {
            ParsedBlock b = blockOf("setVarBoolean", "Set Boolean", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", target);
            b.addParameter("value", ((BooleanLiteralExpr) value).getValue() ? "true" : "false");
            b.setMatched(true);
            return b;
        }
        // explicit true/false as NameExpr (rare) or string
        if (value instanceof NameExpr) {
            String n = ((NameExpr) value).getNameAsString();
            if ("true".equals(n) || "false".equals(n)) {
                ParsedBlock b = blockOf("setVarBoolean", "Set Boolean", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", target);
                b.addParameter("value", n);
                b.setMatched(true);
                return b;
            }
        }
        if (value instanceof StringLiteralExpr) {
            ParsedBlock b = blockOf("setVarString", "Set String", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", target);
            b.addParameter("value", ((StringLiteralExpr) value).getValue());
            b.setMatched(true);
            return b;
        }
        if (value instanceof IntegerLiteralExpr || value instanceof LongLiteralExpr
                || value instanceof DoubleLiteralExpr || value instanceof CharLiteralExpr) {
            ParsedBlock b = blockOf("setVarInt", "Set Number", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", target);
            b.addParameter("value", normalizeNumber(value.toString()));
            b.setMatched(true);
            return b;
        }
        // declared type forces opcode
        if (declaredType != null) {
            int kind = VariableDetector.classify(declaredType);
            if (kind == DetectedVariable.KIND_BOOLEAN) {
                ParsedBlock b = blockOf("setVarBoolean", "Set Boolean", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", target);
                b.addParameter("value", boolText(value));
                b.setMatched(true);
                return b;
            }
            if (kind == DetectedVariable.KIND_NUMBER) {
                ParsedBlock b = blockOf("setVarInt", "Set Number", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", target);
                b.addParameter("value", normalizeNumber(value.toString()));
                b.setMatched(true);
                return b;
            }
            if (kind == DetectedVariable.KIND_STRING) {
                ParsedBlock b = blockOf("setVarString", "Set String", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", target);
                b.addParameter("value", stripQuotes(value.toString()));
                b.setMatched(true);
                return b;
            }
        }
        // numeric binary expr: a+1, 2*3
        if (value instanceof BinaryExpr && looksNumeric((BinaryExpr) value)) {
            ParsedBlock b = blockOf("setVarInt", "Set Number", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", target);
            b.addParameter("value", value.toString());
            b.setMatched(true);
            return b;
        }
        // string "true"/"false"
        String vs = value.toString().trim();
        if ("true".equals(vs) || "false".equals(vs)) {
            ParsedBlock b = blockOf("setVarBoolean", "Set Boolean", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", target);
            b.addParameter("value", vs);
            b.setMatched(true);
            return b;
        }
        if (isNumericLiteral(vs)) {
            ParsedBlock b = blockOf("setVarInt", "Set Number", ParsedBlock.TYPE_BUILT_IN);
            b.addParameter("variable", target);
            b.addParameter("value", normalizeNumber(vs));
            b.setMatched(true);
            return b;
        }
        // general assignment
        ParsedBlock b = blockOf("setVarString", "Set", ParsedBlock.TYPE_BUILT_IN);
        b.addParameter("variable", target);
        b.addParameter("value", stripQuotes(vs));
        b.setOriginalCode(raw);
        b.setMatched(true);
        return b;
    }

    private Expression unwrap(Expression e) {
        while (e instanceof EnclosedExpr) {
            e = ((EnclosedExpr) e).getInner();
        }
        if (e instanceof CastExpr) {
            return unwrap(((CastExpr) e).getExpression());
        }
        return e;
    }

    private static String boolText(Expression value) {
        if (value instanceof BooleanLiteralExpr) {
            return ((BooleanLiteralExpr) value).getValue() ? "true" : "false";
        }
        String s = value.toString().trim();
        if ("true".equals(s) || "false".equals(s)) return s;
        return s;
    }

    private static String normalizeNumber(String s) {
        if (s == null) return "0";
        s = s.trim();
        if (s.endsWith("L") || s.endsWith("l") || s.endsWith("F") || s.endsWith("f")
                || s.endsWith("D") || s.endsWith("d")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    private static boolean isNumericLiteral(String s) {
        if (s == null || s.length() == 0) return false;
        try {
            Double.parseDouble(normalizeNumber(s));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean looksNumeric(BinaryExpr b) {
        BinaryExpr.Operator op = b.getOperator();
        return op == BinaryExpr.Operator.PLUS
                || op == BinaryExpr.Operator.MINUS
                || op == BinaryExpr.Operator.MULTIPLY
                || op == BinaryExpr.Operator.DIVIDE
                || op == BinaryExpr.Operator.REMAINDER;
    }

    private static String stripQuotes(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static String opcodeForKind(int kind) {
        if (kind == DetectedVariable.KIND_BOOLEAN) return "setVarBoolean";
        if (kind == DetectedVariable.KIND_NUMBER) return "setVarInt";
        return "setVarString";
    }

    private static String defaultForKind(int kind) {
        if (kind == DetectedVariable.KIND_BOOLEAN) return "false";
        if (kind == DetectedVariable.KIND_NUMBER) return "0";
        return "";
    }

    private ParsedBlock sourceBlock(String code, String tag) {
        // never put pure comments
        String c = stripComments(code).trim();
        if (c.length() == 0) return null;
        ParsedBlock b = blockOf("addSourceDirectly", "Source", ParsedBlock.TYPE_SOURCE);
        b.addParameter("code", c);
        b.setOriginalCode(c);
        b.setDisplayName("Source (" + tag + ")");
        return b;
    }

    private ParsedBlock blockOf(String opcode, String name, int type) {
        ParsedBlock b = new ParsedBlock();
        b.setId(UUID.randomUUID().toString());
        b.setOpcode(opcode);
        b.setDisplayName(name);
        b.setType(type);
        b.setMatched(type != ParsedBlock.TYPE_SOURCE);
        try {
            BlockDefinition def = registry.getByOpcode(opcode);
            if (def != null) {
                if (def.getName() != null) b.setDisplayName(def.getName());
                if (def.isContainer()) b.setType(ParsedBlock.TYPE_CONTAINER);
            }
        } catch (Throwable ignore) {}
        return b;
    }

    private List flatten(List roots) {
        List out = new ArrayList();
        if (roots == null) return out;
        for (int i = 0; i < roots.size(); i++) {
            flattenInto((ParsedBlock) roots.get(i), out);
        }
        return out;
    }

    private void flattenInto(ParsedBlock b, List out) {
        if (b == null) return;
        out.add(b);
        List children = b.getChildren();
        if (children != null) {
            for (int i = 0; i < children.size(); i++) {
                Object o = children.get(i);
                if (o instanceof ParsedBlock) flattenInto((ParsedBlock) o, out);
            }
        }
    }

    private void mergeAssignmentVars(List flat, List variables) {
        HashMap known = new HashMap();
        for (int i = 0; i < variables.size(); i++) {
            DetectedVariable dv = (DetectedVariable) variables.get(i);
            if (dv != null && dv.name != null) known.put(dv.name, dv);
        }
        for (int i = 0; i < flat.size(); i++) {
            ParsedBlock b = (ParsedBlock) flat.get(i);
            String op = b.getOpcode();
            if (op == null) continue;
            if (!op.startsWith("setVar") && !"increaseInt".equals(op) && !"decreaseInt".equals(op)) continue;
            String var = b.getParameter("variable");
            if (var == null || var.length() == 0 || known.containsKey(var)) continue;
            int kind = DetectedVariable.KIND_STRING;
            if ("setVarInt".equals(op) || "increaseInt".equals(op) || "decreaseInt".equals(op)) {
                kind = DetectedVariable.KIND_NUMBER;
            } else if ("setVarBoolean".equals(op)) {
                kind = DetectedVariable.KIND_BOOLEAN;
            }
            DetectedVariable dv = new DetectedVariable(var, kindName(kind), kind, false);
            dv.initializerSnippet = b.getParameter("value");
            variables.add(dv);
            known.put(var, dv);
        }
    }

    private static String kindName(int kind) {
        if (kind == DetectedVariable.KIND_NUMBER) return "int";
        if (kind == DetectedVariable.KIND_BOOLEAN) return "boolean";
        return "String";
    }

    private List inferVarsFromBlocks(List blocks) {
        List vars = new ArrayList();
        mergeAssignmentVars(blocks, vars);
        return vars;
    }

    /** Simple regex line fallback when AST parse fails completely. */
    private List fallbackLineParse(String code) {
        List out = new ArrayList();
        String[] lines = code.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.length() == 0) continue;
            if (line.startsWith("//") || line.startsWith("/*") || line.startsWith("*")) continue;
            // int x = 5;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                    "^(?:(?:final|public|private|protected|static)\\s+)*(int|long|float|double|short|byte|boolean|String)\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*=\\s*(.+?);\\s*$"
            ).matcher(line);
            if (m.find()) {
                String type = m.group(1);
                String name = m.group(2);
                String val = m.group(3).trim();
                int kind = VariableDetector.classify(type);
                ParsedBlock b = blockOf(opcodeForKind(kind), "Set", ParsedBlock.TYPE_BUILT_IN);
                b.addParameter("variable", name);
                if (kind == DetectedVariable.KIND_BOOLEAN) {
                    b.addParameter("value", val.contains("true") ? "true" : (val.contains("false") ? "false" : val));
                } else if (kind == DetectedVariable.KIND_NUMBER) {
                    b.addParameter("value", normalizeNumber(val));
                } else {
                    b.addParameter("value", stripQuotes(val));
                }
                b.setMatched(true);
                out.add(b);
                continue;
            }
            // x = true;  x = 1;  x = "hi";
            m = java.util.regex.Pattern.compile(
                    "^([A-Za-z_][A-Za-z0-9_]*)\\s*=\\s*(.+?);\\s*$"
            ).matcher(line);
            if (m.find()) {
                String name = m.group(1);
                String val = m.group(2).trim();
                ParsedBlock b;
                if ("true".equals(val) || "false".equals(val)) {
                    b = blockOf("setVarBoolean", "Set Boolean", ParsedBlock.TYPE_BUILT_IN);
                    b.addParameter("variable", name);
                    b.addParameter("value", val);
                } else if (isNumericLiteral(val)) {
                    b = blockOf("setVarInt", "Set Number", ParsedBlock.TYPE_BUILT_IN);
                    b.addParameter("variable", name);
                    b.addParameter("value", normalizeNumber(val));
                } else if (val.startsWith("\"") && val.endsWith("\"")) {
                    b = blockOf("setVarString", "Set String", ParsedBlock.TYPE_BUILT_IN);
                    b.addParameter("variable", name);
                    b.addParameter("value", stripQuotes(val));
                } else {
                    b = blockOf("setVarString", "Set", ParsedBlock.TYPE_BUILT_IN);
                    b.addParameter("variable", name);
                    b.addParameter("value", val);
                }
                b.setMatched(true);
                out.add(b);
                continue;
            }
            // Toast...
            if (line.contains("Toast.makeText") && line.contains(".show()")) {
                ParsedBlock b = blockOf("doToast", "Show Message", ParsedBlock.TYPE_BUILT_IN);
                java.util.regex.Matcher tm = java.util.regex.Pattern.compile(
                        "Toast\\.makeText\\s*\\([^,]+,\\s*(.+?),\\s*[^)]+\\)"
                ).matcher(line);
                if (tm.find()) b.addParameter("message", stripQuotes(tm.group(1).trim()));
                else b.addParameter("message", line);
                b.setMatched(true);
                out.add(b);
                continue;
            }
            // leave as source only if real code
            if (line.endsWith(";") || line.contains("(")) {
                ParsedBlock b = sourceBlock(line, "line");
                if (b != null) out.add(b);
            }
        }
        return out;
    }
}
