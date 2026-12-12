"""Validate authored guidebook references and all translated navigation links.

With a compatible Fabric build, runDatagen -PwithModonomicon=<version ID> also checks the book codecs.
"""
import json
import re
import struct
import zlib
from pathlib import Path

root = Path(__file__).resolve().parents[1] / "src/main/resources"
book = root / "data/adorablehamsterpets/modonomicon/books/hamster_tips_guide_book"
entries = {p.relative_to(book / "entries").with_suffix("").as_posix(): json.loads(p.read_text(encoding="utf-8"))
           for p in (book / "entries").rglob("*.json")}
categories = {p.stem for p in (book / "categories").glob("*.json")}
languages = {p.stem: json.loads(p.read_text(encoding="utf-8"))
             for p in (root / "assets/adorablehamsterpets/lang").glob("*.json")}
english = languages["en_us_base"]
macros = {"BASE_PALETTES", "WILD_OVERLAYS", "TOTAL_WILD_VARIANTS", "TOTAL_WILD_PLUS_BREEDING_SAMPLE_VARIANTS",
          "TOTAL_POSSIBLE_VARIANTS", "LURE_ITEM", "PACIFIST_ITEM", "NEUTRAL_ITEM", "MENACE_ITEM", "RESURRECTION_TRIBUTE",
          "KEY_SNEAK", "KEY_THROW"}
links = 0
images = set()


def validate_png(path):
    """Check the actual PNG bytes, including checksums and compressed pixel data."""
    data = path.read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", path
    offset = 8
    pixels = bytearray()
    width = height = 0
    ended = False
    while offset < len(data):
        size = struct.unpack_from(">I", data, offset)[0]
        kind = data[offset + 4:offset + 8]
        payload = data[offset + 8:offset + 8 + size]
        checksum = struct.unpack_from(">I", data, offset + 8 + size)[0]
        assert zlib.crc32(kind + payload) == checksum, (path, kind)
        if kind == b"IHDR":
            width, height = struct.unpack_from(">II", payload)
        elif kind == b"IDAT":
            pixels.extend(payload)
        elif kind == b"IEND":
            ended = True
        offset += size + 12
    assert ended and offset == len(data) and width > 0 and height > 0, path
    assert zlib.decompress(pixels), path
    return width, height


for locale, translations in languages.items():
    for key, text in translations.items():
        if not key.startswith("book."):
            continue
        assert "$(" not in text, (locale, key, "Patchouli token")
        assert "\\" not in text, (locale, key, "literal backslash instead of Markdown line break")
        # Modonomicon 2.15.0 replaces soft breaks with spaces. A single break
        # must have two trailing spaces; blank lines delimit paragraphs.
        lines = text.split("\n")
        for line, following in zip(lines, lines[1:]):
            assert not line or not following or line.endswith("  "), (locale, key, "soft line break")
        assert not re.search(r'\[\s*\[#\]', text), (locale, key, "nested color and navigation links")
        assert "<t>" not in text and "</t>" not in text, (locale, key, "unsupported translation tags")
        assert not re.search(r'</>|<(?:b|i|u|dark_green|dark_aqua|dark_purple|light_gray|red|gold)>', text), (locale, key, "old style")
        for macro in re.findall(r'\[\{\}\]\(([^)]+)\)', text):
            assert macro in macros, (locale, key, macro)
        for kind, target in re.findall(r'\]\((entry|category)://([^)]*)\)', text):
            path, _, anchor = target.partition("@")
            if kind == "category":
                assert path in categories, (locale, key, target)
            else:
                assert path in entries, (locale, key, target)
                if anchor:
                    assert anchor in {p["id"] for p in entries[path]["pages"]}, (locale, key, target)
            links += 1

for name, entry in entries.items():
    for page in entry["pages"]:
        if page["type"] == "modonomicon:text" and page.get("title"):
            assert page.get("show_title_separator") is True, (name, page["id"], "title spacing")
        for field in ("title", "title1", "title2", "text"):
            value = page.get(field, "")
            if value.startswith("book."):
                assert value in english, (name, field, value)
        for image in page.get("images", []):
            namespace, path = image.split(":", 1)
            image_path = root / "assets" / namespace / path
            assert image_path.is_file(), (name, image)
            width, height = validate_png(image_path)
            images.add(image)
            assert width == height, (name, image, "square display requires square texture")
            if path.startswith("textures/guidebook/"):
                # Original artwork occupies the upper-left 200 pixels of a
                # 256-pixel texture. Legacy UVs retain its intended framing.
                assert (width, height) == (256, 256) and page.get("use_legacy_rendering") is True, (name, image)
            else:
                assert page.get("display_mode") == "small" and not page.get("use_legacy_rendering", False), (name, image)

assert len(categories) == 7 and len(entries) == 36
chinese = languages["zh_cn"]
assert not english.keys() - chinese.keys(), ("missing Chinese translations", english.keys() - chinese.keys())
for key, text in english.items():
    # Command syntax and proper names may intentionally stay in English.
    if key.startswith(("item.", "block.", "entity.", "book.")) and not text.startswith(("/", "_", "...")):
        assert chinese[key] != text or re.search(r'[\u4e00-\u9fff]', chinese[key]), (key, "untranslated Chinese text")
    if key.startswith(("message.", "tooltip.", "command.")):
        assert re.findall(r'%(?:\d+\$)?[sd]', text) == re.findall(r'%(?:\d+\$)?[sd]', chinese[key]), (key, "translation placeholders")
command_keys = set()
for source in (root.parent / "java").rglob("*.java"):
    code = source.read_text(encoding="utf-8")
    command_keys.update(re.findall(r'"(command\.adorablehamsterpets\.[^"]+)"', code))
    if source.parent.name == "command":
        assert "Component.literal(" not in code, (source, "hardcoded command feedback")
assert command_keys <= english.keys(), ("missing command translations", command_keys - english.keys())
assert sum(len(entry["pages"]) for entry in entries.values()) == 146
print(f"Guidebook references PASS: 7 categories, 36 entries, 146 pages, {len(languages)} languages, {links} links")
print(f"Guidebook layout PASS: hard line breaks, title spacing, {len(images)} valid PNG textures and image framing")
print(f"Chinese coverage PASS: {len(english)} base keys, {len(command_keys)} command keys, matching message placeholders")
