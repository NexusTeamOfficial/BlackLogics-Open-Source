package com.nexusteam.internal.editor;

import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.internal.beans.BlockBean;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Stores the custom blocks a project has actually used, and can put selected ones back into the
 * main custom-block palette file.
 *
 * <p>Paths:
 * <ul>
 *   <li>per project: {@code /storage/emulated/0/.blacklogics/data/<sc_id>/custom_blocks/used.json}</li>
 *   <li>palette:     {@code /storage/emulated/0/.blacklogics/resources/block/My Block/block.json}</li>
 * </ul>
 *
 * <p>Both files hold the same entry shape as the palette JSON:
 * {@code {code, type, spec, name, palette, color}} — the used file additionally keeps
 * {@code typeName, count, lastUsed, originalId}.
 */
public final class CustomBlockStore {

	public static final String ROOT = "/storage/emulated/0/.blacklogics";
	/** Same path the palette reads (LogicEditorBase.BLOCK_PATH). */
	public static final String MAIN_BLOCKS = ROOT + "/resources/block/My Block/block.json";

	private CustomBlockStore() {
	}

	public static String usedDir(String scId) {
		return ROOT + "/data/" + (scId == null ? "" : scId) + "/custom_blocks";
	}

	/** Block DNA only (spec/type/code/name/palette/color) — no parameter values, no external data. */
	public static String usedPath(String scId) {
		return usedDir(scId) + "/custom_blocks.json";
	}

	/** Records one use of a custom block (called when such a block is added to a screen). */
	public static synchronized void record(String scId, BlockBean bean) {
		if (scId == null || scId.length() == 0 || bean == null) return;
		String spec = bean.spec == null ? "" : bean.spec;
		if (spec.length() == 0) return;
		try {
			FileUtil.makeDir(usedDir(scId));
			JSONObject root = readRoot(scId);
			JSONArray used = root.optJSONArray(CATEGORY);
			if (used == null) {
				used = new JSONArray();
				root.put(CATEGORY, used);
			}
			JSONObject found = null;
			for (int i = 0; i < used.length(); i++) {
				JSONObject o = used.optJSONObject(i);
				if (o != null && spec.equals(entrySpec(o))) {
					found = o;
					break;
				}
			}
			if (found == null) {
				found = new JSONObject();
				found.put("id", "blk_" + java.util.UUID.randomUUID().toString());
				// "views" is the key CustomBlocksDialog reads; "spec" kept for older readers.
				found.put("views", spec);
				found.put("spec", spec);
				found.put("type", bean.type == null ? "" : bean.type);
				found.put("typeName", bean.typeName == null ? "" : bean.typeName);
				// The bean only carries the opcode; the real java code lives in the palette file.
				String code = bean.opCode == null ? "" : bean.opCode;
				String fromMain = codeFromMain(spec);
				if (fromMain.length() > 0) code = fromMain;
				found.put("code", code);
				found.put("color", String.format("#%06X", 0xFFFFFF & bean.color));
				found.put("tty", "");
				found.put("originalId", bean.originalId);
				found.put("count", 0);
				found.put("name", displayName(spec));
				used.put(found);
			}
			found.put("count", found.optInt("count", 0) + 1);
			found.put("lastUsed", System.currentTimeMillis());
			FileUtil.writeFile(usedPath(scId), root.toString());
		} catch (Throwable ignore) {
		}
	}

