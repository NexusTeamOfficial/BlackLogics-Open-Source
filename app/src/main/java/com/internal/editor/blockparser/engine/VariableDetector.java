package com.nexusteam.internal.editor.blockparser.engine;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.nexusteam.internal.editor.blockparser.model.DetectedVariable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class VariableDetector {

    private VariableDetector() {}

    public static List detect(CompilationUnit cu) {
        final Map map = new LinkedHashMap();
        if (cu == null) return new ArrayList();

        cu.accept(new VoidVisitorAdapter() {
            public void visit(FieldDeclaration n, Object arg) {
                boolean isFinal = n.isFinal();
                String typeStr = n.getElementType().asString();
                int kind = classify(typeStr);
                List vars = n.getVariables();
                for (int i = 0; i < vars.size(); i++) {
                    VariableDeclarator v = (VariableDeclarator) vars.get(i);
                    String name = v.getNameAsString();
                    if (name == null || name.length() == 0) continue;
                    DetectedVariable dv = new DetectedVariable(name, typeStr, kind, true);
                    dv.isFinal = isFinal;
                    dv.line = lineOf(n);
                    if (v.getInitializer().isPresent()) {
                        dv.initializerSnippet = truncate(v.getInitializer().get().toString(), 80);
                    }
                    map.put(name, dv);
                }
                super.visit(n, arg);
            }

            public void visit(MethodDeclaration n, Object arg) {
                List params = n.getParameters();
                for (int i = 0; i < params.size(); i++) {
                    Parameter p = (Parameter) params.get(i);
                    String name = p.getNameAsString();
                    if (name == null || name.length() == 0) continue;
                    if (!map.containsKey(name)) {
                        String typeStr = p.getType().asString();
                        DetectedVariable dv = new DetectedVariable(name, typeStr, classify(typeStr), false);
                        dv.line = lineOf(p);
                        map.put(name, dv);
                    }
                }
                super.visit(n, arg);
            }

            public void visit(VariableDeclarationExpr n, Object arg) {
                String typeStr = n.getElementType().asString();
                int kind = classify(typeStr);
                List vars = n.getVariables();
                for (int i = 0; i < vars.size(); i++) {
                    VariableDeclarator v = (VariableDeclarator) vars.get(i);
                    String name = v.getNameAsString();
                    if (name == null || name.length() == 0) continue;
                    if (!map.containsKey(name)) {
                        DetectedVariable dv = new DetectedVariable(name, typeStr, kind, false);
                        dv.line = lineOf(n);
                        if (v.getInitializer().isPresent()) {
                            dv.initializerSnippet = truncate(v.getInitializer().get().toString(), 80);
                        }
                        map.put(name, dv);
                    }
                }
                super.visit(n, arg);
            }
        }, null);

        return new ArrayList(map.values());
    }

    private static int lineOf(com.github.javaparser.ast.Node n) {
        try {
            if (n.getBegin().isPresent()) {
                return n.getBegin().get().line;
            }
        } catch (Throwable t) {}
        return -1;
    }

    public static int classify(String type) {
        if (type == null) return DetectedVariable.KIND_OTHER;
        String t = type.trim();
        String simple = t;
        int dot = t.lastIndexOf('.');
        if (dot >= 0) simple = t.substring(dot + 1);
        int lt = simple.indexOf('<');
        if (lt > 0) simple = simple.substring(0, lt);
        simple = simple.trim();
        String low = simple.toLowerCase(Locale.US);

        if ("string".equals(low) || "charsequence".equals(low) || "stringbuilder".equals(low))
            return DetectedVariable.KIND_STRING;
        if ("int".equals(low) || "integer".equals(low) || "long".equals(low) || "float".equals(low)
                || "double".equals(low) || "short".equals(low) || "byte".equals(low)
                || "number".equals(low))
            return DetectedVariable.KIND_NUMBER;
        if ("boolean".equals(low) || "bool".equals(low))
            return DetectedVariable.KIND_BOOLEAN;
        if ("hashmap".equals(low) || "map".equals(low) || "linkedhashmap".equals(low))
            return DetectedVariable.KIND_MAP;
        if ("arraylist".equals(low) || "list".equals(low) || "linkedlist".equals(low))
            return DetectedVariable.KIND_LIST;
        if (simple.endsWith("View") || simple.endsWith("Layout") || simple.endsWith("Button")
                || simple.endsWith("TextView") || simple.endsWith("ImageView")
                || simple.endsWith("EditText") || simple.endsWith("RecyclerView")
                || simple.endsWith("ListView") || simple.endsWith("ScrollView")
                || simple.endsWith("Toolbar") || simple.endsWith("WebView"))
            return DetectedVariable.KIND_VIEW;
        if (simple.indexOf("Firebase") >= 0 || simple.indexOf("Auth") >= 0
                || simple.indexOf("RequestNetwork") >= 0 || simple.indexOf("Bluetooth") >= 0
                || simple.indexOf("Timer") >= 0 || simple.indexOf("MediaPlayer") >= 0
                || simple.indexOf("Intent") >= 0 || simple.indexOf("SharedPreferences") >= 0
                || simple.indexOf("Calendar") >= 0 || simple.indexOf("Dialog") >= 0)
            return DetectedVariable.KIND_COMPONENT;
        return DetectedVariable.KIND_OTHER;
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        s = s.replace('\n', ' ').trim();
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
