package com.nexusteam.blacklogics.design;

import com.nexusteam.blacklogics.R;

/**
 * Dimension Manager: edits every {@code <dimen>} element of every values[-xx] XML file.
 *
 * <p>Reads and writes
 * {@code /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/files/resource/values[-xx]/}.
 * Everything else in those files is left untouched.
 *
 * <p>Intent extras: {@code sc_id} (required), {@code res_dir} (optional resource folder).
 * Configuration lives in {@link ResManagerCatalog.Type#DIMEN}.
 *
 * @see ResManagerActivity
 * @see ResXmlDoc
 */
public class DimenManagerActivity extends ResManagerActivity {

    private static final ResManagerCatalog.Type TYPE = ResManagerCatalog.Type.DIMEN;

    @Override protected String[] resTags() { return TYPE.tags(); }

    @Override protected int titleRes() { return TYPE.titleRes(); }

    @Override protected int newLabelRes() { return TYPE.newLabelRes(); }

    @Override protected int iconRes() { return TYPE.iconRes(); }

    @Override protected String defaultFile() { return TYPE.defaultFile(); }

    @Override protected String defaultValue() { return TYPE.defaultValue(); }

    @Override protected String kindName() { return getString(TYPE.kindRes()); }
}