	/**
	 * All entries of the project's custom block file.
	 *
	 * <p>The file is shared with CustomBlocksDialog, which stores it as
	 * {@code {"My Blocks":[ ... ]}} — so a category object is flattened here. A plain array is
	 * also accepted, in case an older build wrote one.
	 */
	public static JSONArray readUsed(String scId) {
		JSONArray out = new JSONArray();
		try {
			String path = usedPath(scId);
			if (!FileUtil.isExistFile(path)) {
				// older builds wrote /data/<sc_id>/cusblock.json
				String legacy = ROOT + "/data/" + scId + "/cusblock.json";
				if (!FileUtil.isExistFile(legacy)) return out;
				path = legacy;
			}
			String raw = FileUtil.readFile(path);
			if (raw == null || raw.trim().length() == 0) return out;
			String trimmed = raw.trim();
			if (trimmed.startsWith("[")) {
				JSONArray parsed = new JSONArray(trimmed);
				for (int i = 0; i < parsed.length(); i++) {
					JSONObject o = parsed.optJSONObject(i);
					if (o != null) out.put(o);
				}
				return out;
			}
			JSONObject root = new JSONObject(trimmed);
			java.util.Iterator<String> keys = root.keys();
			while (keys.hasNext()) {
				JSONArray array = root.optJSONArray(keys.next());
				if (array == null) continue;
				for (int i = 0; i < array.length(); i++) {
					JSONObject o = array.optJSONObject(i);
					if (o != null) out.put(o);
				}
			}
		} catch (Throwable ignore) {
		}
		return out;
	}

	/** Where the palette list may live (first one that exists wins). */
	public static final String[] PALETTE_CANDIDATES = new String[] {
			ROOT + "/resources/block/My Block/palette.json",
			ROOT + "/resources/My Block/palette.json",
	};

	/** Full path of the palette list, or null. */
	public static String findPaletteJson() {
		for (int i = 0; i < PALETTE_CANDIDATES.length; i++) {
			try {
				if (FileUtil.isExistFile(PALETTE_CANDIDATES[i])) return PALETTE_CANDIDATES[i];
			} catch (Throwable ignore) {
			}
		}
		return null;
	}

	/**
	 * The palette categories as written by the editor:
	 * {@code [{"color":"#FF9C27B0","name":"Floating New2"}, …]}.
	 * The index in this array is the {@code palette} value stored on each block.
	 */
	public static JSONArray readPalettes() {
		JSONArray out = new JSONArray();
		try {
			String path = findPaletteJson();
			if (path == null) return out;
			String raw = FileUtil.readFile(path);
			if (raw == null || raw.trim().length() == 0) return out;
			JSONArray parsed = new JSONArray(raw.trim());
			for (int i = 0; i < parsed.length(); i++) {
				JSONObject o = parsed.optJSONObject(i);
				if (o != null) out.put(o);
			}
		} catch (Throwable ignore) {
		}
		return out;
	}

	/** block.json that sits next to the palette list (falls back to the editor's path). */
	public static String blocksPath() {
		String palettePath = findPaletteJson();
		if (palettePath != null) {
			int cut = palettePath.lastIndexOf('/');
			if (cut > 0) return palettePath.substring(0, cut) + "/block.json";
		}
		return MAIN_BLOCKS;
	}

	/** Category name used by CustomBlocksDialog ("My Blocks"). */
	public static final String CATEGORY = "My Blocks";

	private static JSONObject readRoot(String scId) {
		JSONObject root = new JSONObject();
		try {
			String path = usedPath(scId);
			if (!FileUtil.isExistFile(path)) return root;
			String raw = FileUtil.readFile(path);
			if (raw == null || raw.trim().length() == 0) return root;
			String trimmed = raw.trim();
			if (trimmed.startsWith("{")) {
				return new JSONObject(trimmed);
			}
			// flat array from an older build → wrap it
			root.put(CATEGORY, new JSONArray(trimmed));
		} catch (Throwable ignore) {
		}
		return root;
	}

	/** An entry's spec, whichever key the writer used. */
	private static String entrySpec(JSONObject o) {
		if (o == null) return "";
		String v = o.optString("views", "");
		if (v.length() == 0) v = o.optString("spec", "");
		return v;
	}

	public static JSONArray readMain() {
		return readMain(blocksPath());
	}

	public static JSONArray readMain(String path) {
		JSONArray out = new JSONArray();
		try {
			if (path == null || !FileUtil.isExistFile(path)) return out;
			String raw = FileUtil.readFile(path);
			if (raw == null || raw.trim().length() == 0) return out;
			JSONArray parsed = new JSONArray(raw);
			for (int i = 0; i < parsed.length(); i++) {
				JSONObject o = parsed.optJSONObject(i);
				if (o != null) out.put(o);
			}
		} catch (Throwable ignore) {
		}
		return out;
	}

