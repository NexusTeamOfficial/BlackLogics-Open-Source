package com.nexusteam.blacklogics.generator.source;

import android.content.Context;
import android.util.Log;
import android.util.Pair;

import com.nexusteam.blacklogics.editor.layout.LayoutLoader;
import com.nexusteam.blacklogics.generator.source.model.ActivityConfig;
import com.nexusteam.blacklogics.generator.source.model.ActivityTypeRegistry;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.ev;
import com.nexusteam.internal.hg;
import com.nexusteam.internal.lw;
import com.nexusteam.internal.ma;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Legacy / fallback path. Uses internal {@link hg} templates for fields + findViewById
 * (same as FragmentCodeBuilder.buildOldStackFragment / hf).
 */
public class JavaCodeBuilder {

	public interface EventBinder {
		void bind(StringBuilder javaCode, String widgetId, String logic);
	}

	private static String currentScId = null;
	private static Context currentContext = null;
	private static final String TAG = "JavaCodeBuilder";

	public static void setCurrentProject(String sc_id, Context context) {
		currentScId = sc_id;
		currentContext = context;
	}

	public static boolean anyActivityHasCustomToolbarChrome(List<String> activityNames) {
		return false;
	}

	public static String generateSystemEventCodePublic(String activityName, String eventName) {
		return "";
	}

	public static void addCustomComponentImports(StringBuilder javaCode, String activityName) {
		for (ViewBean v : viewsOf(lwOrNull(), xmlKey(activityName))) {
			if (v == null) continue;
			try {
				String imp = com.nexusteam.internal.JavaViewType.importOf(v);
				if (imp != null) javaCode.append("import ").append(imp).append(";\n");
			} catch (Throwable t) {
				Log.w(TAG, "widget import", t);
			}
		}
	}

	/** Fields via hg.a(class, id, hg.a.a, ...) — same templates as hf. */
	public static void addFieldsSection(StringBuilder javaCode, String activityName,
			String projectPath, String layoutPath) {
		boolean frag = isFragment(activityName);
		if (frag && !containsField(javaCode, "rootView")) {
			javaCode.append("\n    private View rootView;\n");
		}

		lw data = lwOrNull();
		String javaKey = javaKey(activityName);
		String xmlKey = xmlKey(activityName);

		ArrayList<ViewBean> views = viewsOf(data, xmlKey);
		for (ViewBean v : views) {
			if (v == null || v.id == null || v.id.isEmpty() || "root".equals(v.id)) continue;
			if (v.id.startsWith("_")) continue;
			String cls = classOf(v);
			try {
				String decl = hg.a(cls, v.id, hg.a.a, new String[0]);
				if (decl != null && decl.length() > 0 && !containsField(javaCode, v.id)) {
					javaCode.append("    ").append(decl.trim());
					if (!decl.trim().endsWith(";")) javaCode.append(";");
					javaCode.append("\n");
				}
			} catch (Throwable t) {
				Log.w(TAG, "hg field " + v.id, t);
				if (!containsField(javaCode, v.id)) {
					javaCode.append("    private ").append(shortType(cls)).append(" ").append(v.id).append(";\n");
				}
			}
		}

		if (data != null && javaKey != null) {
			try {
				ArrayList<Pair<Integer, String>> vars = data.e(javaKey);
				if (vars == null) vars = data.e(javaKey + ".java");
				if (vars != null) {
					for (Pair<Integer, String> p : vars) {
						if (p == null || p.second == null) continue;
						String t = ev.b(p.first.intValue());
						String decl = hg.a(t, p.second, hg.a.a, new String[0]);
						if (decl != null && !containsField(javaCode, p.second)) {
							javaCode.append("    ").append(decl.trim());
							if (!decl.trim().endsWith(";")) javaCode.append(";");
							javaCode.append("\n");
						}
					}
				}
			} catch (Throwable t) {
				Log.w(TAG, "hg vars", t);
			}
			try {
				ArrayList<Pair<Integer, String>> lists = data.f(javaKey);
				if (lists == null) lists = data.f(javaKey + ".java");
				if (lists != null) {
					for (Pair<Integer, String> p : lists) {
						if (p == null || p.second == null) continue;
						String t = ev.c(p.first.intValue());
						String decl = hg.a(t, p.second, hg.a.a, new String[0]);
						if (decl != null && !containsField(javaCode, p.second)) {
							javaCode.append("    ").append(decl.trim());
							if (!decl.trim().endsWith(";")) javaCode.append(";");
							javaCode.append("\n");
						}
					}
				}
			} catch (Throwable t) {
				Log.w(TAG, "hg lists", t);
			}
			try {
				ArrayList<ComponentBean> comps = data.k(javaKey);
				if (comps == null) comps = data.k(javaKey + ".java");
				if (comps != null) {
					for (ComponentBean c : comps) {
						if (c == null || c.componentId == null) continue;
						String t = ev.a(c.type);
						String decl = hg.a(t, c.componentId, hg.a.a, c.param1, c.param2, c.param3);
						if (decl != null && !containsField(javaCode, c.componentId)) {
							javaCode.append("    ").append(decl.trim());
							if (!decl.trim().endsWith(";")) javaCode.append(";");
							javaCode.append("\n");
						}
					}
				}
			} catch (Throwable t) {
				Log.w(TAG, "hg components", t);
			}
		}

		if (views.isEmpty()) {
			Map<String, String> widgets = loadWidgetsFallback(activityName, layoutPath);
			for (Map.Entry<String, String> e : widgets.entrySet()) {
				String id = e.getKey();
				if (id == null || id.isEmpty() || "root".equals(id) || id.startsWith("_")) continue;
				if (containsField(javaCode, id)) continue;
				javaCode.append("    private ").append(shortType(e.getValue())).append(" ").append(id).append(";\n");
			}
		}
		javaCode.append("\n");
	}

