# Hardware QA requests (physical handhelds)

Cloud work never waits for the PC or a handheld. When a change needs a real device, add a request here (and, where the
session can, a GitHub issue labelled `hardware-qa`), then carry on with other work. When the owner says the PC and handhelds
are available, a live session works through the OPEN requests with the PC's remote-device tools: isolated QA app only
(`com.shelf.launcher.qa`), production apps / settings / saves / emulator configurations untouched, device state restored after
every run, results pushed and the requirements matrix updated. A request is DONE only with a real-device PASS; an emulator
result never closes one.

Never assume the PC or devices are connected. Never wake, connect, install to or change a device without the standing
authorization in CLAUDE.md (USB only, QA app only).

**Availability (owner 17 Nov 14:45 Berlin): the AYN Thor and the RP Classic are NOT with the owner - never connect, poll, wake or test them; their requests stay NOT TESTED. KONKR only if already connected (check once before device work). No new full 53-layout sweep without a reason; no long hardware runs during the owner's work session.**

Devices: Flip 2 (Retroid Pocket Flip2, 2037b27d, 1920x1080 @ 360 dpi), KONKR (GT78, BW0306N230000845, 960x640 @ 240 dpi),
RP Classic, AYN Thor (3140972f, two screens), Odin.

## Format
```
### HW-<n> <title> - OPEN | IN PROGRESS | DONE | BLOCKED
- Device(s): ...
- Build: commit <sha> on claude/qa-0672-repair; QA build = assembleQa / assembleDebug of that commit
- Why not emulator: ...
- Tests: exact gates / scripts (e.g. pop529.sh run <tag> <off|font=1.3,density=1.15> "<LAYOUTS>" OWN, then popclip.py)
- Also (686a, H16, dev line 686a or later, ~1 min, KONKR x1.3): Orbit deck (ORBIT) at x1.3 in the narrow window: the key
  labels under the round keys read whole - "ACHIEVEMENTS", "SAVE SYNC", "INSPECT" never broken inside the word (spacing a little
  tighter / a step smaller there if they must); x1.0 looks as before. pop529 ORBIT OWN -> popclip.py. Unit evidence only
  (WindowWordsSurvey682Test NEXT_686, OrbitKeyLabel686Test).
- Also (688b, H16, dev line 688b or later, ~1 min, KONKR x1.3): TV room, open a game with achievements on the set, turn to
  Achievements (R1): "Set order" whole on its own line under the count, achievement names whole (points under the badge), the
  first achievement in view, A on the order row cycles it; x1.0 and a wide page (any other layout) look as before. pop529 TV OWN
  -> popclip.py. Unit evidence only (WindowWordsSurvey682Test[TV x1.3] otherPages; CI).
- Also (689a, rule 11, dev line 689a or later, ~2 min, KONKR x1.3 + x1.0): game popup style Classic (the full-screen details
  window), a game with a long name, a long info line (year / developer / publisher / genres) and achievements: the title wraps to
  two lines, then shrinks, then slides - never ends in an ellipsis; info line, 'Last session', the stat labels / values, the page
  tabs, the milestone line, the trophy strip and the inline achievement names / descriptions whole (slide where they must); a
  summary under ~260 characters shown whole (no More chip), a longer one 4 lines + More; RA comments whole. pop529 <layout> CLASSIC
  -> popclip.py. Unit evidence only (GameDetailsFullText689aTest, static TRUNCATE 171 -> 158).
- Also (691a, rule 11, dev line 691a or later, ~2 min, KONKR x1.3 + x1.0): home layout Twin icons, a game with a long name and a
  long console name: the focused game's name and its console / playtime line shrink a little, then slide - never end in an
  ellipsis; on the category page the category card's name + hint, the small labels under the category icons (cells >= 44 dp) and
  the Open bar's 'Open · <category>' / 'Open · <game>' read whole (slide in the bar); the tray does not move when the focus moves.
  Screenshots. Unit evidence only (TwinIconsFullText691aTest, static TRUNCATE 150 -> 143; first compile in CI).
- Also (692a, rule 11, dev line 692a or later, ~2 min, KONKR x1.3 + x1.0): classic row (GameCard) with a game that has no art and
  a very long name, a focused wide capsule (long title, console name on, 'Played ...' on), a card with a NEW unlock pill and a
  trophy count, and the badge mode 'Recent unlock' with a long achievement title: every text whole (shrinks, then slides) - never
  an ellipsis; the cards / capsule do not change size or jump when the focus moves. Screenshots. Unit evidence only
  (GameCardFullText692aTest, static TRUNCATE 143 -> 136; first compile in CI).
- Also (693a, rule 11, dev line 693a or later, ~2 min, KONKR x1.3 + x1.0): volume mixer (R1 / quick settings -> mixer) with a
  running game that has a long name and an app with a long label: title, status line, stream labels, app names, 'Playing ...'
  notes, volume values and the add-app picker's names read whole (shrink, then slide) - never an ellipsis; rows keep their
  height. Screenshots. Unit evidence only (MixerFullText693aTest, static TRUNCATE 136 -> 129; cloud compile PASS).
- Also (694a, rule 11, dev line 694a or later, ~2 min, KONKR x1.3 + x1.0): a home layout with the row info panel + news card
  on, a game with long genres / developer / publisher and a long summary, and a long news headline: facts line, chips,
  summary, news source and headline read whole (shrink, then slide) - never an ellipsis; the panel keeps its height.
  Screenshots. Unit evidence only (RowInfoPanelFullText694aTest, static TRUNCATE 129 -> 124; not compiled in the cloud).
- Also (695a, rule 11, dev line 695a or later, ~2 min, KONKR x1.3 + x1.0): Twin desk home layout, a long category name in the
  bottom bar, a game with a long console name and long playtime, the calendar on a long month name (a long locale): month title,
  console · playtime line, list console names and the bar label read whole (shrink, then slide) - never an ellipsis; the desk
  keeps its layout; L2 / R2 swaps the bar label in the same frame. Screenshots. Unit evidence only (TwinDeskFullText695aTest,
  static TRUNCATE 124 -> 120; not compiled in the cloud).
- Also (696a, rule 11, dev line 696a or later, ~2 min, KONKR x1.3 + x1.0): home widget board, sound widget (compact + expanded)
  with an app whose name is long playing sound: the app name reads whole (shrink, then slide) beside its volume - never an
  ellipsis; the volume bars stay put. Screenshots. Unit evidence only (WidgetBoardFullText696aTest, static TRUNCATE 120 -> 118;
  not compiled in the cloud).
- Also (701a, rule 11, dev line 701a or later, ~2 min, KONKR x1.3 + x1.0): Settings > Profile with a RetroAchievements
  account - the friends card with a friend whose last award has a long title + console, and the Achievement of the Week card
  with a long title / description / game · console: every text reads whole (shrink, then slide) - never an ellipsis; cards keep
  their spacing; D-pad + touch reach the weekly card. Screenshots. Unit evidence only (RaSocialFullText701aTest, static TRUNCATE
  98 -> 94; NOT cloud compiled - CI first compile).
- Also (705a, rule 11, dev line 705a or later, ~2 min, KONKR x1.3 + x1.0): cross-bar trophy list (CrossTrophies) - a game
  with long achievement titles / descriptions, scroll through the list and open the comments panel: every title, the focused
  description (2 lines), the meta line and the comments title read whole (shrink or slide) - never an ellipsis; rows keep their
  spacing while focus grows a row; D-pad + touch scroll the list and comments. Screenshots. Unit evidence only
  (CrossTrophiesFullText705aTest, static TRUNCATE 90 -> 86; NOT cloud compiled (Maven 429) - CI first compile).
- Also (709a, rule 11, dev line 709a or later, ~1 min, KONKR x1.3 + x1.0, with 707a / 703a): R1 quick panel - change a setting
  with a long name (undo strip "Changed: ..." shrinks, then slides), open the tile editor and pick a tile with a long name (2 lines,
  then shrink, then slide) and look at captions with spaces - never an ellipsis; Undo / swipe-away, D-pad + touch still work.
  Screenshots. Unit evidence only (QuickSettingsFullText709aTest, cloud compiled + PASS; static TRUNCATE 81 -> 78).
- Also (711a, rule 11, dev line 711a or later, ~1 min, KONKR x1.3 + x1.0, with 710a): a game with RetroAchievements progress -
  game popup's Journey and the Hero carousel journey: every step's title, date and detail whole (wrap, shrink, then slide),
  never an ellipsis; nothing overlaps the rail. D-pad + touch still work. Screenshots.
  Unit evidence only (GameJourneyFullText711aTest, cloud compiled + PASS; static TRUNCATE 75 -> 72).
- Also (712a, rule 11, dev line 712a or later, ~1 min, KONKR x1.3 + x1.0, with 711a): RetroAchievements dialog with a
  long-titled recent achievement and a long account name - name, game and account name whole (wrap, shrink, then slide),
  never an ellipsis; "Play as" / "Remove" chips stay whole and reachable. D-pad + touch still work. Screenshots.
  Unit evidence only (RaDialogFullText712aTest; static TRUNCATE 72 -> 69).
- Also (713a, rule 11, dev line 713a or later, ~2 min, KONKR x1.3 + x1.0, with 712a): shared dialog chrome - a text field
  holding a long value (e.g. a long ROM folder path / server address), a menu sheet with a long title (e.g. a long game name's
  menu), and chips in a narrow row (Settings chip rows, RA "Play as") - whole (shrink, then slide), never an ellipsis; chips
  keep their size, focus ring and touch target. D-pad + touch still work. Screenshots.
  Unit evidence only (DialogChromeFullText713aTest; static TRUNCATE 69 -> 66).
- Also (749a, rule 11, dev line 749a or later, ~2 min, KONKR x1.3 + x1.0, with 713a): a game's play-stats boxes (long
  values / labels), the performance page's six tiles (long sub lines: all six stay one size) and the game popup's status rows
  (long label / value, a destructive row in red) - whole (wrap, shrink, then slide), never an ellipsis; rows keep their height,
  focus ring and touch target. D-pad + touch still work. Screenshots.
  Unit evidence only (StatsFullText749aTest; static TRUNCATE 66 -> 60).
- Also (751a, rule 11, dev line 751a or later, ~2 min, KONKR x1.3 + x1.0, with 749a / 750a): the save inspector (3D view:
  controls hint and a long object name), the save-sync badge and status line (a long last-result), the Steam import list (long
  names / source lines) and the RomM browser (long ROM names in the tiles - tiles stay one height - and a long dialog title) -
  whole (wrap, shrink, then slide), never an ellipsis. D-pad + touch still work. Screenshots.
  Unit evidence only (SaveImportFullText751aTest; static TRUNCATE 51 -> 43).
- Also (753a, rule 11, dev line 753a or later, ~2 min, KONKR x1.3 + x1.0, with 749a-752a): a games folder's long-press menu
  (long folder name) and the top-screen folder preview, the artwork gallery label line, the apps library (long app names), a
  folded Settings group's summary, a slider's value (long value text), the L1 shortcuts (long app names, two lines) and the
  Tiles home's achievement count pill (e.g. 120/120 beside a console badge) - whole (wrap, shrink, then slide), never an
  ellipsis; rows / panels keep their heights. D-pad + touch still work. Screenshots.
  Unit evidence only (FolderAppsFullText753aTest; static TRUNCATE 35 -> 27).
- Also (761a, matrix P5, dev line 761a or later, ~1 min, KONKR x1.3 + x1.0, with the 760a / 759a passes): Generations with a
  handheld focused next to a long-named home console (e.g. step to Game Boy, then to Nintendo Entertainment System) - the
  block at the bottom (generation line, name, maker / year / count) stays below the handheld lane (the focused handheld and its
  year are never covered); a long name shrinks or slides, the other two lines are whole. Screenshot x1.3. Unit evidence only
  (GenerationsInfoRoom761aTest).
- Also (762a, matrix P5, dev line 762a or later, ~1 min, KONKR x1.3 + x1.0, with the 761a pass): category screen look Slides,
  step to Xbox 360 / Amiga / 3DO and a console with favourites - the game count ("N Games (M Favorites)") and the maker / year
  line are whole (shrink or slide, never cut at the right edge). Screenshot x1.3. Unit evidence only (SlidesFactsFullText762aTest).
- Also (765a, matrix P5, dev line 765a or later, ~1 min, KONKR x1.0 + x1.3, with the 764a pass): category screen look Pocket
  Dashboard, step to a console with a two-line name (e.g. Nintendo Entertainment System, PlayStation Portable) and one with
  a last-played game - the facts line, the name, the games / favourites counts and "Last played" are all inside the rounded
  preview (nothing cut at its top or bottom edge); at x1.3 the name is a little smaller (or slides), the other lines whole.
  Thor (two screens, if connected): the name keeps its full size on the top screen. Screenshot x1.3. Unit evidence only
  (DashboardTextRoom765aTest).
- Also (769a, matrix P12 contrast, with the 767a / 768a pass, ~1 min, KONKR, QA app only): Live tiles home with its theme
  colour (Live colour: Theme, dark) on Voltcap (orange) and a yellow theme (e.g. Spark 32-bit) - the status bar's tiles are a
  deeper tone of the same colour and the white time / icons on them read clearly (before: white on the bright accent, ~2.5:1
  orange, ~1.3:1 yellow); the layout's own tiles unchanged. Lobby theme: Side menu / Disc station / Circuit bars still look
  like their own (only small tone nudges). Screenshot each. Unit evidence only (BarContrast769aTest).
- Also (770a, same look as 769a, +30 s, dev line after 38dc3d1): on the same Live tiles screens the first shortcut tile along the
  bottom (Live colour) is the same deeper tone as the bar and its white icon / label read clearly; the other shortcut tiles
  unchanged; Live colour Green unchanged. Screenshot each. Unit evidence only (LiveTileContrast770aTest).
- Also (771a, same pass, +1 min, dev line after 89cd136): a game with a WHITE or very pale cover (or the QA library's palest
  art) on Live tiles (Names on), Console hub (focused tile), Icon bar (Names on, small tiles) and the category tiles of the 462
  category look - the white name reads clearly from its first line; the shade still fades in softly above it (a little taller
  than before, text in the same place); nothing else on the art darker. Screenshot each at x1.0 + x1.3. Unit evidence only
  (NameScrim771aTest).
- Also (768a, matrix P12, with the 767a pass, ~1 min, KONKR, QA app only): music player open (any song with a length) - a
  tap about 5 dp above or below the thin seek bar of the mini player (10 dp), the now-playing panel (18 dp) and the full
  player (20 dp) still seeks; a tap on the mini player's 18 dp play / skip keys hits that key, not the bar. No code change
  (they rely on Compose's 48 dp touch target); unit evidence only (SmallTapTargets768aTest).
- Also (767a, matrix P12, dev line 767a or later, ~2 min, KONKR, QA app only): with TalkBack on (QA session; restore it off
  afterwards), Icon bar home - the three round buttons next to Play are read as "Options", "Save sync", "Achievements" and a
  double tap opens each; classic row home - the focused card's star reads "Add to favourites" / "Remove from favourites" and
  the dots "More options", double tap works. Touch and D-pad unchanged. Unit evidence only (TapButtonLabels767aTest).
- Also (766a, matrix P5, dev line 766a or later, ~1 min, KONKR x1.0 + x1.3, with the 765a pass): category screen look
  Constellation, step to a console with a two-line name and favourites (e.g. Nintendo Entertainment System) - the name, the
  games / maker / year line and the favourites line under the console in the light all end above the legend (nothing behind
  or under it); at x1.3 the name is smaller (or slides), the other lines whole. Touch: a tap on the console in the light (or
  its text) opens it. Screenshot x1.3. Unit evidence only (ConstellationInfoRoom766aTest).
- Also (764a, matrix P5, dev line 764a or later, ~1 min, KONKR x1.0, with the 763a pass): category screen look Grid (wide
  cards, two rows) with an odd number of categories - ▲ on a top card and ▼ on a bottom card do nothing; ▼ on the last
  (top-only) card does nothing (was: jumped to the first); ◀ on the first card goes to the last column; ▶ from a bottom card
  into the shorter last column focuses its card; Start on a console, ▲ ▼ swap it inside its column, ◀ ▶ stop at the ends,
  hint reads "◀ ▶ ▲ ▼". Each first press moves. Unit evidence only (GridSteps764aTest).
- Also (763a, matrix P5, dev line 763a or later, ~1 min, KONKR x1.3 + x1.0, with the 762a pass): category screen look System
  Vault, step to PlayStation Portable and a console with favourites - the reader screen's "READING" header and facts line
  wrap onto two lines (not cut, not sliding when two lines fit), covers keep one height from system to system; Wall: the
  game count whole. Screenshot x1.3. Unit evidence only (VaultWallText763aTest).
- Also (760a, matrix P5, dev line 760a or later, ~1 min, KONKR x1.3 + x1.0, with the 759a pass below): System Stage with a
  long console name (e.g. Nintendo Entertainment System) - the museum plate on the middle plinth stays below the object's foot
  and the plinth's lit top (never over them); the name shrinks or slides, the maker / year / count line is whole. Screenshot
  x1.3. Unit evidence only (StagePlateRoom760aTest).
- Also (759a, matrix P5, dev line 759a or later, ~5 min, KONKR x1.0 + x1.3): the 17 category-screen looks on the current dev
  build (docs/claude/CATEGORY_STYLES_P5.md table; last hardware 12 Nov on an older branch) - pick each in Settings > Categories >
  Category screen, open the category screen (Category screen = "Open it with B" for the test, restored after), step with the keys of its "Keys" column (System Blades and Pocket Dashboard: ◀ ▶ - the
  Settings line now says so; ▲ ▼ do nothing there), A opens the category, B back. FAIL = a look that does not open, keys that
  do not move it, cut text, or the Settings line naming other keys. Screenshot per look. Unit evidence only
  (CategoryLooksInventory759aTest).
- Also (758a, rule 11, dev line 758a or later, ~3 min, KONKR x1.3 + x1.0, with 749a-757b): a category with a very long
  name (a long collection name, or a console name at x1.3) on a layout with the home category name - shrinks, then slides,
  never "..."; L2 / R2 through it: the name swaps in place, nothing around it moves (rule 14, catswitch.sh). Tiles layout with
  a game whose name needs more than two lines at the smallest size - slides along one line, the tile row and the category
  above never move; D-pad + touch still work. Screenshots. Unit evidence only (CategoryTileFullText758aTest; static TRUNCATE 2 -> 0).
- Also (757b, rule 11, dev line 757b or later, ~2 min, KONKR x1.3 + x1.0, with 749a-757a): a printed case back (Collector's
  case / printed back of a game with a long publisher + developer line) - detail lines and the foot note whole (smaller /
  narrower, never "..."); a custom layout (e.g. the Marquee preset) with a very long game name - shrinks, then slides; the
  Magazine home with a long summary - the story ends on "Full story on Details ›" and Details shows it whole. D-pad + touch
  still work. Screenshots. Unit evidence only (CollectorFit757bTest; static TRUNCATE 8 -> 2).
- Also (757a, rule 11, dev line 757a or later, ~2 min, KONKR x1.3 + x1.0, with 749a-756a): the classic row's game name under
  the logo (a very long name: two lines, then a slow slide; the row and the logo do not move between short and long names),
  the badge wall's percentage / points line, Pocket Quest's Play Game / Continue key with the screenshots column open - whole
  (shrink, then slide), never an ellipsis. Status-bar progress counters (scraping) still may end in an ellipsis beside the mini
  player - tapping them opens Background work with the whole readouts. D-pad + touch still work. Screenshots.
  Unit evidence only (DockBadgeFullText757aTest; static TRUNCATE 13 -> 8).
- Also (756a, rule 11, dev line 756a or later, ~2 min, KONKR x1.3 + x1.0, with 749a-754a): a game's state badge (e.g.
  MASTERED) on the game-look card, the Cube hub's console label + game count, Cross menu's achievement progress line under the
  focused game (Trophies category), the Volt tab names - whole (shrink, then slide), never an ellipsis; rows keep their
  heights. Second-screen showcase name (long name, 3 lines, centred) + second-screen details name (2 lines) on the Thor with
  HW-26. D-pad + touch still work. Screenshots. Unit evidence only (LookTabsFullText756aTest; static TRUNCATE 19 -> 13).
- Also (754a, rule 11, dev line 754a or later, ~2 min, KONKR x1.3 + x1.0, with 749a-753a): the emulator picker (long emulator
  subtitles, two lines), the first-run accounts card's "Connected" mark, the who-is-playing profile names, a saved preset's long
  name, the manual reader's title + page counter, the game-look option labels (two lines) - whole (wrap, shrink, then slide),
  never an ellipsis; rows keep their heights. Second-screen guide title + second-screen details console label on the Thor with
  HW-26. D-pad + touch still work. Screenshots. Unit evidence only (PickerGuideFullText754aTest; static TRUNCATE 27 -> 19).
- Also (752a, rule 11, dev line 752a or later, ~2 min, KONKR x1.3 + x1.0, with 749a-751a): the quick-settings tile list (long
  tile names, "In the menu"), Arch stacks home (a long game name centred - no late pop-in on a game change - and the storage /
  games line), Twin showcase (category name in CURRENT mode, game name under the grid) and the cartridge shell picker (long shell
  / edition names; cards stay one height) - whole (wrap, shrink, then slide), never an ellipsis. D-pad + touch still work.
  Category switch on Arch stacks / Twin showcase: nothing reloads (catswitch). Screenshots.
  Unit evidence only (ShowcaseFullText752aTest; static TRUNCATE 43 -> 35).
- Also (750a, rule 11, dev line 750a or later, ~2 min, KONKR x1.3 + x1.0, with 749a): the new-arrival card after a scan
  (a long name types in: the card never grows; long console / "+N more" tail), the glance window (long title, facts line
  closed and with All details), the launch animation (long title + console, centred) and the companion screen's titles
  (Thor second screen if on hand) - whole (wrap, shrink, then slide), never an ellipsis. D-pad + touch still work. Screenshots.
  Unit evidence only (ArrivalLaunchFullText750aTest; static TRUNCATE 60 -> 51).
- Also (715a, Task 1 Row-position, dev line 715a or later, ~2 min, KONKR x1.0, with 714a): Voltcap row, game header OFF,
  Edit Home + Add "Play / Continue" (leave it at its spot, upper right); R1 Row tile Top: from the games ▲ must reach Play (▼ did
  before); move the part low, Row Bottom: ▼ reaches it. Header ON again: ▲ / ▼ as before (Row Top -> ▼ to the header under the
  row). A on the reached Play launches the game. Unit evidence only (HeaderReachDirection715aTest 3/3).
- **717a (cloud, answers the 22:15 note): 714a is testable WITHOUT the R1 panel.** The Row tile's own handler already has a
  QA hook (Batch 521, `--es voltcap_test_dock TOP|MIDDLE|BOTTOM`, preview only: tileRowPlaceReset + withDockHere); 717a adds
  one `rowtile` log line per change (layout, from->to, buttons' spot, every kept spot). Run (LEVEL 1, KONKR, QA app from the
  dev line 717a or later, ~2 min, no key / tap except B on a first-start picker, snapshot saved and restored):
  `sh tools/qa/device/row714.sh r714` (x1.0) and `sh tools/qa/device/row714.sh r714b font=1.3`, pull /sdcard/pc/<tag>, then
  `python3 tools/qa/tools/row714.py <dir>` (PASS / FAIL / INFRA; screenshots + QaClip dumps beside it show the buttons
  at each step). Covers: placed at Middle -> Top (normal spot) -> Middle (spot back) -> Bottom, placed at Bottom, Top -> Bottom
  (its own spot) -> Middle (Middle's spot) -> Middle again (unchanged). The real R1 tile tap stays a by-hand owner check.
- **718a (cloud): the hook IS now the exact handler.** R1's Row tile and `voltcap_test_dock` call the same step (rowTilePress;
  RowTileExactHandler718aTest guards it); `voltcap_test_dock NEXT` = one tile press. row714.sh (dev line 718a or later) adds
  s8-s10, three NEXT presses Middle -> Bottom -> Top -> Middle, graded on the landing place too. Same run commands as 717a.
- **719a (cloud): 716a's combination now has its QA path** (answers the 22:03 result's "no QA hook sets those options").
  `--es voltcap_test_rowcombo on|off` previews game header + "Game info + news" + category bar of every category + a song in
  the status bar's player (nothing saved; off puts the header and the song back); `--ez voltcap_test_rowcol true` logs one
  `rowcol` line (column top / bottom vs the bar's bottom edge, dp). Run (LEVEL 1, QA app only, dev line 719a or later, ~2 min,
  no key / tap except B on a first-start picker, snapshot saved and restored): `sh tools/qa/device/row716.sh r716` (x1.0) and
  `sh tools/qa/device/row716.sh r716b font=1.3`, pull /sdcard/pc/<tag>, `python3 tools/qa/tools/row716.py <dir>`. Steps:
  baseline Middle / Bottom / Top, then the combination Middle / Bottom / Top / Middle through the R1 tile's own step.
- **720a (cloud): 715a (added Play part + real Edit Home D-pad) now has its QA path.** The QA app writes voltcap_qa_edit
  ("EDIT <part>" while Edit Home is open, else "HOME") and `--ez voltcap_test_reach true` logs one `reach` line (the Play part's
  saved / moving / drawn place, the home's own ▲ / ▼ decision, the zone the D-pad is on). Run (LEVEL 1, QA app only, dev line
  720a or later, ~2 min, snapshot saved and restored, never A / R1 / taps; D-pad keys in Edit Home only on "EDIT CLASSIC:h_play",
  home keys only on "HOME", else STOP with nothing pressed): `sh tools/qa/device/play720.sh p720` (x1.0) and
  `sh tools/qa/device/play720.sh p720b font=1.3`, pull /sdcard/pc/<tag>, `python3 tools/qa/tools/play720.py <dir>`. Steps: header
  off + Play added at y 0.44 -> ▲ reaches it; Edit Home 5 real ▼ -> Done -> ▼ reaches it; ▲ ▲ Y (Undo) -> one step; Discard
  keeps the saved place; restart keeps it; Reset this part; Row Top (tile handler, preview) -> ▲ reaches Play. KONKR + RP Classic.
- **721a (cloud): Tile home Top with the profile pictures AND a music player in a top corner.** Top kept the rows clear of the
  pictures only (60 dp), so a player Home shows top-right (~52 dp down) could sit on the tiles / first pill; now 8 dp under
  whichever reaches lower (TileRows.topPadDp; TileTopMusic721aTest 3/3 cloud). By eye (LEVEL 1, QA app, ~2 min, dev line 721a or
  later): Tile home, Switch-style profiles on, music player top-right with a song playing, R1 Row -> Top, x1.0 and x1.3 - the
  first pill / tiles start under the player, nothing overlaps; player off -> rows back up under the pictures. KONKR.
- **722a (cloud): Edit Home / preset preview vs the real Home at Top.** The little drawn preview put the row at 0.2 with the
  name above it and the clock bar at the top; the real Home at Top (Classic row, Tile home) has the row under the edge, the
  name under it and the clock bar at the bottom (above the legend). Preview follows that now (PreviewDock; Middle / Bottom
  unchanged; PreviewDock722aTest 4/4 cloud). By eye (LEVEL 1, QA app, ~1 min, same session as 721a): Settings > Presets, a
  preset whose row is at Top (Classic and Tile home), preview beside the real Home after applying - same order top to bottom. KONKR.
- **RESULT 23 Nov 22:15 (live session, KONKR, dev line 7bd1dea QA app, Level 1) - 714a: NOT TESTED, by choice.** The R1 panel
  opens with its Quick row first (Wi-Fi, Bluetooth, Do not disturb...): the Row tile is further down (collapsed), and tapping or
  D-padding through that panel by script risks a system toggle - forbidden. The hand-placed buttons spot was set (widget_positions
  "shortcuts=0.3000,0.2000" - drawn there), nothing in the panel was pressed or tapped, restore diff 0. To test without touching
  system tiles: a QA-only hook that runs the Row tile's own handler (tileRowPlaceReset + withDockHere(next)) - e.g.
  `--ez voltcap_test_rowtile true` - then p2review.sh r714 (P2 branch 682ao) reads the result from the snapshot JSON (run-as is
  refused: the QA app is not debuggable). Device note: Wi-Fi went off at 22:18 while the KONKR slept - the vendor home
  (com.ayaneo.home) switches it off in sleep and back on at wake ("Set WiFi enabled" at every wake); not caused by the QA tools.
- **RESULT 23 Nov 22:03 (live session, KONKR GT78 USB, QA app built from dev line 7bd1dea = 716b, Level 1):** 716a PASS for the
  QA app's own settings - Voltcap row and Tile home at Row Top / Middle / Bottom, x1.0 (kr10) and x1.3 (kr13): every text of the
  home whole and on screen (QaClip dumps, nothing cut, nothing under the status bar); at Middle / Bottom the game header starts
  below the clock / battery at x1.3; at Top the status bar sits at the bottom, clear. Header ON + "Game & news" + category bar
  Full + music player: NOT TESTED (no QA hook sets those appearance options - next step: drive Settings or extend the snapshot
  hook). 714a (R1 Row tile + hand-placed round buttons) and 715a (Edit Home Play part reach): NOT TESTED - they need the real R1
  tile and Edit Home moves (the voltcap_test_dock hook bypasses 714a's tile handler). Restore diff 0, 0 launches; the KONKR is
  back on the P2 QA build 682am. Tool: p2review.sh rows (P2 branch).
- Also (716a, Task 1 Row-position, dev line 716a or later, ~3 min, KONKR x1.3 QA font scale, with 714a / 715a): Voltcap row,
  game header ON + Next to the row "Game & news" + category bar Full, status bar on, legend on. R1 Row tile Middle, then Bottom:
  the header's top line must sit fully below the clock / battery (it could start under them before); at x1.0 nothing moves
  compared with 715a (same screenshots). Music player in the status bar (top left) once: same check. Unit evidence only
  (RowColumnUnderBar716aTest 4/4).
- Also (714a, Task 1 Row-position, dev line 714a or later, ~2 min, KONKR x1.0, with 713a): Tile home, round buttons "by the
  tiles" moved in Edit Home at Row Middle; R1 Row tile Middle -> Top -> Bottom -> Middle: at Top / Bottom the buttons sit at their
  normal spot (no overlap with the tiles or the profile row), back at Middle the hand-placed spot returns; the same with Settings
  "Where the tiles sit". Screenshots of each place. Unit evidence only (TileRowPlaceSpots714aTest 4/4, Batch521Test 4/4).
- Also (710a, rule 11, dev line 710a or later, ~1 min, KONKR x1.3 + x1.0, with 709a): open a game window's Performance page
  (a game with a long profile name) - every row's name and value whole (wrap, shrink, then slide), never an ellipsis; the main
  page's 2-line story preview may end in "…" but the Details page shows it whole. D-pad + touch still work. Screenshots.
  Unit evidence only (GameWindowFullText710aTest, cloud compiled + PASS; static TRUNCATE 78 -> 75).
- Also (707a, rule 11, dev line 707a or later, ~1 min, KONKR x1.3 + x1.0, with 703a below): home edit mode toolbar - select a
  widget with a long name (and a hidden one): "Edit Home · <name> (hidden)" and its scope line read whole (shrink, then slide) -
  never an ellipsis; toolbar keeps its size at top and bottom; narrow layout keeps the actions row. Screenshots. Unit evidence
  only (HomeEditLegendFullText707aTest, cloud compiled + PASS; static TRUNCATE 86 -> 84).
- Also (703a, rule 11, dev line 703a or later, ~2 min, KONKR x1.3 + x1.0): home edit mode - open the inspector on a widget
  with a long name / scope line, and the widget list with a hidden + an off-screen widget: every name and status line reads
  whole (shrink, then slide) - never an ellipsis; rows keep their spacing; D-pad + touch reach Hide / Show and Fold / Close.
  Screenshots. Unit evidence only (HomeEditFullText703aTest, static TRUNCATE 94 -> 90; cloud compiled, test run in CI).
- Also (700a, rule 11, dev line 700a or later, ~2 min, KONKR x1.3 + x1.0): game guide screen - a game whose guide has a
  long title and long attribution / source URL, a deep contents list with long section titles, and the guide picker with
  long guide titles / subtitles: every text reads whole (shrink, then slide) - never an ellipsis; rows keep their spacing;
  D-pad + touch reach each row and section. Screenshots. Unit evidence only (GuideScreenFullText700aTest, static TRUNCATE
  103 -> 98; NOT cloud compiled - CI first compile).
- Also (699a, rule 11, dev line 699a or later, ~2 min, KONKR x1.3 + x1.0): achievement hub - a game with a long title in the
  progress rows (with "Mastered" / progress note) and a recent unlock with a long achievement title and long game · console
  line: every text reads whole (shrink, then slide) - never an ellipsis; rows keep their spacing; D-pad + touch reach each row.
  Screenshots. Unit evidence only (HubScreensFullText699aTest, static TRUNCATE 108 -> 103; cloud compiled).
- Also (698a, rule 11, dev line 698a or later, ~2 min, KONKR x1.3 + x1.0): music player pages - Spotify disconnected (connect
  hint), a playlist with a long name (strip + grid) and a song with long synced lyric lines: every text reads whole (shrink,
  then slide) - never an ellipsis; rows keep their spacing; D-pad + touch still reach every playlist. Screenshots.
  Unit evidence only (PlayerPagesFullText698aTest, static TRUNCATE 113 -> 108; cloud compiled).
- Also (697a, rule 11, dev line 697a or later, ~2 min, KONKR x1.3 + x1.0): in-game quick menu over a RetroAchievements game
  with long achievement titles / descriptions (Achievements tab) and a paired Bluetooth device with a long name (Bluetooth tab):
  every text reads whole (shrink, then slide) - never an ellipsis; rows keep their spacing; D-pad + touch still reach every row.
  Screenshots. Unit evidence only (QuickMenuFullText697aTest, static TRUNCATE 118 -> 113; cloud compiled).
- Result: (filled in by the hardware session: run tags, PASS / FAIL counts, evidence path)
```

## Levels (CLAUDE.md "Hardware QA levels", owner 16 Nov)
Every request states its level: L1 QA app (default, autonomous on authorized USB devices), L2 production read-only (declared
observation only, nothing changed, no input beyond what the plan declares), L3 production modification (the owner's explicit
approval of that step, backup + rollback + certificate check first). An accidental switch to the production app: stop, press
nothing, log a defect. Evidence is labelled QA or PRODUCTION. All requests below are L1 unless they say otherwise.
Owner 16 Nov: replacing an incompatible QA app (uninstalling com.shelf.launcher.qa only - its own test data) is always allowed.

## Requests

### HW-40 Tuner crash recovery on real clocks (782, PR #25) - OBSOLETE (905: the power tuner is removed)
- **3 Dec 2026 23:05, combined session (RP Classic, test build 5a7eda41, helper v2, after an owner-approved reboot): D512 T2 rerun PASS (the reopened app restored stock itself); D511 Stock -> Eco -> Stock PASS (msm back to no cap, no cpu:0 write). With T1 PASS (fourth attempt) HW-40 is PASS on the RP Classic. New D513 (pre-existing floor capture). docs/qa-evidence/hw-20261203-hw40/fifth-session-d511-d512-hw39.txt.
- **3 Dec 2026, fourth attempt (RP Classic only, Eco, no fan; after the owner-approved reboot; d781a911 + PC helper): T1 independent helper restore from real Eco values PASS; T2 force-stop recovery by the QA app FAIL** - the reopened app wrote the leftover Eco caps back as "stock" (D512: the dirty marker is saved only when every write batch succeeds). Production's home resume restores its own snapshot (not counted); isolated with Android Settings in front. Production "Measure each game" off for the test, restored on. HW-39 NOT TESTED (device-time limit). docs/qa-evidence/hw-20261203-hw40/fourth-attempt-t1-t2.txt.
- **3 Dec 2026, third attempt (RP Classic only, Eco, no fan; test build d781a911 + PC helper): crash recovery PASS** (the restarted QA process restored stock itself ~2 s after `am crash`). Force-stop: restored by something outside the QA app (production VoltCap in front) - not counted. Helper restore from CHANGED values NOT demonstrated (all its runs found stock). Finding: production and QA tuners fought (oscillation) once production's TuneService ran. Thor / KONKR NOT TESTED (not approved / no root path). docs/qa-evidence/hw-20261203-hw40/README.md.
- **3 Dec 2026, second attempt: STOPPED before any write.** Originals and thermal readings recorded; the PC-side restore helper (tools/qa/device/hw40/PRestore.java) was refused by the session permission policy on its first read-only call - restore not verified. Needs: the owner to allow that helper (a permission rule), then a restricted RP-Classic-only clock-writing test build. docs/qa-evidence/hw-20261203-hw40/.
- **3 Dec 2026 (owner approved the RP Classic only, Eco, conditionally): ABORTED before any write.** The isolated QA app never reaches the vendor root service (RootShell.lookup = null, update 500), so it cannot change a real clock at all; the only other route - adb shell calling PServerBinder directly - was refused by the session's permission policy, so no recovery path independent of the app could be verified (owner's rule: abort). The KONKR has no PServerBinder (the tuner can't write there). Read-only: RP Classic clock files are system:system 664 / kgsl root 644, no su; originals recorded in docs/qa-evidence/hw-20261203-freqtables/. To proceed needs an owner decision: a QA build allowed to use the root service on the RP Classic, and an approved PC-side restore through it.
- NOT part of any packet until the owner approves it: it writes real clocks and kills the process (LEVEL 1 QA app, but real
  hardware writes). Listed so it is not forgotten.
- Per handheld (Thor, KONKR, RP Classic): QA app with a game session holding a low cap (e.g. Eco) -> `adb shell am kill` /
  force-stop of the QA app with the game in front, the tuner service NOT restarted -> read the caps (read-only `cat` of
  scaling_max_freq / max_pwrlevel) every 10 s for 2 min, then press Home and read again; reboot case separately.
- Pass: the evidence per handheld (how long the caps stay, whether the vendor software resets them, that Home / the service
  restores the device-wide profile) recorded, or a mitigation the owner accepts. Until then: release-blocking
  (tools/release/PRE_RELEASE_CHECKLIST.md).

### HW-39 Performance controls on the active game - R1 Power / AutoTDP / Underclock, Quick Settings tiles, notification, overlay (781 / 782, PR #25) - OBSOLETE (905: the power tuner is removed)
- **3 Dec 2026 23:03 (RP Classic, test build 5a7eda41, simulator): core PASS** - own profile saved / inherited session-only toasts and tiles, hold sheet (Next / Undo / Save, first row focused), D-pad Undo, end clears the session. D514 cosmetic (tile values clip, toast cut). NOT TESTED: Android QS tiles, notification button, overlay chips, popclip on the sheet.
- **3 Dec 2026 ~22:50 (RP Classic, autotdp-99ffbdd, LEVEL 1, simulator): UI part BLOCKED on the isolated QA app** - the R1 Power tier / AutoTDP / Underclock tiles exist only when RootShell.available (DeviceControls), which the isolated QA app never is; the simulated own-profile game ran (status "Own Game" / Efficient) but those tiles cannot appear. Runs on the RP-Classic root test build (claude/autotdp-hwtest 5a7eda41) with the simulator on, in the combined D511 / D512 session.
- **3 Dec 2026, rerun (QA build autotdp-99ffbdd vc82, RP Classic + Odin 2 b92036fb, LEVEL 1, HOOKS, simulated tuner): profile scope PASS** - own profile: source="Own Game" kind=GAME auto=EFFICIENT; inherited: source=Device kind=DEVICE auto=BALANCED; end: back to Device; fatal=0. The R1 / Quick Settings tiles, toasts, notification button, overlay chips and the hold-sheet popclip: NOT TESTED (no script; manual). docs/qa-evidence/hw-20261203-tdp816/.
- **3 Dec 2026: NOT TESTED.** The pinned QA APK 89c0750 is versionCode 81; the QA app on the KONKR / RP Classic is 82 - Android refuses the downgrade without uninstalling the QA app (its test data), not done without the owner's OK. Needs a PR #25 QA build at versionCode >= 82 (rebase on 0.7.1). The 782 tile / chip / toast steps have no script yet (manual).
- Device(s): KONKR (BW0306N230000845) and / or Thor (3140972f), USB. LEVEL 1 - QA APP ONLY, on its SIMULATED tuner
  (`--es voltcap_test_tunesim on`, then `launch:<key>|<name>|<package>`): nothing real is written - no clock, fan or thermal file.
- Build: the CI QA APK of the PR #25 head named in the packet.
- Tests (~8 min): with tunesim on, launch a simulated game that has its OWN profile -> R1 AutoTDP tap: toast "… saved in <game>'s
  profile", tile shows the new style; hold -> Undo puts it back. Launch one that inherits the device-wide profile -> tap: toast "…
  this session only (the device-wide profile unchanged) · hold to save or undo", tile "… · session"; hold -> Save for this game, then
  Undo. End the game (`end`) -> the session change is gone. No game -> the tile changes the device-wide profile. QA test profile
  (`--es voltcap_test_tune auto:EFFICIENT`) -> session only, no Save row. Tuner page "Now" card: the hint with Efficient on battery
  can't be produced in the simulator without a battery reading - NOT TESTED there (cloud tests cover it). Controller: D-pad reaches
  every row of the hold sheet, first row focused (popclip.sh on the sheet). Restore: tunesim off, test profile off.
- 782 adds: repeat the own-profile / inherited / no-game steps with the R1 Power and Underclock tiles, the Quick Settings Power and
  Underclock tiles (subtitle: this game / this session / device-wide), the notification's Power button and the overlay panel's chips
  (its "Changes:" line, Undo / Save chips). Each press: the toast names the profile and saved / this session / device-wide.
- Pass: toasts, tiles, chips and sheets agree with what changed; nothing written outside the QA app; popclip all-PASS on the sheets.

### HW-38 Real clock / GPU tables, read-only (780, branch claude/autotdp-audit) - OPEN
- **3 Dec 2026, Odin 2 (b92036fb, USB, LEVEL 2 read-only): tables recorded (PASS)** - QCS8550, 3 clusters (16 / 19 / 20 steps), Adreno 9 levels. Found already in force, not set by us: policy3 max 2457600, policy7 max 2841600, GPU max_pwrlevel 1 (performance_mode=1). Finding: /sys/class/gpio5_pwm2/duty is world-writable (rw-rw-rw-) - recorded only. TuneSim now carries the RP Classic / KONKR tables (table:RPC / table:KONKR, TuneReal816Test). hw-20261203-freqtables/b92036fb.txt.
- **3 Dec 2026 (local PC, LEVEL 2 read-only):** RP Classic tables recorded (PASS); KONKR CPU tables recorded, its GPU is Mali (no kgsl) - the tuner has no Mali path, so AutoTDP's GPU caps can't act there (PASS recorded, finding). Thor NOT TESTED (not connected); the cloud audit rerun on these tables NOT TESTED. `docs/qa-evidence/hw-20261203-freqtables/README.md`.
- Device(s): Thor (3140972f), KONKR (BW0306N230000845), RP Classic if connected. LEVEL 2 - PRODUCTION READ-ONLY / no app at all:
  `adb -s <serial> shell cat` of /sys/devices/system/cpu/cpufreq/policy*/scaling_available_frequencies, cpuinfo_max_freq,
  related_cpus and /sys/class/kgsl/kgsl-3d0/gpu_available_frequencies, num_pwrlevels. Nothing written, nothing installed.
- Why: the 780 practical audit ran on ESTIMATED tables (TuneSim.denseTables); caps snap down to a real step, so the real step
  density decides how far a cap really lands. Pass: the tables recorded in docs/qa-evidence/hw-<date>/ and the audit rerun on them.
- Script (781): `bash tools/qa/device/freqtables781.sh <serial>` on the PC - refuses wireless serials and non-USB devices, only
  `cat` / `getprop`, writes docs/qa-evidence/hw-<date>-freqtables/<serial>.txt. ~1 min per handheld.
- Then (cloud): give TuneSim each handheld's real table and rerun AutoTdpPractical780Test (matrix, closed loop, the 781
  verification) - the remaining hardware-only questions are in docs/claude/AUTOTDP_HEATGUARD_AUDIT_779.md (781).

