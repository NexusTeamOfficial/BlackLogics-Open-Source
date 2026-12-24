package com.nexusteam.blacklogics.design;

import com.nexusteam.blacklogics.R;

/**
 * Array Manager: edits every {@code <string-array>, <integer-array> and <array>} element of every values[-xx] XML file.
 *
 * <p>Reads and writes
 * {@code /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/files/resource/values[-xx]/}.
 * Everything else in those files is left untouched.
 *
 * <p>Intent extras: {@code sc_id} (required), {@code res_dir} (optional resource folder).
 * Configuration lives in {@link ResManagerCatalog.Type#ARRAY}.
 *
 * @see ResManagerActivity
 * @see ResXmlDoc
 */
public class ArrayManagerActivity extends ResManagerActivity {

    private static final ResManagerCatalog.Type TYPE = ResManagerCatalog.Type.ARRAY;

    @Override protected String[] resTags() { return TYPE.tags(); }

    @Override protected int titleRes() { return TYPE.titleRes(); }

    @Override protected int newLabelRes() { return TYPE.newLabelRes(); }

    @Override protected int iconRes() { return TYPE.iconRes(); }

    @Override protected String defaultFile() { return TYPE.defaultFile(); }

    @Override protected String defaultValue() { return TYPE.defaultValue(); }

    @Override protected String kindName() { return getString(TYPE.kindRes()); }

    @Override protected int groupMode() { return MODE_ARRAY; }
}
