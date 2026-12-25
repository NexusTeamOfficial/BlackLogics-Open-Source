package com.nexusteam.internal.editor.manage.font;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

//import com.google.android.gms.analytics.HitBuilders;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.lib.ui.EasyDeleteEditText;
import com.nexusteam.internal.li;

import java.util.ArrayList;
import java.util.Iterator;
import android.content.Context;
import android.content.res.Configuration;
import com.google.android.material.color.DynamicColors;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

public class ManageFontImportActivity extends BaseAppCompatActivity implements View.OnClickListener {

    li nameValidator;
    private ImageView backButton;
    private TextView currentNum;
    private TextView totalNum;
    private TextView sendButton;
    private TextView sameNameLabel;
    private RecyclerView list;
    private EasyDeleteEditText nameContainer;
    private EditText nameInput;
    private CheckBox sameNameCheck;
    private FontImportAdapter adapter;
    private ArrayList<ProjectResourceBean> projectFonts;
    private ArrayList<ProjectResourceBean> importedFonts;
    private int total = 0;
    private int selected = 0;
    private Button decideButton;
    private TextView previewText;

    
    private static final boolean USE_DYNAMIC_COLORS = true;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    public void applyOverrideConfiguration(Configuration overrideConfiguration) {
        if (overrideConfiguration != null) {
            int uiMode = overrideConfiguration.uiMode;
            overrideConfiguration.setTo(getBaseContext().getResources().getConfiguration());
            overrideConfiguration.uiMode = uiMode;
        }
        super.applyOverrideConfiguration(overrideConfiguration);
    }

@Override
    public void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) {
            com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        }
        super.onCreate(savedInstanceState);
        if (!super.n()) finish();
        setContentView(R.layout.manage_font_import_m3);

        backButton = (ImageView) findViewById(R.id.img_backbtn);
        backButton.setOnClickListener(this);
        currentNum = (TextView) findViewById(R.id.tv_currentnum);
        totalNum = (TextView) findViewById(R.id.tv_totalnum);
        sendButton = (TextView) findViewById(R.id.tv_sendbtn);
        sendButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_import).toUpperCase());
        sendButton.setOnClickListener(this);
        sameNameLabel = (TextView) findViewById(R.id.tv_samename);
        sameNameLabel.setText(kq.a().a(getApplicationContext(),
                R.string.design_manager_font_title_apply_same_naming));

        adapter = new FontImportAdapter();
        list = (RecyclerView) findViewById(R.id.recycler_list);
        list.setHasFixedSize(true);
        list.setAdapter(adapter);
        list.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL, false));

        projectFonts = getIntent().getParcelableArrayListExtra("project_fonts");
        importedFonts = getIntent().getParcelableArrayListExtra("selected_collections");
        total = importedFonts.size();
        currentNum.setText("1");
        totalNum.setText(String.valueOf(total));

        nameContainer = (EasyDeleteEditText) findViewById(R.id.ed_input);
        nameInput = nameContainer.getEditText();
        nameInput.setText(importedFonts.get(0).resName);
        nameInput.setPrivateImeOptions("defaultInputmode=english;");
        nameContainer.setHint(kq.a().a(this, R.string.design_manager_font_hint_enter_font_name));
        nameValidator = new li(getApplicationContext(),
                nameContainer.getTextInputLayout(), fc.b, existingNames(), currentNames());

        sameNameCheck = (CheckBox) findViewById(R.id.chk_samename);
        sameNameCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton cb, boolean isChecked) {
                if (!isChecked) {
                    nameValidator.b(importedFonts.get(selected).resName);
                    nameValidator.a(1);
                } else {
                    nameValidator.b(null);
                    nameValidator.a(importedFonts.size());
                }
            }
        });

        decideButton = (Button) findViewById(R.id.btn_decide);
        decideButton.setText(kq.a().a(getApplicationContext(),
                R.string.design_manager_change_name_button));
        decideButton.setOnClickListener(this);
        previewText = (TextView) findViewById(R.id.text_font);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!super.n()) finish();
      //  this.J.setScreenName(getClass().getSimpleName());
      //  this.J.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        checkDuplicates();
        showFontAt(0);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_decide) {
            String newName = nameInput.getText().toString();
            if (!validateInput()) {
                nameInput.setText(importedFonts.get(selected).resName);
                return;
            }
            if (!sameNameCheck.isChecked()) {
                ProjectResourceBean bean = importedFonts.get(selected);
                bean.resName = newName;
                bean.isDuplicateCollection = false;
                nameValidator.a(currentNames());
                adapter.notifyDataSetChanged();
            } else {
                int i = 0;
                while (i < importedFonts.size()) {
                    ProjectResourceBean bean = importedFonts.get(i);
                    i++;
                    bean.resName = newName + EventBean.SEPARATOR + i;
                    bean.isDuplicateCollection = false;
                }
                nameValidator.a(currentNames());
                adapter.notifyDataSetChanged();
            }
        } else if (id == R.id.img_backbtn) {
            onBackPressed();
        } else if (id == R.id.tv_sendbtn && !hasDuplicateNames()) {
            Intent result = new Intent();
            result.putParcelableArrayListExtra("results", importedFonts);
            setResult(android.app.Activity.RESULT_OK, result);
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        setResult(android.app.Activity.RESULT_OK);
        super.onBackPressed();
    }

    private void checkDuplicates() {
        ArrayList<ProjectResourceBean> duplicates = new ArrayList<>();
        ArrayList<ProjectResourceBean> unique = new ArrayList<>();
        for (ProjectResourceBean bean : importedFonts) {
            if (existsInProject(bean.resName)) {
                bean.isDuplicateCollection = true;
                duplicates.add(bean);
            } else {
                bean.isDuplicateCollection = false;
                unique.add(bean);
            }
        }
        if (duplicates.size() > 0) {
            ke.b(getApplicationContext(),
                    kq.a().a(getApplicationContext(),
                            R.string.design_manager_message_collection_name_conflict),
                    1).show();
        } else {
            ke.a(getApplicationContext(),
                    kq.a().a(getApplicationContext(),
                            R.string.design_manager_message_collection_name_no_conflict),
                    0).show();
        }
        importedFonts = new ArrayList<>();
        importedFonts.addAll(duplicates);
        importedFonts.addAll(unique);
    }

    private boolean hasDuplicateNames() {
        ArrayList<String> dup = new ArrayList<>();
        for (ProjectResourceBean bean : importedFonts) {
            if (bean.isDuplicateCollection) dup.add(bean.resName);
        }
        if (dup.size() <= 0) return false;
        String warning = kq.a().a(getApplicationContext(),
                R.string.common_message_name_unavailable);
        StringBuilder sb = new StringBuilder();
        for (String name : dup) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(name);
        }
        ke.a(getApplicationContext(), warning + "\n[" + sb + "]", 1).show();
        return true;
    }

    private boolean existsInProject(String name) {
        for (ProjectResourceBean bean : projectFonts) {
            if (bean.resName.equals(name)) return true;
        }
        return false;
    }

    private boolean validateInput() {
        return nameValidator.a();
    }

    private ArrayList<String> existingNames() {
        ArrayList<String> names = new ArrayList<>();
        names.add("app_icon");
        for (ProjectResourceBean bean : projectFonts) names.add(bean.resName);
        return names;
    }

    private ArrayList<String> currentNames() {
        ArrayList<String> names = new ArrayList<>();
        names.add("app_icon");
        for (ProjectResourceBean bean : importedFonts) names.add(bean.resName);
        return names;
    }

    public void showFontAt(int index) {
        previewText.setTypeface(Typeface.createFromFile(importedFonts.get(index).resFullName));
        previewText.setText(kq.a().a(getApplicationContext(),
                R.string.design_manager_font_description_example_sentence));
    }

    class FontImportAdapter extends RecyclerView.Adapter<FontImportAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_import_list_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.conflictIcon.setImageResource(
                    importedFonts.get(position).isDuplicateCollection
                            ? R.drawable.ic_cancel_48dp
                            : R.drawable.ic_ok_48dp);
            holder.icon.setBackgroundResource(
                    position == selected
                            ? R.drawable.bg_outline_dark_yellow
                            : R.drawable.bg_outline);
            holder.icon.setImageResource(R.drawable.ic_font_48dp);
            holder.name.setText(importedFonts.get(position).resName);
        }

        @Override
        public int getItemCount() {
            return importedFonts.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            public LinearLayout container;
            public ImageView conflictIcon;
            public ImageView icon;
            public TextView name;

            public ViewHolder(View view) {
                super(view);
                container = (LinearLayout) view.findViewById(R.id.layout_item);
                conflictIcon = (ImageView) view.findViewById(R.id.img_conflict);
                icon = (ImageView) view.findViewById(R.id.img);
                name = (TextView) view.findViewById(R.id.tv_name);
                icon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (ki.a()) return;
                        selected = getLayoutPosition();
                        showFontAt(selected);
                        currentNum.setText(String.valueOf(selected + 1));
                        nameInput.setText(importedFonts.get(selected).resName);
                        if (!sameNameCheck.isChecked()) {
                            nameValidator.b(importedFonts.get(selected).resName);
                            nameValidator.a(1);
                        } else {
                            nameValidator.b(null);
                            nameValidator.a(importedFonts.size());
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
            }
        }
    }
}