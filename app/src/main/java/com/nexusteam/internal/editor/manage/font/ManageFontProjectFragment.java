package com.nexusteam.internal.editor.manage.font;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.Locale;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.base.BaseFragment;
import com.nexusteam.internal.ma;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Iterator;

public class ManageFontProjectFragment extends BaseFragment implements View.OnClickListener {

    private static final int REQ_ADD_FONT = 271;
    private static final int REQ_EDIT_FONT = 272;

    public static ManageFontProjectFragment c;

    protected RecyclerView fontList;
    private String scId;
    private LinearLayout buttonGroup;
    private Button deleteButton;
    private Button cancelButton;
    private TextView guideText;
    private kk fileUtil;
    private ArrayList<ProjectResourceBean> fonts;
    private ExtendedFloatingActionButton fab;
    public boolean b = false;   // selection mode
    private FontAdapter adapter = null;
    private String dirPath = "";

    private TextInputLayout searchLayout;
    private TextInputEditText searchEdit;
    private ArrayList<ProjectResourceBean> shownFonts = new ArrayList<ProjectResourceBean>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private String currentQuery = "";
    private static final long SEARCH_DEBOUNCE_MS = 250L;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ViewGroup root = (ViewGroup) inflater.inflate(R.layout.fr_manage_font_list_m3, container, false);
        setHasOptionsMenu(true);
        c = this;

        buttonGroup = (LinearLayout) root.findViewById(R.id.layout_btn_group);
        deleteButton = (Button) root.findViewById(R.id.btn_delete);
        cancelButton = (Button) root.findViewById(R.id.btn_cancel);
        deleteButton.setText(kq.a().a(getActivity(), R.string.common_word_delete));
        cancelButton.setText(kq.a().a(getActivity(), R.string.common_word_cancel));
        deleteButton.setOnClickListener(this);
        cancelButton.setOnClickListener(this);