### HW-36 779 AutoTDP / Heat Guard fail-safes (branch claude/autotdp-audit) - OBSOLETE (905: the power tuner is removed)
- **3 Dec 2026 ~22:55: approval packet prepared, nothing run:** docs/qa-evidence/hw-20261203-hw40/HW36-approval-packet.md (needs one more test build + PRestore v3 for fan_mode / duty, the helper rules and the owner's written approval of real fan changes on the RP Classic).
- **3 Dec 2026, rerun (autotdp-99ffbdd, RP Classic with table:RPC + Odin 2 with table:KONKR, LEVEL 1, HOOKS, simulated tuner only): simulated fail-safes PASS** - Curve: duty 25 -> 50 at 60 C; reading lost (temp:none): duty 50 at ~3 s / ~8 s, duty=80 at ~14 s (safe speed after the 6 s grace); blind=true reported, blind=false once readings return; profile back to System: fanMode=4 (fan handed back); fatal=0 both. Real clocks / fan before and after read unchanged (read-only). The real-fan part: NOT TESTED (no approval for fan changes). docs/qa-evidence/hw-20261203-tdp816/.
- **3 Dec 2026: NOT TESTED.** Simulated part: same build blocker as HW-39, and TuneSim has no hook for a missing temperature reading or its fan (addFan) - the blind sheet / fan-safe-speed / fan-release steps can't be driven on a device. Real fan / clocks: waits for the owner's approval.
- First, without approval: the QA app's tuner simulator (TuneSim, `voltcap_test_tunesim`) on the RP Classic / Thor - Level 1, nothing
  real is written: Heat guard sheet says it is blind when no reading; fan curve held at its safe speed; fan released on service stop.
- Only with the owner's explicit approval (real fan / clocks): fan Curve with the temperature read failing (e.g. the root service
  stopped) - the fan goes to >= 80 % within ~6 s; stopping the tuner service hands the fan back to the handheld's mode.
- See docs/claude/AUTOTDP_HEATGUARD_AUDIT_779.md (F1-F3, O1-O4).
### HW-143 Update 956, layouts as pictures and the museum's gold dates (Thor first, then Flip 2; LEVEL 1, QA app) - OPEN
1. R1 > Layout: the window opens on the layout in use, its picture lit. Go through all groups with the D-pad, single steps and held, down to the buttons and back up. Nothing jumps back, every picture is there, no name cut. Seconds until the pictures stand (a recording).
2. A on another layout: the light goes to Apply, a second A changes the home. Once more with B: nothing changes. Put the first layout back.
3. Settings > Home > Layout & presets: "All 53 layouts" opens the same window; choosing one shows its picture and "Use ... as it is", and the home only changes with that.
4. popclip on that window (Thor and Flip 2).
5. Case flow, Hero tiles, Channel grid, Cube menu, Blades: L2 / R2 through the categories; the name stands whole at the top, clear of the clock, and nothing else moves.
6. Museum (`museum911.sh run TAG 12`): a mastered game from the front and from the side: the gold plate sits in the frame, the day is right and can be read; the plaque under it doesn't touch it. A game without a known day says only "MASTERED".

### HW-142 Update 955, Volt IQ cards and the museum's wings (Thor first, then Flip 2; LEVEL 1, QA app) - OPEN
1. "What should I play?": three cards of the same size, the first lit; Left / Right go through them, L1 / R1, X, Y as before, A opens the game. No word cut in half, warnings whole, also on the Flip 2.
2. popclip on that window (kinds Anything, Travel, Battery Saver).
3. `museum911.sh run TAG 12`: opens without standing still (opening.txt); pictures 6rooms, 8consoles, 8console, 8consolecard, 8finished. "pace" in the log in the entrance, turning once round on the spot, and in each wing, in LIGHT and FULL, beside the numbers of HW-111.
4. On foot with the sticks: from the entrance left into Your Consoles and back, right into Most Played and on into Finished Games. No sticking in a doorway, no black gap while a room comes in, no wall seen through.
5. A console's card, "Show its games": the home shows that console. Back in the museum you stand where you were.

### HW-141 Update 954, names and Game shelf (either handheld; LEVEL 1, QA app) - OPEN
1. Search the library for a game with an accent in its name, typed without it (pokemon). It is found. If there is none, give a game in the QA app such a name by hand and put the old one back.
2. L3, the letters: going right through them always moves down the list, "The ..." games are under T.
3. Game shelf with the biggest console: single steps and a held direction, both ways. The case comes out and goes back as before, no case blinks. Frame numbers of a 10 second hold, beside those of an earlier build if there are any.
4. (Thor) Record crate, a game without a story: the lower page shows its picture or its cartridge under the line; with a story the text has the room.

### HW-140 Update 952, small 3:2 screen (GT78 / KONKR if USB-connected, else Flip 2; LEVEL 1, QA app) - OPEN
1. Settings > Home > Layouts: the presets "Spotlight · row & menu", "Green board", "Low icon bar" and "Card collector": no part lies over words, keys or the card.
2. Cardboard box, a console with more than one box: the label is one line at the top, both arrows are whole and turn the box, the first cases' names can be read.
3. The category page with wide cards: no cut names, the last row whole; with many categories it scrolls as before.
4. (953, Thor) Panel dashboard with music playing: Edit Home, add Award and News. They stand under the player card, the music keys are free and work; off again afterwards.

### HW-139 Update 951, music by D-pad (Thor; LEVEL 1, QA app) - OPEN
1. With a song playing, tap the small player: the big one opens with Play lit, and A pauses at once.
2. Second screen, music page: Up from Play lights the timeline. Left and Right move ten seconds, three quick presses move thirty; Down goes back to the keys.
3. With Spotify: shuffle can be lit and pressed there.
4. Lower screen in Icon bar or Console hub: the Statistics tile shows the most played game with its cover, whole, and stays the same from game to game.

### HW-138 Update 950, second screen by D-pad (Thor; LEVEL 1, QA app) - OPEN, FIRST ON THE THOR
1. Tile home, Live tiles: Down onto the lower screen, Up to its top row, Right, Right: the Dashboard key lights, A opens the dashboard, B / its back key returns.
2. Magazine and two other lower pages: A on a key that turns the page or changes the game: a key stays lit, the next A does something at once.
3. Settings > Second screen, the "Classic" look: Left / Right along the page tabs, A opens the page, all tabs to the last one; the look put back afterwards.
4. Music playing, the Music page in each of its layouts: previous, play, next, lyrics, volume and Close by D-pad. The big player open: the light never goes to the dock behind it; after Close a key is lit.
5. Achievements page and Games page: Down through a long list and back Up as before (the same code).
6. Arcade, a game without a picture: its console stands in the popup's frame.

### HW-137 Update 949, game popups, sharp console (Thor, Flip 2; LEVEL 1, QA app) - OPEN
1. Hero: L1 / R1 through the popup's pages - the page names in one row, nothing moves but the lit one.
2. Bubbles, popup opened from the search or the second screen, a game with a long story: Right goes to the white panel, Down reads to its end, Left goes back to the keys.
3. Live tiles: achievements and options pages - the lit row easy to read.
4. Voltcap row: step between a game with a picture and one without: the drawn console is sharp, no flash or jump between them, also with the direction held.

### HW-136 Update 948, even shelves and soft line ends (Thor, Flip 2; LEVEL 1, QA app) - OPEN
1. Rental shop in All (several consoles): boxes on a shelf at one height, no gap or jump while Right is held to the last box and back; L2 / R2 keeps shelves and sign still. Frame times of Right held beside qa-939's, same battery level.
2. A long name in Voltcap row, Resume's achievements card and a game popup: soft at its right end, still slides whole; no dark box round the letters on a light theme.
3. Library: the story rolls slowly, the panel above and under it stands still from game to game.
4. Spotlight (Home menu look): the category's name starts under the profile picture, for a short and a long category.
5. Thor, second screen with Cube, Bubbles and Orbit: the four covers one size; a tap on one goes to it.
6. Only where Spotify is connected already: the full player shows cover, bar, play keys, volume and both lower buttons without scrolling.
7. Pocket camera, a game with a long achievement text: open it, Down reads to its end and then goes on, ten times in a row, fast and slow (D1036: once it stood still in a cloud test).

### HW-135 Update 947, shorter Settings and the Cinema category screen (Thor, Flip 2; LEVEL 1, QA app) - OPEN
1. Settings opens with the normal (short) view: count the sections in the list (11; 12 with a second screen) and take one picture of each section's first page.
2. Controller only: Theme › Screensaver, Library › Covers & details, Library › Emulators & BIOS, Sync › Backup. Each opens with one press, B goes back to the same row, a second B to the list, the light never lost. The same by touch with the ‹ row.
3. "More on this page" on Home › Layout options and on Library: the rest appears in its place, the light stays on the page, nothing jumps to the top.
4. Search "covers", "backup", "visualizer", "BIOS": each result says where it is and opens lit there, also things the short view leaves out.
5. Flip 2: the search beside the title; up from the chips reaches it, the keyboard opens, B closes it. First row of a page not cut by the chips.
6. Values before and after the update the same (theme, layout, screensaver time): nothing reset.
7. Flip 2, category screen Cinema: the lines about the console end above the posters, on three consoles.

### HW-134 Updates 944 to 946, the Twin spiral background and whole covers in the lower lists (Thor, Flip 2; QA app)
1. Settings › Theme › Anime › Twin spiral, background Animated: it turns slowly and smoothly, no steps, no seam or jump. Frame times at rest and while going through games (HwFps idle + walk) beside Holo foil's, both at the same background quality.
2. Names, status bar and parts readable on it in Trading cards, the Voltcap row and Timeline; the thumbnail in the theme list; the second screen with it.
3. Thor, second screen with Resume, Arcade, Night and Timeline: the small covers in the lists whole, names in one line.
4. Trading cards with tall covers: the title at the cover's top is whole in the card's picture; opening and closing the card doesn't jump.
5. Put the owner's (QA app's) theme and background back.

### HW-133 Updates 940 to 943, long names beside the parts you place (LEVEL 1, QA app) - OPEN
On the Thor and the Flip 2, five minutes. Note the parts' places first and put them back at the end.
1. Voltcap row, Game shelf, Circuit board, Cross menu, Spotlight, Tile home: Edit Home, Achievements and Description on, Achievements put right beside the name of a game with a short name. Ten games through, short and long names: the name ends before the part and slides, its letters stay the same size, no part moves or changes size, no words on each other.
2. The same with the music player beside the name, a song playing.
3. Description on a game with a long story: it rolls slowly in its box, the box stays as it is; with another part under it, it ends before that part.
4. Tile home on a game with a very short name (four letters or fewer): no crash. Three times through the whole row.
5. Resume & discover: the Achievements card shows whole rows only, nothing on the word "Achievements".
6. Any six popups and Settings > Home in a pale theme (Lobby): icons in place of coloured emoji, white words on blue keys.
7. (941) Pocket Quest, Cover details, Hero carousel, Tile home: ten games through, short and long names. Only the words change: the lines under the name, Hero's panel and the letters' size stay as they are.
8. (942) A game with a very long name: its popup in Case flow, Airy, Arctic, Storage (Flip 2 / Nova size most of all), and the second screen's lists (Night, Rental shop, Timeline, Resume): the name as large as the others, the story whole, nothing under anything.
9. (943) Timeline by release year with the preset Release history, at a year with many games and at the last year: nothing over a cover, every year at the same height. Case flow with the music player: the line under the name whole. Circuit with the player (Thor): a gap to the covers.

### HW-132 Update 937, the game popups that look like their homes, two fuller lower pages (LEVEL 1, QA app) - OPEN
On the Thor; points 1 and 2 also on the Flip 2. Ten minutes at most with HW-130 and HW-131 in one go.
1. Circuit board, a game's popup: the cover sits as a chip beside the sheet, current runs in the wires, the achievements are a row of cells. Open and close five games: no flash, the cover there at once. L1 / R1 through its four pages. Popclip on each page; late frames (`gfxinfo`) while it stands, beside another popup's (the current is drawn every frame).
2. Spotlight, Live tiles, Icon bar, Resume & discover, Timeline, Orbit, Memory card, Panel dashboard, Console hub: open one game each, a picture, popclip on the first page. The cover stands right beside the words, every key is on screen without arrows, nothing overlaps.
3. The same on a game nothing is known about (no cover, no story): the console's picture or the sheet, no big empty box.
4. Lower screen in Icon bar, Blades, Cross menu and Console hub: the wide Statistics tile shows the time and the last seven days; each of the eight tiles opens its page by a tap and by the lower screen's A.
5. Lower screen in Resume & discover and Hero tiles with few games to continue: the last seven days stand under them; a press opens the calendar on the main screen, B closes it.
6. Channel grid in a category with fewer games than places (938): faint empty channels in the free places, in the light, dark and OLED colours; the D-pad never lands on one, a tap on one does nothing, going to another category shows no flash.
7. The same in File select, Hero tiles and Twin icons (939), and Pocket camera with two to five games and Endless on: no photo twice in the album. Second screen in Bubble home, Cube menu and Orbit in a category with two games: one pick, more about the game you're on beside it.

### HW-131 Update 936, Cube menu's game popup and the fuller lower screen (LEVEL 1, QA app, Thor) - OPEN
1. In a category with four games of one console: Hero carousel, Cardboard box, Spotlight: the covers under "More on ..." stand two and two (a game without details), each picks its game with one tap and with the lower screen's D-pad.
2. Cinema, Card binder, Terminal and Green Core on a game you never played: covers at the foot; going from game to game they keep their size and place.
3. Memory card and File select on a game without saves: rows of free slots, the words right under them.
4. Card binder on a game with achievements, at the handheld's own text size: every line under the cards is whole.
5. Timeline: the lower page shows the last seven days as the play calendar has them; a tap and the lower screen's A on it open the calendar on the main screen, B closes it.
6. PXPlay open for a few minutes by hand, then Stats > this week's recap: PXPlay stands there by its name with its icon; its time is the calendar's for that day, not twice as much.
7. Cube menu, a game's popup: the violet room with the cover on the cube. Five games opened and closed: the cover flies from the row onto the cube and back, no flash, no second cover. L1 / R1 and Left / Right of the keys as before; a tap on the cube's top, right side, small cube and cover opens Details, Achievements, Options, the game. Popclip on all four pages; late frames while it opens and while it stands (`gfxinfo`) beside another popup's.

### HW-130 Update 935, the two lines joined (LEVEL 1, QA app) - OPEN, START HERE
One build holds what qa-932 / qa-934 and qa-847 / qa-850 had each for itself. On the Thor unless it says otherwise; about six minutes.
1. Installs over the build that is there, everything as it was: layout, theme, home parts, categories, Widget Board. Ten cold starts, 0 crashes, no "isn't responding" (the joined app is larger: note the start times beside those of qa-932).
2. Both screens together in Voltcap row, Tile home, Case stacks, Terminal and TV room: the lower screen is the layout's own page, not the dashboard. L2 / R2 and the lower screen's two category keys change both screens together; **a category picked by its name on the lower screen opens even when it is empty** (new).
3. Play calendar from the flame card and from the lower screen's Widget Board; Settings; R1; a game's window with its Achievements; Volt IQ: whole, every word reads, in Bubble home (pale), Terminal and Channel grid, and with the Lobby theme. Popclip on each.
4. R1 panel: every tile of the home's page is there, the first press and L1 / R1 as before (its code was split in two).
5. Settings > Second screen: the mode can be changed and stays; with "Universal dashboard" the dashboard's pages as before.
6. Ten minutes with both screens on: memory and late frames in Case stacks beside qa-932's numbers (`held925.sh`, mode `all`).

