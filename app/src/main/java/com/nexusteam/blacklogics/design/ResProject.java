package com.nexusteam.blacklogics.design;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * File-system operations that reach beyond one values file: finding references in the whole
 * project, renaming an entry in every language folder, and keeping the dark-mode
 * ({@code values-night}) twin of a colour.
 *
 * Pure java.io + {@link ResXmlDoc}, Java 7 compatible, covered by unit tests.
 */
final class ResProject {

    private ResProject() { }

    private static final int MAX_FILES = 4000;
    private static final long MAX_SIZE = 512L * 1024L;

    /** Result of a reference scan. */
    static final class Scan {
        final List<File> files = new ArrayList<File>();
        int refs;
    }

    // ------------------------------------------------------------------ reading

    static String readText(File f) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return new String(bo.toByteArray(), "UTF-8");
        } finally {
            try { in.close(); } catch (IOException ignored) { }
        }
    }

    /** Every .java and .xml file below {@code root} that is small enough to scan. */
    static List<File> textFiles(File root) {
        List<File> out = new ArrayList<File>();
        if (root == null || !root.exists()) return out;
        List<File> pending = new ArrayList<File>();
        pending.add(root);
        while (!pending.isEmpty() && out.size() < MAX_FILES) {
            File dir = pending.remove(pending.size() - 1);
            File[] kids = dir.listFiles();
            if (kids == null) continue;
            for (File f : kids) {
                if (f.isDirectory()) {
                    pending.add(f);
                    continue;
                }
                String n = f.getName().toLowerCase(Locale.US);
                if (!n.endsWith(".java") && !n.endsWith(".xml")) continue;
                if (f.length() > MAX_SIZE) continue;
                out.add(f);
            }
        }
        return out;
    }

    /** Files that reference {@code tag}/{@code name}, and how many references there are. */
    static Scan scan(File filesDir, String tag, String name) {
        Scan s = new Scan();
        for (File f : textFiles(filesDir)) {
            try {
                int n = ResTools.countRefs(readText(f), tag, name);
                if (n > 0) {
                    s.files.add(f);
                    s.refs += n;
                }
            } catch (IOException ignored) {
            }
        }
        return s;
    }

    // ------------------------------------------------------------------ folders

    static List<File> valuesFolders(File resRoot) {
        List<File> out = new ArrayList<File>();
        File[] dirs = resRoot == null ? null : resRoot.listFiles();
        if (dirs == null) return out;
        for (File d : dirs) {
            String n = d.getName();
            if (d.isDirectory() && (n.equals("values") || n.startsWith("values-"))) out.add(d);
        }
        Collections.sort(out, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return out;
    }

    private static List<File> xmlFiles(File dir) {
        List<File> out = new ArrayList<File>();
        File[] files = dir.listFiles();
        if (files == null) return out;
        for (File f : files) {
            if (f.isFile() && f.getName().toLowerCase(Locale.US).endsWith(".xml")) out.add(f);
        }
        Collections.sort(out, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return out;
    }

    /** The first entry {@code tag}/{@code name} found in a values folder, or null. */
    static ResXmlDoc.Entry findEntry(File folderDir, String tag, String name) {
        for (File f : xmlFiles(folderDir)) {
            try {
                ResXmlDoc d = ResXmlDoc.load(f);
                if (!d.isResources()) continue;
                for (ResXmlDoc.Entry e : d.entries) {
                    if (e.tag.equals(tag) && name.equals(e.name)) return e;
                }
            } catch (IOException ignored) {
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ rename

    /** Files outside {@code currentFolder} that define {@code tag}/{@code name}. */
    static List<File> otherDefinitions(File resRoot, String currentFolder, String tag, String name) {
        List<File> out = new ArrayList<File>();
        for (File dir : valuesFolders(resRoot)) {
            if (dir.getName().equals(currentFolder)) continue;
            for (File f : xmlFiles(dir)) {
                try {
                    ResXmlDoc d = ResXmlDoc.load(f);
                    if (!d.isResources()) continue;
                    for (ResXmlDoc.Entry e : d.entries) {
                        if (e.tag.equals(tag) && name.equals(e.name)) {
                            out.add(f);
                            break;
                        }
                    }
                } catch (IOException ignored) {
                }
            }
        }
        return out;
    }

    /**
     * Finishes a rename after the entry itself was renamed in {@code currentFolder}: renames it in
     * every other values folder (languages, night) and, when asked, rewrites every reference in
     * the project's java and xml files.
     */
    static void renameElsewhere(File resRoot, String currentFolder, String tag, String oldName,
                                String newName, boolean updateRefs, File filesDir) throws IOException {
        for (File f : otherDefinitions(resRoot, currentFolder, tag, oldName)) {
            ResXmlDoc d = ResXmlDoc.load(f);
            List<ResXmlDoc.Change> changes = new ArrayList<ResXmlDoc.Change>();
            for (ResXmlDoc.Entry e : d.entries) {
                if (e.tag.equals(tag) && oldName.equals(e.name)) {
                    ResXmlDoc.Draft dr = e.draft();
                    dr.name = newName;
                    changes.add(new ResXmlDoc.Change(e, dr));
                }
            }
            d.applyAll(changes);
            d.save();
        }
        if (!updateRefs) return;
        for (File f : textFiles(filesDir)) {
            String t = readText(f);
            String r = ResTools.renameRefs(t, tag, oldName, newName);
            if (!r.equals(t)) ResXmlDoc.write(f, r);
        }
    }

    // ------------------------------------------------------------------ night colours

    /** Files {@link #setNight} may touch, for the undo snapshot. */
    static List<File> nightFiles(File resRoot, String fileName, String tag, String oldName) {
        List<File> out = new ArrayList<File>();
        File night = new File(resRoot, "values-night");
        ResXmlDoc.Entry e = findEntry(night, tag, oldName);
        if (e != null) out.add(e.doc.file);
        File target = new File(night, fileName);
        if (!out.contains(target)) out.add(target);
        return out;
    }

    /**
     * Keeps the {@code values-night} twin of an entry in step.
     *
     * @param value the dark value, or null to remove the twin
     */
    static void setNight(File resRoot, String fileName, String tag, String oldName, String newName,
                         String value) throws IOException {
        File night = new File(resRoot, "values-night");
        ResXmlDoc.Entry e = findEntry(night, tag, oldName);
        if (value == null) {
            if (e == null) return;
            ResXmlDoc d = e.doc;
            d.remove(Collections.singletonList(e));
            d.save();
            return;
        }
        if (e != null) {
            ResXmlDoc d = e.doc;
            ResXmlDoc.Draft dr = e.draft();
            dr.name = newName;
            dr.value = value;
            d.apply(e, dr);
            d.save();
            return;
        }
        File f = new File(night, fileName);
        ResXmlDoc d = f.exists() ? ResXmlDoc.load(f) : ResXmlDoc.blank(f);
        ResXmlDoc.Draft dr = new ResXmlDoc.Draft();
        dr.tag = tag;
        dr.name = newName;
        dr.value = value;
        d.append(dr);
        d.save();
    }
}
