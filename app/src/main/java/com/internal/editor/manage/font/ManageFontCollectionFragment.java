package com.nexusteam.internal.editor.manage.font;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.ej;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.base.BaseFragment;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ManageFontCollectionFragment extends BaseFragment implements View.OnClickListener {

    protected RecyclerView fontList;
    private String scId;
    private TextView guideText;
    private kk fileUtil;
    private ArrayList<ProjectResourceBean> fonts;
    private Button importButton;
    private FontCollectionAdapter adapter = null;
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

        fontList = (RecyclerView) root.findViewById(R.id.font_list);
        fontList.setLayoutManager(new LinearLayoutManager(this.n, LinearLayoutManager.VERTICAL, false));
        adapter = new FontCollectionAdapter();
        fontList.setAdapter(adapter);

        guideText = (TextView) root.findViewById(R.id.tv_guide);
        guideText.setText(kq.a().a(getActivity(),
                R.string.design_manager_font_description_guide_add_font));

        importButton = (Button) root.findViewById(R.id.btn_import);
        importButton.setText(kq.a().a(getContext(), R.string.common_word_import).toUpperCase());
        importButton.setOnClickListener(this);
        importButton.setVisibility(View.GONE);

        // Collection tab: hide project FAB if inflated
        View fab = root.findViewById(R.id.fab);
        if (fab != null) {
            fab.setVisibility(View.GONE);
        }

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
                        @Override public void run() { applySearchFilter(q); }
                    };
                    mainHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
                }
            });
        }

        return root;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("sc_id", scId);
        outState.putString("dir_path", dirPath);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        fileUtil = new kk();
        fileUtil.c(dirPath);
        if (savedInstanceState == null) {
            readIntent();
        } else {
            scId = savedInstanceState.getString("sc_id");
            dirPath = savedInstanceState.getString("dir_path");
        }
        reloadFonts();
    }

    public void reloadFonts() {
        fonts = ej.f().g();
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

    @Override
    public void onDestroy() {
        super.onDestroy();
        ej.f().e();
    }

    private void readIntent() {
        scId = getActivity().getIntent().getStringExtra("sc_id");
        dirPath = getActivity().getIntent().getStringExtra("dir_path");
    }

    private void clearSelection() {
        for (ProjectResourceBean bean : fonts) {
            bean.isSelected = false;
        }
    }

    private void updateEmptyState() {
        boolean noData = fonts == null || fonts.size() == 0;
        boolean noShown = shownFonts == null || shownFonts.size() == 0;
        if (noShown) {
            guideText.setVisibility(View.VISIBLE);
            fontList.setVisibility(View.GONE);
            if (!noData && currentQuery != null && currentQuery.length() > 0) {
                guideText.setText("No matching fonts");
            }
        } else {
            fontList.setVisibility(View.VISIBLE);
            guideText.setVisibility(View.GONE);
        }
    }

    @Override
    public void onClick(View view) {
        if (!ki.a() && view.getId() == R.id.btn_import) {
            importButton.setVisibility(View.GONE);
            importSelectedFonts();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 232 && resultCode == android.app.Activity.RESULT_OK && data != null) {
            ArrayList<ProjectResourceBean> results =
                    data.getParcelableArrayListExtra("results");
            if (results != null) {
                applyImportedFonts(results);
            }
        }
    }

    public void importSelectedFonts() {
        ArrayList<Parcelable> selected = new ArrayList<>();
        for (ProjectResourceBean bean : fonts) {
            if (bean.isSelected) {
                selected.add(new ProjectResourceBean(
                        ProjectResourceBean.PROJECT_RES_TYPE_FILE,
                        bean.resName,
                        fe.w() + File.separator + "font" + File.separator
                                + "data" + File.separator + bean.resFullName));
            }
        }
        if (selected.size() > 0) {
            ArrayList<ProjectResourceBean> projectFonts =
                    ((ManageFontActivity) getActivity()).getProjectFragment().b();
            Intent intent = new Intent(getActivity(), ManageFontImportActivity.class);
            intent.putParcelableArrayListExtra("project_fonts", projectFonts);
            intent.putParcelableArrayListExtra("selected_collections", selected);
            startActivityForResult(intent, 232);
        }
        clearSelection();
        adapter.notifyDataSetChanged();
    }

    public void applyImportedFonts(ArrayList<ProjectResourceBean> list) {
        ArrayList<ProjectResourceBean> converted = new ArrayList<>();
        for (ProjectResourceBean bean : list) {
            converted.add(new ProjectResourceBean(
                    ProjectResourceBean.PROJECT_RES_TYPE_FILE,
                    bean.resName, bean.resFullName));
        }
        if (converted.size() > 0) {
            ((ManageFontActivity) getActivity()).getProjectFragment().a(converted);
            ((ManageFontActivity) getActivity()).switchToTab(0);
        }
    }

    private void updateImportButton() {
        int count = 0;
        for (ProjectResourceBean bean : fonts) {
            if (bean.isSelected) count++;
        }
        if (count > 0) {
            importButton.setText(kq.a().a(getContext(),
                    R.string.common_word_import_count, Integer.valueOf(count)).toUpperCase());
            importButton.setVisibility(View.VISIBLE);
        } else {
            importButton.setVisibility(View.GONE);
        }
    }

    class FontCollectionAdapter extends RecyclerView.Adapter<FontCollectionAdapter.ViewHolder> {

        int selectedPos = -1;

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
            String path = fe.w() + File.separator + "font" + File.separator
                    + "data" + File.separator + bean.resFullName;
            holder.checkbox.setVisibility(View.VISIBLE);
            holder.icon.setImageResource(R.drawable.ic_font_48dp);
            holder.checkbox.setChecked(bean.isSelected);
            holder.name.setText(bean.resName + ".ttf");
            try {
                holder.preview.setTypeface(Typeface.createFromFile(path));
                holder.preview.setText(kq.a().a(getContext(),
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
            public CheckBox checkbox;
            public ImageView icon;
            public TextView name;
            public TextView preview;

            public ViewHolder(View view) {
                super(view);
                checkbox = (CheckBox) view.findViewById(R.id.chk_select);
                icon = (ImageView) view.findViewById(R.id.img_font);
                name = (TextView) view.findViewById(R.id.tv_font_name);
                preview = (TextView) view.findViewById(R.id.tv_font_preview);
                preview.setText(kq.a().a(getContext(), R.string.common_word_preview));
                checkbox.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int pos = getLayoutPosition();
                        if (pos < 0 || shownFonts == null || pos >= shownFonts.size()) {
                            return;
                        }
                        ProjectResourceBean bean = shownFonts.get(pos);
                        bean.isSelected = checkbox.isChecked();
                        selectedPos = pos;
                        updateImportButton();
                        notifyItemChanged(pos);
                    }
                });
            }
        }
    }
}