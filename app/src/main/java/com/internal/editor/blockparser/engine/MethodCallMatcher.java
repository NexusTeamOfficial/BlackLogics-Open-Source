package com.nexusteam.internal.editor.blockparser.engine;

import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.nexusteam.internal.editor.blockparser.model.ParsedBlock;
import com.nexusteam.internal.editor.blockparser.utils.BlockDefinitionRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Maps MethodCallExpr → Sketchware-style opcodes with argument extraction.
 * Order: exact scope+name maps, then name-only UI helpers, then registry patterns.
 */
public class MethodCallMatcher {

    private final BlockDefinitionRegistry registry;

    public MethodCallMatcher(BlockDefinitionRegistry registry) {
        this.registry = registry;
    }

    public ParsedBlock match(MethodCallExpr call) {
        if (call == null) return null;
        String name = call.getNameAsString();
        String scope = scopeOf(call);
        List<String> args = argStrings(call);

        // Toast.makeText(...).show()
        if ("show".equals(name) && call.getScope().isPresent()) {
            Expression sc = call.getScope().get();
            if (sc instanceof MethodCallExpr) {
                MethodCallExpr inner = (MethodCallExpr) sc;
                if ("makeText".equals(inner.getNameAsString())) {
                    ParsedBlock b = make("doToast", "Show Message");
                    List<String> ia = argStrings(inner);
                    if (ia.size() >= 2) b.addParameter("message", stripQuotes(ia.get(1)));
                    else b.addParameter("message", inner.toString());
                    b.setMatched(true);
                    return b;
                }
            }
        }

        // setText / setHint / setImage...
        if ("setText".equals(name) && scope != null) {
            ParsedBlock b = make("setText", "Set Text");
            b.addParameter("view", scope);
            b.addParameter("text", args.size() > 0 ? stripQuotes(args.get(0)) : "");
            b.setMatched(true);
            return b;
        }
        if ("setHint".equals(name) && scope != null) {
            ParsedBlock b = make("setHint", "Set Hint");
            b.addParameter("view", scope);
            b.addParameter("text", args.size() > 0 ? stripQuotes(args.get(0)) : "");
            b.setMatched(true);
            return b;
        }
        if ("setVisibility".equals(name) && scope != null) {
            ParsedBlock b = make("setVisible", "Set Visibility");
            b.addParameter("view", scope);
            b.addParameter("visibility", args.size() > 0 ? args.get(0) : "VISIBLE");
            b.setMatched(true);
            return b;
        }
        if ("setEnabled".equals(name) && scope != null) {
            ParsedBlock b = make("setEnable", "Set Enable");
            b.addParameter("view", scope);
            b.addParameter("enable", args.size() > 0 ? args.get(0) : "true");
            b.setMatched(true);
            return b;
        }
        if ("setChecked".equals(name) && scope != null) {
            ParsedBlock b = make("setChecked", "Set Checked");
            b.addParameter("view", scope);
            b.addParameter("checked", args.size() > 0 ? args.get(0) : "true");
            b.setMatched(true);
            return b;
        }
        if ("setImageResource".equals(name) && scope != null) {
            ParsedBlock b = make("setImage", "Set Image");
            b.addParameter("view", scope);
            b.addParameter("res", args.size() > 0 ? args.get(0) : "");
            b.setMatched(true);
            return b;
        }
        if ("setBackgroundColor".equals(name) && scope != null) {
            ParsedBlock b = make("setBackgroundColor", "Set BG Color");
            b.addParameter("view", scope);
            b.addParameter("color", args.size() > 0 ? args.get(0) : "");
            b.setMatched(true);
            return b;
        }
        if ("setTextColor".equals(name) && scope != null) {
            ParsedBlock b = make("setTextColor", "Set Text Color");
            b.addParameter("view", scope);
            b.addParameter("color", args.size() > 0 ? args.get(0) : "");
            b.setMatched(true);
            return b;
        }

        // Intent
        if ("startActivity".equals(name)) {
            ParsedBlock b = make("intentSetAction", "Start Activity");
            if (args.size() > 0) b.addParameter("intent", args.get(0));
            b.setMatched(true);
            return b;
        }
        if ("putExtra".equals(name) && scope != null) {
            ParsedBlock b = make("intentPutExtra", "Intent Put Extra");
            b.addParameter("intent", scope);
            if (args.size() > 0) b.addParameter("key", stripQuotes(args.get(0)));
            if (args.size() > 1) b.addParameter("value", stripQuotes(args.get(1)));
            b.setMatched(true);
            return b;
        }
        if ("setAction".equals(name) && scope != null) {
            ParsedBlock b = make("intentSetAction", "Intent Set Action");
            b.addParameter("intent", scope);
            if (args.size() > 0) b.addParameter("action", stripQuotes(args.get(0)));
            b.setMatched(true);
            return b;
        }
        if ("setClass".equals(name) && scope != null) {
            ParsedBlock b = make("intentSetClass", "Intent Set Class");
            b.addParameter("intent", scope);
            if (args.size() > 1) b.addParameter("activity", stripClassSuffix(args.get(1)));
            b.setMatched(true);
            return b;
        }
        if ("finish".equals(name)) {
            ParsedBlock b = make("finishActivity", "Finish Activity");
            b.setMatched(true);
            return b;
        }

        // SharedPreferences style
        if ("putString".equals(name) || "putInt".equals(name) || "putBoolean".equals(name)) {
            ParsedBlock b = make("fileSetData", "File Set Data");
            if (scope != null) b.addParameter("file", scope);
            if (args.size() > 0) b.addParameter("key", stripQuotes(args.get(0)));
            if (args.size() > 1) b.addParameter("value", stripQuotes(args.get(1)));
            b.setMatched(true);
            return b;
        }
        if ("getString".equals(name) || "getInt".equals(name) || "getBoolean".equals(name)) {
            ParsedBlock b = make("fileGetData", "File Get Data");
            if (scope != null) b.addParameter("file", scope);
            if (args.size() > 0) b.addParameter("key", stripQuotes(args.get(0)));
            b.setMatched(true);
            return b;
        }

        // List
        if ("add".equals(name) && scope != null) {
            ParsedBlock b = make("addListItem", "List Add");
            b.addParameter("list", scope);
            if (args.size() > 0) b.addParameter("value", stripQuotes(args.get(0)));
            b.setMatched(true);
            return b;
        }
        if ("clear".equals(name) && scope != null) {
            ParsedBlock b = make("clearList", "List Clear");
            b.addParameter("list", scope);
            b.setMatched(true);
            return b;
        }

        // Map
        if ("put".equals(name) && scope != null && args.size() >= 2) {
            ParsedBlock b = make("mapPut", "Map Put");
            b.addParameter("map", scope);
            b.addParameter("key", stripQuotes(args.get(0)));
            b.addParameter("value", stripQuotes(args.get(1)));
            b.setMatched(true);
            return b;
        }
        if ("get".equals(name) && scope != null && args.size() >= 1) {
            // ambiguous list/map — mark as map get
            ParsedBlock b = make("mapGet", "Map Get");
            b.addParameter("map", scope);
            b.addParameter("key", stripQuotes(args.get(0)));
            b.setMatched(true);
            return b;
        }

        // findViewById — usually field init, still useful
        if ("findViewById".equals(name)) {
            ParsedBlock b = make("source", "findViewById", ParsedBlock.TYPE_SOURCE);
            b.addParameter("code", call.toString());
            b.setOriginalCode(call.toString() + ";");
            return b;
        }

        // Log
        if ("d".equals(name) || "e".equals(name) || "i".equals(name) || "w".equals(name) || "v".equals(name)) {
            if (scope != null && (scope.endsWith("Log") || "Log".equals(scope))) {
                ParsedBlock b = make("doToast", "Log (as toast)");
                if (args.size() >= 2) b.addParameter("message", stripQuotes(args.get(1)));
                else if (args.size() == 1) b.addParameter("message", stripQuotes(args.get(0)));
                b.setMatched(true);
                return b;
            }
        }

        // Generic: scope.name → try registry by name heuristics
        String opcodeGuess = camelToOpcode(name);
        if (registry != null && registry.getByOpcode(opcodeGuess) != null) {
            ParsedBlock b = make(opcodeGuess, name);
            for (int i = 0; i < args.size(); i++) {
                b.addParameter("arg" + i, stripQuotes(args.get(i)));
            }
            if (scope != null) b.addParameter("target", scope);
            b.setMatched(true);
            return b;
        }

        return null;
    }

