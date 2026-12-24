package com.nexusteam.blacklogics.generator.source;

import com.nexusteam.blacklogics.generator.source.model.ActivityConfig;
import com.nexusteam.blacklogics.generator.source.model.ActivityType;
import com.nexusteam.blacklogics.generator.source.model.ActivityTypeRegistry;
import com.nexusteam.blacklogics.generator.source.model.DialogConfig;
import com.nexusteam.blacklogics.editor.layout.LayoutLoader;

import android.util.Pair;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.ev;
import com.nexusteam.internal.es;
import com.nexusteam.internal.hb;
import com.nexusteam.internal.hd;
import com.nexusteam.internal.hf;
import com.nexusteam.internal.hg;
import com.nexusteam.internal.lw;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Production Fragment / DialogFragment / BottomSheetDialogFragment code generation.
 *
 * NO STUBS. Reuses real logic already in JavaCodeBuilder
 * (addFieldsSection, addInitializeMethod, addWidgetEventBindings, chrome, adapters)
 * and only emits the Fragment-specific lifecycle shell + dialog overrides.
 *
 * Call order from SourceCodeGenerator when activityType.isFragment():
 *   1. addFragmentImports
 *   2. JavaCodeBuilder.addFieldsSection          (already emits rootView for fragments)
 *   3. addOnCreateViewAndOnViewCreated          (this class)
 *   4. JavaCodeBuilder.addInitializeMethod      (already uses rootView.findViewById)
 *   5. JavaCodeBuilder.addInitializeLogicMethod
 *   6. addFragmentLifecycleOverrides            (this class)
 *   7. addFragmentDialogOverrides               (this class – dialog types only)
 *   8. JavaCodeBuilder.addCustomFunctions / addMoreBlocksCode / addUtilityMethods
 */
public final class FragmentCodeBuilder {

	private FragmentCodeBuilder() {}

	// =====================================================================
	// Imports
	// =====================================================================

	public static void addFragmentImports(StringBuilder javaCode, ActivityType type) {
		if (type == null || !type.isFragment()) return;

		appendIfMissing(javaCode, "import android.os.Bundle;\n");
		appendIfMissing(javaCode, "import android.view.LayoutInflater;\n");
		appendIfMissing(javaCode, "import android.view.View;\n");
		appendIfMissing(javaCode, "import android.view.ViewGroup;\n");
		appendIfMissing(javaCode, "import android.content.Context;\n");
		appendIfMissing(javaCode, "import androidx.annotation.NonNull;\n");
		appendIfMissing(javaCode, "import androidx.annotation.Nullable;\n");
		appendIfMissing(javaCode, "import androidx.fragment.app.Fragment;\n");

		if (type.isDialogFragment()) {
			appendIfMissing(javaCode, "import android.app.Dialog;\n");
			appendIfMissing(javaCode, "import android.view.Window;\n");
			appendIfMissing(javaCode, "import android.view.WindowManager;\n");
			appendIfMissing(javaCode, "import androidx.appcompat.app.AlertDialog;\n");

			if (type == ActivityType.BOTTOM_SHEET_DIALOG_FRAGMENT) {
				appendIfMissing(javaCode,
					"import com.google.android.material.bottomsheet.BottomSheetDialog;\n");
				appendIfMissing(javaCode,
					"import com.google.android.material.bottomsheet.BottomSheetDialogFragment;\n");
			} else if (type == ActivityType.APP_COMPAT_DIALOG_FRAGMENT) {
				appendIfMissing(javaCode,
					"import androidx.appcompat.app.AppCompatDialogFragment;\n");
			} else {
				appendIfMissing(javaCode,
					"import androidx.fragment.app.DialogFragment;\n");
			}
		}
		if (type == ActivityType.LIST_FRAGMENT) {
			appendIfMissing(javaCode, "import androidx.fragment.app.ListFragment;\n");
		}
		if (type == ActivityType.PREFERENCE_FRAGMENT) {
			appendIfMissing(javaCode,
				"import androidx.preference.PreferenceFragmentCompat;\n");
		}
	}

	private static void appendIfMissing(StringBuilder sb, String line) {
		if (!sb.toString().contains(line.trim())) {
			sb.append(line);
		}
	}

	// =====================================================================
	// onCreateView + onViewCreated
	// =====================================================================

