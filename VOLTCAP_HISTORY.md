# VoltCap: everything done so far

Made on 1 January 2027 from the project's own records: the commit history of every branch, `SUMMARY.md`, `HANDOVER.md`, `FEATURES.md`, the release notes and the GitHub releases.

**What "checked" means here.** This is a read-through of the records, mainly each update's headline. The app was not built, run or re-tested for this report, and the code behind each claim was not audited.

## At a glance

| | |
|---|---|
| What it is | Android game launcher for handhelds (AYN Thor, Odin 2 Portal, Retroid, KONKR, phones). Kotlin + Jetpack Compose. |
| Latest published release | **v0.7.2** (26 December 2026), updates up to 834 |
| GitHub releases | 76 published, from v0.4.0 (12 October) to v0.7.2 |
| Newest work | **Update 935** on `claude/volt-iq-museum`: a test build, not released, not merged into `main` |
| Highest update number | 935 (numbers are not continuous, see "Gaps") |

## What VoltCap does today

**Library and launching**
- ROM folders, installed Android games, Steam games and imports from other frontends in one list; multi-disc games merged.
- Categories by console, collections and smart categories, play status, search, sorting, Recomps category.
- Play time and last played, synced between devices; per-game emulator, profile and screen layout.
- BIOS Manager: finds BIOS files by content, reports missing or wrong ones, builds a tidy folder, exports and imports.

**Home layouts**
- More than 50 layouts: classic Voltcap row, carousels, grids, TV room, dashboard, side and cross menus, case stacks, shelf, record crate, disc station, Cardboard box, console-inspired menus and more.
- Their own game windows and Details / Achievements / Options pages, L1 and R1 panels, Edit Home, Layout Studio.

**Real-looking games**
- Covers, cases, cartridges, cards and discs per console: they turn, open, and show backs, spines and connectors.
- Photo-based cartridge templates, real label scans, your own art packs and shells, Save Vault cards.

**Look and sound**
- 100+ animated themes, own wallpaper, interface styles, icon styles, status bar designed per layout, console badges.
- Background music, UI sounds, Spotify and other players, lyrics, visualizers.

**Achievements and saves**
- RetroAchievements and Steam achievements: one achievements page, unlock animations, badge walls, recaps.
- Save Vault and memory cards, Google Drive save sync (saves only, never save states).

**Second screen**
- Art, details, achievements, music, folders, dock, widgets, mixer. Per-layout second-screen halves and three modes are on the unreleased line.

**Device**
- Power tiers, AutoTDP, underclock, fan, heat guard, 80 % charge limit, controller lights, volume mixer, performance overlay.

## How it got here

The update numbers and dates are the project's own.

### Updates 1 to 143 (up to 12 October): the foundation
Only partly recorded: there are no commits for these. `FEATURES.md` (written at update 43, 6 October) shows that the library, many layouts, themes, RetroAchievements, Save Vault, the second screen, the mascot and power controls already existed by then. `HANDOVER.md` covers the later part (about 117 to 143): second-screen games page, spines, art packs, mixer.

### Updates 144 to 199 (from 12 October): shelf of real games
72-bug sweep and one signing key; Disc station, Twin layouts, Record crate, Card binder; 3D cartridges and cases that open; Pocket layouts; battery saver.

### Updates 200 to 299: physical media and polish
Every piece repaired to look the same everywhere; real labels, backs, connectors and case sizes; Save Vault colours and Inspect; save sync fixes; Cube menu; achievement and game-window work; many controller fixes.

### Updates 300 to 364 (to 28 October): case art, performance, new layouts
Correct cartridge types, full-scan cases and spines; long run of 3D performance and spine fixes (317 to 317z); first start redone, profiles and PINs; seven console-inspired layouts; Arcade cabinets; the QA tool system; Thor and RP Classic passes.

### Updates 365 to 450 (late October to early November): QA and release discipline
Category switching no longer reloads the layout; Cardboard box rebuilt; every layout got its own popups; rapid A/B no longer launches games by accident; Play Protect block removed from the standard APK; AutoTDP audit; charge-stop fix. Releases v0.6.52 to v0.6.65.

### Updates 451 to 530: measured media, stability, isolation
Photo-made cartridges; popup geometry gate; category and colour stutter causes found and fixed; a Panel dashboard freeze fixed; a separate QA app so testing can't touch your real Voltcap; ScreenScraper and IGDB through VoltCap's own service; console badges in three looks; Smart Fill artwork; Connected Ignition profile picker work. Releases v0.6.67 to v0.6.70.

### Updates 672 to 771 (mid to late November): whole text and native pages
Long sweep so nothing is cut off with "..."; same-size popup buttons; Record crate vertical menu; each layout's own pages ("native pages"); Recomps category and R1 Focus position; touch size, TalkBack and contrast work. Releases v0.6.71 to v0.7.0.

### Updates 772 to 817 (end of November to 3 December): v0.7.1
Smart Artwork fallback, performance controls on the game being played, Status Bar 2.0 replacing the old bar, many hardware re-runs on KONKR and RP Classic, native Switch runtimes, tuner safety fixes.

### Updates 818 to 834 (23 to 25 December): v0.7.2
BIOS Manager, Steam achievements for DroidDeck games, new unlock animations, smoother movement, tidied Settings, sharper covers, a text-field crash fixed after testing on the Flip 2.

### Updates 835 to 935 (27 December to 1 January): not released yet
- **Second-screen line (835 to 850):** a second-screen half for each layout, lower-screen companions, three second-screen modes, windows that follow the layout's look.
- **Main test line (835 to 934):** realistic cartridge labels and shapes as standard, real case and box sides, light-theme readability, new achievement page, simple settings and "Easy to see", better first start, Volt IQ recommendations, a museum, play calendar with streak, PS5 / PS4 games from PXPlay, 80 % charge-limit wake fix.
- **935:** both lines joined into one test build.

## Where things stand

- **Published:** v0.7.2. `main` matches it (update 834).
- **Waiting:** update 935 is a test build. No release, no pull request, and the joined build has not been tried on a handheld (its own note, HW-130).
- **Defects:** the newest branch's defect list (`tools/qa/defects.json`) has 1,029 entries. Many are verified or fixed; a number are still open, or fixed in code and waiting for a hardware check.
- **Hardware checks:** queued in `docs/claude/HARDWARE_QA_QUEUE.md`.
- Update 935's own note says a handheld check is still needed, and releasing or merging to `main` needs your approval.

## Gaps in the records

- Updates 1 to 143 have no commit history (see above).
- Some numbers have no entry of their own; the largest run is 530 to 671. A few are folded into a combined commit (for example 900 + 901). For most of the rest the records don't say why.
- From 835 two branches counted at the same time, so the same number can mean two different updates. The list below labels them.
- `README.md` and `FEATURES.md` are out of date ("over 25 layouts", "as of update 43").

## Releases

| Version | Published |
|---|---|
| v0.7.2 | 2026-12-26 |
| v0.7.1 | 2026-12-04 |
| v0.7.0 | 2026-11-26 |
| v0.6.73 | 2026-11-17 |
| v0.6.72 | 2026-11-15 |
| v0.6.71 | 2026-11-13 |
| v0.6.70 | 2026-11-11 |
| v0.6.69 | 2026-11-10 |
| v0.6.68 | 2026-11-09 |
| v0.6.67 | 2026-11-04 |
| v0.6.65 | 2026-11-01 |
| v0.6.64 | 2026-10-30 |
| v0.6.63 | 2026-10-30 |
| v0.6.62 | 2026-10-30 |
| v0.6.61 | 2026-10-30 |
| v0.6.60 | 2026-10-30 |
| v0.6.59 | 2026-10-29 |
| v0.6.58 | 2026-10-29 |
| v0.6.57 | 2026-10-29 |
| v0.6.56 | 2026-10-29 |
| v0.6.55 | 2026-10-28 |
| v0.6.54 | 2026-10-28 |
| v0.6.53 | 2026-10-28 |
| v0.6.52 | 2026-10-28 |
| v0.6.51 | 2026-10-28 |
| v0.6.50 | 2026-10-28 |
| v0.6.49 | 2026-10-28 |
| v0.6.48 | 2026-10-28 |
| v0.6.47 | 2026-10-28 |
| v0.6.46 | 2026-10-27 |
| v0.6.45 | 2026-10-26 |
| v0.6.44 | 2026-10-26 |
| v0.6.43 | 2026-10-26 |
| v0.6.42 | 2026-10-26 |
| v0.6.41 | 2026-10-25 |
| v0.6.40 | 2026-10-24 |
| v0.6.38 | 2026-10-23 |
| v0.6.37 | 2026-10-23 |
| v0.6.36 | 2026-10-23 |
| v0.6.34 | 2026-10-22 |
| v0.6.33 | 2026-10-22 |
| v0.6.32 | 2026-10-22 |
| v0.6.31 | 2026-10-22 |
| v0.6.30 | 2026-10-22 |
| v0.6.29 | 2026-10-22 |
| v0.6.28 | 2026-10-22 |
| v0.6.27 | 2026-10-21 |
| v0.6.26 | 2026-10-21 |
| v0.6.25 | 2026-10-21 |
| v0.6.24 | 2026-10-21 |
| v0.6.23 | 2026-10-21 |
| v0.6.22 | 2026-10-21 |
| v0.6.21 | 2026-10-20 |
| v0.6.20 | 2026-10-20 |
| v0.6.19 | 2026-10-20 |
| v0.6.18 | 2026-10-20 |
| v0.6.17 | 2026-10-19 |
| v0.6.16 | 2026-10-19 |
| v0.6.15 | 2026-10-19 |
| v0.6.14 | 2026-10-19 |
| v0.6.13 | 2026-10-19 |
| v0.6.12 | 2026-10-18 |
| v0.6.11 | 2026-10-18 |
| v0.6.10 | 2026-10-18 |
| v0.6.9 | 2026-10-18 |
| v0.6.8 | 2026-10-16 |
| v0.6.7 | 2026-10-16 |
| v0.6.6 | 2026-10-16 |
| v0.6.5 | 2026-10-16 |
| v0.6.4 | 2026-10-15 |
| v0.6.3 | 2026-10-15 |
| v0.6.2 | 2026-10-15 |
| v0.6.1 | 2026-10-14 |
| v0.6.0 | 2026-10-14 |
| v0.5.0 | 2026-10-14 |
| v0.4.0 | 2026-10-12 |

## Every recorded update, in order

One line per update, taken from its commit or summary heading. Dates are the first commit's. Labels: **[second-screen line]** and **[unreleased]** are not in `main`.

