package com.nexusteam.internal;

import java.util.Map;

public class kr {

    public static Object a(Map<String, Object> map, String key, Object defaultValue) {
        if (map == null) {
            return defaultValue;
        }
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    public static int a(Map<String, Object> map, String key, int defaultValue) {
        Object value = a(map, key, (Object) Integer.valueOf(defaultValue));

        if (value instanceof Integer) {
            return ((Integer) a(map, key, (Object) Integer.valueOf(defaultValue))).intValue();
        }

        if (value instanceof Double) {
            return ((Double) a(map, key, (Object) Integer.valueOf(defaultValue))).intValue();
        }

        return defaultValue;
    }

    public static int a(Map<String, Object> map, String key) {
        return a(map, key, -1);
    }

    public static boolean a(Map<String, Object> map, String key, boolean defaultValue) {
        return ((Boolean) a(map, key, (Object) Boolean.valueOf(defaultValue))).booleanValue();
    }

    public static boolean b(Map<String, Object> map, String key) {
        return ((Boolean) a(map, key, (Object) false)).booleanValue();
    }

    public static String c(Map<String, Object> map, String key) {
        return (String) a(map, key, (Object) "");
    }
}