	/**
	 * Emits onCreateView + onViewCreated.
	 * Skips onCreateView for ListFragment / PreferenceFragmentCompat.
	 * initialize() is still emitted by JavaCodeBuilder.addInitializeMethod
	 * which already uses rootView.findViewById when isFragment==true.
	 */
	public static void addOnCreateViewAndOnViewCreated(StringBuilder javaCode,
			String activityName, String layoutName, ActivityType type) {

		String resName = sanitizeLayoutName(layoutName);

		if (type == ActivityType.LIST_FRAGMENT
				|| type == ActivityType.PREFERENCE_FRAGMENT) {
			javaCode.append("    // ListFragment / PreferenceFragmentCompat manage their own view.\n");
			javaCode.append("    // onCreateView is intentionally not overridden.\n\n");

			javaCode.append("    @Override\n");
			javaCode.append("    public void onViewCreated(@NonNull View view,\n");
			javaCode.append("                              @Nullable Bundle savedInstanceState) {\n");
			javaCode.append("        super.onViewCreated(view, savedInstanceState);\n");
			javaCode.append("        rootView = view;\n");
			javaCode.append("        initialize(savedInstanceState);\n");
			javaCode.append("        initializeLogic();\n");
			javaCode.append("    }\n\n");
			return;
		}

		javaCode.append("    @Override\n");
		javaCode.append("    public View onCreateView(@NonNull LayoutInflater inflater,\n");
		javaCode.append("                             @Nullable ViewGroup container,\n");
		javaCode.append("                             @Nullable Bundle savedInstanceState) {\n");
		javaCode.append("        rootView = inflater.inflate(R.layout.")
				.append(resName).append(", container, false);\n");
		javaCode.append("        return rootView;\n");
		javaCode.append("    }\n\n");

		javaCode.append("    @Override\n");
		javaCode.append("    public void onViewCreated(@NonNull View view,\n");
		javaCode.append("                              @Nullable Bundle savedInstanceState) {\n");
		javaCode.append("        super.onViewCreated(view, savedInstanceState);\n");
		javaCode.append("        initialize(savedInstanceState);\n");
		javaCode.append("        initializeLogic();\n");
		javaCode.append("    }\n\n");
	}

	private static String sanitizeLayoutName(String layoutName) {
		if (layoutName == null || layoutName.trim().isEmpty()) return "fragment_main";
		String n = layoutName.trim();
		if (n.endsWith(".xml")) n = n.substring(0, n.length() - 4);
		return n;
	}

	// =====================================================================
	// Fragment lifecycle (correct signatures + onDestroyView nulling)
	// =====================================================================

	public static void addFragmentLifecycleOverrides(StringBuilder javaCode,
			String activityName, String projectPath, String layoutPath,
			ActivityType type) {

		emitIfHasLogic(javaCode, activityName, "onAttach",
			"    @Override\n" +
			"    public void onAttach(@NonNull Context context) {\n" +
			"        super.onAttach(context);\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onCreate",
			"    @Override\n" +
			"    public void onCreate(@Nullable Bundle savedInstanceState) {\n" +
			"        super.onCreate(savedInstanceState);\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onStart",
			"    @Override\n" +
			"    public void onStart() {\n" +
			"        super.onStart();\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onResume",
			"    @Override\n" +
			"    public void onResume() {\n" +
			"        super.onResume();\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onPause",
			"    @Override\n" +
			"    public void onPause() {\n" +
			"        super.onPause();\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onStop",
			"    @Override\n" +
			"    public void onStop() {\n" +
			"        super.onStop();\n",
			"    }\n\n");

		// onDestroyView – ALWAYS emit (null fields even with no user logic)
		{
			String body = safeSystemEvent(activityName, "onDestroyView");
			javaCode.append("    @Override\n");
			javaCode.append("    public void onDestroyView() {\n");
			javaCode.append("        super.onDestroyView();\n");
			if (body != null && !body.trim().isEmpty()) {
				javaCode.append("        ").append(body.replace("\n", "\n        ")).append("\n");
			}
			Map<String, String> widgets = LayoutLoader.extractWidgetsFromLayout(activityName, layoutPath);
widgets = ViewBeanLayoutBridge.widgetsOrFallback(widgets, activityName);
			if (widgets != null) {
				for (String id : widgets.keySet()) {
					if (id != null && !id.isEmpty()) {
						javaCode.append("        ").append(id).append(" = null;\n");
					}
				}
			}
			javaCode.append("        rootView = null;\n");
			javaCode.append("    }\n\n");
		}

		emitIfHasLogic(javaCode, activityName, "onDestroy",
			"    @Override\n" +
			"    public void onDestroy() {\n" +
			"        super.onDestroy();\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onDetach",
			"    @Override\n" +
			"    public void onDetach() {\n" +
			"        super.onDetach();\n",
			"    }\n\n");

		emitIfHasLogic(javaCode, activityName, "onSaveInstanceState",
			"    @Override\n" +
			"    public void onSaveInstanceState(@NonNull Bundle outState) {\n" +
			"        super.onSaveInstanceState(outState);\n",
			"    }\n\n");

		{
			String body = safeSystemEvent(activityName, "onActivityResult");
			if (body != null && !body.trim().isEmpty()) {
				javaCode.append("    @Override\n");
				javaCode.append("    @SuppressWarnings(\"deprecation\")\n");
				javaCode.append("    public void onActivityResult(int requestCode, int resultCode, @Nullable android.content.Intent data) {\n");
				javaCode.append("        super.onActivityResult(requestCode, resultCode, data);\n");
				javaCode.append("        ").append(body.replace("\n", "\n        ")).append("\n");
				javaCode.append("    }\n\n");
			}
		}

		{
			String body = safeSystemEvent(activityName, "onRequestPermissionsResult");
			if (body != null && !body.trim().isEmpty()) {
				javaCode.append("    @Override\n");
				javaCode.append("    public void onRequestPermissionsResult(int requestCode,\n");
				javaCode.append("            @NonNull String[] permissions, @NonNull int[] grantResults) {\n");
				javaCode.append("        super.onRequestPermissionsResult(requestCode, permissions, grantResults);\n");
				javaCode.append("        ").append(body.replace("\n", "\n        ")).append("\n");
				javaCode.append("    }\n\n");
			}
		}
	}

