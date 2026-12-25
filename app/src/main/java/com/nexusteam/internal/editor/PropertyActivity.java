package com.nexusteam.internal.editor;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.DynamicColors;

//import com.google.android.gms.analytics.HitBuilders;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.*;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.blacklogics.editor.manage.image_manager.ManageImageActivity;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.lib.ui.CustomScrollView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

/**
 * Property panel for one widget.
 *
 * The panel itself is {@link ha} (a LinearLayout) dropped into the scroll area;
 * the left rail is a RecyclerView of the four property categories.
 *
 * Intent extras: sc_id, project_file, bean
 * Result:        view_id, is_edit_image, bean
 */
public class PropertyActivity extends BaseAppCompatActivity implements gi {

    private static final int REQUEST_MANAGE_IMAGE = 209;

    protected Toolbar toolbar;
    protected LinearLayout contentLayout;
    protected CustomScrollView scrollView;
    protected ProjectFileBean projectFile;
    protected ViewBean viewBean;
    protected String scId;

    protected boolean isEditImage = false;
    protected int selectedCategory = 0;

    private LinearLayout adsLayout;
    private ArrayList<Integer> categories;
    private RecyclerView groupList;
    private ha propertyPanel;

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private View vscroll;

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void a(String str, Object obj) {
        // gi callback — the panel reports value changes here; nothing to do.
    }