        fontList = (RecyclerView) root.findViewById(R.id.font_list);
        fontList.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false));
        adapter = new FontAdapter(fontList);
        fontList.setAdapter(adapter);

        guideText = (TextView) root.findViewById(R.id.tv_guide);
        guideText.setText(kq.a().a(getActivity(),
                R.string.design_manager_font_description_guide_add_font));
        guideText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                setSelectionMode(false);
                openAddDialog();
            }
        });

        fab = (ExtendedFloatingActionButton) root.findViewById(R.id.fab);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(this);

        searchLayout = (TextInputLayout) root.findViewById(R.id.mf_search_layout);
        searchEdit = (TextInputEditText) root.findViewById(R.id.mf_search_edit);
        if (searchEdit != null) {
            searchEdit.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
                @Override
                public void afterTextChanged(Editable editable) {
                    final String q = editable != null ? editable.toString().trim() : "";
                    if (searchRunnable != null) {
                        mainHandler.removeCallbacks(searchRunnable);
                    }
                    searchRunnable = new Runnable() {
                        @Override
                        public void run() {
                            applySearchFilter(q);
                        }
                    };
                    mainHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
                }
            });
        }

        return root;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString("sc_id", scId);
        outState.putString("dir_path", dirPath);
        outState.putParcelableArrayList("fonts", fonts);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        fileUtil = new kk();
        fileUtil.c(dirPath);
        fonts = new ArrayList<>();
        if (savedInstanceState == null) {
            readFromProject();
        } else {
            scId = savedInstanceState.getString("sc_id");
            dirPath = savedInstanceState.getString("dir_path");
            fonts = savedInstanceState.getParcelableArrayList("fonts");
        }
        applySearchFilter(currentQuery);
    }

    private void applySearchFilter(String query) {
        currentQuery = query != null ? query : "";
        if (shownFonts == null) {
            shownFonts = new ArrayList<ProjectResourceBean>();
        }
        shownFonts.clear();
        String lower = currentQuery.toLowerCase(Locale.ROOT);
        if (fonts != null) {
            for (int i = 0; i < fonts.size(); i++) {
                ProjectResourceBean bean = fonts.get(i);
                String name = bean.resName != null ? bean.resName : "";
                if (lower.length() == 0 || name.toLowerCase(Locale.ROOT).contains(lower)) {
                    shownFonts.add(bean);
                }
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateEmptyState();
    }

    private void readFromProject() {
        scId = getActivity().getIntent().getStringExtra("sc_id");
        dirPath = ma.c(scId).f();
        ArrayList<ProjectResourceBean> list = ma.c(scId).c;
        if (list == null) return;
        fonts.addAll(list);
    }

    public void save() throws Throwable {
        if (fonts != null && fonts.size() > 0) {
            for (ProjectResourceBean bean : fonts) {
                if (bean.isNew) {
                    fileUtil.e(targetPath(bean.resFullName));
                }
            }
        }
        for (ProjectResourceBean bean : fonts) {
            if (bean.isNew) {
                try {
                    String target = newPath(bean);
                    if (fileUtil.a(target)) fileUtil.e(target);
                    copyFile(bean.resFullName, target);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        for (int i = 0; i < fonts.size(); i++) {
            ProjectResourceBean bean = fonts.get(i);
            if (bean.isNew) {
                fonts.set(i, new ProjectResourceBean(
                        ProjectResourceBean.PROJECT_RES_TYPE_FILE,
                        bean.resName,
                        bean.resName + bean.resFullName.substring(bean.resFullName.lastIndexOf("."))));
            }
        }
        ma.c(scId).c(fonts);
        ma.c(scId).j();
        ma.a(scId).c(ma.c(scId));
        ma.a(scId).c();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.manage_font_menu, menu);
        menu.findItem(R.id.menu_font_delete).setVisible(!b);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_font_delete) {
            setSelectionMode(!b);
        }
        return super.onOptionsItemSelected(item);
    }

    private void clearSelection() {
        for (ProjectResourceBean bean : fonts) bean.isSelected = false;
    }

    /** Alias used by ManageFontActivity.onBackPressed */
    public void a(boolean enabled) {
        setSelectionMode(enabled);
    }

    /** Alias used by SaveTask — persist fonts to project */
    public void a() {
        try {
            save();
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /** Alias used by collection import */
    public void a(ArrayList<ProjectResourceBean> list) {
        addImportedFonts(list);
    }

    public void setSelectionMode(boolean enabled) {
        b = enabled;
        getActivity().invalidateOptionsMenu();
        clearSelection();
        buttonGroup.setVisibility(b ? View.VISIBLE : View.GONE);
        if (searchLayout != null) {
            searchLayout.setVisibility(b ? View.GONE : View.VISIBLE);
        }
        if (fab != null) {
            if (b) {
                fab.hide();
            } else {
                fab.show();
                fab.extend();
            }
        }
        if (getActivity() instanceof ManageFontActivity) {
            ((ManageFontActivity) getActivity()).updateSelectionTitle(0);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        applySearchFilter(currentQuery);
    }

    public void addImportedFonts(ArrayList<ProjectResourceBean> list) {
        ArrayList<ProjectResourceBean> added = new ArrayList<>();
        ArrayList<String> conflicts = new ArrayList<>();
        for (ProjectResourceBean bean : list) {
            if (existsInProject(bean.resName)) {
                conflicts.add(bean.resName);
            } else {
                ProjectResourceBean nb = new ProjectResourceBean(
                        ProjectResourceBean.PROJECT_RES_TYPE_FILE,
                        bean.resName, bean.resFullName);
                nb.isNew = true;
                added.add(nb);
            }
        }
        if (conflicts.size() > 0) {
            String warning = kq.a().a(getActivity(),
                    R.string.common_message_name_unavailable);
            StringBuilder sb = new StringBuilder();
            for (String s : conflicts) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(s);
            }
            ke.a(getActivity(), warning + "\n[" + sb + "]", 1).show();
        } else {
            ke.a(getActivity(),
                    kq.a().a(getActivity(), R.string.design_manager_message_import_complete), 1).show();
            fonts.addAll(added);
            applySearchFilter(currentQuery);
        }
        updateEmptyState();
    }

    public boolean existsInProject(String name) {
        for (ProjectResourceBean bean : fonts) {
            if (bean.resName.equals(name)) return true;
        }
        return false;
    }

    private void updateEmptyState() {
        boolean noData = fonts == null || fonts.size() == 0;
        boolean noShown = shownFonts == null || shownFonts.size() == 0;
        if (noShown) {
            guideText.setVisibility(View.VISIBLE);
            fontList.setVisibility(View.GONE);
            if (noData) {
                guideText.setText(kq.a().a(getActivity(),
                        R.string.design_manager_font_description_guide_add_font));
            } else {
                guideText.setText("No matching fonts");
            }
        } else {
            fontList.setVisibility(View.VISIBLE);
            guideText.setVisibility(View.GONE);
        }
    }

    @Override
    public void onClick(View view) {
        if (ki.a()) return;
        int id = view.getId();
        if (id == R.id.btn_cancel) {
            if (b) setSelectionMode(false);
        } else if (id == R.id.btn_delete) {
            if (!b) return;
            for (int i = fonts.size() - 1; i >= 0; i--) {
                if (fonts.get(i).isSelected) fonts.remove(i);
            }
            setSelectionMode(false);
            applySearchFilter(currentQuery);
            ke.a(getActivity(),
                    kq.a().a(getActivity(), R.string.common_message_complete_delete), 1).show();
            if (fab != null) {
                fab.show();
                fab.extend();
            }
        } else if (id == R.id.fab) {
            setSelectionMode(false);
            openAddDialog();
        }
    }

    private String targetPath(String resFullName) {
        return dirPath + File.separator + resFullName;
    }

    private String newPath(ProjectResourceBean bean) {
        return dirPath + File.separator + bean.resName
                + bean.resFullName.substring(bean.resFullName.lastIndexOf("."));
    }

    private void copyFile(String src, String dst) throws Throwable {
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dst);
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            out.flush();
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) {}
            if (out != null) try { out.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ADD_FONT && resultCode == android.app.Activity.RESULT_OK) {
            fonts.add((ProjectResourceBean) data.getParcelableExtra("resource_bean"));
            applySearchFilter(currentQuery);
            ((ManageFontActivity) getActivity()).getCollectionFragment().reloadFonts();
            ke.a(getActivity(),
                    kq.a().a(getActivity(), R.string.design_manager_message_add_complete), 1).show();
        } else if (requestCode == REQ_EDIT_FONT && resultCode == android.app.Activity.RESULT_OK) {
            fonts.set(adapter.selectedPos, (ProjectResourceBean) data.getParcelableExtra("resource_bean"));
            applySearchFilter(currentQuery);
            ((ManageFontActivity) getActivity()).getCollectionFragment().reloadFonts();
            ke.a(getActivity(),
                    kq.a().a(getActivity(), R.string.design_manager_message_edit_complete), 1).show();
        }
    }

    private ArrayList<String> existingNames() {
        ArrayList<String> names = new ArrayList<>();
        names.add("app_icon");
        for (ProjectResourceBean bean : fonts) names.add(bean.resName);
        return names;
    }

    public ArrayList<ProjectResourceBean> b() {
        return fonts;
    }

    @Override
    public void onDestroy() {
        if (searchRunnable != null) {
            mainHandler.removeCallbacks(searchRunnable);
        }
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }


    private void openAddDialog() {
        Intent intent = new Intent(getContext(), AddFontActivity.class);
        intent.putExtra("sc_id", scId);
        intent.putStringArrayListExtra("font_names", existingNames());
        startActivityForResult(intent, REQ_ADD_FONT);
    }

    private void openEditDialog(int index) {
        Intent intent = new Intent(getContext(), AddFontActivity.class);
        intent.putExtra("sc_id", scId);
        intent.putExtra("request_code", REQ_EDIT_FONT);
        intent.putExtra("resource_bean", fonts.get(index));
        intent.putStringArrayListExtra("font_names", existingNames());
        startActivityForResult(intent, REQ_EDIT_FONT);
    }


    private int indexInFonts(ProjectResourceBean bean) {
        if (fonts == null || bean == null) {
            return -1;
        }
        for (int i = 0; i < fonts.size(); i++) {
            if (fonts.get(i) == bean) {
                return i;
            }
        }
        // fallback by name
        for (int i = 0; i < fonts.size(); i++) {
            if (bean.resName != null && bean.resName.equals(fonts.get(i).resName)) {
                return i;
            }
        }
        return -1;
    }

    private void notifySelectionTitle() {
        int count = 0;
        if (fonts != null) {
            for (int i = 0; i < fonts.size(); i++) {
                if (fonts.get(i).isSelected) {
                    count++;
                }
            }
        }
        if (getActivity() instanceof ManageFontActivity) {
            ((ManageFontActivity) getActivity()).updateSelectionTitle(count);
        }
    }

    class FontAdapter extends RecyclerView.Adapter<FontAdapter.ViewHolder> {

        int selectedPos = -1;

        public FontAdapter(RecyclerView recyclerView) {
            if (recyclerView.getLayoutManager() instanceof LinearLayoutManager) {
                recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrolled(RecyclerView rv, int dx, int dy) {
                        super.onScrolled(rv, dx, dy);
                        if (b) {
                            return;
                        }
                        if (dy > 4) {
                            fab.shrink();
                        } else if (dy < -4) {
                            fab.extend();
                        }
                    }
                });
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_font_list_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (shownFonts == null || position < 0 || position >= shownFonts.size()) {
                return;
            }
            ProjectResourceBean bean = shownFonts.get(position);
            if (b) {
                holder.icon.setVisibility(View.GONE);
                holder.deleteImgContainer.setVisibility(View.VISIBLE);
            } else {
                holder.icon.setVisibility(View.VISIBLE);
                holder.deleteImgContainer.setVisibility(View.GONE);
            }
            holder.deleteIcon.setImageResource(
                    bean.isSelected
                            ? R.drawable.ic_checkmark_green_48dp
                            : R.drawable.ic_trashcan_white_48dp);
            holder.checkbox.setChecked(bean.isSelected);
            holder.name.setText(bean.resName + ".ttf");
            try {
                String path = bean.isNew
                        ? bean.resFullName
                        : targetPath(bean.resFullName);
                holder.preview.setTypeface(Typeface.createFromFile(path));
                holder.preview.setText(kq.a().a(getActivity(),
                        R.string.design_manager_font_description_example_sentence));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public int getItemCount() {
            return shownFonts != null ? shownFonts.size() : 0;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            public MaterialCardView layoutItem;
            public CheckBox checkbox;
            public ImageView icon;
            public ImageView deleteIcon;
            public TextView name;
            public TextView preview;
            public LinearLayout deleteImgContainer;

            public ViewHolder(View view) {
                super(view);
                layoutItem = (MaterialCardView) view.findViewById(R.id.layout_item);
                checkbox = (CheckBox) view.findViewById(R.id.chk_select);
                icon = (ImageView) view.findViewById(R.id.img_font);
                deleteIcon = (ImageView) view.findViewById(R.id.img_delete);
                icon.setImageResource(R.drawable.ic_font_48dp);
                name = (TextView) view.findViewById(R.id.tv_font_name);
                deleteImgContainer = (LinearLayout) view.findViewById(R.id.delete_img_container);
                preview = (TextView) view.findViewById(R.id.tv_font_preview);
                preview.setText(kq.a().a(getContext(), R.string.common_word_preview));
                checkbox.setVisibility(View.GONE);

                layoutItem.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int pos = getLayoutPosition();
                        if (pos < 0 || shownFonts == null || pos >= shownFonts.size()) {
                            return;
                        }
                        selectedPos = indexInFonts(shownFonts.get(pos));
                        if (selectedPos < 0) {
                            return;
                        }
                        if (!b) {
                            openEditDialog(selectedPos);
                            return;
                        }
                        checkbox.setChecked(!checkbox.isChecked());
                        fonts.get(selectedPos).isSelected = checkbox.isChecked();
                        notifySelectionTitle();
                        notifyItemChanged(pos);
                    }
                });

                layoutItem.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        int pos = getLayoutPosition();
                        if (pos < 0 || shownFonts == null || pos >= shownFonts.size()) {
                            return false;
                        }
                        setSelectionMode(true);
                        selectedPos = indexInFonts(shownFonts.get(pos));
                        if (selectedPos < 0) {
                            return false;
                        }
                        checkbox.setChecked(true);
                        fonts.get(selectedPos).isSelected = true;
                        notifySelectionTitle();
                        notifyItemChanged(pos);
                        return true;
                    }
                });
            }
        }
    }
}