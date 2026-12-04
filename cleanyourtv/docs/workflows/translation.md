# Workflow: Add or fix a launcher translation

**When to use this:** a new launcher language, or strings missing from existing ones.

1. Create `launcher/app/src/main/res/values-<qualifier>/strings.xml` and translate every string in
   `launcher/app/src/main/res/values/strings.xml`, skipping the ones marked `translatable="false"`. Keep
   placeholders (`%1$s`, `%d`) and XML escapes intact: `tests/test_string_format_arguments.py` reads every
   locale string against the English one, and a specifier that moved or changed letter
   (`%1$d` written `%1$s` for a count) is an `IllegalFormatConversionException` on the line that draws the
   row, on a TV set to that language and nowhere else - the row never appears and the build stays green.
   The folder suffix is the qualifier Android reads:
   `de` for a language, `zh-rCN` for a language with a region, or the BCP-47 form the tree also uses,
   `b+sr+Latn`, for a language with a script (`values-sr-Latn` is not a folder it reads).
2. A language may also need one of the other files `values/` carries. Add it only when `values/` has the
   same file, and only the names that file defines: `tests/test_translation_recipe_files.py` holds both.
   - `bools.xml`: `date_single_line` false when the language's weekday and month names do not fit on one
     line (`values-de`, `values-es`, `values-b+es+419`, `values-ast`, `values-pt`, `values-ru`,
     `values-uk` and `values-hu` set it), and `rtl_app_grid`/`rtl_menu_bar` true for a right-to-left language
     (`values-iw`).
   - `fonts.xml`: point `font_body`, `font_regular` and the other `font_*` at the system families when the
     bundled Outfit has no glyphs for the language's letters (`values-vi`, #833).
   - `lunar.xml`: the lunar date format, the leap-month wording and the stem and branch names, for a
     language that names them itself (`values-zh-rCN`, `values-zh-rTW`, `values-vi`, `values-ko`). Keep
     `lunar_stems` at ten items and `lunar_branches` at twelve: `Lunar.java` indexes both by position,
     so a short list crashes the launcher on a TV running that language and nothing anywhere else.
3. Add the locale to `launcher/app/src/main/res/xml/locales_config.xml`, in the tag form: a language
   folder that is not registered there cannot be chosen for the launcher alone on Android 13+.
4. Add the language to the Languages list in `docs/launcher.md`, in the name that list uses, and the same
   name to the `NAMES` table in `tests/test_locales_registered.py`. That table is the only map from the
   qualifier Android reads (`sr-Latn`) to the English name the page uses ("Serbian (Latin)"), so
   `test_the_name_table_covers_every_folder` stays red until both are there: "a language has no English name
   in this test's table". Step 3's `locales_config.xml` entry does not satisfy it.
5. To fix a missing string in existing locales, add it to every `values-*` folder you can, in the same order as
   the default `strings.xml`. A missing string falls back to English (`launcher/app/lint.xml`), but a new switch
   needs its strings in every locale. The other direction counts too: a string you rename or delete in
   `launcher/app/src/main/res/values/strings.xml` has to be renamed or deleted in every locale along with
   it, because a name the default no longer has is read by nothing -
   `tests/test_string_format_arguments.py` names it once per folder, so renaming one key reds all thirty
   locales rather than one.
6. Moving hard-coded text into resources is welcome; do not bundle unrelated build changes with it.
7. Build the launcher, set the TV's language (Android 13+: `tools/tv.py 'cmd locale set-app-locales com.gathin.tvhome --locales <tag>'`)
   and attach a screenshot. Right-to-left languages mirror the layout like Hebrew; `tests/test_hebrew_resources.py`
   checks that `layout-iw` keeps every view.
8. Run `python3 tools/gen_tables.py` to update the language count in `GUIDE.md` and
   `tools/readme_stats.py`. Redraw `docs/stats.png` and `docs/card.jpg` with `--font Fredoka.ttf`.
   `tests/test_readme_language_count.py` checks the language count in the guide.

Then run the tests with the checkout's venv: `tools/venv/bin/python -m unittest discover -s tests -v`.
[the guide's build instructions](../../GUIDE.md) builds it, and it is where `tools/requirements.txt` puts the
`adb_shell` the suite imports - under the system `python3` those checks skip and the run still says OK. The
picture, card and wallpaper checks need Pillow as well: `tools/requirements-perf.txt` adds it, and without it
they are reported as skips, not failures.