	private static void emitIfHasLogic(StringBuilder javaCode, String activityName,
			String event, String header, String footer) {
		String body = safeSystemEvent(activityName, event);
		if (body == null || body.trim().isEmpty()) return;
		javaCode.append(header);
		javaCode.append("        ").append(body.replace("\n", "\n        ")).append("\n");
		javaCode.append(footer);
	}

	/**
	 * Uses the package-visible helper added by JavaCodeBuilder_PATCHES.
	 * Falls back to reflection so generation never crashes.
	 */
	private static String safeSystemEvent(String activityName, String eventName) {
		try {
			return JavaCodeBuilder.generateSystemEventCodePublic(activityName, eventName);
		} catch (Throwable t1) {
			try {
				java.lang.reflect.Method m = JavaCodeBuilder.class.getDeclaredMethod(
						"generateSystemEventCode", String.class, String.class);
				m.setAccessible(true);
				Object r = m.invoke(null, activityName, eventName);
				return r != null ? (String) r : "";
			} catch (Throwable t2) {
				return "";
			}
		}
	}

	// =====================================================================
	// Dialog / BottomSheet overrides
	// =====================================================================

	public static void addFragmentDialogOverrides(StringBuilder javaCode,
			String activityName, ActivityType type) {
		addFragmentDialogOverrides(javaCode, activityName, type, false);
	}

	/**
	 * @param material true -> MaterialAlertDialogBuilder (AndroidX/Material path used by the
	 *                 old-stack generator); false -> AlertDialog.Builder (unchanged legacy output).
	 */
	public static void addFragmentDialogOverrides(StringBuilder javaCode,
			String activityName, ActivityType type, boolean material) {
		if (type == null || !type.isDialogFragment()) return;
		final String builderType = material ? "MaterialAlertDialogBuilder" : "AlertDialog.Builder";

		ActivityConfig config = ActivityTypeRegistry.getInstance().getActivityConfig(activityName);
		DialogConfig dc = (config != null) ? config.getDialogConfig() : null;

		if (dc != null && dc.getTitle() != null && !dc.getTitle().isEmpty()) {
			javaCode.append("    @NonNull\n");
			javaCode.append("    @Override\n");
			javaCode.append("    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {\n");
			javaCode.append("        ").append(builderType).append(" builder = new ").append(builderType).append("(requireContext()");
			if (dc.getThemeResId() != 0) {
				javaCode.append(", ").append(dc.getThemeResId());
			}
			javaCode.append(");\n");
			javaCode.append("        builder.setTitle(\"")
					.append(escapeJava(dc.getTitle())).append("\");\n");
			javaCode.append("        builder.setCancelable(").append(dc.isCancelable()).append(");\n");
			javaCode.append("        // Custom layout still comes from onCreateView\n");
			javaCode.append("        return builder.create();\n");
			javaCode.append("    }\n\n");
		}

		if (dc != null && (dc.getWidthRatio() != null || dc.getHeightRatio() != null || dc.isFullScreen())) {
			javaCode.append("    @Override\n");
			javaCode.append("    public void onStart() {\n");
			javaCode.append("        super.onStart();\n");
			javaCode.append("        Dialog dialog = getDialog();\n");
			javaCode.append("        if (dialog != null && dialog.getWindow() != null) {\n");
			javaCode.append("            Window window = dialog.getWindow();\n");
			if (dc.isFullScreen()) {
				javaCode.append("            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,\n");
				javaCode.append("                    ViewGroup.LayoutParams.MATCH_PARENT);\n");
			} else {
				javaCode.append("            int width = ViewGroup.LayoutParams.MATCH_PARENT;\n");
				javaCode.append("            int height = ViewGroup.LayoutParams.WRAP_CONTENT;\n");
				if (dc.getWidthRatio() != null) {
					javaCode.append("            width = (int) (requireContext().getResources()\n");
					javaCode.append("                    .getDisplayMetrics().widthPixels * ")
							.append(dc.getWidthRatio()).append("f);\n");
				}
				if (dc.getHeightRatio() != null) {
					javaCode.append("            height = (int) (requireContext().getResources()\n");
					javaCode.append("                    .getDisplayMetrics().heightPixels * ")
							.append(dc.getHeightRatio()).append("f);\n");
				}
				javaCode.append("            window.setLayout(width, height);\n");
			}
			javaCode.append("        }\n");
			javaCode.append("    }\n\n");
		}

		javaCode.append("    public void _dismissDialog() {\n");
		javaCode.append("        if (isAdded()) {\n");
		javaCode.append("            dismissAllowingStateLoss();\n");
		javaCode.append("        }\n");
		javaCode.append("    }\n\n");
	}