### HW-129 Update 934 (LEVEL 1, QA app) - OPEN
1. **D1001:** Widget Board (lower screen) > "Add a widget from another app..." > "Digital clock", five times (taken off again each time): is the clock drawn within about 15 seconds without opening Edit? Note each time how long it took. Take the widget permission back at the end.
2. **D1000, with the owner (their PS5 game and their yes to Android's question):** Play on the game: `adb logcat -d | grep "LAUNCH planned widget"` names the key and its size against the whole widget; PXPlay stays closed. Then the game's real cover and story with the made-up pictures off. No names of their games in files.
3. Play on a ROM game: "LAUNCH planned[0]" stands in the log, nothing starts.
4. The PXPlay game's window > Options: "App settings - Android's page for the app it came from".

### HW-128 Update 933, what the Thor found in qa-932 (LEVEL 1, QA app) - OPEN
1. **D998:** Edit Home, move a part, Start: Edit Home ends and NO window opens. The same with B, and with Start held for two seconds. The next Start press opens the game's Options as always.
2. **D999:** Tile home, Edit Home > + Add > Play streak: the line says that it has no free place, the part is selected; move it, Start: it stands on the home screen where you put it. Also without moving it. Then take it off again.
3. **Widget Board** (lower screen), Edit, "+ Play calendar" with at least three widgets on it: the board goes to the calendar. Take it off again.
4. Settings > Library > PXPlay games: "Start PS5 game" first and lit. B, nothing added.
5. Settings, Cube menu's Layout options: one sentence under Look, "More" opens the rest, by pad and by touch.

### HW-127 Update 931, games out of PXPlay (LEVEL 1, QA app) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-932-7eebdff, PXPlay 9.0.0, the owner at the Thor for the choice: 1, 4, 5 PASS, 2 PASS but for the game's own cover and story, 3 PXPlay stays closed, the key can't be read (D1000)
Results: docs/qa-evidence/hw-20270101-932/RESULTS.md. New: D1000 (the line "LAUNCH planned widget" is never written), D1001 (a widget on the board empty until Edit, once in two). Left: 2 the real cover and story, 3 the key's size (needs D1000), 6.
Reading only first: `adb -s <serial> shell dumpsys package psplay.grill.com | grep versionName` and `adb -s <serial> shell dumpsys appwidget | grep -i -A12 psplay` (which widgets it has, their size, a configure page). Not installed: write NOT TESTED, install nothing.
1. QA app > Settings > Library > "PXPlay games". Android asks once whether Voltcap may show widgets; then PXPlay's own page to pick the game (the owner picks: it is their account). Note every screen in between and which of PXPlay's widgets is the one for a game.
2. "Is this the game?" shows the game's name (or "Which game is it?" and the name is typed). Add: a PlayStation 5 game in the QA library, with cover and story after a moment. Its window has no "Emulator for" and no "Achievement matching", and has "Remove shortcut".
3. Play in the QA app is blocked on purpose: `adb logcat -d | grep "LAUNCH planned widget"` names the key it would press; it must be about as large as the whole widget, not "none". PXPlay itself is not started by the check. Whether the press starts the game on the console shows only in the published app.
4. Cancel in PXPlay's page, and B on each card: nothing added, no second widget in `dumpsys appwidget`.
5. Settings > Second screen tools > Add a widget (any app): lands on the Widget Board as before (D997).
6. (932) Only if PXPlay is installed and the owner opens it: PXPlay's options in the QA app > "Show in Continue playing" on, Usage access allowed for the QA app by the owner; after ten minutes in PXPlay the play calendar shows about ten minutes under "PXPlay" today. Off again afterwards.

### HW-126 Updates 929 and 930 (LEVEL 1, QA app) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-932-7eebdff, 0 crashes: 1 measured (no difference between all and nogpu, both 24 to 37 % late; qa-924 had 99 %), 2, 3, 5 PASS, 4 PASS in the Voltcap row, FAIL in Tile home (D999), 6 Music PASS. The Flip 2 was not connected: OPEN for it
Results: docs/qa-evidence/hw-20270101-932/RESULTS.md. New: D998 (Start ends Edit Home and opens the game's Options too), D999. Left on the Thor: 1 a mode with the old buffer width (nogpu keeps the narrow ones), 3 popclip, 6 Stats' gap (D995).
1. **Case stacks with Right held (D137, D965), FIRST:** `tools/qa/device/held925.sh` with the modes `all` and `nogpu`, in turns, three times each: `nogpu` is the old way in the same build. Late frames, "sync + upload" and memory of both. One number alone says nothing, only the pair does.
2. Case stacks, Case flow, Game shelf: the cases look as before (no blur, no wrong colours, no blank spine), also after Settings and back and after a theme change.
3. **Play calendar:** `voltcap_test_playfix on`, then Stats > the flame card (or `--es voltcap_test_calendar on`). D-pad: a day; L1 / R1 and L2 / R2: a month; Y: today; A: that day's games, A again: the game's window; B goes back step by step. Touch: a day, a swipe for the month. Popclip on it. `voltcap_test_playfix off`, no play time at all: the calm empty page.
4. Edit Home > + Add > "Play streak" in Voltcap row and Tiles: whole, not on other text, a tap opens the calendar; take it out again.
5. Lower screen > Widgets > Edit > "Play calendar" in its three sizes; a press opens the calendar on the main screen. Take it off again.
6. Stats without play time: a gap above the card (D995). Lower screen, Music with nothing playing: sign, line and key (D996).

### HW-125 Update 928, long explanations (LEVEL 1, QA app) - RUN 1 Jan 2027, AYN Thor, qa-932-7eebdff, 0 crashes: 1, 2 PASS. The Flip 2 was not connected: OPEN for it
Results: docs/qa-evidence/hw-20270101-932/RESULTS.md. Cube menu still has a paragraph of six lines about the Hub look above the short one.
1. Settings > Home > Layout options in Arcade cabinets, Cube menu, Case stacks: one sentence and "More". By the pad: Down reaches More, A opens it, the page does not jump, Down goes on to the first option. By touch: one tap.
2. Settings > Home > Move & resize: the buttons as small pictures, whole; with a finger they are not there.
### HW-124 The handheld wakes at 80 % (D992) - RUN for the Thor 1 Jan 2027 (reading only, the published Voltcap 0.7.2, PRODUCTION evidence): the stop leaves the charger plugged, no wake at 80 % in two recorded stops with the screen off. The Flip 2 was not connected: OPEN for it
Results: docs/qa-evidence/hw-20270101-924/RESULTS.md. On the Thor `-plugged` is not the reason; Android's history of 1 Jan had no 78 to 82 % in it (the level stayed at 87 to 90 %). What woke the owner's Thor is not explained: read it again right after it happens.
The owner's published Voltcap does the charging; the QA app never touches it. Read only: no setting, no write to a charging file, nothing started, stopped or cleared. Nothing has to be charged for it, Android kept the history.
1. `adb -s <serial> shell dumpsys battery`; `adb -s <serial> shell dumpsys power | grep -iE "wake|plugged"`; `adb -s <serial> logcat -d -b system,main,events | grep -iE "Waking up|WAKE_REASON|screen_toggled|battery_status|power_screen"`.
2. `adb -s <serial> shell dumpsys batterystats --history > history.txt`: the lines from about 78 % to 82 % of the last charges. Wanted: does `-plugged` / `+plugged` stand beside `+screen`, once or again and again, and how far apart. Copy those lines only (the whole file names installed apps: keep it out of the results).
3. Which switches exist and how they stand (reading only, "Permission denied" is a result too): `ls /sys/class/power_supply /sys/class/power_supply/battery /sys/class/qcom-battery`; `cat` of `battery/input_suspend`, `battery/battery_charging_enabled`, `battery/charge_control_limit`, `battery/charge_control_end_threshold`, `usb/online`, `usb/present`, `qcom-battery/restrict_chg`, `restrict_cur`.
4. Answer: on which of the two it happens, and is `-plugged` the reason. If the screen came on without a change of plugged, write down the wake reason Android names: then update 927 is not the whole fix.
The fix itself can only be seen in the published app (Level 3, the owner's step).
### HW-123 Update 926, homes without games (LEVEL 1, QA app) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-932-7eebdff, 0 crashes: 1, 2, 4 PASS. 3 only with an empty library. The Flip 2 was not connected: OPEN for it
Results: docs/qa-evidence/hw-20270101-932/RESULTS.md. Twin desk says 'No games match' in its line at the foot, without a card.
1. Hide the games by a search for a word that fits nothing, in five homes (Hero, Grid, Panels, Dashboard, Twin desk): the card with the magnifying glass and "No games match", whole; B or clearing the search brings the games back.
2. An empty category (Favorites without a favourite): "Nothing in this category yet", L2 / R2 go on.
3. Only if the QA app's library is empty anyway (never empty it for this): "No games yet", A and a tap on Add games open the ROM folders, B leads back to the home.
4. Achievements as badges: the percentage directly under the name. Panels: "Systems" below can be read.
### HW-122 Case stacks with Right held: where the time goes (D137, D965; LEVEL 1, QA app, AYN Thor) - RUN 1 Jan 2027, AYN Thor, qa-924-c4f3442, one run of each mode: sync+upload is the slow stage in `all` (18.4 ms of 64.8, the rest is waiting); nodepth (26 % late), nomirror (41 %), flat (58 %) make it clearly better, nowarm doesn't; all and all2 do not differ
Results: docs/qa-evidence/hw-20270101-924/RESULTS.md, the whole table.
Works with qa-924-c4f3442 (its hooks are in it already); the script and the reader are in the branch since update 925.
1. Push `tools/qa/device/held925.sh`, `vqa.sh` and `qaguard.sh` into one folder on the device, `sh held925.sh held1`. Made-up covers as in the runs before. It saves the settings first and puts them back. If `vqa.sh hold` can't hold a direction on this device, use the way of the earlier D137 runs, the same for every mode.
2. Pull `/sdcard/pc/held1`, `python3 tools/qa/tools/framestats.py --stages held1`: copy the whole table into RESULTS.md. `all` and `all2` are the same thing at the start and at the end: if they differ a lot, say so, the rest is then no proof.
3. Wanted: which stage of a frame is the slow one in `all`, and which single mode (nomirror, nodepth, nowarm, flat) makes it clearly better. No fix, no guess.
### HW-121 Update 924 (LEVEL 1, QA app) - RUN 1 Jan 2027, AYN Thor, qa-924-c4f3442, 0 crashes: 1 PASS (D966). 2 needs a 4:3 handheld: OPEN
Results: docs/qa-evidence/hw-20270101-924/RESULTS.md.
1. What should I play?: R1 six times to Travel, close, open again - by the pad and by touch, three times each: Travel stands whole and underlined in the strip (D966). Then L1 back, a swipe of the strip by finger: it stays where the finger left it. The strips of Settings and of a home (Library, Live tiles) as before.
2. Only with a 4:3 handheld (RP Nova): Twin desk, Twin icons, Twin showcase fill the width, the calendar can be read, the lit row's frame is whole (D988).
### HW-120 Update 923, backgrounds and main screens (LEVEL 1, QA app) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-924-c4f3442, 0 crashes: 1 PASS for the twelve scenes (D982 to D984 only seen blurred behind the Voltcap row), 3 PASS (D986), 4 PASS; 2 NOT TESTED. The Flip 2 was not connected: OPEN for it
Results: docs/qa-evidence/hw-20270101-924/RESULTS.md. Left on the Thor: 1 the same backgrounds in a home that doesn't blur them (D982 to D984), 2 a song with a long name (the made-up one is short), 1 Mountains forming with a song (without one it does not move), 3 popclip.
1. Settings > theme, one after the other: Leaf shade, Night drift, Summer festival, Terra, Mountains forming, Cover tunnel, Comic pages, 16-bit cartridge, Handheld, Hex lattice, Handheld boot, Summer sky (the music ones with music playing). Each is the moving scene, not the plain fallback picture; no straight cuts; it runs as smoothly as before (Summer festival and Cover tunnel: gfxinfo, 20 s). Afterwards the theme that was set before (D982 to D984).
2. A song with a long name on Tape deck or Polaroid: two lines, whole (D985).
3. File select: a yellow and a green file, its window, Details and Options: name, page name and stars easy to read, nothing cut (D986). popclip on one.
4. Arcade, Magazine, Orbit deck (a name of two lines), Pocket classic: look once; nothing on each other.
### HW-119 Update 922, game windows and lower-screen pages (LEVEL 1, QA app) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-924-c4f3442, 0 crashes: 1 PASS, 2 PASS, 3 PASS but for Music (D996), 5 PASS (D981) but for D995. The Flip 2 was not connected: OPEN for it
Results: docs/qa-evidence/hw-20270101-924/RESULTS.md. New: D995, D996. Left on the Thor: 1 popclip, 3 the taps on a folder and on a music app, 4 (no News came to the foot), 6 only with large text, Stats' fifth number (needs a game marked as finished).
1. A game's window > Options in Voltcap row, Case stacks, Bubble home, Library panel, Disc station, Resume & discover: a sign before every line, nothing cut; the D-pad goes through every line as before, A opens the right one. popclip on two of them.
2. The same windows' first page with a well-known game and with one never played: the story stands in the free half, ends with a whole sentence, the keys haven't moved.
3. Lower screen: Games (few consoles), Music with nothing playing, Details of a game without pictures, Performance, Widgets: filled, nothing cut; a tap on a folder and on a music app does what it says.
4. Timeline with News or Achievements at its foot: the cards end above them (D975).
5. Coverflow details' window > More: the name still stands above the keys (D981). Stats: the five numbers on one line.
6. Only if the handheld already has large text: Night menu and Rental shop, Options: Continue clear of the page, whole (D980).
### HW-118 Update 921, icons and empty pages (LEVEL 1, QA app; in qa-921-60c34f4) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-921-60c34f4, 0 crashes: 1 PASS, 2 PASS for Achievements (D972), 3 PASS for month and week (D973), 4 PASS (D974), 6 PASS for Who is playing? and Resume home; 5 NOT TESTED. The Flip 2 was not connected: OPEN for it
Again, 1 Jan 2027, AYN Thor, qa-924-c4f3442 (docs/qa-evidence/hw-20270101-924/RESULTS.md): 3 'Last year' PASS; opened by touch, the first A changes nothing on the screen, the second one works.
Results: docs/qa-evidence/hw-20270101-921/RESULTS.md. Nothing new. Left on the Thor: 1 popclip and one emulator's own picker, 2 Profile, RomM, Steam, 3 'Last year', 5, 6 What's new and a guide's chapters.
1. Sort games, a game's Status, Emulators (and one emulator's picker), Edit Home > + Add and Elements: icons beside the words, nothing cut, the D-pad goes through every line as before. popclip on two of them.
2. Achievements (every game), Profile, RomM and a Steam game's achievements while that account is NOT connected (never disconnect one for this): the button is lit when the page opens; A closes the page and opens that very setting (D972). B from there goes home, no second window behind.
3. Recap, week, month and year: the empty one shows "Last ..."; A goes there, the pad still works as its line says (D973).
4. Timeline with everything never played: one big row, its name whole, the heading once; with Release year: the small rows below as before (D974).
5. Lower screen while a game runs: the cover at full height, time, total and achievements beside it, "Back to Voltcap" whole.
6. Who is playing?, What's new, Resume home with a game never played, a guide's chapter list: look at them once.
### HW-117 Updates 919 and 920 (LEVEL 1, QA app; in qa-920-813c18d) - RUN 1 Jan 2027, AYN Thor, qa-921-60c34f4, 0 crashes: 1 FAIL for What should I play? (D966: opened again, Travel is out of sight), PASS for Settings and a home's strip; 2 (D967), 3 (D968), 5 (D970), 6 (D971) PASS; 4 PASS for the dark box (D969), a scan arriving NOT TESTED; 7 memory and late pictures not better (D965, D137), three runs. The Flip 2 was not connected: OPEN for it
Again, 1 Jan 2027, AYN Thor, qa-924-c4f3442 (docs/qa-evidence/hw-20270101-924/RESULTS.md): 1 PASS (D966). 4 a scan arriving NOT TESTED again: none came in the film. 7 see HW-122.
Results: docs/qa-evidence/hw-20270101-921/RESULTS.md. Left on the Thor: D966, D965, D137, 2 popclip, 4 a scan that arrives.
1. What should I play?: pick Travel with R1, close, open again: Travel stands whole in the strip, a game is lit (D966). The same with a late tab in Settings and in a home's category strip: up into the strip and down again, the chosen tab is back in view, nothing jumps or trembles.
2. A long popup (Steam games, Emulators, Sort games, a game's Options menu) by D-pad to its last line and back: the edge fades, the lit line is whole and clear of it, nothing trembles (D967). popclip on two of them.
3. Achievements, Timeline: times fit the handheld's clock, 12 or 24 hours as Android is set (look only, don't change it) (D968).
4. Game shelf, a game whose scans were never looked up (a newly added one): the case is never an empty dark box for longer than about a second; when the scan arrives it fades in, nothing jumps (D969). Without internet only if the handheld already is offline: Wi-Fi is never switched for this.
5. Edit Home > + Add, and Sort games, with the biggest Android text size the handheld already has (don't change it): the popup stands still; with it open and nothing pressed for 10 s, `dumpsys gfxinfo com.shelf.launcher.qa` counts hardly any new frames unless a label slides (D970).
6. Volt Museum, the first picture with R1: its plaque can be read to the last line; the row of buttons stands at the entrance only (D971).
7. Case stacks, All: the memory steps of HW-116.2, four runs of this build, and how many frames come late with Right held (D965, D137). No empty case, no torn front.
### HW-116 Update 918 (LEVEL 1, QA app) - RUN 31 Dec 2026, AYN Thor, qa-918-fb8aefb, 0 crashes: 1 PASS (D964), 2 FAIL for the memory (D965, no lower than qa-917, four runs of each), PASS for the pictures
Results: docs/qa-evidence/hw-20261231-918/RESULTS.md. Nothing new. Left: D965, D137.
1. What should I play?, R1 one by one to the last kind and L1 back, then quickly: the lit kind always stands whole, never under the fade (D964). The same in Settings' and two homes' category strips with many consoles: nothing jumps.
2. Case stacks, All, app fresh: `dumpsys meminfo` TOTAL PSS, Native Heap and Graphics after the start, straight after Right held 2 s five times, and one minute later (D965; qa-917: 171, then 619 MB TOTAL). Pictures as before: no empty case, none torn or black.
### HW-115 Update 917, the museum opens; blank cases; small things (in qa-917-9236b5b; LEVEL 1, QA app) - RUN 31 Dec 2026, AYN Thor, qa-917-9236b5b, 0 crashes: 1 to 4 PASS, 5 PASS for the picture, not for speed (D137) and memory (D965), 6 in part. The Flip 2 was not part of it: OPEN for it
Again, 31 Dec 2026, AYN Thor, qa-918-fb8aefb (docs/qa-evidence/hw-20261231-918/RESULTS.md): museum911.sh as it is PASS; 6 PASS for the theme list's first 30 rows and for Overlays over games. Left on the Thor: the overlays' corners (only with Stats, Music or Trophies on).
Results: docs/qa-evidence/hw-20261231-917/RESULTS.md. New: D964, D965. Left: Overlays over games, the rest of the theme list, museum911.sh as it is.
1. **First:** `--ei voltcap_test_museum 12` five times (fresh start twice, after another app, after sleep and wake, quality Full): the rooms appear each time, the first button works, no "isn't responding" (D956). Then `tools/qa/device/museum911.sh run TAG` and its restore.
2. Stand 3 to 8 m from the pictures and look at them from the side: no stripes (D957). logcat: `full=true` on Automatic on the Thor, pace while walking (D958).
3. List on, list off again in the open museum, A on a picture, B: the card closes, you stay in the room (D959). A tap on the floor walks there and stops before walls and benches.
4. What should I play?, L1 / R1 to a kind without games: the light stays on that kind (D960).
5. Case stacks, category All, app fresh: Right held 2 s at once, filmed: no case is an empty colour (its console is on it) (D954); then gfxinfo as in HW-110.1 and TOTAL PSS, both builds started the same way (HW-110.3).
6. Screensaver theme list and Overlays over games by D-pad: every theme and corner reached, nothing skipped; put back.

### HW-114 Update 916, no bigger text sizes any more (in qa-917-9236b5b; LEVEL 1, QA app)
RUN 31 Dec 2026, AYN Thor, qa-917-9236b5b (docs/qa-evidence/hw-20261231-917/RESULTS.md): 1 and 2 PASS; which text size key is lit with a saved Large NOT TESTED.
1. Settings, Theme, Size & text: Text size offers Small and Normal only. A QA app that had Large or Larger saved shows Normal; everything else is as it was.
2. Easy to see on: frame, contrast and heavier letters as before, the letters no bigger.
**The owner took Voltcap's bigger text sizes out (31 Dec 2026): "at the largest text" in HW-112, HW-113 and older points can't be set in Voltcap any more. Those points are closed as not needed, unless the handheld's own Android text size is already set large (never change it).**

### HW-113 Update 915, popups and pages at the largest text - NOT NEEDED since 916 (see HW-114)
Run before 916 was known, 31 Dec 2026, AYN Thor (qa-915-9653854, docs/qa-evidence/hw-20261231-915/RESULTS.md): 2 Wall PASS, Cinema, Stage, Drawers, Vault, Constellation FAIL (D961), Channel menu NOT TESTED; 1 and 3 NOT TESTED. New: D963.
1. Thor, largest text in Voltcap and Android as they are: lower screen, Music page with a song on: previous / play / next at full size and working by touch; the same in the full player on the main screen.
2. Largest text: the category pages Cinema, Stage, Constellation, Drawers, Vault, Channel menu, Wall on a console with a long name: the short name stands still, nothing cut; at normal text as before.
3. Lower screen, Add to dock: app names whole.

### HW-112 Updates 913 and 914, game windows at the largest text - NOT NEEDED since 916 (see HW-114)
Run before 916 was known, 31 Dec 2026, AYN Thor (qa-915-9653854, docs/qa-evidence/hw-20261231-915/RESULTS.md): 1 PASS, 3 in part (Storage menu FAIL, D962), 4 Night PASS, the rest NOT TESTED.
Level 1, QA app only. Font 1.6, parts 1.5 by the hook, never the device's own setting; put back.
1. Magazine: Play whole, the other keys reachable with the D-pad; Live tiles: the name whole, the picture under it; Case flow: name whole; Artwork library: a real picture, not a strip; Disc station's top line.
2. The same five at normal text: as before.
3. (914) L1 / R1 to Achievements in Storage menu, Live tiles, Memory card, Arcade, Twin desk, Terminal: the lit one whole with its description; an earned one still says when; held Down stays smooth.
4. (914) Details in Tiles, Channel grid, Game shelf, Night, Storage, Twin desk: opens on the console and the year; Down goes on to the story, Up back to the top.
5. (914) Record crate, largest text: Details and Achievements show Play first, Down shows the other key.

### HW-111 Update 911, Volt Museum (branch `claude/volt-iq-museum`) - PARTLY RUN 31 Dec 2026 on the Thor (qa-915-9653854, 0 crashes): **D956 first, the museum doesn't open**; by way of the list 2, 5, 7 PASS, 1 PASS but for D957, 3 PASS but for the tap on the floor, 4 and 6 measured (D958), 8, 9, 11 in part, 10 NOT TESTED. The Flip 2 was not connected: OPEN for it
Again, 1 Jan 2027, AYN Thor, qa-924-c4f3442 (docs/qa-evidence/hw-20270101-924/RESULTS.md): 5 `drawn` stood still for 16 s and for 36 s; in between the view moved by itself for about 5 s (hand, stick or the app: not known).
Again, 31 Dec 2026, AYN Thor, qa-918-fb8aefb (docs/qa-evidence/hw-20261231-918/RESULTS.md): 8 PASS for the three looks, 5 drawn doesn't grow in 6 s and no lines once closed. Left on the Thor: 5 a whole minute and battery, 8 the shortcut when off.
Again, 31 Dec 2026, AYN Thor, qa-917-9236b5b (docs/qa-evidence/hw-20261231-917/RESULTS.md): it opens (D956), D957 to D959 fixed, 60 a second in Automatic; 3 PASS, 8 off PASS for the chip, 9 PASS on the Thor, 6 measured once more. Left on the Thor: 5 battery and gfxinfo, 8 the shortcut when off, 10.
Results: docs/qa-evidence/hw-20261231-915/RESULTS.md. New: D956 to D959.
Level 1, QA app only. The QA app has no achievements account: `--ei voltcap_test_museum 12` opens the museum with 12 made-up masteries (0 closes it and takes them away; nothing is saved). logcat VoltcapQA says every 2 s: room, pictures drawn, pace in ms, quality. Never call these masteries real.
1. `tools/qa/device/museum911.sh run TAG` on whichever handheld is connected, then its restore; look at every picture: walls, floor, frames, covers, writing on the signs, Volt; anything black, torn, flickering or mirrored wrongly is a defect.
2. By hand (or with a real controller): left stick, right stick, D-pad, L1 / R1, A, X, Y, B; walk against walls and cases: never through, never stuck; both sticks at once.
3. Touch: drag looks, a tap on the floor walks there, a tap on an exhibit opens it.
4. Pace with 12 and with 60 masteries, walking 30 s, quality Automatic, Light, Full: pace in ms, gfxinfo, warm or not. Goal: 60 a second in Automatic, 30 on weak devices.
5. Standing still 1 minute: `drawn` must not grow; battery use then as on the home. Closed: no more lines.
6. dumpsys meminfo TOTAL PSS: home, museum open, closed again (after 20 s): what comes back.
7. Sleep and wake, Home and back, a game's window from a card and back: the same place, no black screen.
8. Settings > Achievements > Volt Museum: every look, the list instead of 3D, off (the chip and the shortcut are gone). Put all back.
9. Thor: opened from the lower screen it stands on the upper one, the lower one stays usable. Flip 2 / 4:3: nothing cut at the edges, the card never covers the exhibit whole.
10. Largest text: card, map, look: whole, readable, scrolls with the D-pad.
11. Hero carousel, largest text (font 1.6, parts 1.5): a game's window, its pages by L1 / R1: the names of the pages in one line, the first achievement whole, readable over the picture. Put back.

### HW-109 Update 910, Volt IQ (branch `claude/volt-iq-museum`) - PARTLY RUN 31 Dec 2026 on the Thor (qa-915-9653854, 0 crashes): 1 PASS but for D960, 2 PASS, 4 in part, 3 NOT TESTED. The Flip 2 was not connected: OPEN for it
Again, 31 Dec 2026, AYN Thor, qa-917-9236b5b (docs/qa-evidence/hw-20261231-917/RESULTS.md): D960 fixed, 4 PASS with Volt IQ off; 3 NOT TESTED.
Results: docs/qa-evidence/hw-20261231-915/RESULTS.md. It is not in the L1 panel of a fresh app: open it from the round buttons (Tiles).
Level 1, QA app only.
1. "What should I play?" (L1 shortcuts): the first game is lit; L1 / R1 changes what you feel like, X how long, Y three others, A opens the game's window. Touch the same. Largest text too.
2. Every line says why; no battery or time is claimed that was not measured or looked up (a fresh QA app has none: it must say nothing about them).
3. Measuring: needs a real game for 20 minutes unplugged, so only with the owner; else NOT TESTED.
4. Settings > Library > Volt IQ off: the plain three picks as before; Volt's words off: no Volt. Put back.

### HW-110 Update 912 (for the version after v0.7.2) - RUN 31 Dec 2026 on the Thor (qa-915-9653854, 0 crashes): 4 PASS, 5 PASS but for D934, 2 only from the second pass on (D954), 1 measured (D137 not better), 3 to be measured again. The Flip 2 was not connected: OPEN for it
Again, 31 Dec 2026, AYN Thor, qa-917-9236b5b (docs/qa-evidence/hw-20261231-917/RESULTS.md): 2 PASS (D954), 1 not better (D137), 3 more memory than allowed (D965).
Results: docs/qa-evidence/hw-20261231-915/RESULTS.md.
Level 1, QA app only. Put theme, layout and text size back afterwards.
1. gfxinfo, Case stacks, category All, Right held 2 s, 5 times, app fresh for the first two; Super Nintendo alone twice (before: All 86 to 98 % janky, 85 to 93 ms; Super Nintendo 16 to 17 %, 22 ms) (D137). Then Case flow in All twice (before 10 to 13 %).
2. The same, filmed: no case passes as an empty colour, neither the first time nor the third; for a moment a case may be softer (D954).
3. dumpsys meminfo, TOTAL PSS after 1: compare with qa-909-25ab030 the same way. Up to 45 MB more is expected.
4. Thor, lower screen, Achievements beside an app: tap the third and the last one that shows: the details come into view whole; tap again closes them (D955).
5. Largest text, Cube menu's window and Pocket Quest's window beside the pulled-out cartridge, Achievements: the first one whole with its description (D947, D934).

### HW-108 Updates 907 to 909 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-909-25ab030, 0 crashes): 1, 4 to 9 PASS (5 but for D955), 2 measured (D137 not better; new D954), 3 PASS for the R1 panel, Cube menu's window better but not whole. the Flip 2 was not connected: 2 to 4 and 6 to 9 stay OPEN for it
Results: docs/qa-evidence/hw-20261231-909/RESULTS.md. New: D954, D955.
Level 1, QA app only. Put theme, layout, text size and the Save Vault's look ("By console", Y) back afterwards.
1. Thor, two screens, screensaver: let it start, end it, let it start again, recorded: both screens fade in together, the lower one never shows a picture of the time before (D946).
2. gfxinfo, Case stacks, category All with games of many consoles, Right held 2 s, 5 times; Super Nintendo alone twice (before: All 91 to 99 % janky, 85 to 101 ms; Super Nintendo 18 to 19 %). Then All in Case flow and Rental shop, twice each (D137).
3. Largest text (font 1.6, parts 1.5): Cube menu's window, Achievements: at least one is whole (D947). R1 panel: the line of keys breaks no word (D951).
4. First setup (hook `--ei voltcap_test_setup 0`): touch beside the keys, then R1 at once: the step turns (D948). The same in Settings and in a game's window: a touch, then L1 / R1.
5. Thor, lower screen beside an app: open a game's sheet and the note under Achievements: nothing overlaps (D949). HW-104.3 can be tested now (the hook follows the switch).
6. Choose a category: go up to the keys in the header: one light only (D950).
7. A very long achievement opened in Camera's and Discs' window: Down reads to its end, then goes on; Up back to its start; held it runs through (D952). A normal one still takes one press.
8. Pocket Quest, a game with a long story and one with a short one: whole lines, the pages turn by themselves, nothing moves from game to game (D953).
9. Blades' window, locked achievements: easy to read, in Ember and Lobby.

### HW-107 Updates 900 to 906 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-904-3e5b2cc, 0 crashes): 2, 3, 4, 7, 8, 11, 12, 13 PASS; 1 PASS beside an app, with a game NOT TESTED; 5 and 9 PASS in part; 10 PASS but for D948; 6 NOT TESTED; 14 measured (D137). The Flip 2 was not connected: 5 to 14 stay OPEN for it
Again, 31 Dec 2026, AYN Thor, qa-918-fb8aefb (docs/qa-evidence/hw-20261231-918/RESULTS.md): 6 the card is there, the QA app offers only the charge limit (not pressed): a choice kept NOT TESTED.
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 5 (Controller lights' contents) and 9 (L2 / R2 in Settings) PASS, 10 PASS now (D948), 14 measured again (HW-108.2). Still open on the Thor: 6, and 1 with a game. The Flip 2: 5 to 14 OPEN.
Results: docs/qa-evidence/hw-20261231-904/RESULTS.md. New: D946 to D951.
Level 1, QA app only. Put theme, layout, text size and the second screen's settings back afterwards.
1. Thor, second screen, page Performance; open an ordinary app, then a game: Performance shows with all the other pages, not a screen of its own. Step through all of them, open the dock's shortcuts (D943).
2. There: Games, a console, a game: Voltcap comes back with that game's window open. The cog: Voltcap comes back with Settings, Screens. A switch (Endless row) works without leaving the app.
3. Wall there: a console tapped comes up in Voltcap.
4. Two players set up, "Who's playing?" at the start: the second screen stays quiet (background, "Voltcap") until one is chosen, then its pages come (D944). Also with a first setup, if the QA app's data allows it without clearing anything.
5. Settings: no Performance page, no Sleep mode; Device, Overlay, Theme (Controller lights: battery / temperature light) complete. The R1 panel has no gap where Power, AutoTDP, Underclock and Heat guard were (905).
6. A game's settings, "Buttons and screen while playing": the choices are kept. (Their effect needs the real Voltcap: the QA app never reaches the handheld's own service.)
7. Settings, simple list: every page names what it leaves out, "Show all settings" at the end brings all (900).
8. "Easy to see" (Theme, Size & text) on, five homes and a game window: the thick frame is on the lit game, moves with it, nothing is cut; off: as before (901).
9. L1 / R1 in Settings (sections), in the achievement lists, the Save Vault and the R1 panel: always the page before / after; X order, Y look; L2 / R2 a big step in long lists. The line of keys at the foot tells the truth (902).
10. The first setup (hook `--ei voltcap_test_setup 0`, the number is the step; clear nothing): five steps by D-pad only, then by touch; every step opens with something lit; L1 / R1 turn them (903).
11. Its step "Your home": the nine pictures are sharp, walk through all of them, pick two one after the other, "Have a look": the home is the one of the picture. Afterwards put the old layout back (903).
12. "More to set up": the other steps, B back, nothing lost (903).
13. Cardboard box with several consoles: go through the categories once, wait a second in each, then L2 / R2 quickly there and back, recorded: the box is never empty and its cases don't jump when the real ones take over (D829, 904).
14. gfxinfo, 5 times each: opening Settings (first time after a start apart from the others, D165), Case stacks with Right held for 2 s (D137).

### HW-106 Update 899 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-904-3e5b2cc, 0 crashes): 3, 4, 6, 9 PASS; 1, 2, 8, 11, 12 in part; 7 and 10 NOT TESTED; 5 is for the Flip 2, which was not connected
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 2 PASS in the light theme too (D930); 5 seen on the Thor: 'Play game' on one line, pages turn, the one achievement isn't quite whole (D934); 12 held PASS in Bar, Tiles, Camera and Discs (D941). 7 'All games' NOT TESTED (needs a RetroAchievements login), 10 NOT TESTED (needs a Steam game). The Flip 2: OPEN.
Results: docs/qa-evidence/hw-20261231-904/RESULTS.md.
Level 1, QA app only. Put theme, layout and text size back afterwards.
1. Themes Ember and Lobby, a game's window, its pages (R1) in Blades, Cardboard box, Panels, Airy, Artwork library, Storage boxes, Pocket ribbon and Rental shop: "Hide from library", locked achievements and the small labels are easy to read (D928).
2. Library's and Custom's window, More open, go through the keys: you always see which one you are on, and only one (D929, D930).
3. Cardboard box home, normal text: the sticker and the two arrows stand left of the box, not on a game; tapping the arrows turns the box; its words are whole (D931).
4. Lobby: Dashboard's panels are nearly white (D932); File select, a gold block; Circuit board's bolt; Side menu with Super Nintendo: its short name, standing still while you go through the games (D933).
5. Pocket Quest's window beside the pulled-out cartridge, largest text (font 1.6, parts 1.5): one whole achievement, "Play game" on one line on every page, L1 / R1 turn the pages (D934).
6. A game with many achievements, "Full list" (dark and light theme): at least four stand on the left, the one you're on in full on the right. L1 / R1 change the filter from anywhere, the light stays in the list and never flashes on the filters; X order, Y look, L2 / R2 six on. Right or A goes to Comments / Pin, Left or B back. Hold Down: smooth, one by one. Comments open: their list has the light, B closes them. By touch: tap filters, achievements, keys (D935).
7. "All games" there (or Achievements on the home): L1 / R1 Games / Near completion / Timeline, Y the look. Open the sixth game, B: back on that game. B again: home (D936).
8. Anything you're on in menus and lists is brighter than its neighbours, never darker, in Ember and Lobby (D937).
9. The window of a game with many achievements, page Achievements, in three layouts and in TV room: L2 / R2 go six on and back (D938).
10. Steam game's achievements: the same page, without Comments (D935).
11. The window of a game with many achievements, page Achievements, in six layouts (Bar, Camera, Discs, Pocket classic, Tiles, Terminal among them): the first achievement has the light; X goes all, locked, unlocked, next up, each time on the first one; Y opens the full list on the achievement you're on, B is back in the window (D939, D940).
12. The same pages: nothing slides by itself (but in very low windows with large text), Up and Down go one by one without the list jumping back, held as well; the one you're on is bright and whole; A opens it: how many players have it (D941, D942).

### HW-105 Update 898 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-904-3e5b2cc, 0 crashes): 1, 2, 4, 6 PASS, 5 PASS but for D950; 3 NOT TESTED; the Flip 2 was not connected: 4 to 6 stay OPEN for it
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 5 PASS (D950). 3 NOT TESTED. The Flip 2: 4 to 6 OPEN.
Results: docs/qa-evidence/hw-20261231-904/RESULTS.md.
Level 1, QA app only. Put the theme back afterwards.
1. Light theme (Lobby), second screen, both looks: go through all pages. Every word, bar and chip can be read; the icons in the dock and the top pills are light on dark.
2. Games page, look "Logos", light theme: the console logos are dark on the light page.
3. Achievements page with the Wi-Fi as it is: a badge that isn't there yet shows a trophy, then its picture, without the row moving.
4. Any theme: open the emulator list of a console (Settings): the dots before the names can be seen.
5. Choose a category: Down three rows, back Up to the first: the title and the buttons at the top are whole (D926).
6. Storage boxes, a game's window, normal and largest text: the console tag stands above the picture, not on it (D927).

### HW-104 Update 897 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-904-3e5b2cc, 0 crashes): 1 PASS beside an app, with a game NOT TESTED; 2 and 5 PASS; 3 NOT TESTED (the QA hook doesn't ask the switch); 4 is LEVEL 2 and waits
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 3 PASS (switch off: no page of Voltcap beside the app; on: it is there). 4 is LEVEL 2 and waits; 1 with a game NOT TESTED.
Results: docs/qa-evidence/hw-20261231-904/RESULTS.md.
Points 1 to 3 LEVEL 1, QA app; no system setting is touched. The QA app starts no app: with an empty file `qa_app_page` in its external files folder it only puts the page up. Delete the file at the end.
1. Dock or app drawer, open any plain app: nothing starts, the page is put on the lower screen behind Voltcap's own. Then `am start -a android.settings.SETTINGS` on the main display (only looked at, nothing changed there): Voltcap stops, and the lower screen shows Voltcap's page, not Android's launcher (D920): the game that was selected, music, dock, no play timer, the "Voltcap" button level with the clock. Compare it with the lower screen before.
2. Hands off for the dim time: it dims; one touch lights it and presses nothing; pages, dock and music react to touch. The "Voltcap" button brings Voltcap back on the main screen, the page goes, no second copy is left (`dumpsys activity activities`: no CompanionActivity after 4 s).
3. Settings, Screens, "Stay on the second screen while an app is open" off: the same steps leave no page.
4. LEVEL 2, the owner's own Voltcap once it has 897 (they open the app, Claude only reads): a video app, a browser, Android's settings from Voltcap: the lower screen stays; the controller belongs to the app; an emulator opened as an app, DS / 3DS and Eden Duo: both screens are theirs. Closes HW-19 (b).
5. Circuit board, largest text (font 1.6, parts 1.5): the lit chip keeps out of the category's box (D921).

### HW-103 Update 896 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-904-3e5b2cc, 0 crashes): 4 and 5 PASS, 3 PASS but for D947, 1 PASS but for Timeline's history (NOT TESTED), 2 PASS but for a two-line title at x1.3 (NOT TESTED); the Flip 2 was not connected: 1 and 4 stay OPEN for it
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 1 Timeline PASS (by release year, Down and Up held), 2 the two-line title at x1.3 PASS (D914), 3 Cube menu's window better (D947). The Flip 2: 1 and 4 OPEN.
Results: docs/qa-evidence/hw-20261231-904/RESULTS.md.
LEVEL 1, QA app. The made-up covers on the device, past "Who's playing?" before filming; put theme, layout, text size and the second screen's look back at the end.
1. **Grid** and **Library**, 20 games or more, normal and largest text (font 1.6, parts 1.5): Down and Up held for 3 s, filmed: the game you're on is on the screen in (nearly) every frame, no jump when you let go; single presses still glide; at the largest text it is whole (D915, D916). The same held once in TV room, Pocket Quest, Choose a category and Timeline's history.
2. **Second screen:** Achievements by pad: Up on the first one reaches the filters, Left / Right goes through them, A picks (D918); at x1.3 a long name keeps off the count, a two-line title off its points (D914). Wall at the largest text: the console's name whole (D913). Theme Lobby, tabs-and-bar look, Details: contrast of the console's name (D904; was 2.7 to 3.1 : 1).
3. The largest text, windows: Rental shop, Achievements: at least one whole line of the list (D907); Cube menu's window (not tested in HW-101).
4. The largest text, homes, a category with a long console name: Spotlight, Cube menu (its games too), Icon bar, Tiles, Voltcap row, Hero (D917); Pocket camera, Night, Terminal, Circuit board, Magazine, Console stack, Cover details with a game that has achievements (D919): nothing covered, no number cut.
5. The same homes at the normal size: nothing moved. 0 crashes.

### HW-102 Update 895 (for the version after v0.7.2) - PARTLY RUN 31 Dec 2026 on the Thor (qa-904-3e5b2cc, 0 crashes): 1, 2, 4 PASS; 3 PASS but for D946, its fade to black NOT TESTED; 5 and 6 NOT TESTED
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 3 PASS (D946), and its fade to black PASS, both screens within 0.2 s. 5 and 6 NOT TESTED.
Results: docs/qa-evidence/hw-20261231-904/RESULTS.md.
LEVEL 1, QA app. Note the dim and screensaver settings first and put them back. No system setting is touched. From 895 on the main screen dims too after a minute without input: press something before a screenshot.
1. Settings, Screens, "Dim the screens": 30 s, "Both screens together" on. Home, hands off: both go dark at the same moment and equally (photo or film of both; `dumpsys window` lists the window VoltcapDim on the main display). A D-pad press lights both; again, with a touch on the lower screen (D910).
2. The same with Settings open, then with a game window open. Pressing every 10 s for a minute there: neither goes dark (D912).
3. Screensaver after 1 minute (or `voltcap_test_saveridle` in seconds), "Second screen while it runs" untouched: the same picture on both, changing together; fade to black at the same moment; a press or a touch on either ends both (D911).
4. "Black", "Clock" and "Keep normal view" picked by hand still do that. Switch off: only the lower screen dims, as before.
5. A guide or manual open for 2 minutes: both stay lit. A game started and left again: no dark layer left on either screen.
6. Hands off past Android's own screen timeout: do both go off together? (Only noted; Voltcap can't set it.)

### HW-101 Update 894 (for the version after v0.7.2) - PARTLY RUN 30 Dec 2026 on the Thor (qa-894-f44b47c, 0 crashes): 1 and 3 PASS, 7 PASS but for D913 and D914, 2 better (D904), 4 PASS but for Rental shop (Cube NOT TESTED), 5 PASS but for D917, 6 in part (Grid held: D915); the Flip 2 was not connected: 8, and 3 to 6 and 9 for it, stay OPEN
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): the Flip 2 was not connected again: 3 to 6, 8 and 9 stay OPEN for it.
31 Dec 2026, AYN Thor (qa-904-3e5b2cc, docs/qa-evidence/hw-20261231-904/RESULTS.md): D904, D907, D913, D915 to D918 verified (HW-103). The Flip 2 was not connected again: 3 to 6, 8 and 9 stay OPEN for it.
Results: docs/qa-evidence/hw-20261230-894/RESULTS.md. New: D913, D914, D915, D916, D917, D918.
LEVEL 1, QA app. The made-up covers on the device, past "Who's playing?" before filming. Put theme, layout, text size and the second screen's look back at the end.
1. **Thor, second screen by pad:** achievements of a game with many (120): hold and tap Down to the last one, Up back to the first, then Down once more reaches the bar only at the end; the same on Details and on Games with many folders (D905).
2. **Thor, second screen, tabs-and-bar look, theme Lobby:** Details: the console's name can be read (D904).
3. Library, Live tiles, Console stack, Cross menu: a tap on "Continue playing" while it is empty opens it and says so (D906).
4. The largest text (font 1.6, parts 1.5), game with a long name, windows: Rental shop, Hero, Night, Timeline, Airy, Discs, then Crate, Cube, Memory card, Storage boxes: closed, "More", Details, Achievements: facts and at least one whole line of the list, no word broken, no line cut across (D907).
5. The same text size, homes, category with a long console name (Super Nintendo): Memory card, Panels, Green Core, Channel grid, then Icon bar, Pocket camera, Orbit, Cardboard box, Hero, Case flow, Spotlight, Cinema, Library, Hub, Dashboard, Voltcap row, Tiles, Game shelf: nothing on the clock, the clock whole, no line cut across (D908).
6. The same homes at the normal size: a quick look, nothing moved. **Grid** with 20 games or more, normal and largest text: Down and Up through all rows, held too: the game you're on is always whole on the screen (D909).
7. **Thor:** `voltcap_test_scale` now reaches the lower screen as well: the Wall's count whole at font 1.6 (HW-100.5, D902) and HW-26 at font 1.3.
8. **Flip 2, open since 893:** HW-100 points 1 to 4, 7 and 8 (3 and 4 are points 4 and 5 here).
9. 0 crashes on both.

### HW-100 Update 893 (for the version after v0.7.2) - PARTLY RUN 30 Dec 2026 on the Thor (qa-893-00a60a9, 0 crashes): 5 PASS but for the Wall at large text (NOT TESTED); 6 in part, see there; 7 NOT TESTED; the Flip 2 was not connected: 1 to 4, 7 and 8 stay OPEN for it
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): the Flip 2 was not connected again: 1, 2, 7 and 8 stay OPEN for it.
31 Dec 2026, AYN Thor (qa-904-3e5b2cc, docs/qa-evidence/hw-20261231-904/RESULTS.md): the Flip 2 was not connected again: 1, 2, 7 and 8 stay OPEN for it.
30 Dec 2026, AYN Thor (qa-894-f44b47c, docs/qa-evidence/hw-20261230-894/RESULTS.md): 5, the Wall at font 1.6: count whole, PASS (D902). The Flip 2 was not connected again: 1 to 4, 7 and 8 stay OPEN for it.
Results: docs/qa-evidence/hw-20261230-893/RESULTS.md. Tried on the Thor as an extra: 1 FAIL by touch in four homes (D906), 2 swipes PASS, 3 FAIL (D907), 4 FAIL (D908). New: D904, D905, D906, D907, D908.
LEVEL 1, QA app. The made-up covers on the device, past "Who's playing?" before filming. Put theme, layout, text size and the Cube menu's look back at the end.
1. Cube menu, both looks, Library's tabs, Pocket Quest's tabs, Artwork library's side rail: open an empty category ("Other apps", "Continue playing"): it opens and says it is empty; L2 / R2 still pass over it (D899).
2. News card in Voltcap row: swipe left / right = next / last headline, no browser; a tap opens the page; small keys of the player bar and the R1 panel still take a tap (D900).
3. The largest text (font 1.6, parts 1.5 as in HW-95.6), a game with a long name: ten windows of your choice, among them Airy, Bar, Timeline, Discs, Custom, Rental shop, Night, Hero: closed, with "More", R1 to Details and Achievements: facts and list visible, no line cut across, no word broken (D897, D901, D332).
4. The same text size, homes: Green Core, Panels (the next channel's name whole or not there), Rental shop, File select, Memory card (D903, D342).
5. **Thor:** Art page of the second screen, showcase look, offline or with a logo that can't be loaded: the game's name stands there; Wall with large text: the count whole (D902).
6. **Thor, open since 882:** HW-89 points 1 to 5, HW-90.5, HW-96.5 on two screens, HW-88 point 1 (ten starts with a direction held), HW-19, HW-26.
7. Any handheld with the tuner: only read what Voltcap shows as the handheld's own CPU floor after a start (D513). Nothing is written.
8. 0 crashes on both.

### HW-99 Update 892 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-892-b4e60a4, 0 crashes): 1, 2, 3, 5 PASS; 4 PASS but for Airy with "More" open (D897); 6 PASS but for the news row (D900); the player's slider NOT TESTED
Results: docs/qa-evidence/hw-20261229-892/RESULTS.md. D894, D895, D896, D898 verified, D897 in part. New and small: D899, D900. Open: the player's slider (needs a song with a length).
LEVEL 1, QA app, any handheld; the made-up covers on the device, past "Who's playing?" before filming. Put theme, layout, text size and the Cube menu's look back at the end.
1. Case flow's window: Right through all keys, themes Volt and Lobby: only one key looks chosen, the round ones too (D894).
2. Cube menu, both looks: "Other apps" says as many games as it shows when opened, on the big cube and in Systems; an Android games and an SNES face as well (D895).
3. Pocket classic: short flicks on the game card, five each way: one game each; a long swipe several; a tap still opens (D896).
4. The largest text (font 1.6, parts 1.5 as in HW-95.6): the windows of Airy, Storage boxes, File select: no line cut across (D897); with "More" open as well.
5. Choose a category, all three tile looks: down row by row to the end and up again: the lit tile's name is never in the dark fade (D898).
6. What was left for lack of time: a finger on the news row, the player bar and its slider, dragging in Edit Home; the scrolling key rows of Resume's and Cube menu's windows while they scroll; a tap in the Cube menu's Classic look; the opening tap in Arctic hub and Game shelf. 0 crashes.

### HW-98 Update 891 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-891-b618048, 0 crashes): 1, 2, 5 PASS; 3 PASS but for Case flow's round keys (D894); 4 PASS but for a short flick on Pocket classic's card (D896); 6 done in part
29 Dec 2026 (qa-892-b4e60a4, docs/qa-evidence/hw-20261229-892/RESULTS.md): a tap in Cube menu's Classic look PASS (first picks, second opens). Nothing left open.
Results: docs/qa-evidence/hw-20261229-891/RESULTS.md. D884, D890 to D893 verified. New and small: D894 to D898. Open: a tap in Cube menu's Classic look.
LEVEL 1, QA app, any handheld; the made-up covers on the device, past "Who's playing?" before filming. Film at 60 frames. Put theme, layout and Endless back at the end.
1. Artwork library and Cover details, a tall cover as the big picture: to a game without a picture and back, ten times: never blown up over the whole screen, not for one frame (D890). The same with covers that come late: whole from their first frame.
2. A wide picture (16:9) and a square one in both homes: they fill the screen as before.
3. Game windows of Artwork library, Card binder, Tiles, Grid, Case flow: Right from Play: only one key looks chosen (D892). Play reads well at rest, also with a light theme.
4. Swipes (D893): Dashboard with 3 games and with 20 (over the card and over the row); Pocket classic's home and its game list (a page a swipe); Cube menu, both looks: beside the big cube, over the games; a tap still opens.
5. Voltcap row, Right / Left held 2.7 s, four times, the app open for some minutes before: late frames against the 16.9 % of qa-888 (D891). With both builds measured alike if it can be done.
6. What HW-95, HW-96 and HW-97 still list as open. 0 crashes.

### HW-97 Update 890 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-890-51613bd, 0 crashes): 1, 3, 5, 6 PASS; 2 and 4 PASS but for Artwork library's enlarged picture (D890); 7 PASS in Spotlight, FAIL in the Voltcap row (D891, one measurement)
29 Dec 2026 (qa-891-b618048, docs/qa-evidence/hw-20261229-891/RESULTS.md): 4, Bar's logo coming in PASS; 7, the Voltcap row measured again (D891). Nothing left open.
Results: docs/qa-evidence/hw-20261229-890/RESULTS.md. D876, D885 to D889 verified. New and small: D890 to D893. Open: Bar's logo at the moment it comes in; the Voltcap row's speed once more (D891).
LEVEL 1, QA app, any handheld; the made-up covers on the device, past "Who's playing?" before filming. Film at 60 frames. Put theme, layout and Endless back at the end.
1. Game windows of Panels, Blades, Airy, Case flow and three others: Right and Down five times from Play: one key always lit, never none; a tap on "B Back" still closes (D885).
2. Artwork library, Dashboard, Cinema, Arctic hub, Hero tiles: from a game without a picture to one with, and back, ten times: no black frame (D886). Home just opened, L2 / R2: the big picture as fast as before.
3. Voltcap row, two games, Endless: swipe left three times, right three times: the row goes with the finger each time (D887). With 3 and 5 games, and with Left / Right held, as before.
4. Covers and logos that come late (as for D884): Hero tiles, Artwork library, Cinema, Arctic hub: after about 0.3 s the name in letters, then the logo in its place, no jump (D888). Bar's logo at the moment it comes in.
5. Spotlight, Hub, Bar, late covers: from a DS game to an NES game: the NES's own ground after about 0.3 s, never the DS beside it for long; then the cover fades in (D889). With quick covers no ground flickers in between.
6. L2 / R2 at the first visit: Disc station, "Other apps": the printed disc in the first frame; a drawn Game Boy cover with its console in Spotlight and Storage boxes (D876).
7. Speed: Left / Right held in the Voltcap row and Spotlight: late frames no more than in qa-888; 0 crashes.

### HW-96 Update 889 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-890-51613bd, 0 crashes): 1, 2, 3 PASS; 4 and 5 PASS in part; 6 done (D893); 7 NOT TESTED
30 Dec 2026, AYN Thor (qa-893-00a60a9, docs/qa-evidence/hw-20261230-893/RESULTS.md): 5 on the lower screen PASS: Twin icons up / down, Twin showcase sideways, on film. Still open: the player's slider.
29 Dec 2026 (qa-892-b4e60a4, docs/qa-evidence/hw-20261229-892/RESULTS.md): 4, the opening tap in Arctic hub and Game shelf, the player bar and Edit Home's dragging PASS; the news row FAIL (D900: a sideways swipe on it opens the page). Still open: the player's slider (the made-up song has no length, so there is none to drag); a second screen (Thor).
29 Dec 2026 (qa-891-b618048, docs/qa-evidence/hw-20261229-891/RESULTS.md): 4, taps in nine more homes PASS (the second tap, which opens, not seen in Arctic hub and Game shelf); 5, Twin showcase to the right PASS; 7 PASS. Still open: news row, player bar and slider, Edit Home's dragging (no time); a second screen (Thor).
Results: docs/qa-evidence/hw-20261229-890/RESULTS.md. Open: taps in more homes, the parts with a touch of their own (news row, player bar, Edit Home), Twin showcase to the right, a second screen (Thor), the glow in Choose a category.
LEVEL 1, QA app, any handheld with touch; point 5 a Thor. Put layout and Endless back at the end.
1. Bar, Spotlight, Console hub, Game shelf, Disc station, Resume, Custom: a short flick = one game, a long swipe several, both ways; the picture and name follow, nothing jumps back.
2. Live tiles, Channel grid, Hero tiles: a page / a column. Cinema, Arctic hub: along the row, up / down to the next. Cross menu: up / down games, sideways categories.
3. Endless on: Bar, Channel grid, Live tiles round the end and on the same way; with 2 games too. Off: stops at the end.
4. Taps as before (pick, again = open). Home parts (news row, player bar and its slider, Edit Home's dragging) keep their own touch; a swipe from the screen's edge is still the system's back.
5. Twin icons (up / down) and Twin showcase (sideways): with one screen, and in the panel on the second screen.
6. Dashboard, Side menu, Library, Timeline, Pocket classic, Cube, Blades, Cover details: does a finger get you to a game further on? Note any that doesn't.
7. Choose a category: the glow stays off the name under the tile. 0 crashes.

### HW-95 Update 888 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-888-3943cde, 0 crashes): 3, 7, 8, 9 PASS; 1 PASS but for the Voltcap row's swipe (D887); 2, 4, 5, 6 PASS in part
29 Dec 2026 (qa-892-b4e60a4, docs/qa-evidence/hw-20261229-892/RESULTS.md): 6, the key rows of Resume's and Cube menu's windows while they scroll PASS. Nothing left open.
29 Dec 2026 (qa-891-b618048, docs/qa-evidence/hw-20261229-891/RESULTS.md): 2, Cinema's R1 tiles PASS. Still open: 6, a key row while it scrolls. The windows of Resume and Cube menu have one at normal text size already (Play, Details and an arrow); Case flow's and Airy's keys fit even at the largest text.
29 Dec 2026 (qa-890-51613bd, docs/qa-evidence/hw-20261229-890/RESULTS.md): 1, Panels with 3 and 5 games PASS. Still open: Cinema's R1 tiles, Bar's logo at the moment it comes in, a key row that really scrolls (no time).
Results: docs/qa-evidence/hw-20261229-888/RESULTS.md. D870, D879 to D883 verified; D876 and D884 with small rests. New and small: D885 to D889. Open: Panels with 3 and 5 games, Cinema's R1 tiles, Bar's logo at the moment it comes in, a key row that really scrolls.
LEVEL 1, QA app, any handheld; the made-up covers on the device, past "Who's playing?" before filming. Film at 60 frames. Put theme and layout back at the end.
1. Two games, Endless on: Panels, Pocket Quest, Artwork library: five presses each way, then held: always the way you press (D882). By swipe in the Voltcap row, Hero, Card binder, Night menu. With 3 and 5 games as before.
2. Cinema and Arctic hub: no Endless tile in the R1 panel, the rows stop at their ends (D883). Another layout: the tile is there, your setting as before.
3. Hero, Up / Down held over games without a picture and one with a bright one between them: no flash; let go on it, its picture comes (D880). Single presses as before.
4. L2 / R2 at the first visit of a category, a press about every 0.9 s: Disc station with Game Boy, N64 or SNES: the printed disc and the logo in the first frame. Spotlight: no black bars, the name in its place; a game without a cover: the console's picture on it at once. Storage boxes the same (D876).
5. Covers that come late: Spotlight, Hub, Bar, Hero tiles: the waiting tiles in a colour of their own, not black. Bar without its logo yet: the name in letters, then the logo, no jump (D884).
6. Airy's window: the lit Play whole on the main page, Details, Achievements. The keys of two or three other windows (Panels, Case flow, Blades) still cut cleanly at the row's sides where they scroll (text x1.3) (D881).
7. Rental shop: the sign for Game Boy, Game Boy Color, Game Boy Advance and GameCube readable (D879).
8. Theme Lobby, Consoles: "Nintendo 64 - 3 games" over the row readable (D870).
9. Speed: L2 / R2 held in Disc station and Spotlight, Up / Down held in Hero: late frames no more than in qa-887; 0 crashes.

### HW-94 Update 887 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-887-35eedac, 0 crashes): 2, 4, 6, 7, 8 PASS; 1 PASS but for Consoles' line; 3 PASS for single presses, held a picture flickers (D880); 5 in part (D876)
Results: docs/qa-evidence/hw-20261229-887/RESULTS.md. D874, D875, D877, D878 verified. Open: rests of D870 and D876. New and small: D879 to D884.
LEVEL 1, QA app, any handheld; the made-up covers on the device, past "Who's playing?" before filming. Film at 60 frames. Put theme and layout back at the end.
1. Theme Lobby: Grid, the lit game's name; the small counts in Consoles, Library, Timeline and Bar: readable (3 : 1 or more) (D870). A dark theme: Grid, Bar and Blades' window look as before but for the calmer green of the window.
2. Lobby, windows of Airy and Blades: the console's name on the first page and the game's name under a page's title readable.
3. Hero, Up / Down from a game without a picture to one with, single and held: no black frame, no bright flash (D874).
4. Cross menu, 2 games, Endless on: Down five times, Up five times, then held: always the way you press (D875). With 3 and 5 games as before.
5. L2 / R2 at the first visit of a category: Disc station, Storage boxes, Spotlight complete in the first frame; Case flow, Case stacks and Rental shop with an app that has only an icon (D876). A press about every 0.9 s.
6. Case flow, L2 / R2 between a short and a long console name: the category's name in its place in the first frame (D877). A part you moved in Edit Home stays where you put it.
7. Voltcap row and Tiles right after a fresh start: the message lies under the status bar, the home doesn't move (D878).
8. Speed: L2 / R2 held in Disc station and Spotlight, late frames no more than in qa-886; 0 crashes.

### HW-93 Update 886 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-886-4ed8bb3, 0 crashes): 1, 2, 4, 5, 6 PASS (6 with two small rests); 3 PASS in Case flow, in Rental shop the first hold was worse, the later ones not
29 Dec 2026 (qa-887-35eedac, docs/qa-evidence/hw-20261229-887/RESULTS.md): 5, Bar, Left / Right: PASS.
Results: docs/qa-evidence/hw-20261229-886/RESULTS.md. D867, D872, D873 verified. New and small: D874 to D878.
LEVEL 1, QA app, any handheld; the made-up covers on the device, past "Who's playing?" before filming. Film at 60 frames.
1. Case flow, L2 / R2, a press about every 0.9 s and after a wait of 2 s: no empty middle case for a game with a cover, in ten changes; the name changes in the same frame as the case (D867). The same in Case stacks and Rental shop.
2. Saturn and Game Boy there: the case goes to its final look once, no second change (D872).
3. Right held in Case flow and Rental shop: smooth as before (late frames no more than in qa-884), 0 crashes.
4. Tiles with covers that come late: waiting tiles in their own colour, not black. Lobby, Choose a category: the lit name readable.
5. One press L2 / R2 in Disc station, Spotlight, Library, Green Core, Bar, Consoles, Storage boxes: the new game's name at once; Left / Right still fades as before.
6. Theme Lobby, game windows of Airy, Channel, Custom, Resume, Case flow, Blades, Live: Details and Achievements pages, the small labels and tags readable (D873).

### HW-92 Update 885 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-886-4ed8bb3, 0 crashes): 1 FAIL in part (D870: Grid's lit name 1.3 : 1, small counts in Consoles, Library, Timeline, Bar), 2 and 3 PASS
29 Dec 2026 (qa-887-35eedac, docs/qa-evidence/hw-20261229-887/RESULTS.md): 1, the rest of D870: Grid, Library, Timeline, Bar PASS; Consoles' heading still under 3 : 1.
Results: docs/qa-evidence/hw-20261229-886/RESULTS.md. D871 verified. Open: the rest of D870.
LEVEL 1, QA app, any handheld. Theme Lobby (light); put the theme back at the end.
1. Grid, Hero, Library, Timeline, Consoles, Cover and details, Side menu, TV room with covers and backgrounds: every name and small line readable (D870).
2. Game windows in Tiles, Grid, Custom, Disc station and Timeline: the console's name, the display's small labels and the year readable (D871).
3. A dark theme: the same homes look as before.

### HW-91 Update 884 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-884-c6b0cf3, then qa-886-4ed8bb3, 0 crashes): 1 to 6 PASS, 7 in part
The open points, run with qa-886-4ed8bb3: 4 PASS (D867 verified; a category left on a game with a cover picture opens with that cover in the first frame), 5 PASS for wide tiles (Spotlight's wide capsules, Live tiles; Tile home itself has square tiles only). docs/qa-evidence/hw-20261229-886/RESULTS.md
Results: docs/qa-evidence/hw-20261229-884/RESULTS.md. D862 to D866, D868, D869 verified. Open: D867, D872, Tiles in wide shape without a cover, a category left in the middle on a game with a cover picture.
LEVEL 1, QA app, any handheld. **First put the made-up covers on the device** (they were missing in the last round) and get past "Who's playing?" before filming.
1. Theme Lobby (light): Choose a category in Tiles and in the small view: every name and count readable (D862). Save Vault, list and a save's page: the blue writing readable, the "?" button too (D863). Weekly recap: the big number and the bars in a readable blue. Voltcap row with a cover: the small lines above and below the name (D865).
2. Lobby with interface style Memory card: nothing of the home shows through Settings' left list; R3 Controls card, there and in a dark theme: nothing shows through (D864). Put theme and style back.
3. Game shelf, Right and Left held for 2 s, film: the case you pass rises a little, so you see where you are; let go: the case comes out whole, once, without a jump back (D866). Single steps as before.
4. Case flow, L2 / R2 through six categories, film at 30 or 60 frames, with covers: the middle case has its cover from the first frame (D867). Also a category you left in the middle, and Case stacks and Rental shop.
5. A game whose cover file is gone (rename one made-up cover, then rename it back): Voltcap row, Grid, Hero, Case flow, Tiles in wide shape show the drawn cover with the name, not an empty card (D868).
6. Golden border, a mastered game without a cover: gold frame in Library, Channel grid, Grid and Hero (D869).
7. Still open from before: HW-76.2 (held while covers are missing) and HW-48 (Endless with 2, 3 and 5 games).

### HW-90 Update 883 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-883-a5bc0e7, 0 crashes): 1 to 4 PASS but for a song in the R1 panel (NOT TESTED) and D862, D863; 5 NOT RUN (needs a Thor)
31 Dec 2026, AYN Thor (qa-909-25ab030, docs/qa-evidence/hw-20261231-909/RESULTS.md): 5 NOT TESTED: it needs a started game, which the QA app blocks.
31 Dec 2026, AYN Thor (qa-904-3e5b2cc, docs/qa-evidence/hw-20261231-904/RESULTS.md): 5 NOT TESTED: it needs a started game, which the QA app blocks.
30 Dec 2026, AYN Thor (qa-894-f44b47c, docs/qa-evidence/hw-20261230-894/RESULTS.md): 5 NOT TESTED: it needs a started game, which the QA app blocks.
30 Dec 2026, AYN Thor (qa-893-00a60a9, docs/qa-evidence/hw-20261230-893/RESULTS.md): 5 NOT TESTED: that page only comes with a started game (blocked in the QA app); the Performance page had every reading, so no "Why n/a?" to open.
29 Dec 2026 (qa-892-b4e60a4, docs/qa-evidence/hw-20261229-892/RESULTS.md): nothing new; the song in the R1 panel needs a full build, 5 needs a Thor.
29 Dec 2026 (qa-887-35eedac, docs/qa-evidence/hw-20261229-887/RESULTS.md): a song in the R1 panel can't be tested with the compatibility build (the panel says that playback control is not in it): needs a full build.
Results: docs/qa-evidence/hw-20261229-883/RESULTS.md. D858, D859, D860 verified, D857 in part. New: D862 (light theme, Choose a category: the names under the tiles are white on white, first), D863 (Save Vault: dark blue on dark blue), D864 (Memory card style: the home shows through Settings), D865 (Voltcap row's small blue lines).
LEVEL 1, QA app, any handheld. Theme Lobby (light); put the theme back at the end.
1. R1 panel with a song playing, Settings (three pages), a game's window, achievements list, save sync, R3 controls card: writing readable, off switches and empty bars visible, cards pale and clean instead of grey (D857, D859).
2. Settings > Theme > Interface style: each of the eight styles once in Lobby: Settings stays readable (D859).
3. Save Vault > Inspect, Who is playing, category browser in Slides and All platforms: light writing on dark, buttons too (D858).
4. Any dark theme: the same places look as before. Category browser, Wall: the count readable on every slice; Archive: captions readable (D860).
5. Thor: a game whose second screen shows Performance: "Back to Voltcap" whole at the foot, also with "Why n/a?" opened (D861).

### HW-89 Update 882 (for the version after v0.7.2) - PARTLY RUN 29 Dec 2026 (qa-883-a5bc0e7, 0 crashes): 6 and 7 PASS (D854 verified, the covers themselves were empty); 1 to 5 NOT RUN (need a second screen)
30 Dec 2026, AYN Thor (qa-893-00a60a9, docs/qa-evidence/hw-20261230-893/RESULTS.md): 1 PASS (D852), 2 PASS, 3 PASS with a short title (D853; a long title NOT TESTED), 4 keys whole and lit by the pad (D856; that they work NOT TESTED), 5 PASS (D855) but for D904.
29 Dec 2026 (qa-892-b4e60a4, docs/qa-evidence/hw-20261229-892/RESULTS.md): 6 again, this time with covers: PASS. 1 to 5 still need a second screen.
Results: docs/qa-evidence/hw-20261229-883/RESULTS.md.
LEVEL 1, QA app. Needs a second screen (Thor) for 1 to 5; 6 and 7 on any handheld.
1. Second screen, showcase look, every page: nothing under the page arrows; words readable over a busy screenshot (D852). Art page with the player on it: logo above, player below.
2. A game without any picture: the console's picture and colours instead of a black page; Achievements and Guide with nothing yet: one note with its symbol.
3. Music page, all four players, with a short and a long title: title and artist together, status line of the Stage clear of the lyrics and the keys (D853). "Turn on lyrics" not tight under the play key.
4. Widgets page: all three keys of Now playing whole and working by touch and pad (D856).
5. Theme Lobby (light), the pages once more in both second-screen looks: everything readable (D855). Put the theme back.
6. Screensaver with covers: a long name stays beside the cover (D854). With music: title and artist together.
7. Category screen, System Blades and Arctic Panes: the console's name directly over its count.

### HW-88 Update 881 (for the version after v0.7.2) - RUN 29 Dec 2026 (qa-883-a5bc0e7, 0 crashes): 1 to 6 PASS (D848 to D851 verified); the library had no cover pictures this time
30 Dec 2026, AYN Thor (qa-893-00a60a9, docs/qa-evidence/hw-20261230-893/RESULTS.md): 1 on the Thor, 10 starts with Right or Left held (Case flow 4, Case stacks 3, Game shelf 3): no crash.
29 Dec 2026 (qa-892-b4e60a4, docs/qa-evidence/hw-20261229-892/RESULTS.md): 1 again, 8 starts with a direction held at once (Case flow 4, Case stacks 2, Game shelf 2): no crash.
Results: docs/qa-evidence/hw-20261229-883/RESULTS.md. Run the same day with qa-881-2c01810 too, with covers: 1 to 6 PASS, 18 starts without a crash. New and small: D866 (Game shelf held: nothing shows where you are), D867 (Case flow, L2 / R2: the middle case empty for 2 to 4 frames; seen with qa-881), D868 and D869 (a game whose cover file is gone).
LEVEL 1, QA app. The findings of qa-880 again; the new case sides are on by default now.
1. **The crash first (D851).** Case sides on. Stop the QA app, start it, Case flow, and hold Right at once: ten times, also Left, also in Case stacks and Game shelf. No crash in logcat ("Reading a state that was created after").
2. The switch: Settings > Game look > More look options > "Case sides like the real ones" was touched in this QA app, so it keeps its value; say which. Switch it off and on by touch: the sides change at once. (A new install has it on: only if a fresh QA app is at hand, never by clearing data.)
3. A game whose logo can't be loaded (Metroid Fusion with `voltcap_test_artfix`): Game shelf and Case flow show its side at once from the second visit on, no dark side for 1.5 s (D849). The first time: how long.
4. `voltcap_test_playfix on`, Settings > Game look > Mastered games > Golden border: the gold frame in Voltcap row, Grid, Tiles, Hero, Library and Channel grid, inside the frame of the game you're on; no frame round a cartridge or case (D850). Moving through Grid stays smooth (gfxinfo).
5. Save Vault: L1 and Down in the same instant, ten times, also at the list's end; R1 the same: the light goes to the row below the console L1 went to (D848). L1 alone as before (D834).
6. Game shelf with Right held through 30 games without scanned spines: gfxinfo late frames, against qa-880 with the sides on if it was measured (a step rebuilds 756 parts in the cloud test, 1652 before).

### HW-87 Update 880 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-880-fbb2032, no crash): 1 to 5 PASS (D834, D843 to D847 verified; Cardboard box 5 frames, D829); 6 PASS in Voltcap row, Grid and Tiles have no golden frame (D850)
Results: docs/qa-evidence/hw-20261228-880/RESULTS.md. New and small: D848 (Save Vault: L1 and Down in the same instant).
LEVEL 1, QA app. The findings of qa-878 again.
1. Save Vault, L1 through all consoles, once every 3 s and once every 0.75 s, then R1: the console's name in view above its saves each time, the lit save whole (D834). Down straight after L1 goes to the next row, in view.
2. New cartridge shapes, a game whose logo can't be loaded (Metroid Fusion with `voltcap_test_artfix`): the sticker is printed at once in Grid, Pocket Quest, the window and Inspect, no empty one on the second visit (D843). A game without a cover: no "(USA)" on its sticker (D844).
3. A picture of your own for a cartridge, set and removed again: the drawn one is back at once, also after a restart (D845).
4. Whole covers off, Tiles and Spotlight: 2:3 covers fill their tile (D846). Magazine: only whole achievement pictures (D847). Orbit at the largest text: the day on one line.
5. Cardboard box, L2 back to All, filmed: frames without a case (7 with qa-878; D829), the second time and later. The recap: the falling covers leave the date free.
6. `voltcap_test_playfix on` after `voltcap_test_artfix`: one game is mastered (its name is in the log, "playfix mastered="): the golden frame in Voltcap row, Grid and Tiles.

### HW-86 Update 879 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-880-fbb2032): the new sides, scans, both sides of a box, Left / Right held, off again PASS; 1 crash (D851) with the switch on after a restart; D849 (a dark side for 1.5 s when a game's logo can't be loaded)
Results: docs/qa-evidence/hw-20261228-880/RESULTS.md. Fix D851 before the switch is on by default. Switching it off by touch NOT TESTED.
LEVEL 1, QA app. Settings > Game look > More look options > "Case sides like the real ones" on: Game shelf, Case flow, Case stacks and Inspect (turned round) show the new sides for games without a side scan, no empty dark side longer than a moment, both sides of a cardboard box alike; games with a scan as before. Left / Right held in Case flow and Case stacks stays smooth (gfxinfo, against the switch off). Off again: as before.

### HW-85 Updates 876 to 878 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-878-f2181fd, 0 crashes): PASS but for D843 (empty sticker for 1.5 s) and D844 (file tags on the name sticker); a fresh QA app NOT TESTED (the switch had been touched in it)
28 Dec 2026 (qa-880-fbb2032, docs/qa-evidence/hw-20261228-880/RESULTS.md): D843, D844, D845 verified.
Results: docs/qa-evidence/hw-20261228-878/RESULTS.md. New shapes on or off: no difference in speed after a restart and in Grid. New: D843 to D845.
LEVEL 1, QA app. Achievements in the game windows of five layouts (Panels, Orbit, Pocket classic, Pocket ribbon, Live tiles) at the normal and the largest text: each earned one says its day as "Dec 1, 2026", whole, clear of the points. Panels: the name reads on a bright picture. Cube: the little cubes in even rows.
Update 877: a fresh QA app (or the switch never touched) shows the new cartridges at once: Pocket Quest, a wall of cartridges, the game window and Inspect (turned round); Left / Right held in a row of cartridges stays smooth (gfxinfo, against the switch off).

### HW-84 Update 875 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-878-f2181fd, 0 crashes): 1 to 4 PASS (D837 to D842)
Results: docs/qa-evidence/hw-20261228-878/RESULTS.md. One rest of D841: Pocket ribbon's wide Nintendo 64 badge touches the top of the title on the label.
LEVEL 1, QA app. Do it together with HW-83.
1. TV room, a game's window, Options: Down and Up take one press per row, also held down; the same in two other layouts (D837). A long story still scrolls to its last line (D835).
2. Panels: plain panel behind each cover (D838). Pocket ribbon / Pocket classic: the sliding facts and song keep the tops of their letters (D839); 24-hour clock with a song playing: the time clears the Next key, a song without a cover shows a note (D840).
3. Pocket Quest and Pocket ribbon with cartridges: the count is at the cartridge's foot, the label's title free (D841). Preset "white box": the writing is whole on the flap (D842).
4. A light player with a song without a cover: the note shows. Pocket camera: the clock beside its time. Cube: no dot at a line's end.

### HW-83 Update 874 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-878-f2181fd, 0 crashes): 1 to 4 PASS with small rests (Cardboard box 7 frames, D829), 5 PASS but for D834, 6 PASS for the recap and the podium names; golden frame NOT TESTED
28 Dec 2026 (qa-880-fbb2032, docs/qa-evidence/hw-20261228-880/RESULTS.md): D834 verified, Cardboard box 5 frames (D829). Golden frame: works in Voltcap row, not in Grid and Tiles (D850).
Results: docs/qa-evidence/hw-20261228-878/RESULTS.md. D760, D826 to D833, D835, D836 verified. Open: D834 (L1 in the Save Vault). The golden frame needs a made-up game with the award 'mastered' (`playfix` adds play time only).
LEVEL 1, QA app only. The findings of qa-871 again. Layout, preset and settings written down first and put back.
1. Achievements with a long list (Panels, Timeline, Grid and three more), scrolled down, then a new Order: the list stands at the new order's start (D833).
2. Details with a long story: Pocket Quest, Channel, Cardboard box, Airy, Coverflow: Down scrolls to the last line before it goes to the keys, Up goes back to the first line (D835).
3. Preset "Record flip", Left / Right held 3 s each way: the game in the middle is as big as at rest (D760).
4. L2 / R2 back to a category with a remembered game, on film: Cinema (D826), Pocket Quest (D827), Rental shop (shelves and sign stand still, D828), Cardboard box (frames without a case: count them, 12 before, D829), Bubbles, Twin showcase, Twin desk, Storage boxes (D830), Blades (D832).
5. Badges on square and wide covers: Voltcap row's small cards, Live tiles' big tile (D831). Save Vault, L1 through all consoles: the heading in view (D834). Record crate at Larger: More opens, the keys stay at the foot (D836).
6. New hook `--es voltcap_test_playfix on` (after voltcap_test_artfix; logs "playfix on sessions=..."; nothing saved, `off` or a restart ends it): recap week / month / year with play time (HW-73.1), podium names and golden frame (HW-75.11). One achievement in seven of the made-up sets has no description now.

### HW-82 Updates 872 / 873 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-878-f2181fd, 0 crashes): 2 PASS; 1 PASS but for D846 (a 2:3 cover in square tiles leaves a strip); 3 PASS but for D843, D844, Master System NOT TESTED
29 Dec 2026 (qa-888-3943cde, docs/qa-evidence/hw-20261229-888/RESULTS.md): 3, Master System (a made-up game): the cartridge is whole in the Voltcap row, Grid and the game window, name and console on its sticker: PASS.
28 Dec 2026 (qa-880-fbb2032, docs/qa-evidence/hw-20261228-880/RESULTS.md): D846 verified. Still not seen: Master System.
Results: docs/qa-evidence/hw-20261228-878/RESULTS.md. Not seen: Master System (no such game in the made-up library).
Level 1, QA app only. Restore the layout and the switches afterwards.
1. Voltcap row, Tiles, Grid, Side menu, Spotlight, Dashboard, Library, Arctic: every game in a row has the same size; nothing blurred behind a cover. Game windows still show the cover whole.
2. Hero layout: tapping the small arrows beside the page names turns the page.
3. Settings > Game look > More look options: "Realistic cartridge shapes" on, a cartridge look on (All cartridges), categories GBA, GB / GBC, SNES, N64, Genesis, Master System: the sticker is filled (no small cover with blurred sides), the logo is readable, the sticker does not change once it is there (a logo still downloading may change it once), scrolling stays smooth. A game with a real label scan looks as before. Then both switches back as they were.

### HW-81 Update 871 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-871-2fe4e1b, 0 crashes): 3, 4, 5, 7, 8 PASS; 1 PASS but for small leftovers in nine homes (D826 to D830, D832); 2 PASS but for Record flip (D760); 6 PASS but for D831
Results: docs/qa-evidence/hw-20261228-871/RESULTS.md. D761, D782, D808 to D824 verified, D825 but for Bubbles and Pocket Quest. New: D826 to D832, D834. Still open: D760 in Record flip (the picked game is a miniature while held).
LEVEL 1, QA app only. The findings of qa-869 again, and the category change in every home. Layout, theme and settings written down first and put back.
1. **L2 / R2 in every home** (D823 to D825), film 60 fps where possible: go to game 10 or so, R2, L2 back. The row stands at the remembered game from the first frame with the new games: never empty, never at the first games, no run through the list. Hero, TV room, Night menu, Cross menu, Consoles, Memory card, Magazine, Bubbles and Arctic first.
2. **Left / Right held** 3 s each way: Arctic, Record flip preset, Cinema, Channel grid (continuous): the picked game is whole on screen all the time (D760, D761, D810). Record flip with News on: the News card doesn't move while the row runs (D818).
3. File select: A, then B: no gap where the block belongs (D808). Library, Hero, Icon bar: a game whose logo can't be loaded shows its name (D809).
4. Windows: Resume (label off the cover, D812), Case flow (reflection as wide as its pill, D813), Cube opened and closed on film (no empty frame waiting, D814), Record crate at the largest text (whole rows, D816).
5. Night menu, home and window, with a tall, square and wide cover: the title's first letters whole (D815).
6. Covers: Hub, Icon bar, Hero tiles with a tall and a wide cover (frame round the cover, D819); Arctic, Cinema, Live with a game that has only a square or wide cover (whole, D821); Hero carousel and Voltcap row's wide card: console badge off the title (D817); Live tiles' corner mark clear of the count (D811).
7. Largest text: Spotlight with News and Description (hints free, D822), Arctic with News (words end before it, D782).
8. Save Vault by console: L1 / R1 round both ends: there at once, a save outlined (D820).

### HW-80 Update 870 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-871-2fe4e1b, 0 crashes): 1 to 4 PASS for D803 to D807, but for D833 (2), D835 (1) and D836 (4, Text size Larger)
Results: docs/qa-evidence/hw-20261228-871/RESULTS.md. New: D833 (the list stays where it was after a change of Order), D835 (Pocket Quest's story can't be scrolled). D836 (Record crate at Larger). Not seen: an achievement without a description (the made-up ones all have one).
LEVEL 1, QA app only. Write down the layout, theme and settings first and put them back. PASS only with a screenshot, film or log.
1. Game window > Details in Airy, Art library, Bar, Cardboard box, Case flow, Channel, File select, Green Core, Live, Panels, Timeline, Rental shop, Custom, Pocket Quest, Pocket ribbon: facts side by side, story in view or one press down, scroll bar beside the text (D803, D804). Up / Down scrolls the page as before.
2. Game window > Achievements in five layouts with a long list: "Order" at the line's end, reachable with the D-pad and by touch; an achievement without a description is centred (D805).
3. Settings > Size & text > Text size "Larger", then Size "Large", then "Compact" (put back after): Settings itself, a game window (Classic, Pocket Quest, Cube, Record crate), the R1 panel's choice popups, Who's playing and the save vault take the size at once; popclip on the game windows: every action whole and reachable (D806). Opening and closing filmed once at "Large": cover flies to its place, no jump.
4. Pocket ribbon: tabs on one line; Record crate: More opened and closed, keys stay at the foot (D807).

### HW-79 Update 869 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-869-5482981, 0 crashes): 1, 2, 3 PASS
Results: docs/qa-evidence/hw-20261228-869/RESULTS.md. D797 to D802 verified. Small new ones seen there: D808 (File select), D812 (Resume), D814 (Cube), D815 (Night), D816 (Record crate, largest text).
LEVEL 1, QA app only. Write down the layout, theme and settings first and put them back. PASS only with a screenshot, film or log.
1. Game window with a square, a tall and a wide cover in Airy, Arctic, Classic, Cards, File select, Night menu, Panels, Blades, Green Core, Magazine, Live tiles, Resume, Timeline and Cube: the frame has the cover's shape, no bars; opening and closing filmed once each: nothing jumps, no second frame behind (D797).
2. Settings > Game look > Cards > "Whole covers" off: the frames as before; on again.
3. Terminal: the story under the facts, nothing cut (D798). Record crate: keys at the foot, also after More opened and closed (D799). Storage: the menu's two columns line up (D800). Pocket Quest > Achievements: the first one whole (D801). Cinema with three games in a row: nothing moves when you walk along (D802).

### HW-78 Update 868 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-869-5482981): 2 to 5 PASS but for D810 (Cinema, Left held); 1 in part
28 Dec 2026 (qa-871-2fe4e1b, docs/qa-evidence/hw-20261228-871/RESULTS.md): 1 PASS, D789 verified with a made-up 4:3 background in all five windows; D809, D811, D813 verified. Nothing left here.
Results: docs/qa-evidence/hw-20261228-869/RESULTS.md. **Still open:** scenery in the wide band with a real screenshot (D789). D791 (Pocket Quest) has no effect on the Flip 2 (480 dp high, the rule ends at 420). New: D809, D811, D813.
LEVEL 1, QA app only. Write down the layout, theme and settings first and put them back. PASS only with a screenshot, film or log.
1. Game window opened and closed (A, then B) in Case flow, Cinema, Library, Panels, Side menu: the picture fills its band, nothing jumps when it comes in late (D789). popclip on Pocket Quest (three buttons beside each other, More reachable, D791), Cube, Studio and Airy (D788).
2. TV room and one layout with the plain window: the story ends with a whole sentence, no "..." (D790).
3. Green Core with each light colour (Settings > Home > Layout options): bar, panel, status bar and window in that colour; Green as before (D787).
4. Side menu: category and game name above the row, with a long name and with the largest text; the name changes with the game at once; L2 / R2: nothing reloads; its switch off and on; News and Achievements parts don't touch it (D792).
5. Live tiles: the shortcuts' words whole and one size, also with the largest text (D793). Cinema: Right held 3 s, then single steps: the picked game never covers the next one, no jump (D795). Grid with the badge at the top left: badge and count beside each other (D794).

### HW-77 Update 867, the findings of 28 Dec again (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-869-5482981): 2 to 7 PASS; 1 in part: Big cover and Spotlight PASS, Arctic, Record flip (D760) and Channel grid (D761) not
Results: docs/qa-evidence/hw-20261228-869/RESULTS.md. New: D818 (News card jumps in Record flip), D819 (square frames in Hub, Icon bar, Hero tiles), D820 (Save Vault, L1 / R1 round the end).
LEVEL 1, QA app only. Write down the layout, theme and settings first and put them back. PASS only with a screenshot, film or log.
1. Filmed, Left held 3 s and Right held 3 s: Tile home Big cover, Spotlight, Arctic, Record flip: the picked game is always the big / framed one and whole on screen (D760). Channel grid: pages change at once, never two over each other (D761). One press at a time: still glides.
2. A game started from its window, three times: no bright frame (D762). In Grid: the flying cover whole (D777).
3. One screenshot each with a square, a 2:3 and a wide cover: Big cover, Trading cards, Hub, Spotlight, Icon bar, Record crate, Grid: nothing cut at the edges in Big cover, Trading cards and Grid (D766, D779); badge at the foot, not on the title (D775). Cinema and Arctic: a long name without a cover whole (D774).
4. Game clip part in Side menu: stands still behind the game window (sound and picture), plays on after B (D768); no black card first (D769).
5. Voltcap's own text size at its largest: News in Side menu and Icon bar, description in the receding row preset (D772); preset memcard_rows on Game Boy Advance (D773).
6. Save Vault: A on a save far down, B: the same save lit, 5 of 5; L1 / R1: the light goes along (D776).
7. Recap: right after opening Left goes a week back (D771). Settings search "Collections as folders" in Tile home: the light on the switch (D770). Preset Arcade 1: console name readable (D778).

### HW-76 Updates 864 to 866 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-869-5482981): 1, 3, 5 PASS, 6 PASS with made-up photos, speed PASS (0.6 to 4.2 % janky, was 26 %); 4 PASS but for Arctic (D782) and Spotlight (D822); 2 PASS for covers that come late (nine homes), held with covers still missing NOT TESTED
29 Dec 2026 (qa-888-3943cde, docs/qa-evidence/hw-20261229-888/RESULTS.md): 2, Library, L2 / R2 with covers missing: PASS on film, tiles keep their places and have a colour of their own. The moment a cover comes in was not on the screen.
29 Dec 2026 (qa-887-35eedac, docs/qa-evidence/hw-20261229-887/RESULTS.md): 2, L2 / R2 with covers missing and coming in late: PASS in Spotlight, Hub, Bar, Live tiles, Hero tiles, Side menu (films) and Grid (screenshots; the film broke off). Library and the homes not named: NOT TESTED. Waiting tiles plain black in four homes: D884.
29 Dec 2026 (qa-886-4ed8bb3, docs/qa-evidence/hw-20261229-886/RESULTS.md): 2, L2 / R2 with covers missing, on film: tiles keep their places in Voltcap row and Tiles. Covers coming in after L2 / R2 not seen (the film ended in a category without cover files). Other homes: NOT TESTED.
29 Dec 2026 (qa-884-c6b0cf3, docs/qa-evidence/hw-20261229-884/RESULTS.md): 2, Right held about 2.5 s with covers still missing, on film: PASS in Voltcap row, Tiles and Grid. L2 / R2 with covers missing and the other homes: NOT TESTED.
29 Dec 2026 (qa-883-a5bc0e7, docs/qa-evidence/hw-20261229-883/RESULTS.md): 2, held with covers still missing: still NOT TESTED (the page "Who's playing?" lay over the home).
Results: docs/qa-evidence/hw-20261228-869/RESULTS.md. New: D817, D821 to D824. Hub, Icon bar and Hero tiles frames: D819.
LEVEL 1, QA app only. Write down the layout, theme, text size inside Voltcap and settings first and put them back (never the device's own font size). PASS only with a screenshot, film or log.
1. Covers (866), one screenshot each with games of different shapes (a square GBA, a tall Genesis, a wide SNES or N64 one): Voltcap row, Tile home and its Big cover, Grid, Tiles, Side menu, Spotlight, Hub, Icon bar, Circuit, Hero tiles, Library, Timeline, Consoles, Arctic, Cinema, File select, Carousel. No blurred copy of a cover anywhere behind or beside it; frame, glow and badges stand on the cover itself.
2. The same rows filmed, Right held 3 s, then L2 / R2: tiles keep their places, nothing jumps when a cover comes in late; the game window grows out of the cover itself. `dumpsys gfxinfo` for the Voltcap row (27 Dec: 26 % janky with Whole covers on).
3. Settings > Game look > Cards > "Whole covers" off: every tile full again as before; on again.
4. Large text (Voltcap's own text size at its largest) with a part of each kind on: Case flow, Circuit, Consoles, Cover details, Cross menu, Memory card, Arctic, Icon bar, Spotlight: nothing over the layout's words.
5. A pale theme in its own colours: Circuit and Cross menu readable everywhere.
6. Cartridges with "The game's own photo" (865), turned round in the game window: front, sides and back fit together, no board standing out round the photo; a Game Boy Color game that also runs on a Game Boy has a black / grey back, not a see-through one.

### HW-75 Updates 859 to 863 (for the version after v0.7.2) - RUN 28 Dec 2026 (qa-863-29eac42, 0 crashes): 2, 3, 8, 9, 10 PASS; 1, 4, 5, 6, 7 in part
28 Dec 2026 (qa-880-fbb2032, docs/qa-evidence/hw-20261228-880/RESULTS.md): 11, golden frame: Voltcap row PASS, Grid and Tiles D850. Still open: the player's bar and buttons (6, needs real music; owner).
28 Dec 2026 (qa-878-f2181fd, docs/qa-evidence/hw-20261228-878/RESULTS.md): 11, podium names whole at normal and Larger text PASS, golden frame NOT TESTED (no made-up game is mastered). Record flip (D760) PASS. Still open: the player's bar and buttons (6, needs real music; owner).
28 Dec 2026 (qa-871-2fe4e1b, docs/qa-evidence/hw-20261228-871/RESULTS.md): D760 (Arctic) and D761 PASS, Record flip in part. Still open: the player's bar and buttons (6, needs real music); golden frame and podium name (11) need a test hook that adds play time (the QA build is not debuggable, its files can't be filled in from outside).
28 Dec 2026 (qa-869-5482981, docs/qa-evidence/hw-20261228-869/RESULTS.md): 7 PASS (a part placed by hand stays after two presets), 1: see HW-77 (D760, D761 in part), 5 PASS (D768). Still open: the player's bar and buttons (6, needs real music), golden frame and podium name (11, needs a played game).
Results: docs/qa-evidence/hw-20261228-863/RESULTS.md. 1: D763 to D765 and File select PASS; still there in part: D760 (Big cover going Left, Arctic going Right), D761 (Channel grid), D762 (one bright frame), D766 (3.5 % cut each side). 2: D767 is no defect, 10 of 10 first presses. 4: PASS, but large text D772. 5: D768 (clip plays on behind a window), D769. 6: one player, five colours, pad PASS; the bar and pressing the buttons not run. 7: D773, D774. 10: 1.7 to 3.4 % janky with whole covers, 1.7 to 2.9 % without.
**Still open:** a part placed by hand (7), the player's bar and buttons (6), golden frame and podium name (11).
LEVEL 1, QA app only. Write down the layout, theme and settings first and put them back. PASS only with a screenshot, film or log.
1. What part 1 of 27 Dec found (D760 to D766), filmed: Right held 3 s, Left held 3 s in Tile home Big cover, Spotlight, File select, Channel grid, Arctic, Record flip, Deck row; a game started from its window (no bright flash, no profile picture over it); Settings search "Collections as folders" from another layout; Grid pills with a pale theme.
2. D767: "Apply with this background" on another layout's preset, by pad and by touch, five times each. If a press does nothing: film and logcat.
3. The row that climbs to the upper right (861): games get smaller all the way, none grows again.
4. One-press parts (860), R1 > Home parts and Settings > Home > Layout & presets > "On your home screen": News, Achievements, Game clip, Music player on and off, each in one press, in Side menu, Hub, Spotlight, Icon bar, Cross menu, Voltcap row. Nothing over anything else (screenshot each, also at the large text size). B closes the window.
5. Game clip: after a short wait the game's video plays on the card, not behind the home too; no video: its picture; without either: no empty card. It stops with a window open. `dumpsys gfxinfo` with it on and off.
6. Music playing: one player only, in its place; Previous / Play / Next / the bar with the pad and by touch; "Music player colours": all five.
7. Presets with parts, one screenshot each: side_carts, row_even, row_deck, row_flip, bar_low, l_circuit, con_std, crate_shop, l_cross, cross_ember, memcard_rows, cinema_mixed, arctic_open. The next preset takes them away; a part you placed yourself stays.
8. Several backgrounds (862): "more backgrounds" opens the row, each one press, "Back to my background".
9. Settings > Game look > More look options > "Realistic cartridge shapes" (off by default): on, then Side menu cartridges and a cartridge in the game window, turned round: front, sides, back fit together; pictures of real cartridges unchanged. Off again.
10. Speed (863): Voltcap row, Right held, `dumpsys gfxinfo` with "Whole covers" on and off (27 Dec: 26 % and 9 % janky); the soft edges beside a cover look as before, none missing.
11. Still open from HW-71 to HW-74: 72.6, 74.1 by pad, the presets of 74.3 / 74.4 not reached, all of HW-73, screensaver, golden frame, podium name.

### HW-74 Update 858 (for the version after v0.7.2) - RUN 27 and 28 Dec 2026 (qa-858-e44a5ab, qa-863-29eac42): 1, 2, 5, 6 PASS; 3 and 4 PASS but for D778, D779 on the 51 presets of 28 Dec, 11 not reached
Results of 28 Dec: docs/qa-evidence/hw-20261228-863/RESULTS.md
LEVEL 1, QA app only. Write down the layout, theme and background first and put them back. PASS only with a screenshot, film or log.
1. Settings > Home > Layout & presets, with the pad and by touch, also at the large text size: every preset's strip "Goes well with it" shows its picture, whole words and its button; Down reaches the button and goes on.
2. "Use this background" on a preset of the layout in use: only the background changes; "Back to my background" puts yours back exactly (also after two different ones, and after closing Settings). "Apply with this background" on another layout, then Undo: layout, look and background as before. Plain "Apply" never changes the background.
3. Suggested scenes on the real screen, one screenshot per home (Voltcap row, Tile home, Dashboard, Live tiles, Side menu, Cross menu, Spotlight, Icon bar, Shelf, Hub, Resume, Channels, Library, Timeline, Consoles, Hero tiles, Trading cards, Cube, Memory card, Case flow, Arcade, Pocket Quest): names and small text readable, nothing flickers. (The cloud can't draw every scene, so this is the first real look.)
4. The new presets, one screenshot each: at least Record flip, Deck row, Many channels, Arctic hub open rail, File select six files, Bartop machines; Right held 2 s in the first two.
5. Arctic with the menu always open (D757): name, facts and covers stand beside the menu, none under it; L2 / R2 changes the games at once.
6. Cinema and Arctic: the name under the picked card whole at the bottom, under its own card also at the right edge (D758, D759); a game without a cover too.

### HW-73 Updates 855 to 857 (for the version after v0.7.2) - MOSTLY RUN 28 Dec 2026 (qa-863-29eac42): 2 to 7 PASS but for D771 (recap arrows) and D776 (B in Save Vault); 1 only with empty recaps
28 Dec 2026 (qa-878-f2181fd, docs/qa-evidence/hw-20261228-878/RESULTS.md): 1, the recap with play time (hook `playfix`) PASS: week, month, year, first screen to the end, the arrows, L2 / R2, Remove apps, B. Nothing left here.
28 Dec 2026 (qa-871-2fe4e1b): the recap with play time not run again, for the same reason: it needs a test hook that adds play time for some games over the last weeks, for the session only.
28 Dec 2026 (qa-869-5482981): still open, a recap with play time needs a test hook that adds some.
Results: docs/qa-evidence/hw-20261228-863/RESULTS.md. **Still open:** recap with play time (podium, calendar, Most played) and covers at most played games: the made-up library has no play time, it needs a test hook that adds some.
LEVEL 1, QA app only. Note the settings first and put them back. PASS only with a screenshot, film or log.
1. Recap (Stats > This week, This month, This year), screenshot each: the first screen whole (time, comparison, four numbers, podium), then scrolled to the end with the pad: calendar / bars, Most played with covers, consoles; nothing cut, also at the large text size.
2. In it, filmed: left arrow to an earlier week, right arrow back, L2 / R2 through week, month, year: the page never goes blank, title and numbers change in one go; an empty week says so in the middle; X opens Remove apps, B closes that, B again the recap.
3. Save Vault: the QA app never connects to Drive, so open it with the test saves (`voltcap_test_vault_fixture`, TestHooks.kt): the panel on the right follows the pad at once, Down / Right never get stuck in it, A and a tap on the panel open the save, B goes back to the same save; Filters & look; each style (squares, capsule, SD card, memory card, floppy, icons only, PS2 browser): its picture in the panel whole. L1 / R1 by console.
4. Stats: the three cards, Last week / month / year, covers at most played games. What should I play?: covers, pick one with A. A game's play stats: no box with a dash.
5. Whole covers in Airy, Night menu, File select, Pocket Quest, Cinema, Arctic; TV room: the logo in its strip, not on the name (nothing else in it changed); Library with small boxes: long names in three lines.
6. The preset "Rummaged box" (put your layout back after): crooked, no box through another; Right held 2 s.
7. Empty windows: App drawer search "zzz", L1 with no shortcuts, a game without achievements: icon and line in the middle; B closes. Settings > Controls > What the buttons do; Library and Accounts: every folded group has its line.

### HW-72 Updates 853 and 854 (for the version after v0.7.2) - PARTLY RUN 27 Dec 2026 (qa-858-e44a5ab): 1, 3, 4, 5 PASS; 2 measured (Voltcap row 25.8 % janky with, 8.6 % without; Library 19.6 %); 28 Dec 2026 (qa-863-29eac42): 6 PASS, 2 now 1.7 to 3.4 % with, 1.7 to 2.9 % without
LEVEL 1, QA app only. Note the settings first and put them back. PASS only with a screenshot, film or log.
1. Whole covers, screenshot each: Grid, Voltcap row, Library, Timeline, Consoles: square covers (GBA, PlayStation) whole with their title, the soft ground calm, the badge readable. Settings > Home > Layout options > "Whole covers" off: as before; put it back on.
2. The same homes with Right held 2 s (`dumpsys gfxinfo`, against the switch off): not slower, no cover changes its size after it came in.
3. A game window without save sync set up: no line about it; with an app: none either.
4. Record crate: the description in the panel, nothing cut. Resume: Details and the achievements readable, the cards end level with the four keys.
5. 854, Settings with the pad and by touch: every section's list has its lines, nothing cut (also at the large text size); Down goes card by card; Home > "Extras on the home screen": "Save changes for" is one line, picking "Only ..." shows its words, back to All layouts.
6. 854, Grid with the preset "Box collection" (put your layout back after): the boxes fill the rows; L2 / R2 at once.

### HW-71 Updates 851 and 852 and what HW-70 left open (for the version after v0.7.2) - PARTLY RUN 27 Dec 2026 (qa-858-e44a5ab): 2 to 5, 7 PASS (D742, D744 to D746, D749), 1 found D760 / D761, 7 found D762; D750 needs Android 12 or older
28 Dec 2026 (qa-880-fbb2032, docs/qa-evidence/hw-20261228-880/RESULTS.md): 8, D847 (Magazine) verified.
28 Dec 2026 (qa-878-f2181fd, docs/qa-evidence/hw-20261228-878/RESULTS.md): 8, 57 more presets of 27 homes, one screenshot each: PASS but for D847 (Magazine). Podium names PASS, golden frame NOT TESTED.
LEVEL 1, QA app only (the owner may lift the 15 minutes for one sitting in chat). Note the settings first and put them back. PASS only with a screenshot, film or log. Install only the newest build, it holds 843 to 852.
1. Right held 3 s, then Left held 3 s, filmed, in Voltcap row, Tile home "Big cover", Cinema, Arctic, Resume, Cube, Blades, Coverflow details, Spotlight, Timeline, Hero, Twin homes (D741): covers all the way across, the picked game in view, its name readable the whole time; on letting go nothing jumps. Then single presses: they glide as before. `dumpsys gfxinfo` for Voltcap row (849: 26 / 25 / 9 / 11 % janky).
2. Voltcap row: on letting go the wide place stands still, no blink (film, frame by frame); then one press: it slides as before.
3. Consoles, L2 / R2 ten times (D742): the new games are there at once, never gone for a frame.
4. Settings opened by touch, a section opened by touch, then Down (D744): the page's first setting is lit. Also after a sub-page.
5. A pale theme (D745, D746): search for "zzz" in Voltcap row and Grid; an achievement list: rarity readable.
6. 850: Details as bright as Trophies and More in the game windows of Voltcap row, Tile home, Hero, Library; the screensaver, ten pictures: games only.
7. The start animation: `adb shell touch /sdcard/Android/data/com.shelf.launcher.qa/files/qa_start_animation`, start a game from Voltcap row, Tile home and Grid (filmed): the cover flies once to the middle, no blink, no game starts. Delete the file afterwards.
8. The 61 presets HW-70 didn't reach (HW-69 6); golden frame and podium name (HW-65 3, 4).
   New in 852: item 1 also in Night menu, Library, Memory card, File select, Channel, Magazine, Terminal (D748: they have keys of their own). Resume with Endless on: Left three times from the first game, then a category or search with one game (D749): no crash. Settings opened with the pad, a sub-page, B: one press goes back (D750; the fault itself shows only before Android 13: GT78 if it is connected by USB). Settings search "Collections as folders" outside Tile home, A, then Down three times and wait (D751): the light stays where you are.
9. Owner's hands: their Steam profile name in the QA app (Settings > Achievements), then a Steam game's list (time to the first line; locked / unlocked / next); NOT Peanuts' saves (HW-62, 5): the QA app never syncs with Drive, by design (`CloudSync.qaPaused`), so there is nothing to see there. That check needs a real version with 852 (D747): owner's OK first, and a game whose save doesn't matter.

### HW-70 ONE LIST for everything since qa-842 (updates 843 to 850, for the version after v0.7.2) - PARTLY RUN 27 Dec 2026 (qa-849-0958137): 0 crashes; A 1, 2, 4 PASS, 3 FAIL when held (D741) and D742, 5 but for Tile home (D743), 6 can't be seen in the QA app; B 7, 9, 10, 11 PASS, 8 65 of 126 presets PASS. New also D744. OPEN: what is new in 850. docs/qa-evidence/hw-20261227-849/RESULTS.md
The owner tested neither qa-847 nor qa-848 (27 Dec 2026): install only the newest build, it holds all of it. This list replaces HW-65 to HW-69 as the order of work; their entries below keep the details.
LEVEL 1, QA app only, max 15 minutes a sitting: A first, B another time. Note the settings first and put them back. PASS only with a screenshot, film or log.
**A - must work**
1. Start five times (`am start -W`), nothing lost: accounts, logos, achievements, settings (HW-69 2). 0 crashes in the log over the whole session.
2. R1: the first tap and the first button right after it opens (HW-69 4); opened by touch nothing is lit, the first Down lights the first control (HW-67 1).
3. Left / Right single and held 2 s in Voltcap row, Hero, Tile home "Big cover", Channel grid, Consoles (filmed, `dumpsys gfxinfo`): nothing jumps, blinks or is cut (HW-65, HW-66, HW-68 1). L2 / R2 at once everywhere.
4. New in 849, screenshot each: Grid, Library, Timeline, Consoles, Dashboard, Record crate, Cards: the picture behind is soft and every name reads; no frame or box edge in the shade; moving on is as smooth as before (gfxinfo against Spotlight, which has no blur). Theme > Background > "Blur behind the games" 0: the sharp picture is back; 100: softer; put it back.
5. New in 849: the achievement count is at the foot of covers, off the title; Settings and the R1 Achievements tile offer "Automatic"; a corner picked by hand stays that corner after a restart.
6. Start a game from Voltcap row, Tile home and Grid: the cover flies once to the middle, no blink (HW-68 4).
   New in 850: game windows of Voltcap row, Tile home, Hero, Library: Details is as bright as Trophies and More beside it. The screensaver (Settings > Screensaver > preview), at least ten pictures: games only, never Gallery or another plain app; also with Second screen "Art slideshow" where there is a second screen.
**B - looks and the rest**
7. New in 849: Consoles: the covers beside the picked one are solid and darker, the Game Boy Advance logo is white on its unit, the units glide as before (gfxinfo); Hub, Side menu, Spotlight: the achievements panel is one frame with no empty strip; Hero names the category once; Icon bar with a logo names the game once.
8. Presets, each layout's list once through, undo puts the old home back (HW-69 6, HW-68 5).
9. Speed of Case stacks, Arcade, Hero tiles, Library, Icon bar, Circuit, Cardboard box, Game shelf (HW-69 1, 3).
10. White pictures, few games, games without a cover, eight files in File select (HW-68 2, 3, 6; HW-69 5, 7).
11. Terminal's lists, moving backgrounds at rest (HW-67 2, 3); full Game Boy Advance stickers on, then off (HW-69 8).

### HW-69 Speed, readable badges, presets with parts (848, for the version after v0.7.2) - PARTLY RUN 27 Dec 2026 (qa-849-0958137) as part of HW-70: 1 to 4, 7, 8 PASS; 5 but for D743; 6 65 of 126 presets. docs/qa-evidence/hw-20261227-849/RESULTS.md
LEVEL 1, QA app only. Note the settings first and put them back.
1. Speed, against qa-842 / -847 if there is time (`dumpsys gfxinfo`, held 2 s, three times): Case stacks, Arcade, Hero tiles, Channel, Library, Icon bar, Circuit, Cardboard box. Game shelf too: the cloud counts slightly more work there than before.
2. Start: `am force-stop` then `am start -W` of the QA package, five times: TotalTime (qa-842 class: 830 to 960 ms). Then accounts, logos and achievements are all still there. Settings from R1 and from the menu: the time to the first picture (film), its controls work at once.
3. Cardboard box, a category not seen yet: cases there at once (spines first), no empty box (film).
4. R1, first page and Device page: the first tap on a tile right after the panel opens counts.
5. Looks: badges beside small covers in every row home (nothing over a title), Rental shop and Icon bar with 2 to 5 games, a picked case on Rental shop's top shelf under the sign, small grey text at arm's length.
6. Presets: each layout's list once through: parts (logo, achievements, news, description) stand clear of covers, names and status bar; undo puts the old home back; a part you moved yourself stays; Left / Right with a logo part: nothing jumps; L2 / R2 at once.
7. File select with eight files, Coverflow details, Tile home "Big tiles" with the profile picture, Green core's games page: nothing overlaps.
8. "Full stickers on Game Boy Advance cartridges" (off): on, a GBA game without a label scan: whole cover on the sticker; one with a scan as before; off again.

### HW-68 A calmer home (847, for the version after v0.7.2) - PARTLY RUN 27 Dec 2026 (qa-849-0958137) as part of HW-70: 2, 3, 5, 6 PASS; 1 but for held (D741) and a folder; 4 can't be seen in the QA app. docs/qa-evidence/hw-20261227-849/RESULTS.md
LEVEL 1, QA app only. Note the settings first and put them back.
1. Layouts > Tile home > preset "Big cover": Left / Right single and held 2 s, by pad and by touch (filmed): the big cover, name and small covers glide, nothing jumps or is cut; a folder can be picked, opened with A and left with B; the pill at the top never touches the status bar; L2 / R2 at once; the same at large text and on the second screen's device if there. Janky % from `dumpsys gfxinfo`.
2. A game with a very light picture (or a white wallpaper) in Voltcap row, Tile home, Hero, Library, Dashboard: every name reads; then a dark one: the picture isn't darker than before. Switch "Darken bright pictures" off and on.
3. Bubbles and Memory card on a category with 1 to 5 games: in the middle; then L2 / R2 to a full one.
4. Start a game from Voltcap row, Tile home, Hero and Grid (filmed): the cover flies from its place to the middle, once, without a blink; with animations off it is simply there.
5. Presets of Arcade, Cinema, Arctic, Coverflow details, Artwork library and the three Pocket homes: each can be picked, looks like its text, undo puts the old look back.
6. Games without a cover in Case flow, Case stacks, Game shelf, Coverflow details, Rental shop: the console's colours, a whole name, the console's picture; a game with a cover or a real spine as before. "Console look for games without a cover" off, then on again.

### HW-67 D719, D736 and rest (846, for the version after v0.7.2) - RUN 27 Dec 2026 (qa-849-0958137) as part of HW-70: 1 PASS (new: D744), 2 PASS by pad, 3 PASS. docs/qa-evidence/hw-20261227-849/RESULTS.md
LEVEL 1, QA app only.
1. R1 opened with the button, Battery saver held by touch: nothing lit; the first Down lights the first control. The same from Settings and from a game's window. All with the pad: the first control lit as before.
2. Terminal: its game window opened by touch, then Down: the commands keep their size and place, only the picked one shows its sign. The same in Terminal's own list.
3. At rest (D717): 45 s without a press, then `top` for 5 s on Grid, TV room, Voltcap row, Arctic: the moving background calms down after 10 to 30 s, so 5 s after a press all four still draw 60 a second as meant.

### HW-66 Nothing jumps (845, D732-D735, for the version after v0.7.2) - RUN 27 Dec 2026 (qa-849-0958137) as part of HW-70: PASS. docs/qa-evidence/hw-20261227-849/RESULTS.md
LEVEL 1, QA app only, filmed. Channel grid and Hero tiles: Right past the last column in view, single and held: the grid glides, the picked tile stays whole; a category change is there at once. File select, Bubbles, Cards: move on quickly, five steps: nothing blinks or snaps.

### HW-65 Voltcap row and Hero carousel (843, 844, D718, D730, D731, for the version after v0.7.2) - PARTLY RUN 27 Dec 2026 (qa-849-0958137) as part of HW-70: 1 Hero 0 %, Voltcap row 26 / 25 / 9 / 11 % janky and D741; 2 PASS; OPEN: 3 golden frame, 4 podium name. docs/qa-evidence/hw-20261227-849/RESULTS.md
LEVEL 1, Flip 2 (or any handheld), QA app only.
1. Voltcap row (wide capsule, covers only, one carousel view) and Hero: Right / Down held 2 s, three times; janky % and p99 from `dumpsys gfxinfo` (compare with qa-841 / -842 if there is time).
2. Slow single steps, filmed: covers, names, frame and badges in place, nothing jumps or blinks; Hero's names never cut at the end of a step. A game without a cover: its console glides.
3. A mastered game, golden frame (Achievements), 5 s without a press: the light runs over the frame, `top` CPU low.
4. Recap, a long name on the podium: whole in up to three lines.

### HW-64 The rest of the check of 841, and smoother homes (842, D137, D706, D711-D717, for the version after v0.7.2) - RUN 26 Dec 2026 (qa-842-9f9ea6f): 3 to 6 PASS, 0 crashes; 1 Case stacks 14 / 8 / 2 % janky (was 21 to 24 %, D137), the other homes 0.6 to 5.8 %; 2 measured, not compared with 841 (D717). docs/qa-evidence/hw-20261226-842/RESULTS.md
LEVEL 1, Flip 2 (or any handheld), QA app only. `dumpsys gfxinfo com.shelf.launcher.qa reset` before, `gfxinfo` after each run.
1. Case stacks: Right held 2 s, three times (was 21 to 24 % janky on qa-841). The same once each on Game shelf, Rental shop, Side menu, Circuit, Spotlight, Grid, TV room. Note janky % and p99.
2. Grid and TV room, no press for 5 s (before the idle rest at 10 s): `top` CPU of the QA app; with qa-841 as comparison only if there is time.
3. Each of those homes: the selected game's glow / frame / lift as before, spines and cases in their places while moving, nothing blinks.
4. With the pad: Artwork & details, Cartridge shell, Guide open with the first control lit; by touch nothing lit. Cartridge shell x1.3: a whole row of shells beside the filters.
5. Recap: R2 / L2 week, month, year: the light goes along. Library on a light picture: the selected name. Cinema, no cover: the 80-letter name.
6. Memory card, Okami's save: whole at its tallest, a small figure in the ball of light.

### HW-63 The fixes of the Flip 2 check of 840 (841, D704-D711, for the version after v0.7.2) - RUN 26 Dec 2026 (qa-841-8c7c3aa): 1 and 3 PASS, 0 crashes; 2 PASS but for Library's selected name (D706); 4 in part (D711: Okami's icon cut at the top); 5 FAIL (D712). docs/qa-evidence/hw-20261226-841/RESULTS.md
Level 1, QA app, the Retroid Flip 2. Not release blocking. Text x1.3 = Voltcap's own Text size, restored after.
1. **Settings search:** "ROM folders", "Steam games", "Over other apps", "Check for updates", "Rediscover": A opens the page with that setting lit and the D-pad on it (a heading: on the first control under it).
2. **Orange on a nearly white picture** (Name & logo > Style > Nothing): Voltcap row's category and "New" lines, Library's selected name, count and other tabs: readable, contrast measured.
3. **x1.3, status bar on:** console browser Generations (Dreamcast, a long name), Drawers ("Nintendo Entertainment System" in whole lines, not sliding), Slides (cover clear of "Platforms 14 / 24"); Twin icons: "All games" clear of the left panel; Accounts: "RetroAchievements" in one piece. x1.0 once each: as before.
4. **PS2 saves:** Okami's icon turns in the middle of its place and stays in the picture; two other icons as before.
5. Cinema: a game without a cover and an 80-letter name: whole at x1.0.

### HW-62 Achievements, Settings taps, names on light pictures, Peanuts saves (839, 840, D698-D703, for the version after v0.7.2) - PARTLY RUN 26 Dec 2026 (qa-840-34b3d1c): 1 and 3 PASS, 4 PASS but for the orange category line (D706), 0 crashes; OPEN: 2 (Steam; 27 Dec 2026 only seen in the owner's 0.7.2: two lists in 1.5 s each, to compare with), 5 (Peanuts). docs/qa-evidence/hw-20261226-840/RESULTS.md, docs/qa-evidence/hw-20261227-849/RESULTS.md
Level 1, QA app, the Retroid Flip 2. Not release blocking.
1. **Achievement lists:** a game with 60+ achievements, full list and three layouts' own lists (Disc station, Camera, Arcade): D-pad down one press at a time to the end and back up: one trophy per press, the lit one always in view. Locked / Unlocked / Next up change it with one press.
2. **Steam** (owner's account only, else NOT TESTED): two games after each other, one of them Dead Cells: both lists within a few seconds, unlock rates a moment later.
3. **Settings by touch:** every section, then each of its sub-pages: the first tap opens it. The same with the D-pad and A.
4. **Names:** Name & logo > Style > Nothing, a game with a nearly white picture, Voltcap row, Tiles, Arctic, Case flow: name and category readable. Search "hard to read": it opens Name & logo.
   (27 Dec 2026: 5 can't be run in the QA app - it never syncs, by design. It needs a real version with 852 and the owner's OK, Level 3.)
5. **Peanuts Native** (only where it is installed with a game the owner owns and Drive is connected, else NOT TESTED; never touch real saves without the owner's OK, Level 3): Settings > Sync offers "+ Peanuts Native saves" or finds the folder; a save made in a game goes up only after coming back; Save Vault lists it under the game.

### HW-61 Behind the screens, part two, and Settings at large text (838, D666-D697, for the version after v0.7.2) - PARTLY RUN 26 Dec 2026 (qa-840, qa-841-8c7c3aa): 4, 7 and 8 PASS; 2 PASS (black after 5 minutes, there is no 1 minute choice); the rest OPEN. docs/qa-evidence/hw-20261226-841/RESULTS.md
Level 1, QA app, the Retroid Flip 2. Not release blocking.
1. **Tuner:** heat guard on, AutoTDP on for two app games (no emulator needed). Start one, switch to the other from Recents: within 10 s the in-game notification names the second one and its readings move. Back in Voltcap with both off device-wide: the notification goes.
2. **Screensaver** (black after 1 minute): once black, the QA app's frames stop (gfxinfo count stands still); a press brings Home back. Its console line reads "PlayStation 2", not "PS2".
3. **Saves** (owner's account only, else NOT TESTED): a save made in RetroArch with logging on arrives on Drive within two minutes.
4. **Settings with Voltcap's own Text size on Larger** (restored after): Screensaver, Categories, Backup, Accounts › Spotify, Home › Layout options › Colours for this layout: every button whole, reached with the D-pad, no name cut.
5. **RomM** (owner's server only, else NOT TESTED): consoles in one row, D-pad down reaches the games, scrolling loads past 60; Wi-Fi off for a moment while scrolling: it goes on by itself.
6. **Over an app game:** the stats box keeps its width while the numbers change; the music chip (only where music plays, else NOT TESTED) shows whole lines and keeps its height. Quick menu from the notification: D-pad down walks the whole list, then Done.
7. **Popups:** R1 > overlays, 640 dp wide: its first line is in view when it opens.
8. **Touch:** Cinema, Arctic, Case flow, Circuit: move two games on, then tap the game in the middle: that one opens. Tap a category after changing it with R2: the one you tapped opens. Two QA profiles, a PIN set on one: a tap on it asks for it.
9. **Phone remote** (a phone in the same Wi-Fi, else NOT TESTED): with a Settings page open its D-pad moves there and B closes it.
10. **Achievements** (owner's account only, else NOT TESTED): a Game Gear or Lynx game shows its achievements. A folder "wonderswancolor" or "ngpc": Settings > Emulators offers RetroArch's core.
11. **Save Vault** (Drive connected, else NOT TESTED): three saves on, press Sync: when it ends you are still on the same save; a PS1 / PS2 game with many saves: UP from its buttons, then DOWN reads to the last one.
12. **Achievements over a game** (owner's account only, else NOT TESTED): open the box, tap a trophy for its comments, pause the music: they stay open. Another list starts at its top.

### HW-60 The whole app, window by window (836, 837, D619-D665, for the version after v0.7.2) - PARTLY RUN 26 Dec 2026 (qa-840, qa-841, qa-842-9f9ea6f): 2 and 5 PASS; 1 PASS but for D719, OPEN there: Working in the background; 3, 4, 6 OPEN. docs/qa-evidence/hw-20261226-842/RESULTS.md
Level 1, QA app, the Retroid Flip 2 (16:9), then a 4:3 handheld; x1.0, then x1.3. Not release blocking.
1. **Windows:** a game's Start menu, Artwork & details, Cartridge shell, Working in the background, Battery saver, Guide (closed by touch), Recap (week / month / year): buttons on the screen, first row lit with the pad, nothing lit after touch.
2. **Console browsers:** Blades, Generations, Channel, Drawers, Slides: names whole, turning quick left and right.
3. **Starting:** a game whose file was renamed: Voltcap says so, the emulator stays closed. The same with the card out (owner's hand).
4. **Without Wi-Fi:** five games opened, Wi-Fi back on, Voltcap started again: their logos, clips and screenshots come in.
5. **Settings search:** "ROM folders", "RetroAchievements", "Clock": found, A opens the place.
6. **Cloud sync** (owner's account only, else NOT TESTED): a star set while it runs is there afterwards.

### HW-59 What the look through every home found (835, D607-D618, for the version after v0.7.2) - RUN 26 Dec 2026 (qa-840, qa-841, qa-842-9f9ea6f): 1 to 5 PASS (D711, D712 verified); OPEN: a 4:3 handheld. docs/qa-evidence/hw-20261226-842/RESULTS.md
Level 1, QA app, any 16:9 handheld and a 4:3 one, x1.0, then x1.3. Not release blocking. Games without a cover, one with a long name.
1. **Pocket Quest:** category names in line with their icons; the name printed on a cartridge without a scan is free of the console badge.
2. **Library:** long names under the tiles stand still, the selected one slides. **Cinema:** the name on a coverless tile whole.
3. **Memory card:** the light behind a console fades out all round; a PS2 game shows its own turning save icon (online; the cloud renders can't draw it).
4. **x1.3:** Channel and Twin icons names in whole lines, Twin desk's console line under a long name, File select's two-line names together. An N-Gage folder reads "N-Gage".
5. **File select** on the first game: its corner stays clear of "SELECT FILE" for ten seconds. **Cover details** with a two-line name: the console's line is free of the case.

### HW-58 The third Flip 2 findings again (834, D601-D605, `claude/beautiful-edison-au83l0`) - RUN 26 Dec 2026 (qa-840, qa-841, qa-842-9f9ea6f): 1 to 3 PASS (D601 to D605), 0 crashes; 4 Case stacks better, 14 / 8 / 2 % janky (D137). docs/qa-evidence/hw-20261226-842/RESULTS.md

### HW-60 Every layout's own second-screen half (836, `claude/sleepy-darwin-fo12qy`) - OPEN
Level 1, QA app, the AYN Thor on USB (it needs the second screen), x1.0, then x1.3. **Release blocking for 836** (nothing of it has run on a second screen). Scripts that expect the dashboard on the lower screen
(dock, pages) must first open it: `voltcap_test_twindash on`, or Settings > Screens > "Second screen matches the layout" off (put back on afterwards).
1. **It comes up:** Settings > Screens > Use the second screen on. On TV room, Game shelf, Record crate, Arcade cabinets, Hero carousel, Cinema, Dashboard, Side menu, Terminal, Memory card, Grid, Channel grid: the lower screen
   shows that layout's half (its colours, key shapes and words), the game selected above, its picture, facts and keys. Screenshot each (both screens). Then walk every other layout once (47 in all; Layout Studio and the five
   two-screen layouts keep what they had): nothing cut, nothing overlapping, no empty half.
2. **It follows:** move through the games above: the half's game, picture and lit game in the strip / list / wall change with it, no flash, no blank frame; L2 / R2: the category name and games swap in place, nothing replays (rule 14; `device/catswitch.sh` with the lower screen in the recording).
3. **Touch:** Play starts the game; Details opens the layout's game window above; Achievements opens that game's list; the star toggles the favorite (and is absent while the game is open in the background); a tap on a game beside
   selects it above, a tap on the lit one opens its window; drag the strip / the list / the wall: the selection steps one game (one page) at a time; ◀ ▶ change the category.
4. **Controller:** ▼ past the last row above comes down (one press, the accent ring on a key); ◀ ▶ ▲ ▼ reach every key and game, first and last; A presses; B and ▲ past the top go back up; nothing needs two presses (R23).
5. **Game window open above:** the half dims; a tap on it closes the window; no game can be started under it. With Settings > Screens > "Game window on the second screen" on: the window shows below instead, the half returns when it closes.
6. **Dashboard and back:** the Dashboard key opens the pages and the dock; the arrow in its header returns to the half; changing the layout returns to the half. Layout options > "Open normal second screen" off: no Dashboard key.
   A game whose profile sets its own second-screen page: the dashboard with that page shows for it. The R1 Magnifier tile: greyed with its reason while a half is up.
7. **Off:** "Second screen matches the layout" off: the dashboard on every layout, exactly as before; the five two-screen layouts unchanged either way.
8. **Popup geometry gate (R26) on the lower screen** for one layout of each arrangement at x1.3: every key whole, >= 24 dp, none overlapping.
9. **The scenes (837):** on TV room, Game shelf, Cardboard box, Rental shop, Disc station, Console stack, Record crate, Card binder, Arcade cabinets, Orbit deck, Bubble home, Cinema, Game magazine, Timeline, Terminal, Circuit board, File select,
   Pocket camera, Green Core, and the last 13 (Voltcap row, Tile home, Hero carousel, Hero tiles, Live tiles, Side / Cross / Night menu, Blades, Arctic hub; the walls of Grid, Channel grid, Icon bar): the scene is whole (the set and its console, the record and the crate, the cabinet ...), the picture sits in it, nothing of it covers a key or a word; the backdrop is faint - every fact and name reads at arm's length
   (write down any that doesn't: the backdrop gets fainter, not the text bigger). Nothing in a scene moves, ever. With a game that has a tall cover (a disc case), a wide cover and no picture: the stage still looks right (a disc's stage shows the name plate for a game without a picture).


### HW-61 Lower-screen companions and the three second-screen modes (838, `claude/sleepy-darwin-fo12qy`) - PARTLY RUN 1 Jan 2027, AYN Thor, qa-847-f453166, 0 crashes: 16 PASS (D650 to D654 verified), 14 PASS for the free slots, 15 PASS (D645 verified, sharp behind Case stacks), 13 ten games PASS in three layouts. Before: 1, 2, 4, 5, 8, 12, 13, 14, 15 PASS but for what is listed as left, 7 idle better than in 842 (D18)
QA (device) results: docs/qa-evidence/hw-20270101-847/RESULTS.md (and hw-20270101-846, -844, hw-20261231-843, -842). New: D655 (dashboard's Achievements: an empty place where a badge can't be loaded). Left: 13 with played games (needs the museum branch's playfix hook), a game with several pictures, folder icon, guide pick in full, ten games in more layouts, D634 at rest in Pocket camera; 1 the largest text; 3 a song's keys by touch, Open manual with a manual; 6 popclip.sh; 7 battery comparison (20 minutes, only if the owner allows it); 9 a confirm dialog and more themes; 11 D619, D620, D621, D624, D625 with a played game.
QA (device) results: docs/qa-evidence/hw-20270101-846/RESULTS.md (and hw-20270101-844, hw-20261231-843, -842). New: D650 first (Library panel: the game's name missing when its logo can't be loaded), D651 to D654. Left: 14 File select and Memory card without a save (free slots); 13 with played games (needs the museum branch's playfix hook), a game with several pictures, the four backgrounds in a home that doesn't blur them, folder icon, guide pick in full, ten games in more layouts, D634 at rest in Pocket camera; 1 the largest text; 3 a song's keys by touch, Open manual with a manual; 6 popclip.sh; 7 battery comparison (20 minutes, only if the owner allows it) and the dashboard's rest; 9 a confirm dialog and more themes; 11 D619, D620, D621, D624, D625 with a played game.
QA (device) results: docs/qa-evidence/hw-20270101-844/RESULTS.md (and hw-20261231-843, -842). New: D637, D638. Left: 13 with played games (the lists, 'started last', four picks instead of two), a game with several pictures (next, dots, strip), folder icon and guide pick in Bubble home, ten games in more layouts than Magazine, D634 at rest in Pocket camera (one reading of two kept drawing); 1 the lower screen at the largest text (the QA hook doesn't reach it), 3 a song's keys by touch / Open manual with a manual, 6 popclip.sh, 7 battery comparison and the dashboard's rest, 9 a confirm dialog and more themes, 11 D619, D620, D621, D624, D625 with a played game.
QA (device) results: docs/qa-evidence/hw-20261231-843/RESULTS.md (and hw-20261231-842). New: D632, D633. Left: 1 at the largest text, 3 a song's keys by touch / Open manual with a manual / art gallery's pictures / Terminal by pad, 6 popclip.sh, 7 battery comparison, 9 a confirm dialog and more themes, 11 D619, D620, D621, D624, D625 with a played game, 12 Options in Bubble home.
QA (device) results: docs/qa-evidence/hw-20261231-842/RESULTS.md. New: D627 to D631. Left: 2 both screens filmed together, 3 Cloud / Play / Sync saves / manual / Terminal / Card binder / TV room by pad, 6 manual, music player, popclip.sh, 8, 9 the other layouts, themes and x1.3, 11 D619, D620, D621, D624, D625.
**LEVEL 1 (QA app `com.shelf.launcher.qa` on a USB two-screen handheld - the AYN Thor). Nothing of 838 has run on hardware: every result so far is a cloud simulator render (Robolectric).** Build the QA app from the branch; restore every setting changed.
1. **Adaptive (default):** step through the layouts (Settings > Layouts); on each of the 47 the lower screen shows its companion in the layout's look, whole, nothing cut, at the normal and the largest text. Compare with the pairs in the preview pack.
2. **Sync:** move on the UPPER screen (D-pad, touch, L2 / R2): the lower screen's name, facts, lists and highlight follow in the same frame, nothing fades or slides (rule 14; `device/catswitch.sh` with the second screen in view).
3. **Each companion's keys by touch AND by controller (down past the last row enters the lower screen, B leaves):** remote (channel list, OK, arrows), case (Front / Back / Manual; Back scrolls by drag and by up / down while lit; Open manual with and without a manual on the device), drive (Options, Saves, real file size), deck (high scores = real play times), vault (real saves listed after the Save vault was opened once; Sync saves; Save vault; Cloud), pages (three pages; Contents), media (with a player running: previous / pause / next, the bar; with none: "Nothing is playing"), history, widgets (Continue starts the last game; clock changes with the minute), quests (with a RetroAchievements game), binder (badges load), console, system, gallery, index (jump to a letter), dice.
4. **Modes:** Universal dashboard -> the dashboard on every layout; Custom -> pick for the layout that is on (its own / Scene and facts / Dashboard / another companion), another layout keeps its own; back to Adaptive. The five two-screen layouts and Layout Studio are unchanged in all three.
5. **Parts:** Clock and battery, Music strip, Games beside it on / off - the companion makes room, nothing is squeezed off the screen.
6. **Popups from the lower screen:** Options, save sync, notifications, Settings, search, sort, the manual, the music player open on the upper screen and close back to the same companion; R26 `popclip.sh` for the ones 838 opens from a new place.
7. **Power / performance:** `dumpsys gfxinfo` while idle on a companion for one minute (no frames drawn while nothing changes), and while stepping through games; battery drain idle 10 min companion vs dashboard.
8. **Second-screen off / unplugged / single-screen device:** nothing of 838 shows or runs.
9. **(839, 841: ON BY DEFAULT now - this is what every user sees) Windows follow every layout:** Settings > Theme > Interface style > "Windows follow the home layout" ON; also with two or three other themes (a pale one included) on Voltcap row / Grid: the window keeps the THEME's grounds; on at least Terminal, Arcade cabinets, Bubble home, Card binder, Pocket camera, Blades, TV room and Voltcap row open Settings, a confirm dialog, an achievement, the Save vault: the layout's ground / writing / accent / frame / corner (Terminal: typewriter face), every word readable, no white-on-white line, nothing cut at x1.0 and x1.3 (R26 `popclip.sh` + `popclip.py`); switch OFF: all windows exactly as before. Restore the switch.
10. **(840) The seven new companions, touch and controller:** Coverflow details (fact sheet: meters), Storage boxes / Console stack / Library panel / Side menu (the list opens a category; the open one marked), Rental shop / Night menu (three charts; a row goes to the game), Record crate (Side A scrolls, Side B track list), Resume & discover / Hero tiles (Continue, Not played yet), Circuit board / Panel dashboard (battery and storage are REAL values of the device; Account, Cloud saves, Notifications, Music, Settings open), Arctic hub (trophy shelf, next to earn).
11. **(842, the review's fixes)** Record crate, Side A: scroll the notes down, go to the next game: its text starts at the top (D620). Side B and Arctic hub with a Steam game: no "null" (D621). Arctic hub with Wi-Fi as it is, a game with achievements never opened before: "Loading", then the next one to earn, never "Every achievement here is earned" while some are open (D622). Hold a direction for 2 s over 20 games on Record crate: logcat shows one achievements request, for the game you stop on (D619). Disc station with a folder or cue game: no Size line (D623). Pocket Quest: a tap on "One hour in" opens the details (D625). Live tiles: every word on the lower screen readable at arm's length (D626).
12. **(843, what the Thor found)** "Windows follow the home layout" on: Sort games and a game's Options in Terminal, Arcade, Bubble home, Card binder take the layout's window, everything in them reads (D627). Achievements in Bubble home and Card binder: rarity words and the empty part of the meter can be seen (D628). By pad on the lower screen: a lit row in Pocket Quest, Disc station, Bubble home, Side panels and Voltcap row reads whole (D629). No song playing: Player (Cinema) and Music (Circuit board) open the music library (D630). A game without a cover in Spotlight, Bubble home, Magazine, Cardboard box: its name reads (D631). Live tiles: white in the tiles 4.5 : 1 or better (D626).
17. **(848) - START HERE with the build after qa-847:** Voltcap row and Grid: covers stand under the letters, another letter brings its own, a press goes to that game and the row keeps its place. Arcade: covers in the high scores. Cinema with music and without: song on top, the game in pictures under it, the song's keys by touch and by pad. Magazine: a short story with lines under it, a long one scrolls. Console stack, Channel grid, TV room, Arctic hub, Timeline: covers under the list ("Not played yet"), a press goes to that game, by touch AND by pad. The remote's three new keys open what they say. Icon bar and Blades: every tile has two lines, nothing cut, x1.3 too. File select and Memory card without a save: larger slots. Dashboard, Achievements with the Volt look and Wi-Fi off: a trophy where a badge is missing (D655). Pocket Quest, a game with achievements, Achievements page: the first line whole (D656).
18. **(849):** QA app with the made-up play time off: Night, Rental shop, Arcade, Timeline, Resume, Hero tiles, Terminal, Green Core, Pocket Quest: no empty box on the lower screen, covers stand there; pad and touch reach them, a press goes to that game, nothing is cut. Cards with a game without achievements: its pictures.
19. **(850):** a game without pictures, description and achievements (made-up pictures off): "More on <console>" with covers in Game shelf, Hero, Cinema, Magazine, Terminal; going from one to the next by pad and touch the row stays still and the frame moves; the cartridge stands there once.
16. **(847) - with the build after qa-846:** a game whose logo can't be loaded, its window in Library panel: the name stands there, on the first page and in Options (D650). Windows in Voltcap row, Studio and four more: no hole under a short name (D651). File select: the story ends with a whole sentence (D652). Dashboard on the lower screen: Music with nothing playing has sign, line and key (D653); Art of a game without a picture stands on the console's colour (D654). Once more the one seen once: File select, after touches on the lower screen's edge, does Right still move?
15. **(846) - START HERE with qa-846:** Edit Home > + Add in Bubble home, Terminal, Pocket camera: "Done" whole, the D-pad reaches the last line and Done, B closes (D648). Side panels' lower screen by pad, "System status": both words of the lit row read, 4 : 1 or more (D649). Four of the backgrounds of D645 (Leaf shade, Summer festival, Cover tunnel, Hex lattice): the moving scene, no straight cuts; the theme that was set before goes back. File select: a yellow file, its window (D647).
14. **(845) - after step 13:** a game's window > Options in Voltcap row, Case stacks, Bubble home, Library panel, Disc station: a sign before every line, nothing cut, the D-pad as before. First page with a known game: the story in the free half ends with a whole sentence, the keys haven't moved. Coverflow details > More: the name stays (D638). Rental shop, Cardboard box, Record crate, Storage boxes, Disc station, Game shelf: open Settings, Sort games and a game's Achievements - the layout's own paper and colours, every word reads (D640); R1 there and in Terminal, Bubble home, Pocket camera: the panel in the same look, its first press and L1 / R1 as before (D641). File select and Memory card without a save: free slots on the lower screen. With the dashboard on the lower screen: Games with few consoles and Music with nothing playing are filled.
13. **(844, the lower screen goes on where the main one ends) :** both screens photographed together in at least Bubble home, Pocket Quest, Night menu, Pocket camera, Terminal, Rental shop, Cardboard box, TV room, Live tiles, Airy home, Voltcap row, Hero carousel, Magazine and Cinema: the lower ground is the main one's room or the light of the game's picture, every word on it readable at arm's length; the game's name, cover, clock, battery and "3 / 12" are NOT repeated (a row or a card you can go to may carry the name). Step through ten games: the pictures, story and next achievement follow, nothing flashes or slides, the pictures come at rest and not on every game passed (D635). Also: small covers in the lists, pictures on the keys, console logos in Consoles, Library and TV room, and under the commands of Terminal and Green Core the games started last: nothing cut, nothing empty, a press on a row goes to its game. Achievements on Terminal: 'Rare' on the lit row reads (D636).
   By touch AND by pad: the two category keys name the neighbours and go there; a tap on the picture shows the next one (dots); the strip beside a gallery; the four picks open four different games; Record crate's notes and track list side by side; Case: Inside / Back / Manual. A game without screenshots: its cartridge, disc or card. Idle one minute on Bubble home and Night menu: the lower scene draws no frames of its own (compare D18).
   Popups (D632, D634): Save sync, Cloud, No manual yet, Add to home, folder icon, guide pick in Bubble home, Card binder, Pocket camera, Terminal wear the layout's window and read; Add to home in Pocket camera with a long name opens at once. Pocket Quest, a game NEVER played: "One hour in" and "Seasoned" open the details, only "First steps" starts it (D625). Play on Side panels, Bubble home, Disc station reads (D633).
**Order inside 15 minutes:** 1 (as many layouts as the time allows, normal size first), 3, 4, 5, 6, 9, 10, 11, the one-minute idle check of 7, then 2 and 8. Step 7's battery comparison takes 20 minutes on its own: NOT TESTED unless the owner allows the time. A step not reached is NOT TESTED, never PASS.

### HW-59 Whole-UI review fixes (835, D607-D617, `claude/sleepy-darwin-fo12qy`) - OPEN
Level 1, QA app, any handheld (Flip 2 or Thor), x1.0, then x1.3. Not release blocking.
1. **A picture that can't be loaded (D607):** in the QA app pick two games with covers, rename their cover files away with the app closed (or pull the card they are on), open Voltcap row, Grid, Airy, Bubbles, Blades,
   Card binder, File select, Orbit deck, Memory card, Pocket ribbon, Pocket Quest, Pocket camera, Rental shop, TV room (Tile look): those games show the console's picture and their name, never an empty tile. Game shelf, Case stacks, Case flow and the TV room with console cases: write down what they show (D611: an empty case is the open question, not a FAIL). Put the files back, wait 5 minutes
   (or restart the QA app): the covers are back. Also: start the QA app right after a cold boot with the games on the SD card: no cover wrongly replaced by the console picture.
2. **Side menu (D608):** the capsule on (Layout options): the console and the time played stand on a line each under the game's name, readable; no menu entry is cut by them.
3. **Settings words (D609):** a slider reads "42 %"; Updates & downloads shows "Build N" with its install date (or without one, never "?").
4. **Looked odd in the cloud pictures, can't be judged there (3D cases don't draw in the simulator):** a game without a cover in the Console hub and Console stack game windows: its case stands in the seat (not an empty dark
   slot). Cinema at x1.3: "More info" whole. Achievement lists in the game windows of Game shelf, Coverflow details, Case stacks, Pocket ribbon: a long description slides or wraps when its row is lit (it ends at the panel's edge at rest).
5. **Settings header (D612):** text size Large / Larger on the smallest handheld there is: the description under the page's name is whole on Home, Game look, Theme, Screensaver, Categories, Overlay, Updates & downloads; the search field opens and types as before.
6. **Third pass (D610, D611, D613-D617):** "Favorite" everywhere (Settings, the game's options, the hints). TV room with a console's case look and a game without a cover: its name stands in the case's window, readable; a game with
   a cover is as before. Arctic hub: one clock (rail on: none in the status bar; rail off: the status bar's is back). Any game window's Achievements at x1.3: a closed row's description on up to two lines, the first row whole, Play
   in its place (popclip for Game shelf, Record crate, Pocket ribbon). **D618 (836):** on the smallest handheld at Larger text, Achievements in Side menu, Timeline, Memory card, Cardboard box, Airy home, Cube menu, Live tiles, Disc station, Layout Studio, Pocket classic: the first achievement is whole when the page opens (its description on one line there). Settings side menu: "Updates & downloads" on one line at x1.0. Circuit board at x1.0 and x1.3: every chip's label (U1 ... U12) readable between the chip and the line, none behind a chip. Record crate's window at x1.3: the track list ends on a whole row.

### HW-58 The third Flip 2 findings again (834, D601-D605, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, the Retroid Flip 2 (16:9), x1.0, then x1.3. Not release blocking.
1. **Text fields:** Settings search opened by touch, a word typed, B; again with the keyboard's tick: the field's box is lit, Down goes to the results. A profile's name opened by touch: the cursor stands behind it.
2. **Dashboard x1.3:** "Library", "Network", "On this device" whole, the right column's lines in one size.
3. **No cover:** Handheld ribbon, Cross menu, Pocket Quest with Ocarina of Time and achievements: no badge on the name. A folder "wonderswancolor": "WonderSwan Color" in the category, "WSC" on the badge.
4. **Case stacks, Right held 2 s, three runs, no recording** (7 % janky in one recorded run). Then what HW-55 to HW-49 left (docs/qa-evidence/hw-20261225-833/RESULTS.md, NOT TESTED).

### HW-57 The second Flip 2 findings again (833, D597-D600, `claude/beautiful-edison-au83l0`) - RUN 25 Dec 2026 (qa-833-328546c): D597 to D600 PASS, 0 crashes; a field opened by touch: D601 -> HW-58. docs/qa-evidence/hw-20261225-833/RESULTS.md
Level 1, QA app, the Retroid Flip 2 (16:9), x1.0, then x1.3.
1. **Text fields (D597, release blocking):** touch "Search settings", type a word, close it; the same with the pad (A). Then one field each in RetroAchievements, Steam and ScreenScraper sign-in, apps search (L1), a new
   collection's name, a profile's name: opens, takes letters, B folds it; type nothing real, save nothing. 0 crashes.
2. **R1 panel (D598):** Classic, Tiles, Spotlight: R1 opens it with the first tile lit; the first D-pad press moves; R1 / L1 turn the page. After touching the screen first: the same.
3. **Settings search (D599):** opened with a search text by the hook: the first result lit, Down the next, A opens it. After a search typed by hand: Down goes to the results.
4. **Artwork library x1.3 (D600):** SNES and WonderSwan Color chosen: whole words in the header. Dashboard x1.3: "PWR" on one line.

### HW-56 The Flip 2 findings again (832, D593-D596, `claude/beautiful-edison-au83l0`) - RUN 25 Dec 2026 (qa-832-292226b): D594, D595, D596 PASS; D593 fixed but D598; search FAIL (D597, D599) -> HW-57. docs/qa-evidence/hw-20261225-832/RESULTS.md
Level 1, QA app, the Retroid Flip 2 (16:9), x1.0, then x1.3; the QA app there has the pinned key now, so the new build installs over it.
1. R1 panel on Classic, Tiles, Spotlight: open with R1, R1 at once -> Device, L1 -> Quick; the first D-pad press moves from the first tile. The same after opening it by touch. R1 held down: it opens, the page stays.
2. Arctic, ten games of different consoles, with and without details: the row under the facts stays at one height; a game without a cover: story and console apart. The rail's clock changes with the status bar's.
3. Artwork library without covers (ActRaiser, Crazy Taxi, Daxter, Donkey Konga): the name reads clearly, the console faint behind it.
4. Settings, search "Alignment", D-pad right / down: on a result, A opens it. Then what HW-55 left: Alignment page, held R1 tiles, late cover in the Case flow and Tiles windows.

### HW-55 Achievements, Steam, R1 tiles (831, D584-D592, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, the Retroid Flip 2 first (16:9), then a 4:3 handheld; x1.0 and x1.3. QA app needs its own RetroAchievements / Steam sign-in (owner) or the QA hooks.
1. Steam game: the window's Achievements page, Y on the home, Trophies: names, badge pictures, percent; Full list in the four views; Wi-Fi off: the saved list stays and says why.
2. New unlock (`voltcap_test_ach` / one really earned): opening a layout's Achievements page plays it once over the window; B / A / a tap skip it and the page stays,
   the D-pad's place is kept; not again the next time. Settings > Achievements > Unlock animations: each of the three looks plays smoothly (frame times), sound on the lift and the landing.
3. R1: every tile on both pages pressed once and held once on Classic, Tiles, Spotlight; held Corners / Battery watcher / Game header (Classic) / Cross menu's logos open their setting.
4. Settings > Home > Name & logo > Alignment: left / centre / right moves the Voltcap row's name and the category row, preview the same; As designed puts it back.
5. Case flow and Tiles windows on a game whose cover isn't loaded yet: Play stays put when it comes in.
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** PARTIAL. Unlock moment PASS (three looks, B skips, no replay); achievements list and window page PASS with RetroAchievements stand-ins; R1 tiles: 4 presses OK, FAIL D593 (R1 does not flip the page until a D-pad press). Steam, alignment page, held tiles, late cover NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-54 Nothing jumps from game to game (830, D583, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, one 4:3 and one 16:9 handheld, x1.0 and x1.3, a category with short and long names, some never played, some with achievements.
Walk ten games on Bar, Library, Artwork library, Terminal, Storage grid, Green core, Disc station, Arcade, Arctic, Cinema, Resume: the buttons, the facts and the
cover's frame stay where they are; stop on a game whose details aren't loaded yet: nothing moves when they come in.
Game window: open one whose details were never loaded (Wi-Fi on, a source connected) on Classic, Case stacks, Cube, Storage grid, Magazine: Play does not move when the
facts and the story appear; More / Less, scrolling the story and the Details page work as before.
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** FAIL on Arctic (D594, rows move 32 px); the other ten homes held still over 3 stops at x1.0 (Terminal, Green core by eye). Ten-game walks, x1.3, game windows NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-53 No empty pictures, sharp covers (829, D578-D581, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, one 4:3 and one 16:9 handheld, x1.0 and x1.3, a category with several games WITHOUT a cover (none scraped) and one with covers.
Every layout once: the console's picture or logo is there, the name whole and never on top of it; the background behind a coverless game shows the console on
Classic, Side menu, Tiles, Hub, Bar, Spotlight. Year recap, second screen. With covers: big pictures sharp, small ones not jagged, no blink when the sharp copy comes in.
Speed: walk 30 games quickly on Library, Hero tiles, Bubbles and Bar before / after (frame times, memory on the RP Classic): PNG covers are read whole now.
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** PARTIAL, no covers only: FAIL on Artwork library (D595, name over the console). Covers, year recap, second screen, speed NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-52 Small layout fixes (828, D567-D577, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, one 4:3 and one 16:9 handheld, x1.0 and x1.3. Arctic: rail whole, clock on one line, Settings always there and opens by touch and by pad,
every console still reachable. Rental shop with 1, 3 and 12 games: cases in the middle, no slide on L2 / R2, last game whole. Live tiles: walk every category.
Custom with {time} in the text: one clock. Circuit with discs: glow, no brown box. Console logos in Arctic's rail, Art library's header, Side menu (emblem = Console logo).
Panels and Record crate at x1.3: console and play time whole, the crate's card clear of the clock.
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** PARTIAL: Arctic's rail whole at x1.0, its clock late (D596). The rest NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-51 Settings after the tidy (827, D564-D566, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, one 4:3 and one 16:9 handheld, x1.0 and x1.3. Controller only: Achievements (every page, both "Elsewhere" rows land on the setting), Controls > Phone
remote, Library, Device > Home app, Overlay > In-game Quick menu. Search "Steam achievements", "Home app", "Cover light", "Quick menu": each lands on the setting.
Hold R1 tiles as before. Nothing the tester had set has changed.
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** PARTIAL: the four searches find their setting; landing on it NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-50 Movement in every home layout (826, D558-D563, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app. Per layout: one step, back, five quick steps, hold for 2 s. No hop at the end of a glide, no step back and forth, no blink of the cards.
First: Game shelf, Cross, Coverflow, Cube hub, Orbit deck, Case stacks, File select, Bubbles, Rental shop, Cinema, Arctic; frame times before / after on Cross and Coverflow.
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** PARTIAL: 11 homes walked (step, back, five quick) with the right end game and 0.4-3.9 % janky frames; motion not judged frame by frame, hold NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-49 R1 panel, Device page (825, D514, `claude/beautiful-edison-au83l0`) - OPEN
Level 1, QA app, RP Classic first, x1.0 and x1.3. Every caption whole and still; press AutoTDP in a game without its own profile: the toast shows both
lines whole. Then: open the panel and touch a tile at once (0.2 / 0.5 / 1 s after R1) - was the first touch taken?
- **25 Dec 2026, Flip 2, qa-831-319ffb7, LEVEL 1:** PARTIAL: visible captions whole (Quick x1.0 / x1.3, Device x1.0). AutoTDP toast and first touch NOT TESTED. docs/qa-evidence/hw-20261225-831/RESULTS.md

### HW-48 A category with 2, 3 and 5 games, Endless on (824, D557, `claude/beautiful-edison-au83l0`) - RUN 29 Dec 2026 (qa-884, qa-886, qa-887-35eedac): PASS in all homes of the list but Panels with 2 games (D882) and Cinema (no Endless there, D883); swipe PASS in Voltcap row and Tiles, Bar has no swipe
29 Dec 2026 (qa-888-3943cde, docs/qa-evidence/hw-20261229-888/RESULTS.md): Panels, Pocket Quest and Artwork library with 2 games PASS (D882 verified). Swipe with 2 games: PASS in Hero, Card binder, Night menu, FAIL in the Voltcap row (D887).
29 Dec 2026 (qa-887-35eedac, docs/qa-evidence/hw-20261229-887/RESULTS.md): Airy, Cards, Custom, Bar PASS with 2, 3 and 5; Panels PASS with 3 and 5, FAIL with 2 (D882); Cross with 2 PASS now (D875 verified); Cinema stops at the ends with Endless on (D883).
29 Dec 2026 (qa-886-4ed8bb3, docs/qa-evidence/hw-20261229-886/RESULTS.md): PASS in Hero (Up / Down), the carousel look and Night with 2, 3 and 5 games; Cross PASS with 3 and 5, FAIL with 2 (D875). Still to do: Airy, Cards, Panels, Custom, Cinema, Bar, swipe.
29 Dec 2026 (qa-884-c6b0cf3, docs/qa-evidence/hw-20261229-884/RESULTS.md): PASS in Voltcap row and Tiles with 2, 3 and 5 games. Hero NOT TESTED (Left / Right turns its info pages, the games go up and down: use Up / Down). Still to do: Hero, the carousel look, Airy, Night, Cards, Cross, Panels, Custom, Cinema, Bar, swipe.
29 Dec 2026 (qa-883-a5bc0e7, docs/qa-evidence/hw-20261229-883/RESULTS.md): tried in Voltcap row with 2 and 3 games, NOT TESTED (the page "Who's playing?" lay over the home).
Level 1, QA app. Press right 6 times, then left 6 times, slowly and held: the games slide one way, none jumps to the other side, no game missing at rest.
Voltcap row, Tiles, Hero, the carousel look, Airy, Night, Cards, Cross, Panels, Custom, Cinema, Bar. Swipe too. (In v0.7.2's second build, not in the first draft of 7e1b0abc.)

### HW-47 Voltcap row and game looks at 640 x 480 dp (821, `claude/beautiful-edison-au83l0`) - OPEN
- Device(s): RP Nova (4:3) first, then one 16:9 handheld. Level 1, QA app only; layout and look restored afterwards.
- Why not emulator: real cover / box scans / spines, real display scale; the emulator tour passed on the build before these fixes.
- Tests: (1) Voltcap row, "first game wide" on, sizes S / M / L: walk 1 -> 6 -> 1; games reach the right edge on every step. (2) Looks Spine, Box art, Cartridge,
  Disc, Wide, Hero, Screenshot on Dashboard, Side menu, Grid, Case stacks, Cube, Library, Hero: selected game whole, badge on the piece, cases on the floor, frame
  round the spine. (3) Cinema and Arctic on a game with only a cover: nothing under the clock. (4) L2 / R2: the row and badges don't jump (R24).
  (5) 822: game windows of a Super Nintendo game at font 1.3 / display 1.15 in File select, Bubbles, Pocket ribbon, Terminal, Dashboard, Side menu (popclip gate).

### HW-46 BIOS Manager (820, `claude/beautiful-edison-au83l0`) - OPEN
- Device(s): the handheld that holds the owner's BIOS files, then a second one for the import. Level 1, QA app only, all-files access given to it.
- Why not emulator: the owner's own BIOS files, real emulators, real storage permissions and file picker.
- Before: note names, sizes, dates and checksums of the owner's BIOS folders and RetroArch/system (read only). Never copy a BIOS file off the device.
- Tests: (1) Settings > Emulators > BIOS Manager: time to the list; each console's state against what is really there. (2) Set up: `Voltcap/BIOS`
  holds only what is needed; the "before" list is unchanged; RetroArch/system gained only missing files (remove those afterwards). Again: "in
  place already". (3) Export, then import on the second handheld, set up there. (4) DuckStation / NetherSX2 take the prepared folder; a game
  boots. (5) Delete: only on a dummy copy made for
  this test, never on a file of the owner's. (6) D-pad through every chip and row at x1.0 / x1.3, touch, B leaves; popclip on the page. Note where each emulator's setting really is.

### HW-45 App icons and keys in the game windows, collisions at 640 x 480 dp (819, `claude/beautiful-edison-au83l0`) - OPEN
- Device(s): RP Nova (1280x960 @ 320 dpi) first, one wide handheld (KONKR) for no change. Level 1, QA app only.
- Why not emulator: the Nova's real panel, real app icons, the controller.
- Tests: (1) open the window of an app without art (DroidDeck) and of a game without art on every layout: the app's own icon / the console's
  plate, no "A / Android" plate, no empty frame; also the Hero and TV homes. (2) pop529 + popclip x1.0 / x1.3 on every layout (R26): keys are
  Play, Details, Achievements, More; Inspect opens from More; D-pad and touch; B closes More first; back from Achievements the D-pad is on its
  key. (3) Only with a build that has the service address: Accounts > ScreenScraper asks for username and password, IGDB offers "Turn on".

### HW-44 Steam achievements for DroidDeck games, Steam CD label, RP Nova layouts (818, `claude/beautiful-edison-au83l0`) - OPEN
- Device(s): RP Nova (d3641c41, 1280x960 @ 320 dpi) first; DroidDeck installed, 2+ Steam games pinned from it. Level 1, QA app only.
- Why not emulator: DroidDeck is closed source (its shortcut id format is unverified), Steam needs the owner's own account, the Nova's real panel.
- Tests: (1) with the owner present to connect Steam in the QA app: a DroidDeck shortcut game and a `.droiddeck` file game -> Achievements shows
  the list; note each game's `shortcut:com.droiddeck.launcher/<id>` form (id only). A game with an unusual name: type its AppID, then "Find it
  automatically". A wrong key: the window says the key was refused. (2) Discs look: "STEAM" reads on the CD on the home, in the game window and
  in Inspect. (3) pop529 + popclip + screenshots x1.0 / x1.3 on LIBRARY LIVE MAGAZINE TWIN_DESK TWIN_ICONS CINEMA BLADES CAMERA FILESELECT
  STORAGE ARCTIC TIMELINE TV POCKET_CLASSIC; D-pad / touch / category change as before; also one wide handheld (KONKR) for no change there.

### HW-43 D511 real-clock round trip (817c, `claude/release-0.7.1` 540f16f8) - DONE 3 Dec (local session, RP Classic root test build: Stock -> Eco -> Stock, msm back to no cap, no cpu:0 write; evidence `claude/autotdp-071` 5f4d0e6d hw-20261203-hw40/fifth-session-d511-d512-hw39.txt)
Needs either a root-enabled RP Classic test build containing 540f16f8's Tuner change (cherry-pick onto `claude/autotdp-hwtest`) or the
owner-approved production 0.7.1 install (LEVEL 3). Steps: Stock -> Eco -> Stock (Restore stock); after each, read
`/sys/module/msm_performance/parameters/cpu_max_freq` and the policy max freqs: after Restore stock it must never read `cpu:0`, and the
CPUs must reach their cluster top speed (not 499 / 691 MHz). PASS only on real clocks. Unit test: VendorCapRestore817Test.

### HW-41 790 Status Bar 2.0 preview: placement, measured lane, x1.0 / x1.3 (branch claude/statusbar-2) - AUTOMATED PASS 3 Dec (815 / 815b / 815c); physical-controller items open
- **Result 3 Dec (KONKR + RP Classic, qa-815-8abbcbc / qa-815b-6650000 / qa-815c-fb5b600, LEVEL 1, HOOKS + INJECTED; docs/qa-evidence/hw-20261203-815b/README.md):**
  D485, D486 (KONKR), D456, D491, D498 (RP Classic) and D496 (aligncheck, both; Channel DELIBERATE by the owner) **verified**; Status Bar 2.0
  statuscheck PASS on both. **D501** (815b strip regression: a growing selected tab held the glide) found on the RP, fixed in fb5b600 and
  verified (back to the 814 baseline). NOT TESTED: Thor / second screen, physical controller, all2 on 6650000 / fb5b600.
- **R0d re-run 3 Dec (qa-812-529913e + 814 fb4376f, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261203-529913e/README.md):** stills /
  statuscheck PASS on every suite, both devices; pop13 6 / 6 PASS (RP Classic); D459 / D464 / D465 / D467 / D477 / D452 / D455 / D252 / HW-32 /
  D473 / D487 / D488 / D489 PASS; **D485 FAIL**, D486 still a defect, **D456 Arcade drops the % on the reveal** (Bar keeps it), **D498 new**
  (Pocket Quest x1.3 selected chip cut); clashcheck / homecut flags only D490 / D491 (app, open) / D492 (grader). 814 Classic alignment
  (D495) verified: 0.0 dp on both devices at x1.0 / x1.3 / crowded. Thor and physical controller NOT TESTED.
- **R0c re-run 2 Dec (qa-810-14897f7, APK 23125c6d = ledger, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261202-14897f7/README.md; galleries on branch claude/qa-gallery-14897f7):** statuscheck PASS on every suite, both devices; homecut PASS except RP Classic core Bar 'The Leger' (D445 open); popup gate x1.3 batches 1-6 PASS (RP Classic); badges NOT TESTED (no two-badge tile). **Fixed on hardware:** D457, D458, D460, D461, D463, D468, D470, D471, D472, D475 (INJECTED D-pad + adb swipes), D448, D453, D454, D462 '+N' gone. **Still failing:** D459 (Cover details chip over the title), D467 -> new regression D477 (Resume name twice), D473 Memory card, D452, D455, D456 reveal (the % still drops before the points), partly D464 / D465 / D466 / D469. **New:** D476-D489 (D488 Library wrap ~720 ms with no tab selected, recorded; D489 Live strip hides the selected tab after a long name, RP Classic). Physical controller NOT TESTED (everything INJECTED / HOOKS); Thor / Flip 2 / Odin NOT TESTED.
- **R0b re-run 2 Dec (qa-808-8baf13a, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261202-8baf13a/README.md):** stills PASS; statuscheck only D410 / D411 (KONKR extra PASS, RP Classic core2 + extra PASS); KONKR homecut PASS on every suite (**D445 fixed there**); RP Classic core homecut 21 / 23 - a new D445 instance (Bar, unfocused 'WWE SmackDown' 101 of 202 px). **Owner checks automated:** reveal (fake controller hook) PASS x4 on the KONKR; **hotkey** Select + B -> Show the whole status bar PASS on the RP Classic (446 -> 628 px for ~4 s, nothing else opened); **settings card** PASS on the KONKR (D-pad only; UX D454 / D455). Gallery of all 53 layouts in the evidence `gallery/`. Open: owner design approval of D410 / D411; a physical controller plug (optional); Thor R3 NOT TESTED.
- **R0 re-run 2 Dec (qa-806-8e8b677, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-8e8b677/README.md):** 2.0 as THE status bar: prefs806 PASS both; stills PASS; statuscheck only the known D410 / D411 (KONKR all 53, RP Classic core / core2 / extra - core2 + extra PASS); homecut FAIL D445 (KONKR: focused no-art plates on Bar / Hero tiles / Channel), D446 (RP Classic Green core header); Channel's own-bar placement statuscheck PASS both, homecut PASS on the RP Classic. Thor NOT TESTED (not connected).
- **Short re-runs 1 Dec (801 / 802 / 803, KONKR + RP Classic, LEVEL 1):** statuscheck PASS on `recheck` on every build; D408 Green core GAMES x1.3 **fixed on hardware** (qa-803-b586656: header, panel, a longer category) - docs/qa-evidence/hw-20261201-b586656/README.md. Owner controller parts still open (OWNER_CHECKS.md).
- **Owner review 1 Dec (of the re-run 2 files) + 801:** off_x10 'looks as today' **visual PASS on both** (owner), with baseline equivalence 50 / 52 stills identical to fdc18e5 (docs/qa-evidence/hw-20261201-ca32d9a/check6_baseline_equivalence.md; Green core differs only by its page). Controller reveal, hotkey and settings card still owner-only - prepared in docs/qa-evidence/hw-20261201-ca32d9a/OWNER_CHECKS.md (`tools/qa/tools/ownerprep.sh`).
- **Re-run 2, 1 Dec (qa-798-ca32d9a, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-ca32d9a/README.md):** statuscheck KONKR core 94/96, core2 84/87, extra PASS, all1 207/210, all2 217/219; RP Classic core 94/96, core2 84/87, extra PASS. **D438 fixed** (Bubbles x13c not called cut). **D408: the GAMES page is captured now - x1.0 PASS (header clear of the cluster, DETAILS whole); x1.3 panel / header still cut on both** (homecut misses it, D442). Remaining: Library (D410), Night avatar, unchanged. Glide (Bar, RP Classic) 93 frames / 10.75 % (D440c). Owner parts still NOT TESTED.
- **Re-run 1 Dec (qa-796-fdc18e5, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-fdc18e5/README.md):** statuscheck KONKR core 177/183, extra 45/45, all1 206/210, all2 216/220; RP Classic core 176/181, extra 45/45. **D409 fixed** (Bubbles crowded cluster drawn 0.87x, whole - statuscheck's 'cut' is a grader false FAIL, D438). **D408 NOT TESTED** (Green core opened on MENU, not GAMES). D410 Library / Night avatar unchanged. Glide on the RP Classic 93 frames / 10.75 % janky - not like-for-like (D440). Owner parts still NOT TESTED.
- **Result 1 Dec (S1 KONKR + S2 RP Classic, QA build qa-794-93473b9, LEVEL 1, evidence docs/qa-evidence/hw-20261201-93473b9/):** KONKR all 53 layouts x off/on x1.0/x1.3/crowded captured (runs s1konkr core, s1konkr53a/b, s1konkr_extra2 - valid); RP Classic core 22 + gallery layouts (s2rpc, s2rpc_extra2). statuscheck FAIL: D408 Green core GAMES header under the 2.0 cluster (RP Classic), D409 Bubbles crowded x1.3 cluster off the screen edge (KONKR), D410 Library (suspect), D411 Night watermark (suspect). Glide pacing RP Classic (Bar, valid re-run): 1.69 % janky, 90th 29 ms. **Touch (s1konkr_touch41): PASS** - Classic + Bar, today's bar vs 2.0, the bell opens the notification panel and the picture opens Profile; sync chip NOT TESTED. Owner parts NOT TESTED (owner away): controller reveal, hotkey, settings card, off_x10 'looks as today' glance. Flip 2 / Odin / Thor: NOT TESTED (not in this session).
- (Numbered after HW-38..40 on claude/autotdp-audit, so the queues don't collide when the branches meet.)
- Device(s): KONKR x1.0 + x1.3, RP Classic, Flip 2, Odin, Thor and dual screen. Whatever is USB-connected; the rest NOT TESTED. LEVEL 1, QA app only.
- Build: the CI QA APK of the claude/statusbar-2 head named in the packet.
- Setup: in the QA app, Appearance > Status bar > "Status bar 2.0 (preview)" ON, and Follow layout.
- Layouts (791: every layout has a 2.0 design): all 53 on KONKR x1.0 + x1.3; on the other devices at least Classic, Hero,
  Cinema, Arcade, Case flow, Night, Bar, Cube, Cardboard box, Storage boxes, Memory card, Library, Circuit, File select, Terminal,
  Channel, Pocket Quest. Thor: dual screen with a 2.0 layout on top (the second screen's own header unchanged).
- 791 additions to check:
  - Settings card "Status bar 2.0 on <layout>": per-layout placement chips, reveal time, live preview buttons. D-pad reaches
    every chip, focus starts on the first, B leaves; the override takes effect on the home and survives a restart.
  - Hotkey "Show the whole status bar" bound to a Select combo in the QA app reveals the cluster on a contextual layout. No other
    hotkey or button changes.
  - Notification arrives / controller connects / battery % changes: no jump (240 ms glide), no flicker. Frame pacing on the
    RP Classic (weakest).
  - Channel: battery level before the clock, a count on the bell. Pocket layouts: a pixel envelope + count.
- Per layout:
  - screenshot + `popclip.sh` QaClip dump;
  - check no status piece lies over the layout's words, and nothing is cut at the screen edge or in a gesture area;
  - check the header shares the status line where designed (Bar, Storage, Memory card);
  - check the soft shade keeps the clock readable over the real art.
- Then:
  - connect a controller: the contextual layouts (Arcade, Case flow, Night, Bar) show the whole cluster for about 4 s, then the essentials again;
  - touch: the bell / avatar / sync chip still open what they open;
  - D-pad: nothing about focus changed (the bar has no focus stops).
- Dual screen: the second screen's own header is unchanged.
- Restore: preview OFF, the QA app's own status mode as found.
- Evidence label: QA. Cloud renders (docs/qa-evidence and the gallery) are NOT hardware evidence.

### HW-35 777b / 778 Night and Bar unusual names, walk identity (branch claude/beautiful-edison-au83l0) - IN PROGRESS (stills 1 Dec)
- **Short re-runs 1 Dec (801 / 802 / 803, KONKR + RP Classic, LEVEL 1):** **Hero x1.3 PASS on both (D436 fixed on hardware)**; Twin icons names PASS on the KONKR from 802 (D418).
- **Re-run 2, 1 Dec (qa-798-ca32d9a, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-ca32d9a/README.md):** homecut: **Bar x1.3 PASS on the RP Classic (D414 fixed)** and the KONKR; Night PASS. **Hero x1.3 still FAIL on both (D436)**; Terminal x1.3 PASS (D437 fixed).
- **Re-run 1 Dec (qa-796-fdc18e5, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-fdc18e5/README.md):** homecut: Night PASS both; **Bar x1.3 still FAIL on the RP Classic** ('Mario / Kart' cut, D414), PASS on the KONKR. New: Hero x1.3 words broken (D436), Terminal x1.3 RP Classic row cut (D437).
- **Result 1 Dec (KONKR + RP Classic, qa-794-93473b9):** Night / Bar stills in the core + all runs (docs/qa-evidence/hw-20261201-93473b9/contact/). homecut: Night / Bar PASS on the KONKR; **Bar x1.3 FAIL on the RP Classic (D414)**. Night x1.3 SNES tag, Pocket Quest strip, D407 wrap clip (60 fps) NOT TESTED (not in sb2run).
- Device(s): KONKR (BW0306N230000845) x1.0 + x1.3; RP Classic (MC94516AQF091001112) if connected. LEVEL 1, QA app only.
- Build: the CI QA APK of the 778 commit or later (consolidated packet with HW-30..HW-33).
- Tests (~5 min): Night and Bar homes with the QA fixture's long / odd names (and a console with a long name, e.g. SNES): no
  name broken inside a word; Night's "Never played" pill whole at x1.3; Night's unfocused rows still (watch 10 s) with a soft end
  fade, the focused row slides to show its whole name; Bar's small tile labels whole words (still), its big name whole. Coverless
  cards on any layout (name plate): words whole. Restore scale. Evidence: docs/qa-evidence/hw-<date>-<sha7>/.
- Also (779, the CI QA APK of the 779 commit or later): Night x1.3 on an SNES game - the console tag reads "SNES" (whole, still),
  never a sliding slice of "SUPER NINTENDO ENTERTAINMENT SYSTEM"; x1.0 - the full name if it fits, else SNES. Pocket Quest: a game
  whose screenshots are missing / broken shows no empty frames (strip and wide column); real shots keep their shape (GBA 3:2,
  SNES 8:7, PS1 4:3). D407: on Stacks and Cardboard box (100 games, wrap 0 <-> 99) a press answers at once - the screen moves on
  the next frame; record a 60 fps clip of 5 wraps (the cloud measured 192-320 ms until the highlight lands on the new game - the
  page slide - and no input lag; the handheld's frame pacing decides whether that feels slow).

### HW-33 775a-b D405 still captions, D404 screenshot strip (branch claude/beautiful-edison-au83l0) - IN PROGRESS (stills 1 Dec)
- **Result 1 Dec (qa-794-93473b9):** Pocket Quest / Voltcap row stills captured on both devices (contact sheets docs/qa-evidence/hw-20261201-93473b9/contact/), homecut PASS on Pocket; the 10 s 'captions never move' watch and the Pixel-UI font check NOT TESTED (owner away).

### HW-34 776 Smart Artwork Fallback (branch claude/smart-art-fallback, NOT in PR #24) - AUTOMATED PASS on KONKR + RP Classic 3 Dec; owner gallery approval pending
- **Consolidated smoke 3 Dec (QA build 71b94e4 = Smart Artwork + 815c, RP Classic, HOOKS):** clashcheck PASS on 12 Automatic dumps, D500 holds, real icons sharp, production unchanged; gallery `docs/qa-evidence/hw-20261203-71b94e4/gallery/`. D503 (Hero tiles title missing in one shot, both modes) suspect.
- **Result 3 Dec (RP Classic, qa-816art-7e13c9d then qa-816art-f8a54d2, LEVEL 1, HOOKS + INJECTED keys, docs/qa-evidence/hw-20261203-7e13c9d/README.md):**
  D497 verified on the RP (wide covers that fill their slot unchanged); the 816 square-tile band shows landscape covers whole over the soft copy
  (Hero tiles / Hub / Resume / Spot / Twin showcase - owner gallery approval pending); real app icons sharp; **D500 found and fixed** (black
  cover-only Tiles when a cover fails to load; f8a54d2 shows the console plate); performance 7 layouts x 80 injected presses: Automatic within noise
  of As designed (janky 1-14 % in both), PSS flat within the Automatic pass, no growth trend. clashcheck PASS on every run.
  NOT TESTED: second screen, physical controller, RP x1.3. As designed stays the default until the owner approves.
- **Result 3 Dec (KONKR, qa-812art-fd70684 then qa-815art-5c74711, LEVEL 1, HOOKS, docs/qa-evidence/hw-20261203-fd70684/README.md):** 19 layouts
  x 4 games, As designed vs Automatic, covers / real / wide fixtures, x1.0 + covers x1.3. Automatic changes only art-less / cover-only tiles;
  clashcheck PASS (only D490 at x1.3). **D497 found and fixed** (5c74711: a cover that already fills a wide slot fills it - Arctic / Cinema now
  unchanged). Owner decision: landscape covers in small square tiles (Resume, Hub, Hero tiles, Spot, Twin showcase) shown whole vs cropped.
  NOT TESTED: RP Classic, rapid selection / memory, second screen. As designed stays the default until the owner approves the galleries.
- Device(s): Thor (3140972f) and KONKR (BW0306N230000845) if connected. LEVEL 1, QA app only (its own fixture library).
- Build: the CI QA APK of 4c326ad (779; run 46366082227, voltcap-qa-4c326ad.apk, SHA-256 eb808d133f5f3415..., signer 4d133dde) -
  a separate packet (this branch is not in PR #24). 779 adds: the cover stands framed above the card's Play / star / more row; narrow
  Channel tiles fill with the cover's middle; console-coloured missing-art plates; small app icons not enlarged past 1.5x.
- Tests (~6 min): first, with the default (As designed) - nothing looks different from the 775 build. Then Settings › Home › Game
  look › Missing wide artwork › Automatic: Voltcap row (Cover look, Wide) - a cover-only game's focused card shows the whole cover
  on the right, an app without art its icon card, a game without art the hue plate with its console logo; Channel / Live tiles /
  Grid wide tiles / the second screen with the same games; browsing stays smooth (vqa.sh onepress on the row). Crop to fill: the
  cover cropped. Also (779): at x1.0 and x1.3 - the title on a missing-art plate reads clearly, the focus ring shows round a
  presented cover's card, a 48 px app icon looks sharp (not blurred). Restore As designed.

### HW-33 775a-b D405 still captions, D404 screenshot strip (branch claude/beautiful-edison-au83l0) - OPEN
- Device(s): KONKR (BW0306N230000845) x1.0 + x1.3; RP Classic (MC94516AQF091001112) if connected. LEVEL 1, QA app only.
- Build: the CI QA APK of the 775 commit or later (consolidated packet with HW-30 / HW-31 / HW-32).
- Tests (~4 min): Pocket Quest home with a game that has screenshots (QA fixture): at KONKR x1.0 / x1.3 and RP Classic the
  screenshots show as a strip above Play Game (beside it on a wide panel), Play Game whole on one line, nothing jumps between
  games (strip comes and goes with each game's info). Voltcap row, global Pixel UI style at x1.3, no-art cards with long words:
  unfocused captions never move (watch 10 s), condensed letters stay readable, a faded end where it doesn't fit; the focused name
  line shows the whole name. Restore the font and scale. Evidence: docs/qa-evidence/hw-<date>-<sha7>/.

### HW-32 774a-d alignment setting, D404 / D405 (branch claude/beautiful-edison-au83l0) - DONE 2 Dec (automated on the KONKR; D452 / D453 found)
- **Result 2 Dec (qa-808-8baf13a, KONKR, LEVEL 1, docs/qa-evidence/hw-20261202-8baf13a/README.md):** automated with the D-pad - every Alignment choice, the preview follows; Only this layout on Classic, Tile home stays As designed; restart keeps them; cleaned up: **PASS**. Findings: D452 (Classic's home keeps names at the start - first game wide - while the preview shows Right), D453 (no Alignment in Settings search). Pocket Quest / Pixel font items NOT TESTED.
- **Result 1 Dec:** NOT TESTED - the alignment walk is an owner D-pad check; owner away. Queued for the next session with the owner.
- Device(s): KONKR (BW0306N230000845) x1.0 + x1.3; RP Classic (MC94516AQF091001112) if connected. LEVEL 1, QA app only.
- Build: the CI QA APK of the 774 commit or later (consolidated packet with HW-30 / HW-31).
- Tests (~6 min): Settings › Home › Name & logo › Alignment - every choice with the D-pad (A cycles, the live preview follows);
  back on the Voltcap row: names Left / Centre / Right and the category row Like the names / its own; "Save changes for: Only this
  layout" keeps a choice on Classic while Tile home stays As designed; restart the QA app - the choices stay; As designed looks as
  before (compare with HW-30 screenshots). Carousel on: the name stays left (by design). Pocket Quest home x1.0: "Play Game" whole
  (screenshots column hidden at KONKR x1.0). Global Pixel UI style (Look › Font › 32-bit everywhere) on the Voltcap row with no-art
  cards: no name broken inside a word ("Banjo- / Kazooie"); restore the font afterwards. Evidence: docs/qa-evidence/hw-<date>-<sha7>/.

### HW-31 772a Fill mode: the selection goes on through every game (Dashboard, Side menu) - IN PROGRESS (automated PASS 1 Dec)
- **2 Dec (808 session, docs/qa-evidence/hw-20261202-8baf13a/README.md):** Claude reviewed the RP Classic Dashboard Fill-on video (806): **PASS** - anchored highlight, games slide, no jump back. Suspect D451 (some no-art tiles without a name for 3+ s).
- **R0 re-run 2 Dec (qa-806-8e8b677, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-8e8b677/README.md):** **6/6 PASS on both** (32 / 34 games).
- **Owner review 1 Dec (of the re-run 2 files) + 801:** owner watched KONKR Classic / Dashboard / Side menu and RP Classic Classic / Side menu Fill-on videos: **PASS** (anchored selection, games scroll). RP Classic Dashboard not in the set sent - its focuscheck PASS stands; in docs/qa-evidence/hw-20261201-ca32d9a/OWNER_CHECKS.md.
- **Re-run 2, 1 Dec (qa-798-ca32d9a, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-ca32d9a/README.md):** **6/6 PASS on both** (s1konkr3 32 games, s2rpc3 34 games). Owner video watch NOT TESTED.
- **Re-run 1 Dec (qa-796-fdc18e5, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-fdc18e5/README.md):** **6/6 PASS on both** in one run each (s1konkr2_fill 32 games, s2rpc2_fill 34 games; D425 picker handling works with the D435 qafresh fix). Owner video watch NOT TESTED.
- **Result 1 Dec (qa-794-93473b9):** fill31 Dashboard / Side menu / Classic, Fill on + off, focuscheck **6/6 PASS on the KONKR (s1konkr_fill2, 32 games) and 6/6 PASS on the RP Classic (s2rpc_fill2, 34 games)**; videos in docs/qa-evidence/hw-20261201-93473b9/s1konkr_fill2/ and s2rpc_fill2/. NOT TESTED: owner video watch, 2 / 5 / 100-game categories, x1.3, analog stick (fill31 covers category All, x1.0). First-pass fill runs were INFRA (D425).
- Device(s): KONKR (GT78, BW0306N230000845) and RP Classic (MC94516AQF091001112) if connected; x1.0 + x1.3. LEVEL 1, QA app only.
- Build: the CI QA APK of the 772a commit or later on claude/beautiful-edison-au83l0 (packet: tools/cloud/hw_handoff.py --hw HW-31).
- Why not emulator / cloud: the owner saw the bounce on a handheld; the cloud walk (FillWalk772aRoboTest) drives the state the
  view model would produce - real D-pad repeat, analog stick and touch timing only exist on the device.
- Tests (~6 min): Endless ON, R1 Endless tile -> "Fill the row (games repeat)". Layouts Dashboard, Side menu (the fix) and
  Classic (control). Categories with 2, 5, 20 and 100+ games (QA fixture library; a 2-game category exists in the fixture).
  Hold D-pad right through the last game and on, then left past the first: the highlight stays in place and the games slide
  round - never a jump back to the first card; then the analog stick the same; fast taps; change direction mid-row; L2 / R2
  category change and back (the row starts at the selected game, no bounce). Then Fill OFF ("Each game once"): 2 / 5 games
  wrap to the first card as before (by design), 20+ slide round. Nothing launches (A never pressed). vqa.sh onepress +
  focuscheck.py on DASH / SIDE for both directions. Restore Fill to its previous value (QA snapshot).
- Known, not part of this fix (owner decision): Game shelf, Timeline, Arctic wrap jumps (both Fill modes) - ROADMAP_POST_070.md.

### HW-30 770a premium polish: Pocket camera ALBUM, Pocket classic MEDALS, "Order: Set" (branch claude/beautiful-edison-au83l0) - FAIL on RP Classic x1.3 (1 Dec; re-run fdc18e5: D421 still FAIL; re-run 2 ca32d9a: KONKR PASS, RP Classic crash D441; 801: PASS on both)
- **Short re-runs 1 Dec (801 / 802 / 803, KONKR + RP Classic, LEVEL 1):** **pages PASS x1.0 + x1.3 on both** on qa-801-5dd805b - D441 (the camera crash) fixed, the ORDER key whole ('ORDER / SET'); the closed entry 'Synthetic fixt' and the blank cover remain (known) - docs/qa-evidence/hw-20261201-5dd805b/README.md.
- **Re-run 2, 1 Dec (qa-798-ca32d9a, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-ca32d9a/README.md):** KONKR p2grade **PASS x1.0 + x1.3** (s1konkr3_pages; the first x1.3 walk lost a dump - D443), ALBUM 'ORDER SET' whole on one line; the 'Synthetic fixture (QA' line still cut. **RP Classic: INFRA at x1.0 and x1.3 - the QA app crashes on the Pocket camera pages (D441, cameraMeterCells with a one-cell meter); D421 NOT TESTED there.**
- **Re-run 1 Dec (qa-796-fdc18e5, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-fdc18e5/README.md):** p2grade PASS x1.0 + x1.3 on both (D426 fixed). **RP Classic x1.3 D421 still FAIL:** the ORDER key reads 'ORDE / R / SET' (word broken; was sliding); the closed entry 'Synthetic fixt' still cut. D432 unchanged (owner decision).
- **Result 1 Dec (qa-794-93473b9):** KONKR x1.0 + x1.3: Pocket camera ALBUM 'ORDER SET' whole, entries on separate lines, open entry with time; Pocket classic 'ORDER: SET' whole (visual review - popclip grading INFRA, D426). **RP Classic x1.3 FAIL (D421):** the ORDER key slides ('ORDE' / 'RDER'), entry text cut at the right, 'TIME NEVER / PLAYED' with an empty line, cover blank. 773a/773b: 'Full details' / 'Full list' whole inside the key on both devices, but **Start differs in size / place from Info (D432)**; Pocket ribbon and the Classic card's achievement line NOT TESTED.
- Device(s): KONKR (GT78, BW0306N230000845) x1.0 + x1.3; RP Classic (MC94516AQF091001112) x1.3 if connected. LEVEL 1, QA app only.
- Build: the CI QA APK ("QA app for handhelds", artifact qa-device-apk-<sha>) of the 770a commit or later on
  claude/beautiful-edison-au83l0. Packet: `python3 tools/cloud/hw_handoff.py --hw HW-30 --devices KONKR,"RP Classic" ...`.
- Why not emulator / cloud: the change is in how the pixel font's lines sit on a real panel (D403: the font has no descent) and
  the key's touch box; the cloud render (Robolectric, KONKR size) shows it fixed, but only a handheld shows real glyph rendering.
- Tests (~4 min): `sh p2review.sh run <tag> off "CAMERA POCKET_CLASSIC"`, then `font=1.3,density=1.15`; popclip.py on the dumps.
  Look at: CAMERA ALBUM - "ORDER SET" whole on the count's line (A cycles: ORDER TO GET / EARNED / LATEST / POINTS / RAREST,
  each whole), the meter shorter but present, entries "NO.01" / title / "GOT 2026-..." on separate lines with a small gap, a
  closed entry shows the day only, A on it shows the time too; POCKET_CLASSIC MEDALS - "ORDER: SET", the title's g / p / y
  clear of the "GOT <date>" line. Any other layout's Achievements page: "Order: Set" (was "Set order" after "Order:").
  Also (no extra time): Classic home card's achievement line at x1.3 whole or sliding, never "…" (D336 stale entry).
- Also (773a / 773b, same session, ~2 min, KONKR x1.3 + RP Classic x1.3): Pocket classic and Pocket ribbon, open a game's Details
  and Achievements pages: "Full details" / "Full list" two lines whole INSIDE the key (no top row of pixels on the key's edge),
  Play the same size and place as on Info; Pocket ribbon's Records head "8/12 66%" and "Order: Set ›" whole on one line, the first
  achievement whole under it; A on the order key cycles (the longer orders shrink a little, never slide). x1.0 looks as before
  apart from the keys' 3 dp inner room. Cloud evidence: docs/qa-evidence/cloud-773a/.
- Evidence: docs/qa-evidence/hw-<date>-<sha7>/; cloud before / after renders are in docs/qa-evidence/cloud-770a/ (CLOUD RENDER).

### HW-42 Joey64 launch (816, `claude/native-runtimes`) - OPEN (Level 1 + an owner-present replay; needs Joey64 installed on a QA handheld)
Code: Joey64 (`com.joeysretro.joey64`) in the N64 catalog, profile = its README "Frontends" contract: VIEW to `.MainActivity`, the game as
VoltCap's FileProvider `content://` link + FLAG_GRANT_READ_URI_PERMISSION, no extras, never `file://` (even with the format set to file path).
Scan: `.ndd` anywhere, `.d64` only in an N64 / `n64dd` / `64dd` folder (otherwise C64); the BIOS Manager lists the optional 64DD IPL.
Cloud: `Joey64816Test` (4) + the data suite (INJECTED / Robolectric, not hardware).
1. Owner: install Joey64 on the handheld; for 64DD, set the IPL BIOS in Joey64 (Settings > Library > BIOS).
2. QA app (Level 1): a branch `[qa-apk]` build; scan an N64 folder with a .z64, a .zip, a .7z and (if owned) a .ndd; Joey64 is offered in
   Settings > Emulators > N64 and in one game's Game settings > Emulator, Mupen64Plus FZ / RetroArch still there and the console's choice kept.
3. Play in the QA app (launch blocked): logcat `VoltcapQA LAUNCH planned[0] cmp=com.joeysretro.joey64/com.joeysretro.joey64.MainActivity
   act=android.intent.action.VIEW dat=content://com.shelf.launcher.qa.fileprovider/...` with no `extra:` and no `file://`.
4. Owner present: replay it, `adb -s <serial> shell am start -a android.intent.action.VIEW -n com.joeysretro.joey64/.MainActivity -d "<dat>"
   --grant-read-uri-permission` - the game boots (64DD: the disk boots with the BIOS). PASS only on a booted game.

### HW-28 P2 726a + 727a + 728a + 729a + 730a + 731a + 732a + 733a + 734b + 735a + 736a + 737a + 738a + 739a + 740a + 741a + 742a + 743a + 744a + 745a Circuit board's datasheet sections + Channel grid's own screens + Timeline's own pages + Hero banner's pages + Memory card's browser screens + Cardboard box's insert sheets + File select's own screens + Case flow's own pages + Orbit deck's console screens + Airy home's panel pages + Bubble home's card pages + Pocket camera's menu pages + Panel dashboard's panel pages + Rental shop's tag pages + Green core's console pages + Art library's gallery pages + Cross menu's pages + Live tiles' pages + Layout Studio's pages + the Pocket family's pages (v0674-native-pages df0f0c3) - OPEN (batch with the next KONKR + RP Classic P2 session)
- 738a adds Panel dashboard (same session, build fb72ff4 or later): p2review walk Info -> Overview -> Achievements -> Manage (R1 x3,
  L1 back); the page name + flat segments change after the old page has gone; the next page slides in from its side (none with
  Motion Off); the art strip says the console only; Play same size and place on every page; facts tiles, the ABOUT panel and the
  achievement rows whole at x1.0 / x1.3 on Green, Silver and Graphite; Achievements lazywalk (120-set) with the 10-segment meter
  and the order tile (words slide); an achievement opened (A) shows the whole text + rarity; a removing setting armed and left;
  popclip.sh + popclip.py PASS; 0 launches. Evidence: Robolectric only (NativePagesPanels738aTest + PANELS suites, cloud).
- 739a adds Rental shop (same session, build 982dfb1 or later): with the held case beside the tag, p2review walk Info -> Catalogue
  card -> Rewards card -> Counter (R1 x3, L1 back); the page name + punch holes change after the old page has gone; the next page
  drops in from above (none with Motion Off); RENT & PLAY same size and place on every page and the tag one size on its pages; the
  facts, THE STORY and the achievement lines whole at x1.0 / x1.3 on the purple / teal / blue walls; Rewards card lazywalk
  (120-set) with the ten punch holes and the order stamp (words slide); an achievement opened (A) shows the whole text + rarity;
  a removing choice armed and left; B puts the case back in its slot; popclip.sh + popclip.py PASS (tag marked Tilted); 0 launches.
  Evidence: Robolectric only (NativePagesShop739aTest + SHOP suites, cloud).
- 740a adds Green core (same session, build 945bb17 or later): p2review walk Title -> Spec -> Unlocks -> Control (R1 x3, L1 back);
  the "> NAME" heading + cut-corner page cells change after the old page has gone; the next page opens from one glowing line
  across its middle (none with Motion Off); Play same size and place on every page and the console one height on its pages; the
  readout lines, // DESCRIPTION and the achievement lines whole at x1.0 / x1.3 with two glow colours (Layout options > accent);
  Unlocks lazywalk (120-set) with the 12-cell charge bar and the order key (words slide); an achievement opened (A) shows the
  whole text + rarity; a removing line armed (red) and left; popclip.sh + popclip.py PASS; 0 launches.
  Evidence: Robolectric only (NativePagesCore740aTest + GREENCORE suites, cloud).
- 741a adds the Art library (same session, build 9831e03 or later): p2review walk The work -> Catalogue -> Collection -> Curator
  (R1 x3, L1 back); the serif-italic heading + "ROOM N OF M" change after the old page has gone; the next page comes up with a
  fade and a slight step closer (none with Motion Off); Play same size and place on every page and the wall one size; the
  catalogue lines, Notes card and the achievement placards whole at x1.0 / x1.3 on two themes (the layout's colour); Collection
  lazywalk (120-set) with the 10-frame hang and the order key (words slide); an achievement opened (A) shows the whole text +
  rarity; a removing placard armed (deep red) and left; on a short wall's pages the placard keeps the name only; popclip.sh +
  popclip.py PASS; 0 launches.
  Evidence: Robolectric only (NativePagesGallery741aTest + ARTLIB suites, cloud).
- 742a adds the Cross menu (same session, build 7477b77 or later): p2review walk Game -> Information -> Trophies -> Options (R1 x3,
  L1 back); the cross bar's lit icon + page name change after the old page has gone; the next page slides in along the bar from
  the side you moved to (none with Motion Off); Start game in the SAME place on the first page and every page (it was lower on the
  pages before 742a); the information list, the description row and the trophy rows whole at x1.0 / x1.3 in the three washes
  (Dusk / Ocean / Ember) + the theme's; on the RP Classic's narrower left side the facts stack; Trophies lazywalk (120-set) with the
  progress line and the order key (words slide); a trophy opened (A) shows the whole text + rarity; a removing row armed (orange)
  and left; popclip.sh + popclip.py PASS; 0 launches.
  Evidence: Robolectric only (NativePagesCross742aTest + CROSS suites, cloud).
- 743a adds Live tiles (same session, build 63f0b52 or later): p2review walk game -> about -> achievements -> options (R1 x3, L1
  back); the pivot heading puts the shown page's name first after the old page has gone (wraps on the RP Classic, never cut); the
  next page turns in like a turnstile from the panel's left edge (no smeared text - D285; none with Motion Off); Play in the SAME
  place on the first page and every page (the panel grows upward only on its pages); about / achievement rows whole at x1.0 /
  x1.3 with a light and a dark accent (Play's text readable on the accent); achievements lazywalk (120-set) with the flat bar and
  the order tile (words slide); an achievement opened (A) shows the whole text + rarity; a removing tile armed (red) and left;
  popclip.sh + popclip.py PASS; 0 launches.
  Evidence: Robolectric only (NativePagesLive743aTest + LIVE suites, cloud).
- Device(s): KONKR (GT78 BW0306N230000845) + RP Classic, USB. Level 1 (QA app only). Branch `claude/v0674-native-pages` at 5d53277
  or later. ~6 min per handheld, x1.0 + x1.3.
- Why not emulator: the popup gate (popclip, R26) and Play-same-place are hardware gates; emulator sheets are preview only.
- Tests: home layout Circuit, a game with achievements (synthetic 120 + a short set): p2review walk Info -> CHARACTERISTICS ->
  PIN STATES -> JUMPERS (R1 / R1 / R1 / L1 back), heading "SECTION n" changes after the old section is gone; Play same size and
  place on every section (QaClip); PIN STATES lazywalk (140 Downs / Ups, B, reopen); a removing jumper armed and left (never
  confirmed); popclip.sh + popclip.py PASS; 0 launches, restore diff 0; one strip of screenshots per scale for the owner.
- Evidence so far: Robolectric only (NativePagesChip726aTest, AchFirstRow / LazyRows / PlayPlace / NoStrayPlay / WinFocus /
  ShelfText CIRCUIT cases green in the cloud). Not on hardware, not visually approved.
- 727a adds Channel grid (same session, same build 8a73d96 or later): p2review walk Info -> Channel Info -> Stamps -> Settings
  (R1 x3, L1 back) with the pager dots following; Play ("Start" on Info) same place on every screen; B from a screen turned to
  with R1 lands on MORE (never Start), B from Options opened through More lands on Options; L1 / R1 storm then B stays in the
  window; Stamps lazywalk; a removing setting armed and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3; Light and
  OLED palettes. Evidence: Robolectric only (NativePagesChan727aTest + CHAN suites, 104 tests 0 failures, cloud).
- 728a adds Timeline (same session, build 864e293 or later): p2review walk Info -> CHRONICLE -> MILESTONES -> BRANCHES (R1 x3,
  L1 back), the page name + page line beside it change after the old page has gone; Play same size and place on every page;
  MILESTONES lazywalk (140 Downs / Ups, B, reopen) - the line stays continuous between stops while scrolling; a dated and an
  undated game ("YEAR UNKNOWN" node); a removing branch armed and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3.
  Evidence: Robolectric only (NativePagesTime728aTest + TIMELINE suites, 52 cases 0 failures, cloud).
- 729a adds Hero carousel + Hero tiles (one scene; same session, build 546f5b99 or later): p2review walk Info -> THE FEATURE ->
  HALL OF FAME -> QUICK ACTIONS (R1 x3, L1 back) on both layouts, the tab strip's underline moves after the old page has gone,
  the name steps down without a jump of Play; Play same size and place on every page; HALL OF FAME lazywalk; a game with a
  logo and one without; a removing action armed and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3.
  Evidence: Robolectric only (NativePagesHero729aTest + HERO / HERO_TILES suites, 100 cases 0 failures, cloud).
- 730a adds Memory card (same session, build e59f3c6 or later): p2review walk Info -> INFORMATION -> MEMORY BLOCKS -> COMMANDS
  (R1 x3, L1 back), the yellow page name + lit block change after the old page has gone; the glass panel between the title and
  the choices on every page (QaClip: nothing under the choices row); Play same size and place on every page; MEMORY BLOCKS
  lazywalk (synthetic 120: 40 blocks, one row); a game on a long console name (wraps left of the title, x1.3); with and without
  a PS2 save icon; a removing command armed and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3.
  Evidence: Robolectric only (NativePagesMemCard730aTest + MEMCARD suites, 581 tests 0 failures incl. the survey, cloud).
- 731a adds Cardboard box (same session, build ee74963 or later): p2review walk Info -> CONTENTS -> CHECKLIST -> SERVICE (R1 x3,
  L1 back), the sheet header + "SHEET n OF m" + filled tab change after the old page has gone; the tilted sheet's stamps (Play)
  same size and place on every sheet (PlayPlace passes in Robolectric only); CHECKLIST lazywalk (synthetic 120: 32 boxes, one
  row); the first page's fact values at the right of their leaders (no longer end-aligned) at x1.0 + x1.3; Options / More
  stickers reach SERVICE; a removing line armed (VOID?) and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3.
  Evidence: Robolectric only (NativePagesBox731aTest + BOX in AchFirstRow / ShelfText / PlayPlace suites, 0 failures, cloud).
- 732a adds File select (same session, build 91247df or later): p2review walk Info -> DETAILS -> STARS -> OPTIONS (R1 x3, L1
  back), the top row's page name + round pips change after the old page has gone; the fat buttons (Play first) same size and
  place on every page (PlayPlace passes in Robolectric only); STARS lazywalk (synthetic 120: 24 little stars, one row; at x1.3 on
  the KONKR the star row gives way, the count line stays); fact slots' values whole at x1.0 + x1.3; a removing option armed
  (ERASE?) and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3; a light and a dark file colour.
  Evidence: Robolectric only (NativePagesFile732aTest + FILESELECT in AchFirstRow / ShelfText / PlayPlace / WinFocus / NoStrayPlay /
  LazyRows suites, 628 tests 0 failures, cloud).
- 733a adds Case flow (same session, build d3907c7 or later): p2review walk Info -> Details -> Extras -> Setup (R1 x3, L1 back),
  the heading (accent edge, page name, page pills) changes after the old page has gone; on a page the window keeps one size and
  Play (first of two pill slots) the same size and place; Extras lazywalk (120 set); a removing Setup pill armed and left (never
  confirmed); the pickup flip on open / B still turns the window; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3.
  Evidence: Robolectric only (NativePagesCase733aTest + CASEFLOW suites, 2286 tests 0 failures, cloud).
- 734b adds Orbit deck (same session, build 6e8c897 or later): p2review walk Info -> Data -> Tracks -> Commands (R1 x3, L1 back)
  with the D-pad on an arc key AND in the page; the heading (page code, page cells, READY lamp) changes after the old page has
  gone; Play keeps its place on the arc (wide) / its slot in the key row (narrow, x1.3) on every page; Tracks lazywalk (120 set);
  a removing command armed and left (never confirmed); the disc flight on open / B unchanged; the DISC line with a long console
  name (SNES) whole and clear of READY at x1.3; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3.
  Evidence: Robolectric only (NativePagesOrbit734bTest + ORBIT suites, PlayPlace all layouts, NoStrayPlay682j 80/80, cloud).
- 735a adds Airy home (same session, build 2e18249 or later): p2review walk Info -> About -> Stars -> Settings (R1 x3, L1 back),
  the page name + dots change after the old page has gone, the page floats up; Play same size and place on every page (on the
  KONKR the pages take the small round keys - Info keeps the big ones: check by eye that the change reads well); Stars lazywalk
  (120-set) with the bubble meter and the order pill (its words slide on one line); a removing setting armed and left; popclip.sh
  + popclip.py PASS; 0 launches; x1.0 + x1.3. Evidence: Robolectric only (NativePagesAiry735aTest + AIRY suites, PlayPlace /
  AchFirstRow / ShelfText AIRY, NoStrayPlay682j all layouts, cloud).
- 736a adds Bubble home (same session, build 445fd1f or later): p2review walk Info -> Info page -> Awards -> Settings (R1 x3, L1
  back), the page name + bubbles change after the old page has gone, the page swells in; Play (the white Start plate) same size
  and place on every page; the page panel now white like the first page (check it reads well over the game's art); Awards
  lazywalk (120-set) with the slim meter and the order key (its words slide on one line); an award opened (A) rounds into a card
  and shows how rare it is; a removing setting armed and left; popclip.sh + popclip.py PASS; 0 launches; x1.0 + x1.3. Evidence:
  Robolectric only (NativePagesBubble736aTest + BUBBLES suites, PlayPlace / AchFirstRow / ShelfText / NoStrayPlay BUBBLES, cloud).
- 737a adds Pocket camera (same session, build 5e1b096 or later): p2review walk Info -> Data -> Album -> Setup (R1 x3, L1 back);
  the page name + pixel squares change after the old page has gone; the page draws down the screen in steps with a scan line
  (none with Motion Off); Play same size and place on every page (Options too - two keys' room); the pixel font readable at
  x1.0 / x1.3 on both palettes you use; Album lazywalk (120-set) with the cell meter and the order row (words slide); an entry
  opened (A) shows the whole text + rarity; a removing setting armed and left; popclip.sh + popclip.py PASS; 0 launches.
  Evidence: Robolectric only (NativePagesCamera737aTest + CAMERA suites, PlayPlace / AchFirstRow / ShelfText / NoStrayPlay, cloud).

- 744a adds Layout Studio (same session, build 89ab1d6 or later): p2review walk Canvas -> Properties -> Milestones -> Actions (R1 x3,
  L1 back); the tab strip's filled tab changes after the old page has gone; the next page snaps in from one grid step below (none
  with Motion Off); Play same size-height and place on every page (wider on the pages); the inspector rows, the description frame
  and the milestone rows whole at x1.0 / x1.3 in a light and a dark theme; Milestones lazywalk (120-set) with the ruler and the
  order chip (words slide); an achievement opened (A) shows the whole text + rarity; a removing action armed and left;
  popclip.sh + popclip.py PASS; 0 launches. Evidence: Robolectric only (NativePagesStudio744aTest + CUSTOM suites, cloud).
- 745a adds the Pocket family - all three faces (same session, build df0f0c3 or later): in Pocket classic, Pocket ribbon and Pocket
  each, p2review walk Info -> page 2 -> 3 -> 4 (R1 x3, L1 back): classic's title bar names the page ("‹ DATA ›", "2/4") and the LCD
  steps the menu in (four hard steps); the ribbon's underlined page name moves after the old page has gone and the sheet slides in
  from its side; Pocket Quest's chips light and its scan line runs once (none with Motion Off). Play the same height and place on
  every page as on the first (bottom edge; it is wider on the pages) - ribbon and Quest beside the tall art especially; the
  facts, TEXT / About / LORE and the first achievement whole at x1.0 / x1.3 (ribbon x1.3: the bar carries the name); MEDALS /
  Records / Quest log lazywalk (120-set) with the blocks / hairline / gauge and the order chip; an achievement opened (A) shows
  the whole text + rarity; a removing option armed and left; popclip.sh + popclip.py PASS; 0 launches. Evidence: Robolectric
  only (NativePagesPocket745aTest + the Pocket layouts in AchFirstRow / ShelfText / PlayPlace, cloud).

### HW-27 P2 682aq (v0674-native-pages) - lazy rows, Coverflow x1.3, Arcade - DONE 24 Nov night (Level 1, QA app, KONKR BW0306N230000845 + RP Classic MC94516AQF091001112, USB)
- lazywalk (120 achievements, 140 quick Downs / Ups, B, reopen, early close): 682aq10 reaches Back on KONKR (Cinema, Resume, Bar)
  and RP Classic (Cinema, Resume); Record crate stays eager (D389 open for it). 0 crashes, restore diff 0.
- Coverflow Details x1.3 (cover mode, kcw13 / rcw13): facts reachable with one Up, story end above Play with one Down (D392 fixed).
- Arcade perf (fair 30-game category): KONKR home navigation slow frames 24.5 -> 0.6 %; RP Classic 12.2 -> 12.6 % (GPU-bound, open).
- D390: the first cover walk looped ~30 min (shell variable) - QA app only, stopped by hand, over the 15-min limit; fixed.
- NOT TESTED: x1.3 lazywalk; layouts other than Cinema / Crate / Resume / Bar on hardware; D391 (home awake behind a window).

### HW-26 Volt second screen text shown whole (690a, rule 11) - OPEN (Thor; batch with HW-19 when the owner says the Thor is back)
30 Dec 2026, AYN Thor (qa-894-f44b47c, docs/qa-evidence/hw-20261230-894/RESULTS.md): x1.3 PASS on the lower screen (Art, Video, Details, Achievements, Widgets, Wall, Games, the four folder looks, a picked achievement; tabs-and-bar look: Art, Details, Achievements) but for D914; picking a game in a folder by pad PASS.
30 Dec 2026, AYN Thor (qa-893-00a60a9, docs/qa-evidence/hw-20261230-893/RESULTS.md): at x1.0 PASS: clock whole, names, console lines, filter labels and list titles without an ellipsis; the four folder looks too; a tap picks the game. The pad stops after the fourth achievement (D905). NOT TESTED: x1.3 (the lower screen follows Android's text size, which a check may not change), a picked achievement's page, picking a game in a folder by pad.
- Device(s): AYN Thor (3140972f), USB, lower screen = second display. Level L1 (QA app only). Thor NOT with the owner since 17 Nov -
  never poll / wake; only when he says it is back. Commit: dev line 690a or later. ~3 min, x1.0 + x1.3.
- Why not emulator: the Volt companion draws on the Presentation of a second physical display; the emulator trial has one display.
- Tests: second screen style Volt, a game with a long name and achievements with long titles / descriptions: the clock beside the
  page tabs whole; on the achievements board the game name (2 lines, then shrink, then slide), the console line, the filter labels
  with their counts, the list's titles / descriptions and the picked achievement's title (3 lines) never end in an ellipsis; the
  game card's console label whole; nothing jumps when the focus moves. Screenshot of the lower screen at both scales.
- Evidence so far: unit only (SecondScreenVoltFullText690aTest, static TRUNCATE 158 -> 150); not compiled in the cloud (Maven 429) -
  CI is the first compile.
- Also (708a, rule 11, dev line 708a or later, ~1 min, x1.0 + x1.3): second screen folder games page (open a console folder on the
  lower screen) in each look - List (name 2 lines, then shrink, then slide), Tiles / Covers / Wide (name under the tile shrinks,
  then slides; grid rows stay even) and a game without a cover (its name centred in the tile, up to 4 lines) - never an
  ellipsis; D-pad + touch still pick a game. Screenshots. Unit evidence only (SecondGamesPageFullText708aTest, cloud compiled +
  PASS; static TRUNCATE 84 -> 81).
- Result: (filled in by the hardware session)

### HW-17 v0.6.73 candidate focused re-check (status bar, profile picture, Storage; merged dev line) - DONE (b76e3ef); 678k NOT TESTED
- Device(s): RP Classic (MC94516AQF091001112) + RP Nova (d3641c41), USB. Level L1 (QA app only).
- Build: the merged dev line (af1867f or later; facet 677l merged 17 Nov, whole words NOT included): push a commit with
  "[qa-apk]" for the signed QA APK, add its ledger entry (tools/qa/builds.json) first. Known pre-existing word breaks (D346,
  whole words deferred to v0.6.74 by the owner) go in a homecut --allow file with that reason - never silently.
- Why not emulator: real fonts / densities and the owner's device sizes are the point.
- Tests: status677.sh <tag> "CLASSIC GRID CUBE HUB STORAGE TILES" "off font=1.3,density=1.15" -> statuscheck.py + homecut.py
  (expect PASS); pop529.sh run <tag> font=1.3,density=1.15 "ARTLIB GREENCORE LIBRARY LIVE TERMINAL TWIN_ICONS ARCADE DISCS" OWN
  -> popclip.py (the 6 readability FAILs of j677x13 must be gone), then `pop529.sh restore <tag>` AFTER popclip ends (pop529
  run starts popclip in the background - a chained restore resets the run; wait on popclip's pid, not on pgrep -f).
- Added 678k (H8): on the RP Classic at Larger text (font=1.3), Console Hub with a long name (e.g. 'Advance Wars (Rev 1) (No
  Glitch)'): the focused Hub tile title and the Continue card name wrap / shrink / slide - no '…'; the Achievements card
  ticker rows whole while sliding (screenshot + homecut on HUB; 678k or later build).
- Result: DONE 17 Nov (live session) - 17 Nov 05:20-05:45 UTC, QA build qa-073rc-b76e3ef-ci (CI 44021029412, Verify 310 GREEN on b76e3ef). RP Classic crc10 (x1.0 + x1.3, Classic / Grid / Cube / Hub / Storage / Tiles x points / notes / trophy / pads): status bar + profile picture 54/54, home text 36/36 PASS; badges NOT TESTED (Classic QA library has 2 apps, no fixture - H6). RP Nova src10 + src10b: status 54/54 + 20/20, home text 36/36 + 10/10 PASS; badges: Cube cover-flow side covers (stacked behind the focused one) + a Tiles tile scrolled half off-screen FAIL the strict checker - the same findings on every run since 677c, before these fixes (not a regression; listed for review). RP Nova prc13 x1.3 popup gate on Art library, Greencore, Library, Live, Terminal, Twin icons, Arcade, Discs, Storage, Hub: 10/10 PASS (the 6 readability FAILs of j677x13 gone), status 20/20, badges 2/2; home text 9/10 - Art library 'PlayStation 2' broken inside the word = known, whole words deferred to v0.6.74 by the owner. Nav bar (navbar676, RP Classic x1.0): Retroid pill hidden in 13/13 states; Android's NavigationBar0 window reports visible in gesture mode but draws nothing in the screenshots - the strict PASS rule says FAIL: owner / rule decision (HW-8). NOT TESTED on hardware: 678k (H8 console-home names slide - newer than this build), x1.0 popup gate, KONKR.

### HW-25 Library rescan: deleted last game / empty console / SD card out (681r) - DONE 18 Nov except the SD card (KONKR kk682d + RP Classic rc682b: 18/18 PASS each; build qa-682b-3ec7e45-ci). SD card physically out: NOT TESTED - owner 18 Nov 12:12 does not want to pull the card now; recorded NOT TESTED, never PASS (when wanted: RP Classic, sh rescan681r.sh run TAG 453E-4658 - the owner pulls / reinserts when the log says)
- Branch `claude/v0674-rescan-fix` (d082e7f or later), its CI QA APK; L1 QA app only, synthetic stand-ins only (never the owner's
  ROMs or saves). Emulator: PASS 15/15 (run 44190749178).
- Tests: `sh rescan681r.sh run <tag>` then `restore <tag>` (tools/qa/device) - every case PASS. Plus, on a device with an SD card:
  copy a stand-in to a ROM folder on the card in the QA app, rescan, take the card out (or unmount it), rescan - the card's
  stand-in stays listed ("Kept N from folders that couldn't be read"); card back, rescan - still there; delete it, rescan - gone.
- Then (owner, LEVEL 2 read-only, optional): the owner's real case on their device as they found it - which ROM folder layout
  the Xbox 360 game had (file / folder, own ROM folder or a console subfolder), to confirm it is the case covered.
- Also (P2 batch 1, same session, ~5 min): p2review.sh on CRATE CLASSIC HUB RESUME TV at x1.0 + x1.3 (screens + recordings).

### HW-25 Achievements progress counts each new unlock as it locks in (681y, H12) - OPEN (same KONKR session as HW-24, ~3 min)
- Device: KONKR (or RP Nova), x1.0; L1 QA app only. Build: the CI QA APK of the 681y commit or later.
- Why not emulator: the trial has no RetroAchievements account (no real set, no new unlocks); the QA hook below needs a real set.
- Tests: a game with an achievement set, `--ei voltcap_test_achnew 2` (678o hook) -> open its Achievements page (Power cells view):
  on open the battery / percentage leave out the 2 new ones; each fills up as its badge locks in on the stage; after the stage the
  percentage equals the set's real progress and the summary line agrees. Again with Settings > Motion = Off: the stage shows both
  badges settled at once, the summary line and the full percentage at once (no waiting). Trophy list view: Earned / Progress / tier
  counts follow the same way. A game with nothing new: no fill on open. Screen recording of the first case. Unit evidence only
  (AchProgressCount681yTest, cloud Robolectric).

### HW-24 Channel progress pill clear of the name plate (680a, D356) - OPEN (next KONKR session)
- Device: KONKR (where k679p13 found it), x1.0 + x1.3; L1 QA app only. Build: the CI QA APK of the 680a commit or later.
- Tests: pop529.sh run <tag> font=1.3,density=1.15 "CHAN" OWN (+ off) -> popclip.py + badgecheck (no "PROGRESS covers text"),
  and the screenshots: the pill above the plate, nothing cut, the plate still one line and sliding (D350).
- Also (680b, D357, no extra device time): run badgecheck.py (680b or later) over the same session's CUBE x1.0 and Tiles / Classic
  dumps - the cover-flow side covers and the half-off carousel tile must no longer FAIL; any remaining FAIL is a real collision.
- Also (681cr, P2 branch `claude/v0674-native-pages` 64e5955 or later, its CI QA APK; same KONKR session, ~2 min): Record crate
  at x1.3, open TRACKLIST (R1 R1): the first track whole at the page's top (title in two lines, the dotted leader after it,
  its words on one sliding line until A) - p2review.sh / popclip on CRATE; a cut first row = FAIL. Unit evidence only so far.
  681s (0c7ad56 or later): the same TRACKLIST shows at least two whole tracks at x1.3 (three at x1.0) under the compact sleeve
  header ("TRACKLIST · n / m", the name on one sliding line), the ORDER stamp on the SIDE line and A on it steps the order;
  Info's header unchanged. Unit evidence only (CrateInsertRoom681sRoboTest).
- Also (681v, P2 branch `claude/v0674-native-pages` 00b9c1d or later, its CI QA APK; same KONKR session, ~2 min): TV room at x1.0
  and x1.3, a game with achievements, the window on the set's screen: Info (P100) / TROPHIES (P200) / OPTIONS (P300) each show a
  one-line masthead (P-number, page name block, the game's name sliding), Fastext keys PICTURE / INFO / TROPHIES / OPTIONS on one
  line, P200 two whole rows at x1.0 and one at x1.3, D-pad Down walks the rows (not straight to the buttons), the 120-set scrolls
  far. p2review.sh run <tag> <scale> "TV" -> popclip.py. Unit evidence only (TvTeletextRoom681vRoboTest).
  681x (049dd75 or later, same check, no extra time): each Fastext key's word stands whole in its key (no sliding) - full
  words where they fit, PIC / INFO / TROPHIES / OPTS at x1.3; a tap on each key opens its page. Unit evidence only
  (TvFastextKeys681xRoboTest). p2review.sh's Play guard now uses fixed strings (toybox): the log must show no 'LAUNCH blocked'.
- Also (681e, v0.6.74 item 6, no extra device time): run statuscheck.py (681e or later) over every dump of this session - the
  new "avatar place" lines (picture on screen, the bar's inside the bar, no text over it; corner as evidence). Any FAIL = a
  real misplaced / covered profile picture (report the layout + corner); confirm the reported corners are the intended ones.
- Also (681p, D354, dev line 681p or later, ~2 min): Pocket Quest (POCKET) at x1.3, open a game's window with the disc pulled out
  beside it: "Play game" and "Status" on ONE line each, two whole keys between the arrows, More reached by D-pad right and by a
  swipe; the key words readable (10-12 sp). pop529 POCKET OWN -> popclip.py. Also look at the home status bar's category pill:
  "PlayStation 2" slides inside a narrow pill (rule 11) - say whether that is fine or the pill should get more room.
- Also (681t, H16, dev line 681t or later, ~1 min): Night (NIGHT) at x1.3, a game with achievements: the stats panel's
  ACHIEVED / RELEASED / PLAY TIME labels whole (never "ACHIEVE / D"), values beside them readable, the achievements bar under
  the values; also x1.0 looks as before. pop529 NIGHT OWN -> popclip.py. Unit evidence only (NightStatLabels681tTest, CI).
- Also (681w, H16, dev line 681w or later, ~1 min): Icon bar (BAR) at x1.3, a game with achievements: the dock keys' names
  under the round icons whole - "Achievements" / "Performance" never broken inside the word, a two-word name only between its
  words; the keys equal width; where they no longer all fit, the row shows whole keys with the arrows and D-pad right / a swipe
  reaches the rest; the focused status key's whole text on its line under the dock. x1.0 as before. pop529 BAR OWN -> popclip.py.
  Unit evidence only (BarDockLabels681wTest).
- Also (682t, H16, dev line 682t or later, ~2 min, KONKR x1.3): Night (NIGHT), a game on PlayStation 2: the SYSTEM value
  "PlayStation 2" whole - under its label across the panel when it does not fit beside it (never "PlayStatio / n 2"); the other
  values still beside their labels; x1.0 as before. Pocket ribbon (POCKET_RIBBON), same game, first page and More: the CONSOLE
  fact "PlayStation 2" whole (smaller if it must, never broken inside the word). pop529 NIGHT OWN / POCKET_RIBBON OWN ->
  popclip.py. Unit evidence only (WindowWordsSurvey682Test x1.3, NightValueStack682tTest).
- Also (684a, H16, dev line 684a or later, ~1 min, KONKR x1.0 + x1.3): Timeline (TIMELINE), a PlayStation 2 game WITHOUT
  cover art: the window's grey plate shows the console initials only (no "PlayStati / on" break), the entry line beside it names
  "PlayStation 2" whole; a game with a short console name (e.g. "Wii") still shows its caption under the initials. pop529
  TIMELINE OWN -> popclip.py. Unit evidence only (WindowWordsSurvey682Test TIMELINE, NoArtCaption684Test).
- Also (685a, H16, dev line 685a or later, ~1 min, KONKR x1.0 + x1.3): Storage boxes (STORAGE) at x1.3, a game played before:
  the fact tab "LAST PLAYED" whole (two lines in its tab if it must, never just "LAST"); the other tabs one line as before.
  Card binder (CARDS): open a game - the card still turns over (front away, back in) as before, no flicker or blank frame at
  the half-turn; B - it turns back. pop529 STORAGE OWN / CARDS OWN -> popclip.py. Unit evidence only (WindowWordsSurvey682Test
  NEXT_685, CardFront685Test).
- Also (723a, owner Task 2 R1 Focus position, dev line 723a or later, ~3 min, KONKR x1.0 + x1.3; RP Classic if connected;
  LEVEL 1 QA app only, settings restored): Voltcap row, carousel off - R1 shows "Focus Left"; A -> "Focus Middle" and the game
  you're on moves to the middle and stays there while ◀ ▶ browse (first / last game, Endless on and off, a category with 1 and
  2 games); A again -> Left. Hold the tile -> the list (Left / Middle, current marked), pick with the D-pad and by touch. Tile
  home: A steps Edges -> Left -> Middle -> Right -> Edges, each held while browsing, category name aligned as Settings does.
  Carousel on (either layout) and Voltcap row "Covers · first one wide": tile greyed, its press explains why. Another layout
  (e.g. Grid, Hero): no Focus tile. R1 order unchanged (the new tile after the saved ones). Unit evidence only
  (FocusPosTile723aTest); matrix docs/claude/R1_FOCUS_POSITION_723.md.
- Also (724a, owner Task 3 Recomps, dev line 724a or later, ~2 min, KONKR x1.0 + x1.3; LEVEL 1 QA app only, marks taken off
  afterwards): no Recomps category before marking. Settings > Apps in your library: "Recomp?" chip under an app's name, reach it
  with the D-pad and by touch -> "Recomp ✓"; back home: L2 / R2 and the category tiles now show "Recomps" with that app; it is
  also in All, not in Other apps; launching it works as before. Take the mark off while in Recomps -> back on All, the category
  gone. Unit evidence only (Recomps724aTest).
- Also (725a, owner Task 4 START > Categories, dev line 725a or later, ~3 min, KONKR x1.0 + x1.3; LEVEL 1 QA app only, choices
  taken off afterwards): START on an installed app / Android game -> "Categories…" row (under Details) naming where it is
  listed. Open it: first focus on "Automatic", every row reachable by D-pad and touch, nothing cut at x1.3 (popclip). Tick
  Recomps + Nintendo 64 (or "More consoles…" -> GameCube) and set "Android games": back home the app is in Recomps, Android games
  and the console (a console with no ROMs appears in L2 / R2 only now), once in All, launching it starts the same app (saves,
  play time, art unchanged). Restart the QA app: kept. Untick the console while it is open -> back on All, the console gone.
  "Collections…" opens the collection picker. Unit evidence only (AppCategories725aTest).
- Result:

### HW-23 KONKR evening session 17 Nov (live, owner present) - DONE
- Device: KONKR GT78 (BW0306N230000845, USB), L1 QA app only; production Voltcap 0.6.73 untouched (home again at the end). Odin 2
  Portal (b92036fb) connected but NOT used - the owner's own app (WWE 13 port) was in front.
- Builds: qa-679c-e4669b9-ci (dev line e4669b9, CI 44153799854), qa-679e (branch claude/cube-dock-fit-679d e7cbfd2, CI 44158900949).
- pop529 k679p13 x1.3 SPOT HUB CHAN STORAGE CUBE CLASSIC: popup gate 6/6 PASS; status 10/10; badges 4/5 (Channel D356); home text
  5/6 -> Cube 'L2 · R2' cut (D355).
- status677 k679s x1.0 + x1.3 (6 layouts x points / notes / trophy / pads, narrowest handheld): status bar + profile picture 72/72
  PASS; home text 33/36 (Cube D355); badges: carousel / cover-flow findings (D357, checker). k679ss density 1.4 HUB + CUBE: status
  12/12, home text 6/6.
- 679e fix verified: k679d CUBE x1.0 + x1.3 status 12/12, home text 6/6 (before / after sheet konkr_cube_dock_679d.png).
- NOT TESTED: Terminal 679d (HW-22, newer than the tested build), touch, x1.0 popup gate.

### HW-22 Terminal home: path, header and preview shown whole (679d, rule 11 / D353) - OPEN (batch with other KONKR requests)
- Device(s): KONKR (GT78, BW0306N230000845), USB, only if already connected. Level L1 (QA app only).
- Build: the 679d commit on claude/qa-0672-repair (or newer); "[qa-apk]" QA build + tools/qa/builds.json ledger entry first.
- Why not emulator: the emulator found it (e679r13) but evidence must come from the handheld's own font metrics / width;
  the cloud test (TerminalFullText679dTest) only proves no "…" path is left in the source.
- Tests: TERMINAL at off and font=1.3,density=1.15 with a long category name (e.g. PlayStation 2): screenshot + homecut.py -
  title-bar path and "Directory of ..." header whole or sliding (no "…"), preview title / SYS / TIME lines whole or sliding,
  C:\ root and SYSTEMS directories: the focused line slides its whole note / name; change category with L2 / R2 - the shell
  stays (CATSHELL rule 14); vqa.sh onepress on the listing (first / last item, both directions).
- Result:

### HW-21 Console hub category title clear of the profile row at density 1.4 (679c, H7 / D347) - OPEN (batch with HW-18)
- Device(s): RP Classic (where c677h / c677js saw it), USB. Level L1 (QA app only).
- Build: the 679c commit on claude/qa-0672-repair (or newer); "[qa-apk]" QA build + tools/qa/builds.json ledger entry first.
- Why not emulator: the overlap is about the Classic's own screen size in dp at the 1.4 stress density; the cloud test only
  proves the placement rule (HubCategoryClear679cTest).
- Tests: status677.sh <tag> "HUB RESUME" "off font=1.3,density=1.15 density=1.4" -> statuscheck.py + homecut.py: at 1.4 the
  "All games" title sits below the profile name / score (no overlap), at x1.0 / x1.3 it is where it was (no move); change
  category with L2 / R2 at 1.4 - the title stays put (CATSHELL rule 14); screenshot each.
- Result:

- KONKR 17 Nov evening (qa-679c-e4669b9-ci, status677 k679ss HUB + CUBE at font=1.3,density=1.4): status 12/12, home text 6/6 PASS - the category title clear of the profile row on the KONKR. RP Classic (the device it was found on) still NOT TESTED.
### HW-18 RP Classic full 53-layout popup gate (after the fixture fix, H6) - RUN 1 Dec: x1.3 48 / 53, x1.0 51 / 53 PASS; re-run fdc18e5 x1.3 53 / 53 PASS; re-run 2 ca32d9a x1.3 + x1.0 53 / 53 PASS
- **R0b re-run 2 Dec (qa-808-8baf13a, RP Classic x1.3, LEVEL 1, docs/qa-evidence/hw-20261202-8baf13a/README.md):** **53 / 53 PASS** in 6 batches - D449 Arcade and D450 Bubbles fixed; badges PASS b1-b5, b6 NOT TESTED (no tile with two badges).
- **R0 re-run 2 Dec (qa-806-8e8b677, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-8e8b677/README.md):** RP Classic x1.3 with the new bar: **51 / 53** - FAIL D449 Arcade (cabinet screen lines), D450 Bubbles (the status bar's controller touch target); badges PASS b1-b5.
- **Re-run 2, 1 Dec (qa-798-ca32d9a, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-ca32d9a/README.md):** **x1.3 53 / 53 PASS** (batch 1 re-graded with the ledger row - D443) and **x1.0 53 / 53 PASS** (s2rpc3_pop13 / pop10). D433 Hub fixed. Badges PASS except x1.0 batch 3 Consoles (D434 - an artefact by the frame) and batch 6 NOT TESTED.
- **Re-run 1 Dec (qa-796-fdc18e5, KONKR + RP Classic, LEVEL 1, docs/qa-evidence/hw-20261201-fdc18e5/README.md):** **x1.3: 53 / 53 PASS** in 6 batches (s2rpc2_pop13; badgecheck PASS b1-b5, b6 NOT TESTED) - D419, D420, D430, D431 fixed. x1.0 not re-run (D433's fix is after this build).
- **Result 1 Dec (RP Classic x1.3, qa-794-93473b9, popbatch = pop529 in batches of 10 - halves of 26 hit the 15-min cap, D427):** standins=32, fixture loaded. Batch 1 popclip 9/10 (**D420 Side menu 'PS2' cut**), badges FAIL (**D419 Grid progress badge over the title**); batch 2 10/10 + badges PASS; batch 3 10/10 + badges PASS. remaining 23: the 'Use USB for' dialog (D423) was CANCELled at the owner's request, then s2rpc_pop13s / s2rpc_pop13t: 19 / 23 PASS - FAIL Cube 'PS2' (D420), Cardboard box + Panels 'Save sync is not set up' cut (D430), Cinema readability (D431). **Total x1.3: 48 / 53 PASS.** x1.0 (s2rpc_pop10): **51 / 53 PASS** - FAIL Hub (D433, name over the progress pill), Cinema (D431); badges FAIL Hub, Consoles (D434). Evidence docs/qa-evidence/hw-20261201-93473b9/s2rpc_pop13*/.
- Device(s): RP Classic. Level L1.
- Why: j677c10 stopped at setup "no game matches 'Shadow of the Colossus'" / "'ActRaiser'": the fixture library does not load
  there (files/roms empty after setup). Cloud first: find why voltcap_test_fixture_roms / names=real don't take on the Classic.
- 678l (cloud): cause found - pop529 setup never made the stand-in files (they came from an earlier fixroms500 / qasetup521 run;
  the Classic's QA app was freshly installed). Setup now runs tools/qa/device/standins.sh (run-as fallback) and logs
  "standins=N via=..."; first check in the run log that N >= 30, then the game hook matches. Push standins.sh with pop529.sh.
  Commit: the 678l commit on claude/qa-0672-repair (or newer). Why not the emulator: the trial already makes its own library;
  the Classic's own storage / run-as behaviour is what failed.
- Tests: pop529.sh run <tag> off <53 layouts> OWN, then x1.3; popclip.py, badgecheck, homecut, statuscheck.
- Result:

### HW-20 Achievements page opens on the new unlocks (678m, H12) - DONE on the KONKR (x1.0 + x1.3); touch scroll / reduced motion NOT TESTED
- Device(s): KONKR or RP Nova (batch with HW-12..HW-16 in the same session). Level L1 (QA app only).
- Build: the 678m commit on claude/qa-0672-repair (or newer).
- Why not emulator: the trial has no RetroAchievements account, so no real new unlocks; the page's real height at the
  owner's font scale is the point.
- Tests: a game with fresh unlocks (QA app: play one unlock, or a test-hook pending set) -> open its Achievements page at off
  and font=1.3,density=1.15: NEW UNLOCKS stage in view on open with the focus ring on it, ▼ reaches the controls then the
  first achievement one press each, ▲ back; a game with nothing new still opens on its first achievement (whole); touch
  scroll works; reduced motion unchanged. Ask the owner which screen "Recently Unlocked" meant if it is not this one.
- Result: DONE 17 Nov (live session, KONKR GT78 USB, QA build qa-0.6.73-678o-ci) - text678.sh k678t, new QA hook
  `--ei voltcap_test_achnew 2` (678o): nothing new -> opens on its first achievement (whole), ▼ / ▲ one press each; two marked
  new -> opens on NEW UNLOCKS with the focus ring on the stage, ▼ "View ▾", ▼ the first achievement, ▲ back - one press each,
  x1.0 and x1.3; page text whole (homecut). NOT TESTED: touch scroll, reduced motion, a real RetroAchievements unlock.

### HW-19 AYN Thor dual-screen: Android Home on the lower screen after a top-screen launch (H13) - OPEN (cloud reading done 679b)
30 Dec 2026, AYN Thor (qa-894-f44b47c, docs/qa-evidence/hw-20261230-894/RESULTS.md): NOT TESTED: it needs games started in the owner's real Voltcap; this check was for the QA app only.
30 Dec 2026, AYN Thor (qa-893-00a60a9, docs/qa-evidence/hw-20261230-893/RESULTS.md): NOT TESTED: it needs games started in the owner's real Voltcap; this check was for the QA app only.
- Device(s): AYN Thor (3140972f), USB. Thor NOT with the owner since 17 Nov - never poll / wake; only when he says it is back.
- Level: L2 PRODUCTION READ-ONLY. The isolated QA app blocks every launch (TestHooks.interceptLaunch, update 500), so it
  cannot reproduce this; the OWNER starts the game / app in his real Voltcap himself, Claude only reads dumpsys (no input).
- Why not emulator: two physical displays + the Thor's own secondary home; the emulator trial has one display.
- Tests (docs/claude/THOR_DUAL_SCREEN.md "What HW-19 must capture"): (a) ROM game, layout "Game + info"; (b) Android game
  (Dead Cells) from the app drawer / dock; (c) the same from its library entry with Play; (d) during (a) touch the lower screen,
  then Home. After each: dumpsys activity "Display #1" resumed activity + dumpsys window focus. Expected per the reading:
  (a) companion, (b) secondary home, (c) companion, (d) secondary home below while the game keeps running.
- Result:

### HW-16 Category screen text shown whole (678j, rule 11) - IN PROGRESS (KONKR grid look done; Slides / Stage NOT TESTED)
- Device(s): RP Nova or KONKR (batch with HW-15 / HW-14 / HW-13 / HW-12 in the same session). Level L1 (QA app only).
- Build: commit of update 678j on claude/qa-0672-repair; QA build = assembleDebug of that commit.
- Why not emulator: the trial does not open the category screen's Slides / Stage / card looks or the slide editor; long
  system names need a real screen width and font scale.
- Tests: at off and font=1.3,density=1.15 in the QA app, a category with a long name and no logo picture (e.g. a custom
  category) and one with a logo: Slides (logo box name two lines, name line, last-played line on), Stage (centred name in
  the logo box, name line in the editor), card look (name two lines + game count): whole (wrap / shrink / slide), boxes keep
  their sizes, CATSHELL unchanged (L2 / R2 swaps without a reload); touch + controller.
- Result: 17 Nov (KONKR, qa-0.6.73-678o-ci, text678.sh k678t): the category screen's default grid look, x1.0 PASS (long names
  wrap or slide: "Nintendo Entertainment System", "Sega Mega Drive / Genesis"); x1.3 FAIL only on 'PlayStation' / 'PlayStation 2'
  / '3' / 'Portable' broken inside the word - the known D346 word breaks the owner deferred to v0.6.74 (whole words). NOT TESTED:
  Slides / Stage / card looks, the slide editor, a custom category without a logo, touch.

### HW-15 Save-sync prompts text shown whole (678i, rule 11) - OPEN
- Device(s): RP Nova or KONKR (batch with HW-14 / HW-13 / HW-12 in the same session). Level L1 (QA app only).
- Build: commit of update 678i on claude/qa-0672-repair; QA build = assembleDebug of that commit.
- Why not emulator: the trial has no Google Drive sign-in, so the sync toast, Drive card, sync log and conflict list never show.
- Tests: at off and font=1.3,density=1.15 in the QA app: the sync toast (title + detail, two lines each), the Drive card
  status line, a game row with a long name, the sync log (time column + two-line entries, a "›" entry still opens) and the
  conflict list's long game names: whole (wrap / shrink / slide), rows keep their heights; touch + controller.
- Result: NOT TESTED 17 Nov - the QA app on the KONKR has no Google Drive sign-in (the QA OAuth client is an owner action).

### HW-14 Settings text shown whole (678h, rule 11) - IN PROGRESS (KONKR: search + 3 pages PASS; sub-pages NOT TESTED)
- Device(s): RP Nova or KONKR (batch with HW-13 / HW-12 / HW-1 / HW-9 in the same session). Level L1 (QA app only).
- Build: commit of update 678h on claude/qa-0672-repair; QA build = assembleDebug of that commit.
- Why not emulator: the trial does not open Settings pages; long titles / theme names need a real screen width and font scale.
- Tests: at off and font=1.3,density=1.15 in the QA app: Settings search (type "theme") - each result label + section path
  whole; a group page title + a sub-page title whole; Themes: theme captions (two lines, grid rows even) + the strip line
  under the picker whole; Scene picker tab captions whole; Artwork > ScreenScraper look-up lines whole; Music > custom track
  name whole; RetroAchievements cards (game name, console line, latest unlock, stat tiles) whole. Rows keep their heights
  while D-pad focus moves; touch + controller.
- Result: 17 Nov (KONKR, qa-0.6.73-678o-ci, text678.sh k678t, homecut on the page dumps): Settings search "theme" (labels +
  section paths), the Theme page (and two ▼), Achievements and Categories pages - every text whole at x1.0 and x1.3. NOT TESTED:
  theme captions grid, Scene picker tabs, ScreenScraper look-up lines, Music custom track, RetroAchievements cards (no account).

### HW-13 Save Vault text shown whole (678g, rule 11) - IN PROGRESS (KONKR fixture view PASS; "Not connected" NOT TESTED)
- Device(s): RP Nova or KONKR (batch with HW-12 / HW-1 / HW-9 in the same session). Level L1 (QA app only, no real saves).
- Build: commit of update 678g on claude/qa-0672-repair; QA build = assembleDebug of that commit.
- Why not emulator: the trial does not open the Save Vault; a long name / place needs a real screen width and font scale.
- Tests: open Saves (QA app, Drive not connected and with the vault fixture) at off and font=1.3,density=1.15: header name +
  count line whole, "Not connected" + problem text whole, save rows one line each (a long one slides), info bar name /
  state / date whole, Browse saves label whole; rows keep their heights (no jump while moving D-pad focus); touch + controller.
- Result: 17 Nov (KONKR, qa-0.6.73-678o-ci, text678.sh k678t, vault fixture, display only): header + count line, the button
  row, console heading, tiles and the info bar (name / console · saves · place / date) whole at x1.0 and x1.3, two ▼ steps
  (homecut PASS). NOT TESTED: the "Not connected" / problem text, Browse saves, touch.

### HW-12 Banner game window text shown whole (678e, rule 11) - DONE on the KONKR (x1.0 + x1.3)
- Device(s): RP Nova or KONKR (any USB handheld; batch with HW-1 / HW-9 in the same session). Level L1 (QA app only).
- Build: commit of update 678e on claude/qa-0672-repair; QA build = assembleDebug of that commit.
- Why not emulator: R26 needs the popup gate on hardware; the emulator trial runs the layouts' OWN style only, not Banner.
- Tests: popclip.sh <tag> "SHELF COVERDETAILS" "BANNER" "<game with a long name + story>" at off and font=1.3,density=1.15,
  then popclip.py (all six grades PASS); look at the Story page (More pill on a cut story), Options rows, achievement rows
  (opened = whole description) and the saves chip. Popup style restored by the snapshot.
- Result: 17 Nov (KONKR, live session). Before (qa-0.6.73-678n-ci, kb678n10 x1.0): COVERDETAILS geometry FAIL - the saves chip
  ("Save sync is not set up", 18 dp) and the L1 / R1 hints (17 dp) are tap targets under 24 dp; SHELF INFRA (the fresh QA app's
  first-run prompts took the first A). Fixed in 678o (24 dp touch boxes, drawn pills unchanged, BannerTouch678oTest). After
  (qa-0.6.73-678o-ci): kb678o10 x1.0 + kb678o13 x1.3, SHELF + COVERDETAILS: open / geometry / visual / focus / buttons / settle /
  readability / glyphs / rapid PASS; hierarchy FAIL on both - the window's corner X ("Close") reads before Play. Owner / rule
  decision (owner_actions): treat a corner close as chrome (like the Back hint) or move it.
- Owner 17 Nov (D351): keep the X in the corner - a separate corner-close control, not part of the action order; Play stays the
  first action and the first focus. popclip.py (678p) leaves a Back / Close off Play's row out of the first-action order; the
  kb678o10 / kb678o13 runs re-graded: SHELF + COVERDETAILS Banner all categories PASS at both scales.

### HW-10 v0.6.74 "Open on screen" (branch claude/v0674-screen-shortcut) - THOR DONE 16 Nov
- Thor 16 Nov (L1, owner's HARDWARE TESTING AUTHORIZATION; supervised launch window 676n - qa_allow_app_launch, Clock only,
  10 min, plain-app path only): drawer touch long-press -> "Open on screen"; Clock Bottom -> really opened on display 4 (bottom),
  Top -> display 0 (top); picker shows the saved choice; restored to Follow default. Android game (Call of Duty): game picker
  (Top / Bottom / Follow default + Screen layouts...) shown, nothing changed, nothing launched. Clock closed (its notification
  prompt left unanswered), window file removed, QA app stopped. Still to do: single-screen regression on the Nova, the
  second-screen dock menu once built.
- How to open the drawer in the QA app: Cube home (voltcap_test_layout CUBE) ▼ ▼ A on "Apps", or Tile home's bar.


### HW-11 Cube facet status bar (branch claude/cube-statusbar-facet) - APPROVED (owner, option C); Thor DONE, Nova running
- Thor 16 Nov x1.0 + x1.3 (676q, CI 2146018): facet with the controller icon (QA app hides the built-in pad by default -
  "Hide the handheld's own controls"; production shows it), hints whole and on screen, cover flow kept (D338). Nova full gates
  r676x13 / r676x10 on the candidate 676r running.

## Hardware session 16 Nov (running): RP Nova d3641c41 via the owner's work laptop (msi, C:\VoltcapQA bundle, QA build
8bd5e4a cloud debug key 4d133dde; old QA app 0.6.68 removed with the owner's OK). Nova = 4:3, 1280x960 @ 320 dpi (640x480 dp).
Results (build 8bd5e4a, QA app): x1.0 n675c **53/53 PASS**; x1.3 n675d **49/53** - FAIL Record crate (More: facts dropped,
empty band), Pocket ribbon (More: labels CONSOL / TROPHI cut), Storage boxes (Details: a title laid out 1 px high), Cube (first A).
All restored (snapshot diff=0, fatal=0). Pickup recordings pkn675 (x1.0, 14 layouts: Shelf, Case stacks, Storage, Cube, TV, Crate, Card binder, Console stack, Box,
Rental shop, Case flow, Disc station, Cover details, Memory card): window opened every time, fatal=0, frames.py (cloud ffmpeg 6;
the laptop VM's ffmpeg 4.4 gives INFRA) **14/14 PASS - no flash, no black frame**.
Frame pacing perf514 (gfxinfo, display 60 Hz mode): Game shelf steps 90th 10 ms / 99th 42 ms, janky 1.7 %; burst 99th 61 ms, 2.8 %;
window open / close 99th 13 ms, 0.6 %. Disc station 10 / 42 ms 1.4 %; burst 48 ms 3.3 %; window 24 ms 0.7 %. Tile home 13 / 69 ms
2.7 %; burst 16 / 57 ms 5.0 %; window 25 ms 1.2 %. No baseline on this device; single hitches (42-69 ms) while stepping - watch.
Not tested on the Nova: sound effects (no automated check - needs the owner's ear), the Record crate checklist (HW-2), the
category-switch recording (catswitch), one-press logs (focus / rapid / shoulder steps of the popup gate passed). Odin 2 Portal (home PC): QA app 8bd5e4a installed, gate started then stopped at the owner's
request (restored, fatal=0) - can run when the home PC is used again.

## Next hardware session (batched) - 16 Nov (owner: KONKR + other handhelds; waits for "devices ready")
1. Identify every USB handheld (serial, model, Android, screen, dpi; USB not wireless - CLAUDE.md device rule). QA app only.
2. One QA build of the newest dev commit on each; register it in tools/qa/builds.json. Push the newest tools/qa/device scripts
   too (675o: popclip.sh / shelfpages529.sh read dumps in plain ASCII - the emulator's grep missed keys in dumps holding "›").
3. Full popup gates x1.0 + x1.3 on each device (two at a time, ~50 min each): closes HW-1 for those devices, HW-5, HW-6.
4. Record crate checklist (HW-2) and Cube first press (HW-4) on the KONKR; controller / onepress / animation checks where
   the device differs (screen size, controller).
4b. HW-7 (5 min, KONKR): Spotify screen + player (675l) and notifications panel (675m) long names - look only, no account change.
5. Restore every device (snapshot diff=0, fatal=0), push results, update releases.json gates.
Flip 2 (unavailable): its 15 Nov gates stay HISTORICAL evidence for v0.6.73 (owner 16 Nov); its own session (popup gates on
the newest build + the charging reproduction, HW-3) waits until it is back.

### HW-8 Hide navigation bar on other handhelds (676b) - OPEN
- KONKR, RP Classic (Retroid, should match the Nova), AYN Thor / Odin (own hide_nav_bar 0 and 1 - never changed by us), any stock-Android
  phone with 3-button nav. QA app only: `sh /data/local/tmp/navbar676.sh <tag>` (read-only; the swipe step only with SWIPE=1 and
  never where the owner's Voltcap is the home app). PASS = SecondaryHomeHandle0 / NavigationBar0 not visible in every Voltcap state
  with Hide nav bar on; with the test hook off, the bar follows the device's own rules.
- Nova 16 Nov: before (675r) pill in 12/12 Voltcap states; after (676) 0/14. Pending on the next build: re-run the same.
- KONKR 17 Nov (qa-0.6.73-678o2-ci, navbar676 k678nav, gesture navigation): NavigationBar0 / SecondaryHomeHandle0 not visible in
  12 / 12 Voltcap states (startup, popup open / moved / closed, R1, START, L2 / R2, back from another app, setting on again); the
  setting off (test hook) asks for the bar and gesture mode draws none (device rule). Swipe NOT TESTED (the owner's Voltcap is the
  home app). KONKR PASS.
- Thor 16 Nov (676n): 13/13 steps no pill (NavigationBar0 / SecondaryHomeHandle0 hidden); swipe NOT TESTED (owner's Voltcap is
  home). Thor's own hide_nav_bar=1 keeps the bar hidden with the app's setting off too (device rule, not ours). The script's
  guard first aborted on the Thor (D341, DroidDeck's window on another display) - fixed 676o.

### HW-9 Badge lane on small screens (676a) - IN PROGRESS (Nova PASS; KONKR run 17 Nov - one spacing finding; RP Classic open)
- KONKR, RP Classic, Nova at x1.0 + x1.3: pop529 "CUBE GRID TILES CLASSIC SHELF STACKS" then `badgecheck.py <run>/qa_clip` (R27).
- Nova x1.3 676: collisions 25/25 PASS; Grid chip text was clipped inside its pill (pre-existing) - fixed in 676c, text check needs
  the 676c build's dumps (needW / boxW).
- KONKR 17 Nov (qa-0.6.73-678n-ci, all 53 layouts' dumps of k678n10): strict badgecheck 233 / 282 PASS. The 49 FAILs: scaled /
  turned / scrolled tiles the checker reads as cut (Cube side covers, Consoles' turned side card, Hero tiles / Dashboard scaled
  tiles, Panels' tile scrolled off the edge - the kind listed for review on the Nova) and two real ones: Twin icons - console
  and progress badges 4 dp apart on the small tile at x1.0 and 4.7 dp on the big card at x1.3 (kc678o13; rule 6 dp, D352);
  Magazine - the console badge over '2 games' in one transient step. Channel x1.3 (the count under a two-line name) fixed in
  678o (D350) and PASS on the KONKR (kc678o13).

### HW-7 RP Nova x1.3 re-test of the 4 Nova FAILs - DONE (n675r13 + n676x13: all four PASS; x1.0 n675r10 4/4 PASS)
- Device: RP Nova d3641c41 (via the owner's laptop) or any 4:3 / 640x480 dp handheld. After the fixes in HANDOFF "FIRST".
- Tests: pop529.sh run <tag> font=1.3,density=1.15 "CRATE POCKET_RIBBON STORAGE CUBE" OWN, then popclip.py.

### HW-1 Full popup gates on 674n (x1.0 + x1.3, both handhelds) - KONKR DONE 17 Nov (52 / 53 + 53 / 53 after the Channel fix); Flip 2 unavailable
- Device(s): Flip 2, KONKR.
- Build: c7ad53a7 (674n code = cf629e2e) - QA build installed on both 15 Nov 21:24.
- Why not emulator: the 53-layout gate's PASS needs real GPU / panel / controller; emulator evidence does not count.
- Tests: Flip 2 x1.0 `f674o`, KONKR x1.3 `k674n` (running 15 Nov from 21:28); then Flip 2 x1.3 and KONKR x1.0 on the same build
  to confirm the 674n fixes (Side menu Save sync, Bar arrows) and 674m glyphs (Arcade, Pocket ribbon).
- Result so far: Flip 2 x1.3 f674k (674k) 52/53 - Bar ◀; Flip 2 x1.0 f674o (674n) 52/53 - Side status line; KONKR x1.0 k674m (674k)
  51/53 - Arcade, Side; KONKR x1.3 k674n (674n) 51/53 - Library R2, Spot START. All five fixed in code since (674m-675e): a full
  re-run of all four on the newest build closes this request.
- 17 Nov KONKR (USB, live session, QA build qa-0.6.73-678n-ci = 678n): x1.0 k678n10 52 / 53 PASS - TV room rapid A B A B left the
  window open (D333, cause traced, HW-5); x1.3 k678n13 52 / 53 PASS - Channel: the achievement count under the focused name's
  second line (readability) -> 678o fix (D350) passed kc678o13 but made Compose never idle on Channel (CI robo tests) -
  reverted in 678q: Channel x1.3 count under a two-line name is a known v0.6.74 item.
- RC (17 Nov): qa-0.6.73-rc-91b1ac3-ci full x1.0 krc10 53/53 PASS (incl. TV rapid); final RC qa-0.6.73-rc-be8865c-ci krcq10
  CHAN / TWIN_ICONS / CRATE / TV / CARDS / BOX 6/6 PASS.
  Arcade, Side, Library, Spot, Bar, Pocket ribbon PASS at both scales (the k674 FAILs are gone). Owner review sheet:
  "C:\Users\User\Claude outputs\live678n\KONKR_popups_678n_review.pdf" (both scales, every layout). Flip 2: unavailable.

### HW-2 Record crate x1.3 vertical menu - verification checklist - DONE on the KONKR 17 Nov (all items PASS after the D333 fix)
- Device(s): Flip 2 + KONKR (x1.0 and x1.3).
- Build: latest dev commit.
- Why not emulator: owner's checklist is about real D-pad / focus timing on the handhelds.
- Tests: every action incl. MORE reachable by D-pad; MORE once, last, no dots; More open / close restores focus; rapid A/B
  reliable; nothing clipped at x1.0 / x1.3; menu never changes size while navigating. (Visual design APPROVED by the owner 15 Nov.)
- 17 Nov KONKR (qa-0.6.73-678o-ci, new tools/qa/device/crate678.sh + tools/qa/tools/crate678.py, run k678c2): x1.0 (one row) and
  x1.3 (vertical menu): every key one size in every step (PASS), PLAY -> SLEEVE NOTES -> INSPECT -> MORE one press each (PASS),
  MORE opens its page and B comes back with the focus on MORE (PASS), B closes (PASS), nothing clipped (popup gates k678n10 /
  k678n13 CRATE all PASS); rapid A B A B at 250 ms: 9 / 10 closed at x1.0 and at x1.3, no launch - FAIL (D333 / HW-5 cause).
- After the D333 fix (qa-0.6.73-678p-ci, k678p_crate): every item PASS at x1.0 and x1.3, rapid 10 / 10 at each scale.

### HW-3 Flip 2 charging sparkle - replaced by HW-124 (update 927 has the fix, wider than the old 674i patch)
- Device(s): Flip 2. Why not emulator: OEM charging switch (`input_suspend`) behaviour.
- The 674i patch is NOT on the dev line, never installed, never tested (branch claude/charge-loop-674i, docs/claude/patches/).
- Evidence conflict (owner 16 Nov): the owner saw the battery drop to ~78 %, charge back to 80 % and the sparkle only at
  80 % - one cycle, not a loop. The 15 Nov 20:20 log showed production's limit toggling `input_suspend` every 1-2 s at 79-80 %.
- Next, when the Flip 2 is back: read-only reproduction first (production Voltcap as it is, plugged in near 80 %, 15 min:
  logcat + battery state + whether the sparkle shows more than once). Only if it loops: apply the patch to a QA build and one
  supervised test with production's limit off (owner's step). If it does not loop: close the patch as not needed.

### HW-4 Cube first A on KONKR x1.3; L2 / R2 fact 0 px - DONE (popup gate) / onepress NOT TESTED
- Device(s): KONKR. Build: latest. Tests: popclip gate CUBE at x1.3 + onepress.
- 17 Nov k678n13 (qa-0.6.73-678n-ci, x1.3): CUBE all popup-gate categories PASS - the first A opened the window (no "first A
  opened nothing"). NOT TESTED: the L2 / R2 fact width on its own, vqa onepress.

### HW-5 Rapid A/B leaves a window open once (Cards, Crate, TV) - DONE 17 Nov (D333 fixed in 678p, 60/60 rounds closed on the KONKR)
- Device(s): KONKR + Flip 2. 674k gates (f674k, k674m) had no rapid FAIL; keep watching in HW-1 runs before closing.
- 17 Nov KONKR: TV room k678n10 (1 / 1), then crate678.sh 10-round runs: Record crate x1.0 1 / 10, x1.3 1 / 10, TV x1.0 1 / 10
  left the window open (no launch ever). Every failing round's VoltcapQA trace is the same: A opens; B closes (fly-back); the
  second A lands on the closing window ("win reopen on press"); the window finishes closing with reopen=true and a new window is
  opened a frame later; the last B reaches NO window and not the home (no winkey / key / "home B" line) - it falls in the swap
  between the closing dialog and the reopened one. Proposed fix (cloud): reopen in place (keep the same dialog window and replay
  its opening) so no key can fall between two windows; regression = crate678.sh 10 rounds on Crate + TV, x1.0 + x1.3.
- 678p (reopen in place, qa-0.6.73-678p-ci, crate678.sh k678p_*): Record crate x1.0 10/10 + x1.3 10/10, TV room x1.0 10/10 + x1.3
  10/10, Cardboard box x1.0 10/10, Card binder x1.0 10/10 closed - 60 / 60, no launch (before: ~1 in 10 left open).

### HW-6 Spot START glyph re-measure with the key box (675e, D-674o-1) - KONKR PASS 17 Nov; Flip 2 NOT TESTED
- Device(s): KONKR (x1.3, where k674n read dy +3 px) + Flip 2 x1.0. Build: 675e or later (QA app).
- Why not emulator: the reading came from the KONKR's real panel and backdrop at x1.3; emulator evidence never closes it.
- Tests: popclip / navclip on SPOTLIGHT home with QA traces; glyphcheck on the run folder - START / SELECT / A / X / Y must read
  source "InkGlyph+key" and PASS (limits unchanged, max(1.5 px, 5 %)); look at the crops of anything over 4 %.

- Result 17 Nov evening (KONKR, QA build qa-679c-e4669b9-ci, pop529 k679p13 x1.3): SPOT popup gate all columns PASS incl. glyphs (START / SELECT / A / X / Y) - PASS on the KONKR; Flip 2 x1.0 NOT TESTED (device unavailable).
### HW-7 Spotify screen + player: long names shown whole (675l, rule 11) - OPEN
- Device(s): KONKR (960x640, the narrowest), x1.0 + x1.3. Build: 675l or later (QA app). Only if the QA app is already signed
  in to Spotify or shows its lists without an account; never sign in with the owner's account for this.
- Why not emulator: the emulator has no Spotify session; row heights / slide speed are judged on the real panel.
- Tests: a playlist / album / track with a long name and long artist line: the name wraps to 2 lines, shrinks, then slides
  (never "…"); list rows keep their height when the artist line is one line; D-pad focus moves row to row without jumps.
- 675m extension: notifications panel (R1 pull-down) with a long app name, a long notification title and a long two-line text,
  a running background task and the charge-limit pill: wrap / shrink / slide, never "…"; rows keep their height; D-pad ▶ / ◀
  still steps between a notification and its ✕ (D26). Use notifications the QA app can already see; post none from other apps.
- 677a extension (commit: the 677a cloud run's): the post-game session card (return from a game with a long name, a session
  with achievements and a milestone) and the status-bar session note: wrap / shrink / slide, never "…"; the card keeps its
  height for a short name; the note slides inside its 320 dp and stops after 30 s idle. Emulator can't play a real game session.

### HW-29 v0.7.0 review fixes + HW-28 completion (owner 25 Nov 15:35) - DONE 25 Nov (x1.0 walk not run)
Results (QA builds qa-682bb ... qa-682bh): fix check PASS both; stress captured both; popup gate 28 x 2 scales PASS both after
D397; HW-28 walk x1.3 PASS both (0 launches, confirmations cancelled, Play in place); upgrade v0.6.73 -> v0.7.0 and the
persistence walk 0 changes both; simulated-tuner walk + R1 Heat guard tile PASS both. See docs/claude/AUDIT_0.7.0.md.
Still open: the HW-28 walk at x1.0 (`sh qachain.sh run TAG off 4 "<28 layouts>"`, output to /data/local/tmp).
(Original plan below.)
QA app qa682bb (`6f6fd73`), both handhelds over USB, Level 1. In this order (each run <= 15 min; qachain.sh batches):
1. Fix check + targeted preview: `GAL_NAV=0 sh p2review.sh gallery TAG off|font=1.3 "GREENCORE DISCS CAMERA BOX"` on both, and
   `APP_PKG=... sh p2review.sh appcat TAG font=1.3` (Categories / Collections after); compare with the gallery (m/k13, m/r13,
   kac13x / rac13x); playplace_hw.py on the new dumps.
2. Stress section: `GAL_FIX="names=long,art=none,meta=real" GAL_PICK="achmix n=120 " sh p2review.sh gallery TAG font=1.3
   "GREENCORE DISCS CAMERA BOX CLASSIC CINEMA POCKET ARTLIB"` on both (long names, no art, 120 achievements, narrow at x1.3).
3. HW-28 popup gate: `sh qachain.sh pop TAG off|font=1.3 8 "<28 layouts>"` on both - CHAN CIRCUIT TIMELINE HERO HERO_TILES MEMCARD
   BOX FILESELECT CASEFLOW ORBIT AIRY BUBBLES CAMERA PANELS SHOP GREENCORE ARTLIB CROSS LIVE CUSTOM POCKET_CLASSIC POCKET_RIBBON
   POCKET TILES GRID NIGHT BLADES DISCS; grade popclip.py.
4. HW-28 functional walk: `sh qachain.sh run TAG font=1.3 4 "<28 layouts>"` on both (opened achievement, 120 list, armed
   destructive row, Motion Off walk, close / reopen, 0 launches).