	public static void addOnCreateMethod(StringBuilder javaCode, String activityName, String layoutName) {
		String res = sanitizeLayout(layoutName);
		javaCode.append("    @Override\n");
		javaCode.append("    protected void onCreate(Bundle savedInstanceState) {\n");
		javaCode.append("        super.onCreate(savedInstanceState);\n");
		javaCode.append("        setContentView(R.layout.").append(res).append(");\n");
		javaCode.append("        initialize(savedInstanceState);\n");
		javaCode.append("        initializeLogic();\n");
		javaCode.append("    }\n\n");
	}

	/** initialize() via hg.a(class, id); Fragment → rootView.findViewById. */
	public static void addInitializeMethod(StringBuilder javaCode, String activityName,
			String projectPath, String layoutPath) {
		boolean frag = isFragment(activityName);
		lw data = lwOrNull();
		String javaKey = javaKey(activityName);
		String xmlKey = xmlKey(activityName);

		javaCode.append("    private void initialize(Bundle savedInstanceState) {\n");

		ArrayList<ViewBean> views = viewsOf(data, xmlKey);
		if (!views.isEmpty()) {
			for (ViewBean v : views) {
				if (v == null || v.id == null || v.id.isEmpty() || "root".equals(v.id)) continue;
				if (v.id.startsWith("_")) continue;
				String cls = classOf(v);
				try {
					String line = hg.a(cls, v.id);
					if (line == null || line.isEmpty()) continue;
					if (frag) {
						line = line.replace(") findViewById(", ") rootView.findViewById(");
					}
					javaCode.append("        ").append(line.trim());
					if (!line.trim().endsWith(";")) javaCode.append(";");
					javaCode.append("\n");
				} catch (Throwable t) {
					String jt = shortType(cls);
					if (frag) {
						javaCode.append("        ").append(v.id).append(" = (").append(jt)
								.append(") rootView.findViewById(R.id.").append(v.id).append(");\n");
					} else {
						javaCode.append("        ").append(v.id).append(" = (").append(jt)
								.append(") findViewById(R.id.").append(v.id).append(");\n");
					}
				}
			}
		} else {
			Map<String, String> widgets = loadWidgetsFallback(activityName, layoutPath);
			for (Map.Entry<String, String> e : widgets.entrySet()) {
				String id = e.getKey();
				if (id == null || id.isEmpty() || "root".equals(id) || id.startsWith("_")) continue;
				String jt = shortType(e.getValue());
				if (frag) {
					javaCode.append("        ").append(id).append(" = (").append(jt)
							.append(") rootView.findViewById(R.id.").append(id).append(");\n");
				} else {
					javaCode.append("        ").append(id).append(" = (").append(jt)
							.append(") findViewById(R.id.").append(id).append(");\n");
				}
			}
		}

		if (data != null && javaKey != null) {
			try {
				ArrayList<ComponentBean> comps = data.k(javaKey);
				if (comps == null) comps = data.k(javaKey + ".java");
				if (comps != null) {
					for (ComponentBean c : comps) {
						if (c == null || c.componentId == null) continue;
						String t = ev.a(c.type);
						try {
							String line = hg.b(t, c.componentId, c.param1, c.param2, c.param3);
							if (line != null && line.length() > 0) {
								if (frag) {
									line = line.replace("(this)", "(requireActivity())")
											.replace("(this,", "(requireActivity(),");
								}
								javaCode.append("        ").append(line.trim());
								if (!line.trim().endsWith(";")) javaCode.append(";");
								javaCode.append("\n");
							}
						} catch (Throwable ignore) {}
					}
				}
			} catch (Throwable t) {
				Log.w(TAG, "hg component init", t);
			}
		}

		javaCode.append("    }\n\n");
	}

	public static void addInitializeLogicMethod(StringBuilder javaCode, String activityName,
			String projectPath) {
		javaCode.append("    private void initializeLogic() {\n");
		javaCode.append("    }\n\n");
	}

	public static void getBlockLogicForLifecycleEvent(StringBuilder javaCode, String activityName,
			String projectPath) {
	}

	public static void addCustomFunctions(StringBuilder javaCode, String activityName,
			String projectPath, String sc_id) {
	}

