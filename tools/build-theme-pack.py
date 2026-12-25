#!/usr/bin/env python3
"""Theme pack zip builder.

Usage:
    python3 tools/build-theme-pack.py <theme_src_dir> [output_dir]

<theme_src_dir> me hona chahiye:
    theme.json
    icons/...  fonts/...  lottie/...   (optional)

Output: <output_dir>/<id>-v<version>.zip  (default output_dir = themes/packs)
Aur stdout par ready-to-paste manifest entry (sha256 + size ke saath).
"""
import hashlib
import json
import os
import sys
import zipfile


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return 1
    src = os.path.abspath(sys.argv[1])
    out_dir = os.path.abspath(sys.argv[2]) if len(sys.argv) > 2 else os.path.join(
        os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "themes", "packs")

    theme_json = os.path.join(src, "theme.json")
    if not os.path.isfile(theme_json):
        print("theme.json missing in", src)
        return 1

    with open(theme_json, "r", encoding="utf-8") as f:
        meta = json.load(f)

    tid = str(meta.get("id", "")).strip()
    version = int(meta.get("version", 1))
    name = str(meta.get("name", tid))
    if not tid:
        print("theme.json me 'id' zaroori hai")
        return 1

    os.makedirs(out_dir, exist_ok=True)
    zip_path = os.path.join(out_dir, "%s-v%d.zip" % (tid, version))

    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as z:
        for root, _dirs, files in os.walk(src):
            for fn in sorted(files):
                full = os.path.join(root, fn)
                rel = os.path.relpath(full, src).replace(os.sep, "/")
                z.write(full, rel)

    h = hashlib.sha256(open(zip_path, "rb").read()).hexdigest()
    size = os.path.getsize(zip_path)

    entry = {
        "id": tid,
        "name": name,
        "version": version,
        "description": meta.get("description", ""),
        "zip": "https://raw.githubusercontent.com/NexusTeamOfficial/BlackLogics-Open-Source/main/themes/packs/" + os.path.basename(zip_path),
        "sha256": h,
        "size": size,
    }
    print("built:", zip_path)
    print("size :", size)
    print("sha256:", h)
    print("\nManifest entry:")
    print(json.dumps(entry, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