	/** Looks up the java code of a spec in the palette file (used when the bean has none). */
	public static String codeFromMain(String spec) {
		if (spec == null || spec.length() == 0) return "";
		try {
			JSONArray main = readMain();
			for (int i = 0; i < main.length(); i++) {
				JSONObject o = main.optJSONObject(i);
				if (o == null) continue;
				if (spec.equals(o.optString("spec"))) {
					return o.optString("code", "");
				}
			}
		} catch (Throwable ignore) {
		}
		return "";
	}

	/**
	 * Adds the selected blocks to the palette file under {@code paletteIndex}.
	 *
	 * @return how many blocks were newly added (duplicates by spec+name are skipped)
	 */
	public static synchronized int appendToMain(JSONArray selected, int paletteIndex) {
		int added = 0;
		if (selected == null) return 0;
		try {
			String target = blocksPath();
			int cut = target.lastIndexOf('/');
			if (cut > 0) FileUtil.makeDir(target.substring(0, cut));
			JSONArray main = readMain(target);
			for (int i = 0; i < selected.length(); i++) {
				JSONObject src = selected.optJSONObject(i);
				if (src == null) continue;
				String spec = entrySpec(src);
				String name = src.optString("name", displayName(spec));
				boolean exists = false;
				for (int j = 0; j < main.length(); j++) {
					JSONObject o = main.optJSONObject(j);
					if (o == null) continue;
					if (spec.equals(o.optString("spec")) && name.equals(o.optString("name"))) {
						exists = true;
						break;
					}
				}
				if (exists) continue;
				JSONObject out = new JSONObject();
				String code = src.optString("code", "");
				if (code.length() == 0) {
					// fall back to the code already stored for this spec in the palette file
					String fromMain = codeFromMain(spec);
					if (fromMain.length() > 0) code = fromMain;
				}
				out.put("code", code);
				out.put("type", src.optString("type", " "));
				out.put("spec", spec);
				out.put("name", name);
				out.put("palette", paletteIndex);
				out.put("color", src.optInt("color", 0));
				main.put(out);
				added++;
			}
			if (added > 0) {
				FileUtil.writeFile(target, main.toString());
			}
		} catch (Throwable ignore) {
		}
		return added;
	}

	/**
	 * Adds/updates blocks in the project file ({@code {"My Blocks":[…]}}).
	 * Used by CustomBlocksDialog's import; matches by id, then by spec.
	 *
	 * @return how many entries were written
	 */
	public static synchronized int upsertProjectBlocks(String scId, JSONArray entries) {
		if (scId == null || scId.length() == 0 || entries == null) return 0;
		int written = 0;
		try {
			FileUtil.makeDir(usedDir(scId));
			JSONObject root = readRoot(scId);
			JSONArray array = root.optJSONArray(CATEGORY);
			if (array == null) {
				array = new JSONArray();
				root.put(CATEGORY, array);
			}
			for (int i = 0; i < entries.length(); i++) {
				JSONObject src = entries.optJSONObject(i);
				if (src == null) continue;
				String id = src.optString("id", "");
				String spec = entrySpec(src);
				int found = -1;
				for (int j = 0; j < array.length(); j++) {
					JSONObject o = array.optJSONObject(j);
					if (o == null) continue;
					boolean sameId = id.length() > 0 && id.equals(o.optString("id"));
					boolean sameSpec = spec.length() > 0 && spec.equals(entrySpec(o));
					if (sameId || sameSpec) {
						found = j;
						break;
					}
				}
				if (found >= 0) {
					array.put(found, src);
				} else {
					array.put(src);
				}
				written++;
			}
			FileUtil.writeFile(usedPath(scId), root.toString());
		} catch (Throwable ignore) {
		}
		return written;
	}

	/** "setText %s" → "setText" so the list has something readable. */
	public static String displayName(String spec) {
		if (spec == null) return "";
		String s = spec.trim();
		StringBuilder out = new StringBuilder();
		for (String part : s.split(" ")) {
			if (part.length() == 0) continue;
			if (part.charAt(0) == '%') continue;
			if (out.length() > 0) out.append(' ');
			out.append(part);
		}
		String name = out.toString().trim();
		return name.length() == 0 ? s : name;
	}
}
