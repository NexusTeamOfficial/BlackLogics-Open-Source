package com.nexusteam.internal.editor.blockparser.model;

public class DetectedVariable {
    public static final int KIND_STRING = 1;
    public static final int KIND_NUMBER = 2;
    public static final int KIND_BOOLEAN = 3;
    public static final int KIND_MAP = 4;
    public static final int KIND_LIST = 5;
    public static final int KIND_VIEW = 6;
    public static final int KIND_COMPONENT = 7;
    public static final int KIND_OTHER = 0;

    public String name;
    public String javaType;
    public int kind;
    public boolean isField;
    public boolean isFinal;
    public String initializerSnippet;
    public int line;

    public DetectedVariable(String name, String javaType, int kind, boolean isField) {
        this.name = name;
        this.javaType = javaType != null ? javaType : "Object";
        this.kind = kind;
        this.isField = isField;
        this.line = -1;
    }

    public String sketchwareType() {
        switch (kind) {
            case KIND_STRING: return "string";
            case KIND_NUMBER: return "number";
            case KIND_BOOLEAN: return "boolean";
            case KIND_MAP: return "map";
            case KIND_LIST: return "list";
            case KIND_VIEW: return "view";
            default: return "string";
        }
    }

    public String toString() {
        return (isField ? "field " : "local ") + javaType + " " + name;
    }
}
