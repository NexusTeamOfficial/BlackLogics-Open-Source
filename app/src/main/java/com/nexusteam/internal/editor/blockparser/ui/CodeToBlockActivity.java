package com.nexusteam.internal.editor.blockparser.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import com.nexusteam.internal.editor.blockparser.CodeToBlockManager;
import com.nexusteam.internal.editor.blockparser.CodeToBlockResultHolder;
import com.nexusteam.internal.editor.blockparser.engine.JavaAstBlockEngine.EngineResult;
import com.nexusteam.internal.editor.blockparser.engine.VariableDetector;
import com.nexusteam.internal.editor.blockparser.model.DetectedVariable;
import com.nexusteam.internal.editor.blockparser.model.ParsedBlock;
import com.nexusteam.internal.editor.blockparser.result.BlockConversionResult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CodeToBlockActivity extends AppCompatActivity {

    public static final String EXTRA_JAVA_CODE = "extra_java_code";
    public static final String EXTRA_EVENT_KEY = "extra_event_key";
    public static final String EXTRA_SC_ID = "extra_sc_id";
    public static final String EXTRA_BLOCK_COUNT = "extra_block_count";

    private MaterialToolbar toolbar;
    private TabLayout tabs;
    private TextInputEditText inputCode;
    private RecyclerView listResults;
    private RecyclerView listVariables;
    private TextView statsText;
    private ChipGroup filterChips;
    private ExtendedFloatingActionButton fabConvert;
    private MaterialButton btnApply;
    private MaterialButton btnAddVar;
    private View panelCode;
    private View panelBlocks;
    private View panelVars;

    private final List currentBlocks = new ArrayList();
    private final List currentVars = new ArrayList();
    private BlockConversionResult lastResult;
    private BlocksAdapter blocksAdapter;
    private VarsAdapter varsAdapter;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    protected void onCreate(Bundle savedInstanceState) {
        try {
            com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        } catch (Throwable t) {
        }
        super.onCreate(savedInstanceState);
        setContentView(resolveLayoutId());

        toolbar = (MaterialToolbar) findViewById(id("toolbar"));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Java to Blocks");
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });

        tabs = (TabLayout) findViewById(id("tabs"));
        inputCode = (TextInputEditText) findViewById(id("input_code"));
        listResults = (RecyclerView) findViewById(id("list_blocks"));
        listVariables = (RecyclerView) findViewById(id("list_variables"));
        statsText = (TextView) findViewById(id("stats_text"));
        filterChips = (ChipGroup) findViewById(id("filter_chips"));
        fabConvert = (ExtendedFloatingActionButton) findViewById(id("fab_convert"));
        btnApply = (MaterialButton) findViewById(id("btn_apply"));
        btnAddVar = (MaterialButton) findViewById(id("btn_add_variable"));
        panelCode = findViewById(id("panel_code"));
        panelBlocks = findViewById(id("panel_blocks"));
        panelVars = findViewById(id("panel_variables"));

        listResults.setLayoutManager(new LinearLayoutManager(this));
        listVariables.setLayoutManager(new LinearLayoutManager(this));
        blocksAdapter = new BlocksAdapter(currentBlocks);
        varsAdapter = new VarsAdapter(currentVars);
        listResults.setAdapter(blocksAdapter);
        listVariables.setAdapter(varsAdapter);

        String seed = getIntent().getStringExtra(EXTRA_JAVA_CODE);
        if (seed != null && seed.length() > 0) {
            inputCode.setText(seed);
        }

        tabs.addTab(tabs.newTab().setText("Code"));
        tabs.addTab(tabs.newTab().setText("Blocks"));
        tabs.addTab(tabs.newTab().setText("Variables"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            public void onTabSelected(TabLayout.Tab tab) {
                showTab(tab.getPosition());
            }
            public void onTabUnselected(TabLayout.Tab tab) {}
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        showTab(0);

        fabConvert.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                runConvert();
            }
        });
        btnApply.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                applyToLogic();
            }
        });
        if (btnAddVar != null) {
            btnAddVar.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    showAddVariableDialog();
                }
            });
        }
        buildFilterChips();
    }

    private void buildFilterChips() {
        if (filterChips == null) return;
        filterChips.removeAllViews();
        String[] labels = new String[]{"All", "Matched", "Source", "Containers"};
        for (int i = 0; i < labels.length; i++) {
            Chip c = new Chip(this);
            c.setText(labels[i]);
            c.setCheckable(true);
            c.setChecked(i == 0);
            filterChips.addView(c);
        }
    }

    private void showTab(int pos) {
        if (panelCode != null) panelCode.setVisibility(pos == 0 ? View.VISIBLE : View.GONE);
        if (panelBlocks != null) panelBlocks.setVisibility(pos == 1 ? View.VISIBLE : View.GONE);
        if (panelVars != null) panelVars.setVisibility(pos == 2 ? View.VISIBLE : View.GONE);
        if (fabConvert != null) fabConvert.setVisibility(pos == 0 ? View.VISIBLE : View.GONE);
    }

    private void runConvert() {
        final String code = inputCode != null && inputCode.getText() != null
                ? inputCode.getText().toString() : "";
        if (code.trim().length() == 0) {
            Snackbar.make(toolbar, "Paste Java code first", Snackbar.LENGTH_SHORT).show();
            return;
        }
        fabConvert.setEnabled(false);
        fabConvert.setText("Converting...");
        io.execute(new Runnable() {
            public void run() {
                final BlockConversionResult result = CodeToBlockManager.convert(code);
                final EngineResult er = CodeToBlockManager.getLastEngineResult();
                mainHandler.post(new Runnable() {
                    public void run() {
                        fabConvert.setEnabled(true);
                        fabConvert.setText("Convert");
                        lastResult = result;
                        currentBlocks.clear();
                        if (result != null && result.getRootBlocks() != null) {
                            List roots = result.getRootBlocks();
                            for (int i = 0; i < roots.size(); i++) {
                                Object o = roots.get(i);
                                if (o instanceof ParsedBlock) currentBlocks.add(o);
                            }
                        }
                        currentVars.clear();
                        List vars = CodeToBlockManager.getLastVariables();
                        for (int i = 0; i < vars.size(); i++) currentVars.add(vars.get(i));
                        blocksAdapter.notifyDataSetChanged();
                        varsAdapter.notifyDataSetChanged();
                        updateStats(result, er);
                        if (tabs != null) {
                            TabLayout.Tab t = tabs.getTabAt(1);
                            if (t != null) t.select();
                        }
                        showTab(1);
                        String msg = result != null ? result.getMessage() : "Done";
                        Snackbar.make(toolbar, msg != null ? msg : "Done", Snackbar.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void updateStats(BlockConversionResult r, EngineResult er) {
        if (statsText == null) return;
        if (r == null) {
            statsText.setText("No result");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Blocks: ").append(r.getTotalBlocksGenerated());
        sb.append("  |  Matched: ").append(r.getMatchedBlocks());
        sb.append("  |  Source: ").append(r.getSourceBlocks());
        if (er != null) {
            sb.append("\nVars: ").append(er.variables != null ? er.variables.size() : 0);
            sb.append("  |  Mode: ").append(er.parseMode);
            if (er.methodNames != null && er.methodNames.size() > 0) {
                sb.append("  |  Methods: ").append(er.methodNames.size());
            }
        }
        statsText.setText(sb.toString());
    }

    private void applyToLogic() {
        if (lastResult == null || currentBlocks.size() == 0) {
            Snackbar.make(toolbar, "Convert code first", Snackbar.LENGTH_SHORT).show();
            return;
        }
        String code = inputCode != null && inputCode.getText() != null
                ? inputCode.getText().toString() : "";
        java.util.List beans = CodeToBlockManager.convertToBlockBeans(code);
        if (beans == null || beans.size() == 0) {
            // fallback: still succeed with count only
            beans = new java.util.ArrayList();
        }
        CodeToBlockResultHolder.setResult(code, beans, CodeToBlockManager.getLastVariables());
        Intent data = new Intent();
        data.putExtra(EXTRA_BLOCK_COUNT, beans.size() > 0 ? beans.size() : currentBlocks.size());
        setResult(RESULT_OK, data);
        finish();
    }

    private void showAddVariableDialog() {
        final EditText name = new EditText(this);
        name.setHint("name");
        final EditText type = new EditText(this);
        type.setHint("type (String, int, boolean...)");
        type.setText("String");
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        box.addView(name);
        box.addView(type);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Add variable")
                .setView(box)
                .setPositiveButton("Add", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String n = name.getText() != null ? name.getText().toString().trim() : "";
                        String t = type.getText() != null ? type.getText().toString().trim() : "String";
                        if (n.length() == 0) return;
                        int kind = VariableDetector.classify(t);
                        DetectedVariable dv = new DetectedVariable(n, t, kind, true);
                        currentVars.add(dv);
                        varsAdapter.notifyDataSetChanged();
                        if (tabs != null) {
                            TabLayout.Tab tab = tabs.getTabAt(2);
                            if (tab != null) tab.select();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Paste sample");
        menu.add(0, 2, 1, "Clear");
        menu.add(0, 3, 2, "Copy result summary");
        menu.add(0, 4, 3, "Wrap as method");
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        int mid = item.getItemId();
        if (mid == 1) {
            inputCode.setText(
                    "String msg = \"Hello\";\n"
                    + "Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();\n"
                    + "if (msg.length() > 0) {\n"
                    + "  textview1.setText(msg);\n"
                    + "  textview1.setVisibility(View.VISIBLE);\n"
                    + "}\n"
                    + "count++;\n");
            return true;
        }
        if (mid == 2) {
            inputCode.setText("");
            currentBlocks.clear();
            currentVars.clear();
            blocksAdapter.notifyDataSetChanged();
            varsAdapter.notifyDataSetChanged();
            statsText.setText("");
            return true;
        }
        if (mid == 3) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && statsText != null) {
                cm.setPrimaryClip(ClipData.newPlainText("ctb", statsText.getText()));
                Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        if (mid == 4) {
            String c = inputCode.getText() != null ? inputCode.getText().toString() : "";
            inputCode.setText("void onCreateLogic() {\n" + c + "\n}\n");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    protected void onDestroy() {
        io.shutdownNow();
        super.onDestroy();
    }

    private int resolveLayoutId() {
        int rid = getResources().getIdentifier("activity_code_to_block", "layout", getPackageName());
        if (rid == 0) throw new IllegalStateException("Missing layout activity_code_to_block");
        return rid;
    }

    private int id(String name) {
        return getResources().getIdentifier(name, "id", getPackageName());
    }

    static class BlocksAdapter extends RecyclerView.Adapter {
        private final List data;
        BlocksAdapter(List data) { this.data = data; }

        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            int p = (int) (12 * parent.getResources().getDisplayMetrics().density);
            tv.setPadding(p, p, p, p);
            tv.setTextSize(14f);
            tv.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new VH(tv);
        }

        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            ParsedBlock b = (ParsedBlock) data.get(position);
            String mark = b.isMatched() ? "[OK]" : (b.isSourceBlock() ? "[SRC]" : "[?]");
            String params = b.getParameters() != null ? b.getParameters().toString() : "";
            ((TextView) holder.itemView).setText(mark + " [" + b.getOpcode() + "] " + b.getDisplayName()
                    + (params.length() > 2 ? "\n    " + params : ""));
        }

        public int getItemCount() { return data.size(); }

        static class VH extends RecyclerView.ViewHolder {
            VH(View v) { super(v); }
        }
    }

    static class VarsAdapter extends RecyclerView.Adapter {
        private final List data;
        VarsAdapter(List data) { this.data = data; }

        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            int p = (int) (12 * parent.getResources().getDisplayMetrics().density);
            tv.setPadding(p, p, p, p);
            tv.setTextSize(14f);
            tv.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new VH(tv);
        }

        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            DetectedVariable v = (DetectedVariable) data.get(position);
            ((TextView) holder.itemView).setText(
                    (v.isField ? "[F] " : "[L] ") + v.javaType + "  " + v.name
                            + "  |  " + v.sketchwareType()
                            + (v.initializerSnippet != null ? "\n    = " + v.initializerSnippet : ""));
        }

        public int getItemCount() { return data.size(); }
        static class VH extends RecyclerView.ViewHolder { VH(View v) { super(v); } }
    }
}