	public static void addUtilityMethods(StringBuilder javaCode, String projectPath) {
		try {
			String p = com.nexusteam.internal.hf.p();
			if (p != null && p.length() > 0) {
				javaCode.append(p);
				if (!p.endsWith("\n")) javaCode.append("\n");
				return;
			}
		} catch (Throwable ignore) {}
		javaCode.append("    @Deprecated\n");
		javaCode.append("    public void showMessage(String _s) {\n");
		javaCode.append("        android.widget.Toast.makeText(getContext(), _s, android.widget.Toast.LENGTH_SHORT).show();\n");
		javaCode.append("    }\n\n");
	}

	public static void addOnActivityResultMethod(StringBuilder javaCode, String activityName) {
	}

	public static void addMoreBlocksCode(StringBuilder javaCode, String activityName, String sc_id) {
	}

	public static Map<String, String> extractWidgetsFromItemLayout(String layoutPath,
			String itemLayoutName) {
		return new HashMap<String, String>();
	}

	public static void addRecyclerViewAdapter(StringBuilder javaCode, String recyclerViewId,
			String itemLayoutName, String layoutPath) {
	}

	public static String formatJavaCode(String code) {
		return code;
	}

	private static boolean isFragment(String activityName) {
		try {
			ActivityConfig cfg = ActivityTypeRegistry.getInstance().getActivityConfig(activityName);
			if (cfg == null && activityName != null && activityName.endsWith(".java")) {
				cfg = ActivityTypeRegistry.getInstance()
						.getActivityConfig(activityName.substring(0, activityName.length() - 5));
			}
			return cfg != null && cfg.getType() != null && cfg.getType().isFragment();
		} catch (Throwable t) {
			return false;
		}
	}

	private static lw lwOrNull() {
		try {
			if (currentScId != null) return ma.a(currentScId);
		} catch (Throwable t) {
			Log.w(TAG, "ma.a", t);
		}
		return null;
	}

	private static ArrayList<ViewBean> viewsOf(lw data, String xmlKey) {
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		if (data == null || xmlKey == null) return out;
		try {
			ArrayList<ViewBean> v = data.a(xmlKey);
			if (v == null) v = data.a(xmlKey + ".xml");
			if (v == null) {
				String snake = toSnake(xmlKey);
				if (snake != null) v = data.a(snake);
			}
			if (v != null) out.addAll(v);
		} catch (Throwable t) {
			Log.w(TAG, "viewsOf", t);
		}
		return out;
	}

	private static String classOf(ViewBean v) {
		try {
			return com.nexusteam.internal.JavaViewType.simpleName(v);
		} catch (Throwable ignore) {}
		try {
			if (v.getClassInfo() != null) {
				String c = v.getClassInfo().a();
				if (c != null && c.length() > 0) return c;
			}
		} catch (Throwable ignore) {}
		try {
			String n = ViewBean.getViewTypeName(v.type);
			if (n != null && n.length() > 0) return n;
		} catch (Throwable ignore) {}
		if (v.name != null && v.name.length() > 0) return v.name;
		return "View";
	}

	private static String javaKey(String activityName) {
		if (activityName == null) return null;
		return activityName.trim();
	}

	private static String xmlKey(String activityName) {
		if (activityName == null) return "main";
		String n = activityName.trim();
		if (n.endsWith(".java")) n = n.substring(0, n.length() - 5);
		if (n.endsWith("Activity") && n.length() > 8) {
			String snake = toSnake(n.substring(0, n.length() - 8));
			if (snake != null && snake.length() > 0) return snake;
		}
		if (n.endsWith("Fragment") && n.length() > 8) {
			String snake = toSnake(n.substring(0, n.length() - 8));
			if (snake != null && snake.length() > 0) return snake;
		}
		String snake = toSnake(n);
		return snake != null ? snake : n.toLowerCase();
	}

	private static String toSnake(String name) {
		if (name == null || name.isEmpty()) return null;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < name.length(); i++) {
			char c = name.charAt(i);
			if (Character.isUpperCase(c) && i > 0) sb.append('_');
			sb.append(Character.toLowerCase(c));
		}
		return sb.toString();
	}

	private static String sanitizeLayout(String layoutName) {
		if (layoutName == null || layoutName.trim().isEmpty()) return "main";
		String n = layoutName.trim();
		if (n.endsWith(".xml")) n = n.substring(0, n.length() - 4);
		return n;
	}

	private static String shortType(String typeName) {
		if (typeName == null || typeName.isEmpty()) return "View";
		String t = typeName.trim();
		if (t.contains(".")) t = t.substring(t.lastIndexOf('.') + 1);
		return t;
	}

	private static boolean containsField(StringBuilder javaCode, String id) {
		if (id == null) return true;
		String s = javaCode.toString();
		return s.contains(" " + id + ";") || s.contains("\t" + id + ";");
	}

	private static Map<String, String> loadWidgetsFallback(String activityName, String layoutPath) {
		Map<String, String> widgets = null;
		try {
			widgets = LayoutLoader.extractWidgetsFromLayout(activityName, layoutPath);
		} catch (Throwable ignore) {}
		try {
			widgets = ViewBeanLayoutBridge.widgetsOrFallback(widgets, activityName);
		} catch (Throwable ignore) {}
		return widgets != null ? widgets : new LinkedHashMap<String, String>();
	}
}
