# Pixel font metrics experiment (D403) - for the owner's review, NOT merged

`volt_pixel.ttf` declares ascent 1000 / **descent 0** (per 1000 units) while its glyphs reach **-374** (g, p, y, commas), so a
line of pixel text has no room under its baseline and its descenders run into the line below. This branch
(`claude/pixel-font-descent-exp`) sets the font's descent to 374 (hhea + OS/2 typo; glyph outlines and advance widths
byte-identical) and drops the 770a spacer in Pocket classic's MEDALS rows (the font now carries that room).

Galleries: one image per layout and screen - rows Info / Details / Achievements / Options, columns x1.0 before / after,
x1.3 before / after. KONKR = 640 x 427 dp, RPClassic = PageSheetRpcRoboTest's 4:3 size. CLOUD RENDER (Robolectric native
graphics) - never handheld evidence. Layouts: Pocket classic, Pocket ribbon, Pocket (Quest), Pocket camera, Terminal, Arcade.

What to look at: label / value lines no longer touch (Info facts, Details rows); text a little lower in its boxes; keys
(Start / Full details) keep their words inside the key; fewer lines fit in a fixed panel (Info x1.3 switches to one-line facts,
the story moves behind "Full story on Details").

Automated on this branch: word / parent-clip guards (WindowWordsSurvey682Test), first-achievement-row (AchFirstRowRoboTest)
and the camera / pocket tests for these six layouts - all pass. Known, unchanged by the font: the two-line "Full details" /
"Full list" key is cut at its top at x1.3 in Pocket classic / ribbon (a key-row sizing issue, open in ROADMAP_POST_070.md).
Not rendered: home screens, the pixel status-bar look, the "pixel UI" style (whole-app font). Hardware: NOT TESTED.
Merging this reflows every pixel layout - only with the owner's GO after this review.
