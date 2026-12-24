package com.nexusteam.internal.beans;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.internal.Streams;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Catch-all for view attributes — <b>defensive version</b>.
 *
 * <p>Sketchware ke view file me koi aisi key aaye jo bean me field nahi hai, to Gson use drop kar
 * deta tha. Ye factory un keys ko {@code extras} map me rakhti hai aur save par wapas top level
 * par likh deti hai (format bilkul same rehta hai).</p>
 *
 * <p>Har jagah try/catch hai: agar kuch bhi fail ho to adapter chup-chaap default behaviour par
 * chala jaata hai — app crash nahi hoti.</p>
 */
public final class BeanExtras {

    /** extras map ka field naam — beans me {@code public HashMap<String,String> extras;} hai. */
    public static final String FIELD = "extras";

    private BeanExtras() {
    }

    public static TypeAdapterFactory factory() {
        return new Factory();
    }

    private static final class Factory implements TypeAdapterFactory {
        @Override
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
            try {
                Class<? super T> raw = type.getRawType();
                // Har wo bean jisme `extras` map field hai (ViewBean, LayoutBean, TextBean,
                // ImageBean aur aage jo bhi add ho) — usme unknown attribute keys preserve hongi.
                // Field na ho to null return, Gson ka default behaviour.
                if (!hasExtrasField(raw)) {
                    return null;
                }
                final TypeAdapter<T> delegate = gson.getDelegateAdapter(this, type);
                if (delegate == null) return null;
                return new TypeAdapter<T>() {
                    @Override
                    public void write(JsonWriter out, T value) throws IOException {
                        if (value == null) {
                            out.nullValue();
                            return;
                        }
                        JsonElement tree = null;
                        try {
                            tree = delegate.toJsonTree(value);
                        } catch (Throwable ignored) {
                        }
                        if (tree == null || !tree.isJsonObject()) {
                            delegate.write(out, value);
                            return;
                        }
                        JsonObject obj = tree.getAsJsonObject();
                        try {
                            obj.remove(FIELD);
                            trimDefaults(obj);
                            Map<String, String> ex = extrasOf(value);
                            if (ex != null) {
                                for (Map.Entry<String, String> e : ex.entrySet()) {
                                    String k = e.getKey();
                                    if (k == null || k.length() == 0 || e.getValue() == null) continue;
                                    if (obj.has(k)) continue;
                                    obj.addProperty(k, e.getValue());
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        Streams.write(obj, out);
                    }

                    @Override
                    public T read(JsonReader in) throws IOException {
                        JsonElement tree;
                        try {
                            tree = JsonParser.parseReader(in);
                        } catch (Throwable t) {
                            return delegate.read(in);
                        }
                        T value = null;
                        try {
                            value = delegate.fromJsonTree(tree);
                        } catch (Throwable t) {
                            android.util.Log.e("BL_BEANS", "read failed: " + tree, t);
                        }
                        if (value == null) return null;
                        try {
                            if (tree != null && tree.isJsonObject()) {
                                int _extra = 0;
                                Map<String, String> ex = extrasOf(value);
                                if (ex != null) {
                                    for (Map.Entry<String, JsonElement> e : tree.getAsJsonObject().entrySet()) {
                                        String k = e.getKey();
                                        if (k == null || k.length() == 0 || FIELD.equals(k)) continue;
                                        if (hasField(value.getClass(), k)) continue;
                                        JsonElement v = e.getValue();
                                        if (v == null || v.isJsonNull()) continue;
                                        ex.put(k, v.isJsonPrimitive() ? v.getAsString() : v.toString());
                                        _extra++;
                                    }
                                }
                                if (_extra > 0) {
                                    android.util.Log.d("BL_BEANS", "extras kept=" + _extra
                                            + " for " + value.getClass().getSimpleName());
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        return value;
                    }
                };
            } catch (Throwable t) {
                // kuch bhi galat ho to Gson ka default adapter hi chalega
                android.util.Log.e("BL_BEANS", "BeanExtras factory failed for " + type, t);
                return null;
            }
        }
    }

    /**
     * File bloat fix: jo fields apni default value par hi hain unhe JSON me mat likho.
     *
     * <p>BlackLogics ke apne extra fields (rating, numStars, videoPath, cardCornerRadius ...) har
     * bean par likhe jaate the — 1751 views wale project me ye 374 KB extra tha (1.9 MB -> 2.27 MB).
     * Load par ye defaults constructor se wapas aa jaate hain, isliye likhna zaroori nahi.</p>
     */
    private static void trimDefaults(JsonObject obj) {
        try {
            if (isJsonEmpty(obj.get("attrs"))) obj.remove("attrs");
            if (isJsonEmpty(obj.get("attr"))) obj.remove("attr");
            if (isNumber(obj.get("rating"), 0)) obj.remove("rating");
            if (isNumber(obj.get("numStars"), 5)) obj.remove("numStars");
            if (isNumber(obj.get("pickerMinValue"), 0)) obj.remove("pickerMinValue");
            if (isNumber(obj.get("pickerMaxValue"), 100)) obj.remove("pickerMaxValue");
            if (isNumber(obj.get("cardCornerRadius"), 4)) obj.remove("cardCornerRadius");
            if (isNumber(obj.get("cardElevation"), 2)) obj.remove("cardElevation");
            if (isNumber(obj.get("sliderValueFrom"), 0)) obj.remove("sliderValueFrom");
            if (isNumber(obj.get("sliderValueTo"), 100)) obj.remove("sliderValueTo");
            if (isNumber(obj.get("sliderValue"), 0)) obj.remove("sliderValue");
            JsonElement vp = obj.get("videoPath");
            if (vp != null && vp.isJsonPrimitive() && "".equals(vp.getAsString())) obj.remove("videoPath");
        } catch (Throwable ignored) {
        }
    }

    private static boolean isJsonEmpty(JsonElement e) {
        if (e == null || e.isJsonNull()) return true;
        if (e.isJsonObject()) return e.getAsJsonObject().size() == 0;
        if (e.isJsonArray()) return e.getAsJsonArray().size() == 0;
        return false;
    }

    private static boolean isNumber(JsonElement e, double expected) {
        try {
            if (e == null || !e.isJsonPrimitive()) return false;
            if (!e.getAsJsonPrimitive().isNumber()) return false;
            return Math.abs(e.getAsDouble() - expected) < 0.0001d;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> extrasOf(Object bean) {
        if (bean == null) return null;
        try {
            Field f = field(bean.getClass(), FIELD);
            if (f == null) return null;
            Object cur = f.get(bean);
            if (cur instanceof Map) return (Map<String, String>) cur;
            Map<String, String> created = new HashMap<String, String>();
            f.set(bean, created);
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean hasField(Class<?> type, String name) {
        return field(type, name) != null;
    }

    /** true jab bean me {@code Map<String,String> extras} field maujood ho. */
    private static boolean hasExtrasField(Class<?> type) {
        try {
            Field f = field(type, FIELD);
            return f != null && Map.class.isAssignableFrom(f.getType());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Field field(Class<?> type, String name) {
        Class<?> c = type;
        while (c != null && c != Object.class) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