	private static String escapeJava(String s) {
		if (s == null) return "";
		return s.replace("\\", "\\\\").replace("\"", "\\\"");
	}

	// =====================================================================
	// OLD-STACK PATH (hd + hb + hg): used by SourceCodeGenerator.generateFragmentJavaCode
	//
	// Fragments are NOT generated by hf (hf is Activity-only). This method reuses the
	// old event/block system:  events = lw.j(javaName) (consumed inside hd),
	// blocks = lw.l(javaName) (consumed by hb), event wrappers = hd, templates = hg.
	// Returns null when the old stack cannot be used (caller falls back to
	// JavaCodeBuilder): AndroidX off, no ProjectFileBean, no lw, or no java name.
	// The caller must still run BlCommandProcessor.apply(...) on the result.
	// =====================================================================

	private static final String RN = "\r\n";
	private static final Pattern METHOD_HEADER = Pattern.compile(
			"(?:@Override\\s*)?(public|protected|private)\\s+(?:static\\s+)?[\\w<>\\[\\],.? ]+?\\s+(\\w+)\\s*\\([^)]*\\)\\s*\\{");

	public static String buildOldStackFragment(String packageName, String fragmentName,
			String layoutName, ActivityType type, es settings, ProjectFileBean bean, lw blocks) {
		if (type == null || !type.isFragment() || settings == null || !settings.k
				|| bean == null || blocks == null) {
			return null;
		}
		final String xml = bean.getXmlName();
		final String java = bean.getJavaName();
		if (java == null || java.isEmpty() || xml == null || xml.isEmpty()) {
			return null;
		}

		LinkedHashSet<String> imports = new LinkedHashSet<String>();
		String[] base = {"android.app.*", "android.os.*", "android.view.*", "android.view.View.*",
				"android.widget.*", "android.content.*", "android.graphics.*", "android.media.*",
				"android.net.*", "android.text.*", "android.util.*", "android.webkit.*",
				"android.animation.*", "android.view.animation.*", "java.util.*", "java.text.*"};
		for (String b : base) imports.add(b);
		StringBuilder tmp = new StringBuilder();
		addFragmentImports(tmp, type);
		for (String line : tmp.toString().split("\n")) {
			line = line.trim();
			if (line.startsWith("import ") && line.endsWith(";")) {
				imports.add(line.substring(7, line.length() - 1));
			}
		}
		imports.add("androidx.fragment.app.FragmentActivity");
		if (type.isDialogFragment()) {
			imports.add("com.google.android.material.dialog.MaterialAlertDialogBuilder");
		}

		ArrayList<String> utilityClasses = new ArrayList<String>();
		ArrayList<String> fields = new ArrayList<String>();
		ArrayList<String> inits = new ArrayList<String>();
		ArrayList<String> classes = new ArrayList<String>();
		ArrayList<String> wiring = new ArrayList<String>();
		ArrayList<String> destroyNulls = new ArrayList<String>();

		// --- views -------------------------------------------------------
		ArrayList<ViewBean> views = blocks.a(xml);
		for (ViewBean v : views) {
			String cls = com.nexusteam.internal.JavaViewType.simpleName(v);
			addImports(imports, settings, ev.d(cls));
			addImport(imports, settings, com.nexusteam.internal.JavaViewType.importOf(v));
			fields.add(hg.a(cls, v.id, hg.a.a, new String[0]));
			inits.add(hg.a(cls, v.id).replace("findViewById(", "rootView.findViewById("));
			destroyNulls.add(v.id + " = null;");
		}

		// --- variables / lists (lw.e / lw.f) -----------------------------
		ArrayList<Pair<Integer, String>> vars = blocks.e(java);
		for (Pair<Integer, String> p : vars) {
			String t = ev.b(p.first.intValue());
			addImports(imports, settings, ev.d(t));
			fields.add(hg.a(t, p.second, hg.a.a, new String[0]));
		}
		ArrayList<Pair<Integer, String>> lists = blocks.f(java);
		for (Pair<Integer, String> p : lists) {
			String t = ev.c(p.first.intValue());
			addImports(imports, settings, ev.d(t));
			fields.add(hg.a(t, p.second, hg.a.a, new String[0]));
		}

		// --- components ---------------------------------------------------
		ArrayList<ComponentBean> comps = blocks.k(java);
		boolean timer = false, fdb = false, fst = false;
		int reqCode = 100;
		ArrayList<String> reqCodes = new ArrayList<String>();
		for (ComponentBean c : comps) {
			if (c == null || c.componentId == null) continue;
			String t = ev.a(c.type);
			addImports(imports, settings, ev.d(t));
			if ("FragmentAdapter".equals(t)) {
				// field type = generated inner adapter class
				fields.add("private " + hg.b(c.componentId) + " " + c.componentId + ";");
				// Fragment host: ViewPager2 uses Fragment ctor, ViewPager uses child FM
				boolean vp2 = isViewPager2Adapter(blocks, java, c.componentId);
				if (vp2) {
					imports.add("androidx.viewpager2.adapter.FragmentStateAdapter");
					imports.add("androidx.fragment.app.FragmentActivity");
					inits.add(c.componentId + " = new " + hg.b(c.componentId) + "(this);");
				} else {
					imports.add("androidx.fragment.app.FragmentStatePagerAdapter");
					imports.add("androidx.fragment.app.FragmentManager");
					inits.add(c.componentId + " = new " + hg.b(c.componentId) + "(getChildFragmentManager());");
				}
			} else {
				fields.add(hg.a(t, c.componentId, hg.a.a, c.param1, c.param2, c.param3));
				inits.add(thisToActivity(hg.b(t, c.componentId, c.param1, c.param2, c.param3)));
			}
			if (c.type == 5) timer = true;
			if (c.type == 6) fdb = true;
			if (c.type == 14) fst = true;
			if (c.type == 15 || c.type == 16) {
				reqCode++;
				reqCodes.add(hg.a(c.componentId, reqCode));
			}
		}
		if (timer) utilityClasses.add(hg.a("Timer"));
		if (fdb) utilityClasses.add(hg.a("FirebaseDB"));
		if (fst) utilityClasses.add(hg.a("FirebaseStorage"));

		// --- list-type widgets: adapters + wiring ------------------------
		for (ViewBean v : blocks.b(xml)) { // ListView + custom item layout (existing hg helper)
			String key = v.id + EventBean.SEPARATOR + "onBindCustomView";
			classes.add(hg.a(v.id, v.customView, blocks.a(ProjectFileBean.getXmlName(v.customView)),
					new hb(fragmentName, settings, key, blocks.l(java, key)).a()));
			fields.add("private ArrayList<HashMap<String, Object>> _" + v.id + "_data = new ArrayList<>();");
			wiring.add(v.id + ".setAdapter(new " + hg.b(v.id) + "(_" + v.id + "_data));");
		}
		for (ViewBean v : views) {
			String item = v.customView == null ? "" : v.customView.trim();
			boolean hasItem = item.length() > 0 && !item.equals("none");
			String cls = hg.b(v.id);
			String data = "_" + v.id + "_data";
			String key = v.id + EventBean.SEPARATOR + "onBindCustomView";
			switch (v.type) {
				case 25: // GridView -> BaseAdapter via the existing hg helper
					if (hasItem) {
						classes.add(hg.a(v.id, item, blocks.a(ProjectFileBean.getXmlName(item)),
								new hb(fragmentName, settings, key, blocks.l(java, key)).a()));
						fields.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
						wiring.add(v.id + ".setAdapter(new " + cls + "(" + data + "));");
					}
					break;
				case 39: // RecyclerView
					imports.add("androidx.recyclerview.widget.RecyclerView");
					imports.add("androidx.recyclerview.widget.LinearLayoutManager");
					wiring.add(v.id + ".setLayoutManager(new LinearLayoutManager(requireContext()));");
					if (hasItem) {
						classes.add(hg.k(v.id, item, blocks.a(ProjectFileBean.getXmlName(item)),
								new hb(fragmentName, settings, key, blocks.l(java, key)).a()));
						fields.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
						wiring.add(v.id + ".setAdapter(new " + cls + "(" + data + "));");
					}
					break;
				case 40: { // ViewPager: no default adapter wiring (user sets from Logic)
					imports.add("androidx.fragment.app.FragmentManager");
					imports.add("androidx.fragment.app.FragmentStatePagerAdapter");
					if (hasItem) {
						classes.add(hg.l(v.id));
					}
					break;
				}
				case 41: { // ViewPager2: no default adapter wiring (user sets from Logic)
					imports.add("androidx.viewpager2.adapter.FragmentStateAdapter");
					// Only emit adapter class when fragment list is configured on the widget.
					if (hasItem) {
						classes.add(hg.m(v.id).replace("(@NonNull FragmentActivity _fa)", "(@NonNull Fragment _fa)"));
					}
					break;
				}
				case 54: // ExpandableListView
					if (hasItem) {
						String g = item, ch = item;
						int comma = item.indexOf(',');
						if (comma > 0) {
							g = item.substring(0, comma).trim();
							ch = item.substring(comma + 1).trim();
						}
						String gKey = blocks.l(java, v.id + EventBean.SEPARATOR + "onBindGroupView").size() > 0
								? v.id + EventBean.SEPARATOR + "onBindGroupView" : key;
						String cKey = v.id + EventBean.SEPARATOR + "onBindChildView";
						classes.add(hg.n(v.id,
								g, blocks.a(ProjectFileBean.getXmlName(g)),
								new hb(fragmentName, settings, gKey, blocks.l(java, gKey)).a(),
								ch, blocks.a(ProjectFileBean.getXmlName(ch)),
								new hb(fragmentName, settings, cKey, blocks.l(java, cKey)).a()));
						fields.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
						fields.add("private ArrayList<ArrayList<HashMap<String, Object>>> " + data + "_children = new ArrayList<>();");
						wiring.add(v.id + ".setAdapter(new " + cls + "(" + data + ", " + data + "_children));");
					}
					break;
				default:
					break;
			}
		}

		// --- events (hd) + more blocks (hg.d / hb) -------------------------
		hd events = new hd(settings, bean, blocks);
		addImports(imports, settings, events.a());
		String viewEvents = events.e();
		String compEvents = events.f();
		String compEvents2 = events.g();
		String resultCases = events.b();
		String activityMethods = adaptActivityMethods(events.c());

		ArrayList<String> moreBlocks = new ArrayList<String>();
		for (Pair<String, String> mb : blocks.h(java)) {
			String key = mb.first + EventBean.SEPARATOR + "moreBlock";
			moreBlocks.add(hg.d(mb.first, mb.second, new hb(fragmentName, settings, key, blocks.l(java, key)).a()));
		}
		String initLogic = new hb(fragmentName, settings, "onCreate_initializeLogic",
				blocks.l(java, "onCreate_initializeLogic")).a();

		// --- FragmentAdapter component inner classes (with getItem/getCount/getPageTitle logic)
		for (ComponentBean c : comps) {
			if (c == null || c.componentId == null) continue;
			if (!"FragmentAdapter".equals(ev.a(c.type))) continue;
			String id = c.componentId;
			boolean vp2 = isViewPager2Adapter(blocks, java, id);
			imports.add("androidx.fragment.app.Fragment");
			imports.add("androidx.annotation.NonNull");
			imports.add("androidx.annotation.Nullable");
			if (vp2) {
				imports.add("androidx.fragment.app.FragmentActivity");
				imports.add("androidx.viewpager2.adapter.FragmentStateAdapter");
			} else {
				imports.add("androidx.fragment.app.FragmentManager");
				imports.add("androidx.fragment.app.FragmentStatePagerAdapter");
			}
			String getItem = fragmentAdapterEventBody(fragmentName, settings, blocks, java, id, "getItem");
			String getTitle = fragmentAdapterEventBody(fragmentName, settings, blocks, java, id, "getPageTitle");
			String getCount = fragmentAdapterEventBody(fragmentName, settings, blocks, java, id, "getCount");
			String adapterSrc = hg.fragmentAdapterClass(id, vp2, getItem, getTitle, getCount, c.param1, c.param2);
			// Host is Fragment: ViewPager2 adapter ctor takes Fragment not FragmentActivity
			if (vp2) {
				adapterSrc = adapterSrc.replace("(@NonNull FragmentActivity _fa)", "(@NonNull Fragment _fa)");
			}
			classes.add(adapterSrc);
		}

		// --- assemble --------------------------------------------------------
		StringBuilder sb = new StringBuilder(16384);
		sb.append("package ").append(packageName).append(";").append(RN).append(RN);
		for (String imp : imports) {
			String m = hf.legacyToAndroidX(settings, imp);
			sb.append("import ").append(m).append(";").append(RN);
		}
		sb.append(RN);
		sb.append("public class ").append(fragmentName).append(" extends ")
				.append(type.getGeneratedExtends()).append(" {").append(RN);
		for (String r : reqCodes) if (r.length() > 0) sb.append(RN).append(r);
		for (String u : utilityClasses) if (u.length() > 0) sb.append(RN).append(u);
		sb.append(RN).append("private View rootView;");
		for (String f : fields) if (f.length() > 0) sb.append(RN).append(f);
		sb.append(RN).append(RN);

		// onCreateView / onViewCreated (shared scaffolding; calls initialize + initializeLogic)
		addOnCreateViewAndOnViewCreated(sb, fragmentName, layoutName, type);

		if (type == ActivityType.PREFERENCE_FRAGMENT) {
			sb.append("    @Override").append(RN);
			sb.append("    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {").append(RN);
			sb.append("        setPreferenceScreen(getPreferenceManager().createPreferenceScreen(requireContext()));").append(RN);
			sb.append("    }").append(RN).append(RN);
		}

		sb.append("private void initialize(Bundle _savedInstanceState) {").append(RN);
		for (String i : inits) if (i.length() > 0) sb.append(RN).append(i);
		for (String w : wiring) if (w.length() > 0) sb.append(RN).append(w);
		for (String e : new String[]{viewEvents, compEvents, compEvents2}) {
			if (e.length() > 0) sb.append(RN).append(RN).append(e);
		}
		sb.append(RN).append("}").append(RN);
		sb.append("private void initializeLogic() {").append(RN);
		if (initLogic.length() > 0) sb.append(initLogic).append(RN);
		sb.append("}").append(RN).append(RN);

		sb.append("@Override").append(RN);
		sb.append("public void onDestroyView() {").append(RN);
		sb.append("super.onDestroyView();").append(RN);
		for (String n : destroyNulls) sb.append(n).append(RN);
		sb.append("rootView = null;").append(RN);
		sb.append("}").append(RN).append(RN);

		sb.append("@Override").append(RN);
		sb.append("public void onActivityResult(int _requestCode, int _resultCode, Intent _data) {").append(RN);
		sb.append("super.onActivityResult(_requestCode, _resultCode, _data);").append(RN).append(RN);
		sb.append("switch (_requestCode) {").append(RN).append(resultCases).append(RN);
		sb.append("default:").append(RN).append("break;").append(RN).append("}").append(RN).append("}").append(RN);

		if (activityMethods.length() > 0) sb.append(RN).append(activityMethods).append(RN);

		if (type.isDialogFragment()) {
			addFragmentDialogOverrides(sb, fragmentName, type, true);
		}

		for (String m : moreBlocks) sb.append(RN).append(m).append(RN);
		for (String c : classes) sb.append(RN).append(c).append(RN);

		sb.append(RN).append(fragmentCompatShims()).append(RN);
		sb.append(RN).append(hf.p()).append(RN);
		sb.append("}").append(RN);

		String out = sb.toString().replace(fragmentName + ".this", "requireActivity()");
		return hg.j(out);
	}

