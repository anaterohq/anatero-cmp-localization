"""Builds the tiny fonts the language menu draws its non-Latin names with.

Usage: python scripts/make-language-name-fonts.py [<font dir>]

On web, Compose has no font for Chinese, Japanese, Hindi, Arabic or Hebrew until it downloads one, and the full
Noto fonts this library ships for web weigh 112 KB to 8.3 MB. The menu only ever shows five words in those
scripts, so it gets fonts holding just their glyphs (and the shaping rules that join them), a few KB each, which
load with the header. Each language name stays in its own script, so people can find theirs.

<font dir> holds the Noto fonts to cut them from: by default this library's own web fonts.

Needs fontTools (pip install fonttools). Rerun it when AppLanguage.nativeName changes or a language joins.

Writes localization/src/commonMain/composeResources/font/language_names_*, read by rememberNativeNameFonts().
"""
import os
import sys

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEFAULT_FONTS = os.path.join(ROOT, "localization/src/wasmJsMain/composeResources/font")
OUT = os.path.join(ROOT, "localization/src/commonMain/composeResources/font")

# AppLanguage.nativeName for each script, and the font it comes from. 中文 takes the Japanese font, which has its
# characters, so the menu needs one CJK font rather than two.
FONTS = [
    ("language_names_cjk.otf", "noto_sans_jp.otf", "中文日本語"),
    ("language_names_devanagari.ttf", "noto_sans_devanagari.ttf", "हिन्दी"),
    ("language_names_arabic.ttf", "noto_sans_arabic.ttf", "العربية"),
    ("language_names_hebrew.ttf", "noto_sans_hebrew.ttf", "עברית"),
]

# Menu items use Material's labelLarge, SemiBold in most apps' themes: variable fonts are frozen at that weight. The
# CJK font is a single Regular, which Compose emboldens like any other.
WEIGHT = 600


def build(out_name: str, source: str, text: str) -> None:
    font = TTFont(source)
    options = subset.Options()
    options.hinting = False
    options.desubroutinize = True
    options.name_IDs = [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 13, 14]
    options.drop_tables += ["DSIG"]
    subsetter = subset.Subsetter(options)
    subsetter.populate(text=text)
    subsetter.subset(font)
    if "fvar" in font:
        axes = {axis.axisTag: axis.defaultValue for axis in font["fvar"].axes}
        axes["wght"] = WEIGHT
        font = instantiateVariableFont(font, axes)
    path = os.path.join(OUT, out_name)
    font.save(path)
    print(f"{out_name}: {os.path.getsize(path):,} bytes, {text}")


def main() -> None:
    fonts = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_FONTS
    os.makedirs(OUT, exist_ok=True)
    for out_name, source, text in FONTS:
        build(out_name, os.path.join(fonts, source), text)


if __name__ == "__main__":
    main()
