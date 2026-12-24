package com.nexusteam.internal.editor.blockparser;

import java.util.ArrayList;
import java.util.List;

public final class CodeToBlockResultHolder {

    private static List lastBeans = new ArrayList();
    private static List lastVariables = new ArrayList();
    private static String lastCode = "";

    private CodeToBlockResultHolder() {
    }

    public static void setResult(String code, List beans) {
        setResult(code, beans, null);
    }

    public static void setResult(String code, List beans, List variables) {
        lastCode = code != null ? code : "";
        lastBeans = new ArrayList();
        if (beans != null) {
            for (int i = 0; i < beans.size(); i++) lastBeans.add(beans.get(i));
        }
        lastVariables = new ArrayList();
        if (variables != null) {
            for (int i = 0; i < variables.size(); i++) lastVariables.add(variables.get(i));
        }
    }

    public static List consumeBeans() {
        List out = new ArrayList(lastBeans);
        lastBeans = new ArrayList();
        return out;
    }

    public static List consumeVariables() {
        List out = new ArrayList(lastVariables);
        lastVariables = new ArrayList();
        return out;
    }

    public static List peekVariables() {
        return new ArrayList(lastVariables);
    }

    public static String getLastCode() {
        return lastCode;
    }

    public static void clear() {
        lastBeans = new ArrayList();
        lastVariables = new ArrayList();
        lastCode = "";
    }
}
