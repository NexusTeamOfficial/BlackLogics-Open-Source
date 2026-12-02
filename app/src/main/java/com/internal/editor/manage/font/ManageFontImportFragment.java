package com.nexusteam.internal.editor.manage.font;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.base.BasePermissionFragment;

public class ManageFontImportFragment extends BasePermissionFragment {

    private TextView previewText;

    @Override
    public void a() { }

    @Override
    public void a(int i) { }

    @Override
    public void b() { }

    @Override
    public void b(int i) { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ViewGroup root = (ViewGroup) inflater.inflate(R.layout.manage_font_import_pager_m3, container, false);
        previewText = (TextView) root.findViewById(R.id.text);
        previewText.setTypeface(Typeface.createFromFile(getArguments().getString("font_path")));
        previewText.setText(kq.a().a(getActivity(),
                R.string.design_manager_font_description_example_sentence));
        return root;
    }
}