- **28**: Oct 2026: after an interruption (Cowork timed out 28 Oct) read COWORK_HANDOFF.md first: current branch / commits / release
- **144** (2026-10-12): full bug check (72 fixes), row glide, cases one height, slimmer Settings, one signing key
- **145** (2026-10-12): release build starts again, Google Drive at first start, case fixes, shimmer while idle
- **146** (2026-10-12): five new layouts, banner game page, receding row, wide first game scrolls, layout backgrounds, privacy policy
- **147** (2026-10-12): disc station, everything-at-once scraping, grey 3D cases fixed, apps on cartridges, real-shape spines, PIN/QR at first start, disc-loader case views
- **149** (2026-10-12): search jumps to settings, tidier layout options, animated covers on, offline clips, automatic Drive backup, what's new, fuller problem reports
- **151** (2026-10-12): 3D depth, throw-in launch animation, save vault matching, new timeline, layout fixes
- **152** (2026-10-12): animated covers rest while moving, save vault label, timeline shade, disc station logo
- **153** (2026-10-12): disc station never black, voltcap row name next to the category
- **154** (2026-10-12): disc station cd player, calm background, disc drops in at play, covers shown whole
- **155** (2026-10-12): hide nav bar right way round on retroid, volume mixer no longer stuck
- **156** (2026-10-12): every layout goes round at the end, art in at once, next categories ready
- **157** (2026-10-13): one shared decode per game picture, art in at once when moving quickly
- **158** (2026-10-13): Twin desk, Twin icons, Hero tiles, Record crate, Card binder, Lobby theme, picked game faces you
- **159** (2026-10-13): carousel art size, Disc station CDs for cartridge games, Case stacks carousel and no dark room, 158 layout fixes
- **162** (2026-10-13): carousel as a physical collection, inspect animation, presets up to date
- **163** (2026-10-13): full animations on Lite, 3D models turn all the way round, R1 3D shows the real cartridge
- **164** (2026-10-13): each cartridge kind a look of its own, the inspect turn on Lite
- **165** (2026-10-13): no dark blocks beside the turned games in the carousel
- **166** (2026-10-13): 3D pieces all the way round, cartridges in the 3D looks, real-sized cases, baked Cross menu logos
- **168** (2026-10-13): volume mixer on the Pocket Classic, lists in the Cross menu, cases with their media in the 3D carousel views
- **169** (2026-10-13): cartridge templates without makers' marks, Steam / Android cases in the cover's shape, case templates on 3D cases, art pack download progress
- **170** (2026-10-13): printed backs on the 3D cases from the template pack
- **171** (2026-10-13): no double band on box-scan covers, Tile look in the Library panel, media only on the game you're on, slimmer Steam / Android cases
- **172** (2026-10-13): the real cartridge beside the 3D case, not inside a drawn one
- **173** (2026-10-13): bug check fixes - media matched to the case, app icons on cases and cartridges, nothing over the tool strip
- **174** (2026-10-13): D-pad and Tile look through every layout, Endless without repeats, case with media centred
- **181** (2026-10-13): Pocket classic and Pocket ribbon layouts; animated covers only on the game you're on
- **182** (2026-10-14): calmer game start, Achievements column with comments, Pocket layouts bigger with a home strip, second screen reachable, playtime sync, art scraping
- **183** (2026-10-14): art first (details wait), livelier carousel stage, bigger spread-out games, Endless on, 3D off for cases, Pocket fixes
- **184** (2026-10-14): Pocket layouts follow the game look, carousel spacing and floor light, Pocket top bar
- **185** (2026-10-14): carousel gap on its own, categories remember their game, Undo in R1, background work panel, games inside a console as Tiles
- **186** (2026-10-14): cases not cut off and bigger when opened, real-looking cases, R1 Background tile, swipeable Undo, details not re-asked each start
- **187** (2026-10-14): battery saver (low battery, Android Battery Saver, rest while a game has the controller) with a one-time note and an R1 tile; carousel stage in the game's colours; Box flow sway; Pocket ribbon glow; Pocket classic top screen shows the game while browsing
- **188** (2026-10-14): second screen dims when unused (also during a game); crash fix (animated covers list); PlayStation cases with the black ridge, not cut off, back fitted; bigger opened cases; game list read at start-up; battery saver rests only while a game runs; intro fits the screen; settings jump highlight fixed
- **189** (2026-10-14): cases open in the game window (lid swings open, disc/cartridge comes out; jewel, keep, card cases, boxes); realistic disc undersides per format; new second-screen Game art look (floating pills and dock); dimmed second screen stays usable (art greyscale, rest dimmed); stick lights off with the screen
- **191** (2026-10-14): real game cases per console and region, opening cardboard boxes, Xbox discs on the left, fix disc turning into a cartridge
- **192** (2026-10-14): fix crash when turning a cartridge (hardware bitmap pixel read)
- **193** (2026-10-14): Voltcap shortcuts in the second screen's dock, cases with real opening edges
- **194** (2026-10-14): page arrows on the second screen, PlayStation cover whole in its jewel case
- **195** (2026-10-14): cartridge collection (any game on any shell), second-screen folders follow the main screen, edge arrows, PlayStation cover whole
- **197** (2026-10-14): PlayStation front scan as the case front, 3D pieces in the shell picker, Virtual Boy dust cap
- **199** (2026-10-14): fixes from the look-by-look check (tap turns cartridges/discs/3D pieces, jewel fronts fill, window hint/name/list fixes, disc station, wide row, console stack labels)
- **200** (2026-10-14): cases open step by step, gliding second screen, Lyrics stage, drawn 3D cartridges with real backs, animated folder icons, Android play time, Odin crash and other fixes
- **201** (2026-10-14): power controls reach every CPU cluster and the GPU, cartridge back plate fixed, Lyrics stage without stats, version 0.5.0
- **202** (2026-10-14): 4 looks, Green Core and Pocket Quest layouts, manuals in the case, update prompt, clean covers, overlay/playtime/nav bar fixes
- **203** (2026-10-14): cartridges stay solid when turned
- **204** (2026-10-15): update check that notices new versions, Pocket Quest quick settings, Mix / Cartridges / Discs, manuals, category name everywhere, cartridge backs on photos, overlays coming back, mixer steps in order
- **205** (2026-10-15): physical media repaired - same piece everywhere, real labels, backs on every case, no stand-ins popping, solid sides, real-media scrape report, Arcade cabinets removed
- **206** (2026-10-15): Save all fixed, one cartridge per console, labels stretched to fit, UMD at its real size, physical media audit with sources
- **207** (2026-10-15): Save all faster, Switch extras skipped, 3DS found, N64 label and DS / 3DS cases fixed, UMD, Save Vault cards, dock shortcuts, smoother category switch
- **208** (2026-10-15): backs without stand-ins, DS / 3DS cards, printed box sides, PS3 case size, Case only default, reorder categories, save after scraping, faster scrolling and category switch, save sync folders and Google account
- **209** (2026-10-15): no dark square behind Save Vault 3D cards, translucent cards see-through, releases named Voltcap <version>
- **210** (2026-10-15): real special editions - sourced edition records, material registry, metallic / glitter / two-tone / see-through plastics, editions in Cartridge shell
- **211** (2026-10-15): RP Classic fixes - Spotlight two-line names, trophy count fits, sync note below the top row, empty categories skipped, Save Vault card back, release build profileable
- **212** (2026-10-16): Edit Home session (Undo, Discard, inspector, Elements, Preview), hold-to-reorder categories in both browsers, Android games as disc or cartridge everywhere, category title on every layout
- **213** (2026-10-16): game popup Performance page (per-game power, AutoTDP, underclock, fan) and the game's save-sync status on every page
- **214** (2026-10-16): cartridge rock restored (no clock-hand spin), real N64 Game Pak shape, category tiles reorder one by one, B cancels a move
- **215** (2026-10-16): no ghost disc behind turning discs, Switch card visible in its case, Switch / Xbox 360 case insides, covers fitted on cartridges, flush N64 lines, full-screen carousel stage
- **216** (2026-10-18): overlay service no longer crashes Voltcap on a quick stop; build/install tools in the ADB bridge
- **217** (2026-10-18): downloads stop at their size limit instead of filling memory; commit/push tool in the ADB bridge
- **218** (2026-10-18): Endless draws each game once on short lists (#105); publish_release tool in the ADB bridge
- **219** (2026-10-18): R1 tiles stay put, category tabs open the tapped category (#04), Spotlight tiles at the bottom (#08), failed launches add no play time (#01)
- **220** (2026-10-18): tap the category name to change category (#04), play time sources in Play stats (#01), R1 Undo over the tabs, Spotlight category name clear of the profile (#94)
- **221** (2026-10-18): background clip holds its frame while idle, Dashboard pulse redraws one card (#60/#96); Icon bar category name clear of its tabs (#94)
- **222** (2026-10-18): saves upload seconds after the emulator writes them (#103), uploads never replace a newer Drive save (#77), truthful per-game save status (#106)
- **223** (2026-10-18): Nintendo 3DS saves in the Save Vault (by title id) and save sync for "n3ds" games (#67/#72)
- **224** (2026-10-18): overlay controls auto-fade but stay tappable (#107/#108/#84), achievement list modes (#83), rename custom layouts (#11), weekly stats highlight (#02), swipe-up drawer above gesture area (#12)
- **225** (2026-10-18): launch failures show on every layout (#102), app save line no longer opens a sync dialog
- **226** (2026-10-18): R1 tiles match each layout (#98), Endless draws each game once (#105)
- **227** (2026-10-18): settings search lands on the setting (#109)
- **228** (2026-10-18): shelf put-back and case-for-all (#17/#18), custom cart colour (#36), disc back line (#37)
- **229** (2026-10-18): Pocket music follows track changes (#03), case/disc shape and art fixes (#24/#27/#31), shelf footer (#94)
- **230** (2026-10-18): steady stack glides (#20), Hero covers-right layout and R1 tile (#09), Library panel look (#25)
- **231** (2026-10-18): smoother home with art/colour backdrops (#59/#60), Performance in classic details (#81), Switch scrape system (#39), Twin desk extra games (#54)
- **232** (2026-10-18): Spotlight tiles under the line (#10), less first-visit work on the home (#60)
- **233** (2026-10-18): game window answers the first D-pad press after a touch (#120), category screen top fade (#94)
- **234** (2026-10-18): Side/Cross menu D-pad fixes (#14), animated cover still first (#22), Hero R1 tile label (#30)
- **235** (2026-10-18): Tile home back (#15/#16), picked covers win in cases (#24), plain cases for templateless consoles (#27/#38), Icon bar games top/bottom (#08), 30 s rest for shimmer and animated covers
- **236** (2026-10-18): Save Vault colours from the Voltcap cards (#41-#48), drawer follows layout (#13), row other-games option (#30), AutoTDP moves underclock, gentler Light (#85/#86)
- **238** (2026-10-18): inspect hold/slow return and tilt (#116/#117), animated-only screensaver (#87), ROM hack matching (#111), Pull-out stack carousel (#21)
- **239** (2026-10-18): Cube menu home (#93), PS2 memory-card browser style (#112), N64 label, PS1 multi-disc cases, PS2 custom-cart labels, app carts (#40/#88/#34/#33)
- **240** (2026-10-18): GBA/SNES labels and cartridge bottoms (#90/#92), standing N64/SNES boxes and real spines (#26/#27/#58), case bottom face (#117), readable art colours (#23), disc tile counts (#32/#57)
- **241** (2026-10-18): Save Vault Inspect and engravings (#44-#46, #49-#52), 3DS/Wii save detection and safer matching (#53, #68, #70-#76), preset audit (#110), Edit Home grid/resize/nesting (#05/#06), overlay tile mid-game (#82)
- **242** (2026-10-18): device checks of 239-241; Cube menu games row no longer slides over the docked cube
- **243** (2026-10-19): Twin desk extras optional (#55), Spotlight game name kept on screen (#94)
- **244** (2026-10-19): Remove from Continue playing; physical-model audit doc (#89)
- **245** (2026-10-19): R1 Popup tile, unit tests for save/icon/hack parsers (#79), sequel saves not matched to the first game (#74)
- **246** (2026-10-19): big categories scroll smoothly (#60) - rows no longer rebuilt every step, 3D cases drawn lighter; Case stacks switches in settings search (#89)
- **247** (2026-10-19): RP Classic layout check (#94) - Side menu logo part off the menu, Twin desk second line whole, category name placement
- **248** (2026-10-19): disc data side read from the image (UDF / raw frames / CHD units, #89), case sizes in the set case region; DiscImagesTest
- **249** (2026-10-19): "The row opens up" and "Row reveal" as game window styles (#119, the two earlier designs), in Settings and R1 Popup
- **250** (2026-10-19): Shared move (Game Glance style) game window (#119 v3); TV room parts stack on the left (#94)
- **251** (2026-10-19): game clips hold behind a running game (second screen kept redrawing at 30 fps); CASES.md sizes (#89 finding 6)
- **252** (2026-10-19): Cross menu lines under the name get the name's dark edge (#94); summary for 0.6.13
- **253** (2026-10-19): B / touch Back leaves a confirmed search first (whole category back); #104 crash clean-up check
- **254** (2026-10-19): tuner keeps the real stock clocks across a Voltcap restart (RP Classic stuck at Balanced caps on Stock/Max, #96/#104)
- **255** (2026-10-19): look-alike game names keep their tag; case depth from CaseCatalog; SD card depth; tuner keeps vendor values across restart; LookAlikeNamesTest
- **256** (2026-10-19): #102 launch test on the Thor; no emulator opens the picker; controller back to Voltcap after a failed start; search bar controller keys; B on empty search
- **257** (2026-10-19): PSP UMD shows its data side when turned (#35); side-view audit (#95); stability report (#104)
- **258** (2026-10-19): Power saving / Eco reach their caps (conservative governor, measured on RP Classic, #85/#86); search falls back to All games; D-pad back on games after search; game starts after its emulator is picked; category name keeps clear of parts
- **259** (2026-10-19): first start on a fresh install shows one window at a time; setup's extra-art step counts as answered; empty shelf says why (#68)
- **260** (2026-10-19): down no longer jumps to the Thor's lower screen before the end of a list; PSP UMDs drawn as UMDs in a UMD-shaped recess, cover fills the round window; parts ignore the on-screen keyboard (achievements card stays put); game window status line fits
- **261** (2026-10-19): #120 UI walk on Thor and RP Classic - game windows fit handheld screens, Pocket clocks and Play Game fit, Timeline history clipped, Settings takes the first D-pad press on the Thor, search bar readable over Spotlight and closed by Android Back, focus returns after a search, synced play time in Play history; #95 checked; adb test hooks behind a flag file
- **262** (2026-10-19): updates install with the baseline profile (.dm) so Android compiles Voltcap during the install - no stutter period after an update; release.ps1 attaches the profile files; scroll-stutter run on the Odin 2 Portal; test hooks for category / preview / install
- **263** (2026-10-19): smoother Cards / Green Core / Game shelf / Pocket (kept layers, GPU-drawn sphere grid); Settings > Device > Screen rate (Voltcap at the fastest refresh rate, yours back outside it); R1 menu header stays; Settings right-arrow lands on the first setting; Drive notice off the games in TV channels / Hero tiles; install_build sends the profile
- **264** (2026-10-19): sort by Metacritic with your own scores file (CSV / zip: name, platform, metascore); Cards redraw only changed cards (sideways 16% -> 5% janky); Game shelf keeps each shelf as one layer and builds incoming shelves over a few frames
- **265** (2026-10-19): Metacritic scores from RAWG on their own; Settings tidied (duplicates gone, music switches in Audio, crash reports + Restart in Diagnostics)
- **266** (2026-10-19): visual check of all 32 layouts + Settings — names/points readable over bright art, Icon bar category name clear of the big cover, Drive notice clear of TV channels' clock, achievement count fits the smallest tiles
- **266b** (2026-10-19): Controller lights — turning off "Lights in the theme colour" brings back your R1 colour (was always orange)
- **267** (2026-10-20): Cube menu Hub look (glass cube + menu + cover-flow library); Metacritic score badge toggle; settings: background picture/names in one place, Quality & battery always shown, Audio -> Music & sound, names/logos simplified; Tile home name white with accent bar
- **268** (2026-10-20): R1 Controller tile (Xbox / Retro) written like Android's own Controller style, on AYN and Retroid; hold opens Handheld Settings; same switch in Settings > Controls
- **269** (2026-10-20): L2/R2 mode tile; Mode and Fan tiles on Retroid (fan kept when Mode goes Standard); per-game button layout via the same controller-style switch; Diagnostics names the vendor
- **270** (2026-10-20): Save Vault shows games only (unassigned 3DS/Wii, numbers and codes behind a filter); same game's saves from several handhelds merged into one card
- **271** (2026-10-20): read-only charging log (temps, current, charger once a minute while charging; Diagnostics shows the hottest moment); LEFT_TO_DO list
- **272** (2026-10-20): Save Vault backs use Toni's SaveVault picture (light map over any plastic) and emboss the save's console logo
- **272b** (2026-10-20): Save Vault 3D card back without the grey label plate; SaveVault word + cloud big in the plastic, console logo embossed above
- **273** (2026-10-20): flicked 3D pieces (Save Vault Inspect, game window case/cart/disc) coast and slow gently to a stop
- **274** (2026-10-20): Inspect / Wobble + sway when left alone, Inspect… in every game's menu, Save Vault Inspect returns and sways, three wide-capsule looks, Stats round shortcut, play time from Recents, reopen after self-update, popup fixes
- **275** (2026-10-20): real 3D cartridge connector ends (opening, walls, board, contacts, ribs/plates/notches) for 54 shells
- **276** (2026-10-20): 3D connector ends for your cartridge pack's shapes (fitted to each pack picture) and a plain edge connector for the optical-system pack's shells
- **277** (2026-10-20): PSP optical shell's label fitted inside the shell (it stuck out past both sides)
- **278** (2026-10-20): PSP optical shell's label laid into its label recess (was set below it, misaligned)
- **279** (2026-10-20): 280: Covers always covers, Wide capsules + Layout standard looks, Cases front/turned for every case, art fills custom cartridge labels, cover (not disc label) on cartridge shells, Sega CD / PS3 optical shells fixed, update check past GitHub 403, custom-shell test hooks
- **281** (2026-10-20): 282: the cartridge in an open case drawn as the one that comes out; real-label audit hook
- **283** (2026-10-20): disc games on the plain cartridge wear their cover, not their disc label
- **284** (2026-10-20): plain cartridge cover fills its window; round disc photos; full R1 tile names; Inspect button in every game popup; game window text and chips shown in full; piece out from the other screen too; Platforms wall moves instead of fading
- **285** (2026-10-20): Save Vault colours in Solid / Translucent sections, memory card slot, no console logo on backs, Icons only style; case piece made off the main thread
- **286** (2026-10-20): ANR fix (no read-back of the drawn piece on the main thread), plain console icons on the Games page, case test hook
- **287** (2026-10-20): DS case variants (per-game choice, evidence, labelled defaults, eco case), visible recesses in black DS cases, cardboard box tops/bottoms in the box's colour with folds, real cartridge photo in the game window
- **288** (2026-10-20): disc edge follows the disc's own outline (no grey band when turning), "Shared move" without "Game Glance"
- **289** (2026-10-20): a narrower label sticker for covers on the drawn cartridge shells (real label scans keep the full label)
- **290** (2026-10-20): "Custom layout" renamed to "Layout Studio"
- **291** (2026-10-21): 293: Inspect shows the case, freeze watchdog for crash reports, real cartridge inside the case
- **294** (2026-10-21): pack shell in/out of the case, whole chips only (WholeChipRow), solid cartridge sides, Hub text-cache freeze fixed, screensaver never blank, window flies back to its own place, cardboard right side on boxes
- **295** (2026-10-21): media plug-in is the default start-up animation for every look (pulled from behind covers/capsules), Pocket Quest shows cartridges by default
- **296** (2026-10-21): DS cases show the GBA holder only where that game's real retail case had one (per region, unknown = no holder), GBA undersides clipped to the pack outline (no floating blocks)
- **297** (2026-10-21): physical media audit — Switch card red header sticker (no fake codes/ratings, scans unchanged), DS opened-case cache keyed by every appearance field, PS1 multi-disc hinged tray, PAL Dreamcast three-part case, special GBA/GBC cart heights matched to their backs, honest manual stand-in; regression tests
- **298** (2026-10-21): earlier case fixes re-checked — real disc/UMD in carts-only cases, flat-colour backs fall through to the printed back, interactive back ready from 40°, doubled spine scans cut to one; regression tests
- **299** (2026-10-21): Volume Mixer widget on the second screen's Widget Board (synced with the full mixer via AppMixer.changes), per-widget sizes, drag-to-reorder, editor tools, controller support
- **300** (2026-10-21): cartridge accuracy — Game Boy Color / DSi card picked from the ROM header (checksum-checked, cached, off the main thread), black dual-mode cart on the Game Boy case, JP Kin/Gin verified, FDS disks, white Nintendo Power carts, DS 3.64 mm, NTR-031 Korea, Yoshi PAL; audit doc and tests
- **301** (2026-10-21): full case scan slot (back | spine | front) standing for front/back/spine, adjustable spine cuts (touch + controller), uploads copied into Voltcap's storage; tests
- **302** (2026-10-21): case backs from TheGamesDB (own key, only for cases without a back scan, only when the back is looked at, backs off on failures), unused uploaded-picture copies cleaned up at start
- **303** (2026-10-21): Xbox 360 / PS3 / PS4 case audit — PS3 and PS4 game cases 14 mm thick (third-party measurement of retail cases), Xbox 360 confirmed; tests
- **304** (2026-10-21): PS5 game case 14 mm like PS4 (same shell), PS5 lid without a manual shows the insert's back; PlayStation / Xbox corner, interior and case-variant research documented (CASES.md); repo CASES.md / audit still said 12 mm for PS3 / PS4 — fixed; tests
- **305** (2026-10-21): artwork & generated packaging — case backs get real screenshots / description / hero everywhere (BackSources), collector backs for Steam / Android / consoles without a back template, verified age ratings as text (Steam store record, ScreenScraper classifications; USK default), Steam / Android collector spines, printed cardboard box sides (Fill / Authentic / Plain) with per-side picks, import provenance + shape checks + wrap bleed trim + The Cover Project link (no automatic downloads); docs and tests
- **306** (2026-10-22): PS5 / Xbox One / Xbox Series / CD-i games drawn as discs (missing MediaShell mappings, names); custom pack cartridges use the authentic shell's depth and moulded back; borrowed shells show the game's own console (rebranded backs, Switch header strip); tests
- **307** (2026-10-22): custom cartridges drawn on the real cartridge's front (pack colour, art, console plaque); game clips crossfade and keep looping; R1 Categories tile (Current only / All / Off); new Twin showcase two-screen layout (1-3 rows, coordinated top picture); smoother Twin icons and game details
- **308** (2026-10-22): custom pack cartridges drawn as the authentic shell itself (pack plastic, plaque, art); R1 Categories in Twin showcase; smaller gliding category pills; Twin showcase top screen with centred logo, status and shortcut capsules; AYN Thor stick lights restored after screen wake; cardboard-box spines trimmed / fall back when they don't fit
- **309** (2026-10-22): Twin icons colours option — Mixed (as before), Dark or Light on both screens
- **310** (2026-10-22): summary: CI source build and JVM tests passed with guarded Discord stub
- **311** (2026-10-22): summary: Flip 2 screenshots, scanned front double-frame and spine scan fitting
- **312** (2026-10-22): widen actual N64 spines slightly on inspected 3D cardboard sides
- **313** (2026-10-22): respect selected background instead of overriding it with gameplay video
- **313** **[unreleased]** (2026-10-22): restrict fullscreen gameplay previews to game-art backgrounds
- **314** (2026-10-22): "To the edge" fills the row; off-screen check against the carousel box
- **314** **[unreleased]** (2026-10-22): budget GPU-heavy 3D cartridges only in Stacks carousel
- **315** (2026-10-22): Categories tile per layout, Tile home centred, less GPU memory per cartridge
- **316** (2026-10-22): keep each 3D piece's layers for its life, stop rebuilding it
- **317** (2026-10-22): cull far cartridges for real, one layer less per piece, charge-limit start fix
- **317b** (2026-10-22): drawn cartridges turn from a picture of their own front
- **317c** (2026-10-22): keep the front picture once taken; hop round the piece
- **317d** (2026-10-22): stop the front-picture loop
- **317e** (2026-10-22): pieces shade themselves, keep their pictures, GPU side art
- **317f** (2026-10-22): template cartridges build their front picture off-thread
- **317g** (2026-10-22): "Games each side" works in Box flow and the stacks
- **317h** (2026-10-22): photos and disc shells turn from their own front picture
- **317i** (2026-10-22): no animated covers on cartridges and discs
- **317j** (2026-10-22): GameCube spine scans far wider than the side are left out
- **317k** (2026-10-22): games aside never flash brighter
- **317l** (2026-10-22): N64 box fronts aren't cut into the cover template's window
- **317m** (2026-10-22): no fallback darkening buffer; spine cuts on 3D cases
- **317n** (2026-10-22): cartridges and discs wear the scraper's first still cover
- **317o** (2026-10-22): N64 box front with the Covers look, N64 spines fill their side
- **317p** (2026-10-22): turned cartridges from a few spread copies
- **317q** (2026-10-22): spines no longer zoomed or overstretched
- **317r** (2026-10-22): spines are never cut across
- **317s** (2026-10-22): spines fitted as before; fewer side copies while gliding
- **317t** (2026-10-22): keep cases take their spine scan's thickness again
- **317u** (2026-10-22): keep cases at their spine scan's shape; no shade hand-over
- **317v** (2026-10-22): your own full-scan cut wins on 3D cases and shelf; spec thickness back
- **317w** (2026-10-22): photos and disc shells turn from a front picture (stable inputs)
- **317x** (2026-10-22): keep-case spines whole like the shelf; cheaper sides' picture
- **317y** (2026-10-22): keep-case spines cut in the middle again; zoom in the cut editor
- **317z** (2026-10-22): no twin-spine halving outside jewel cases
- **318** (2026-10-23): fetch the covers of games no longer on the device ahead, for Stats' recaps
- **319** (2026-10-23): GBA spines across the whole box side, box sides in the cover's colours
- **320** (2026-10-23): manuals downloaded all ahead, or only previewed and not kept
- **321** (2026-10-23): icon styles (Detail / Solid / per-app own colours); still covers for your own animated picks
- **322** (2026-10-23): Square tiles step on the R1 Look tile; Tile home's Layout standard is square tiles
- **323** (2026-10-23): Layout standard applies every time it's picked
- **324** (2026-10-23): photo cartridges/discs draw at most 16 slices, 6 and no smear while gliding (Thor: 63 ms issuing each frame)
- **325** (2026-10-23): multi-disc sets stay one game when their playlist can't be written; apps' pieces wear their own icon; fewer moving copies; piece pictures spaced out
- **326** (2026-10-25): second screen no longer freezes during games, Eden Duo, R1 compatibility audit
- **327** (2026-10-25): Switch games really start in Eden and Eden Duo from Voltcap
- **328** (2026-10-25): device walk of every layout x look, resumed games stay on their screen, no perf reading while asleep
- **329** (2026-10-25): visual pass fixes — Grid/Library discs behind the next case, Shelf/Timeline under the header, Pocket classic word break, Green Core title, status bar on pale screens, TV sticker as category label, game window name in narrow windows, TheGamesDB searched on the game's console
- **330** (2026-10-26): (phase 4): own game windows for 14 older layouts, round shortcuts ☰ in the status bar / the layout's own top row, return-from-game restore for Cube / Green Core / Pocket, wrap scans cut to their front in every case look (TNA iMPACT)
- **331** (2026-10-26): 333: matching case pack (62 fronts and backs, spines unchanged), case + disc fit in their slot; Who's playing profiles, start-up modes and the games rolling in; status bar dressed for each layout
- **334** (2026-10-26): 335: case pack undone (old fronts/backs, disc fit kept); Who's playing mid-game; 4-digit PIN per profile; status bars built each layout's own way
- **336** (2026-10-26): 337: first start-up redone (emulators & screens, who's playing + PIN, your home with layout pictures, saves & RomM), RomM pairing code, a picture of every home layout, test checklist
- **338** (2026-10-26): real cases found by name on the game's own console (3DS 74 -> 220 of 224), Platform options > Find the real cases, RetroAchievements box as a fallback front, own spines as slim as the real ones
- **339** (2026-10-26): status bars in each layout's own colours (circuit, discs, arcade, twin icons, cube, memory card, storage, airy, orbit, night, box, live, side, dashboard); Night menu's bar top left
- **340** (2026-10-26): Record crate, the record slides out of its sleeve
- **341** (2026-10-26): fixes found while recording the trailer (box cover, .dec names, timeline dates, TV strip, memory card jump, cube hints)
- **342** (2026-10-26): Case flow flash fixed, PSP UMDs as bare discs in Disc station, real app icons in Storage boxes
- **343** (2026-10-26): Save Vault PS2 browser style is all or nothing, icons without the tile background
- **344** (2026-10-26): seven console-inspired layouts - Blades, Bubble home + LiveArea, Pocket camera, Panel dashboard, Game magazine, Rental shop, Terminal
- **345** (2026-10-26): Android games keep their Android case and cartridge (a cover picked as box front / cartridge is ignored)
- **346** (2026-10-26): polish of the seven console layouts and their windows
- **347** (2026-10-26): popup animations per console scene, Arcade cabinets 2.0 (Showcase / Hall, Insert Coin popup)
- **348** (2026-10-26): arcade cabinets as real machines (panels, recesses, light, rooms, LED signage, hall spacing); magazine, Case flow, Memory card, shelf and CD fixes
- **349** (2026-10-26): Sound per screen widget (the app on each screen, its own volume); category screen buttons reachable by controller
- **350** (2026-10-27): QA system (tools/qa) + first QA pass: category-switch flash, stale pictures, controller gaps
- **355** (2026-10-27): RP Classic QA - Tile home names, RP charge limit stop, no '...' in home layouts, category looks at 1240x1080, settings tidy, QA tools
- **357** (2026-10-28): Settings walked on the RP Classic; Profiles per console text no longer reads like cut text; Settings page stills script
- **358** (2026-10-28): Tile home Switch style (on by default; plain background, profiles top-left, thin focus frame, hint bar; off = Tile home as before)
- **359** (2026-10-28): a placed game logo no longer covers the row's name line on shorter screens (D67); SUMMARY for 0.6.48
- **360** (2026-10-28): charge limit can no longer give up after a restart (Thor charged to 100 %): root service looked up again, retried, calls serialized
- **361** (2026-10-28): Thor checks - menus open on their first button on the Thor (touch mode), square "logos" show the game's name in Cinema / Arctic hub; SUMMARY for 0.6.49
- **362** (2026-10-28): Tile home name no longer pops in on a move (fade floor, measured font size instead of auto-size, alpha without an offscreen buffer)
- **363** (2026-10-28): Cinema / Arctic hub steadied (fixed name slot, measured fit, reserved detail room, per-picture zoom); Tile home fix reused; SUMMARY marks 0.6.50 released
- **364** (2026-10-28): final QA pass on Cinema / Arctic hub (Thor), notes for 0.6.51
- **368**: (28 Oct 2026, 0.6.54, not yet released): see COWORK_HANDOFF.md section 2c and SUMMARY.md - empty-collection category fix, combination matrix in tools/qa (COMBOS.md).
- **369** (2026-10-28): category screen needs a deliberate double-down for the second screen; own spine flicker; Tile home drift; geometry QA
- **370** (2026-10-28): Thor verification of 369, QaGeom geometry trace producer, second-screen perf note shown whole
- **371** (2026-10-28): smart themed icons (quality fallback), original icons outside L1/dock, baked icon presentation, tests
- **372** (2026-10-28): plain icons in small cells, settled accent for baked icons, TuneStore.edits early init, Thor icon verification
- **373** (2026-10-28): Thor popup crash fixed at the source (StateFlow edits, root probe off composition), L1 icons always accent (symbol extraction, initials fallback), continuous wide-capsule row
- **376** (2026-10-28): Coverflow details + Artwork library layouts, confirmable layout picker, per-category layout manager, theme-following status bars, real-Thor QA (not released)
- **377** (2026-10-28): final Thor QA (R1 picker, category persistence PASS; wide capsule D76 open), no release
- **378** (2026-10-28): D76 hardened (wide art whole while cover under Roll-out is undrawn), picker choose moves focus to Apply, Thor QA of Only-first-wide and D-pad Apply
- **381** (2026-10-28): Endless navigation, Dashboard row: left on the first game wraps to the last card (menu via up), test, Thor QA, docs
- **382** (2026-10-29): one-press QA rule (R23), Thor README points at standing authorization, Dashboard 'second press' report not reproduced (D77)
- **383** (2026-10-29): Dashboard Endless row alignment (D77), FollowFocus keeps the selected card in one place, test, CLAUDE.md start-of-task rule
- **384** (2026-10-29): second-screen in-game reliability verified on the Thor, committed
- **385** (2026-10-29): D79 Now Playing title/artist wrap-shrink-slide instead of ellipsis (Hub Music page, players, widget), test, Thor-verified
- **386** (2026-10-29): Hub third-party widgets verified on the Thor, controller A/B + Widget Board reach fixed, D80 fixed
- **387** (2026-10-29): D84 fixed, screensaver timer no longer runs over the profile selector, full timeout restarts after pick / skip
- **388** (2026-10-29): D77 again, the highlight follows the row's slot while it glides (Dashboard + Side menu), recorded frame by frame on the Thor, test
- **389** (2026-10-29): D77 third time, the highlight is a crossfade by the row's position (Dashboard + Side menu), per-frame trace on the Thor, row audit tool, test
- **390** (2026-10-29): Dashboard + Side menu row: game you're on Left / Middle / Right (default as designed), row audit selection check for every layout, Thor session 1, QA coverage RA-01..05
- **391** (2026-10-29): spine depth (Off / Subtle / Realistic 3D), custom spine names fit without sliding or ellipsis, Artwork library top space, unified Game you're on labels, SPINE-SLIDE check
- **392** (2026-10-29): unused top space cut in Cinema, Arctic hub and Cover details (per layout, no global padding), Artwork library 391 change verified
- **393** (2026-10-29): one case thickness for shelf, box and Cover details, no entrance animations by default
- **394** (2026-10-29): a category change no longer reloads the layout (shell stays still, immediate swaps), CLAUDE.md rule 14, category-switch QA
- **395** (2026-10-29): Artwork library list starts at the top (Endless off), text contrast, Cardboard box case side faces, category-switch QA batch C3
- **396** (2026-10-29): category window ends on the first game move, Artwork library rail labels stay stable while opening, QA script CRLF fix (pushqa.sh), category-switch QA C4/C5
- **397** (2026-10-29): any real game move ends the category window (setFocus), category-switch QA C6-C9 (Pocket, Disc Station), File Select frame classified
- **398** (2026-10-29): no artwork spawning (shared HeldImage + warm-up, instant category swaps), Cover details spine top faces and larger case/shelf
- **399** (2026-10-29): release v0.6.56 (version bump, docs, honest QA status)
- **400** (2026-10-29): shared pickup transitions, Cardboard box Rows (Auto/1/2/3), Cover details perspective, v0.6.57
- **401** (2026-10-29): Cardboard box shading/selection cleanup, Pocket ribbon top screen redesign (single cartridge, directional slide, no Endless), D86 pickup duplicate fix, tests
- **402** (2026-10-29): Cardboard box pickup as one continuous flight, no selection block, portrait covers shown whole on landscape faces, PS2 Yu-Gi-Oh traced to source picture, tests, docs (no release)
- **403** (2026-10-29): Cardboard box without shadow slabs / black case sides, window veil follows the flight, Cover details shows spine and top, tests, docs (no release)
- **404** (2026-10-29): Cover details case flies out of / back into its shelf slot (D95), status matrix, docs reconciled, v0.6.58
- **405** (2026-10-29): Box side faces as attached rim, Cover details one continuous slot-to-featured flight (no release)
- **406** (2026-10-29): remove notification-listener service from the standard APK (Play Protect block), optional notify build, docs
- **407** (2026-10-29): notification feature audit and decision, D101 resolved as QA infra, one-press sweep of 54 layouts, honest UI text for the standard build
- **408** (2026-10-29): skip .trashed ROM files and drop stale index records, restore Wii Channel preview window, Box end faces, popup audit
- **409** (2026-10-30): per-layout popup style (D105), scanner keeps dot-named games (D106), Box case body / feathered shadow (D97), popup audit, v0.6.60
- **410** (2026-10-30): Box case bodies in spine colour (D97 partly), full/compat release variants and variant-aware updater
- **411** (2026-10-30): Cardboard Box draws the real Case3D at rest (no renderer swap, no selection peek), compact Wii Channel popup
- **412** (2026-10-30): closing game window ignores Play (rapid A B A launched the game), one-frame flash detector, version 0.6.61
- **413** (2026-10-30): A during the window's return flight re-opens it (D108), Thor unavailable
- **414** (2026-10-30): Cardboard Box reveals its cases together (no dark waiting slabs, no cascade), sliced composition, faces decoded only near the focus
- **415** (2026-10-30): Cardboard Box Order (original / grouped by size), dividers, neighbour spine prewarm
- **416** (2026-10-30): warm Box revisit no longer shows a dark slab (D110), mixed-size packing tests, D109 measured, D108 closed on the Classic
- **417** (2026-10-30): clearer selected Box case, title card never covers cases, v0.6.62, handoff in SUMMARY
- **418** (2026-10-30): Orbit Deck duplicate-place fix + art warm, AchievementsHub full account, recap D-pad buttons, art caching (unreleased, device QA pending)
- **419** (2026-10-30): round Achievements shortcut always opens the full hub; v0.6.63 release notes in SUMMARY
- **421** (2026-11-01): own popups for 15 more layouts, popup style fixes (Classic, row styles, R1/Settings parity), Wii Channel palettes, Cardboard box outline, Orbit Deck spin flicker
- **422** (2026-11-01): own popups for the last 14 layouts, Cardboard box rows balanced, lit drawn cartridges, ES-DE artwork (read-only), CrashGuard no-window ANR fix + undoable reset
- **422b** (2026-11-01): ES-DE card hides the last scan once disconnected; SUMMARY: hardware QA of ES-DE, Wii palettes, Orbit deck; corrected QA incident note
- **423** (2026-11-01): visual QA of all 53 layouts on the Thor, 53 new 16:9 layout previews, demo library for preview pictures, scene window keys wrap, Twin / Green Core / Arcade / Wii window fixes
- **424** (2026-11-01): Cardboard box cases drawn as solid blocks through the box camera (no overlaps, no dim / warm wash, neutral selection), boxes as deep as their rows
- **424b** (2026-11-01): generated Game Boy paks measured off the real scan, Circuit / Bubbles / index card / Box sheet windows fit their content without cut text, Settings blurb wraps
- **424c** (2026-11-01): compact-screen fixes (Card binder keys reachable, Twin facts, Magazine / Cube names wrap instead of ellipsis); Orbit rapid-navigation check
- **425** (2026-11-01): 426: popups per layout, readable expanded pages, Live tiles full screen, Wii More page, contrast and ellipsis fixes
- **427** (2026-11-01): (stage A): every theme in the review gallery, palette contrast fixes, sample art in theme thumbnails, covers fitted in the atlas
- **428** (2026-11-01): contrast check fails on violations, exact thresholds, theme preview hook unsaved, Lobby / bright-scene readability from Thor captures, D107 D-pad reachable story columns, handoff 423-428
- **429** (2026-11-01): AutoTDP / underclock audit - no power cuts with frames below target, battery watts only on battery, no screen-rate fps, unverified panel counters guarded, unreadable load not idle, fast recovery without sawtooth (D113-D118, 18 unit tests)
- **430** (2026-11-01): AutoTDP review fixes - no throttling below 0.6 without a reliable reading, panel counters need repeated proof, held readings decide nothing, screen rate never shown as game FPS (27 unit tests)
- **431** (2026-11-01): USB device rule, voltcap_test_tune QA hook, first AutoTDP hardware run on the Odin 2 Portal, per-session AutoTDP controller and launch warm-up (D119, 28 unit tests)
- **432** (2026-11-01): (batch 1): theme readability from Odin 2 Portal / GT78 captures (D111 Lobby wash follows the writing, D112 stronger edge-aware text shade + 6 bright scenes), Twin desk names without ellipsis (D120, verified), Cover details story above the shelf (D121), voltcap_test_bg hook
- **432b** (2026-11-01): (batch 2): AutoTDP 5-mode run on the Odin (plugged, frame/clock data), AutoUnderclock ignores loading collapses with an idle GPU (D124), D112 verified on the Odin, Lobby shaded (D111 second fix), GT78 small-screen layout stills and findings (D125-D128), stills.sh NOCAT
- **433** (2026-11-01): 0.6.65 prepared (not published) - D111 Lobby and D121 Cover details verified on the Odin, GT78 53/53 layout stills, AutoUnderclock collapse excuse capped at 8 s for CPU-bound slowdowns (D124 review), D126/D127 attempts documented as not fixed, draft changelog
- **434** (2026-11-01): 0.6.65 release candidate - Disc station play button and Twin desk card fit by real width (D126, D127 verified on GT78 + Odin), popup smoke on the Odin, corrected changelog, D130
- **435** (2026-11-01): v0.6.65 final checks - Arctic / Cross popup open, focus and return verified on the Odin, R1 panel opens, device state restored; compat APK build and round-shortcut check left to the owner
- **436** (2026-11-01): v0.6.65 readiness - round shortcuts captured open on Odin and GT78 with settings snapshot restored (D131 Disc station overlap on small screens), compat APK build left to the owner, changelog limitation added
- **437** (2026-11-01): MCP tooling - assembleCompat in the fixed Gradle task list, compat APK in gradle_status / install_build, publish_release accepts a staged version only when newer than the latest release and its tag doesn't exist (restart Claude Desktop to load)
- **438** (2026-11-02): D131 fixed - whole-screen layouts keep the corner shortcuts in the top band (status bar slot / top corner with a safe inset), open row scrolls inside the band; verified on Odin 2 Portal + GT78
- **439** (2026-11-02): popup audit with recordings - rapid A/B no longer starts games from closing / opening windows (D132, D133), Hero texts never end in an ellipsis (D125), a few cases stand in the middle of the Cardboard box (D128); D135 open
- **440** (2026-11-02): D135 fixed - the Shared move window no longer starts a game on rapid A/B (closing window takes no presses, key-release ownership), QA launch interception (voltcap_test_nolaunch), Android 12 scenes for Manga beat / Magical / Blue sky / Pixel sky
- **441** (2026-11-02): batch 4 QA - category switching and one-press D-pad PASS on GT78 + Odin, frame drops separated from recording overhead (D137 GT78 Case stacks jank), QA-tool notes D138
- **442** (2026-11-02): D123 colour check verified (Android 12 scenes in their own palettes, contrast raised), D137 partly fixed (corner visualizers no longer recompose the home screen on every theme-colour glide; idle redraw under Case stacks still open), D139 Android 11 HWUI abort traced to QA's gfxinfo reset
- **443** (2026-11-02): popup visual review (docs/POPUP_REVIEW_443.pdf) - Row opens up keeps cover/text/buttons on screen (D140), Row reveal / Shared move shade whole-screen layouts and Shared's story pans instead of running off (D141), D137 carousel pulse read while drawing + animated scene holds during glides
- **444** (2026-11-02): popup polish - Twin desk hinge rebuilt (keys reserved, whole fact rows, desk paper look; D142), Channel grid Row reveal action panel (D142), rapid A/B on closing windows (D143), Cinema captions + Banner key names, D137 re-measured (video adds no dropped frames), docs/POPUP_POLISH_444.pdf
- **445** (2026-11-02): v0.6.66 release candidate frozen - version 0.6.66 / code 73, changelog, both APKs verified (package, version, signer), focused popup + launch regression PASS on GT78 + Odin (NOT published)
- **446** (2026-11-02): v0.6.67 "Who's playing?" looks staged in next/0.6.67 (six looks, per-profile colour, whole-word names, D-pad/touch; patch + PDF; tested on GT78 + Odin) - 0.6.66 RC sources unchanged, NOT published
- **447** (2026-11-02): v0.6.67 staging - compact dual-screen return button in the dashboard header (D146), picker keeps Midnight blue on existing installs / Aurora on new, QA picker detection by app mark (D144); Thor + GT78 verified; v0.6.66 RC re-verified (both APKs, tests) - NOT published
- **448** (2026-11-02): v0.6.67 staging - D147 fixed (D-pad reaches the second-screen dashboard and its return button on all five two-screen layouts, Thor-verified), profile check (only Pockeetz), RP Classic battery diagnosis (Voltcap 80 % limit + fast-charge overshoot, D148) - RC unchanged, NOT published
- **449** (2026-11-02): v0.6.67 staging - D147 verified on the final build (Thor, all five two-screen layouts), gesture pill fixes (D149 Retroid window now hides the bar while the device setting is off, D150 live Force-hide state + AYN limitation note), D148 left low - RC unchanged, NOT published
- **450** (2026-11-02): v0.6.67 staging - D148 Retroid fast-charge stop fixed + verified (owner's fast charger, screen on/off: stops at 80 %; Retroid-only wake lock, current check, learned lead; Thor untouched), D151 apps in Continue playing (PXPlay / Asobi opt-in, Usage-access detection outside Voltcap, Thor-verified) - RC unchanged, NOT published
- **451** (2026-11-02): v0.6.67 staging - Continue playing checked on screen (D152 tile launch now light, D154 no quit prompt for streaming apps, D155 Clear survives sync), QA view-state verified restore, Retroid charge wake lock only when needed, game-window More in 22 layouts (D156) - RC unchanged, NOT published
- **452** (2026-11-02): v0.6.67 staging - D156 More checked on all 20 window types (RP Classic 26 layouts + Thor), Classic window keys clipped with More open fixed (VoltPanel), popup modes OK; D137 measured, experiment reverted (home root recomposition); D153 QA misread; D155 verified; D136 QA picker by app mark - RC unchanged, NOT published
- **453** (2026-11-02): v0.6.67 staging - rapid A B A B never leaves the game window open (D157), category pills = L2/R2 stops (D158), drawer starts on its first app (D159), Classic window fits its content (D160), Switch dump tags off names (D161), drawer names whole on focus (D162), trash/recovery folders skipped (D163); requests checklist - RC unchanged, NOT published
- **454** (2026-11-02): v0.6.67 staging - Pocket classic + Classic popup style no longer starts the game on one A (D167), QA layout previews survive category switches (D164; D102 closed as a test artefact), R1 Now Playing / Widget Board names whole (D83); performance measured (D64 background redraw, D165 Settings window - documented, no change), popup modes on 15 more layouts, Thor ANR = QA artefact (D166) - RC unchanged, NOT published
- **455** (2026-11-02): v0.6.67 staging - Pocket Ribbon upper screen: media-sized piece + game name and platform / year / last played line (Thor: 6 platforms, long title, rapid nav, window reopen); background pause waits for owner decision; D168/D169 art suspects - RC unchanged, NOT published
- **456** (2026-11-02): v0.6.67 staging - background held under the app drawer and Settings incl. the home's own motion (owner option B; RP Classic Settings home window 60/s -> 0, D171), Pocket Quest long category names (D170, RP Classic + Thor), frozen RC archive + freeze_rc.py (D176); Settings window cost (D172), Stadium/Snap packaging (D173), generated carts (D174), GBA side lines (D175) open - RC unchanged, NOT published
- **457** (2026-11-02): v0.6.67 staging - D172 Settings profiled with perfetto on the RP Classic (GPU-bound; window made flat, GPU 11.0 -> 10.2 ms; panel gradient/sheen/rim ~3-4 ms GPU = owner decision), D173 not reproduced (real N64 boxes), D174 / D175 reproduced with causes narrowed, not fixed; QA A/B script ptab.sh - RC unchanged, NOT published
- **457b** (2026-11-02): v0.6.67 staging - D172 fixed: Settings rows no longer pop in at the bottom edge (focus scroll keeps the next row in view; RP Classic A/B recording + Thor), D173 blocked until the KONKR Pocket is connected - RC unchanged, NOT published
- **458** (2026-11-02): v0.6.67 staging - D175 GBA cartridge sides fixed (vanish at 90 deg, saw-tooth top edge, Inspect stripe; Thor home + Inspect, GB/GBC/N64/3DS checked), D174 drawn Game Boy pak closer to the real ones (full sticker, moulded GAME BOY, grain, softer light; RP Classic), D172 frame drops measured and still open - RC unchanged, NOT published
- **459** (2026-11-02): v0.6.67 staging - generated cartridge labels per platform on the unchanged shells (GB/GBC/GBA/N64/SNES/SFC/Sega/NES/cards; real ROM-header codes only, FAN-MADE / HOMEBREW; moulded GAME BOY independent of the backs setting), Settings category slide (Thor smooth, RP directional but steppy), D175 perf re-measured = RC - RC unchanged, NOT published
- **460** (2026-11-03): v0.6.67 staging - real cartridge label scans first (459 generated designs off, QA Inspect hook now shows the label scan), Labels folder for your own / fan labels, Cube hub name jump fixed, KONKR Cube-tab crash fixed, case layouts decode cases ahead, D173 narrowed; KONKR + Odin - RC unchanged, NOT published
- **460b** (2026-11-03): v0.6.67 staging - D173 fixed (Snap / Stadium scans saved under the SD-card copy only; copies of the same file now share them; KONKR verified), Case stacks RC vs staging measured (decode-ahead +90-110 MB, not fixed), Brown fallback options for owner pick - RC unchanged, NOT published
- **461** (2026-11-03): v0.6.67 staging - D173 compiled + hardened (whole path + size), Case stacks decoding ahead removed after A/B (D137 open, staging ~10-20 MB above RC), popup audit 318/318 on KONKR + Odin with Row reveal / Shared move shade fix (D183), Brown option D printed Game Boy label (approval pending), ROM hacks no longer wear the base game's label (D184) - RC unchanged, NOT published
- **462** (2026-11-03): v0.6.67 staging - global controller contract (Select = Settings on all 53 layouts, Pocket Quest fixed, 53/53 KONKR simulated input), themed category pickers (PQ / Green Core / Pocket classic pages, Channel Menu / Cinema / Arctic Panes looks), photo-made GB / GBC / GBA paks from the library's own cartridge photos (contact sheet, +12 MB) - RC unchanged, NOT published
- **462b** (2026-11-03): v0.6.67 staging - PhotoShells verified on the home screen (source trace), photo-made pieces turned with the photo's sides/back, comparison sheet incl. Brown - RC unchanged, NOT published
- **463** (2026-11-03): v0.6.67 staging - photo-made cartridges for every console with a real cartridge / card (N64, SNES NA, Super Famicom / PAL, Famicom, DS, 3DS, Switch verified on KONKR; Sega / Atari / NEC / SNK wired, no photos in library; NES excluded - sticker geometry mismatch), no tint outside GB family, same-plastic photos only, DS / 3DS duplicate code strip fixed, back audit - RC unchanged, NOT published
- **464** (2026-11-03): v0.6.67 staging - real cartridge scans proven unchanged (Silver / Crystal / Gold, RC vs staging pixel diffs in Inspect and the home screen at 0/45/75/90/180; only 90 deg differs = the D175 fix), RealScans464Test guards the real-photo path from PhotoShells - app code unchanged, RC unchanged, NOT published
- **465** (2026-11-03): v0.6.67 staging - physical media batches 1-2: box-face source trace (N64 front/spine/back authentic, right/top/bottom generated because no side scans exist), new optional "Plain colour from the box art" box sides (default unchanged = Fill), FACES/SIDES trace, BoxSidesLabels465Test, reference-first rule R25 - RC unchanged, NOT published
- **466** (2026-11-03): v0.6.67 staging - Plain colour box sides as the default (picked styles kept, unpicked saved FILL migrates), Paper Mario colour fix, Snap front checked (RC-only D173), clear GBC back + board and Famicom tab/back from licensed photo references (SFC back blocked) - RC unchanged, NOT published
- **467** (2026-11-03): v0.6.67 staging - Stadium 2 / Case flow clipped action row fixed; popup geometry gate R26 mandatory (QaClip + popclip.sh + popclip.py, 6 separate categories), 53x6 swept on KONKR + Odin with controller and touch, KONKR font 1.3; D197-D209 fixed, D210-D215 open - RC unchanged, NOT published
- **468** (2026-11-03): v0.6.67 staging - Game Boy pak sides in Inspect measured from photos (7.8 mm, seam, grips, edges), clear GBC see-through walls + board inside (GbBoard, parts from ROM header), NES front fixed (batch 4), Crystal box-vs-cart explained (test-hook difference, not a regression); SFC back still blocked - RC unchanged, NOT published
- **469** (2026-11-04): v0.6.67 staging - home-screen GB pak sides (seam, clear walls + board, opaque clear back), 467 popup bugs closed (D211 via D221 Twin paging height, D213 Arctic, D214 rental tag, D215 Cover details; D210 / Storage tab = test path), D220 Storage crash and D223 font/display-size fixes, GBA side BLOCKED; re-swept KONKR 287/5 FAIL (D212) and Odin 288/4, font 1.3 + density runs PASS - RC unchanged, NOT published
- **470** (2026-11-04): v0.6.67 staging - D222 Box actions out of the scroll, long-name runs 42/42 (D225 slide fixed), Cover details / Pocket Quest / Rental shop / Bubbles details, popup backdrops at screen size (D229; Case flow's soft Stadium 2 banner = its 640x480 clip), clear GB wall one object at 85 deg, D212 touch rooms 24 dp with looks kept; sweeps KONKR + Odin 81/0 FAIL/0 NT/4 n/a, font 1.3 and display size all PASS - RC unchanged, NOT published
- **471** (2026-11-04): v0.6.67 staging - Cover details More keeps every fact in view (1.0 / 1.3 / 280 dpi, D232 / D244), Cardboard box story lead + DOWN to Play + hint only with Inspect, whole-word Details names, Bubbles name off the art, Magazine arrow, Case flow sharp still + optional fitted clip, row styles on the first press after a layout change (D243); full 53x6 popup matrix KONKR 296 / 0 FAIL / 1 NT / 21 n/a, Odin 297 / 0 / 0 / 21 - RC unchanged, NOT published
- **472** (2026-11-04): v0.6.67 release gate (verification only) - final staging source 759 unit tests / QA self-tests / strict static / coverage PASS, release + compat APK 0.6.67 / 74 built (not published, not installed), KONKR Channel + Banner PASS, smoke on KONKR + Odin PASS, settings restored, RC 0.6.66 reinstalled; follow-up list NEXT_OVERHAUL.md
- **473** (2026-11-04): QA CI fix - picker.sh trusts Voltcap's screen mark only with the live pid, display awake and Voltcap in front; stale marks never trusted (fallback also needs awake + in front); 5 more stale-mark self-tests; verified on KONKR + Odin; app code unchanged
- **474** (2026-11-04): QA overhaul phase 1 - merged QA tools, run evidence bound to builds (manifest, builds.json, srchash), new checks (squeezed, text in box, wrong game, navclip T5, artfit), T4 pairwise set, T6 plan + restore diff, staging 0.6.68 patch (QA-only app code) + CI workflow file, defects D245-D249; app on main unchanged, nothing published
- **475** (2026-11-04): staging 0.6.68 patch with D245-D248 fixes (row-style facts first + story in whole lines, Storage facts in whole rows, Airy story in whole lines, logo shapes kept on disk) + regression tests; navclip closes the profile picker per layout and grades a walk begun on it INFRA (D249); visualpdf.py report builder; build qa-0.6.68-475a recorded
- **476** (2026-11-04): QA phase 2 - review findings ranked (D253-D266), visual volumes 3-9, objective fixes in staging 0.6.68 (qa-0.6.68-476c: details text column, hero plate, Dash/Classic story cue, screen-size scene pictures, Bar status keys, one button size per row, Storage page paper, Arcade line height) verified before/after on KONKR + Odin; readcheck readability category, visualpdf empty-step reasons, beforeafter tool; app on main unchanged, nothing published
- **477** (2026-11-04): staging CI fix (self-test step no longer fails on an empty grep; ffmpeg installed, the one video self-test skips without it) + staging patch = qa-0.6.68-477d (D252 touch-to-D-pad fix, D266 Airy More pill row + name never cut, QaClip placed / sliding marks); QA tools: readcheck FAILs a dropped fact, navclip pixel cross-check + per-layout T5 expectations, d250 / d252 / airykeys scripts
- **478** (2026-11-04): checkpoint 1: master-request roadmap (ROADMAP_070.md) + Batch A in staging qa-0.6.68-478d - D271 window names shrink/slide instead of being cut (WinFullText), D268 Terminal cursor no longer resizes its line, Cinema keys wrap (D272), Pocket Ribbon upper screen without the duplicate name on two screens (D270, not yet tested on two screens), QA hook puts Blades on its Games blade, popclip closes the profile picker before each combination; verified on the Odin (KONKR off USB); nothing published
- **479** (2026-11-05): checkpoint 2: staging qa-0.6.68-479c - B1 Cinema/Arctic run to the screen edges (no 12 dp / 8 dp gutter, D273), B2 backdrop clip pauses only under opaque full-screen pages, B3 status bar Follow layout / Always / Minimal / Hidden (existing installs keep the full bar), D1 GameNative .steam exports scanned/imported as Steam games (launch not tested), E5 Case Flow reflection line fixed (D274); 53-layout edge sweep tool (edges.sh, edgeaudit.py); verified on the Odin (KONKR off USB), Odin back on the RC with settings byte-identical; nothing published
- **480** (2026-11-05): checkpoint 3: staging qa-0.6.68-480d - A5 GBA / Sega CD logos no longer a blob / bar when drawn in one colour (plain icons, stacked GBA logo in squarish slots; D275, device check pending KONKR), D257 Tile home uses the room under the tiles (bigger tiles + facts strip, owner approved), B3 status bar chooser controller-tested, B4 shared motion level (Off / Subtle / Normal / Expressive as the root motion scale), hero clip pauses under opaque pages; B2 measurement and the GameNative launch blocked on the Odin (no clips; GameNative not signed in); verified on the Odin (KONKR off USB), Odin back on the RC with settings byte-identical; nothing published
- **481** (2026-11-05): checkpoint 4: staging qa-0.6.68-481a - B4 motion level confirmed on the Odin (a 1000 ms tween: 4 ms Off, 605 Subtle, 1005 Normal, 1315 Expressive), C2 per-layout colours (Theme / 8 palettes / your own, inherit, reset, readability guard; covers and labels untouched), E4 catalog thickness check (Pokemon Silver on the KONKR still to do); Odin back on the RC with settings byte-identical; nothing published
- **482** (2026-11-05): checkpoint 6: staging qa-0.6.68-482b - B5 stability sweep on 53 layouts (one focus step per press or a by-design move, no late labels / stale art at rest; D277 Cardboard box single box now wraps both ways), A5 category counts come from the category's own list (D278: Android games showed 0, Other apps 44 instead of 1, in 7 layouts), C1 status tones readable on light surfaces; QA tools b5.sh / b5grade.py / a5s.sh / a5stale.py; Odin only, back on the RC with settings byte-identical; nothing published
- **483** (2026-11-05): checkpoint 7: staging qa-0.6.68-483a - A5 category screen matches L2/R2 (same list and order); its All games tile and the Dashboard / Blades / Green Core / Pocket Quest totals counted every installed app (45 vs 5, D279) - now the library; C1 destructive rows in layout game windows follow the window's writing colour; B1 done on the Odin; Odin only, back on the RC with settings byte-identical; nothing published
- **484** (2026-11-05): checkpoint 8: E6 controller contract 53/53 PASS on the Odin (Select / Start / R1 / L1 / R2-L2 / rapid presses, nothing launched); D4 SurfaceFlinger FPS reading follows the last second instead of the whole 128-frame buffer (FpsWindow483Test, CI-built); Odin back on the RC with settings byte-identical; nothing published
- **485** (2026-11-05): checkpoint 9: staging qa-0.6.68-485 - KONKR: Pokemon Silver print fixed in Case Flow and Case stacks (D280: a picked portrait cover far off the GBC box's shape now gives way to the box scan, as update 317 intends; same whole box as Inspect and Game shelf), Case Flow reflection fades evenly, GBA logos readable, spines in proportion, D137 re-measured (open); Thor: D3 second-screen brightness (Settings > Screens, the second screen's own window override, 0.25 vs main 0.53 verified); KONKR and Thor back on v0.6.67 with settings byte-identical; nothing published
- **486** (2026-11-05): E7 design review for the owner (D263 Cover details story, D265 Twin paging, popup hierarchy, tiny controls, secondary buttons - Thor screenshots, measured sizes / contrast, recommendations and A/B/C options; nothing implemented); D281 found (Thor Cover details drops the story when the facts wrap); backlog K1-K5 added to ROADMAP_070 (per-layout spacing, home UI over screensavers / popups, Save Vault cards, custom spine flicker, CI 579debd rerun); Thor back on v0.6.67 with settings byte-identical; staging unchanged; nothing published
- **487** (2026-11-06): checkpoint 10: staging qa-0.6.68-487b - E7 owner-approved: Cover details story in whole-line pages with a page count and compact facts (D263, D281: the Thor showed no story), Twin window story pages by L2/R2 or tap with the facts kept (D265), Play first and readable lit keys (Tiles 2.9 -> 7.4:1), Case Flow tool labels and 48 dp touch, Thor edge tabs 48 dp touch, Cinema 8 actions in one row; K2 screensaver / details window above home pieces; K3 Save Vault opened save matches the grid (PS2 browser style + 3D card reproduced); K4 not reproduced, spine pictures capped at 1280 px; K1 game spacing for Game shelf and Cover details; K5 CI resolved; E1/E2 essential-photo list; R26 popup gate Thor 26/29 (Arctic/Panels/Side = pre-existing D284), KONKR 6/6; Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **488** (2026-11-06): checkpoint 11: staging qa-0.6.68-488c - D284 fixed + verified: Arctic / Panels / Side key rows share the window height, Side scrolls by whole rows (Thor R26 3/3 + other styles geometry PASS, KONKR 3/3); touch areas measured on the Thor (small controls widen to 48 dp in their short direction only); K3 verified on Thor + KONKR (grid and opened save show the same physical object for all 5 looks, PS2 browser only for PS2 saves; opened save's buttons moved out of the scroll - title / Hide / Back were cut); K4 reproduced by trace (Case Flow SNES: 27 spines remade nameless on return) - spines <= 960 px + small named copies: returning keeps the name (0 nameless), first view still open; K1 spacing checked for Voltcap row / Tiles / Game shelf / Cover details, Case stacks open; K2 screensaver checks (owner verification pending); D285 found: Panel dashboard ANR in Skia's text cache, also on v0.6.67 (open, high); D286 suspect; Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **489** (2026-11-06): checkpoint 12: staging qa-0.6.68-489c - D285 Panel dashboard ANR: root cause found and fixed (Panels' turned panel faces and the window open/close turns drew text under a changing 3D turn without flatTextFor3d; Android 13's text cache stalled the RenderThread) - reproduced on published v0.6.67 (ANR in 3-5 open/close cycles), staging 24 cycles + 4 popup styles + 5 screensaver starts without ANR, p99 frame 28-30 -> 16-25 ms; all turned layers now draw text flat (test guards it); D286 not a Voltcap bug (Classic window is on the Thor's lower screen, the QA tap hit the top screen; popclip.py grades it NOT TESTED); K4 named spines made ahead with the cases (first appearance nameless 95 -> 11 / 30 -> 3); K1 Case stacks spacing now reaches its carousel view; Save Vault KONKR read-only check: Pokemon Silver save unchanged today; QA incident D287 (a game was launched for ~18 s during the D286 check, force-stopped, no save written); Thor back on v0.6.67 with settings byte-identical; nothing published
- **489d** (2026-11-06): checkpoint 13: D287 QA launch protection made fail-safe in staging (QA builds block every launch path - vm.launch/launchNow/launchApp, GameLauncher, QuickResume, ScreenLayouts, hero dock - unless an owner-approved allow file exists; switching nolaunch off or deleting its file no longer unblocks; 24 h hooks expiry so normal use is never blocked; qaguard.sh checks the running build before every Play press; no QA script lifts the block; unit + selftest regression checks) - verified on the KONKR (5/5 incl. one real Play press blocked, RetroArch history and Silver save unchanged); D285 KONKR regression: Panels 12 open/close cycles + Orbit/Magazine/Rental/Bubbles 6 each without ANR, popclip 6/6 PASS (Rental's Rent & Continue added to the gate's Play words); K4 spines-ahead A/B on the Thor: nameless 90 -> 0, frames unchanged, settled PSS 579-605 MB (owner check pending); K2 before/after screenshots with the owner's own screensaver timer; read-only Settings / colour precedence / R1 proposal (docs/SETTINGS_PROPOSAL_489.md); Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **490** (2026-11-06): checkpoint 14: K4 final validation on the KONKR (cold A/B, Case flow GBA 80 steps: nameless spines on first appearance 82 -> 0, on return 1 -> 0, frames unchanged, settled PSS +13 MB; Case stacks no regression) - fixed in staging by measurement on Thor + KONKR, owner visual check pending; Settings S1 (approved): group headers over the existing order (Look / Play & sound / Library & launching / While you play / System & data), nothing moved or renamed, header follows focus, compact screens show the focused chip's group - checked on Thor (sidebar) and KONKR (compact); Settings search: existing box, index 627 -> 872 entries (every layout's own options, Game spacing per layout, game window, layout colours, battery watcher...), outdated names redirected - checked on the KONKR; colour source readout (Theme / Custom / Game / Music / Layout override, display only, precedence untouched); R1 plan docs/R1_PLAN_490.md (no R1 changes); Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **491** (2026-11-07): checkpoint 15: R0 R1 order kept (new tiles last, nothing reordered, unhidden or written), R1 Layout options (Layout tile hold list + optional tile open the active layout's own options), R2 Game spacing tile (5 layouts, same pref as Settings, hidden elsewhere), Settings search lands on the exact group (KONKR Battery watcher fixed), layout list actions whole on the Thor (D288), D137 measured: not GPU-bound, per-move recomposition is the lead (no caching); Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **492** (2026-11-07): checkpoint 16: 3D media faces fixed in staging - D289 the GB pak seam was drawn over the near side slices (black sides on the home wobble, dark band in Inspect) now drawn in depth order; D290 board/gold contacts squeezed into an edge-on connector opening as bright lines now fade in with the opening's facing; D291 Save Vault see-through card sides faded to nothing now one even sheet with the card's exact outline - Thor verified (Inspect sweeps, home poses, Save Vault), RP Classic not connected; D137 measured on the KONKR (janky 30.9 %, p90 56 ms, CarouselItem re-runs 33 per move with unchanged inputs; modifier hypothesis disproven, reverted; no cache); Game Spacing verified on Voltcap row, Tiles, Game shelf, Cover details; pinned achievement comments sized as the list; Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **493** (2026-11-08): checkpoint 17: D137 cause found - Material's LocalColorScheme (a static CompositionLocal) got a new ColorScheme every move while colours follow the game's art, forcing every composable under the theme to re-run without skipping (probes: an unchanged-input child re-ran 31x per move; the locals map changed once per move, the changed entry = ColorScheme); minimal fix in staging (Theme.kt: Material's scheme handed on after 900 ms of still art colours, ShelfTheme colours unchanged): CarouselItem 33 -> 3-4.5 per move, KONKR janky 33.5 -> 27.0 % (warm runs 30.3 -> 19.3 %), p90 57 -> 53 ms, p99 91 -> 80 ms; final 3D visual QA on the staging build (Thor): Inspect scan + silver material at video-like angles and pitches, generated/custom shells, home poses + wobble, Save Vault clear and opaque cards at 30/60/80/90 - all pass; Pokemon Brown, light cartridge, RP Classic and pinned comments on device NOT TESTED; D292 logged (Save Vault wording); Thor and KONKR back on v0.6.67 with settings byte-identical; nothing launched or published
- **494** (2026-11-08): checkpoint 18: D137 the Case stacks carousel box re-ran on every frame of two colour glides (stage tint + theme accent read while composing) - now read when drawn: box runs 20-27 -> 2.1 per move, loop passes 660-825 -> ~65; frame timing unchanged (KONKR warm janky 19.2 -> 21.1 %, p99 66 -> 62 ms) - remaining cost is rendering (cmd 12-13 ms, gpu 7 ms per slow frame), stopped without caching; D292 Save Vault sync wording from recorded events (lastTransferAt only when files move; Checked / Uploaded / Downloaded / Offline / Failed), unit-tested, no sync run; plain status-bar battery: charging shows the real level with a soft rising light (draw-only, same size, still with animations off) - verified on the KONKR with a test battery state; pinned achievement comments scroll in their own box and use the list's line spacing (unit-tested; overlay needs a running game); Layout-aware windows phase 1 (opt-in, off by default): Settings and Achievements frames follow Channel grid / Cross menu, others unchanged - Settings verified on the Thor; QA observation D293 logged (snapshot drift after hooks, restored); Thor and KONKR back on v0.6.67 with settings equal to baselines; nothing launched or published
- **495** (2026-11-08): checkpoint 19: D293 root cause found and fixed in staging - while a layout preview runs, "look follows layout" applied the previewed layout's standard look and saved its switches (carousel_wide, model_finish ...) to the real settings; preview changes are now held in memory and never written (Features.holdWrites while previewOnly, settings reloaded when the preview ends), each change logged as held or SAVED, new tools/qa/device/setguard495.sh fails a run on any unintended save - Thor re-run: carousel_wide false->true held, only the 2 intended test writes saved, snapshot after restart equal to base; achievement overlay titles/descriptions/header wrap instead of cutting off (summary HUD line wider, 3-line name/next), unit-tested, overlay needs a running game (not device-tested); Layout-aware windows phase 2 (opt-in, still off by default): Channel grid windows light white/blue with readable dark text and blue selection (contrast unit-tested), Cross menu unchanged - both checked on the Thor; Save Vault not extended yet; charging light: still frame when not moving (hidden, paused, animations off or calm), ~30 fps sweep only while charging and visible, same icon size; Thor back on v0.6.67, hooks removed, history md5 unchanged; KONKR not used; nothing launched, pushed to staging or published
- **496** (2026-11-08): checkpoint 20: Layout-aware windows phase 3 in staging (opt-in, off by default) - Channel grid window: Material's remaining light tones (off tracks, outlines, menus, containers, disabled) in its blue-greys, glass card edges / switch tracks / swatch rims drawn in the window's writing colour (unchanged with the switch off); Cross menu unchanged; Save Vault: frame only follows the layout (corner + rim), its scene untouched; comparison sheet Claude outputs/windows496_comparison.jpg (Thor, Settings + search + Save Vault dry view, OFF/ON x Channel/Cross); D293 follow-up LayoutLookGate - standard look only on a real layout switch, not on first show / rebuild / preview end; Thor 6 layout previews + look + theme + Settings + end + restart: only held changes, snapshot = base; KONKR focused check (4 previews + Settings + end + restart): snapshot = base; D294 overlay open panel ran past the screen with pinned comments open - panel now fits (list then comments box give up room, both scroll), checked with a new QA overlay fixture (no game, no RA request, no pin saved) at text 1.0 / 1.3; text 1.6 still tall (open risk); real in-game check pending owner approval; D295 QA installs / restarts ran the owner's Drive sync (status showed a check at install times, no transfer) - every sync path now paused while the QA hooks file exists; charging light: draws ~24/s with no battery / status-bar recomposition, still when resting / behind Settings / full, one recomposition per level change, layout batteries untouched; Thor + KONKR back on v0.6.67, hooks removed, snapshots equal to base; nothing launched, published or pushed to staging
- **497** (2026-11-08): checkpoint 21 (docs only; staging code stays local): D295 remaining Drive paths gated in staging (AutoBackupWorker, LastPlayedSync, DriveOnlySaves) + restore-sync blocker recorded; layout-aware windows use the layout's real palette and resolved accent, reusable families Arctic / Cinema / Desk / Shelf (opt-in, off by default); D294 x1.6 overlay panel fit; unit tests + strict static checks pass; no device touched
- **498** (2026-11-08): checkpoint 22 (docs + staging patch file; no app code on main): Inspect pinch zoom / pan / reset in staging (two-finger only, one-finger turn and tap unchanged, Y / long press reset), window-colour fixture sheet (PC fixture, not hardware), supervised QA procedure for D295 option C (docs/QA_SUPERVISED_D295.md); staging.patch 599ff1f9 (497 + 498); unit tests, strict static checks and release build (staging tree) pass; no device touched
- **499** (2026-11-08): checkpoint 23 (docs only; staging patch no longer on main): staging patch moved to gitignored staging_local (root only, versioned backups, stub left in next/0.6.68); staging adds Save Vault family colours, stale in-between art fix, shelf contact shadow, cloudhold QA hook; Thor QA under D295 option C (qa499 installed and removed, v0.6.67 back, snapshot restored, Drive switches left off for the owner); no game launched, nothing published
- **500** (2026-11-08): checkpoint 24 (docs + QA scripts; no app code, no staging patch on main): isolated QA app "Voltcap QA" in staging (package com.shelf.launcher.qa, own data; no Drive sync/backup, no launches, no charge limit, no home role, no vendor root service or stick lights, no all-files access) - built and checked on the Thor next to the untouched v0.6.67 (same process, files and metadata); fixture ROM library in the QA app's own folder (fixroms500.sh); Inspect pinch still needs a finger test (insp500.sh); staging patch 2513a83c kept in staging_local only; unit tests + release build pass; nothing launched or published
- **501** (2026-11-08): checkpoint 25 (docs + QA scripts; no app code or staging patch on main): three fixes verified on hardware in Voltcap QA - Game shelf pulled-out case gets a soft shadow on the board, coverless Voltcap-row cards show the whole name on 3 lines instead of "...", menu sheets fit short screens (ARBOR GT78 960x640: "Not now" of the art-pack question was unreachable); focus after windows, D-pad bursts, box faces at 6 angles and the x1.0/1.3/1.6 overlay fixture checked; owner's v0.6.67 untouched on Thor and GT78, 0 AYN service calls from the QA app; staging 3ed1752c local only; tests + release build pass
- **502** (2026-11-08): checkpoint 26 (docs + QA scripts; no app code or staging patch on main): Game shelf cases get a top face drawn on the spine picture (cardboard tone for SNES/N64/NES/GB/GBC/GBA/VB boxes, dark plastic for keep cases), achievements overlay arrows moved into the header so all tabs are whole at x1.6 (GT78), Pokemon Brown-path GB pak fixture and memory-card sheet on the production renderer checked at many angles on the Thor; Thor shelf 12 moves 1.92% janky, p95 16 ms (501: 2.36%, 19 ms); owner's v0.6.67 untouched, 0 AYN service calls from the QA app; staging b3ed3ca6 local only; tests + release build pass
- **503** (2026-11-08): checkpoint 27 (docs + QA script; no app code or staging patch on main): achievement badge strips show as one panel and are read from the disk cache ahead of the move (Thor Blades A/B: 8 -> 6 for 730 ms -> 7 -> 8 before, whole panel every frame after; no network requests), logo-or-name titles no longer blank on every visit for unreadable or square logos (Thor Arctic 2nd visit: 733 ms blank -> 0), Case Stacks spines use the shelf's Spine depth (no perf cost), layout-aware Settings follows a custom Arctic accent; late-art QA fixture art503.sh; owner's v0.6.67 untouched, 0 AYN service calls; staging 2a976884 local only; tests + release build pass
- **504** (2026-11-08): checkpoint 28 (docs only; no app code or staging patch on main): Inspect pauses automatic motion while a piece is handled and settles back 3 s after the last finger lifts (360 ms ease, idle resumes without a jump) - verified on the Thor with one finger on a PS1 case, open case + disc, N64 box and cartridge; a tap-opened case left the idle motion paused (found on device, fixed); Disc Station and Circuit popups follow their layout's colours; popup coverage matrix (51/53 scenes, 8 fixed-palette scenes for batch 505) and docs/MASTER_BACKLOG.md; pinch/pan still needs the owner's finger test; owner's v0.6.67 untouched, 0 AYN service calls; staging 6c0125ff local only; tests + release build pass
- **505** (2026-11-09): checkpoint 29 (docs only; no app code or staging patch on main): batch 505 - Rental Shop, Bubbles, Spotlight, Library, Art library, Crate, Pocket classic and Cross menu popups take their home's colours through one shared resolver (theme/art/music/per-layout precedence, custom per-layout colours honoured, contrast kept), Case Flow popup opens in stages from the case, File select's turn-over confirmed; Case Stacks/Game shelf spine names and Hero wheel side names no longer cut (Thor + GT78 long-title fixtures); a printed test disc showed the disc's own spin ignored a drag - fixed and verified (0 motion through the hold, resumes without a jump); Case Flow under Motion Off still fades (open); owner's v0.6.67 untouched on Thor and GT78, 0 AYN service calls, no launches; staging 950c426b local only; tests + release build pass
- **516** (2026-11-09): v0.6.68 release merge - staging 505-516 onto main (popup windows per layout + Follow layout/Instant setting, case trips, Custom CD colour logos, wide-cover 3D fix, Who's playing full screen, narrow-screen text/menus, idle power saving, Inspect pinch/pause, badge panels); ScreenScraper and IGDB use Voltcap's own built-in developer keys (users only sign in to ScreenScraper; IGDB needs no setup; keys read at build time from gitignored files); KONKR + RP Classic + Nova QA in the isolated QA app
- **519** (2026-11-10): v0.6.69 - ScreenScraper and IGDB through Voltcap's own service, cleaner media addresses
- **519b** (2026-11-10): server runtime tool - usage report and test-token cleanup actions
- **520** (2026-11-10): (local, next/0.6.70): flat case art fit + failed-wrap fallback + hidden until measured, ScreenScraper check status, collector back logo contrast, reconciled backlog
- **520b** (2026-11-10): (local): protected upgrade checklist for v0.6.69 (vc 76)
- **520c** (2026-11-10): (local): K1 R1 spacing tile for Case flow / Cardboard box / Storage boxes / File select (their own pref + range); v0.6.69 upgrade Part A results (RP Classic); hardware test cases
- **520d** (2026-11-10): (local): backlog statuses (PS4 back verified, K1, upgrade Part A), SUMMARY 520c
- **520e** (2026-11-10): (local): Game grid spacing (K1), ScreenScraper failure notes, R1 D-pad safety finding, Cover details recordings, upgrade P1 + mixed-version Drive review
- **520f** (2026-11-10): (local): Game grid single-row Up/Down fix, Hero tiles + Cinema game spacing, P2 verified backup record, Drive mixed-version tests, task runner hash action
- **520g** (2026-11-10): (local): backlog (done items, release plan), P3-P7 prepared, KONKR memory soak script
- **520h** (2026-11-10): (local): failed ScreenScraper look-ups are not recorded as asked (art + details automatic runs retry them)
- **520i** (2026-11-10): (local): docs (P2, backlog, process risks, HW gate), one-command hardware gate script
- **520j** (2026-11-10): (local): final RP Classic gate recorded (80/80 controller, art stable)
- **521a** (2026-11-10): (local): fail-closed QA isolation - debug build is the QA app by default (debug-key signed), verifyQaIsolation deletes production-identity / stray APKs, install guard (guard.js: APK manifest + signer, USB handheld allow-list, production watch, pinned production installs, shell/push denylist), tests
- **521b** (2026-11-10): (local): Tile home placement (Flip 2) - R1 Row / Settings place drops the row's Edit Home move up/down and the by-the-tiles button spot; Middle centres the unmoved tiles; Top clears the profile pictures; voltcap_test_dock hook; P3/P4 owner steps + P6 inventory
- **521c** (2026-11-10): (local): MCP server end-to-end guard test, gate521 parts (q520b, tile521), SUMMARY 521, backlog (5b fixed, Tile home)
- **521d** (2026-11-10): (local): button letters centred by their ink (InkGlyph: GlyphPill, Who's playing, Cube hub, Memory card, Card binder, Pocket Quest, Platform browser, second-screen P1); a moved Tile row stays on screen at Middle
- **521e** (2026-11-10): (local): docs (SUMMARY, backlog, upgrade status: owner updated Flip 2 + Classic to 0.6.69), gate521 / glyph521 / qasetup521 scripts
- **522a** (2026-11-10): (local): badge audit fixes (own regional logos, short-name text, one-colour block logos -> name, 3DO, family colours incl. PS4/PS5), QA badge gallery + scale hooks, glyphcheck in popclip (glyphs category), tile522, GameNative launch = its own shortcut intent (game_source STEAM + CLEAR_TOP), DroidDeck files validated / Steam category / dedupe, docs BATCH_522 + backlog
- **522b** (2026-11-10): (local): Green Core header keys drawn with InkGlyph (L2/R2 7.5 px low at font x1.3), glyphcheck leaves out glyphs under a later window, scale-run results in BATCH_522
- **522c** (2026-11-10): (local): console badges in three separate looks (Text / Symbol / Logo; wide wordmarks compact on small tiles; regional keys never borrow another console's wordmark; Genesis key short name Genesis), Tile home keeps the round buttons' room while they float (row / chips no longer move), GameNative .epic/.gog/.amazon/.pcgame import + launch with their game_source, popup console names whole (Storage, Bubbles, Camera, Orbit), Blades facts beside the cover, Edit Home QA hook + tile522b, artwork sources doc
- **522d** (2026-11-10): (local): popup names and facts whole instead of ending in an ellipsis (Banner stats LAST PLAYED / Never played; Row opens / Row reveal title and console line), found by the 6-style sweep
- **522e** (2026-11-10): (local): Tile home - Edit Home no longer moves the row at Top, the drop-near-tiles check only for a drop made in this Edit Home session (resetting the row sent untouched buttons back under the tiles), tile522.py checks the round buttons' place; wide wordmarks whole on big tiles (85 % pill); glyphcheck ignores ink touching its shape; builds 522e
- **522f** (2026-11-10): (local): Bubbles' own window - console name and hint line whole (found by the re-check), chain522c
- **522g** (2026-11-10): (local): details page console pill whole (SourceBadge, found at font x1.3), builds 522g / 522h, BATCH_522 §7 + backlog
- **522h** (2026-11-10): (local): BATCH_522 evidence index, graded reports docs/qa522, SUMMARY 522
- **523** (2026-11-11): v0.6.70 release candidate 523z3 - batches 520-523 (popup windows, File select/category name x1.3 fixes, Vault art index, deleted-ROM handling, QA isolation tooling); FW1 dual welcome kept separate
- **523a** (2026-11-10): (local): badge optical sizing - wordmarks with small lettering drawn up to 30 % taller in the same pill, legibility check (compact form when words read smaller than the Text look), one pill height per look, ES-DE fallback sized by its own shape, ScummVM / Steam one-colour -> name, PC store colours + gallery page, badge_audit current-code coverage with history / regression split and reconciled counts; KONKR (GT78) QA device + konkr523 / chain523 scripts; build 523a
- **523b** (2026-11-10): (local): Smart Fill for popup artwork (SmartArt: light crop or whole picture over its soft copy, never bars / stretching) in the scene windows (Tile lift - tile takes the cover's shape -, Card / Gallery / Studio / Case flow / LiveArea / Green Core / Pocket / styled wells), Gallery frame hugs the work; Inspect pinch zoom / pan on the disc / cartridge out of its case (own zoom, eased back, reset on put back / Y); Storage chip whole (gate p523all); KONKR scripts keep the stand-in library (QA_FIX); smart523 / mt523 scripts; BATCH_523 draft
- **523c** (2026-11-10): (local): Smart Fill everywhere a popup draws a cover or a cover standing in for a backdrop (plain / TV / Classic windows, details cover, row opens, Hero / Spot / Dash / Library / Panels / Chan / Cinema / Case flow / Live / Side / Resume scenes): a cover may lose at most 16 %, scenery 45 %, else whole over its soft copy; tests updated
- **523d** (2026-11-10): (local): Endless - every D-pad step counted (fast presses no longer bounce back; loopSteps in rememberLoopFocus / rememberLoopPlace / Game row), Night menu and Airy draw each game once in short lists (loopSlots, Fill the row kept), one game never slides on copies of itself; Cinema console mark = the console's symbol (no film icon); Smart App Artwork (icon-coloured restrained ground, icon at its own size, no blown-up blur); Storage menu - Play first and bigger, even grid of whole-word keys, facts never cut; tests Batch523c
- **523e** (2026-11-10): (local): no-art plate console name in whole words (WholeWordsText gets textAlign); Inspect / Endless / chain scripts (ins523, mt523 real multi-touch, endless523, chain523d); builds 523d / 523e
- **523f** (2026-11-10): Details in the window (Row opens / Row reveal / Shared), Case flow each game once with short Endless lists, shelf pull-out as one box (slide, turn, come forward), Coverflow details flight as one object, Save Vault: flat Icons only + new PS2 browser look, console-symbol fallback, logos for saves not on the device
- **523g** (2026-11-10): deleted games leave the list (orphan playlists / cue sheets; an explicit rescan finding nothing), Save Vault looks kept across devices (VaultArtIndex: local + Drive vault-art.json, union merge, web addresses only), designed console plate instead of blank labels / two letters, Icons only fallback tile, Smart App Artwork: tones cached per app, hero rings, no 28 dp blur behind apps, neutral plate for apps without an icon
- **523h** (2026-11-10): (motion pass): soft copies decoded tiny instead of RenderEffect blurs behind moving cards (wide capsule with a portrait cover) and the Hero carousel's cover-only backdrop; QA konkr523h.sh
- **523i** (2026-11-10): (motion pass): case tops on the Coverflow details shelf reuse their path and gradients (one cache per spine) instead of ~200 allocations a frame while the shelf glides
- **523j** (2026-11-10): console plate shows the short key where the set has no symbol (PSP: 'PlayStati' was cut on the memory card label); PS2 browser look: a game without a logo turns as its console's emblem (a solid 3D badge) instead of a flat generic card
- **523k** (2026-11-10): Row opens - Details shows the whole story under the buttons in the same window (it had no room between name and buttons and fell back to the generic details screen); docs/qa523/vault_audit.md
- **523l** (2026-11-10): fix a crash switching Performance (Automatic <-> Full / Lite) - ClassCastException in the home's composition: the 'remember' for Automatic sat inside its when-branch (also Automatic scene quality); remembered unconditionally
- **523m** (2026-11-10): popup design lab (QA app only, voltcap_test_popuplab): Inter / Manrope / current font with one-step-lighter weights, Play-Details-••• action hierarchy with Back as a corner hint, Storage boxes spacing + console tag on the picture; fonts (SIL OFL 1.1) in src/qa/assets only
- **524** (2026-11-12): a saved Endless Fill the row is turned off once (owner-approved migration; snapshot / backup restore wrote the old default); test
- **524** **[unreleased]** (2026-11-12): a saved Endless Fill the row is turned off once (owner-approved migration; snapshot / backup restore wrote the old default); test
- **525** (2026-11-12): Endless Fill the row under a versioned key (endless_fill_v2) instead of 524's one-time reset; Tiles draws each game once at the screen edges with Fill off; one-lit-copy test marks (QaClip.Lit, tests only) and EndlessFillLitRoboTest, EndlessFillVersionTest, TilesEdgeOnceTest; lit-copy marks for Case flow, Card binder and Pocket Quest; adb_mcp push guard (push_guard.js): every APK-check secret + signing / Worker secrets, in every pushed commit, no secret files; helper test brought up to the multi-line worktree list; shared Shelf slot jump - the slot of the game coming out glides across the whole way back (shelfClose) and the flat pulled case follows its slot's room (slotRoom, as the spine layer and the 3D case); Night menu x1.3: the stats panel grows to the cover's foot before it scrolls (x1.0 unchanged); ShelfSlotMotionTest
- **526** **[unreleased]** (2026-11-12): Connected Ignition visual QA report and batch d (not visually approved - owner review pending)
- **527** (2026-11-12): Tile home rows: one ordered stack (TileRows; Features.tileRowOrder, empty = the order the settings give, so an untouched home is unchanged) - round buttons by the row, category chips, tiles, game facts. Edit Home: up / down on the Game row, Categories or Game facts moves it one place in the order (the others glide to make room, Edit Home only - rule 14), the selected row shows where up / down would put it; the round buttons dropped anywhere along the rows go back by the row at the insertion line shown while dragging; Undo / Discard / Reset this part / Reset this layout keep the order; the D-pad reaches the buttons the way the order puts them; Middle centres the tiles with the rows the order puts under them; Tile rows - the buttons' row-reveal fade kept on one line (Batch523yTileRevealTest); QA: voltcap_test_video <file:///...mp4>|off - a clip for the focused game's background (isolated QA app only, session only), for the video ambient-light before / after runs (no scraped clips on the QA handhelds)
- **527** **[unreleased]** (2026-11-12): Connected Ignition refinement: the capsule's ends run straight down into the profile that played last, its ring is traced as it emerges, the light spreads outward along the row and the neighbours appear nearest first (selected = anchor), the ring pulses and everything has finished at settled (no half-faded wire); wire ends fade just past the outer rings (no "( )" hooks at the screen edges); glow never cut into a box (bubbles draw with ModulateAlpha, the scrolling row has no offscreen fade layer - per-picture edge fade, glow room above / below, first placement at once); Confirm -> Home: the home is built under the stage the moment a choice is accepted (layout roll-out armed, played from the hand-over) and the stage starts fading at 70 % of the choice's light; adaptive B hint ("Keep" when the row would not fit on one line); idle backdrops hold 8 s after the last press (PickerCalm) and step 24 / 30 times a second; skip crossfades (200 ms) instead of a one-frame cut; the picker no longer recomposes on every intro frame; ProfileSelect - the screen width captured outside the row's scope (compile fix); Batch513Test follows the picker's ambient clock and hold
- **528** (2026-11-12): music player never sits on Tile rows; QA covers fixture; Wall slices under the header; short drawers allow a third line; QA: sp528.sh (badge vs pills, real-cover fixture, music stand-in)
- **528** **[unreleased]** (2026-11-12): (QA only): realphoto demo profiles - fictional portraits from the QA app's own files/qa_avatars; QA: ci528.sh + batch a (photo avatars); QA: batch b (Intro OFF start measured)
- **529** (2026-11-13): (Phase 3): Channel grid's window - round ••• More beside a filled Start (More sat above Start as a full-width bar once Back became a hint, Flip 2 f529b); Hierarchy529Test
- **672** (2026-11-15): x1.3 popup items v0.6.72 shipped with - TV room's Full details whole, Record crate's facts never a sliver and Play as wide as Sleeve notes; popup gate reads page tabs and round keys right; /c: Case flow and Rental shop pick up the real case (owner design 14 Nov); KONKR x1.3 Record crate / Cardboard box / Cube card fixes; Cardboard box - the gap above the Saves line stays 8 dp (Flip 2 x1.3 f673c: the tilted sheet's Save sync sticker crossed it by 3 px at 4 dp); rapid515.sh takes GAME=
- **673** (2026-11-15): Rental shop tag keys keep their words at x1.3 (D320); popup checker catches a whole line out of its box (D321) [emulator-qa]; Disc station / Coverflow details - Inspect lifts the real disc / case where it stands (owner design 14 Nov); CI names a hung unit test [emulator-qa]; Disc station's lifted disc keeps the station's sheen (D326)
- **674** (2026-11-15): uniform key groups for Case flow / Memory card / Cinema / Blades / Storage / Wii channel / Orbit / Airy / Bubble / Panels; two-line keys on narrow rows; status lines 24 dp; popclip D-pad seek; Cinema's other-pages branch only off the main page (k674c drew it on the main page at KONKR x1.3); page keys a uniform row; / 674f: Record crate vertical menu at x1.3 (owner option A); Airy / Blades / Orbit x1.3 fixes; Night, Rental tag, Terminal, Camera, Magazine pages uniform; test forkEvery 400
- **675** (2026-11-15): CI memory (G11) - heavy Robolectric classes in their own task, a fresh JVM per class; emulator trial - QA scripts wait for the QaClip dump, dumps written whole; release lock [emulator-qa]; emulator trial - first-A evidence (failed probe kept, one re-probe, popupAgeMs + roots in dumps); release lock [emulator-qa]
- **676** (2026-11-16): Hide-nav-bar root cause (Retroid handle quirk gated on lazy root check), global badge lane + badgecheck, Storage sprite title; progress chip never clips its text (real width, compact fallback, autoSize); QaClip needW/boxW; badgecheck text-cut check; trackers; D334 QA harness guard (QA app stays in front during scripts, target + layout checks), QA levels in CLAUDE.md, pinned QA key tooling
- **676** **[unreleased]** (2026-11-16): QA app for handhelds signed in GitHub Actions with the pinned QA key (secret VOLTCAP_QA_DEBUG_KEYSTORE_B64); (v0.6.74): 'Open on screen' in the All apps drawer menu (Top / Bottom / Where I open it / Follow default); QA APK workflow - read the signer fingerprint robustly
- **677** (2026-11-16): rule 11 - session card + status note shown whole (FullText, SessionSummaryFullText677aTest); dashboard reads live-session report lines; trackers; release lock [emulator-qa]; rule 11 - play header + Stats page shown whole (FullText, PlayHeaderStatsFullText677dTest); tools/cloud/start_run.sh - scheduled runs switch the pre-cloned main workspace to the dev branch safely; trackers; release lock [emulator-qa]; 2: start_run.sh no longer chmods gradlew (the mode change made the next run see uncommitted work); docs run Gradle as `bash ./gradlew`
- **677** **[unreleased]** (2026-11-17): QA only - status-bar fit + duplicate-avatar gate (statuscheck.py, QaClip statusBars / avatars) and the voltcap_test_status hook; no behaviour change; g: status bar never squeezes a piece (StatusFit, compact levels), one profile picture (OwnProfile), Storage facts never broken inside; pixel font at 62.5 % in the font itself (volt_pixel.ttf unitsPerEm 1000 -> 1600), headings' 0.86 dropped - FOR OWNER REVIEW
- **678** (2026-11-16): rule 11 - year recap shown whole (FullText, YearRecapFullText678cTest); trackers; release lock [emulator-qa]; rule 11 - Save Vault text shown whole (13 FullText, TRUNCATE 224 -> 211), SaveExplorerFullText678gTest; HW-13 queued; trackers; release lock [emulator-qa]; rule 11 - category screen text shown whole (7 FullText, TRUNCATE 187 -> 180), PlatformBrowserFullText678jTest; HW-16 queued; trackers; release lock [emulator-qa]
- **679** (2026-11-17): emulator trial review mode (workflow_dispatch review_layouts + qa_pref; x1.3 then x1.0, standard trial unchanged) for the H9 pixel-font before / after; lock; pixel font before/after (emulator) done - review sheets; badge mockups; owner picks recorded as actions; lock released; H13 Thor dual-screen cloud reading (docs/claude/THOR_DUAL_SCREEN.md: 6 code paths, fix options A-D for the owner); HW-19 owner-driven L2; lock released
- **679** **[unreleased]** (2026-11-17): pixel font decision B - 62.5 % baseline with a readable minimum (PixelType: drawn = max(62.5 %, min(size, 8.5 sp)), never larger than before); one shared pixel family; routed through Pocket scope, Theme 32-bit style, Camera, Quest, Arcade, Terminal, window scenes, status bar; QA layout switch starts on Pocket classic's home (mismatched e679r10 shots); PixelType679bTest; pixel readable minimum 8.5 -> 9.5 sp after the decision-B emulator review (Pocket camera menu small at x1.0 with room to spare); Cube dock label goes to one line instead of clipping its L2 · R2 row when the dock is short (KONKR x1.3)
- **680** (2026-11-17): Channel progress pill keeps clear of the name plate (badge lane OVERLAY band, D356); owner v0.6.74 priorities in HANDOFF + backlog; release lock; badgecheck skips carousel-trimmed tiles and covers stacked behind the focused one (D357); release lock
- **681** (2026-11-17): native page kit (shared data + behaviour, no look) and Record crate's own pages - Liner notes, Tracklist, Pressing notes; unplayed record says 'Not spun yet'; P2 tracker + batch plan (docs/claude/NATIVE_PAGES_P2.md); emulator review sheet; crate pages as printed inserts (tilt/shadow/dog-ear), destructive rows ask first, p2review walk + emulator P2: review mode
- **682** (2026-11-18): L1/R1 page turn never lets a following A start the game (300 ms page-turn guard, reset per window); NoStrayPlay682aTest - storms, D-pad walls, A after turns, B - fails without the guard on all 5 layouts; HW-25: QA-only voltcap_test_extra_root (a second ROM folder, e.g. the QA app's own folder on an SD card); rescan681r.sh: other consoles' stand-ins (nothing-else-lost is real), the SD-card-out case (waits for the card to be pulled / put back), crash count of the QA app only; QA-only voltcap_test_libapp add:/remove: (an app in the QA app's own library) so the review reaches an app's Options and its armed 'Hide from library' confirmation; p2review adds Settings for that step and takes it out (also on restore)
- **682** **[unreleased]** (2026-11-18): system rule - the home's Play button and the selected category chip share one anchor (HomeAnchor.kt): chips start on Play's left edge, the selected chip glides onto it when they scroll (room after the last chip so it can reach); anchorcheck.py + selftest; anchors682.sh before/after from one build (QA-only voltcap_test_anchor_off); builds.json: today's CI QA builds; the anchor rule in the layouts with their own Play / categories (owner: yes, all three) - Bar: category tab and its focus pill on Play's column (6 dp, was 2 dp); Library: the tab you're in leads its strip after L2 (WholeChipRow leadFocused; was running to the far right); Dash: already on one column, marked for anchorcheck; end of list keeps exact alignment (owner: whatever looks best); Dash - card labels and Now playing's name / Play on one inner column (DASH_INNER 8 dp); KONKR kb682 measured the category label 8 dp left of Play (Classic and Bar PASS there); builds.json: 18b6015
- **683** (2026-11-18): H16 - Classic, Tiles, Dash, Side, Spot, Library windows under the window guards (all clean); release lock
- **684** (2026-11-18): H16 - Circuit, Timeline, Shelf, Stacks, Crate, Discs, Cube under the window guards; Timeline no-art plate keeps words whole (NoArtCaption684Test); release lock
- **685** (2026-11-18): H16 - Cards, Greencore, Box, File select, Storage, Caseflow under the window guards; Storage label whole words, Card binder turned front not composed (CardFront685Test); release lock
- **686** (2026-11-22): H16 - Orbit, Airy, Blades, Camera, Magazine, Shop under the window guards; Orbit key labels keep words whole (OrbitKeyLabel686Test); parent-clip guard reads turned text; release lock
- **687** (2026-11-22): H16 - Terminal, Arcade, Arctic, Artlib, Custom + shared-scene Grid, Console stack, Coverflow details, Twin desk under the window guards (all clean; 52/53 layouts guarded); release lock
- **688** (2026-11-22): TV room achievements page on the set - narrow form below 240 dp (order on its own line, points under the badge) keeps 'Set order' and names whole at x1.3 (found by 688a's TV guard in CI)
- **689** (2026-11-22): rule 11 - classic game details window shows every text whole (13 TRUNCATE -> 1 marked); summary no longer cut without a More chip; release lock
- **690** (2026-11-22): rule 11 - Volt second screen shows every text whole (8 TRUNCATE -> 0); release lock
- **691** (2026-11-22): rule 11 - Twin icons home shows every text whole (7 TRUNCATE -> 0); release lock
- **692** (2026-11-22): rule 11 - shared game card shows every text whole (7 TRUNCATE -> 0); release lock; fix GameCardFullText692aTest matcher (CI red on 956b1d8; app code unchanged); release lock
- **693** (2026-11-22): rule 11 - volume mixer shows every text whole (7 TRUNCATE -> 0); release lock
- **694** (2026-11-22): rule 11 - home row info panel shows every text whole (5 TRUNCATE -> 0); release lock
- **695** (2026-11-22): rule 11 - Twin desk home shows every text whole (4 TRUNCATE -> 0); release lock
- **696** (2026-11-22): rule 11 - widget board sound widget shows app names whole (2 TRUNCATE -> 0); release lock
- **697** (2026-11-23): rule 11 - in-game quick menu shows achievement text and Bluetooth names whole (5 TRUNCATE -> 0); release lock
- **698** (2026-11-23): rule 11 - music player pages show the Spotify hint, playlist names and lyric lines whole (5 TRUNCATE -> 0); release lock
- **699** (2026-11-23): rule 11 - achievement hub shows game titles, progress notes and unlock lines whole (5 TRUNCATE -> 0); release lock
- **700a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the game guide screen shows its text whole
- **701a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the RetroAchievements social cards show their text whole
- **702a**: (23 Nov 2026, cloud run, CI fix) - Verify 310 now retries when Maven Central refuses a test dependency
- **703a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the home editor shows widget names and status lines whole
- **704a**: (23 Nov 2026, cloud run, CI fix) - Verify 310 also retries when Robolectric itself is refused by Maven Central
- **705a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the cross-bar trophy list shows achievement text whole
- **706a**: (23 Nov 2026, cloud run, CI fix) - CI and cloud runs fetch Maven Central artifacts from Google's mirror
- **707a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the home editor's toolbar shows its title and scope line whole
- **708a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the second screen's folder games page shows game names whole
- **709a**: (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the R1 quick panel shows its text whole
- **710a**: (23 Nov 2026, cloud run) - rule 11: game window performance rows show their text whole
- **711a**: (23 Nov 2026, cloud run) - rule 11: Game Journey timeline shows its text whole
- **712a**: (23 Nov 2026, cloud run) - rule 11: RetroAchievements dialog shows its names whole
- **713a**: (23 Nov 2026, cloud run) - rule 11: shared dialog chrome shows field values, menu titles and chip labels whole
- **714a**: (23 Nov 2026, cloud run) - Task 1 Row-position: Tile home keeps the round buttons' hand-placed spot per Row place
- **715a**: (23 Nov 2026, cloud run) - Task 1 Row-position: the D-pad reaches an added Play part where it is drawn
- **716b**: (23 Nov 2026, cloud run) - CI fix: 716a's layout test stepped frames without the apply guard
- **717a**: (23 Nov 2026, cloud run) - Task 1: the Tile home Row-place check (714a) can run on a handheld without R1
- **718a**: (23 Nov 2026, cloud run) - Task 1: the Row tile QA hook now runs R1's exact Row tile handler
- **719a**: (23 Nov 2026, cloud run) - Task 1: QA path for 716a's real combination (header + news + every category + bar player)
- **720a**: (24 Nov 2026, cloud run) - Task 1: QA path for the real Edit Home D-pad move of the added Play part (715a)
- **721a**: (24 Nov 2026, cloud run) - Task 1: Tile home Top keeps clear of the profile pictures AND a top-corner music player
- **722a**: (24 Nov 2026, cloud run) - Task 1: Edit Home / preset preview matches the real Home at Top
- **723a**: (24 Nov 2026, cloud run) - Task 2: new R1 Focus position tile (Voltcap row, Tile home) + 53-layout matrix
- **724a**: (24 Nov 2026, cloud run) - Task 3: Recomps category (installed recomp / native-port apps, marked by hand)
- **725b**: (24 Nov 2026, cloud run) - P2 branch: dev line merged in, QA selftest red fixed (QA tooling)
- **726a**: (24 Nov 2026, cloud run) - P2 class C: Circuit board gets its own Details / Achievements / Options (native-pages branch)
- **727a**: (24 Nov 2026, cloud run) - P2 class C: Channel grid gets its own Details / Achievements / Options (native-pages branch)
- **728a**: (24 Nov 2026, cloud run) - P2 class C: Timeline gets its own Details / Achievements / Options (native-pages branch)
- **729a**: (24 Nov 2026, cloud run) - P2 class C: Hero carousel / Hero tiles get the banner's own pages (native-pages branch)
- **730a**: (24 Nov 2026, cloud run) - P2 class C: Memory card gets the save browser's own screens (native-pages branch)
- **731a**: (24 Nov 2026, cloud run) - P2 class C: Cardboard box gets the insert's own sheets + P2 branch CI fix (native-pages branch)
- **732a**: (24 Nov 2026, cloud run) - P2 class C: File select gets the file's own screens (native-pages branch)
- **733a**: (24 Nov 2026, cloud run) - P2 class C: Case flow gets the case's own pages (native-pages branch)
- **734b**: (24 Nov 2026, cloud run) - P2 class C: Orbit deck gets the console's own screens (native-pages branch)
- **735a**: (24 Nov 2026, cloud run) - P2 class C: Airy home gets the panel's own pages (native-pages branch)
- **736a**: (24 Nov 2026, cloud run) - P2 class C: Bubble home gets the card's own pages (native-pages branch)
- **737a**: (24 Nov 2026, cloud run) - P2 class C: Pocket camera gets the cartridge menu's own pages (native-pages branch)
- **738a**: (24 Nov 2026, cloud run) - P2 class C: Panel dashboard gets the panel's own pages (native-pages branch)
- **739a**: (24 Nov 2026, cloud run) - P2 class C: Rental shop's tag gets its own pages (native-pages branch)
- **740a**: (24 Nov 2026, cloud run) - P2 class C: Green core's console gets its own pages (native-pages branch)
- **741a**: (24 Nov 2026, cloud run) - P2 class C: the Art library's gallery wall gets its own pages (native-pages branch)
- **742a**: (25 Nov 2026, cloud run) - P2 class C: the Cross menu reads out its own pages (native-pages branch)
- **743a**: (25 Nov 2026, cloud run) - P2 class C: the Live tiles panel gets its own pages (native-pages branch)
- **744a**: (25 Nov 2026, cloud run) - P2 class C: Layout Studio gets its own pages (native-pages branch)
- **745a**: (25 Nov 2026, cloud run) - P2 class C: the Pocket family gets its own pages, all three faces (native-pages branch)
- **746a**: (25 Nov 2026, cloud run) - P2 branch CI fix: the native-pages test follows the finished set
- **747a**: c (25 Nov 2026, cloud run) - P2 emulator review restarted: the review walk's "no dump" stops diagnosed and narrowed (QA tooling, native-pages branch)
- **748a**: (25 Nov 2026, cloud run) - P2 emulator review works again: the review walk reads the app's screen dumps without the device's grep (QA tooling, native-pages branch)
- **749a**: (25 Nov 2026, cloud run) - rule 11: play stats, performance tiles and game popup status rows show their text whole
- **750a**: (25 Nov 2026, cloud run) - rule 11: new-arrival card, glance window, launch animation and companion screen show their text whole
- **751a**: (25 Nov 2026, cloud run) - P2 emulator review fixed for "remove" confirmations and Bubble home; rule 11: save inspector, save sync, Steam import and RomM browser show their text whole
- **752a**: (25 Nov 2026, cloud run) - P2 review of Case flow / Orbit / Airy / Bubble home PASS; rule 11: quick-settings tiles, Arch stacks, Twin showcase and cartridge shell picker show their text whole
- **753a**: (25 Nov 2026, cloud run) - P2 emulator review: Green Core's game window opened as a two-step home; rule 11: folders, artwork gallery, apps library, settings groups / sliders, L1 shortcuts and the Tiles achievement count show their text whole
- **754a**: (25 Nov 2026, cloud run) - P2 emulator review: Cross's walk fixed (its achievements open the menu's own list by default); rule 11: emulator picker, first-run accounts, who-is-playing, presets, manual reader, second-screen guide / details and game-look options show their text whole
- **755a**: (25 Nov 2026, cloud run) - P2 emulator review: Cross's default Achievements list is now checked instead of left untested
- **756a**: (25 Nov 2026, cloud run) - rule 11: state badges, Cube hub labels, Cross progress line, Volt tabs and second-screen names show their text whole
- **757b**: (25 Nov 2026, cloud run) - rule 11: printed case backs, custom layout texts and the Magazine story no longer end in "..."
- **758a**: (25 Nov 2026, cloud run) - rule 11: the home's category name and the Tiles game name no longer end in "..."
- **759a**: (25 Nov 2026, cloud run) - matrix P5: the 17 category-screen looks reconciled; Blades + Pocket Dashboard key hints fixed
- **760a**: (25 Nov 2026, cloud run) - matrix P5 polish: System Stage's museum plate never rises over the plinth and the object
- **761a**: (25 Nov 2026, cloud run) - matrix P5 polish: Generations' info block never rises into the handheld lane
- **762a**: (25 Nov 2026, cloud run) - matrix P5 polish: Slides' game count and maker / year line are never cut
- **763a**: (26 Nov 2026, cloud run) - CI flake triage + P5 polish: System Vault's reader screen wraps, Wall's count whole
- **764a**: (26 Nov 2026, cloud run) - P5 polish: Grid's ▲ ▼ stay in the column, ◀ ▶ in the row
- **765a**: (26 Nov 2026, cloud run) - P5 polish: Pocket Dashboard's preview text stays inside the panel
- **766a**: (26 Nov 2026, cloud run) - P5 polish: Constellation's info column ends above the legend; the console in the light opens on a tap
- **767a**: (26 Nov 2026, cloud run) - P12: TalkBack names for icon-only tap controls
- **768a**: (26 Nov 2026, cloud run) - P12 touch size: thin tap controls checked, Compose's touch target locked in by a test
- **769a**: (26 Nov 2026, cloud run) - P12 contrast: status-bar type readable on its own box, every layout x theme
- **770a**: (29 Nov 2026, cloud session) - cloud-first workflow after v0.7.0; dev line merged; premium polish: Pocket camera ALBUM, Pocket classic MEDALS, "Order: Set"
- **771a**: (29 Nov 2026, cloud run) - P12 contrast part 3: white names over cover art readable on any art
- **772a**: (29 Nov 2026, cloud session) - Fill mode: Dashboard / Side menu go round through every game; hourly task paused; draft PR #24; roadmap
- **773a**: b (29 Nov 2026, cloud session) - Pocket page keys whole at x1.3; Ribbon order key whole; Fill investigation; roadmap reconciled; font gallery extended
- **774a**: d (29 Nov 2026, cloud session) - name / category alignment setting; D404; D405; Fill walk coverage +8 layouts
- **775a**: c + 776 audit (29 Nov 2026, cloud session) - D405 still captions; D404 screenshot strip; walk covers all 47 walked layouts; Game Boy family audit
- **776**: (29 Nov 2026, cloud session, branch claude/smart-art-fallback) - Smart Artwork Fallback, first slice
- **777b**: + 778 (29 Nov 2026, cloud session, PR #24) - walk identifies the selected game; Night / Bar with unusual names
- **779**: (30 Nov 2026, cloud session, branch claude/autotdp-audit) - O1 compounded limits checked on simulated hardware
- **780**: (30 Nov 2026, cloud session, branch claude/autotdp-audit) - AutoTDP practical audit (owner: real-world behaviour)
- **781**: (30 Nov 2026, cloud session, branch claude/autotdp-audit) - R1 AutoTDP on the active game; target fix verified; hint
- **782**: (30 Nov 2026, cloud session, PR #25) - every performance control on the active game (owner decision)
- **790**: (30 Nov 2026, cloud session, branch claude/statusbar-2 - draft, PREVIEW) - Status Bar 2.0: audit, architecture, first prototypes
- **791**: (30 Nov 2026, cloud session, PR #26 `claude/statusbar-2` - draft, PREVIEW off by default) - Status Bar 2.0 for all 53 layouts, customisation, populated real-art gallery
- **792**: (30 Nov 2026, cloud session, PR #26 `claude/statusbar-2` - draft; stabilisation after the owner's gallery review)
- **794**: (30 Nov 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - final cloud fixes before the QA build freeze
- **795**: (1 Dec 2026, local PC hardware session, `claude/statusbar-2`) - S1 KONKR + S2 RP Classic on the frozen QA build 93473b9
- **796**: (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the S1 / S2 hardware findings (795), one new QA build
- **797**: (1 Dec 2026, local PC hardware session, `claude/statusbar-2`) - S1 / S2 re-run on the 796 QA build fdc18e5
- **798**: (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the S1 / S2 re-run findings (797), one new QA build
- **799**: (1 Dec 2026, local PC hardware session, `claude/statusbar-2`) - S1 / S2 re-run 2 on the frozen 798 QA build ca32d9a
- **800**: (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the S1 / S2 re-run 2 findings (799), one new QA build
- **801**: (1 Dec 2026, local PC session, `claude/statusbar-2`) - on the cloud's 800: owner review recorded, D418 "More room", D436 / D441 / D434, one QA build
- **802b**: (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft; docs only) - while the owner is away (the local session's 802 = commit 8393a55, a new D418 build; the checks below are of 801 / 5dd805b)
- **803**: (1 Dec 2026, local PC session, `claude/statusbar-2`) - short re-runs on 801 / 802 / 803; 803 verified on hardware and pinned
- **804**: (1 Dec 2026, local PC session, `claude/statusbar-2`) - pop10 on 803 (owner: "do 2"), the Twin chip fix, 804 verified and pinned
- **805**: (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - v0.7.1 release preparation (nothing merged or published)
- **806**: (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - Status Bar 2.0 REPLACES the original status bar (owner correction)
- **807**: (2 Dec 2026, local PC session, `claude/statusbar-2`) - R0 re-run on the 806 build (8e8b677)
- **808**: (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the 806 re-run's findings D445-D450
- **809**: (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - the R0 findings resolved to the owner's rules; D410 / D411 sheets; owner checks automated
- **810**: (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - the D457-D475 batch and the open defects, shared fixes first
- **811**: art (2 Dec 2026, cloud session, branch `claude/smart-art-fallback` ONLY - not v0.7.1, not the 810 QA build)
- **812**: art (2 Dec 2026, local session, branch `claude/smart-art-fallback` ONLY - not merged, not the release line)
- **814**: (3 Dec 2026, local PC session, `claude/statusbar-2`) - Classic: one shared content inset (D495) + the 812 hardware findings logged
- **815**: art (3 Dec 2026, local PC session, branch `claude/smart-art-fallback` ONLY - not merged, not the release line)
- **816**: tdp (3 Dec 2026, local PC session, `claude/autotdp-071` = PR #25 rebased on the 0.7.1 candidate) - real tables, Mali, D504, HW-36 / HW-39 sim
- **817d**: (3 Dec 2026, local PC session, `claude/release-0.7.1`) - D512: a killed tuner no longer leaves its caps behind as "stock"
- **818**: (23 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of v0.7.1) - Steam achievements for DroidDeck games, Steam's CD label, RP Nova layouts
- **819**: (23 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of 818) - app icons in every game window, collisions, Achievements key, ScreenScraper address; v0.7.2 prepared
- **820**: (23 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of 819) - BIOS Manager
- **821**: (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of 820) - the Voltcap row on 4:3 and every game look on every layout
- **822**: (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, with 821) - game windows on 4:3 with large text; release builds on GitHub prepared
- **823**: (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, after v0.7.2 was merged) - the signed v0.7.2 tried on an emulator; one small Timeline fix for the next version
- **824**: (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a row with only a few games moves one way (D557); goes into v0.7.2 (owner, 24 Dec: "yes add it to v0.7.2")
- **825**: (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the R1 panel's tile captions are whole (D514); for the version after v0.7.2
- **826**: (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - movement reviewed in every home layout (D558-D563); for the version after v0.7.2
- **827**: (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Settings polished and tidied (D564-D566); for the version after v0.7.2
- **828** (2026-12-25): everything looked through - layouts, Settings, BIOS Manager (D567-D577)
- **829** (2026-12-25): second pass: long names, large text and 16:9 without covers
- **830** (2026-12-25): nothing jumps or changes size from game to game, or in an open game window (D583)
- **831** (2026-12-25): achievements look, Steam achievements everywhere, unlock moments with three reveals, R1 tiles on 4:3, steady Case flow / Tiles windows
- **832** (2026-12-25): the Flip 2 findings - R1 / L1 at once, Arctic's rows still, Artwork library's name readable, clocks on the minute (D593-D596)
- **833** (2026-12-25): text fields no longer close the app, R1 panel lit and moving at once, whole words (D597-D600)
- **834** (2026-12-25): Cover details window keeps room for whole words (D606); full test run recorded
- **835** **[second-screen line]** (2026-12-31): third pass: Favorite spelling, name in a case without a cover, one clock on Arctic, achievement descriptions on two lines, Settings side menu, Circuit labels, Crate track list (D610, D611, D613-D617)
- **835** **[unreleased]** (2026-12-25): (work in progress): what the look through every home found - names whole with large text, N-Gage by its name, Memory card's light, Library names still (D607-D616)
- **836** **[second-screen line]** (2026-12-31): every layout's own second-screen half
- **837** **[second-screen line]** (2026-12-31): a scene for each layout's second-screen half
- **838** **[second-screen line]** (2026-12-31): lower-screen companions and three second-screen modes
- **839** **[second-screen line]** (2026-12-31): general windows follow every layout
- **840** **[second-screen line]** (2026-12-31): seven more lower-screen companions
- **841** **[second-screen line]** (2026-12-31): review of the dual-screen work, eight fixes (D619 - D626)
- **842** **[second-screen line]** (2026-12-31): review of the dual-screen work joined with update 841
- **842** **[unreleased]** (2026-12-26): the rest of the Flip 2 check of 841, and homes that rebuild only what moves
- **843** **[second-screen line]** (2026-12-31): what the Thor found in the dual-screen build (D626-D631)
- **844** **[unreleased]** (2026-12-26): Voltcap row and Hero carousel size, place and layer their covers without making them again
- **845** **[second-screen line]** (2027-01-01): game windows without empty halves, popups and the R1 panel in every layout's own look, pictures for words
- **845** **[unreleased]** (2026-12-26): what still jumped instead of moving (D732-D735)
- **846** **[second-screen line]** (2027-01-01): the Thor's results of qa-844; Done whole in + Add, both words of a lit status row readable
- **846** **[unreleased]** (2026-12-26): D719 (touch in R1, Settings and the game window counts), Terminal's menu keeps its size (D736); Flip 2 results of qa-842
- **847** **[second-screen line]** (2027-01-01): the Thor's results of qa-846 - names without a logo, no holes, whole stories, empty lower-screen pages
- **847** **[unreleased]** (2026-12-26): Tile home with a big cover, presets for eight homes, readable names on white pictures, few games in the middle, covers fly into the start
- **848** **[second-screen line]** (2027-01-01): a fuller lower screen, the Thor's results of qa-847
- **849** **[second-screen line]** (2027-01-01): the lower screen of a new library isn't an empty page
- **850** **[second-screen line]** (2027-01-01): the lower screen of a game with nothing but a cover
- **864** **[unreleased]** (2026-12-28): 866: no blurred pictures behind covers, large text, cartridge photos
- **867** **[unreleased]** (2026-12-28): what the Flip 2 found on qa-863
- **868** **[unreleased]** (2026-12-28): game windows, Green Core, Side menu, Live tiles, Cinema (full unit run still going)
- **869** **[unreleased]** (2026-12-28): game window frames take the cover's shape; Terminal, Record crate, Storage; Pocket Quest and Cinema fixes from the 868 run
- **870** **[unreleased]** (2026-12-28): game windows' Details / Achievements pages, whole sentences, Voltcap's own text size in every popup
- **871** **[unreleased]** (2026-12-28): findings of qa-869 (held rows, covers, windows, large text) and L2 / R2 in every home
- **873** **[unreleased]** (2026-12-28): cartridge labels laid out like the real ones (behind "Realistic cartridge shapes", off by default)
- **877** **[unreleased]** (2026-12-28): the realistic cartridges are the standard look; console badge clear of a cartridge's label
- **878** **[unreleased]** (2026-12-28): cartridges in long mixed lists stay smooth; console badges off their labels in every layout
- **879** **[unreleased]** (2026-12-28): sides of cases and boxes laid out like the real ones, off until the owner approves
- **881** **[unreleased]** (2026-12-28): new case and box sides are the standard look (owner: "Make them standard"); crash D851, D848-D850 fixed
- **884** **[unreleased]** (2026-12-29): the findings of the Flip 2 check of qa-883 (D862 to D869)
- **885** **[unreleased]** (2026-12-29): homes and game windows readable in the light theme (D870, D871)
- **886** **[unreleased]** (2026-12-29): writing on pale keys and small labels in game windows readable (D873)
- **887** **[unreleased]** (2026-12-29): what the Flip 2 check of qa-886 left open (D870 rest, D874-D878)
- **888** **[unreleased]** (2026-12-29): (code and tests): the rest of the Flip 2 findings of qa-887
- **889** **[unreleased]** (2026-12-29): Twin icons and Twin showcase take a swipe too, a quick swipe loses no step
- **890** **[unreleased]** (2026-12-29): a test for a logo that can't be read; the full run's result
- **891** **[unreleased]** (2026-12-29): what the Flip 2 check of qa-890 found (D890 to D893)
- **892** **[unreleased]** (2026-12-29): what the Flip 2 check of qa-891 found (D894 to D898)
- **893** **[unreleased]** (2026-12-29): the rest of the qa-892 check, old open items, all windows and homes at every size
- **894** **[unreleased]** (2026-12-30): the Thor's findings of qa-893 - second screen by pad, empty categories by touch, largest text in windows and all homes, Grid keeps your game in view
- **895** **[unreleased]** (2026-12-30): on handhelds with two screens both dim, start the screensaver and wake together
- **896** **[unreleased]** (2026-12-30): what the Thor check of qa-894 found, and cut texts in every home at the largest size
- **897** **[unreleased]** (2026-12-30): the second screen stays on while an ordinary app is open; Circuit board keeps its room at the largest text
- **898** **[unreleased]** (2026-12-30): more time for the unit tests on GitHub (they take 32 to 35 minutes by now); test build of 895 to 898
- **899** **[unreleased]** (2026-12-30): a new achievement page, achievements in the game windows, and everything can be read
- **900** **[unreleased]** (2026-12-30): + 901: simple settings, and "Easy to see"
- **902** **[unreleased]** (2026-12-30): the same buttons in every window (L1/R1 tab or section, L2/R2 big step, X order, Y look), Settings turn with L1/R1
- **903** **[unreleased]** (2026-12-30): a better first start - the look picked from pictures, five short steps, the rest only on request
- **904** **[unreleased]** (2026-12-30): Cardboard box full in the first frame of a category seen before; tests after 905 / 906
- **905** **[unreleased]** (2026-12-30): + 906: power control removed; second screen complete beside apps, quiet before the player is chosen
- **907** **[unreleased]** (2026-12-31): /908: the Thor's six findings, case fronts never read on the screen's thread
- **909** **[unreleased]** (2026-12-31): long achievements read to their end, Pocket Quest's story in whole lines, less text measuring; docs for 907 to 909
- **910** **[unreleased]** (2026-12-31): Volt IQ in "What should I play?" (what you feel like, time, battery measured here, readiness); plan for the museum
- **911** **[unreleased]** (2026-12-31): clean names on the museum's plaques, nothing stands on them; Pocket ribbon at the largest text
- **912** **[unreleased]** (2026-12-31): Case stacks keeps its pictures, no blank cases, and three small Thor findings (D137, D954, D955, D947, D934)
- **913** **[unreleased]** (2026-12-31): game windows at the largest text (Magazine's Play, Live tiles' name); qa-911-3be2538 pinned, next hardware session
- **914** **[unreleased]** (2026-12-31): the lit achievement whole and Details opened at its top in every game window at the largest text; Record crate's Play
- **915** **[unreleased]** (2026-12-31): every popup and page at the largest text; the lower screen's play keys whole, consoles' short names on the category pages
- **916** **[unreleased]** (2026-12-31): the bigger text sizes are gone, and Easy to see no longer enlarges letters
- **917** **[unreleased]** (2026-12-31): the museum opens once its window is there, no stripes, no empty cases, names whole at the normal text size
- **918** **[unreleased]** (2026-12-31): the kind you are on stands whole, big case pictures given back at once (D964, D965)
- **919** **[unreleased]** (2026-12-31): popups end softly, the chosen tab always in view, times in the handheld's own clock
- **920** **[unreleased]** (2026-12-31): popups that never came to rest, the museum's button row, Case stacks' far fronts drawn small
- **922** **[unreleased]** (2027-01-01): every game window and lower-screen page without empty halves, pictures for words
- **923** **[second-screen line]** (2027-01-01): (in progress): covers keep their shape on three backgrounds, long song names on two lines, File select's window easy to read, every background compiled in a test
- **923** **[unreleased]** (2027-01-01): the main screens and all backgrounds looked at: no straight cuts, covers keep their shape, long song names on two lines, File select's window and Hero's names easier to read
- **924** **[unreleased]** (2027-01-01): the Thor's results of qa-921; the chosen tab can't be left out of sight; the Twin layouts fill a 4:3 screen
- **925** **[unreleased]** (2027-01-01): a measuring tool for Case stacks, no empty place for a picture that can't be read
- **926** **[unreleased]** (2027-01-01): homes without games say so and lead to the ROM folders, and a few small looks
- **927** **[unreleased]** (2027-01-01): the 80 % charge limit no longer keeps waking the handheld
- **928** **[unreleased]** (2027-01-01): Settings without walls of text
- **929** **[unreleased]** (2027-01-01): to 931: the Thor's results of qa-924, a play calendar with a streak, PS5 / PS4 games out of PXPlay
- **932** **[unreleased]** (2027-01-01): PXPlay's own days in the play calendar, never counted twice; a switch for the calendar widget
- **933** **[unreleased]** (2027-01-01): the Thor's results of qa-932 fixed
- **934** **[unreleased]** (2027-01-01): the Thor's second run of qa-932, PXPlay with the owner
- **935** **[unreleased]** (2027-01-01): the main line and the second-screen line joined into one test build
