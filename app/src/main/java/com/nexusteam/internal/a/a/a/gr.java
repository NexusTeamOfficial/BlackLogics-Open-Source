package com.nexusteam.internal;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.*;
import androidx.core.content.FileProvider;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.Key;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.blacklogics.R;
import java.io.File;
import java.util.ArrayList;

public class gr extends RelativeLayout implements View.OnClickListener {
    private String f226a, b, c;
    private boolean d=false;
    private TextView e,f;
    private ImageView g,h;
    private RadioGroup i;
    public RadioButton selectedButton;
    private LinearLayout j;
    private View k,l;
    private int m;
    private gi n;

    public gr(Context context, boolean z, String str, boolean z2){
        super(context);
        f226a=str;
        init(context,z,z2);
    }

    private void init(Context c, boolean z, boolean z2){
        kp.a(c,this,R.layout.property_resource_item);
        e=findViewById(R.id.tv_name);
        f=findViewById(R.id.tv_value);
        g=findViewById(R.id.view_image);
        h=findViewById(R.id.img_left_icon);
        k=findViewById(R.id.property_item);
        l=findViewById(R.id.property_menu_item);
        d=z2;
        if(z){
            setOnClickListener(this);
            setSoundEffectsEnabled(true);
        }
    }

    public void setOrientationItem(int i2){
        k.setVisibility(i2==0?GONE:VISIBLE);
        l.setVisibility(i2==0?VISIBLE:GONE);
    }

    public void setKey(String str){
        b=str;
        int id=getResources().getIdentifier(str,"string",getContext().getPackageName());
        if(id>0){
            e.setText(kq.a().a(getResources(),id));
            if("property_image".equals(str)) m=R.drawable.ic_picture_48dp;
            else if("property_background_resource".equals(str)) m=R.drawable.variation_48;
            if(l.getVisibility()==VISIBLE){
                ((ImageView)findViewById(R.id.img_icon)).setImageResource(m);
                ((TextView)findViewById(R.id.tv_title)).setText(kq.a().a(getContext(),id));
            } else h.setImageResource(m);
        }
    }

    public String getKey(){return b;}

    public void setValue(String str){
        c=str;
        if(str==null||"NONE".equalsIgnoreCase(str)){
            f.setText("NONE");
            g.setImageDrawable(null);
            g.setBackgroundColor(0xFFFFFF);
            return;
        }
        f.setText(str);
        g.setBackgroundColor(0x00000000);
        // one preview path for the row and the list: project file / vector / app drawable
        previewThumb(g, str);
    }