    private ParsedBlock make(String opcode, String title) {
        return make(opcode, title, ParsedBlock.TYPE_BUILT_IN);
    }

    private ParsedBlock make(String opcode, String title, int type) {
        ParsedBlock b = new ParsedBlock(opcode, type);
        b.setId(UUID.randomUUID().toString());
        b.setDisplayName(title);
        b.setMatched(type != ParsedBlock.TYPE_SOURCE);
        return b;
    }

    private static String scopeOf(MethodCallExpr call) {
        if (!call.getScope().isPresent()) return null;
        Expression sc = call.getScope().get();
        if (sc instanceof NameExpr) return ((NameExpr) sc).getNameAsString();
        if (sc instanceof FieldAccessExpr) return sc.toString();
        return sc.toString();
    }

    private static List<String> argStrings(MethodCallExpr call) {
        List<String> out = new ArrayList<String>();
        for (Expression a : call.getArguments()) out.add(a.toString());
        return out;
    }

    /** "MainActivity.class" -> "MainActivity" (the block stores the plain class name). */
    private static String stripClassSuffix(String s) {
        if (s == null) return "";
        String v = s.trim();
        if (v.endsWith(".class")) v = v.substring(0, v.length() - 6);
        return v;
    }

    private static String stripQuotes(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static String camelToOpcode(String name) {
        if (name == null || name.isEmpty()) return "";
        // setText → setText already; ShowMessage → showMessage
        return name.substring(0, 1).toLowerCase(Locale.US) + name.substring(1);
    }
}