	private static void addImport(LinkedHashSet<String> set, es settings, String imp) {
		if (imp == null || imp.isEmpty()) return;
		set.add(hf.legacyToAndroidX(settings, imp));
	}

	private static void addImports(LinkedHashSet<String> set, es settings, java.util.List<String> imps) {
		if (imps == null) return;
		for (String i : imps) addImport(set, settings, i);
	}

	/** Component init templates pass `this` (an Activity); inside a Fragment that is requireActivity(). */
	private static String thisToActivity(String code) {
		if (code == null) return "";
		return code.replace("(this)", "(requireActivity())").replace("(this,", "(requireActivity(),");
	}

	/**
	 * hd.c() emits Activity event methods (protected visibility, Activity-only names).
	 * Keep those that exist on Fragment (made public); drop the rest with a comment.
	 * onActivityResult is dropped here because it is emitted once from hd.b().
	 */
	private static String adaptActivityMethods(String code) {
		if (code == null || code.trim().isEmpty()) return "";
		java.util.Set<String> keep = new java.util.HashSet<String>(java.util.Arrays.asList(
				"onStart", "onResume", "onPause", "onStop", "onDestroy",
				"onSaveInstanceState", "onRequestPermissionsResult"));
		StringBuilder out = new StringBuilder();
		Matcher m = METHOD_HEADER.matcher(code);
		int pos = 0;
		while (m.find(pos)) {
			int open = m.end() - 1;
			int depth = 0, end = -1;
			for (int i = open; i < code.length(); i++) {
				char ch = code.charAt(i);
				if (ch == '{') depth++;
				else if (ch == '}' && --depth == 0) { end = i + 1; break; }
			}
			if (end < 0) break;
			String name = m.group(2);
			String text = code.substring(m.start(), end);
			if (keep.contains(name)) {
				if (out.length() > 0) out.append(RN).append(RN);
				out.append(text.replaceFirst("\\bprotected\\b", "public").replaceFirst("\\bprivate\\b", "public"));
			} else {
				if (out.length() > 0) out.append(RN);
				out.append("// NOTE: ").append(name).append("() is an Activity-only event; omitted in this Fragment.");
			}
			pos = end;
		}
		return out.toString();
	}

