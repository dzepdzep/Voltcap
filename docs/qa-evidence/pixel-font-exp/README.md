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
Extended 29 Nov (owner): HOMES_<screen>.png - the six layouts' HOME screens (their own headers, category names, pixel status
bars and hint rows); PIXEL_UI_STYLE_<screen>.png - the global "32-bit everywhere" style on the Classic home row + controller
legend, the Classic game window, and the legend in the normal font as a control. x1.3 on homes = font x1.3 / size x1.15 applied
by the render tool (the QA scale hook reaches game windows only). Before = PR #24 head, after = the same code + the font (the
experiment branch has PR #24 merged in), so the only difference is the font.
Findings in these renders, the same before and after (not caused by the font, own fixes queued): D404 Pocket (Quest) home at
x1.0 KONKR - the "Play Game" key is too narrow, its word slides; D405 global Pixel UI style - Classic row card names break
inside words ("Banjo-Kaz / ooie", "Ape Escap / e").
Pocket classic Info at x1.3 (owner question - keep more content): with the font's real line height the facts no longer fit two
columns at x1.3 and switch to one line each, the story behind "Full story on Details". Keeping the two columns would need
smaller type or tighter lines than the font's own - both cost readability; the one-line facts show every fact whole. Owner's call.
Not rendered: the app-wide status bar (HomeChrome StatusBar needs the view model), settings screens. Hardware: NOT TESTED.
Merging this reflows every pixel layout - only with the owner's GO after this review.