    @Override
    public void onCreate(Bundle bundle) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.property);
        applyInsets();
        if (!super.n()) {
            finish();
        }

        this.toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(this.toolbar);
        findViewById(R.id.layout_main_logo).setVisibility(View.GONE);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        this.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                PropertyActivity.this.onBackPressed();
            }
        });
        this.toolbar.setPopupTheme(R.style.ThemeOverlay_ToolbarMenu);

        this.categories = new ArrayList<>();
        this.categories.add(1);
        this.categories.add(2);
        this.categories.add(3);
        this.categories.add(4);

        this.groupList = (RecyclerView) findViewById(R.id.property_group_list);
        this.groupList.setHasFixedSize(true);
        this.groupList.setLayoutManager(
                new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false));
        this.groupList.setAdapter(new GroupAdapter());

        this.scrollView = (CustomScrollView) findViewById(R.id.scroll_view);
        this.contentLayout = (LinearLayout) findViewById(R.id.content);

        if (bundle != null) {
            this.scId = bundle.getString("sc_id");
            this.projectFile = (ProjectFileBean) bundle.getParcelable("project_file");
            this.viewBean = (ViewBean) bundle.getParcelable("bean");
        } else {
            this.scId = getIntent().getStringExtra("sc_id");
            this.projectFile = (ProjectFileBean) getIntent().getParcelableExtra("project_file");
            this.viewBean = (ViewBean) getIntent().getParcelableExtra("bean");
        }

        getSupportActionBar().setTitle(this.viewBean.id.charAt(0) == '_'
                ? this.viewBean.id.substring(1)
                : this.viewBean.id);

        this.adsLayout = (LinearLayout) findViewById(R.id.layout_ads);
        this.adsLayout.setVisibility(View.GONE);
        this.O.h();
    }

    @Override
    protected void onSaveInstanceState(Bundle bundle) {
        bundle.putString("sc_id", this.scId);
        bundle.putParcelable("project_file", this.projectFile);
        bundle.putParcelable("bean", this.viewBean);
        super.onSaveInstanceState(bundle);
    }

    @Override
    protected void onPostCreate(@Nullable Bundle bundle) {
        super.onPostCreate(bundle);
        this.propertyPanel = new ha(this);
        this.propertyPanel.setOrientation(LinearLayout.VERTICAL);
        b();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.property_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.menu_add_image_res) {
            c();
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!super.n()) {
            finish();
        }
        if (this.O.h()) {
            a();
        }
       /* if (this.J != null) {
            this.J.setScreenName(getClass().getSimpleName());
            this.J.send(new HitBuilders.ScreenViewBuilder().build());
        }*/
    }

    @Override
    public void onBackPressed() {
        this.propertyPanel.g(this.viewBean);
        d();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode != REQUEST_MANAGE_IMAGE || resultCode != RESULT_OK
                || ma.c(this.scId) == null || intent == null) {
            return;
        }
        String extraScId = intent.getStringExtra("sc_id");
        ArrayList<ProjectResourceBean> result =
                intent.getParcelableArrayListExtra("result");
        if (ma.c(extraScId) != null) {
            ma.c(extraScId).a(result);
            e();
        }
    }

    // ------------------------------------------------------------------ panel

    /**
     * Edge-to-edge insets — same plumbing as the other Material You screens.
     * Null-safe: an older property.xml without root/app_bar/vscroll still works.
     */
    private void applyInsets() {
        this.root = findViewById(R.id.root);
        this.appBar = (AppBarLayout) findViewById(R.id.app_bar);
        this.vscroll = findViewById(R.id.vscroll);
        if (this.root == null || this.appBar == null || this.vscroll == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(0, 0, 0, sb.bottom);
                return insets;
            }
        });
    }

    protected void a() {
        this.adsLayout.setVisibility(View.GONE);
    }

    protected void b() {
        this.propertyPanel.setProjectFileBean(this.projectFile);
        this.propertyPanel.a(this.scId, this.viewBean);
        this.contentLayout.addView(this.propertyPanel);
    }

    protected void c() {
        Intent intent = new Intent(getApplicationContext(), ManageImageActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("sc_id", this.scId);
        startActivityForResult(intent, REQUEST_MANAGE_IMAGE);
    }

    protected void d() {
        ViewBean previous = null;
        String xmlName = this.projectFile.getXmlName();
        if ("_fab".equals(this.viewBean.id)) {
            previous = ma.a(this.scId).d(xmlName);
        } else if (this.viewBean.preId != null) {
            previous = ma.a(this.scId).e(xmlName, this.viewBean.preId);
        }
        if (previous != null) {
            lv.a(this.scId).a(xmlName, previous.clone(), this.viewBean);
            previous.copy(this.viewBean);
        } else {
            // No previous sibling: first child of a container, or a view whose preId was
            // never set (views loaded from the XML/code editor). Nothing to restore, so
            // report the edited bean itself instead of crashing on a null parent.
            previous = this.viewBean;
        }

        Intent intent = new Intent();
        intent.putExtra("view_id", this.viewBean.id);
        intent.putExtra("is_edit_image", this.isEditImage);
        intent.putExtra("bean", previous);
        setResult(RESULT_OK, intent);
        finish();
    }

    /** Drops resource references that no longer exist in the project. */
    private void e() {
        ArrayList<String> resources = ma.c(this.scId).m();

        if (resources.indexOf(this.viewBean.layout.backgroundResource) < 0) {
            this.viewBean.layout.backgroundResource = null;
            gr backgroundRow = (gr) this.contentLayout.findViewWithTag("property_background_resource");
            if (backgroundRow != null) {
                backgroundRow.setValue(this.viewBean.layout.backgroundResource);
            }
        }
        if (this.viewBean.type == 6 && resources.indexOf(this.viewBean.image.resName) < 0) {
            this.viewBean.image.resName = "default_image";
            gr imageRow = (gr) this.contentLayout.findViewWithTag("property_image");
            if (imageRow != null) {
                imageRow.setValue(this.viewBean.image.resName);
            }
        }

        Iterator<String> layoutNames = ma.b(this.scId).j().iterator();
        while (layoutNames.hasNext()) {
            for (ViewBean bean : ma.a(this.scId).a(layoutNames.next())) {
                if (bean.type == 6 && resources.indexOf(bean.image.resName) < 0) {
                    bean.image.resName = "default_image";
                    this.isEditImage = true;
                }
                if (resources.indexOf(bean.layout.backgroundResource) < 0) {
                    bean.layout.backgroundResource = null;
                    this.isEditImage = true;
                }
            }
        }

        Iterator<String> xmlNames = ma.b(this.scId).k().iterator();
        while (xmlNames.hasNext()) {
            Iterator<Map.Entry<String, ArrayList<BlockBean>>> blocks =
                    ma.a(this.scId).l(xmlNames.next()).entrySet().iterator();
            while (blocks.hasNext()) {
                for (BlockBean block : blocks.next().getValue()) {
                    if ("setImage".equals(block.opCode)) {
                        if (resources.indexOf(block.parameters.get(1)) < 0) {
                            block.parameters.set(1, "default_image");
                        }
                    } else if ("setBgResource".equals(block.opCode)
                            && resources.indexOf(block.parameters.get(1)) < 0) {
                        block.parameters.set(1, "NONE");
                    }
                }
            }
        }
    }

    // ================================================================== category rail

    class GroupAdapter extends RecyclerView.Adapter<GroupHolder> {

        @Override
        public GroupHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new GroupHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.common_category_triangle_item, parent, false));
        }

        @Override
        public void onBindViewHolder(GroupHolder holder, int position) {
            if (PropertyActivity.this.selectedCategory == position) {
                ViewCompat.animate(holder.icon)
                        .scaleX(1.1f).scaleY(1.1f)
                        .setDuration(300L)
                        .setInterpolator(new AccelerateInterpolator())
                        .start();
                holder.pointer.setVisibility(View.VISIBLE);
                ColorMatrix selected = new ColorMatrix();
                selected.setSaturation(1.0f);
                holder.icon.setColorFilter(new ColorMatrixColorFilter(selected));
                return;
            }
            ViewCompat.animate(holder.icon)
                    .scaleX(1.0f).scaleY(1.0f)
                    .setDuration(300L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            holder.pointer.setVisibility(View.GONE);
            ColorMatrix normal = new ColorMatrix();
            normal.setSaturation(0.0f);
            holder.icon.setColorFilter(new ColorMatrixColorFilter(normal));
        }

        @Override
        public int getItemCount() {
            return PropertyActivity.this.categories.size();
        }
    }

    class GroupHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        public ImageView icon;
        public TextView name;
        public View pointer;

        public GroupHolder(View view) {
            super(view);
            this.icon = (ImageView) view.findViewById(R.id.img_icon);
            this.name = (TextView) view.findViewById(R.id.tv_name);
            this.pointer = view.findViewById(R.id.pointer_left);
            this.pointer.setBackgroundResource(R.drawable.triangle_point_left_primary);
            view.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            int position = getLayoutPosition();
            if (ki.a() || position == RecyclerView.NO_POSITION
                    || position == PropertyActivity.this.selectedCategory) {
                return;
            }
            GroupAdapter adapter = (GroupAdapter) getBindingAdapter();
            if (adapter != null) {
                adapter.notifyItemChanged(PropertyActivity.this.selectedCategory);
            }
            PropertyActivity.this.selectedCategory = position;
            if (adapter != null) {
                adapter.notifyItemChanged(PropertyActivity.this.selectedCategory);
            }
            switch (PropertyActivity.this.categories.get(position).intValue()) {
                case 1:
                    PropertyActivity.this.propertyPanel.b(PropertyActivity.this.viewBean);
                    break;
                case 2:
                    PropertyActivity.this.propertyPanel.c(PropertyActivity.this.viewBean);
                    break;
                case 3:
                    PropertyActivity.this.propertyPanel.d(PropertyActivity.this.viewBean);
                    break;
                case 4:
                    PropertyActivity.this.propertyPanel.e(PropertyActivity.this.viewBean);
                    break;
                default:
                    break;
            }
        }
    }
}