	/** Activity-style helpers that block/component templates call; Fragment has no such members. */
	private static String fragmentCompatShims() {
		return "private Context getApplicationContext() { return requireContext().getApplicationContext(); }" + RN
			+ "private Context getBaseContext() { return requireContext(); }" + RN
			+ "private void finish() { requireActivity().finish(); }" + RN
			+ "private void runOnUiThread(Runnable _r) { requireActivity().runOnUiThread(_r); }" + RN
			+ "private Object getSystemService(String _name) { return requireContext().getSystemService(_name); }" + RN
			+ "private android.content.SharedPreferences getSharedPreferences(String _n, int _m) { return requireContext().getSharedPreferences(_n, _m); }" + RN
			+ "private android.view.Window getWindow() { return requireActivity().getWindow(); }" + RN
			+ "private String getPackageName() { return requireContext().getPackageName(); }" + RN
			+ "private android.content.ContentResolver getContentResolver() { return requireContext().getContentResolver(); }" + RN
			+ "private android.content.pm.PackageManager getPackageManager() { return requireContext().getPackageManager(); }";
	}

	/** True if this FragmentAdapter is set on a ViewPager2 via setAdapter blocks. */
	private static boolean isViewPager2Adapter(lw blocks, String javaName, String adapterId) {
		boolean vp1 = false, vp2 = false;
		try {
			java.util.HashMap<String, java.util.ArrayList<com.nexusteam.internal.beans.BlockBean>> all =
					blocks.l(javaName);
			if (all == null) return false;
			for (java.util.Map.Entry<String, java.util.ArrayList<com.nexusteam.internal.beans.BlockBean>> en : all.entrySet()) {
				if (en.getValue() == null) continue;
				for (com.nexusteam.internal.beans.BlockBean bb : en.getValue()) {
					if (bb == null || bb.opCode == null || bb.parameters == null || bb.parameters.size() < 2) continue;
					if (!adapterId.equals(bb.parameters.get(1))) continue;
					String op = bb.opCode;
					if ("viewPager2SetAdapter".equals(op) || "viewPager2SetFragmentAdapter".equals(op)) {
						vp2 = true;
					} else if ("viewPagerSetAdapter".equals(op) || "viewPagerSetFragmentAdapter".equals(op)
							|| "pagerSetFragmentAdapter".equals(op)) {
						vp1 = true;
					}
				}
			}
		} catch (Throwable ignore) {}
		return vp2 && !vp1;
	}