    /**
     * Project drawables that are XML (vector, shape, selector ...) cannot be decoded as a bitmap and
     * are not app resources either - the picker showed the generic "picture" icon for them. The
     * resolver renders the real drawable.
     */
    private boolean bindProjectDrawable(ImageView target, String resName) {
        if (target == null || resName == null) return false;
        try {
            android.graphics.drawable.Drawable d =
                    com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(getContext(), resName);
            if (d != null) {
                target.setImageDrawable(d);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private boolean isXmlOrResource(String name) {
        try {
            if (ma.c(f226a).a(name) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) return true;
            String path = ma.c(f226a).b(name);
            return path != null && path.toLowerCase(java.util.Locale.US).endsWith(".xml");
        } catch (Throwable t) {
            return false;
        }
    }

    /** Load project image into ImageView — kh first (reliable), Glide fallback. */
    private void loadThumb(ImageView target, String resName) {
        if (target == null || resName == null) return;
        try {
            String xmlPath = ma.c(f226a).b(resName);
            if (xmlPath != null && xmlPath.toLowerCase(java.util.Locale.US).endsWith(".xml")
                    && bindProjectDrawable(target, resName)) return;
        } catch (Throwable ignored) {}
        String path = null;
        try {
            path = ma.c(f226a).b(resName);
        } catch (Throwable ignored) {}
        if (path == null || path.length() == 0) {
            int rid = getContext().getResources().getIdentifier(resName, "drawable", getContext().getPackageName());
            if (rid != 0) target.setImageResource(rid);
            else target.setImageResource(R.drawable.ic_remove_grey600_24dp);
            return;
        }
        File file = new File(path);
        // 1) kh direct decode (same as Edit Image / Image Manager fix)
        try {
            if (file.exists()) {
                android.graphics.Bitmap bmp = kh.a(path, 256, 256);
                if (bmp != null && !bmp.isRecycled()) {
                    target.setImageBitmap(bmp);
                    return;
                }
            }
        } catch (Throwable ignored) {}
        // 2) Glide File model
        try {
            if (file.exists()) {
                Glide.with(getContext()).load(file).signature(mb.b())
                        .error(R.drawable.ic_remove_grey600_24dp).into(target);
                return;
            }
        } catch (Throwable ignored) {}
        // 3) drawable resource fallback
        int rid = getContext().getResources().getIdentifier(resName, "drawable", getContext().getPackageName());
        if (rid != 0) target.setImageResource(rid);
        else target.setImageResource(R.drawable.ic_remove_grey600_24dp);
    }

    /**
     * Real thumbnail for one entry of the list. Before this, a project PNG / android.R icon fell
     * through to the generic "picture" icon because the app-resource lookup ran first.
     */
    private void previewThumb(ImageView iv, String item) {
        if ("default_image".equalsIgnoreCase(item)) {
            int rid = getContext().getResources().getIdentifier("default_image", "drawable", getContext().getPackageName());
            iv.setImageResource(rid != 0 ? rid : R.drawable.default_image);
            return;
        }
        // the saved name may be lower case while the project keeps "heartView"
        String name = com.nexusteam.internal.ResourceResolver.projectResourceName(item);
        // 1) project resource: png / jpg decoded from disk, or vector / shape / selector xml rendered
        try {
            String path = ma.c(f226a).b(name);
            if (path != null && path.length() > 0) {
                if (path.toLowerCase(java.util.Locale.US).endsWith(".xml")) {
                    if (bindProjectDrawable(iv, name)) return;
                } else if (new File(path).exists()) {
                    android.graphics.Bitmap bmp = kh.a(path, 128, 128);
                    if (bmp != null && !bmp.isRecycled()) { iv.setImageBitmap(bmp); return; }
                }
            }
        } catch (Throwable ignored) {}
        // 2) the app's own drawable, then the platform ones (icon_3d_rotation lives in "android")
        int rid = getContext().getResources().getIdentifier(item, "drawable", getContext().getPackageName());
        if (rid != 0) { iv.setImageResource(rid); return; }
        int aid = getContext().getResources().getIdentifier(item, "drawable", "android");
        if (aid != 0) { iv.setImageResource(aid); return; }
        iv.setImageResource(R.drawable.ic_picture_48dp);
    }

    public String getValue(){return c;}
    public void setOnPropertyValueChangeListener(gi giVar){n=giVar;}

    @Override public void onClick(View v){if(!ki.a()) showDialog();}

    private void showDialog(){
        final com.nexusteam.internal.kd dialog=new com.nexusteam.internal.kd((Activity)getContext());
        dialog.a(e.getText().toString());
        dialog.a(m);
        View view=kp.a(getContext(),R.layout.property_popup_selector_color);
        final ScrollView scrollView=view.findViewById(R.id.scroll_view);
        i=view.findViewById(R.id.rg);
        j=view.findViewById(R.id.content);
        ArrayList<String> items=ma.c(f226a).m();
        if(ff.a(f226a)||ff.b(f226a)) items.add(0,d?"default_image":"NONE");
        selectedButton=null;

        for(final String item:items){
            final RadioButton rb=new RadioButton(getContext());
            rb.setText("");
            rb.setTag(item);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,(int)(kp.a(getContext(),1f)*60));
            rb.setGravity(19);
            rb.setLayoutParams(lp);
            i.addView(rb);
            // Tapping the RADIO (not the row) never updated c, so Select wrote the previous value —
            // choosing default_image then applied NONE and the widget went blank.
            rb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) c = item;
                }
            });
            if(item.equals(c)){rb.setChecked(true); selectedButton=rb;}

            final LinearLayout entry=new LinearLayout(getContext());
            entry.setLayoutParams(new LinearLayout.LayoutParams(-1,(int)(60*kp.a(getContext(),1f))));
            entry.setGravity(19);
            entry.setOrientation(0);

            TextView tv=new TextView(getContext());
            LinearLayout.LayoutParams tvlp=new LinearLayout.LayoutParams(0,-2,1f);
            tvlp.rightMargin=(int)(8*kp.a(getContext(),1f));
            tv.setLayoutParams(tvlp);
            tv.setText(item);
            entry.addView(tv);

            ImageView iv=new ImageView(getContext());
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            int sz=(int)(48*kp.a(getContext(),1f));
            iv.setLayoutParams(new LinearLayout.LayoutParams(sz,sz));

            if (!"NONE".equalsIgnoreCase(item)) previewThumb(iv, item);
            iv.setBackgroundResource(R.drawable.bg_outline);
            entry.addView(iv);


            entry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    rb.setChecked(true);
                    c=item;
                }
            });

            j.addView(entry);
        }

        if(selectedButton==null && i.getChildCount()>0){
            selectedButton=(RadioButton)i.getChildAt(0);
            selectedButton.setChecked(true);
        }

        dialog.a(view);


        dialog.a(kq.a().a(getContext(),R.string.common_word_select), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Apply selected resource name to property (was only updating title TextView)
                String chosen = c;
                if (chosen == null || chosen.length() == 0) {
                    chosen = "NONE";
                }
                setValue(chosen);
                if (n != null) {
                    n.a(b, chosen);
                }
                dialog.dismiss();
            }
        });


        dialog.b(kq.a().a(getContext(),R.string.common_word_cancel), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });


        dialog.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface dialogInterface) {
                if(selectedButton!=null){
                    scrollView.post(new Runnable() {
                        @Override
                        public void run() {
                            scrollView.smoothScrollTo(0, selectedButton.getTop());
                        }
                    });
                }
            }
        });

        dialog.show();
    }
}