	/** Load getItem / getCount / getPageTitle (and aliases) logic for a FragmentAdapter component. */
	private static String fragmentAdapterEventBody(String fragmentName, es settings, lw blocks,
			String javaName, String id, String eventName) {
		if (id == null || eventName == null || blocks == null) return "";
		String[] names;
		if ("getItem".equals(eventName)) {
			names = new String[]{"getItem", "onFragmentAdded", "createFragment"};
		} else if ("getPageTitle".equals(eventName)) {
			names = new String[]{"getPageTitle", "onTabAdded"};
		} else if ("getCount".equals(eventName)) {
			names = new String[]{"getCount", "getItemCount"};
		} else {
			names = new String[]{eventName};
		}
		String[] placeholders = new String[]{"", " %d.position", " %d.count", " %s.title"};
		String[] seps = new String[]{"_", ":"};
		String[] javaKeys = new String[]{
			javaName,
			javaName != null && javaName.endsWith(".java")
				? javaName.substring(0, javaName.length() - 5) : (javaName == null ? null : javaName + ".java")
		};
		// direct tries
		for (String jk : javaKeys) {
			if (jk == null) continue;
			for (String en : names) {
				for (String sep : seps) {
					for (String ph : placeholders) {
						String key = id + sep + en + ph;
						try {
							java.util.ArrayList<com.nexusteam.internal.beans.BlockBean> bl = blocks.l(jk, key);
							if (bl != null && !bl.isEmpty()) {
								String body = new hb(fragmentName, settings, en, bl).a();
								if (body != null && body.trim().length() > 0) return body;
							}
						} catch (Throwable ignore) {}
					}
				}
			}
		}
		// scan all keys
		for (String jk : javaKeys) {
			if (jk == null) continue;
			try {
				java.util.HashMap<String, java.util.ArrayList<com.nexusteam.internal.beans.BlockBean>> all = blocks.l(jk);
				if (all == null) continue;
				for (java.util.Map.Entry<String, java.util.ArrayList<com.nexusteam.internal.beans.BlockBean>> entry : all.entrySet()) {
					String key = entry.getKey();
					if (key == null) continue;
					java.util.ArrayList<com.nexusteam.internal.beans.BlockBean> bl = entry.getValue();
					if (bl == null || bl.isEmpty()) continue;
					if (!(key.startsWith(id + "_") || key.startsWith(id + ":"))) continue;
					String rest = key.substring(id.length() + 1);
					int sp = rest.indexOf(' ');
					String pure = sp > 0 ? rest.substring(0, sp) : rest;
					boolean match = false;
					for (String n : names) {
						if (n.equals(pure) || rest.startsWith(n)) { match = true; break; }
					}
					if (!match) continue;
					String body = new hb(fragmentName, settings, eventName, bl).a();
					if (body != null && body.trim().length() > 0) return body;
				}
			} catch (Throwable ignore) {}
		}
		return "";
	}
}
