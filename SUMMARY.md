# Update 956 - layouts chosen from pictures, category names that fit, mastery dates in gold (2 Jan 2027)
Owner: "Keep polishing and improving the UI and the layouts." and "in the museum where the games are mastered, add something with the date in gold when it was mastered, next to it or embedded in the frame."
- **Choosing a layout:** all 53 as pictures in six groups (rows and tiles; the game's picture, big; cases, discs and cards; like the old consoles; something different; made for two screens). Opens on the one in use. One press chooses it and the light goes to Apply; moving around changes nothing. The same window in the R1 layout tile, for a category's own layout, in Settings and at the first start. Before: a wall of 53 names with one small picture. Settings > Home > Layout & presets shows one picture with its name and "All 53 layouts".
- **The pictures themselves** are new: all 53 layouts and the nine first-start looks as they are today (the old ones were from update 423). Made-up games only.
- **A category's name** in the layouts that had one plain label for all wears the clock bar's look of its own home, with the console's picture and the number of games.
- **Case flow (D1061):** the top of the category's name was cut off.
- **Museum:** every mastered game has an engraved gold plate in the lower side of its frame, "MASTERED" and the day. Finished games the same with their own word (Finished, Beaten, Completed). A day that isn't known isn't made up. The black plaque says the name, the console and how many instead of the day once more.
- **Held D-pad in the layout list (D1062, found while building, never handed out):** at the last row the focus jumped from the buttons back into the list.
- **Volt IQ (D1063):** "≈ 5 h 20 min" was too long for its card and ran sideways; it says "≈ 5.5 h". In the simple window the covers are larger, no gap under them.
- **Long console names at the largest text (D1064, found while building, never handed out):** in Channel grid and Card binder the new name sign ran into the clock or the first card; it is smaller there.
- **Files:** `ui/`: LayoutGallery (new), CategorySign (new), LayoutPicker, LayoutPreviews, PresetsCard, FirstRunDialog, QuickSettings, LauncherScreen, HomeParts, WhatToPlayDialog; `data/PlaySuggest.kt`; `museum/`: MuseumArt, MuseumContent, MuseumPack, MuseumRooms; `res/drawable-nodpi`: lp_*.webp, look_*.webp. Tests: LayoutGallery956RoboTest, CategorySign956RoboTest (new), Museum911Test, MuseumShot911RoboTest, PresetHome848RoboTest (VOLTCAP_PRESETS=LAYOUTS), FirstStart903RoboTest, Dialogs837RoboTest. Checked: CLOUD RENDER only. **NOT TESTED:** on hardware (HW-143).

# Update 955 - Volt IQ with picture cards, the museum gets wings (2 Jan 2027)
Owner: "Can we improve the IQ so and also the museum."
- **Volt IQ (What should I play?):** three cards side by side, all the same size, the cover large, what is known beside it with its own sign: story left, achievements, battery, hours, critics, last played. Before: three lines of text with tiny covers and a third of the window empty. What stands in the way (no emulator, no BIOS, battery too low) comes first. With nothing found in a kind a key shows anything.
- **It knows more:** your kind of game (the IGDB kinds you gave five hours and more in at least two other games) and the critics' score from 80 on speak for a game you haven't played. Only from what is already on the handheld; a number worked out from other games says so.
- **Museum, three new rooms:** to the right of the entrance "Most Played" (up to 8 games from an hour on, with their real hours and an hourglass) and behind it "Finished Games" (marked as finished here, or beaten / completed on RetroAchievements; each says which); to the left "Your Consoles" (Voltcap's own console pictures, number of games, hours). A wing opens only when there is something for it; otherwise the wall says what opens it. The Hall of Mastery is as before and only real masteries hang there.
- **Entrance:** its words stand beside the way to the halls and can be read as you come in; they were behind your shoulders. The map shows the wings, the list has a heading for each, L1 / R1 go through everything. A console's card leads to its games.
- **Files:** `data/PlaySuggest.kt`; `ui/`: WhatToPlayDialog, VoltIqSource, MuseumScreen, MuseumHost, LauncherScreen; `museum/`: MuseumPlan, MuseumContent, MuseumRooms, MuseumPack, MuseumArt, MuseumWalk, MuseumShaders, MuseumMesh; `tools/qa/device/museum911.sh`. Tests: Museum911Test (5 new), VoltIq910Test (2 new), MuseumShot911RoboTest, Dialogs837RoboTest. Checked: CLOUD RENDER (all three looks, full and light, empty, cards and map at 640x427) and the unit tests. **NOT TESTED:** on hardware (HW-142), above all the pace with three ways out of the entrance.

# Update 954 - names with accents, a lighter Game shelf (2 Jan 2027)
Owner: "Still not home, continue working on anything you can."
- **Names with accents (D1055):** searching "pokemon" finds "Pokémon", "cudo" finds "Čudo", and "spiderman" finds "Spider-Man". Ōkami, Élan, Čudo and Đavo stand with O, E, C and D instead of behind Z under "#". One rule (`data/NameText.kt`) for the order, the letter jumps and the searches: library, all apps, app drawer, emulator picker, shortcuts, second screen, save list, web remote. Terminal's short file names keep the letter too ("Ägäis" was GIS).
- **"The ..." in the letter jump (D1056):** "The Legend of Zelda" stands under T in the list but was counted under L, so going through the letters went down to it and back up again. It counts under T now, on both screens.
- **Game shelf (D1057):** every step drew all standing cases on the screen again. A step redraws only the games it moves between: with 3,000 games about a third less work per step (cloud CPU time, no device measurement). The pictures are the same: 108 frames before and after compared.
- **Record crate, second screen (D1058):** a game without a story had half an empty page; its pictures or what is in its box stand there.
- **Pocket ribbon and Pocket quest:** their picture shows no longer count on behind a running game or with the screen off.
- **Checked, nothing to fix:** the code of 946 to 953 read again; about 6,000 random presses over the whole app at 640x427, 640x480 and 960x540; every home, lower page and window with 100 against 3,000 games: no step and no window gets slower with the library. Every home with accented and Cyrillic names: nothing cut, nothing on top of anything else.
- **Files:** `data/`: NameText (new), AppScanner, WebRemote; LauncherUiState; `ui/`: ShelfHome, LowerCompanions2, LowerCompanions3, SecondScreenHome, AppDrawer, AppsLibraryDialog, EmulatorPickerDialog, ShortcutsPanel, SaveExplorer, StyleTerminal, StylePocketQuest, PocketRibbon, TestHooks. Tests: NameText954Test, ShelfStep954RoboTest, BigLibrary954RoboTest (all new), Batch513Test, Companion838RoboTest, Dialogs844RoboTest, WholeHome894RoboTest (the clock check measured against one fixed screen width). Checked: simulator (Robolectric) and CLOUD RENDER only. **NOT TESTED:** on hardware (HW-141); Japanese names can't be judged here (no such font).

# Update 953 - Panel dashboard: parts in its free column (2 Jan 2027)
Goes with 952.
- **Parts from Edit Home (D1054):** award, news, progress and the rest lay on the music player's keys at the bottom right while the room above it stood empty. They stand in that room now, under the player card, and move up if the column gets shorter. News and the description are laid out narrower and a line taller there, so they can be read. On a screen without the right column (Nova, GT78) a part has no place of its own in this layout: "+ Add" gives it to you to place.
- **Tests (D1053):** every drawing test uses `oneThreadComposeRule()`.
- **Files:** `ui/`: StyleDashboard, PartSpots, HomeParts, HomePartsQuick, LauncherScreen. Tests: HomeParts860Test, PresetHome848RoboTest, 185 drawing tests (the rule only). Checked: CLOUD RENDER only. **NOT TESTED:** on hardware (HW-140.4).

# Update 952 - everything at the GT78's size (2 Jan 2027)
Owner: "Keep fixing and improving in the meantime." All windows, homes, game popups and layout presets drawn at 640x427 (KONKR / GT78, a 3:2 screen) and looked through.
- **Parts from Edit Home (D1052):** a 3:2 screen got the places measured for 16:9. News, clip or music player lay over Spotlight's facts, Circuit's Continue, the play time of the low icon bar and the big card of the Card binder. It has its own places now. In Spotlight's row with a menu the category's name lay over "Time played" even without parts; it stands under the facts.
- **Cardboard box (D1051):** without room beside the box its label covered the first cases' names, and the arrow to the next box was pushed out. One line along the top, both arrows beside it.
- **Category page, wide cards (D1050):** with few categories the cards are higher, so the lower third isn't empty. Many categories: as before.
- **Second screen (D1049):** a cover that can't be loaded gives way to the drawn one on the "No video yet" / "Not linked yet" pages. The Help window had two Close keys; one is gone.
- **Tests (D1053, closes D1036):** 951's check was red on one of two machines: Case stacks "didn't follow". It was the test tool: background work went on on its own thread and could leave the drawing loop standing (forced: 4 of 100; with the new `oneThreadComposeRule()` 0 of 200). The app always goes back to the main thread and isn't affected.
- **Files:** `ui/`: PartSpots, HomeParts, LauncherScreen, StyleCardboardBox, CategoryScreen, SecondScreenHome, VoltHelp; `data/PresetParts.kt`. Tests: WideCards952Test (new), BoxAtOnce904RoboTest, HomeParts860Test, PresetHome848RoboTest (640x427, and clash.txt: parts over the layout's own words), Dialogs844RoboTest, Stuck952RoboTest and OneThreadRule952 (new), Fixes842RoboTest, LongAch909RoboTest. Checked: CLOUD RENDER only. **NOT TESTED:** on hardware (HW-140).

# Update 951 - every window by D-pad, random presses through the whole app (2 Jan 2027)
Owner: "Keep fixing and improving in the meantime." What 950 did for the second screen, now for everything else.
- **Checked:** every key of every dialog (at 853x480 and 640x427), of all 60 Settings pages, and of every layout's game popup on all four pages can be reached with the D-pad. Only the small player's popup had a fault.
- **Music popup (D1047):** it opened with nothing lit, so A did nothing; Play is lit now. Shuffle is a D-pad key on the second screen too.
- **The song's timeline (D1048):** on the second screen Left and Right move ten seconds; it was touch only.
- **Second screen, Statistics tile** (Icon bar, Blades, Cross menu, Console hub): the game you played most stands in it with its cover; the middle of the tile was empty.
- **Random presses:** a new test drives the real home of every layout with its menus, popups and Settings by random keys and taps. Around 12,000 presses over several runs: no crash, B always led back to the home, and after a direction something was always lit.
- **Files:** `ui/`: BigMusicPlayer, MusicShuffle, MusicPlayer, LyricsStage, SecondPad, LowerCompanions2. Tests: Monkey951RoboTest (new), Dialogs844, SettingsSheet827, SecondScreen882, SecondScreen906, WindowLook937 (VOLTCAP_WINREACH). Checked: simulator (Robolectric) only. **NOT TESTED:** on hardware (HW-139).

# Update 950 - second screen: every key by D-pad (2 Jan 2027)
Owner: "Did you check the functionality of the new second screen stuff?" All its tests passed, but none asked whether the D-pad gets everywhere. Two new ones do, for all 47 lower pages and for every normal page in both looks; they found these.
- **Lower pages (D1044):** the Dashboard key in Tile home, Panel dashboard and Live tiles, and Achievements in the Voltcap row and Grid for a game without details, could only be touched. Left and Right now stay in the row they are in.
- **The light (D1045):** when the lit key goes with its page, the same key of the new page or the nearest one is lit. Before, nothing was lit and A did nothing until a direction was pressed.
- **Normal pages (D1046):** the page tabs of the "Classic" look and all keys of the music pages (previous, play, next, lyrics, volume, close, playlists) work with the D-pad. While the big player is open, the D-pad stays in it.
- **Arcade's popup (D1043):** a game without a picture shows its console, not a black frame with its name once more.
- **Files:** `ui/`: SecondPad, VoltUi, MusicPlayer, BigMusicPlayer, FullMusicScreen, LyricsStage, SecondScreenHome, WinScenesArcade. Tests: Companion838RoboTest (two new), SecondScreen882RoboTest (one new). Checked: simulator (Robolectric) only. **NOT TESTED:** on hardware (HW-138); the song's timeline is still touch only.

# Update 949 - small screens: game popups, sharp consoles (2 Jan 2027)
Goes with 948. Every layout's game popup drawn at 640x480 on all four pages and looked through.
- **Hero, Hero tiles (D1037):** the page names stand in one row; the fourth fell into a second one.
- **Bubbles (D1038):** the facts stand two beside each other, so the story has room; a longer one is read with the D-pad. The picture behind no longer shines through the white panel.
- **Live tiles (D1039):** the rows' letters have normal weight; thin and dark on the lit row they were hard to read.
- **Voltcap row (D1040):** for a game without a picture the console is drawn behind the name; the soft blur behind the games made a grey smear of it. It stays sharp now; a real picture is softened as before.
- **Spotlight on low screens (D1042):** 948 had pulled the category's name onto the button hints at the largest display size; it stands right of them again. 948 is not handed out.
- **Arcade on the KONKR (D1041):** the achievements' line under the name stands whole.
- **Overlap check at 4:3:** the check of every whole home (WholeHome894) also runs at other sizes now (VOLTCAP_WHOLESIZE). With very long names nothing lies on anything else at the Nova's and the KONKR's size. Only with Android's display size at its very largest on a 4:3 screen six homes still have text on text; not changed.
- **Files:** `ui/`: WinPagesHero, WinScenesConsole, WinPagesBubble, WinPagesLive, HomeExtras, LauncherScreen, StyleArcade. Tests: Fixes828Test, SoftRow949RoboTest (new), Polish923Test, WholeHome894RoboTest, WindowLook937RoboTest (VOLTCAP_WINSIZE). Checked: CLOUD RENDER only. **NOT TESTED:** on hardware (HW-137).

# Update 948 - even shelves, soft line ends (2 Jan 2027)
Owner: "Keep improving overall." Every home drawn again on a 4:3 screen and at the Flip 2's and Thor's size, and every page of the second screen.
- **Rental shop (D1032):** the boxes on a shelf stand at one height (a very wide one a little lower); a wide box gets a wider place. They were fitted into places of one width, so a wide box was half as high as its neighbours.
- **Long lines (D1033):** a name or line that slides because it is too long runs out softly at its end, in the whole app; it stopped hard in the middle of a letter.
- **Library:** the story stands on two or three lines and rolls up slowly, as in the other homes; it slid past on one line.
- **Spotlight (D1034):** the category's name starts where the rest of the screen starts.
- **Second screen (D1034):** the covers under "Or play something else" have one size.
- **Full Spotify player (D1035):** its cover takes the height the controls leave, so volume and the lower buttons stay on a small screen.
- **Open (D1036):** in 947's full check one of GitHub's two machines saw a very long achievement in Pocket camera's list stand still for 14 presses; the other machine and 2,300 repeats here did not. Cause unknown; the test now says where the list stood.
- **Files:** `ui/spotify/SpotifyPlayer`, `ui/`: StyleRentalShop, FitText, ScrollingName, StyleLibrary, StyleSpotlight, HomeInset, LowerMore. Tests: Fixes828Test, LongAch909. Checked: CLOUD RENDER only. **NOT TESTED:** on hardware (HW-136).

# Update 947 - Settings: shorter, simpler, nothing twice (2 Jan 2027)
Owner: "I still think settings are overpopulated with outdated stuff plus complicated a lot." All 60 pages drawn and gone through one by one.
- **Fewer places:** the list has 11 sections instead of 16. Screensaver is a row on Theme, "Covers & details" (was Metadata) and "Emulators & BIOS" are rows on Library, Backup is a row on Sync. B goes back to the row it came from. "Screens" stands in the list only with a second screen.
- **Fewer choices on a page:** each page keeps what people use; old variants and fine details are under "More on this page", by name, one press away. Layout options: 7 choices instead of about 20. Shorter too: Covers, Screensaver, Animations, Music player, Backup, Screens, Accounts, Sound, Extras.
- **Fewer words:** one sentence for each setting; "Explain more" at the page's foot shows it all. Accounts, saves, backup and permissions keep their whole text.
- **Nothing twice:** Volt Museum once (it stood on all five achievement pages), the art packs once, "Move & resize" opens Edit Home at once.
- **Small screens (Flip 2):** the search stands beside the title, so four rows fit where three did.
- **Nothing is lost or reset:** every value stays as it was, a setting you changed from its default mostly stays in sight, the search finds everything and says where it is, "Show all settings" brings the full view.
- **Category screen "Cinema":** on the Flip 2 the facts about a console ran into its posters (D1030).
- **Test:** 946's full check was red for one house rule about a new test file (LowerThumb945), not for the app; fixed.
- **Files:** `ui/`: SettingsLevel, SettingsDialog, SettingsIndex, DialogChrome, ScreenLayoutsUi, GameLookPicker, StatusBarSettingsCard, VoltSettings, GamePresentationSettings, DockBacking, CloudSyncContent, CategoryLooks462, and the texts that name a place in LauncherViewModel, StyleCardBinder, FirstRunDialog, CustomPacks, ImportPreview, ScreenScraperDialog, TgdbDialog, `data/Backup`; `tools/qa/tools/static_checks.py` (a text must name the new places). Tests: SettingsLevel900 (six new), SettingsSheet827, CinemaRoom947, test_qa. Checked: all Settings tests, static checks, QA self-tests, pictures at three sizes (CLOUD RENDER). **NOT TESTED:** on hardware (HW-135).

# Update 946 - Trading cards: the cover keeps its title (2 Jan 2027)
With "Whole covers" off (the default: all games in a row the same size) the card's picture window shows a part of a tall cover. It was the middle part, so the title at the cover's top was halved (D1029); now it is the top part. Nothing changes size or place.
- **Files:** `ui/StyleCardBinder`. Checked: every home drawn again at the Flip 2's size (CLOUD RENDER). **NOT TESTED:** on hardware (HW-134).

# Update 945 - Twin spiral redrawn in a cartoon style; whole covers in the second screen's lists (2 Jan 2027)
- **Twin spiral** (owner: "meant more like this style", with a picture of the card): now a bold cartoon whirl. Wavy-edged flat bands in night, deep blue, sky and mint turn into the middle, and two streams of fire with a yellow core and a dark outline curl in from outside. Our own shapes: none of the card's art, creatures, name or symbols. Dimmer towards the edges and on the brightest bands, so small names stay readable. The own accent and second colour still change it. New simple version for phones before Android 13.
- **Second screen, lists** (Resume, Hero tiles, Arcade, Night, Rental shop, Timeline ...): the small picture beside a name was a square cut out of the cover, so a tall cover lost its top, where the title is (D1028). Now the whole cover in its own shape, in a place that stays square, so all names still start in one line. Terminal keeps its few-block pictures.
- **Files:** `tools/themes/scenes/twin_spiral.agsl`, `preview.html`; `ui/`: ThemeShaders (generated), ThemeSceneLegacy, LowerIcons, theme/ShelfColors; `data/PresetBackgrounds`. Test: LowerThumb945. Checked: compiled as the app's shader, theme / contrast / lower-screen tests, pictures (CLOUD RENDER, browser preview). **NOT TESTED:** on hardware (HW-134).

# Update 944 - a new animated background: Twin spiral (2 Jan 2027)
Owner's wish: an animated spiral background in the spirit of a fusion card. Settings › Theme › Anime › **Twin spiral**: two energies, one fiery and one blue, whirl slowly into each other and become one light in the middle, with painted streaks along the arms, a bright seam where they meet and sparks carried inwards.
- Our own drawing and name; no card's art, name or symbol in it. It takes the theme's two colours, so an own colour changes it too. One turn in 24 seconds; as dark as the other scenes at the edges, so names on it stay readable.
- Offered as a background with the Trading cards and other presets that suggest the holo foil. Phones before Android 13 get a simpler drawn one.
- **Files:** `tools/themes/scenes/twin_spiral.agsl`, `gen.py`, `preview.html`; `ui/`: ThemeShaders (generated), ThemeSceneLegacy, ThemeThumbs, theme/ShelfColors; `data/PresetBackgrounds`. Checked: compiled as the app's shader (ShaderCompile923), its inputs, the theme / contrast tests, pictures in the browser preview. **NOT TESTED:** on hardware - how smooth it runs (HW-134).

# Update 943 - the parts on every preset, with a full library (1 Jan 2027)
Every layout preset with its Edit Home parts, at the Flip 2's, Nova's and Thor's size, looked through for things on top of each other.
- **Timeline, "Release history":** with three or more games in one year the big game name lay over their covers, and the description over the next year's. No second name any more (it stands under the cover); the smaller years end before whatever you put at the foot, also for the other Timeline orders (D1027). A home that already uses this preset keeps its parts: apply it again, or take the logo off in Edit Home.
- **Case flow:** console, time and achievements under the name stand whole again beside the music player (D1024).
- **Small music player:** the song and its artist stand together in the middle; its size is the same (D1025).
- **Circuit on the Thor, Artwork library:** the player and the clip keep a gap to the covers / the panel (D1026).
- **Files:** `ui/`: StyleTimelineHistory, StyleCaseFlow, MusicPlayer, PartSpots; `data/PresetParts`. Tests: PartNames940Test, Polish922RoboTest, PresetHome848RoboTest (VOLTCAP_PRESETYEARS). **NOT TESTED:** on hardware (HW-133.9).

# Update 942 - long names in the popups and on the second screen (1 Jan 2027)
Goes with 940 and 941: the same very long name through every game popup at five screen sizes, and through every second-screen page.
- **Second screen's lists** (most played, last started, trophies ...): a long name was written much smaller than the others. Now one size, two lines where the row has them, else it slides (D1023).
- **Case flow's popup:** under a long name the story was a sliver of half a line; the picture gives way instead (D1020).
- **On the Nova:** Arctic's cover no longer runs under the panel, Airy's name stands whole on three lines, Storage's console tag says the short name (D1021).
- **Every popup's story:** its last line can't lose its feet any more: the lines are measured as they are drawn (D1022).
- **Test:** the full check of 941 failed on one of its two machines in one test of 7725 (Settings, Back from a sub page, counted frames on a busy machine); passes here, also under load. It waits a little longer now; a page that stays open still fails.
- **Files:** `ui/`: GameWindow, LowerCompanions, LowerCompanions2, LowerCompanions3, LowerHalf, WholeRows, WinScenes, WinScenesHomes. Tests: PartNames940Test, SettingsSheet827RoboTest, Companion838RoboTest and WindowLook937RoboTest (another name by VOLTCAP_LOWER_NAME / VOLTCAP_WINNAME). **NOT TESTED:** on hardware (HW-133.8).

# Update 941 - a home's own lines stand still too, whatever the name's length (1 Jan 2027)
Goes with 940 ("Fixed size, so they don't change the size"): the check now also watches the line about the game under its name, in every home.
- **Pocket Quest, Cover details:** the name is one line of one size and slides when it is long. On two lines it pushed everything under it down; in Cover details it also ran up to the story (D1019). **Hero carousel:** its panel keeps one size for a short and a long story, a logo and a written name. **Tile home:** a long name is no longer written smaller (D1017).
- **Console stack, Case stacks, Record crate, Green Core, Twin desk, Arcade (name plate):** one line of one size as well; on the Nova the Console stack's name took a second one.
- **Pocket Quest's strip:** no achievement count on the title of a small disc (D1018).
- **Checked:** the full check of 940 on GitHub failed in four tests that count the source's text calls: they now know the icon-and-words line of 940, which shows its text whole as well. Random keys and taps, 1500 in every home and every popup: nothing crashed, closed popups are not kept in memory (the test itself kept them and ran out; fixed there).
- **Files:** `ui/`: StyleHomes, StylePocketQuest, StyleCoverDetails, HeroCarousel, TileHome, StyleConsoleStack, StyleCaseStacks, StyleRecordCrate, StyleGreenCore, StyleArcade, TwinDesk. Tests: PartNames940Test (two new), PresetHome848RoboTest (SHIFT), Monkey937RoboTest, CategoryTileFullText758aTest, RowInfoPanelFullText694aTest, SessionSummaryFullText677aTest. **NOT TESTED:** on hardware (HW-133.7).

# Update 940 - long names never run under the parts you place; the whole app gone through once more (1 Jan 2027)
Owner: "sometimes if the name of the game is longer than it overlaps"; "Fixed size, so they don't change the size"; "Anything you can improve ... the popups, the layouts, everything".
- **Long names and your parts (D1011):** achievements, the music player or a description put beside a short name lay on a long one. In 30 homes the name now ends before the part and slides in the room there is; it stays on its side and keeps its letters' size. A part put right over the name stays where you put it. One rule: `nameStopsAtParts` (HomeEdit.kt).
- **Parts stand still (D1012):** each keeps the largest room it has needed, so "Play" instead of "Continue" or a longer story doesn't move it. A long description rolls slowly in a box of six lines - fewer where another part stands under it - in place of one line sliding by.
- **Tile home:** a game with a very short name stopped Voltcap (D1009, "Ico"); a name on two lines pushed the categories up (D1010).
- **Resume & discover (D1013):** whole achievement rows only. Counts and badges stand at the foot of small covers, never on their titles (D1014).
- **Popups (D1015):** Hero, Hub, Cross menu and Storage tidied; pale windows have tinted panels and white words on blue keys; titles centred over centred keys; readable small text on the picked row. **Icons (D1016):** Voltcap's own in place of the phone's coloured emoji, in 15 screens.
- **Files:** `ui/`: HomeEdit, HomeParts, HomeCollections, LauncherScreen, TileHome, PlayHeader, ShelfHome, TvRoomHome, StacksArch, TwinDesk, TwinIcons, 21 `Style*` homes, WindowLook, DialogChrome, VoltUi, WinScenes*, CategoryScreen and the 15 screens with icons. Tests: PartNames940Test, Sweep940Test, VisibleText940 (new); `VOLTCAP_PRESETSHOT=steps` and `VOLTCAP_STEPSHAND=1` in PresetHome848. **NOT TESTED:** on hardware (HW-133).

# Update 939 - homes and the second screen with only a few games (1 Jan 2027; 937, 938 and 939 are in qa-939-7db16a4, the one test build)
The same free stretch. All 52 layouts on the main screen and 47 second-screen pages were drawn with a library of two games (CLOUD RENDER), the state right after the first start. Left bare, and filled as 938 did for Channel grid:
- **File select, Hero tiles, Twin icons:** the free places of the page are faint empty files / tiles. Nothing to pick on them, and a full page looks as before. **Pocket camera (D1007):** with Endless on, the same photo stood in the album up to four times; each game is there once, the rest are empty frames.
- **Second screen, Bubble home, Cube menu, Orbit (D1008):** "Surprise me" and "Longest ago" offered the same game side by side; never twice now, and with one other game more about the one you're on stands beside it. **Hero tiles, Resume & discover:** when every game here has been played, that stands in place of a sentence in an empty box.
- **Update over v0.7.2, read in the code:** every setting v0.7.2 saves is still read under the same name except those of the removed power tools; the stick lights' status light kept its place and its choices; no home-app, widget or shortcut entry of the app changed its name. Not a test on a handheld.
- **Files:** `ui/`: StyleFileSelect, StyleHeroTiles, TwinIcons, StylePocketCamera, LowerCompanions2, LowerCompanions3. Tests: FewGames939Test (new); pictures with few games: `VOLTCAP_PRESETGAMES=<n>` (PresetHome848), `VOLTCAP_LOWER_TWO=1` (Companion838). **NOT TESTED:** on hardware (HW-132 points 6 and 7).

# Update 938 - Channel grid stays a full page with few games; the popups and the lower screen under random keys (1 Jan 2027)
The same free stretch as 937. Every dialog (170 pictures), the second screen's pages in both looks, all 60 Settings pages, R1 in eleven layouts and every ready-made look at the Flip 2's size were drawn and looked through (CLOUD RENDER); what was left:
- **Channel grid:** places without a game are faint empty channels, paged and scrolling, in every palette. One game in a category stood alone on the bare background, and "Many channels" had an empty strip at the right.
- **Circuit board's popup:** the first achievement lights the first cell (1 of 24 showed none). "Colours follow the album cover" is spelled like the rest of Settings.
- **The week's flames** (lower pages, Stats, the widget, Play streak) are there at once when a page comes up again; they came up grey and lit a moment later. Another player's are never shown for yours, and changing the player reads them anew.
- **New test, Monkey937RoboTest:** every popup and every lower screen gets random keys and taps while the cover, the facts, the achievements and the library come and go; a short round always runs, `VOLTCAP_MONKEY=<steps>` makes it long. Nothing crashed, nor did the homes.
- **Files:** `ui/`: StyleConsoleHomes, PlayCalendarScreen, WinSceneChip, LyricsStage, SettingsIndex. Tests: Monkey937RoboTest (new), PlayCalendar930RoboTest (one new), Companion838RoboTest (waits for the page it asked for; the calendar read in the background now always ends on the main thread, which made two of its tests fail by chance), Dialogs844RoboTest (left out a style the app draws elsewhere). **NOT TESTED:** on hardware (HW-132.6).

# Update 937 - every game popup looks like its home, two fuller lower pages, next release's notes (1 Jan 2027)
Owner: "Since I cannot do anything at my laptop for the next 12 hours ... can you please do everything in the meantime and then we'll test tomorrow". All 53 popups were drawn beside their homes; the ones that were plainer than their home were redone or filled:
- **Circuit board:** the board runs over the whole screen and the cover sits on it as a chip beside the sheet, with current flowing in and the achievements as a row of cells (`WinSceneChip.kt`). Keys in the board's own color.
- **Spotlight:** the first page is a bill: cover, title, facts and story; without art the console stands in the light. **Live tiles:** the facts are flat tiles of their own, like the home's. **Console hub:** the plate stands on the game's picture, as its home does (metal where there is none).
- **Icon bar, Resume & discover, Timeline, Orbit, Memory card, Panel dashboard, Case flow's neighbors:** wider, a larger cover, the story or achievements bar where there was empty plate, all keys without arrows.
- **Every popup that lists facts:** a small sign beside each fact and a bar for the achievements. Covers stand right beside the words whatever their shape (`rememberCoverRoom`).
- **Lower screen:** Icon bar, Blades, Cross menu and Console hub have a wide Statistics tile with the time and the last seven days in place of eight equal tiles; Resume & discover and Hero tiles show the last seven days under a short Continue list.
- **Library:** the cover stands beside the numbers and the story, as in its home's panel. **Rental shop:** what the game is about, on the tag.
- **D1005:** without covers and with Missing art on Classic the console's name was cut in the small plates of six popups at the largest text; whole or not there now. **D1006:** names in the lower screen's "Not played yet" list get the whole row.
- `docs/claude/RELEASE_NEXT_NOTES.md`: the release notes since v0.7.2 and the way to the release. Nothing merged or published.

# Update 936 - Cube menu's game popup redone, fuller second screen; recaps count PXPlay's own time (1 Jan 2027; in qa-936-c9acc5b, the joined test build)
Owner: "keep imprvoing the 2dns creen"; "Can it somehow read as well whta ive pkayed from pxplay".
- **Cube menu's game popup (owner: "i dont liek the cubr game poipup ... somethign liek thethe first screen on it"):** it is Cube menu's own violet room now, over the whole screen, with the game's cover on the glass cube. The cube turns to the page you are on; a tap on its top opens Details, on its right side Achievements (with how many you have), on the small cube Options, on the cover the game. Name, facts and keys stand beside it, a size larger. The cover flies from the row, lands on the cube's front and turns with it, and back (`WinSceneCube.kt`; the old slab is gone).
- **Few covers stand in even rows:** four of them are two and two and as large as the room allows, not three and a lonely one below (`lowerFewGrid`). More than a page of games keeps its grid, so nothing changes size while you go through them.
- **A game nothing is known about yet:** in Disc station the "More on ..." covers now stand where a hole was; in Night menu, Pocket Quest, Rental shop, Timeline and Arcade its cartridge or case uses the room that was empty under it.
- **A new game with few facts** (Cinema, Card binder, Terminal, Green Core): a row of covers of the same console stands at the foot of the column, always the same size and place (`LowerAlikeRow`). Not while the game's next achievement may still come to that room.
- **Memory card / File select without saves:** the free slots fill the box in rows like a real card, and the words stand right under them.
- **Card binder, large text (D1003):** the next achievement's last line was cut in half. Whole lines only now, and the cards make room for them.
- **Timeline:** this week's seven days out of the play calendar stand on its lower page, a flame on each day you played and the days in a row in words; a press opens the calendar on the main screen.
- **PXPlay in the recaps:** week, month and year, their totals in Stats and "Remove apps" count the time in PXPlay itself as the play calendar does (932), by its name and with its icon. **D1004:** opened from Voltcap as an app it counted twice in the calendar; once now.
- **Files:** `ui/`: WinSceneCube (new), WinPagesCube, CubeHub, WinSceneFamilies, GameWindow, LowerMore, LowerIcons, LowerCompanions2, PlayCalendarScreen, YearRecapDialog; `data/`: YearRecap, PlayCalendar, ContinueApps, OtherDevices. Streams932Test (one new); CubeWindow936RoboTest (new); Fixes842RoboTest waits for the home it measures (it failed 935's full check on one of two machines; the app was fine); Tests: Continue844RoboTest (five new), PlayCalendar930RoboTest (one new), Dialogs837RoboTest (can draw its windows in a layout's look: `VOLTCAP_DIALOGS_LAYOUT`).
- **Checked:** the lower screen's tests for all layouts at both text sizes (CLOUD RENDER), Cube's popup at five screen sizes and both text sizes, static checks strict, QA self-tests. **NOT TESTED:** on hardware (HW-131).

# Update 935 - the main line and the second-screen line joined into one (1 Jan 2027, owner: "Yes")
- `claude/sleepy-darwin-fo12qy` (835 to 850: a second-screen page of its own for every layout, windows in the layout's look, the three second-screen modes) is merged into `claude/volt-iq-museum` (835 to 934: calendar, PXPlay, museum, Volt IQ, the 80 % wake fix, Case stacks, Settings). A test build only: no release, no pull request, main untouched.
- **Where both had fixed the same thing** one fix stays, mostly this line's (pictures that fail to load, logos, sliding text, achievement rows, popups that now all use the shared window). Colours in windows go through the second-screen line's `winTint` / `winInk`, which fall back to this line's `inkTint` / `panelInk`: pale themes and a layout's own window colours both read.
- `QuickSettingsCard` (R1) had outgrown the compiler once both changes were in: the home's tiles are their own function (`HomeTiles`).
- **Found by joining:** a category picked by its name on the lower screen skipped an empty one (D1002; the main screen has opened it since 893). A game's own cover that no longer loads gives way to the one that was found, in the classic row, Grid and Tile home (it went straight to the drawn one). "UNLOCKED" on a pale window reads. Five last "favourite" on screen are "favorite".
- The compiler has the 6 GB the release build already had (`gradle.properties`): the joined app did not fit in 4.
- **Checked:** every test either line had touched, static checks, QA self-tests; both screens as CLOUD RENDER. **NOT TESTED on a handheld:** the joined build as such (HW-130) and what HW-61 (second screen) 17 to 19, HW-128 and HW-129 list.
- **Numbers:** both lines counted updates, defects and hardware checks side by side. Defects of the second-screen line are `DS607` to `DS656` in tools/qa/defects.json (its code and notes still say D6xx); its HW-60 and HW-61 are the two entries marked `claude/sleepy-darwin-fo12qy`; its updates stand below under "THE SECOND-SCREEN LINE".

# Update 934 - the Thor's second run of qa-932, PXPlay with the owner at the handheld (D1000, D1001; 1 Jan 2027)
- **PXPlay works on the Thor** (QA device): the owner picked a PS5 game in PXPlay's own page, its name was read by itself, it is in the library with its window; cancel leaves nothing. Open: its real cover and story, the key's size, the calendar.
- **D1001:** another app's widget that is still empty a moment after it was put on the Widget Board is asked for again (after 1.5, 4 and 10 seconds, with its size told anew). Why the clock's first picture got lost once isn't known.
- **D1000:** the isolated QA app writes down what a blocked Play would have started ("LAUNCH planned"); it stopped before that line. Nothing starts.
- "App settings" of a game out of another app says "Android's page for the app it came from", not "for its emulator".
- Files: LauncherViewModel.kt, ui/WidgetBoard.kt, ui/LauncherScreen.kt, ui/GameOptionsDialog.kt. Test: WidgetGames931RoboTest. On hardware NOT TESTED (HW-129).

# Update 933 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - the Thor's results of qa-932
- **Case stacks with a direction held (D137, D965):** measured on the Thor: 24 to 37 % of the frames late instead of 99 %, and handing pictures to the graphics chip takes 0.5 ms instead of 18. Most likely the narrower layers of 929; not proven alone.
- **Edit Home, Start (D998):** the press that ends Edit Home no longer opens the lit game's Options too.
- **Edit Home, + Add without a free place (D999):** "Play streak" in Tile home was ticked and never seen. A part added by hand now stays on the home screen where Edit Home shows it, is selected, and a line says that it lies over something and can be moved.
- **Widget Board:** a widget just added is scrolled to; it stood below the edge and the press seemed to do nothing.
- **PXPlay, "Which widget?":** the widget for a game ("Start PS5 game") comes first and is lit.
- **Cube menu's options:** one sentence and "More" instead of six lines.
- **Files:** `ui/`: HomeEdit, HomePartsQuick, LauncherScreen, SettingsDialog, WidgetBoard, PinShortcutActivity, StyleHomeSettings. Test: ThorFixes933Test (new). Evidence: docs/qa-evidence/hw-20270101-932.
- **Checked (simulator):** the tests that name these files, static checks strict, QA self-tests. **NOT TESTED:** on hardware (HW-128).

# Update 932 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - PXPlay's own days in the play calendar (in qa-932-7eebdff)
Owner: "Can it somehow read as well whta ive pkayed from pxplay".
- **Games started inside PXPlay:** with "Show in Continue playing" on for PXPlay and Usage access allowed, the play calendar shows the days and the time under "PXPlay", and they count for the days in a row. Which game it was, PXPlay tells nobody: the calendar doesn't guess. The same for the other streaming apps (Moonlight, Steam Link, GeForce NOW ...). Counted from now on, nothing from before.
- **Never twice:** the time of a game started from Voltcap (931) is taken out of the app's.
- **Lower screen's tools:** a switch for the "Play calendar" widget beside the others, and in the Settings search.
- **Files:** `data/`: ContinueApps, PlayCalendar, PlayReady. `ui/`: SecondScreenTools, SettingsIndex, VoltHelp. Test: Streams932Test (new).
- **Checked (simulator):** Streams932, ContinueApps450, PlayCalendar930, the settings search. **NOT TESTED:** on hardware (HW-127.6). The weekly / yearly recaps don't show this time yet.

# Update 931 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - games out of PXPlay, each its own game here (in qa-932-7eebdff)
Owner: "Can it somehow read as well whta ive pkayed from pxplay and export pxplay like launching from voltcap directly into that gqme".
- **Starting a PS5 or PS4 game straight from Voltcap:** Settings > Library > "PXPlay games" (or PXPlay's window > Options, or PXPlay's own "Add to home screen"). PXPlay 9 offers a single game as a home-screen widget; Voltcap keeps that widget to itself, makes it a game with cover and story, and Play presses it. Name read off the widget, else typed; PlayStation 5 or 4.
- **What was played:** games started this way count like every other: play time, Continue playing, the play calendar. **Not possible:** games started inside PXPlay itself. It gives its list to no other app; the PlayStation account could, but only with a login key as strong as the password, over a way Sony doesn't support. Not built.
- **The same card** now takes any app's widget: as a game, or on the Widget Board. A widget with a closed settings page is set up properly there (D997).
- **A pinned game's window** has no "Emulator for ..." and no "Achievement matching" any more (they did nothing there).
- **Files:** `data/`: PinnedShortcuts, GameLauncher. `ui/`: PinShortcutActivity, SecondScreenTools, SettingsDialog, LauncherScreen, VoltHelp. AndroidManifest (CONFIRM_PIN_APPWIDGET). Test: WidgetGames931RoboTest (new).
- **Checked (simulator, a made-up widget, INJECTED):** the whole way from adding to pressing, cancel, an older PXPlay, games saved before. **NOT TESTED:** with the real PXPlay, on any handheld (HW-127).

# Update 930 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - a play calendar with a streak flame (in qa-932-7eebdff)
Owner: "Maybe also add a calendar to the app with like a hot streak of playing games and on which day what I did; it can be previewed either as a 2nd screen thing or a new thing like a widget or like a thing like Save Vault".
- **A page of its own:** the month with the cover of the day's most played game, its time, a warmer field the more was played, a flame line under days in a row, a cup on days with achievements. Beside it the chosen day: which games, when, how long, what was unlocked. Days without records say so, nothing is made up.
- **Ways in:** Stats (Hub and Settings), L1 shortcut, the second screen's dock.
- **Small:** "Play streak" as a home part (Edit Home > + Add, off by itself), "Play calendar" on the Widget Board in three sizes.
- D-pad day, L1 / R1 month, A the day's games, Y today, B back; tap and swipe too. First day of the week and clock as Android has them. Time over midnight counts for both days.
- **Files:** `data/`: PlayCalendar (new), YearRecap, RecapAchievements, BuiltinShortcuts. `ui/`: PlayCalendarScreen (new), StatsContent, HubScreens, LauncherUiFlags, LauncherScreen, SettingsDialog, ShortcutsPanel, SecondDockShortcuts, CompanionHub, WidgetBoard, HomeEdit, HomePartsQuick, HomeParts, PartSpots, PresetPreview, StyleTimelineHistory, UiIcons, TestHooks. Tests: PlayCalendar930Test, PlayCalendar930RoboTest (new).
- **Checked (simulator):** both tests with real key presses, CLOUD RENDER at seven sizes, x1.3 and light. **NOT TESTED:** on hardware (HW-126).

# Update 929 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - the Thor's results of qa-924 (in qa-932-7eebdff)
- **Case stacks with a direction held (D137, D965):** the Thor found where the time goes: pictures sent to the graphics chip again in every frame. Spines, sides and lying cases are now handed over once as fixed pictures, and a case seen from its spine no longer takes a layer as wide as the whole case. Same picture but for finely smoothed edges. **Whether it is faster is not known yet;** `held925.sh nogpu` compares old and new in one build (HW-126).
- **Stats without play time (D995):** a gap above the card.
- **Lower screen, Music with nothing playing (D996):** the Lyrics stage has the sign, the line and the key too.
- **Files:** `ui/`: BitmapCompat, Case3D, RealMedia, CoverCases, StyleCardboardBox, StyleCaseStacks, StatsContent, LyricsStage, SecondScreenHome, TestHooks; `tools/qa/device/held925.sh`. Test: ThorFixes929RoboTest (new).
- **Checked (simulator):** every test that names a file of 929 to 931, static checks strict, QA self-tests.

# Update 928 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - Settings without walls of text (in qa-932-7eebdff)
- **Layout options and other long explanations:** one sentence says what it is; a small "More" opens the rest right under it (`LongNote`, `splitNote`). Nothing was cut. Steps, sign-in, privacy and permission texts stay whole.
- **Move & resize (Edit Home):** three short lines and the buttons as small pictures instead of ten lines of text.
- **Interface style:** only the line of the style you picked, not all eight.
- **Pocket classic, Pocket ribbon, Green Core without games:** "No games yet"; A on Pocket classic's game panel and in Green Core's games leads to the ROM folders.
- **Files:** `ui/`: DialogChrome (LongNote), SettingsDialog, VoltSettings, PocketClassic, PocketRibbon, StyleGreenCore, and the layouts' own options; `data/Features.kt` (a line per interface style). Tests: LongNote928Test, LongNote928RoboTest (new).
- **Checked (simulator):** all 241 test classes that touch these files, static checks strict. CLOUD RENDER of the pages. **NOT TESTED:** on hardware.

# Update 927 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - the handheld no longer keeps waking at 80 % (D992, owner's report)
- **What happened:** where the 80 % limit cuts the charger off (`input_suspend`, the Flip 2), Android says "not plugged" and lights the screen. Voltcap took that for a pulled cable, let go, the charger came back (the screen lights again), and it was still 80 %: cut off again, every 1-2 seconds.
- **Now:** "not plugged" while Voltcap itself holds the charger off counts as its own doing. It stays off until under 77 %, and on the way down from above 80 % until it is there. A cut-off left from before a restart is taken over (the charger stayed off until the next reboot).
- **Retroid:** the switch that only stops the battery and leaves the charger online (`battery_charging_enabled`) is tried before the one that cuts the charger off. The check 12 s after a stop still adds the next switch when one is too weak. The AYN's switches and their order are unchanged.
- **Left:** a handheld with nothing but `input_suspend` still wakes once when it stops and once when it charges again. On the Thor the cause is not known yet (HW-124, reading only).
- **Files:** `device/ChargeLimiter.kt`. Test: ChargeLoop927Test (new).
- **Checked (simulator):** ChargeLoop927, ChargeWake451, ChargeFastStop450, Batch500. **NOT TESTED:** on any handheld; the QA app never touches charging, so this shows only in the published app.

# Update 926 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - homes without games, and three small looks (in qa-932-7eebdff)
- **A home without games (D990):** a card with a picture, what is the matter and what to do about it, in all 53 layouts; it was one small grey line, in Hero nothing at all. An empty library has "Add games" on it, and A goes to the ROM folders too (closing them leads back to the home). Pocket classic, Pocket ribbon, Green Core, Pocket Quest and Cube menu keep their own menu on A.
- **Dashboard without games (D991):** the category's name no longer lies on the title.
- **Achievements as badges:** the percentage stands directly under the name, without an empty line between.
- **A save without a 3D icon:** one calm page, no bare panel beside it.
- **Panel dashboard:** the next channel's name can be read, the stray light bar under it is gone.
- **Files:** `ui/`: StyleHomes, LauncherScreen, LauncherUiFlags, BadgeWall, SaveInspect, StylePanels, StyleBlades, StyleBubbles, StyleCinema, StyleArctic, StyleDashboard, StyleHeroTiles, StyleMagazine, StylePocketCamera, StylePocketQuest, StyleRentalShop, StyleTerminal, TwinDesk, TwinIcons, TwinShowcase. Tests: EmptyHome926RoboTest (new), StatusGallery791RoboTest (mode "none").
- **Checked (simulator):** the tests that name these files, static checks strict. CLOUD RENDER of all 53 homes without games. **NOT TESTED:** on hardware (HW-123).

# Update 925 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - a measuring tool for Case stacks, two small looks (in qa-932-7eebdff)
- **Case stacks with a direction held (D137, D965): no fix, the cause is not found.** CLOUD: the home's own work per frame is the same in All and in one console, and no picture is made on the screen's thread. Instead of a third guess there is a 3-minute check for the Thor: `tools/qa/device/held925.sh` switches one thing off at a time, `framestats.py --stages` names the slow part of a frame (HW-122). It has not run on a device yet.
- **Choose a category (D989):** a picture that can't be read no longer leaves an empty place, the category's symbol stands there.
- **New game card:** "NEW ARRIVAL" and the console's line are a little larger and lighter.
- **Looked at:** all 186 popups in the light theme Lobby; nothing cut, everything readable.
- **Files:** `ui/`: CategoryLooks, NewArrival. Tests: LookPicture925RoboTest (fails on the old code), WholeHeld925RoboTest (a measurement, only on request). Tools: held925.sh, framestats.py, test_qa.py.
- **Checked (simulator):** the tests that name these files, static checks strict, QA self-tests. **NOT TESTED:** on hardware.

# Update 924 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - the Thor's results of qa-921, and the Twin layouts on a 4:3 screen
- **From the AYN Thor (qa-921-60c34f4, QA device, 0 crashes, docs/qa-evidence/hw-20270101-921):** verified: D967, D968, D969 (dark box), D970 to D974, the icons. Failed: D966. Not better: D965 (memory after held presses in Case stacks), D137.
- **What should I play? (D966):** the strip of kinds looks again whenever it has come to rest, so the kind you are on can't be left out of sight; what your finger moved stays. Every chip strip of the app uses it. CLOUD: the tests fail on the old code for a tab that grows in front; the Thor's exact case didn't happen in the simulator, so the Thor has the last word (HW-121).
- **Twin desk, Twin icons, Twin showcase on a 4:3 screen (D988):** they fill the width, Twin desk's calendar is half as large again, the lit row's frame is whole.
- **Checks:** NativePagesFile732aTest knew File select's old heading colour (923).
- **Files:** `ui/`: WholeChipRow, TwinScreens, TwinDesk. Tests: StripRest924RoboTest (new), VoltIqKeys910RoboTest, Polish923Test, Align815Test, NativePagesFile732aTest.
- **Checked (simulator):** every test that names a file changed in 923 or 924, static checks strict, QA self-tests. All 53 homes drawn at the Nova's size and looked at. **NOT TESTED:** on hardware.

# Update 923 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - the main screens and all 207 backgrounds looked at (NOT in qa-922-e1cd602)
CLOUD RENDER, the backgrounds drawn in a browser; no handheld yet (HW-120).
- **Backgrounds that showed straight cuts (D982):** Leaf shade (every leaf whole and its own, the branch tapers), Night drift (round lights, some were cut square), Summer festival (even light between the lanterns, lanterns on their strings, people instead of spikes), Terra (the cracks were cut in blocks), Mountains forming (the front hills looked like boxes), Hex lattice (a tile at the edge in two parts), Handheld boot (notches in the casing's rim; its cursor whole, its heart a heart), Summer sky (half a lens spot under a cloud).
- **Cover tunnel (D983):** each frame keeps its whole turned outline; its edges were big white slabs, and the turn jumped back every time the tunnel started over.
- **Pictures keep their shape (D984):** the cover on 16-bit cartridge and Handheld, the suns and rays of Comic pages; they were squashed or stretched to their box.
- **A long song name on a label (tape, polaroid, magazine, holo card ...) takes two lines (D985);** it shrank to a sixth of its size and was then cut with "...".
- **File select's window (D986):** the name follows the same rule as the block's front, so it is dark on a yellow or pastel file (it was white); the page's name and the stars stand on a dark tab like the console's.
- **Homes:** Arcade's facts and Magazine's numbers show on a small screen too where there is room; Orbit deck's name stands clear of the disc; Pocket classic reaches the sides of a 4:3 screen; the empty music screen has its sign; the names beside Hero carousel's wheel are larger and brighter.
- **Layout presets (D987):** a press on Apply right after picking one of the other backgrounds could still put the one before it on.
- **New check:** every background goes through Android's own shader compiler in the tests (`ShaderCompile923RoboTest`). Until now a slip would only have shown on the device, as the plain fallback picture.
- **Files:** `tools/themes/scenes/`: chill_shade, art_tunnel, calm_drift, festival, terra, mountains, comic_panels, cartridge_16, handheld, chill_hex, handheld_boot, cel_sky (then `gen.py`: ui/ThemeShaders, preview.html). `ui/`: NowPlayingScene, WinScenes, LyricsStage, StyleArcade, StyleMagazine, StyleOrbitDeck, PocketShared, HeroCarousel, WinPagesFile, PresetsCard. Tests: Polish923Test, ShaderCompile923RoboTest (new); WindowSweep893 starts from its own state (a colour and a width another test had left behind), ManyConsoles908 steps at a display's pace, Batch478 reads the whole function. Nothing to copy (edited in `app/`).
- **Checked (simulator):** 87 related test classes, the window sweep over all layouts and sizes, all 188 scenes through the shader compiler, static checks strict, QA self-tests. **NOT TESTED:** on hardware.

# Update 922 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - every game window and every page of the lower screen: no empty halves, pictures for words (NOT in qa-921-60c34f4)
Every window of all 53 layouts looked at - main page, Details, Achievements, Options and More, a full game and a nearly empty one, the light theme, large text - and every page of the lower screen. CLOUD RENDER; no handheld yet (HW-119).
- **Options in a game's window:** each line has its sign (star, music note, book, flag ...) in 28 window styles. The styles with marks of their own (Arcade, Pocket camera, Terminal, Circuit board's jumpers, Magazine's scissors ...) keep them; TV room is as it was.
- **Empty halves of windows** carry the game's story, whole sentences only; what stood there before keeps its room. Nothing is made up: a game without a story gets none.
- **Lower screen:** the few folders fill the Games page, every column whole; Music with nothing playing shows a record and your music apps; a page with nothing for a game (no clip, no guide) shows the game itself beside how to get it; Details of a game without pictures stands on its console's colour instead of grey; taller boxes on Performance, signs on the Widgets board.
- **Stats:** the number first, its label under it, as on the Profile - a long label pushed one number below the others. **Save vault, Inspect:** a save without a 3D icon stands there flat; it was a line of text on an empty page.
- **Small faults:** D975 (Timeline over News, came with 921), D976 to D981.
- **Files:** `ui/`: WinOptionIcon, WinRestStory (new), WinScenes, WinScenesHomes, Homes2, Console, Arcade, More, Styled, the WinPages files, PerfPage, PerfSettingsCard, SecondGamesPage, SecondScreenHome, SecondScreenDetails, WidgetBoard, GuideSecondScreen, StyleTimelineHistory, StatsContent, SaveInspect, SaveExplorer. Tests: Polish922RoboTest (new); Batch478Test, Polish868Test, NativePagesDisc682azTest (say what the code says now); PresetHome848RoboTest (real options in the drawings). Nothing to copy (edited in `app/`).
- **Checked (simulator):** the new tests and every test that names a changed file; strict static checks; QA self-tests. **NOT TESTED:** on hardware.

# Update 921 (1 Jan 2027, cloud session, branch `claude/volt-iq-museum`) - icons where there were only words, pages with nothing on them (NOT in qa-920-813c18d)
All 187 popups at 853x480, all 74 pictures of Settings and all 57 of the homes looked at; the changed popups also at 640x480 with large text and in the light theme. CLOUD RENDER; no handheld yet (HW-118).
- **Icons (`UiIcons.kt`, one place for them):** Sort games, a game's status, + Add and Elements in Edit Home, the second screen's pages, the boxes in Stats, Profile, a game's play stats and the recaps, the accounts' cards (the status dot sits on their corner), a console folder's menu. Emulators and the emulator picker show the apps' own icons; what is in use has a tick.
- **An empty page that named a setting has a button that opens it (D972):** the achievements hub, Profile, RomM and a game's Steam achievements said "Settings > Accounts > ..." and left you to find it. Steam's page also offered "Try again" with no account to try with.
- **The recap on the first days of a week, month or year was always an empty page (D973);** "Last week / month / year" is one press (A) away on it now.
- **Timeline with one period (everything never played, or one year) left the lower half of the screen empty and said "Never played" under every game once more (D974).** Its one row takes the room now; the heading says it once.
- **Resume home:** Achievements and Details were plain dark squares for a game with nothing to show yet; they carry their sign, large and faint. **A guide's chapters:** a sign before each, a tick at the one you're at (was a dot before its name).
- Nicer, with the same content: the lower screen while a game runs (the cover fills its height, facts with icons), Who is playing?, What's new (headings and points), a game's play stats (boxes), the lower screen without a game.
- **Files:** `ui/`: UiIcons (new), DialogChrome, SortDialog, CollectionDialogs, HomeEdit, HomeEditSession, EmulatorSettingsDialog, EmulatorPickerDialog, InspectChoice, FolderIcons, StatsContent, SettingsDialog, GamePlayStats, YearRecapDialog, HubScreens, RommBrowser, AchievementListDialog, SteamAchievementsUi, GuideSecondScreen, SecondScreenDetails, WhoIsPlaying, WhatsNew, CompanionActivity, SaveVaultLooks, ScreenLayoutsUi, LauncherScreen, StyleTimelineHistory, StyleConsoleHomes, GuideScreen. Tests: Polish921RoboTest (new), Dialogs837RoboTest, TimelineHeading823RoboTest, DialogChromeFullText713aTest (compares source text). Nothing to copy (edited in `app/`).
- **Checked (simulator):** the new tests and those of the changed screens; strict static checks; QA self-tests. **NOT TESTED:** on hardware.

# Update 920 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - popups that never rested, the museum's button row, Case stacks' memory
Results taken in: docs/qa-evidence/hw-20261231-918 (AYN Thor, 0 crashes): D964, the museum, the theme list and the overlays PASS; D965 (memory) not better.
- **Popups with a label too long for them kept being laid out for ever (D970).** Android tries such a popup narrow first, then wide; each try made the sliding text ask for another round. It costs battery and warmth, and stops the popup answering at worst. Two causes, both gone: a text goes by the width it is really placed at, and Android's sliding part only gets to know that width. A text that fits the wide popup stands still in it now (837 left it sliding).
- **Volt Museum (D971):** the row of buttons no longer stands on the last line of a picture's plaque. At the entrance it is shown in full.
- **Case stacks' memory and speed (D965, D137):** the fronts made ahead for games without a cover are drawn small from the start and given back at once (up to 96 of them were drawn at full size, 1.3 MB each and more, and left for Android to clear away). The same drawing, compared for 16 consoles. **Not measured on a handheld.** The Thor's runs showed no leak: a minute later all were back at 352 to 375 MB.
- **Files:** `ui/`: FitText, ScrollingName, MuseumScreen, Case3D, RealMedia. Tests: PopupRest920RoboTest (new), ManyConsoles908RoboTest, MuseumPage911RoboTest. Nothing to copy (edited in `app/`).
- **Checked (simulator):** the new tests, the museum, case and text tests; strict static checks; QA self-tests. **NOT TESTED:** on hardware (HW-117 steps 5 to 7).

# Update 919 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - popups end softly, the chosen tab always in view, times as the handheld writes them (NOT in qa-918-fb8aefb)
All 186 popups at 640x427 and all 53 homes at 640x480 (12 games, 3 games, the last game) looked at. CLOUD RENDER; no handheld yet (HW-117).
- **What should I play? opened on the kind you used last, and that kind could be out of sight (D966).** In the strip of tabs every screen shares (`WholeChipRow`): a chip the D-pad was on was forgotten at the next redraw, and Android's own scroll to a chip that was lit for a moment was never undone. The lit chip is kept whole now, and once the light leaves the strip it is back on its own chip.
- **Popups ended in a hard line above their buttons, cutting letters and buttons in half (D967).** The edge fades where there is more, and what the D-pad lights stops clear of the fade (`ClearOfFade`): every `ShelfDialog` and menu, the app drawer, Apps in your library, the cartridge picker, the screensaver's themes, the release notes.
- **Dates and times (D968):** the achievements timeline and the overlay showed the site's time (UTC); "this month" counted by it. They are the handheld's now, in 12 or 24 hours as Android is set, as are the played sessions and the System widget. A release's day is in words.
- **Game shelf (and its window): the game pulled out stood as an empty dark box while its scans were looked up (D969)**, with a ScreenScraper account and slow or no internet for many seconds. After 1.2 s its case with its cover shows now (`SCAN_WAIT_MS`); a scan found later fades in over it. Quick answers and handhelds without an account: as before.
- **Updates page:** the whole release notes, without GitHub's marks (it stopped after 800 letters).
- Words: the DS case picker in plain words; "Nothing played this month yet"; a gap before the count on Arctic Panes' long names.
- **Files:** `ui/`: AchievementViews, AppDrawer, AppsLibraryDialog, CartShellPicker, CategoryLooks462, DialogChrome, DsCases, EarnedDay, GameWindowBanner, HeroCarousel, HubScreens, RaOverlayView, SettingsDialog, ShelfHome, UpdatePrompt, UpdatesUi, WholeChipRow, WidgetBoard, WinScenes, YearRecapDialog. Tests: PopupEdge919RoboTest and ShelfWait919RoboTest (new), VoltIqKeys910RoboTest, EarnedDay876Test. Nothing to copy (edited in `app/`).
- **Checked (simulator):** the kind-in-view test fails before the fix and passes for all seven kinds; every row of a long popup and menu, down and up, stands clear of the edges; the popup, dialog, strip, update, recap, achievement and category tests; strict static checks; QA self-tests. **NOT TESTED:** on hardware.

# Update 918 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - the Thor's findings of qa-917-9236b5b (D964, D965)
Results taken in: docs/qa-evidence/hw-20261231-917 (Thor only, 0 crashes): **the museum opens by itself, 5 of 5 times (D956)**; D954 and D957 to D960 verified.
- **What should I play? (D964):** the kind you are on stands whole, clear of the fade at the edge. The cause was in the strip every home's categories use too: the light arriving on a chip stopped the strip half way.
- **Case stacks' memory (D965):** big pictures that were only made for a small copy are given back at once. Not proven to be the cause: to be measured.
- **Case stacks' speed with All held (D137): not better, nothing new tried here.**
- **Files:** `ui/WholeChipRow.kt`, `ui/RealMedia.kt`, `ui/Case3D.kt`; test `VoltIqKeys910RoboTest` (five new cases). Nothing to copy (edited in `app/`).
- **Checked (simulator):** the new test fails on 917 at four screen sizes and passes now; the strip, chip, case and stacks tests; strict static checks. **NOT TESTED:** on hardware (HW-116). In qa-918-fb8aefb.

# Update 917 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - the Thor's findings of qa-915-9653854, and things that looked off at the normal text size
Results taken in: docs/qa-evidence/hw-20261231-915 (Thor only, 0 crashes). In qa-917-9236b5b. No handheld yet for what follows: HW-115.
- **The museum didn't open on the Thor (D956, the serious one):** the home stayed and Android said the app isn't responding. The page's window opened with the 3D rooms already in it and waited for their first picture. They come once the window is on the screen (`OnceWindowShows`), the way the tester found working.
- **Stripes on pictures further away (D957):** the depth was asked for too coarsely; 24 bits first now, and a picture stands a little further before its mat.
- **Automatic picked Light on a 16 GB handheld (D958);** B after changing the list to rooms did what it does in the list (D959). **A tap on the floor walks there** (new; it did nothing).
- **What should I play? (D960):** in a kind without games the light stays on your kind instead of "Anything".
- **Case stacks, first time through a long row (D954):** a case whose front isn't made yet shows its console instead of an empty colour, and the Thor makes as many ahead as it has memory for (it counted as a small handheld).
- **At the normal text size** (all 186 popups and 53 homes looked at): long console names stand whole or as their short name on the category pages (Archive, Cinema's cards and the others with `LookName`) instead of sliding past; Cover details says the console once, not twice; the screensaver's themes stand beside each other instead of one per line; Overlays over games shows the four corners as little screens, one under the other; controller colours in one row; Stats' tiles the same height; real previous / next signs on the Now playing widget.
- To copy: app/src/main/java/com/shelf/launcher: device/MemoryBudget; museum/MuseumGl, MuseumRooms, MuseumShaders, MuseumWalk; ui/Case3D, CategoryLooks, FitText, LightsPopup, MuseumScreen, QuickSettings, RealMedia, SettingsDialog, StatsContent, StyleCoverDetails, VoltBuddy, VoltUi, WhatToPlayDialog, WidgetBoard. Tests: Museum917Test (new), MuseumPage911RoboTest, VoltIqKeys910RoboTest, ManyConsoles908RoboTest.
- The emulator trial can run on Android 13 (`api`: 33), the Thor's version. **D956 does not show there** (run 53006146574, the old code, every check PASS): its cause is inferred from the Thor's log and from the way round that worked on it (the page opened as a list, the rooms switched on in it); only the Thor can prove the fix.
- Volt no longer says "I checked these for you" over games that can't start yet (What should I play?, Travel).
- Left: D934, D961 to D963 (only at the largest text, which 916 took out).

# Update 916 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - the bigger text sizes are gone (owner: "it just looks off and bad"; NOT in qa-915-9653854; in qa-917-9236b5b)
- **Settings, Theme, Size & text: "Large" and "Larger" removed**; Small and Normal stay. A bigger size saved before (also from a backup) shows as Normal (`TEXT_MAX`); no other setting is touched.
- **Easy to see** no longer makes the letters bigger; its frame, contrast and heavier letters stay. Its texts in Settings and the first start say so.
- Left as they are: "Size" (cards, text and popups together: Compact / Default / Large) and Android's own text size, which Voltcap follows.
- To copy: data/AppearanceStore, ui/EasySee, ui/FirstRunDialog, ui/SettingsDialog, ui/theme/Theme. Test: EasySee901RoboTest (a saved bigger size shows as Normal; Easy to see changes no size). 30 test classes that touch these files and the strict static checks pass. No handheld yet: HW-114; HW-112 and HW-113 are not needed any more.

# Update 915 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - every popup and page at the largest text (in qa-915-9653854)
All 186 popups, pages and lower-screen pages looked at at 790x444 x1.6 and 640x427 x1.3. CLOUD RENDER; no handheld yet (HW-113).
- **Music on the lower screen (and the full player): the play keys were squeezed to slivers at large text.** They keep their size now; where it's low, "PLAYING FROM" and the artist's empty second line go first (`playerInfoRoom`, `musicCardRoom`). Nothing changes where there's room; the designs stay as they are.
- **Category pages:** at large text a console's long name that doesn't fit stands as its short name ("SNES") instead of sliding cut: Cinema, Stage, Constellation, Archive, Drawers, Vault, Channel menu, Arctic, Blades, Dashboard, Grid, Wall (`LookName`). A name you gave a category yourself stays. Stage's plate no longer cuts its letters, Archive's small labels stand still, Cinema's facts line is clear of the posters.
- `FullTextOrShort`: looks at the height it has too; a centred label's short form is centred.
- **Badge wall:** "18 % / 10 pts" on two lines at large text (all of them slid at once). **Lower screen, Add to dock:** app names whole ("RetroArc / h").
- To copy: app/src/main/java/com/shelf/launcher/ui: FullMusicScreen, MusicPlayer, CategoryLooks, CategoryLooks462, PlatformBrowser, FitText, BadgeWall, SecondScreenHome. Tests: LargeText915RoboTest (new: the keys' size at five sizes, the short name), Dialogs837RoboTest, PlatformBrowserFullText678jTest.
- Tests after the build (no app code): LargeText915RoboTest sends the frame notifications; WholeHome894RoboTest waits until the home it measures is on the screen (it failed once on one of the two machines: the home before was still drawn; a home that never comes is a failure now, it used to pass).

# Update 914 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - the windows' own pages at the largest text (NOT in qa-911-3be2538)
The Achievements, Details and Options pages of all 53 windows looked at. CLOUD RENDER; no handheld yet (HW-112).
- **Achievements: the one you stand on is whole, its description too, in every window.** Before, about half cut it (Storage menu, Live tiles, Memory card, Arcade, Cardboard box, Terminal, Hub, Side menu, Twin, Cinema, Library, Airy, Disc station and more). In a low window with very large text (`LocalTightRows`) what is only for show gives way: "Not yet" under a locked one, the tally, the bar's margins, a badge is a little smaller. An earned one keeps its date. Storage and Twin never had 894's stepped-down letters; they have them now.
- **Details opens at its top in twelve windows** (Tiles, Channel grid, the shelf cards, Blades, Night, Storage, Twin): they went straight to the story, year / maker / genre scrolled out of sight. `OwnPageRoom` in `NativePageKit.kt`.
- **Record crate:** on Details and Achievements Play stood out of sight above the other key: the page kept Info's place in the stack.
- **Case stacks:** "Entertain-ment" broken in two: the console's short name there. **Disc station:** the "never played" note has its own line where the two don't fit side by side.
- `WindowSweep893RoboTest`, two new rules on every screen size: the lit achievement is whole; a page opens at its top.
- **The full check of `d8495815` (GitHub run 52976672868) failed 7 of 7073 tests; all fixed.** In the app: the museum's pictures asked for a hardware bitmap in a way that stops the app on Android 7 (`MuseumArt.square`, now `isHardwareBitmap()`); "How it is drawn" (museum) was missing from the Settings search; Disc station's note (above). In the tests: `Labels460Test`, `PanelHold456Test`, `PocketMedals770aRoboTest` and `SettingsSheet827RoboTest` still described the app before 899 - 912; `ManyConsoles908RoboTest`'s limit is 220 instead of 150 (GitHub's computer: 175 and 158; before 912: 299 and 286, so it still catches the old fault).
- To copy also: museum/MuseumArt, ui/SettingsIndex.
- To copy: app/src/main/java/com/shelf/launcher/ui: NativePageKit, StyleMemoryCard, WinPages Airy / Arcade / Box / Bubble / Camera / Case / Cinema / Core / Disc / File / Gallery / Hero / Hub / Library / Live / MemCard / Orbit / Panels / Shelf / Shop / Side / Storage / Studio / Term / Twin, WinSceneFamilies, WinSceneShelfPages, WinSceneTwin, WinScenes, WinScenesConsole, WinScenesHomes2, WinScenesMore. Tests: WindowSweep893RoboTest, NativePagesBox731aTest. Checked: the sweep on five screen sizes (53 windows each), 80 test classes that read these files, static checks.

# Update 913 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - game windows at the largest text (NOT in qa-911-3be2538)
All 53 windows looked at on the Thor's screen with text and parts at their largest. CLOUD RENDER; no handheld yet (HW-112).
- **Magazine:** Play was a red sliver and the other keys were out of sight; the headline and facts step down, the foot line gives way (`tight`).
- **Live tiles:** the picture stood over the name's second line; it is never taller than its row now (the same pattern in Hero-like / Timeline windows too), the name steps down on a low window.
- **Case flow:** the name was cut through its second line; the empty picture's band is lower, the rest fades out where it scrolls.
- **Artwork library:** the picture was a thin strip; the placard says less there. **Disc station:** "TRACK 01NEVER PLAYED" apart.
- `WindowSweep893RoboTest`: new rule, the key you start on stands whole, also where keys scroll (fails on the old Magazine).
- Seen, left: Cube, Crate, Cinema, Library, Memory card, Arctic, Airy and Night slide a very long name there (whole words don't fit).
- To copy: app/src/main/java/com/shelf/launcher/ui: WinScenes, WinScenesConsole, WinScenesHomes2, WinSceneFamilies, WinScenesMore. Tests: WindowSweep893RoboTest, Batch478Test (the museum also pauses the home's clip). Checked: the sweep (53 windows), 61 test classes that read these files, static checks.

# Update 911 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - Volt Museum, the first walkable part (prototype)
- **A real 3D place, not a list:** an entrance hall and the Hall of Mastery, room after room. Every game you truly mastered (RetroAchievements "mastered", Steam 100 %) hangs there as a framed exhibit with its real date; "completed" is not shown as mastered. Nothing is made up: without an account, or without a mastery, the hall says so and shows what is closest.
- **Walking:** left stick or D-pad, right stick looks, L1 / R1 the next exhibit, A opens it, Y first / third person (Volt walks in front), X the map with every room and exhibit, B leaves. Touch: drag to look, tap to walk or open. The card of an exhibit has the real facts and opens the game's window (play, achievements, inspect).
- **Look:** four looks of the rooms, quality Automatic / Light / Full, Volt on or off, and a plain list instead of 3D (also what you get when a handheld can't draw it).
- **Ways in:** Achievements (chip "Museum"), the L1 shortcuts, second screen, a hotkey; switch in Settings > Achievements. Off: nothing of it is left.
- **Only draws while something moves,** and only the rooms you can see from where you stand (through up to two doors); nothing when closed, covered or in a game. No new library. A handheld that can't draw it gets the list.
- **Hero carousel's / Hero tiles' window, largest text on a low screen:** its pages take the whole width: the pages' names in one line, the first achievement whole.
- **"What should I play?" (910):** its buttons say their own letter (X Time, Y Something else, L1 / R1 at the kinds) instead of a line of hints; at large text the X at the top closes and the foot is one line, so a game stands whole. The buttons at a window's foot stand on one line everywhere (`ShelfDialog`).
- **Museum's plaques** say a game's shown name (no "(USA)"); right before a picture the note is only "A Look closer", in the corner - it stood on the plaque (seen on the emulator, run 52968941592: every check PASS with 12 exhibits, 165 MB, nothing drawn at rest; EMULATOR, no handheld yet).
- **Pocket ribbon's window, largest text:** the name steps down so more facts stand whole; "Full story on Details" is "Details" where it has no room (it slid; every window with that line).
- Also (910): opening "What should I play?" with the controller lights the first game, not the row above it.
- Files: museum/ (new: 13 files); ui: MuseumScreen, MuseumHost (new), HubScreens, LauncherScreen, LauncherUiFlags, SettingsDialog, SettingsIndex, ShortcutsPanel, SecondDockShortcuts, TestHooks, WhatToPlayDialog, WinPagesHero, WinScenesHomes2, WinScenesMore, WinScenesStyled, WholeRows, DialogChrome; data: Features, BuiltinShortcuts, SettingsScopes. Tests: Museum911Test, MuseumShot911RoboTest, MuseumPage911RoboTest, VoltIqKeys910RoboTest (new), Dialogs837RoboTest. QA: tools/museum/shot.mjs, tools/qa/device/museum911.sh, tools/qa/tools/museum911.py (hook `--ei voltcap_test_museum N`).
- Checked in the cloud: tests, pictures of the rooms drawn by a browser with the same shaders, and the real app on an emulator (Android 14, EMULATOR: it opens, draws, rests, closes). Not tested on a handheld: controller, smoothness, memory, battery, two screens (HW-111).
- Not in it yet: the other wings, moving exhibits, a second screen of its own.

# Update 912 (31 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Thor check of qa-909 found (D137, D954, D955, D947, D934); for the version after v0.7.2
- **Case stacks with a direction held (D137, D954):** the fronts and sides of the cases shared one store that was too small for "All": a run over 64 games painted 350 pictures, each run back 290 again, on every core beside the movement. The sides have a store of their own, nothing is painted twice, at most three are painted at a time, and the next cases are made ready ahead as in Case flow. A run back paints about 110 now.
- **No blank cases:** a small copy of every front is kept (100 KB each); it stands in until the sharp one is ready. The names of games without a cover are made ahead for 48 games either side once you stand still (16 on small devices).
- **Second screen, Achievements (D955):** the details of an achievement you tap scroll into view and never take more than the list has room for; its name is no longer said twice.
- **Cube menu's window (D947) and Pocket Quest's (D934), largest text:** the first achievement stands whole with its description.
- Memory: up to 94 MB for the cases' pictures on a big device (was 48), by the size of the device; it goes first when memory runs short.
- Files: ui: Case3D, CaseSpines, BoxSides, RealMedia, StyleCaseStacks, SecondScreenVolt, WinPagesCube, WinPagesPocket. Tests: ManyConsoles908RoboTest, SecondPadList894RoboTest, CubeWall907RoboTest.
- Checked in the cloud (pictures counted, not frames). Not tested on a device: how smooth it is has to be measured on the Thor (HW-110). 910 and 911 are on `claude/volt-iq-museum`.

# Update 910 (31 Dec 2026, cloud session, branch `claude/volt-iq-museum`) - Volt IQ (owner: "Volt IQ, Expeditions & Interactive Museum", Expeditions skipped for now)
- **"What should I play?" can be asked for something:** Anything, Continue Adventure, Achievement Hunter, Backlog Killer, Rediscover, Battery Saver, Travel (L1 / R1), how long you have (X), something else (Y). Every pick says why, how long it takes and what it costs; what is in the way (no emulator, file or BIOS, saves not in order, battery too low) is said too. Travel: ready without internet, "Sync saves", "Get games from RomM".
- **Measured, never guessed:** the battery a game uses is measured on this handheld (unplugged from start to end, game in front, at least 20 minutes and 2 %); until then its console's or your other games' average is used and named, or nothing is said. Frames only when the overlay counted the game's own. Stays on this handheld.
- **Volt** is back: an original little battery with a face; its charge is the handheld's. Its words, and all of Volt IQ, are switches (Settings > Library).
- The plan for this and the museum: docs/claude/VOLT_IQ_MUSEUM_PLAN.md.
- Files: data: PlayMeasure, PlayReady (new), PlaySuggest, BatteryWatch, BiosManager, Features, SettingsScopes; ui: VoltBuddy, VoltIqSource (new), WhatToPlayDialog, LauncherScreen, SettingsDialog, SettingsIndex; LauncherViewModel. Tests: VoltIq910Test (new), Dialogs837RoboTest.
- Checked in the cloud. The measuring needs a real battery: not tested on a device (HW-109).

# Update 909 (31 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - polish (owner: "improve anything else you can as well pls"); for the version after v0.7.2
- **Very long achievements (D952):** opened in a game window whose list is shorter than the text, Down first reads on to its end, then goes to the next one; Up the same way back.
- **Pocket Quest (D953):** a longer story stands in whole lines and turns its pages ("1/2"); it slid past as one line.
- **Blades:** locked achievements' names and texts are stronger.
- **Less work per step:** the size a text needs is found in a few tries instead of trying every size, and names and empty covers already measured are remembered (5 to 8 % less in Voltcap row, Cross menu and Spotlight; measured in the cloud only).
- All 173 presets looked through as cloud renders.
- Files: ui: FitText, StyleHomes, NoArtCover, NativePageKit, StylePocketQuest, WinPagesBlade. Tests: LongAch909RoboTest (new).
- Checked in the cloud. Not tested on a device (HW-108).

# Update 908 (31 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Case stacks with many consoles (D137); for the version after v0.7.2
- With games of many consoles, every new case read its console's pictures from the app file while the screen waited: 74 in 40 steps. None now; also in Case flow and Rental shop. The logos of the consoles you have are read shortly after the start.
- Memory: at most 48 MB, less on small devices, and it goes first when memory runs short.
- Files: ui: Case3D, FitText, CategoryWarmup. Tests: ManyConsoles908RoboTest (new), Fix886RoboTest.
- Checked in the cloud (pictures counted). How smooth it is has to be measured on the Thor (HW-108.2).

# Update 907 (31 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Thor check of qa-904 found (D946 to D951); for the version after v0.7.2
- **Screensaver on two screens (D946):** both fade in and out together; no picture of the last time.
- **Cube menu's window, largest text (D947):** a whole achievement can be read. **First start (D948):** L1 / R1 work right after a touch. **Lower screen beside an app (D949):** nothing overlaps. **Choose a category (D950):** one light. **Keys' line (D951):** words stay whole.
- QA: the hook for the lower screen's page beside an app follows the switch (HW-104.3 can be tested).
- Files: ui: ScreenSaver, LauncherScreen, WinPagesCube, ScaledDialog, SecondScreenHome, CompanionHub, CategoryScreen, WindowKeys, TestHooks. Tests: Fix907RoboTest, CubeWall907RoboTest (new), FirstStart903RoboTest.
- Checked in the cloud. Not tested on a device (HW-108).

# Update 904 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - smoother moments (owner: "Do all five in order", 5 of 5); for the version after v0.7.2
- **Cardboard box (D829):** back in a category you have seen, the box is full in the very first frame. Its cases are painted from small kept pictures until the real ones are made; before, it stood empty for 5 frames. The kept pictures take 16 MB at most and go first when memory runs short.
- **Settings:** the simple list (900) has less to make when it opens; nothing else changed there. **Case stacks held:** nothing left in the code that is rebuilt for nothing; its last hardware numbers were good (0.5 to 5 % late frames). Both are to be measured on a device.
- **Tests (D945):** the seven red ones of GitHub's run after 905 / 906. No fault of the app.
- Files: ui: StyleCardboardBox; device: MemoryBudget. Tests: BoxAtOnce904RoboTest (new; fails on the old code), SecondScreen906RoboTest, BoxReveal414Test, ArrivalLaunchFullText750aTest, Batch482Test, StatsFullText749aTest, UniformKeys673Test.
- Checked in the cloud (CLOUD RENDER): the box frame by frame. Not tested on a device (HW-107).

# Update 903 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a better first start (owner: "Do all five in order", 4 of 5); for the version after v0.7.2
- **Five short steps:** Welcome, Permissions, Your games, Artwork, Your home. The rest (emulators, players, achievements...) is behind "More to set up", all of it still there.
- **Pick your home from pictures:** nine looks, each with a real picture of it (invented games, drawn by our own script), "Easy to see" and a short key help beside them; "All layouts" opens the full list. Applying is the same as in Layout presets, asked twice where that asks twice.
- **By controller:** every step opens with its first control lit, L1 / R1 turn the steps.
- Files: ui: StarterLooks (new), FirstRunDialog, PresetsCard (`PresetApplier`); res/drawable-nodpi: look_*.webp (160 KB together); tools/starter/covers.py. Tests: FirstStart903RoboTest (new), PresetHome848RoboTest.
- Checked in the cloud: 853x480, 640x480 and 640x427, light theme, largest text. Not tested on a device (HW-107).

# Update 902 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the same buttons everywhere (owner: "Do all five in order", 3 of 5); for the version after v0.7.2
- **In every window:** L1 / R1 the page, tab or section before / after (also in Settings), L2 / R2 a big step in a long list, X order, Y look, B back. The keys that work stand in one line at the foot. In the Save Vault X and Y have changed places for it.
- Settings, Controls has the list "In every window".
- Files: ui: WindowKeys (new), DialogChrome, SettingsDialog, CrossTrophies, SaveExplorer, SaveInspect, PlatformBrowser, LauncherScreen, HomeAdjust, ProfileSelect, QuickMenuActivity, CartShellPicker, HomeEditSession, SpotifyScreen, RommBrowser, QuickSettings, AchBoard; docs/claude/input-screens.md, tools/qa/INPUT_CONTRACT.md. Tests: WindowKeys902RoboTest (new).
- Checked in the cloud by key presses. Not tested on a device (HW-107).

# Update 906 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the second screen: everything beside an app, nothing before the player is chosen (owner's two wishes); for the version after v0.7.2
- **Beside an app or a game the second screen has all it has in Voltcap (D943):** the Games and Wall pages, the dock's Voltcap shortcuts, the cog and the player's settings. A switch works where it is; a game, a Voltcap screen or Settings brings Voltcap back and opens there. With Performance as the page there was only "Back to Voltcap": it is a page like the others now, also for something that isn't in the library.
- A game still starts on its own picture when the Games page was the last one.
- **"Who's playing?" at the start (D944):** the second screen shows a quiet page until the player is chosen; the same during the first setup.
- Files: ui: CompanionHub, CompanionActivity (Performance screen gone), LauncherScreen, SecondDockShortcuts (`SecondDockActions`), SecondGamesPage (`LibraryGamesPage`), SecondScreenHome (`SecondWaiting`); LauncherViewModel (`pickCategoryKey`). Tests: SecondScreen906RoboTest (new).
- Checked in the cloud: the real page and the real home with two players on two screens (Robolectric), pictures at the Thor's lower size. Not tested on a device (HW-107).

# Update 905 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the power control is gone (owner: "fully remove it"); for the version after v0.7.2
- **Removed:** power tiers, AutoTDP, underclocking, Heat guard, fan curves, power profiles per game and console, Sleep mode ("Sleep better"), with their Settings pages, R1 tiles, Quick Settings tiles, shortcuts, game window page and notification buttons.
- **The handheld gets its own values back, once,** on the first start after the update: clocks and GPU limits the old version still held (not after a restart, they are gone then), a fan it was driving, Wi-Fi / Bluetooth its Sleep mode had switched off. Then nothing writes there again.
- **Stays:** charge limit, battery information, the overlay's readings, the handheld's own Fan tile. Moved: button layout, refresh rate and charge limit per game or console (a game's settings, "Buttons and screen while playing"; what was set is taken over), the stick lights as battery / temperature light (Theme, Controller lights).
- Old settings files are kept as they are, nothing is deleted.
- Files: device: PowerRestore, GameSwitches, SocTemp, StatusLight (new), device/tune (all but the overlay's notification and tiles gone), CpuTuning gone; ui: GameSwitchCard (new), TunerContent and SleepModeCard gone, SettingsDialog, GameWindow, WinPages / WinScenes, QuickSettings, R1 files, NotificationSettings; data: SleepRadios gone, SettingsScopes; manifest. Five tuner QA scripts gone, `persist682.sh` without its tuner step.
- Tests: PowerRestore905RoboTest (new, INJECTED: a stand-in for the handheld); the tuner's own tests went with it.
- 901 follow-up: "Easy to see" no longer makes text large twice when it already is.
- Checked in the cloud: compile, about 90 test classes, static checks and QA self-tests PASS. Not tested on a device (HW-107); the give-back needs a handheld where the old version held a limit.

# Update 901 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Easy to see: one switch (owner: "Do all five in order", 2 of 5); for the version after v0.7.2
- **Settings, Theme, Size & text, "Easy to see"**, also a tile in the R1 panel and an L1 shortcut. Off by default; it lies over your settings and changes none of them.
- **What it does:** a thick white frame with a dark edge round the game you are on, in every home; black or white writing, whichever is stronger; letters at least Large and a step heavier; solid panels; the darker shade and edge under names; a thick ring in Settings and windows. The frame goes away while you are on a menu or a bar: one mark at a time.
- **How:** the frame hangs on the mark every layout already puts on the lit game (`qaLit`, `focusedCard`); cases, bubbles and discs wear it in their own shape.
- Files: ui: EasySee (new), QaClip, FocusedCard, theme/Theme, VoltUi, DialogChrome, HeroShade, GameDock, WindowLook, StyleHomes, Carousel, Case3D, HeroCarousel, TvRoomHome, TwinShowcase, about 15 Style homes, SettingsDialog, SettingsIndex, SettingsHints, QuickSettings, R1 files; data: Features (`easyToSee`), BuiltinShortcuts. Tests: EasySee901RoboTest (new); WholeHome894 and WindowSweep893 draw with it (VOLTCAP_EASY=1).
- Checked in the cloud (CLOUD RENDER): all 53 homes on a dark and a light theme, 53 windows, menus and bars, looked at; every theme's writing at 6.5 : 1 or more; static checks and QA self-tests PASS. Not tested on a device.

# Update 900 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - simple settings (owner: "Do all five in order", 1 of 5); for the version after v0.7.2
- **Settings shows what people use.** The rest is one press away: every page names at its end what it leaves out ("More on this page"), "Show all settings" stands at the end of the list and brings everything back for good.
- **Nothing is removed or changed.** The search finds and opens everything; a section you use (an overlay that is on) stays in the list.
- Files: ui: SettingsLevel (new), SettingsDialog, DialogChrome (`SettingsGrid.more`), FoldGroup, SettingsIndex, QaExplore; data: Features (`settingsAll`). Tests: SettingsLevel900RoboTest (new); SettingsSheet827, Batch490 follow.
- Checked in the cloud: every Settings test, pictures at 853x480 and 640x480. Not tested on a device.

# Update 899 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a new achievement page (owner's request), and everything can be read; for the version after v0.7.2
- **Achievement page (D935):** one line of header, the filters as tabs, the list on the left and the achievement you're on in full on the right, with its comments, "Pin in the game" and "I missed this". Four whole achievements on a Thor, one before. No folding bars, nothing pushes the list apart.
- **By controller:** L1 / R1 filter, L2 / R2 six on, X order, Y look, from anywhere; Right or A to the actions, Left or B back. The light stays on your achievement through all of it; each filter remembers its own. All by touch too. At the largest text the page keeps both halves where they fit, else what an achievement asks stands under its name.
- **All games (D936):** the same tabs and keys. B in a game opened from there comes back to that game, not to the home screen.
- **What you're on is never darker (D937):** on dark themes a black film lay over it, everywhere in the app.
- **Achievements in the game windows, 52 layouts, Cross menu has its own column (D938 to D942):** the page opens on the first achievement. X shows all, locked, unlocked or next up, Y the full list where you are (B is back in the window), L2 / R2 six on. Descriptions wrap, no longer all sliding at once; the list no longer jumps going up; the one you're on is bright and clear of the faded edge; A also says how many players have it.
- **How:** every word of the 53 homes and game windows is measured against what is really drawn behind it, in a light and a dark theme. About 140 weak ones per theme before; what is left is meant to be quiet (the end of a list, sliding names, neighbours).
- **Game windows (D928):** stronger small writing in about 25: "Hide from library", locked achievements, labels, headings in the layout's colour, dark letters on orange keys.
- **Library (D929) and Custom (D930):** the key you're on is easy to see, and only that one.
- **Cardboard box (D931):** the sticker and the arrows stand beside the box, not on the first games.
- **Dashboard, light theme (D932):** clean light panels, no longer grey on grey. The opacity setting still counts.
- **Homes (D933):** File select's gold block, Custom's Play, Blades' heading, Circuit board's bolt, Side menu's console name.
- **Pocket Quest's window, largest text (D934):** a whole achievement, and "Play game" on one line.
- Files, achievements: ui: AchBoard, WinAch (new), PopupLab, FitText (WinRowText), nearly all WinPages, AchievementListDialog, AchievementDetailDialog, AchievementViews (old headers and rows gone), AchievementFx, DialogChrome (`ShelfDialog` head, onKeys), GameWindow, HubScreens, LauncherScreen, NativePageKit; ui/theme: Theme. Tests: AchBoard899RoboTest, WinAch899RoboTest, FocusFilm899Test (new); AchWalk839RoboTest (L2 / R2), AchCompact529Test (the old bar's part).
- Files: ui: StyleBlades, StyleCardboardBox, StyleCircuit, StyleCustom, StyleFileSelect, StyleHomes, StyleMemoryCard, StyleSideMenu, WinPages (Airy, Blade, Box, Chip, Cinema, Crate, Dash, Disc, Discover, File, Gallery, Hero, Hub, Library, MemCard, Panels, Pocket, Shelf, Shop, Side, Spot, Studio, Tile, Time, Twin), WinSceneStudio, WinScenes, WinScenesHomes2, WinScenesMore, WinScenesStyled. Tests: Readable899Test, WeakText899; WindowSweep893RoboTest now also fails when a window's own word is faint, and draws each window with its own layout's settings.
- Checked in the cloud (Robolectric): every achievement, native page, window key and focus test, among them 52 layouts walked by D-pad and through X / A / Y (WinAch899RoboTest) and the first achievement whole at x1.3; all 53 windows in a dark and a light theme, on KONKR and at the largest text, pictures looked at; all popups; static checks and the QA self-tests PASS. GitHub's full run (7066 tests) found two: Cardboard box's sticker broke "ENTERTAINMENT" at x1.3 on the Flip 2's size (its letters are measured as drawn now), and a source check of a line changed on purpose; both fixed. Not tested on a handheld: HW-106.
- Known: at the largest text in a low window only one achievement fits, in a few layouts its description not (A or Y shows it).

# Update 898 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the second screen and small cards read in every theme; for the version after v0.7.2
- **Light theme, second screen (D922):** the labels and the bar on the "Achievement unlocked" card were white on white, and so were bars, chips and frames of the pages and the console logos of the Games page. The top pills and the dock are always dark: their colours are the light ones now.
- **No holes (D923):** an achievement whose picture can't be loaded has a trophy in its place.
- **No blur (D924):** the start screen beside a game and the simple game card show the picture sharp and darkened; the card's cover is whole.
- **Small cards (D925):** the card after a game, "New arrival" (white words on a bright yellow or amber before; a gamepad when there is no cover) and the dots in the emulator list.
- "Played 3.4 h" no longer breaks before the h.
- **Choose a category (D926):** back on the top row the title is whole again at once, not after one more Up.
- **Storage boxes window (D927):** the console tag no longer covers the picture at large text.
- Files: ui: BadgeWarm (`BadgePicture`), CategoryScreen, CompanionActivity, CompanionHub, EmulatorPickerDialog, NewArrival, SecondGamesPage, SecondScreenDetails, SecondScreenHome, SecondScreenVolt, SecondShowcase, SessionSummary, StatusLooks (`contrast` no longer private), WinScenes.
- **Checked:** Second898Test, CategoryFade892RoboTest (its new part fails on the old code), WindowSweep893RoboTest for Storage boxes, and the 46 test classes that name a changed file: pass. Looked at: 181 windows with the light theme, every page of the second screen in both looks, the pages beside a game dark, light and at the largest text (CLOUD RENDER). Static checks strict PASS, QA self-tests 338 OK. Full unit run of 897 and 898 (GitHub, dc936606): 7684 tests on one machine, no failure; the other machine was stopped at its time limit of 35 min after 7495 of them, none failed. The limit is 45 min now (.github/workflows/verify-update-310.yml), no test left out. **Not tested on a handheld:** HW-105.

# Update 897 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the second screen stays on while an ordinary app is open (owner's question, and their yes); for the version after v0.7.2
- **Why it closed (D920):** Voltcap's second screen goes with its home screen, which Android stops when an app fills the main screen. Games got a page of their own there, ordinary apps nothing, so Android's own launcher or black showed (path 1 of docs/claude/THOR_DUAL_SCREEN.md).
- **Now:** an app opened on the main screen leaves Voltcap's page on the second one: the pages, music, widgets and dock as before it opened, with the selected game, without a play timer. It goes when you are back in Voltcap, by itself, or with the "Voltcap" button there. It dims after the time set under "Dim the screens"; the touch that lights it presses nothing.
- **Left alone:** apps opened on the second screen itself, emulators (some draw on both), safe mode, "Use the second screen" off. Games as before.
- **Settings:** Screens, "Apps open on": new switch "Stay on the second screen while an app is open" (`second_stays_with_apps`, on). Off: as before.
- Straight back out of an app or game within three seconds, the page there now goes too, not only at the next return. The "Voltcap" button on it is level with the clock and tall enough for a finger.
- **Circuit board, largest text on a low screen (D921, from 896):** the readout took the chips' room and the lit chip stood in the category's box. The achievements are a number on the second line there; the charge bar stays everywhere else.
- **Test hook:** in the isolated QA app, with the file `qa_app_page`, opening an app shows the page; no app starts.
- Files: LauncherViewModel; data: Features, ScreenLayouts; ui: CompanionActivity, CompanionHub, GameCard (a comment moved), QaClip, ScreenLayoutsUi, SecondDim, SettingsIndex, StyleCircuit, TestHooks. Tests: AppPage897RoboTest; HomeParts tile in R1Panel831RoboTest counts as one that opens a window.
- **Checked:** AppPage897RoboTest (order of the starts, switch, one screen, dimming, closing), HomeCut342 at the Thor's and Flip 2's size, WholeHome894 for Circuit board; the page looked at in both looks with and without a game (CLOUD RENDER). Static checks strict PASS, QA self-tests 338 OK. Full unit run: with 898. **Not tested on a handheld:** HW-104.

# Update 896 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Thor check of qa-894 found, and the same faults looked for in every home; for the version after v0.7.2
- **Up or Down held (D915):** the game you're on stays on the screen in Grid; it ran ahead of the list until you let go. The same in Library, TV room, Pocket Quest, the category lists and Timeline's history. Single presses glide as before.
- **Library, largest text (D916):** the game you're on is whole, after a jump too, and so is the console's name in the panel.
- **Second screen:** the achievement filters can be reached and picked by pad (D918); a long name keeps off the count and the points (D914); the Wall's console name is whole at the largest text (D913); on Details the console's name is lighter, with a dark edge (D904).
- **Largest text, game window (D907):** Rental shop's Achievements page shows its list.
- **Largest text, homes (D917, D919):** Spotlight, Cube menu, Icon bar, Tiles, Voltcap row, Hero, Pocket camera, Night, Terminal, Circuit board, Magazine, Console stack, Cover details and Grid: no name on another, no count cut (24/120, else 20%).
- Files: ui: CategoryScreen, GameCard, GlidePos, GridHome, HomeParts, LauncherScreen, PlatformBrowser, SecondPad, SecondScreenDetails, SecondScreenHome, SecondScreenVolt, StyleCircuit, StyleConsoleStack, StyleCoverDetails, StyleCube, StyleIconBar, StyleLibrary, StyleMagazine, StyleNightMenu, StylePocketCamera, StylePocketQuest, StyleSpotlight, StyleTerminal, StyleTimelineHistory, TileHome, TvRoomHome, WinScenesConsole. Tests: HeldGrids896RoboTest, Wall896RoboTest, NightTag896Test (new), WholeHome894RoboTest, SecondPadList894RoboTest, Grid894RoboTest, TerminalFullText679dTest.
- **Checked:** HeldGrids896RoboTest and Wall896RoboTest fail on the old code. All homes at the Thor's size with 25 games, the ninth picked, at the largest, a middle and the normal text size: nothing on anything else; looked at in pictures, the second screen's pages too (CLOUD RENDER). Static checks strict PASS, QA self-tests 338 OK. Full unit run, stopped before its end: five failures, four of them the tests themselves, one real (Circuit board, fixed in 897).
- **Not tested on a handheld:** all of it (HW-103), and 895 (HW-102).

# Update 895 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - handhelds with two screens: both rest and wake together (owner's report); for the version after v0.7.2
- **Both screens dim together (D910):** the second screen dimmed after a minute by its own clock, the main one never did. Now both go equally dark at the same moment, brightness too, and any press or touch lights both up. The main screen's press also does what it does; the touch that wakes the second screen only wakes it, as before.
- **The screensaver is on both (D911):** the second screen went black (the default) while the main one showed pictures. Now it shows the main one's screensaver, the same picture at the same moment, and both fade to black together. "Same as main screen" showed other games, never the chosen theme, and stayed lit with music playing though "stay on" was off.
- **Using a window counts (D912):** presses in Settings, a game window or any popup never reached the second screen's clock: it dimmed in the middle of using them.
- Neither dims while a guide or manual is open, or the full music player with a song playing.
- **Settings:** Screens, "Dim the screens": new switch "Both screens together" (`screens_together`, on). Off: as before. "Never" still means never. A choice under Screensaver, "Second screen while it runs", made from now on is kept (`second_saver_picked`); an older "Black" can't be told from the default, so it counts as the default and has to be picked again. Nothing stored is changed.
- Files: data: Features, ScreensaverStore; ui: BatterySaverUi, BigMusicPlayer, GuideScreen, LauncherScreen, ManualReader, ScaledDialog, ScreenSaver, ScreensaverGate, SecondDim, SecondScreen, SettingsDialog, SettingsIndex. Test: Screens895RoboTest.
- **Checked:** Screens895RoboTest (8 tests) and the 12 existing test classes about dimming, the screensaver and the second screen: no failure. Static checks strict PASS, QA self-tests 338 OK. Full unit run: GitHub ran the whole set on these sources: no failure. **Not tested:** on a handheld (HW-102): the real brightness of both screens, and Android's own screen timeout, which Voltcap doesn't control.

# Update 894 (30 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Thor check of qa-893 found, and the same faults looked for in every home; for the version after v0.7.2
- **Second screen by pad (D905):** Down goes through the whole list (120 achievements, details, folders) before it leaves for the bar; it left after 4.
- **Second screen, light theme (D904):** the console's name on the dark Details page can be read.
- **Empty category by touch (D906):** Library, Live tiles, Console stack and Cross menu open it, as with the pad.
- **Largest text, game windows (D907):** very large parts always leave 320 dp of height; Rental shop, Hero, Night, Timeline, Airy, Discs, Crate, Cube, Memory card and Storage boxes keep their facts and list whole.
- **Largest text, homes (D908):** a console's long name no longer meets the clock or pushes it off the screen, and no line is cut across: the four the Thor showed and 17 more that a new check with the real status bar found. Hub's low cards say their title alone, Dashboard's Play and name share one line, Voltcap row's header leaves the facts out so the covers stay whole, all only on a screen lower than 340 dp.
- **Grid (D909):** the game you're on is always whole on the screen; on a low screen or with large text Down left it partly under the edge.
- **Test hook:** `voltcap_test_scale` reaches the lower screen as well (QA builds only).
- Files: ui: GridHome, HomeChrome, HomeParts, LauncherScreen, NativePageKit, PlayHeader, ScaledDialog, SecondGamesPage, SecondPad, SecondScreen, SecondScreenDetails, SecondScreenHome, SecondScreenVolt, ShelfHome, StatusLooks, StyleCardBinder, StyleCardboardBox, StyleCinema, StyleCircuit, StyleConsoleHomes, StyleConsoleStack, StyleCrossMenu, StyleDashboard, StyleGreenCore, StyleLibrary, StyleLiveTiles, StyleMagazine, StyleMemoryCard, StyleOrbitDeck, StylePanels, StylePocketCamera, TestHooks, the WinPages* and WinScene* files, theme/Theme. Tests: WholeHome894RoboTest, SecondPadList894RoboTest, LeastRoom894Test, Grid894RoboTest (new), CategoryPick893Test, WindowSweep893RoboTest, HomeOverlap893RoboTest, HomeCut342RoboTest (the Thor's largest size).
- **Checked:** SecondPadList894RoboTest and Grid894RoboTest fail on the old code. WholeHome894RoboTest found 27 overlaps at first, now none, at six sizes from the largest to the normal one, and nothing changes place at rest; the homes were looked at (CLOUD RENDER). Full unit run (before the Grid change): 6966 tests without the heavy group, two failures: a test that compares a line of code word for word (updated) and one that stopped inside the test library itself (PlateRule809, passes when run again); both, the Grid tests and the home checks run again after the Grid change: no failure. GitHub ran the whole set on the final sources: one more test that compares a line of code (updated). Static checks strict PASS, QA self-tests 338 OK. **Not tested:** on a handheld (HW-101).

# Update 893 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - one big round: the rest of qa-892, old open items and a look through all windows and homes; for the version after v0.7.2
- **Picking an empty category (D899):** it opens, and says that it is empty; it landed in the next console. 24 places in 20 homes. L2 / R2 still pass over empty ones.
- **News card (D900):** a sideways swipe turns to the next headline, a tap opens the page. No small button takes a long swipe for a tap any more.
- **Game windows with large text (D897, D901):** all 53 layouts, closed, with "More" and on their three pages. A long name keeps to one sliding line on the pages, so the facts and achievements have room; no word is broken where a smaller size keeps it whole.
- **Homes with large text (D903):** Green Core's hints, Panels' next channel, Rental shop's neon, File select's play time.
- **Second screen (D902):** a game whose logo can't be loaded shows its name; the line under it stands on a dark pill; the Wall's count is whole.
- **Tuner (D513):** a CPU floor read during the launch boost is no longer kept as the handheld's own.
- Older entries in defects.json brought up to date (D185, D857, D332, D342, D67, D352).
- Files: LauncherViewModel; device/tune: Tuner; ui: FitText, GameWindow, LauncherScreen, MusicPlayer, PlatformBrowser, RowInfoPanel, SecondShowcase, StyleHomes, the homes that pick a category, StyleFileSelect, StyleGreenCore, StyleMemoryCard, StylePanels, StyleRentalShop, the WinPages* and WinScene* files. Tests: WindowSweep893RoboTest, HomeOverlap893RoboTest, CategoryPick893Test, NewsSwipe893RoboTest, StockFloor893Test (new), HomeCut342RoboTest (the Nova's and the Flip 2's largest size).
- **Checked:** CategoryPick893Test, NewsSwipe893RoboTest and StockFloor893Test fail on the old code. The window and home checks at 569 x 320 dp font 1.6, 640 x 427, 640 x 480 and 960 x 540 dp are clean; what they found was looked at before and after (CLOUD RENDER). Full unit run: 7612 tests (708 of them the heavy group), five failures: Timeline's first achievement 4 px short on the KONKR at x1.3 (the year's circle is smaller now) and two tests that compare a line of code word for word (one line changed, one test updated); these five and the window check of the layouts touched run again: no failure. The whole set runs again on GitHub with this push. Static checks strict PASS, QA self-tests 338 OK. **Not tested:** on a handheld (HW-100, Flip 2 and Thor).

# Update 892 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of qa-891 found; for the version after v0.7.2
- **Case flow's window (D894):** the round keys (Achievements, More) are white when you are on them, as the pills; they had Play's colour.
- **Cube menu (D895):** the big cube and Systems say how many games a category opens. "Other apps" counted every installed app and was empty.
- **Pocket classic (D896):** a short flick on the game card goes one game, a long one several.
- **The largest text (D897):** no line cut across in the windows of Airy, Storage boxes, File select, and the TV room's without its set.
- **Choose a category (D898):** the lit tile's name stands clear of the dark fade at the bottom, in all three tile looks.
- Files: ui: CategoryScreen, CubeHub, GameWindow, PocketClassic, StyleCube, WinScenes; tests LargeText892RoboTest and CategoryFade892RoboTest (new), Fix889RoboTest (the card's flick, the cube's counts), Fix891RoboTest (walks further along the keys).
- **Checked:** the new tests fail on the old code for each of the five, and pass now. The large-text test opens all 53 layouts' windows (569 x 320 dp, font 1.6); the four it found were looked at before and after (CLOUD RENDER). Full unit run: 7394 tests (708 of them the heavy group), no failure. Static checks strict PASS, QA self-tests 338 OK. **Not tested:** on a handheld (HW-99); large text with a long name or with "More" open.

# Update 891 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of qa-890 found; for the version after v0.7.2
- **A tall cover as the big picture (D890):** shown whole in every frame, when you leave it and when it comes late; it was blown up over the whole screen for a moment. Artwork library, and Cover details, which had the same fault.
- **One key looks chosen (D892):** in the game windows of Artwork library, Card binder, Tiles, Grid and Case flow, Play and the key you are on had the same colour. The key you are on is white in Tiles, Grid and Case flow and gold in Card binder; Play is pale in Artwork library.
- **Swipes (D893):** Dashboard (with few games; a longer row scrolls under the finger as before), Pocket classic (in its lists a page a swipe) and Cube menu (beside the big cube it turns it, over the games it goes along them).
- **A direction held (D891):** the grounds and console backgrounds that come after 0.3 s wait until you let go. Not shown to be the cause of the Voltcap row's late frames; to be measured again.
- Files: ui: HomeChrome, HomeSwipe, Motion, PocketClassic, StyleArtLibrary, StyleCoverDetails, StyleCube, StyleDashboard, TwinScreens, WinSceneFamilies, WinScenes, WinScenesMore; tests Fix891RoboTest (new), Fix889RoboTest (the three homes), Spawning398Test (the two homes' picture moved to Motion.kt).
- **Checked:** Fix891RoboTest (3 tests: the two homes' picture frame by frame; Play against the lit key in all 53 layouts' windows) and Fix889RoboTest's new one: all four fail on the old code, with the picture at twice its size and the same key colours the Flip 2 showed. The five windows' keys looked at (CLOUD RENDER). Full unit run: 7338 tests (708 of them the heavy group), no failure. Static checks strict PASS, QA self-tests OK. **Not tested:** on a handheld (HW-98); a swipe in Pocket classic's part on a second screen.

# Update 890 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of qa-888 found; for the version after v0.7.2
- **Game windows (D885):** Right and Down no longer end on the "B Back" hint, which shows no light, so one key is always lit. Not only Panels, Blades and Airy: every layout's window had it. The hint is for a finger; B is its key.
- **No black frame (D886):** the background of a game without a picture stays until the next game's picture has been drawn over it (`HeldGround`): Artwork library, Dashboard, Cinema, Arctic hub, Hero tiles, Custom.
- **Voltcap row, two games, Endless (D887):** a swipe takes the row the way the finger goes.
- **A logo that takes its time (D888):** the name stands in its place after 0.3 s until it is there: Hero tiles, Artwork library, Cinema, Arctic hub, Arcade, Twin showcase (Bar had it since 888). The first four have the next categories' logos made ready as well.
- **A cover that takes its time (D889):** in the homes with one big picture (Spotlight, Console hub, Bar) the new game gets its own console's ground after 0.3 s, instead of the last game's console beside it, and the cover fades in over that.
- **First visit of a category (D876's rest):** the logo on the disc of "Other apps" is made ahead, and a drawn cover's console picture always in the tiles' sizes.
- Files: ui: CategoryWarmup, GameDock, GenericDisc, HomeChrome, HomeCollections, Motion, NoArtCover, PopupLab, SmartArt, StyleArcade, StyleArctic, StyleArtLibrary, StyleCustom, StyleHeroTiles, StyleHomes, StyleIconBar, TwinShowcase; tests Fix890RoboTest (new), WinFocusRoboTest (Right / Down in all 52 layouts' windows), HeroTitle816Test.
- **Checked:** Fix890RoboTest (7 tests): five fail on the old code, with the same black frame, wrong way and wrong console the Flip 2 filmed; the Dashboard kind of ground and the logo that can't be read are guards that passed before. WinFocusRoboTest's new one fails for all 52 layouts on the old code. Full unit run: 7333 tests (708 of them the heavy group), one failure: HeroTitle816Test compared a line of HeroTitle word for word that has moved. Updated, and a drawn test for the same thing added (a logo that can't be read has the name); both pass, no app code changed after the full run. Static checks strict PASS, QA self-tests 338 OK. **Not tested:** on a handheld (HW-97).

# Update 889 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a finger moves the games in every home; for the version after v0.7.2; NOT in qa-888
- **Swipes (new `HomeSwipe.kt`):** 15 homes only knew taps. Game by game: Bar, Spotlight, Console hub, Game shelf, Disc station, Resume, Custom (its own direction). A column or a page: Live tiles, Channel grid, Hero tiles, Twin showcase. A row: Twin icons. Cinema and Arctic hub: along the row, up / down to the next row. Cross menu: up / down the games, sideways the categories. What scrolls, slides or is dragged on its own takes its touch first; a tap is a tap.
- With Endless on a swipe goes round the end the way the finger goes; without it the row stops there. A quick swipe that takes several steps before the home has drawn the first loses none.
- The Twin layouts take it in the panel with their games, so on the second screen as well.
- **Choose a category:** the lit tile's glow stays off the name under it.
- Files: ui: HomeSwipe (new), StyleHomes, TwinIcons, TwinShowcase, CategoryScreen; test Fix889RoboTest (new).
- **Checked:** Fix889RoboTest (8 tests; without the swipe in StyleHome the ones for swipes fail). Full unit run: 7271 tests (708 of them the heavy group), no failure. Static checks strict PASS, QA self-tests OK. Dashboard, Side menu, Library, Timeline, Pocket classic, Cube, Blades and Cover details did not move the game in the test's swipe: they scroll or have a swipe of their own elsewhere on the screen (read in the code, not tried). **Not tested:** on a handheld, and the Twin layouts on two screens (HW-96); the glow was not looked at in a render.

# Update 888 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of qa-887 left open; for the version after v0.7.2
- **Two games, Endless (D882):** Panels, Pocket Quest and Artwork library go the way you press (each key leaves word of its step, `StyleLoop.walked`; `rememberLoopFocus` reads it). The same for a swipe in the Voltcap row, Hero, Arcade, Artwork library, Card binder, Circuit board, Panels and Night menu.
- **Endless in Cinema and Arctic hub (D883):** their rows stop at the ends, so the switch isn't offered there any more (`endlessApplies`), as in Hero tiles. A saved setting stays as it is.
- **Hero held (D880):** a picture that comes after you have moved on no longer counts for the game you're on, and over a game's own ground a picture waits until you rest on its game. It flashed bright, then black, for a few frames.
- **First visit of a category (D876's rest):** made ready ahead as well: Disc station's printed disc for consoles without one of their own (blank for 4 to 8 frames before) and its logo under one name (`logoRequest`); a drawn cover's console picture; the shape and colour of the cover for Spotlight's square tile, whose name stands in its place in the first frame.
- **Tiles waiting for a cover (D884):** their own colour, not black, in Spotlight, Hub, Bar, Hero tiles and the other homes that share the tile. Bar: a logo that takes longer than 0.3 s has the game's name in its place until it is there.
- **Airy's window (D881):** the lit Play is whole. A key row cuts only at its sides now, in every window.
- **Rental shop (D879):** the sign shows logos too dark for its black plate (Game Boy, Game Boy Color, Game Gear...) in white.
- **Light theme (D870's rest):** Consoles' heading over the games has a dark plate: 6.5 : 1 instead of 1.6.
- Files: ui: Carousel, CategoryWarmup, DiscStationFx, EndlessRow, GenericDisc, HeroCarousel, NoArtCover, StyleArcade, StyleArtLibrary, StyleArtRequests, StyleCardBinder, StyleCircuit, StyleConsoleStack, StyleDiscStation, StyleHomes, StyleIconBar, StyleNightMenu, StylePanels, StylePocketQuest, StyleRentalShop, StyleSpotlight, WinScenesMore; tests Fix888RoboTest (new), Fix887RoboTest (the logo's name), R1Compat326Test, SmartTileBand816Test.
- **Checked:** Fix888RoboTest (8 tests): all eight fail on the old code, Hero's with the same bright and black frames the Flip 2 filmed. Consoles, Rental shop, Artwork library and Airy's window looked at (CLOUD RENDER). Full unit run: 7263 tests (708 of them the heavy group; 32 fewer than for 887, the rows of Cinema and Arctic hub in the Endless tables), two failures, both tests that had written down the old state: R1Compat326Test (Endless offered in Cinema and Arctic hub) and SmartTileBand816Test (one source line word for word). Both updated and pass; no app code changed after the full run. Static checks strict PASS, QA self-tests OK. **Not tested:** on a handheld (HW-95); swipes with two games have no test of their own.

# Update 887 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of qa-886 left open; for the version after v0.7.2
- **Light theme (D870's rest):** Grid's lit name and the small counts in Consoles, Library, Timeline and Bar are white with a dark edge (`accentOnGround`, `groundEdge`): Lobby's ground is a mid grey there, not dark, and the pale blue was 1.3 to 2.4 : 1. Dark themes keep their accent.
- **Airy's window:** the console's name on the first page is the darker accent (`ahLabel`), so is "% of players". **Blades' window (every theme):** the blade starts a third down its colour (`BLADE_TOP`), with less gloss; the console's name is nearly white.
- **Hero (D874):** the ground of a game without a picture stays until the next game's picture has been drawn over it. A bright picture has its shade in the same frame (it flashed bright for ten frames first). A picture that can't be read: the game's own ground, not black.
- **Cross menu, two games, Endless (D875):** the list goes the way you press; the key leaves word of its step (`StyleLoop.walked`, as Library and Timeline).
- **Pictures ready at a category's first visit (D876):** `warmLanding`, right after you land, for the game the next categories open on and the ones beside it: Disc station's disc and logo, Storage boxes' sprite, the style homes' covers, an app's icon, and in the case homes an app's whole front. Disc station's label had been made ready since 398, but under another name than the disc asks for, so it was never found.
- **A home part whose text changes (D877):** placed by the width it has in that very frame (`MovableWidget`), so Case flow's category name no longer stands beside its place.
- **Messages (D878):** laid over the home in the Voltcap row and Tiles too, under the status bar; nothing moves down and up any more.
- Files: ui: BrightArt, Case3D, CategoryWarmup, FitText, GridHome, HeroCarousel, HomeEdit, LauncherScreen, RealMedia, StyleConsoleStack, StyleCrossMenu, StyleDiscStation, StyleHomes, StyleIconBar, StyleLibrary, StyleTimelineHistory, WinPagesAiry, WinScenes, WinScenesConsole; test Fix887RoboTest (new).
- **Checked:** Fix887RoboTest (7 tests); six of them fail on the old code, with the same black frames and wrong way the Flip 2 filmed (the seventh tests something new). Grid and Bar in Lobby and the windows of Airy and Blades looked at (CLOUD RENDER). Full unit run: 7287 tests (740 of them the heavy group), no failure. Static checks strict PASS, QA self-tests 338 OK. **Not tested:** on a handheld (HW-94).

# Update 886 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the Flip 2 findings of qa-884: a case has its finished front at once; for the version after v0.7.2
- **Case flow, Case stacks, Rental shop, L2 / R2 (D867):** the front as it stands on the case (picture cut to shape, whole wraps cut out, the console's band on it) is made ahead (`warmCaseFaces`), right after you land, for the game each of the next two categories either way opens on, then for the cases beside it. Before, only the pictures were read ahead, and only after a second. The cases beside the one you're on get it too.
- **A case no longer changes its look after it opens (D872):** a cover that is a whole unfolded box waits until its front is cut out; a drawn front waits for its console's picture, in the console's own colours; a new front replaces the old one without an empty case between.
- **The name swaps with the category (rule 14):** 16 places that show a game's name or picture still had the last game's for one frame (`GameContent`).
- Tiles: a tile waiting for its cover shows its own colour, not black. Choose a category, light theme: the lit name darker.
- **Game windows, small writing (light theme and pale colours):** the writing on a filled key or tag is white only where white reads (3 : 1), else dark: one rule (`inkOnFill`) for 20 windows. Small labels in Airy, Channel, Custom, Bubbles and Library a shade deeper; Live's other page names brighter; Blades' heading on a calmer gloss. An achievement badge without a picture has a solid ground, so its letter reads on light windows too.
- Making fronts ahead starts over when the category or the library changes, not for every cover that arrives while a library is scraped.
- Files: ui: Case3D, RealMedia, CategoryWarmup, HomeExtras, TileHome, CategoryScreen, PocketRibbon, StacksArch, StyleCaseFlow, StyleCircuit, StyleConsoleStack, StyleDiscStation, StyleGreenCore, StyleHeroTiles, StyleIconBar, StyleLibrary, StylePocketQuest, StyleRecordCrate, StyleSpotlight, StyleStorageBoxes; LauncherViewModel; ThemeContrast, the Win* files of those windows; tests Fix886RoboTest, InkOnFill886Test (new), Batch485Test (same picture, named first).
- **Checked:** Fix886RoboTest (a case made ahead is whole in its first frame: GameCube, Game Boy, a Saturn wrap; not made ahead: waiting colour, then its front, once). Full unit run incl. the heavy group for d6f11fa2: CI, two runners, passed; static checks strict and QA self-tests pass. Light theme pictures of the Details, Achievements and Options pages of 53 windows looked at (CLOUD RENDER; Blades, Library and Bubbles before their last change). **Not tested:** on a handheld (HW-93).

# Update 885 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - every home layout and game window readable in the light theme; NOT in qa-884; for the version after v0.7.2
- **Home layouts in the light theme, Lobby (D870):** all 52 drawn in it and their writing measured. Grid's names were dark on black: white now. Small writing in the theme's deep blue on a dark ground is a lighter blue (`accentOnDark`): Hero, Library, Timeline, Consoles, Cover and details, Side menu, Bar, Game shelf, the achievements card, the TV room's selected name. The TV room's sticker has dark writing there and its info strip is nearly solid. Dark themes keep their colours.
- **Game windows, every theme (D871):** the console's name on the light cards of Tiles, Grid and Custom keeps the game's colour but dark enough to read; Disc station's small display labels are brighter; Timeline's year is black where white doesn't read on the dot.
- Files: ui: FitText, GridHome, HeroCarousel, HomeParts, ShelfHome, StyleConsoleStack, StyleCoverDetails, StyleIconBar, StyleLibrary, StyleSideMenu, StyleTimelineHistory, TvRoomHome, WinPagesDisc, WinSceneFamilies, WinSceneStudio, WinScenesMore; tests Fix885RoboTest (new), PresetHome848RoboTest (lists weak writing in contrast.txt when drawn in another theme), DiscLcd673Test and Batch504Test (the new brightness in their word-for-word checks).
- **Checked:** Fix885RoboTest; the changed homes and windows drawn again and looked at (CLOUD RENDER). Full unit run: 7273 tests, one failure (Batch504Test, which compared the old line word for word; updated, and it passes with the Disc and light theme tests). **Not tested:** on a handheld (HW-92).

# Update 884 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the findings of the Flip 2 check of qa-883; NOT in qa-883; for the version after v0.7.2
- **Flip 2, qa-883-a5bc0e7:** 0 crashes, HW-88 and HW-90 passed but for these (docs/qa-evidence/hw-20261229-883).
- **Light theme, Lobby:** "Choose a category" has its names and counts in dark writing (white on white, D862). Save Vault and the recaps, which are dark in every theme, take a lighter blue (D863; the vault's "?" button and the recaps were found while checking). Voltcap row's small blue lines at the name are lighter (D865). Interface style Memory card is solid there, so the home no longer shows through Settings; the R3 Controls card is solid in every theme (D864).
- **A cover that is known but can't be loaded (D868)** counts as none after the first try: Voltcap row, Grid (wide tiles too), Hero, Case flow, Case stacks and the second screen's art show the drawn cover with the name instead of an empty card.
- **Case flow, L2 / R2 (D867):** the case in the middle was plain for a few frames. Only a category's first games were made ready, and only with the Case card look. It starts from the game the category opens on now, in every home that shows cases (Case flow, Case stacks, Rental shop).
- **Game shelf held (D866):** each case rises a little as you pass it, so you can see where you are; it comes out whole when you let go.
- **Golden border (D869)** also on drawn covers: Grid, Hero, Library, Channel grid and the others.
- Files: LauncherViewModel; ui: AppIcons, Case3D, CategoryScreen, CategoryWarmup, CoverCases, FitText, GameCard, GridHome, HeroCarousel, HomeChrome, LauncherScreen, PlayHeader, QuickSettings, RealMedia, SaveExplorer, SecondScreenHome, ShelfHome, SmartArt, StyleArtRequests, StyleHomes, TileHome, VoltUi, WindowLook, YearRecapDialog; test Fix884RoboTest (new).
- **Checked:** Fix884RoboTest (6 tests): five fail on the old code (names, vault, dead covers, golden border, held shelf); all popups drawn in the light theme and looked at (CLOUD RENDER); static checks strict PASS. Full unit run: 7272 tests (740 of them the heavy group), one failure: another test's performance reading still ran after its fake Android was gone (not a fault of this update; `SurfaceFlingerFpsSource.hasDump` answers no there now). After it only that line and the Controls card's solid ground changed; the 70 tests round them passed again. QA self-tests 338 OK. **Not tested:** on a handheld (HW-91); D867's frames can only be seen there.

# Update 883 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - every window readable in the light theme; NOT in qa-881; for the version after v0.7.2
- **Light theme, Lobby (D857, D858, D859).** All 181 popups and 61 Settings pages drawn in it and looked at, and the contrast of their writing measured:
  - White writing on pale windows takes the theme's writing colour now: save sync, the song in the R1 panel, the controls card and its button letters, "Choose a category", widgets, achievement batteries and bars, first-start dots.
  - Always dark screens have light writing on their buttons too: Inspect a save, Who is playing, the Spotify player, every view of the category browser (that one was grey on grey).
  - Windows and cards were shaded for dark glass and looked a murky grey: a light panel is shaded by a quarter only (`panelDeeper`), in every interface style. Off switches and empty bars are visible. Lobby's blue is a little deeper, so small blue writing reads. "Mastered" gold is deeper there (`ShelfTheme.gold`).
- **Dark themes keep their colours**, except two small things in the category browser in every theme (D860): the count on the Wall view is white on a dark pill (it was lost on bright slices), and Archive's captions are darker.
- **Live readings on the second screen during a game (D861):** "Back to Voltcap" keeps its place at the foot; the "Why n/a?" note pushed it off a short screen. The Performance page of the second screen scrolls when that list is open.
- Files: ui: theme/ShelfColors, WindowLook, VoltUi, SyncAnimation, SaveSyncUi, SyncPrompts, HomeChrome, HomeEditLegend, SettingsDialog, CategoryScreen, CategoryLooks, PlatformBrowser, NotificationsPanel, R1Extras, FirstRunDialog, CustomPacksUi, CompanionActivity, SecondScreen, SecondScreenHome, WidgetBoard, HubScreens, AchievementViews, SaveInspect, WhoIsPlaying, spotify/SpotifyPlayer; tests Fix883RoboTest, TextContrast883 (new), Dialogs837RoboTest and SettingsSheet827RoboTest (`VOLTCAP_DIALOGS_THEME=LOBBY` draws them in a theme and lists weak writing in contrast.txt).
- **Checked:** all popups and Settings pages drawn again in the standard dark theme and compared with the pictures from before: the same but for the clock, live readings and the two changes above (CLOUD RENDER). Writing measured under 3:1 in the light theme: 161 spots before, 20 after (quiet hints, a greyed arrow, two measuring errors). Static checks strict PASS, QA self-tests 338 OK. Full unit run: 7266 tests (740 of them the heavy group), two failures, both word-for-word checks of source lines changed here; adjusted and passed. **Not tested:** on a handheld (HW-90).

# Update 882 (29 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the second screen and the screensaver tidied up, and readable in a light theme; NOT in qa-881; for the version after v0.7.2
- **Second screen, showcase look (D852):** pages stand beside the page arrows instead of under them; the music player has its own room under the game's logo; the glass behind the pages is darker, so a busy screenshot no longer shows through the words.
- **A game without any picture** shows its console and its colours there (was a black page). Achievements and Guide with nothing to show say so in the middle with their symbol, like the other pages; the details page shows the console plate instead of an empty case.
- **Light theme, Lobby (D855):** the second screen's glass, the full player and the lyrics player are dark in every theme, but took a light theme's dark writing. They use light writing there now (`onDarkGround`); keys and bars on pale panels take the theme's writing colour. Dark themes are exactly as they were.
- **Music:** title and artist stand together (a one-line title left a gap); the Stage's status line has its own place and says nothing twice (D853); the lyrics note reads over the moving lights; "Turn on lyrics" has air above it. Designs and switches unchanged.
- **Widgets:** Now playing keeps its three keys whole beside the arrows (D856). **Header (Voltcap look):** mark, tabs and clock on one line.
- **Screensaver:** a long game name keeps beside the cover (D854).
- **Category screen:** in System Blades and Arctic Panes the console's name stands directly on its count.
- Files: ui: SecondShowcase, SecondScreenHome, SecondScreenVolt, SecondScreenDetails, GuideSecondScreen, WidgetBoard, MusicPlayer, BigMusicPlayer, FullMusicScreen, LyricsStage, ScreenSaver, CategoryLooks, CategoryLooks462, theme/ShelfColors; tests Fix882RoboTest, SecondScreen882RoboTest (pictures only).
- **Checked:** every second-screen page and the screensaver drawn and looked at in five states (as is, long names with large text, no pictures and no music, light theme, second look); 181 popups and all 61 Settings pages looked at (CLOUD RENDER); static checks strict PASS. Full unit run: 7259 tests (740 of them the heavy group), no failures. QA self-tests: 338 OK. **Not tested:** on a handheld (HW-89).

# Update 881 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the new case and box sides are the standard look, and the findings of the Flip 2 check of qa-880; NOT in qa-880; for the version after v0.7.2
- **Owner, 28 Dec 2026, after the side by side: "Make them standard"** (R25). `Features.caseSpines` ("Case sides like the real ones", update 879) is on by default. Whoever switched it on or off keeps their own choice. Off: Settings > Game look > More look options. Unchanged: pictures of real sides, your cuts and picks, one spine for all, Matching spines, Steam / Android cases, consoles without a reference.
- **D851, the crash (Case flow, Right held just after a start, new sides on):** a game's place for its scans was made on a background thread and then read by a screen composed from a moment before. It is only made on the screen's thread now (`HomeScans.of` / `knownHere`), and the warming of neighbours asks without making one.
- **D849:** a case side whose logo or cover can't be loaded stood dark for 1.5 s on every visit. A failed picture counts as none at once, is remembered for five minutes (then tried again; the cartridge stickers too), and the finished side is kept where the next visit finds it.
- **D850, "Golden border":** mastered (gold) and completed (silver) games get the frame on flat covers in Grid, Tiles, Hero and most other layouts, not only in Voltcap row (not in those that draw their pictures their own way, such as Cinema, Arctic, Bubbles, Cards); inside the layout's own frame on the game you're on. Cartridges, discs and cases keep their light only. Grid's flat covers got the light too, the other layouts' on the game you're on.
- **D848, Save Vault:** a press on the pad (or A) right behind L1 / R1 waits for the jump and is carried out from the console's first save. A second try to place the light, 60 ms after the jump, took it back from such a press and is gone.
- **Game shelf scrolls with less work:** the full run found that a step rebuilt 1652 parts with the new sides on (the limit is 1100). A side is no longer worked out again on every frame, and the lit top of a case no longer rebuilds every spine, scanned ones too: 756 now.
- Small: a logo's empty margins are cut off before it is printed on a side; a side beside odd, very slim scans keeps near its own width (Game shelf).
- Files: data/Features; ui: PhysicalMedia, RealMedia, RealLabels, CaseSpines, ShelfHome, GameCard, GridHome, TileHome, HeroCarousel, StyleHomes, LauncherScreen, SaveExplorer, SettingsDialog; tests Flip881Test, Vault881RoboTest (new), CaseSides879Test, PresetHome848RoboTest (render option GOLD); docs/physical_media/CASE_SPINES_879.md.
- **Checked:** new tests: Flip881Test fails on the old code with the crash's own message, Vault881RoboTest was wrong 21 of 21 times on the old code and right 48 of 48 now; every layout drawn once with the golden border and looked at (CLOUD RENDER); static checks strict PASS. The full unit run (6508 tests) had one failure, the Game shelf one above, fixed; the survey of every layout's step is under the limits. The second full run then met D851 once more by another way (Case flow: a picture warmed in the background was the first to use the list itself, not only a game's place in it); the nine lists the background may start are now made so that any screen can read them (`readableByAll`), with a test. After it the group it failed in passes (740 of 740). Full run on the final code: 7249 tests (740 of them the heavy group), 0 failures. Build qa-881-2c01810. NOT TESTED on a handheld: HW-88. One CI machine once failed `aStepInCaseStacksLeavesTheFarSpinesAlone` on c0ed39be (the other passed, not seen again): the cause is unknown, the test now says what it saw. **Not tested:** on a handheld (HW-88).

# Update 880 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the findings of the Flip 2 check of qa-878; NOT in qa-878; for the version after v0.7.2
- **Flip 2, qa-878-f2181fd:** 0 crashes, HW-82 to HW-85 passed but for these (docs/qa-evidence/hw-20261228-878).
- **D843, new cartridges:** a game whose logo can't be loaded showed an empty white sticker for 1.5 s on every visit. A failed logo counts as none at once and is remembered for the session.
- **D834, Save Vault, L1:** the console's name stayed out of view. 874's fix never ran: the jump was started by a value it cleared itself half way. The jump now runs to its end, and the light's own scrolling stays off while it does.
- **D844** no "(USA)" on a sticker's printed name. **D845** a picture of your own that you remove is gone at once, and is never saved as a scanned one. **D846** 2:3 covers fill square tiles. **D847** Magazine shows only whole achievement pictures.
- Small: a cardboard box fills in fewer frames after the first (D829); Orbit keeps an achievement's day on one line; the recap's covers no longer fall across the date. QA app: `voltcap_test_playfix` also masters one made-up game (golden frame).
- Files: LauncherViewModel, data/PhysicalOverrides; ui: SaveExplorer, RealLabels, RealMedia, CartShells, SmartArt, StyleMagazine, StyleCardboardBox, YearRecapDialog, WinPagesOrbit; tests Flip880Test, Vault880RoboTest (new), EarnedDay876Test.
- **Checked:** targeted tests; Vault880RoboTest fails on the old code (6 of 18 presses) and passes now; static checks strict PASS. Full unit run: 6503 tests, one failure (BoxSidesLabels465Test, a check of the source text naming a renamed value), corrected and passed. QA build qa-880-fbb2032 (it holds 879 too). **Not tested:** on a handheld (HW-87).

# Update 879 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - sides of cases and boxes like the real ones, OFF until the owner approves; NOT in qa-878; for the version after v0.7.2
- **Owner, 28 Dec:** the sides of cases without a scan should look more authentic, "Game Boy boxes, N64 etc." too. A new switch, **"Case sides like the real ones"** (Settings > Game look > More look options, `Features.caseSpines`, off): for 26 consoles the side is laid out as measured on scans of real ones, with the game's own logo where it reads, else its name, and its cover's colours.
- Shown on the shelves, Case flow, Case stacks, the TV room's spine shelf, the 3D boxes and Inspect; a cardboard box carries it on both sides, unless a style was picked under "Box sides". While on, a cardboard box's side also stands at its real width on the shelves.
- Unchanged: pictures of real sides, your cuts and picks, one spine for all, Matching spines, Steam / Android cases; consoles without a reference; everything while the switch is off.
- References, what was measured and what is approximate: docs/physical_media/CASE_SPINES_879.md.
- Files: data/Features; ui: CaseSpines (new), Case3D, ShelfHome, TvRoomHome, RealMedia, Carousel, BoxSides, SettingsDialog, SettingsIndex; tests CaseSides879Test (new), CaseSide879RoboTest (pictures only), PresetHome848RoboTest (render options SIDES, SPINES).
- **Checked:** 7 new tests, now / new / real pictures of 23 consoles, six presets with the switch on looked at (CLOUD RENDER); static checks strict PASS. Full unit run on 879: 6497 tests, no failures. **Not tested:** on a handheld (HW-86).

# Update 878 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - cartridges in long mixed lists, badges off their labels everywhere; NOT in qa-875; for the version after v0.7.2
- **Smoother with many consoles:** the new cartridges' light is kept for about 14 kinds at the size they are drawn (24 MB, as before); it was five full-size ones, so a list with more cartridge consoles worked it out again for each piece coming in, in some places on the screen's thread. The work itself is a table look-up now.
- **TV room, Case flow, Pocket classic:** the console badge stands on the cartridge or disc itself and clear of its label (877's rule; these draw their pieces through ShelfGameArt, which had no badge lane). In small places it may use the tile's last few pixels at the top. The TV room is otherwise as it was.
- Files: ui/CartShells, Carousel, BadgeLane; tests Reliefs878RoboTest (new), Looks821Test, CameraAlbum770aTest (two checks still asked for the raw date), PresetHome848RoboTest (render options only: ONE, CARTS).
- **Checked:** every layout drawn once with the cartridges look and looked at (CLOUD RENDER); targeted tests; static checks strict PASS. The full run on 877 (6486 tests) had 4 failures, all the two raw-date checks above, fixed here. The full run on 878: 6489 tests, no failures. **Not tested:** on a handheld (HW-85).

# Update 877 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the new cartridges are the standard look; NOT in qa-875; for the version after v0.7.2
- **Owner, 28 Dec 2026, after the side by side: "Make them standard"** (R25). `Features.litCarts` ("Realistic cartridge shapes", update 859) is on by default, and with it the labels laid out like the real ones (873, `realLabels`, already on). Whoever switched it on or off keeps their own choice. Off: Settings > Game look > More look options.
- Unchanged: pictures of real cartridges and labels, your own picks and custom models come first; the GBA full-size sticker (`gbaFullLabel`) stays off.
- **Console badge on a cartridge:** a SNES or Mega Drive label starts right under the top edge, and the pill lay over the title on it; it now stands above the label where the tile has room (Grid, Tiles, rows, Hero; ArtSpot.labelTop).
- **Settings:** "Full stickers on Game Boy Advance cartridges" shows only while the real label layouts are off - with them every sticker is full already, so it did nothing.
- **Panels:** the earned date reads on its pale row (was a faint lime). **Pocket ribbon:** an achievement's description stands under its title.
- Files: data/Features, ui/SettingsDialog, BadgeLane, WinPagesPanels, WinPagesPocket; tests LitCarts859Test, RealLabels873Test, CartSheet859RoboTest; docs/physical_media/CART_SHAPES_859.md, CART_LABELS_873.md.
- **Checked:** the full unit run on 876 and 877: 6486 tests, 4 failures (two tests asking for the raw date), fixed in 878. **Not tested:** on a handheld (HW-85).

# Update 876 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - dates people can read; NOT in qa-875; for the version after v0.7.2
- **Dates of achievements and comments:** "Dec 1, 2026" everywhere, like "Last played", in the handheld's own language and time (`ui/EarnedDay.kt`). The windows' achievement pages, trophy lists, comments and the second screen printed the site's raw text, "2026-12-01 10:00:00", in several looks with its seconds; its day is the UTC one, so a late unlock stood on the wrong day. The hub's recent list groups by the local day as well.
- **Panels' window:** the picture behind the name is shaded from higher up (white on a bright sky). **Cube's window:** the little cubes stand in rows of one length (24 were 20 and a lonely 4).
- Files: ui: EarnedDay (new), WinPages* (30), WinScenesConsole, GameWindow, GameWindowBanner, GameDetailsOverlay, AchievementDetailDialog, CrossTrophies, HubScreens, RaOverlayView, SecondScreenVolt, TipsDialog; tests EarnedDay876Test (new), CameraAlbum770aTest, NativePagesDisc682azTest.
- **Checked:** 433 targeted tests (dates, every achievement page's first row at both text sizes), every layout's achievement page rendered and looked at (CLOUD RENDER); static checks strict PASS. **Not tested:** on a handheld (HW-85).

# Update 875 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - every layout preset looked through, and a fault of 874 (D837 to D842); for the version after v0.7.2
- **TV room window, Options (D837):** one press per row again (874 had made it two). A button held down never spends a press on a row that is still gliding into view, in any window.
- **Panels (D838):** nothing washed out behind the covers. **Sliding lines (D839):** letters keep their tops in every font.
- **Pocket layouts (D840, D841):** the clock and the music's Next key no longer touch; the achievement count stands at the cartridge's foot instead of over its label (Pocket Quest too).
- **Music without a cover:** the note shows on light players and in the Pocket strip. **Cardboard box (D842):** the handwriting is on the flap. **Pocket camera:** the clock stands beside its time, the year clear of the console. **Cube:** no dot left at a line's end.
- Files: ui: BadgeLane, CubeHub, FitText, MusicPlayer, NativePageKit, PocketShared, StyleCardboardBox, StyleDashboard, StylePanels, StylePocketCamera; tests Polish875RoboTest (new), Batch675rTest, CompactX13Fixes672Test.
- **Checked:** 161 targeted tests, 1256 for texts and the new ones, 13 presets rendered again and looked at (CLOUD RENDER); static checks strict PASS. Full unit run on 875: 6478 tests, 1 failure, a check that names a code line changed on purpose (PanelHold456Test, brought up to date; no app change). **Not tested:** on a handheld (HW-84).

# Update 874 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 found on qa-871 (D760, D826 to D836); for the version after v0.7.2
- **Game windows:** a new Order puts the achievements at their start in every layout (D833); a long story is read to its last line with Down and back up with Up in every layout's Details page (`PageScroller`, NativePageKit.kt; it was the Game shelf's alone, D835); Record crate's keys stay at the foot at Larger (D836).
- **Record flip held (D760):** the picked game keeps its full size. It started as thin as its spine and widened for longer than a press lasts.
- **L2 / R2:** Cinema, Blades, Bubbles, Twin showcase, Twin desk and Storage boxes stand at the remembered game at once (D826, D830, D832); Pocket Quest's games no longer blink before they slide in (D827); in the Rental shop the shelves and the sign stand still, only the cases come in (rule 14, D828); the Cardboard box fills faster (D829).
- **Badges** off the title on square and wide covers in the Voltcap row's small cards and on Live tiles' big tile (D831). **Save Vault:** the console's heading stays in view with L1 (D834).
- **QA app only:** `voltcap_test_playfix on|off`: made-up play time for this session (recap, podium, golden frame), never saved or synced.
- Files: LauncherViewModel, data/PlaytimeStore; ui: Carousel, GameCard, HomeExtras, LauncherScreen, NativePageKit, QaArtFixture, SaveExplorer, StyleBlades, StyleBubbles, StyleCardboardBox, StyleCinema, StyleHomes, StylePocketQuest, StyleRentalShop, StyleStorageBoxes, TestHooks, TwinScreens, TwinShowcase, WinPages* (36), WinScenesMore; tests Flip874Test, FlipPages874RoboTest (new), StepWork842RoboTest.
- **Checked:** every layout's window walked with the D-pad through a long story and through three new orders (FlipPages874RoboTest); a new category's first frames in 35 homes and Record flip while held (StepWork842RoboTest, CLOUD RENDER looked at); static checks strict PASS; QA self-tests 338 OK. Full unit run on 873: 6363 tests, 2 failures, both checks that name code lines changed on purpose, brought up to date. Full unit run on 874: 6471 tests, 4 failures: two checks that name changed code lines (brought up to date) and a real fault, D837, fixed in 875 (qa-874 was built but not handed out). **Not tested:** on a handheld (HW-83).

# Update 871 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 found on qa-869 (D760, D761, D782, D808 to D824) and the same category fault in every other home (D825); for the version after v0.7.2
- **L2 / R2 (D823, D824, D825):** the new category's games stand at the remembered game in the very frame that shows them. Rows, wheels and pages kept the last category's place for a few frames, stood empty, or ran through the list. `CategorySlide.changes` counts the changes; a row's place is remembered with it, lazy lists use `StandAtOnce` (EndlessRow.kt). Every home was filmed frame by frame; Memory card no longer plays its opening again for each category, Magazine doesn't turn a page.
- **Left / Right held (D760, D761, D810, D818):** Arctic, Record flip, Cinema and the scrolling Channel grid keep the picked game whole on screen; the News card stays where it is while the row runs.
- **Covers and frames:** frames take the whole cover's shape in Hub, Icon bar and Hero tiles (D819); wide tiles show square and wide covers whole too with "Whole covers" on (D821); Night menu's cover leans with its frame, so no title letters are lost, and stands clear of the title plate (D815); console badge off the title in the Hero carousel and on the Voltcap row's wide card (D817).
- **Game windows:** File select's block is back before the window is gone (D808); the name is written when a logo can't be loaded (D809); Resume's label off the cover (D812); Case flow's reflection as wide as its pill (D813); no empty frame waiting in Cube (D814).
- **Large text:** Spotlight's part ends above two lines of hints (D822); Arctic's words end before the part (D782). **Live tiles:** the picked tile's mark is its corner (D811). **Save Vault:** a far L1 / R1 jump is there at once (D820).
- Files: AnchoredStrip, Carousel, CubeHub, EndlessRow, GameCard, GameWindow, GlidePos, GridHome, HeroCarousel, HomeCollections, HomeExtras, HomePartsQuick, PartSpots, PocketRibbon, SaveExplorer, SecondScreenHome, SmartArt, StyleAiryHome, StyleArcade, StyleArctic, StyleArtLibrary, StyleBubbles, StyleCardBinder, StyleCaseFlow, StyleCaseStacks, StyleCinema, StyleCircuit, StyleConsoleHomes, StyleConsoleStack, StyleCoverDetails, StyleCrossMenu, StyleCustom, StyleDiscStation, StyleFileSelect, StyleGreenCore, StyleHeroTiles, StyleHomes, StyleIconBar, StyleLibrary, StyleLiveTiles, StyleMagazine, StyleMemoryCard, StyleNightMenu, StyleOrbitDeck, StylePanels, StylePocketQuest, StyleRecordCrate, StyleTimelineHistory, TileBig, TileHome, TvRoomHome, TwinShowcase, WinSceneFamilies, WinScenes, WinScenesHomes2; tests Flip871Test (new), StepWork842RoboTest.
- **Checked:** CLOUD RENDERS of the changed homes and windows at Flip 2 and Nova size, normal and largest text; static checks strict PASS; QA self-tests 338 OK. Full unit run: 6355 tests, 3 failures, all in the tests themselves and put right (two named code lines that changed on purpose, the new category test looked before a picture had loaded); those classes green in a run of their own, app code unchanged since. **Not tested:** on a handheld (HW-81).

# Update 870 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - game windows: Details and Achievements pages, and Voltcap's own text size in every popup (owner: "keep polishing whatever you can in the meantime"); for the version after v0.7.2
- **Details (D803, D804):** the facts stand side by side (`NativeFactGrid`), so the game's story is in view in about 15 layouts where it lay below; the scroll bar no longer covers the values.
- **Achievements (D805):** "Order" stands at its line's end; an achievement without a description is centred in its row.
- **Size and Text size reach the popups (D806):** Settings promised it, but a popup is a window of its own and started at the system's size again. Every window goes through `ScaledDialog` now (`LocalAppScale` from the theme); at Default / Normal nothing changes. The second screen keeps the system's size, as before.
- **Large text:** a short story in a window ends with a whole sentence everywhere (Airy, Library and three more still ended in "..."); Record crate's fact list shows whole rows; label columns grow with the letters ("Last played" touched its value in Shelf, Case stacks, Consoles). **Pocket ribbon:** the tabs on one line. **Record crate:** the keys stay at the foot with More open (D807).
- Files: ui: ScaledDialog (new), theme/Theme, NativePageKit, WinPages* (27), WinScenesMore, and one import or call in each of the 35 files that open a window; tests Polish870Test (new), PresetHome848RoboTest, Batch675rTest.
- **Checked:** CLOUD RENDERS of all 53 game windows (Details, Achievements, the main page and Details at large text) looked at. Full unit run: 6350 tests, 0 failures (the one before found the Library window's buttons moving when a story came in late, put right); static checks strict PASS; QA self-tests 338 OK. Test app qa-870-bf9c015 (run 52295841837). Not on a handheld yet: HW-80.

# Update 869 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - game windows: frames in the cover's shape (owner: "Keep working on anything else in the meantime"); for the version after v0.7.2
- **No bars round a cover any more in the game windows (D797):** the frame takes the cover's own shape, as the home screens' tiles do since 866 (`winCoverShape`, WinSceneFamilies.kt; `coverShape` has an `across` now). Its place in the window stays, so nothing moves when a cover comes in late. "Whole covers" off: as before.
- **Terminal** shows the game's story in its empty lower half (D798). **Record crate**: keys at the sleeve's foot (D799). **Storage**: the menu's columns line up (D800).
- **From 868's full run (7 failures):** Pocket Quest's first achievement whole again (D801); a short Cinema row that stands still moves nothing (D802); three checks brought up to date (two name code lines that changed on purpose, one example part 20 dp higher in Side menu, whose free place ends above the new name line).
- **Picture test:** `VOLTCAP_PRESETWINPAGE=DETAILS|TROPHIES|OPTIONS|PERF|MORE` for a window's other pages.
- Files: ui: GameWindow, SmartArt, StyleCinema, WinPagesVolt, WinSceneFamilies, WinSceneStudio, WinScenes, WinScenesConsole, WinScenesHomes, WinScenesHomes2, WinScenesMore, WinScenesStyled; tests Polish868Test, PresetHome848RoboTest, Batch675rTest, FitHelpers800Test, HomeParts860Test.
- **Checked:** cloud renders of all 53 windows with a square and a tall cover at Flip 2 size looked at, Pocket Quest at Nova size too; the 434 tests of the changed parts (one source-line check put right after); static checks and QA self-tests green. Full unit run: 6346 tests, 0 failures. Test app qa-869-5482981 (run 52280647308). Not on a handheld yet: HW-79.

# Update 868 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - polish: game windows, Green Core, Side menu, Live tiles, Cinema (owner: "keep polishing whatever you can in the meantime im not at home rn"); for the version after v0.7.2
- **Game windows, all 53 layouts looked at with a tall and a square cover:** no empty lines under a short name (D788); in wide bands (Case flow, Cinema, Library, Panels, Side menu) the screenshot fills the band, covers stay whole (`SmartFill.SCENERY`, D789); a short story ends with a whole sentence, never "..." (`wholeSentences`, D790; it is the TV room's window too, its look is unchanged); Pocket Quest shows three buttons beside each other on a small handheld (D791); Cube's buttons stand at the foot of the face; Airy's round corners no longer cut the cover's letters.
- **Green Core:** bars, panels, status bar and window take the light colour you picked (`gcTone`, D787). Green is exactly as before.
- **Side menu:** category and game name stand above the row (D792); switch "Category and game name above the row".
- **Live tiles:** the shortcuts' words are whole and all one size (D793). **Cinema:** the games after the picked one step aside (D795). **Carousel (Hero):** the dark plate reaches the pane's edges. **Description part:** as tall as its text. **Achievement count:** beside a badge at the top left, never on it (D794).
- **Tests:** two that failed now and then on GitHub wait for the page they look at (D796); they check the same things.
- Files: ui: ConsoleBadge, GameWindow, GreenCoreSphere, GridHome, HeroCarousel, HomeParts, PartSpots, SettingsIndex, SmartArt, StatusLooks, StyleCinema, StyleGreenCore, StyleHomeSettings, StyleHomes, StyleLiveTiles, StyleSideMenu, WinSceneFamilies, WinSceneStudio, WinScenes, WinScenesHomes, WinScenesHomes2, WinScenesMore, WinScenesStyled, WinScenesWii; tests Polish868Test (new), PresetHome848RoboTest (`VOLTCAP_PRESETWINS`: every layout's game window), Fixes842RoboTest, SettingsSheet827RoboTest.
- **Checked:** static checks strict PASS; QA self-tests 338 OK; CLOUD RENDERS of all 53 game windows and the changed presets looked at. Full unit run: 7 failures, two of them real (D801, D802), all put right in 869. **Not tested:** on a handheld (HW-78).

# Update 867 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 found on qa-863 (D760 to D762, D766, D768 to D779); for the version after v0.7.2
- **Left / Right held (D760, D761):** the app reads a held button from the button itself. It guessed from the pace of the steps and was wrong on slow frames, so pages slid and the picked game ran out of view. A row is now never drawn further than a quarter game from the picked one while held (`StepPace.key`, `heldNear`, GlidePos.kt).
- **Whole covers are whole (D766, D777, D779):** at most 2 % may be lost (it was up to 16 %); so 2:3 covers show their whole height too. Same for the cover that flies at a start and for Trading cards.
- **Console badge (D775):** on a cover Automatic puts it at the foot, off the printed title. The achievement count takes its short form beside it, or on small tiles the free upper corner, never the middle of the picture. A corner you picked stays. The Voltcap row and Tile home are unchanged.
- **Home parts at large text (D772):** they make room by Voltcap's own text size as well; the cloud pictures hid that, they set both sizes. Memory card: the console's name keeps its place beside a part (D773).
- **Game clip (D768, D769):** still behind any window and at a start; no black card before the video.
- **Save Vault (D776):** B goes back to the save you opened. **Recap (D771):** Left / Right change the week at once. **Start from the window (D762):** no bright frame. **Settings search (D770):** "Collections as folders" is always there in Tile home and switches Big cover on.
- **Names (D774):** a card without a cover shows its whole name. **Arcade (D778):** console and time on a soft dark ground.
- The Steam picture in "Get your games" is the one from the Flip 2 session. The defects of 864 to 866 are D780 to D786 (their first numbers were taken by the Flip 2's).
- Files: MainActivity, data/PresetParts; ui: AnchoredStrip, BadgeLane, ConsoleBadge, GlidePos, GridHome, HomeParts, HomePartsQuick, LaunchAnimation, LauncherScreen, PartSpots, SaveExplorer, SettingsDialog, SmartArt, StatsContent, StyleArcade, StyleArctic, StyleCardBinder, StyleHomes, StyleMemoryCard, StyleRecordCrate, TileBig, TileHome, VideoPreview, YearRecapDialog; tests Flip867Test (new), Fixes842RoboTest, CoverShape866Test, Looks853RoboTest, PresetHome848RoboTest, TwinTileNames418RoboTest.
- **Checked:** full unit run 6339 tests + the 740 heavy ones: one failure, the check that named the recap's old start; brought up to date and green in a run of its own after the last line changed; static checks strict PASS; QA self-tests 338 OK; CLOUD RENDERS of all 173 presets at Flip 2 and Nova size looked at, Side menu, Icon bar, Spotlight and the receding row with the app's largest text. **Not tested:** on a handheld (HW-77).

# Updates 864 to 866 (28 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - no blurred pictures behind covers, large text, real cartridges (owner: "anything you can add to remove those blurred images behind the covers, square tiles etc", "keep polishing whatever you can", "see if any of the real cartridges need some polishing as well"); for the version after v0.7.2
**866, covers:**
- No blurred copy of a cover above, below or beside it any more, in any layout. The tile takes the cover's own shape (`Modifier.coverShape`, SmartArt.kt): square, tall or wide, with its frame, glow and badges on it. Its place in the row is unchanged, so nothing moves when a cover comes in late. Where a place has to be filled (a wide card with only a cover, the Save Vault's panel) stands one calm dark colour of the cover (`CoverToneGround`).
- Carousel (Hero): square covers keep their sides (D781). Panels: a plain glass panel, not the game's picture washed out behind its cover. Night menu: the slanted frame has the cover's shape. Circuit: the lower row hangs from its traces, light and legs follow the cover, the chip's number stands at its trace.
- "Whole covers" off: tiles full to their edges as before.
**864, large text and pale themes:**
- Home parts (news, player, achievements ...) at a large text size have free places of their own in Case flow, Circuit, Consoles, Cover details, Cross menu, Memory card, Arctic, Icon bar and Spotlight; without room left a part isn't drawn, never over the layout's words (D782).
- Circuit and Cross menu on a pale theme in its own colours are readable (D783); Circuit's Continue is whole in its switch (D784); the music player's words on Live tiles and on a pale Circuit board are dark where white can't be read; Arctic with its menu always open at 4:3 keeps the picked game's name on screen at large text.
**865, the game's own cartridge photo:** the empty room round a photo is cut off, so its board, sides and back fit it when it turns (D785); the plastic's colour is read at 24 spots, not one (D786). The drawn models are unchanged. Looked at with photographs from the sources in docs/physical_media/CART_SHAPES_859.md (gbhwdb.gekkio.fi CC BY-SA 4.0, Flickr, archive.org; none of them is in the project). A photo on a white sheet stays as it is: cutting it out would be a guess.
- Files: data/PresetParts; ui: SmartArt, GameCard, GridHome, HeroCarousel, HomePartsQuick, PartSpots, PhysicalMedia, PlayerSkins, SaveVaultPanel, SettingsDialog, SolidPiece, StatsContent, StyleAiryHome, StyleArctic, StyleArtRequests, StyleCinema, StyleCircuit, StyleCrossMenu, StyleFileSelect, StyleHomes, StyleNightMenu, StylePanels, StylePocketQuest, TileHome; tests CoverShape866Test (replaces CoverWash863Test), PartsLargeText864Test, PhotoCut865Test, RealCarts865RoboTest (own pictures only), PresetHome848RoboTest.
- **Checked:** full unit run 6331 tests + the 740 heavy ones, 0 failures; static checks strict PASS; QA self-tests 338 OK; CLOUD RENDERS of all 173 presets at Flip 2 and Nova size, of the ones named above with 1.3 text and on a pale theme, and of ten photographs of real cartridges turned round. **Not tested:** on a handheld (HW-76).

# Updates 859 to 863 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - cartridges like the real ones, home parts with one press, more backgrounds, the Flip 2's findings (owner: "I still don't think the custom cartridges look anything like the real ones", "news and a toggle ... simple and doable easily", "add more background recommendations, not just one"); for the version after v0.7.2
**859, cartridges:** all 67 drawn cartridges have a new front, measured on photographs of the real ones (outline, grips, grooves, screws, sticker's place), with real light and shadow (`tools/carts/`, `CartReliefs.kt` generated; sources and what is only approximate: docs/physical_media/CART_SHAPES_859.md). **Off by default** (Settings > Game look > More look options > "Realistic cartridge shapes") (owner, 28 Dec 2026, after the side-by-side: not the standard look; stays a switch). Pictures of real cartridges are untouched.
**860, home parts:**
- One press each: R1 > "Home parts" and Settings > Home > Layout & presets > "On your home screen" - News, Achievements, Game clip, Music player, logo, description, progress, award. A part finds a free place of the layout by itself (`PartSpots.kt`, measured on every preset at 16:9 and 4:3 with `tools/qa/tools/partspots.py`); without room left it isn't offered, never drawn over something. Moved in Edit Home it stays where you put it.
- New parts: **Game clip** (the game's video on a card, else its picture) and **Music player** with a place of its own on a layout (then nowhere else); "Music player colours" (as it is, cover, theme, dark, light). The players' designs are unchanged.
- 34 more presets bring parts of their own; the next preset takes them away, parts you placed yourself are never touched.
**861:** the row that climbs to the upper right gets smaller all the way (it grew again after some games).
**862:** several backgrounds to pick from on every preset, one press each, "Back to my background" as before. Nothing changes by itself.
**863, found on the Flip 2 (qa-858):** rows keep up while Left / Right is held (D760, D761); no bright flash and no profile picture when a game starts from its window (D762); Settings search keeps its light and says when an option belongs to another layout (D763); Deck row under the category names (D764); pills on pale themes (D765); Big cover shows covers with their edges (D766). "Whole covers" costs less: its soft ground is one tiny ready picture, it was smoothed anew every frame (Voltcap row 26 % janky with it, 9 % without). "Apply with this background" doing nothing once could not be repeated (D767).
- Files: data: Features, PresetParts, PresetBackgrounds, BuiltinShortcuts; ui: PartSpots, HomePartsQuick, CartReliefs (new), CartShells, CartUnderside, CustomCarts, SolidPiece, HomeEdit, HomeParts, LauncherScreen, PlayerSkins, VideoPreview, PresetsCard, PresetPreview, QuickSettings, R1Shortcuts, R1TileRules, TileCheck, GlidePos and the rows that use it, Carousel, GameDock, LaunchAnimation, LaunchThrow, FoldGroup, SettingsIndex, SettingsDialog, HomeChrome, TileHome, SmartArt, GameCard, StyleRecordCrate; res/drawable-nodpi/cr_*.webp; tools/carts, tools/qa/tools/partspots.py; tests HomeParts860Test, LitCarts859Test, RecedingRow861Test, PresetsTap862RoboTest, Held863Test, SearchLayouts863Test, CoverWash863Test, CartSheet859RoboTest (all new).
- **Checked:** computer pictures of the presets with parts at Flip 2 and Nova size, of the Settings page and of all 67 cartridges front and back (CLOUD RENDER); static checks strict; QA self-tests 338; full unit run 6316: five source-text checks that named changed lines brought up to date, the rest green, run again with the heavy ones after the last change (result: in the pin of the build, tools/qa/builds.json). **Not tested:** on a handheld (HW-75).

# Update 858 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a background suggested for every preset, 47 more presets (owner: "recommendations that you see fit for the backgrounds for all the presets ... and add more presets", "don't force it, just a recommendation"); for the version after v0.7.2
- **Suggested backgrounds:** each built-in preset's card (Settings > Home > Layout & presets) says which background goes well with it and why, with a picture. Nothing changes by itself: plain Apply leaves your background as it is. "Use this background" / "Apply with this background" takes it, "Back to my background" puts yours back exactly as it was; Undo does too. Layouts whose own room is their background only say so. (`data/PresetBackgrounds.kt`; what you had is kept in `Features.presetBackBefore`.)
- **47 more presets, 173 in all**, for nearly every layout (Record flip, Deck row, Display cabinet, Smoke cube, Bartop machines ...). The first preset of each layout and the look out of the box are unchanged. TV room got none, as the owner wants it left alone.
- **Arctic, menu always open (D757):** it covered the game's name, facts and first covers; they stand beside it now, clear of the console drawn for a game without a picture.
- **Names under the cards:** in Arctic and Cinema the name ends where its card ends near the right edge, it stood left of it (D758, `NameUnderCard`); in Cinema on screens 480 dp tall the bottom edge no longer cuts it (D759: slightly smaller cards there, the same for every game).
- Recaps: an empty week, month or year gone by no longer says "yet".
- Files: data/PresetBackgrounds.kt (new), data/LayoutPresets.kt, data/Features.kt, ui/PresetsCard.kt, ui/SettingsDialog.kt, ui/StyleArctic.kt, ui/StyleCinema.kt, ui/StyleHomes.kt, ui/YearRecapDialog.kt; tests PresetBackgrounds858Test (new), Artless832RoboTest, PresetHome848RoboTest.
- **Checked:** full suite 6293 tests + the 740 heavy ones, 0 failures (a first run had one: Arctic's words ran into the console drawing, fixed); static checks strict PASS; QA self-tests 338 OK; CLOUD RENDERS of the new presets (698x393, 640x480), of the homes on their suggested scenes and of the Settings page (838 wide, 640 wide with 1.3 text) looked at. The cloud can't draw some of the scenes (they come out black), so those are only judged from their stills. **Not tested:** on a handheld (HW-74).

# Updates 855 to 857 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - better recaps, a better Save Vault, whole covers and empty pages (owner: "improve the weekly recap ... the monthly and stuff as well and ... the look of the save world and ... the other features"); for the version after v0.7.2
**856, the recaps (week, month, year):**
- The first screen says it all: total time, days, four numbers and the podium side by side, the title up between the keys (one column under 560 dp, as before).
- New: how it compares with the time before (`YearRecap.before`): a week still going is compared with last week up to the same weekday and hour, a finished one with the whole one before.
- A month is a calendar (each day the stronger the more was played), a week and a year are bars with their times; beside it the longest session, the first game and the busiest day, with covers.
- Most played: a card each on the game's own picture, with its share and sessions. Consoles: one bar of the whole time. An empty week or month says so in the middle, with what to press.
- Going to another week, month or year no longer blanks the page: the one shown stays until the next is added up, then all of it changes together. Keys and touch as before.

**857, Save Vault and other pages:**
- Save Vault from 680 dp of width on (Flip 2, Thor, Odin; not 4:3): the picked save up close in a panel on the right (`SaveVaultPanel.kt`): its picture on its own colours, where it is, when it was saved. It takes no focus; a tap opens the save. Narrower screens keep the line under the grid.
- Stats: the three recaps are cards with their time on them (`YearRecap.totals`), "Last year" is new, most played games have covers, nothing played yet is said once.
- What should I play?: covers and consoles. A game's play stats: no boxes with a dash. Second screen: empty pages say so with an icon.

**855, small things:**
- Whole covers (853) in Airy, Night menu, File select, Pocket Quest, and the posters of Cinema and Arctic too (`CoverOnCard`). TV room: the logo stands in its strip, no longer under the name. Library with small boxes: three lines for a name.
- Windows with nothing in them: an icon and a line in the middle (`EmptyState(icon = )`), 12 places.
- Settings: 13 folded groups say what is in them; "What the buttons do" is a list with the buttons drawn, not a paragraph. The preset "Rummaged box" really is crooked.
- Files: data/YearRecap.kt; ui: YearRecapDialog, SaveExplorer, SaveVaultPanel (new), StatsContent, HubScreens, GamePlayStats, WhatToPlayDialog, SecondScreenHome, SettingsDialog, HomeChrome, DialogChrome, LauncherScreen, SmartArt, TvRoomHome, StyleAiryHome, StyleArctic, StyleCardboardBox, StyleCinema, StyleFileSelect, StyleLibrary, StyleNightMenu, StylePocketQuest, and the windows with an empty state (AccessoryStatus, AchievementListDialog, AppDrawer, BackgroundWork, GuideScreen, RaSocialUi, RommBrowser, ShortcutsPanel, SyncPrompts). No new setting. Tests: Recap856Test (new), Dialogs837RoboTest, three text counts.
- **Checked:** full suite 6106 tests + the 740 heavy ones, 0 failures; static checks strict PASS; QA self-tests 338 OK; CLOUD RENDERS looked at (698x393, 853x480, 853x1500, 640x480 with 1.3 text). **Not tested:** on a handheld (HW-73).

# Update 854 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Settings easier to read, bigger boxes in "Box collection" (owner: "continue working on anything that can improve the app UI wise"); for the version after v0.7.2
- **Settings, a section's list:** every sub-page says in one line what is inside (`ui/SettingsHints.kt`, all 40).
- **Settings, cards:** side by side only from 700 dp of page width on (it was 460): on every handheld a switch beside another had room for three words a line, up to nine lines. One under the other each has two or three whole lines (`SettingsGrid(twoFrom)`).
- **Settings > Home:** "Save changes for" is one line on the sub-pages; its explanation stays on Home's own page and wherever "Only this layout" is picked.
- **Grid, cases at their real sizes:** the cell has the shape of the biggest case shown (`realCaseAspect`), no longer a cover's tall one with a third of the screen empty; the preset "Box collection" uses the medium size (only when you apply it).
- Files: SettingsHints.kt (new), SettingsDialog.kt, DialogChrome.kt, GridHome.kt, data/LayoutPresets.kt; tests SettingsHints854Test (new), SettingsFocus812RoboTest, WindowWordsSurvey682Test, RollReveal76Test.
- **Checked:** static checks strict PASS; the new and changed tests PASS; CLOUD RENDERS of Home, Theme, Music & sound and Controls at the Flip 2's width and of Box collection looked at; full suite 6274 tests, 0 failures (it holds 852 and 853 too). **Not tested:** on a handheld (HW-72).

# Update 853 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - whole covers and calmer windows (owner: "continue working on anything that can improve the app UI wise", "do whatever you see fit, I allow it"); for the version after v0.7.2
- **Whole covers (new switch, on):** a square cover on a tall card lost the sides of its title ("METROI"). Where filling the card would cut more than 16 % of a cover it stands whole (5 % off its edge at most) across a soft wash of its own colours, and the console badge stands on that wash instead of on the title; covers of the card's shape look as before. Grid, the Voltcap row and every home that draws its cards through `StyleArt`. Not the Cards layout (update 202 took its soft copy out on purpose), nor covers you moved yourself (Art position). Settings > Home > Layout options > "Whole covers" (`Features.wholeCovers`, `WholeCover`, `ArtFallback.coverBand`).
- **Game windows:** no line about save sync for who hasn't set it up, nor for apps (`GameSyncView.quiet`); every other state shows as before, and the Save sync key stays.
- **Record crate:** what the game is about, in the half of its panel that stood empty.
- **Resume:** the next achievements read (they were nearly invisible), Details shows year, kind and maker, its cards end where the four keys on the left end, and those keys are equally wide.
- Files: Features.kt, SmartArt.kt, StyleHomes.kt, GridHome.kt, GameCard.kt, GamePopupStatus.kt, GameWindow.kt, StyleRecordCrate.kt, StyleConsoleHomes.kt, SettingsDialog.kt, SettingsIndex.kt; tests Looks853RoboTest (new), WinFacts809RoboTest, PresetHome848RoboTest.
- **Checked:** static checks strict PASS; the new and changed tests PASS; CLOUD RENDERS at the Flip 2's size with the switch on and off looked at (Grid, Library, Voltcap row, Timeline, Consoles, Dashboard, Resume, Record crate); full suite 6269 tests: three failures, all the tests' own (File select's More was recognised by the save sync line that is gone; a line of code compared word for word), corrected in 854. **Not tested:** on a handheld (HW-72).

# Update 852 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what a review of all code since v0.7.2 found (D747 to D756); for the version after v0.7.2
None of it is in v0.7.2, except the R1 sheet's first B before Android 13.
- **Peanuts (Switch) saves (D747):** a sync could leave a save made of files from two handhelds. A save is judged and settled as a whole now: all of one side's, or one question for it (`SwitchSaves.plan` / `settle`, `CloudSync.settleSwitchSave`). The version not kept goes to Sync conflicts first; a connection lost half way changes nothing. Known limit (D756): the other handheld keeps files of its own that the kept save doesn't have.
- **Right held down (D748):** 851's rule reached only the homes that step through the view model; about twenty with keys of their own now say so too. A held step is what the player's button does, not what the test says.
- **Resume (D749):** no crash with Endless and a category of one game; a new category's row is there from its first frame.
- **First B (D750):** Settings and the R1 sheet go back at the first B before Android 13 too.
- **Steam (D752):** old achievements no longer count as new when the public page stands in for the Web API.
- **Small (D751, D753 to D755):** Settings search doesn't pull the light back up; the phone remote leaves a home behind a game alone; changing the RetroAchievements account no longer holds the screen; What's new and the battery note open with their button lit and read on with the pad; Reset to preset resets a part's look; lyrics and playlists aren't asked for behind a game; the first game's logo comes; RomM pages end.
- Files: data: SwitchSaves, CloudSync, SyncTrees, DriveClient (a pretend Drive for tests), SteamAchievements, SteamTrophies, RaProfile, PresetParts; ui: GlidePos, TileBig, LauncherScreen, StyleConsoleHomes, GameDock, SettingsDialog, NotificationsPanel, DialogChrome, WhatsNew, BatterySaverUi, NowPlayingPanel, PlayerPages, RommBrowser; MainActivity, LauncherViewModel. No new setting.
- **Checked:** static checks strict PASS, QA self-tests 338 OK, the new tests PASS (every small save there can be, the real sync against a pretend Drive); full suite on e7f2f100: 6267 tests, one failure, `StepWork842RoboTest.heldKeepsItsCovers`, the test's own: another test had left Cinema on "Not played yet" (30 games), so the row ended halfway (shown by setting that row on purpose: 0.850 against 0.993); the test now starts on the first row and passes, no app code changed. QA build qa-852-e7f2f10. **Not tested:** on a handheld (HW-71; Peanuts with a real Drive HW-62: only possible in a real version, the QA app never syncs).

# Update 851 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of 849 found: nothing goes missing while Right is held (D741 to D746); for the version after v0.7.2
- **Right held down (D741):** all 53 homes filmed while it is held. Cinema's, Arctic's and Resume's rows stood empty, Blades and Coverflow details had no big cover, the Voltcap row had a hole at its wide place, names were faint or in each other, the picked game ran out of view (Timeline, Twin homes). Cause: glides that began from a standstill at every step, covers made only round the newest game, fades begun again 20 times a second. One rule for all now (`StepPace.held`, `glideSpring`, `stepSpring`, `trailing`, `glideToItem`, GlidePos.kt): glides keep their speed and pull harder while held, covers reach back to where the row still is, names and pictures are simply there. Single presses move as before. The Voltcap row keeps a fixed wide place while held and hands over to its own wide card without a changed frame as you let go.
- **Consoles (D742):** the games come out of the console once, as the home opens; L2 / R2 swaps them at once (rule 14).
- **Settings opened by touch (D744):** the first press on the pad lights the page's own first setting.
- **Pale themes (D745, D746):** "No games match" stands on its own dark plate in every home; the rarity in achievement lists reads at 4.5 : 1 on every theme.
- **Tile home's badge and count (D743)** stay where they are: the owner wanted it so.
- **Artwork library:** the name in dark letters is always the one the light bar is on.
- **For testing only:** a file `qa_start_animation` in the QA app's external files folder lets a planned launch play its start animation without starting the game; it does nothing outside `com.shelf.launcher.qa`.
- Files: GlidePos.kt, Motion.kt, HomeExtras.kt, LauncherViewModel.kt (one line), GameDock.kt, GameCard.kt, AnchoredStrip.kt, EndlessRow.kt, TileBig.kt, HeroCarousel.kt, CubeHub.kt, Twin*.kt, SettingsDialog.kt, AchievementViews.kt, LauncherScreen.kt, QaClip.kt, TestHooks.kt and the Style* files of the homes. No new setting.
- **Checked:** static checks strict PASS, QA self-tests 338 OK; the new tests and the film of all homes PASS; full suite 6254 tests: first run four failures (the Voltcap row shrank its wide card as the button was let go, fixed; three were the tests' own), second run one (Cinema, see 852). The builds of 7d746724 and aef372ab were not handed out; 852 replaces them. **Not tested:** on a handheld (HW-71).

# Update 850 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - "Details" as bright as its neighbours, no plain apps in the screensaver (owner, 27 Dec); for the version after v0.7.2
- **Game window, Details (D739):** batch 523 drew Details as an outline only, so it looked darker than Trophies and More beside it. Every key but Play has the same fill now (`SceneKey`; Museum's own copy of the rule too).
- **Screensaver (D740):** it picked from every installed app, in the library or not, so Gallery and the like came up. It takes the library's games only now (`saverPool`), on both screens and for "Only animated heroes". Android games, Steam games and recomps stay; "Android game" set by hand on an app counts.
- Files: WinScenesMore.kt, ScreenSaver.kt, LauncherScreen.kt; tests Owner850RoboTest (new), SmartArt812RoboTest.
- **Checked:** new tests; all 53 layouts' windows at the Flip 2's size looked at (CLOUD RENDERS); static checks strict PASS (793 files). QA self-tests 338 OK; full suite 6243 tests, 0 failures. QA build qa-850-0a43ca9. **Not tested:** on a handheld (HW-70, 6).

# Update 849 (27 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a calmer, tidier look in every home (owner: "work on the UI"); for the version after v0.7.2
- **Calm picture behind lists and grids:** Grid, Library, Timeline, Consoles, Dashboard, Disc station, Hero tiles, the Twin homes, Record crate and Cards write on the game's picture; it stayed sharp there, so names ran into it. The existing "Blur behind the games" (Theme > Background, 0 = off) reaches them now. Blurred once per picture, nothing per frame (`calmArtLayout`, `calmArtLook`, HomeChrome.kt). Homes that show the picture itself keep it sharp.
- **Achievement count off the title:** new place "Automatic", the default: a cover's foot, else the top right (wide pictures, cartridges, cases). A corner picked before stays. Tile home as it was (Features.AchPlace, `achCorner`).
- **Consoles:** the games beside the picked one are solid and stand back in shade (they were see-through); console logos too dark for the dark units are white (`PlatformLogos.whiteOnDark`).
- **One frame, no repeats:** the achievements part was a box in a box with an empty strip; Hub's low cards no longer have grey words behind their title; Hero names the category once; with its logo on screen the game's name is there once less on Icon bar and Hub; Timeline's top line gives the play time only; Library's panel no longer repeats the count on its cover; Record crate's badge is short.
- **Shades without an edge:** Dashboard's and Timeline's side shade runs to the screen's edge. The category name dims to 80 % instead of 60 %.
- Files: Features.kt, AchSpots.kt, GameCard.kt, GridHome.kt, HomeChrome.kt, LauncherScreen.kt, HomeParts.kt, HeroCarousel.kt, CategoryTitle.kt, ConsoleBadge.kt, PlatformLogos.kt, DockBacking.kt, QuickSettings.kt, SettingsDialog.kt and the Style* files of the homes named. No new setting stored under a new name.
- **Checked:** new test CalmUi849; 61 presets at the Flip 2's size before / after, 12 at 4:3 (CLOUD RENDERS). Static checks strict PASS (793 files), QA self-tests 338 OK; full suite 6241 tests: one failure, a word-for-word source check of a line changed on purpose (TwinTileNames418), updated as strictly and passing; app code unchanged since. QA build qa-849-0958137. **Not tested:** on a handheld (HW-70, one list for 843 to 849).

# Update 848 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - speed, readable badges, presets with Edit Home parts (owner: "fix all of it and then we'll test on flip", "review all layout presets, make mockups, put the Edit Home things into them"); for the version after v0.7.2
- **Presets with parts (new):** 21 of the 126 presets bring the game's logo, its achievements, news or its description, only where the Flip 2's screen and a 4:3 one both have the room (PresetParts.kt). A part you placed or moved yourself is never touched; undo takes the preset's parts off again; "Reset to preset" puts them back. Where a preset's big logo stands, the small one by the name steps aside (`TitleOptions.rowLogos`). The TV room has none.
- **All 126 presets looked at on the real home (D737):** File select with eight files (names and stars cut), Coverflow details (facts behind the clock), Rental shop (a picked case ran into the sign), Tile home "Big tiles" (profile picture over "All"), Dashboard (small text on a busy picture; its presets also bring firmer glass), Green core (the category twice), Cardboard box (half its note empty), Cube ("5 h 15 / min").
- **Speed:** a step makes far less anew: Cardboard box 2202 to 966 rebuilt parts, Hero tiles 1125 to 810, Channel 992 to 692, Circuit 1282 to 997, Rental shop 1651 to 1182, Arcade 1060 to 884 (Game shelf 2442 to 2722, slightly more: not explained). Saved keys and accounts open beside the start, not before it (D24). Settings shows its frame first, its rows right after (D165). The Cardboard box draws the spines first (D109).
- **Looks:** short console badges on small covers, so titles stay free (`badgeCompact`); Rental shop with two taller shelves; Icon bar bigger with few games; small grey text is lighter.
- **R1:** its tiles are there from the first frame, so the first tap counts (D514).
- **Labels that slid (D399, D444):** Cinema "More info", Terminal's path and SYS line, the console line of Consoles, Side menu and Twin icons, Tile home's name at large text fit now, the console's short name standing in where needed. Left: Pocket Quest's unselected "Continue playing" tab at x1.3 (its strip is that narrow; whole once picked) and very long game names.
- **Game Boy Advance cartridges without a label picture (D185):** "Full stickers on Game Boy Advance cartridges", OFF; the owner decides from the side by side (R25). Real scans, own pictures and custom models are untouched. New switches in Features.kt: gba_full_label, preset_parts.
- **Checked:** new tests (PresetParts848, PresetFixes848, PresetHome848, SavedConnections848, Looks848, StillCtx848, GbaSticker848, R1Panel831 `theHandheldsTilesAreThereFromTheFirstFrame`); every preset at both screen shapes and every home at x1.0 and x1.3 as CLOUD RENDERS. Full suite 6234 tests, 0 failures; static checks strict PASS (793 files), QA self-tests 338 OK. **Not tested:** on a handheld (HW-69); the speed is counted work, not frames.

# Update 847 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a calmer, better looking home (owner: "more aesthetically pleasing without overcluttering it", better presets, Tile home like the sent picture); for the version after v0.7.2
- **Tile home, Big cover (new, off by default):** the game you're on as one tall cover, its name and play time beside it over the row, the others as smaller covers on the same floor, collections as folders between them, the round buttons as a pill in the middle of the top. Layout options > "Big cover" and "Collections as folders", or a preset: "Big cover", "Big cover, calm" (TileBig.kt).
- **Presets:** the eight homes without any have two or three each now (Arcade, Cinema, Arctic, Coverflow details, Artwork library, Pocket Quest, Pocket classic, Pocket ribbon). None changes your game look (LayoutPresets.kt).
- **Names on white pictures:** a very light background picture is measured once and darkened only as far as white names need; dark ones stay as they are. Theme > Background > "Darken bright pictures", on (BrightArt.kt).
- **Few games:** Bubbles and Memory card show a few games in the middle, a single row a little bigger, not in the top left corner. The Rental shop's shelves stay: their number must not depend on the category (rule 14).
- **Starting a game:** the cover flies from its place on the home to the middle of the starting screen; the classic details window grows out of the card too (LaunchAnimation.kt).
- **Cases without a cover, console look (on; the owner saw the side by side and left the choice to us, R25):** the console's colours, a big name and the console's picture. Game look > More look options > "Console look for games without a cover" (Case3D.kt, NoArtCover.kt, ShelfHome.kt, Carousel.kt). Covers, real scans, own pictures and custom models are untouched.
- Four new switches in Features.kt: tile_big, tile_folders, bright_art_shade, case_console_front.
- **Checked:** new tests (TileBig847, BrightArt847, Launch847, Presets847, FewGames847), static checks and QA self-tests pass; every home looked at with nearly white pictures and with 2 and 4 games, cases before / after (CLOUD RENDERS); a film of a game starting (`VOLTCAP_LAUNCHFILM=1`, `*Launch847Film*`; it showed the cover going dark for a moment as it left its card - the home dims only once the cover is whole now, with a test); full unit test run, 6209 tests: 5 failed, all quoting lines of Tile home that Big cover extended, corrected; GitHub: Verify 52008211847 and the QA build 52008211795 (qa-847-b837f5d) both green. **Not tested:** on a handheld (HW-68).

# Update 846 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of 842 left, and Terminal's menu (D719, D736); for the version after v0.7.2
- **Flip 2, qa-842 (docs/qa-evidence/hw-20261226-842):** 0 crashes, HW-64 PASS; Case stacks 14 / 8 / 2 % janky (21 to 24 % on qa-841).
- **Opened by touch, nothing lit (D719):** a window opened by touch from R1, Settings or the game window had its first button lit if you had opened those with a button. They notice a touch now (`noteInput`).
- **Terminal window and list (D736):** the commands grew 2 to 3 px and their words moved sideways as soon as one was picked: its ► comes from a taller, wider font. It is always laid out now, a little smaller so it stays inside the line, and seen only on the picked one (`termLine`).
- Files: KeyInput.kt, NotificationsPanel.kt, SettingsDialog.kt, GameWindow.kt, WinScenesConsole.kt, WinPagesTerm.kt, StyleTerminal.kt.
- **Checked:** new tests (TermRows845, R1Panel831 `aTouchOnTheSheetCounts`). **Not tested:** on a handheld (HW-67).

# Update 845 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what still jumped instead of moving (D732-D735); for the version after v0.7.2
Every home, one press, each frame compared with the one before (new survey `VOLTCAP_POPS=1`, StepWork842 `pops`): 47 of 53 clean, four real jumps fixed.
- **Channel grid, Hero tiles (D732):** the grid glides a column over, as "Scroll on continuously" says; it jumped, because "Pages: just change" (the default) stopped it too. Picked for the layout itself, "just changes" still counts; a new category is there at once (rule 14).
- **File select (D733):** the block you leave settles instead of standing straight at once. **Bubbles (D734):** the light fades from one bubble to the next. **Cards (D735):** a shine stays on its card.
- Left as they are: Pocket camera's shutter (meant to blink), pictures that were still loading in the test (Airy, Consoles).
- Files: StyleConsoleHomes.kt (ContinuousGrid), StyleFileSelect.kt, StyleBubbles.kt, StyleCardBinder.kt.
- **Checked:** the survey again (Channel, File select, Bubbles and Cards clean), new tests for the grid. (Two older tests, AlignSettings774 and ConfirmRoom682k, failed in the first full run: they read what a home drawn earlier in the same worker left behind - TextAlignPrefs.classicDrawn, TvScreen.front. Proven by putting it there; the shared test rule now clears it, `forgetDrawnHomes`.) **Not tested:** on a handheld (HW-66).

# Update 844 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Voltcap row and Hero carousel do far less work while moving (D718, D730, D731); for the version after v0.7.2
- **Voltcap row:** the cards that grow and shrink are only sized anew on each frame of a step, not made again (1876 -> 437 rebuilt parts a step); in its carousel views the whole row was made again for the cards' order.
- **Hero carousel:** each cover and name is laid out once, for where it comes to rest, and glides and grows as a layer (1335 -> 228). Names no longer try new sizes and lines on the way.
- **Golden frame (D730):** a mastered game made its whole card again about 24 times a second at rest. The frame is drawn from its clock now.
- **No cover (D731):** the console on the card glides and grows with it instead of jumping from the middle to the right.
- Files: GameCard.kt, GameDock.kt, HeroCarousel.kt, AppIcons.kt (MissingArtPlate).
- **Checked:** new tests (StepWork842: limits for both homes, the shimmer at rest); every home before / after at rest as CLOUD RENDERS (only clocks and sliding names differ); frames along a step looked at. **Not tested:** on a handheld (HW-65).

# Update 843 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - polish after 842, for the version after v0.7.2 (not in the QA build of 842)
- **Recap podium:** where there is room its steps are wider and a name takes up to three lines, so a name of up to about 60 letters stands whole instead of sliding past in a narrow column (longer ones still slide) (YearRecapDialog.kt).
- **Test at rest (842):** in a full run the Rental shop counted as working at rest: each case was made once, in both looks the test took. It looks until a home is quiet now (12 looks at most) and keeps the counts in app/build/quiet842.txt; a home that never stops still fails.
- **Looked at (CLOUD RENDERS, 853x480 dp, x1.3):** Cartridge shell, Artwork & details, Guide, Recap, Stats, Achievements, ROM folders: nothing else. **Not tested:** on a handheld.

# Update 842 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the rest of the Flip 2 check of 841 (D706, D711-D715, D137) and smoother homes (D716, D717); for the version after v0.7.2
- **Smoother moving (D137, D716):** Case stacks, Game shelf, Rental shop, Side menu, Circuit, Spotlight and your own scenes made every game on screen again on every frame of a step. Now only what moves: a third to a sixth of the work (table in D716). They look the same.
- **Less battery at rest (D717):** Grid and TV room made every game again about 20 times a second while you only looked at them, through the glow of the one you're on; Pocket Ribbon, Side menu, Memory card and Rental shop part of theirs. Nothing now.
- **Windows opened with the pad (D713):** Artwork & details, Cartridge shell and Guide start with their first control lit; opened by touch nothing is.
- **Cartridge shell (D714):** on a low screen the search and filters stand beside the shells, so there is room for them at large text.
- **Recap (D715):** the light goes along with L2 / R2 from week to month to year.
- **Names:** Library's selected name is plain white (D706); a very long name without a cover takes up to six lines (D712).
- **PS2 save icons (D711):** one that stretches or leaps stays in the picture; the little figure in Okami's ball of light shows.
- **For developers:** `OwnScope` (PowerSaver.kt): a @Composable declared inside another has no restart scope of its own. `StyleArt`'s `fx` is a State now, `styleLiftState` beside `styleLift`. Survey of every home, a step and at rest: `VOLTCAP_STEPS=1`, `*StepWork842*` -> app/build/steps842.txt, rest842.txt.
- **Checked:** the new tests (Fixes842, StepWork842), static checks and QA self-tests pass; every home compared before / after as CLOUD RENDERS (only the clock differs); full unit test run: 6176 of 6179 passed; the other three were tests, not the app (an old line of code quoted, a stray retry of an earlier test counted, covers still loading counted as work at rest), corrected and passing on their own - the full run again is the Verify run of this commit. **Not tested:** on a handheld (HW-64); the cloud counts rebuilt parts, not dropped frames.

# Update 841 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check of 840 found (D704-D711); for the version after v0.7.2
- **Settings search (D704):** a result that is a card, a menu row, a heading or a button now lights up on its page. Before, "ROM folders" or "Over other apps" opened the page and the light stayed on the side list. About 30 titles it didn't know are in it.
- **Orange on light pictures (D706):** Voltcap row's category and "New" lines, Library's selected name and count: a dark edge and a lighter orange. Dimmed names (Library's other tabs) have the whole edge and are brighter.
- **Large text in the console browser:** Generations keeps the console's name whole (D707), Drawers show long names in three lines (D708), Slides' covers start under the title (D709). Slides' shadow was drawn over the front cover, at every text size: under it now.
- **Twin icons at large text (D705):** the category's name keeps off the left panel. **Accounts (D710):** "RetroAchievements" in one piece.
- **PS2 save icons (D711):** a figure that stands beside its own axis (Okami) turns in the middle of its place. Shadow of the Colossus' icon really is all black.
- **Cinema:** a very long name on a tile without a cover takes four lines at the normal text size.
- **Checked:** all 6163 unit tests, static checks, QA self-tests; console browser and Library looked at as CLOUD RENDERS. **Not tested:** on a handheld (HW-63).

# Update 840 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Peanuts Native saves in the Google Drive sync; for the version after v0.7.2
- Opening `.nup` and `.nutshell` games was there already (813). New: their saves, in the existing sync (`SaveKind.SWITCH`, `data/SwitchSaves.kt`): the same Drive folder, conflicts, backups and Save Vault as every other emulator.
- **Folder:** found by its content on internal storage or the SD card, else "+ Peanuts Native saves…" in Settings › Sync; "Change" moves it. Peanuts' own private folder can't be read on Android 11+: a note says how to pick a shared one in its settings.
- **Matched by title ID** (file name, `.nutshell` text), never by the title. First user, other users and device saves are three separate saves, all kept. The documented working files are left out.
- **Not during play:** nothing up or down while the game is open; replaced from Drive only when it is closed and no longer holds its save. Changed on two devices: you choose, the other version is kept in Voltcap/Sync conflicts.
- **Eden:** looked into, not mixed (docs/claude/NATIVE_RUNTIMES.md, "Eden"): Peanuts can import an Eden save itself; the way back isn't documented and the user IDs differ, so the two never share a Drive folder.
- A `.nutshell` game's own app is the one waited for before saves are replaced (it was the console's emulator).
- A game's own files whose names start with a dot are part of its save; only the documented working files are left out.
- **Checked:** `SwitchSaves840Test`. **Not tested:** on a handheld with Peanuts installed (HW-62).

# Update 839 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - achievements, Settings taps, names on light pictures (D698-D703); for the version after v0.7.2
- **Achievement lists (D698):** the D-pad goes one trophy at a time in every layout's list, the lit one always whole on the screen.
- **Steam (D699):** list and names asked for together, short waits, one retry; the public page when the key gets no answer; what is known shows at once; unlock rates come after.
- **Filters (D700):** All / Locked / Unlocked / Next up with one press, in the full list, the windows' lists and the Cross menu.
- **Settings (D701):** the first tap on a sub-page opens it. The page was kept in two places and the screen watched the wrong one. And after "back" the list slid along for the focus, and Android takes a tap on a sliding list as "stop": with a finger it stays where it is now.
- **Names (D702):** light letters over a home screen always have a thin dark edge, whatever the style, also the counts, hints and menu words a layout draws itself (`InkText`); "Blur behind the names" at Crisp takes it away.
- **Finding options (D703):** "Names over pictures" moved from Theme › Background › Behind the dock to Home › Name & logo; about 60 titled settings the search didn't know (most on Screens) are in it now, checked page by page by a test.
- **Not tested:** on a handheld (HW-62).

# Update 838 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - behind the screens, part two, and Settings at large text (D666-D697); for the version after v0.7.2
- **Tuner (D672):** straight from one game to another, the second one ran without AutoTDP and heat guard: the loop's stop and start came together and the start was skipped. The stop now waits 1.5 s and is dropped when a game needs the loop. Fan behaviour unchanged.
- **Saves (D670):** sent after a minute at the latest, also when the emulator keeps writing a log or cache beside them.
- **Screensaver:** nothing runs behind the black it fades to (D668); console and game names as everywhere else, also on the second screen's wall and game page (D669).
- **Artwork and details:** about 20 consoles' numbers for IGDB, RAWG and TheGamesDB (D666; the RAWG ones not checked against a source: a wrong one only falls back to the search over every console); 1 January releases show their own year (D667).
- **R1 (D671):** the floating-button tile is looked for again when the handheld's service wasn't up yet.
- **RomM browser:** a server's many consoles take one row, not the whole screen (D673); a game that comes twice no longer closes Voltcap (D674); servers without a total are read past 60 games (D675). Games without a cover show the console's picture.
- **Manual:** opens again at the page it was left at, while Voltcap runs.
- **Settings at large text on a small screen (D676):** every page looked at, 640 dp at 130 %. Rows of buttons wrap (screensaver "5 min" and "Never", Spotify's "Copy", second-screen look, mirror and zoom chips), colour names and "Screenshots" whole,
  descriptions under the switch over the whole row (`narrowForText`), category order with its buttons under the name (`LabelWithActions`), shorter names on Backup's buttons (the note says the rest), the page's description only where it fits whole.
- **Over games:** the music chip shows whole lyric lines and keeps its height (D677), the stats box its width (D678). The in-game Quick menu is read with the D-pad to the end of the list, its buttons stay (D681).
- **Lyrics and playlists:** one look-up for the small and big player, the screensaver and the chip; songs without times follow the song. A playlist that can't start says why, "No playlists" only when Spotify said so (D679).
- **Second screen in a game (D686):** only the clock in the corner is drawn each second, not every page; the arrows stay at large text.
- **RomM (D685):** the list goes on after a page that overlapped another or a dropped connection. **Guides (D684):** chapters in reading order, an incomplete one fetched again, four pages at a time.
- **Achievements over a game (D696):** the comments being read stay open when music pauses or a trophy comes; another list starts at its top.
- **Artwork downloads (D683):** Android 15's six hours a day no longer close Voltcap.
- **Spotify's player:** a long title centred like the rest; a song without a cover shows a note, also on the Widget Board.
- **Game window (D697):** Tiles, Grid and Hero show all four buttons on the Flip 2: "Trophies" where "Achievements" pushed More behind an arrow.
- **Windows (D680, D682):** popups open at their first line; the big player's lyrics note and button fit; stats bars, "1 save differs", "1 point"; crash reports' lines whole.
- **Taps (D689, QA rule R29):** a tap acts on what is on the screen now. The touch areas kept the game, category or state they started with: Play in Cinema could start another game, five layouts could open another category, the mixer's
  speaker only muted, and a profile locked since the screen came up opened without its PIN. Every home tapped all over (`Taps838RoboTest`), and a new check (TAPSTALE) finds the kind.
- **Achievements (D693, D694):** Game Gear, 32X, SG-1000, Lynx, Atari 7800, Jaguar, ColecoVision, Intellivision, Vectrex, Pokemon Mini, Odyssey 2, Channel F, Supervision, Mega Duck, MSX, WonderSwan Color, Neo Geo Pocket Color and Famicom disks are looked up on
  RetroAchievements (never were), by its own rules (docs.retroachievements.org "Game identification"); PC Engine CD, Neo Geo CD and 3DO by the game's name. Unmatched games are looked at once more. An unlock counts on the game's cards at once.
- **ES-DE's folder names (D693):** "wonderswancolor", "ngpc", "atarilynx" and the like get their RetroArch cores, emulators and ScreenScraper's own system.
- **Save Vault (D695):** the save you're on stays when a sync ends or one is hidden; a long list of saves is read with the D-pad; with icons or the PS2 look the icon itself flies into the window.
- **Phone remote (D688):** its buttons go to the window that is open. **Spotify (D690):** lists go on past podcasts, with Try again. **Mixer (D691):** effects never go onto another app after a restart. **Reading (D692):** one D-pad press moves two thirds
  of what you see. **Artwork (D687):** a cover saved broken is fetched again. A shared look code with wrong values in it changes nothing. A manual's page that can't be drawn says so.
- **No crash:** every style home with random keys, taps and a library of 0, 1, 2, 3, 9, 40 games changing under it, on four screen shapes, endless on and off (`Monkey838RoboTest`, `VOLTCAP_MONKEY`).
- Tuner: "back to normal" also stops its stick lights. Screen layouts: Save needs an app first.
- **Files:** IgdbApi, RawgApi, TheGamesDbApi, Romm, SaveObserver, ShelfNotificationListener, DeviceControls, TuneService, ScreenSaver, SecondScreen, SecondScreenTools, SecondScreenMagnifier, SecondGamesPage, ScreenMirror, RommBrowser, ManualReader, DialogChrome,
  OptionIcons, SaveVaultLooks, SettingsDialog, ImportPreview, SpotifySettingsCard, BackupProfilesCard, NotificationsPanel, HomeAdjust, SpotifyRepository, PlayerPages, MusicPlayer, BigMusicPlayer, NowPlayingPanel, MusicOverlayView, PerfOverlayService, StatsContent, SyncPrompts, SpotifyScreen, QuickMenuActivity,
  PinShortcutActivity, QuickSettings, CompanionHub, SecondShowcase, SaveExplorer, RaMatchStore, RaHasher, RetroAchievementsApi, ConsoleNames, CoreRegistry, EmulatorRegistry, ScreenScraper, ConsoleLogos, LayoutPresetStore, RemoteKeys (new), RaOverlayView, WidgetBoard, WinScenesMore, SpotifyPlayer, MixerEffects, MixerActivity, ProfileSelect, the Style* homes, GridHome, TvRoomHome, LauncherViewModel, ArtDownloadService, GuideProviders, CrashReportsCard, ScreenLayoutsUi, HeroCarousel, GamePlayStats and the achievement windows' points; tests `*838*` (20 new files). Nothing to copy (edited in `app/`).
- **Checked:** full suite 6056 tests: 2 failures, both checks of the source's wording, updated and passing since; static checks strict PASS; QA self-tests 338 OK; every Settings page and the newest 30 windows looked at at 640 x 480 dp with 130 % text; about 100,000 random steps over all style homes without a crash. CLOUD RENDER only. **Not tested:** on a handheld (HW-61).

# Update 837 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the whole app, window by window and behind the screens (D622-D665); for the version after v0.7.2
- **Owner:** "Check out the whole [app], every single feature, and polish anything needing polishing and fix anything needing fixing."
- **How:** every small window, console browser, music page and second-screen page (about 140) drawn at 640 x 480 and 853 x 480 dp, normal and large text (Dialogs837RoboTest, `VOLTCAP_837`); the code behind them read.
- **Freeze (D635):** a sliding label in a full window was measured narrow and wide in turns for ever.
- **Nothing lost:** cloud sync keeps a star, cover or link set while it runs (D647), waits its turn (D648), looks its folders up afresh (D649) and asks before an empty save replaces a good one (D650); a RomM download on a full card no
  longer leaves half a game or takes the old copy (D636); an own picture that can't be read keeps the old one (D641); Wi-Fi / Bluetooth come back after sleep even when Android ended Voltcap (D655).
- **"None" only when the source said so (D662, D663):** logos, clips, screenshots and disc numbers looked up without a connection were remembered as "has none" for good. The doubtful ones from before are asked once more.
- **Starting a game (D625, D642):** a missing file or a card that is out is said, before the emulator opens on a black screen; an emulator by its name.
- **Words:** no raw errors (D622, `PlainErrors`), days by the calendar (D623), "1 game" (D624), about 40 texts pointed to Settings places that are gone (D644, new check SETPATH, QA rule R28), names keep their hyphens (D652).
- **Settings search (D645):** 74 settings it didn't know; a test reads every page's rows now.
- **Windows:** the shared window everywhere, so buttons are always on the screen (D630, D634, D661); a touch way out of guides (D631); shell picker (D632), console browsers (D627 - D629, D637, D639), category tiles and looks (D638, D640),
  recap podium (D658), widget board keys (D659), music screen (D660); long names slide instead of ending in dots (D657).
- **Sources:** 20 more consoles for ScreenScraper (D654), lyrics of the right length (D653), Spotify sign-in (D664), stick lights (D665).
- **Files:** about 90 under `app/src/main`; tests `*837*` (13 new). Nothing to copy (edited in `app/`).
- **Checked:** the window galleries at 640 x 480 and 853 x 480 dp, normal and 130 % text; full suite 5985 tests with 7 outdated wording checks, updated since; static checks and QA self-tests. **Not tested:** on a handheld (HW-60).

# Update 836 (26 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - game windows of every home (D619-D621); for the version after v0.7.2
- "Never played" stands once (D619), an own console is named once (D620), facts that are whole are no D-pad stop, so the windows open on Play (D621). Tests Windows836RoboTest. (CLOUD RENDER, tests) **Not tested:** on a handheld (HW-60).

# Update 835 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a look through every home for more bugs (D607-D618); for the version after v0.7.2
- **How:** every home with ten consoles' games without covers, at 853 x 480 and 640 x 480 dp, normal and large text (Look835RoboTest, `VOLTCAP_835=1` writes the pictures to app/build/look835).
- **Names whole:** Cinema's coverless tiles take three lines (D608); Channel (D613), Twin icons (D614) and Twin desk's console line (D616) with large text; a word is no longer parted from its ":" or ",".
- **Lines:** a name that steps down in size closes its lines up with it (`FullText`, everywhere; seen on File select, D612). Pocket Quest's category names and Pocket classic's "All" stand level with their icons (D607).
- **Library:** long names under wide tiles stand still, only the selected one slides (D610).
- **Memory card:** the light behind a console has no straight edges (D611). **Pocket Quest:** no console badge over the name printed on a cartridge (D615).
- **With one or two games, or none:** File select's top block no longer rocks over "SELECT FILE" (D617); Cover details' console line under a two-line name no longer lies on the case, which starts about 38 dp lower for every game (D618).
- **Console names (D609):** N-Gage, Channel F, Evercade, GX4000, Game.com, Mega Duck, Odyssey 2, Super Cassette Vision, Watara Supervision. Words only; START > Categories offers the same consoles as before.
- **Files:** ConsoleNames, AppIcons, FitText, NoArtCover, PocketClassic, StyleCoverDetails, StyleFileSelect, StyleHomes, StyleLibrary, StyleMemoryCard, StylePocketQuest, TwinDesk; tests Look835RoboTest (new), ConsoleNames329Test. Nothing to copy (edited in `app/`).
- **Checked:** (CLOUD RENDER, tests) the new tests fail on the old code and pass now; D611 and D615 by the pictures only. Full suite: 5,811 tests, 0 failed.
  Static checks strict and QA self-tests pass. **Not tested:** on a handheld (HW-59).

# THE SECOND-SCREEN LINE, updates 835-850 (branch claude/sleepy-darwin-fo12qy, joined in update 935; its numbers ran beside the ones above)

# Update 850 - the lower screen of a game with nothing but a cover (second-screen line, 1 Jan 2027)
- **The same console's games** stand where nothing is known about the game yet (Cardboard box, Game shelf, Case stacks, Case flow, Cover and details, Spotlight, Hero, Cinema, Cards, Magazine, Terminal, Green Core, Panels, Circuit board, File select, Memory card): the page you're on keeps its games and their order, a press goes to one (`LowerAlike`).
- **One cartridge, not two:** the case layouts showed what is in the box twice beside each other when a game has no pictures.
- Files: ui/LowerMore.kt, LowerCompanions.kt, LowerCompanions2.kt, LowerCompanions3.kt. Tests: Companion838RoboTest.aGameWithOnlyACoverIsNotAnEmptyPage (47 layouts, two text sizes), Continue844RoboTest. CLOUD RENDER; on hardware NOT TESTED (HW-61 step 19).

# Update 849 - the lower screen of a new library, and of games without achievements (second-screen line, 1 Jan 2027)
Owner's wish: keep improving the second screen. 47 lower screens drawn with a library nobody has played in yet: nine were a line of text in an empty box.
- Night and Rental shop (charts), Arcade (high scores), Timeline, Arctic, Record crate: their words, and under them the covers of games to begin with, in one to three rows (`LowerNothing`, `lowerRestGrid`).
- Resume and Hero tiles: with nothing to continue the game you're on stands there (picture, story, critics) instead of an empty "Continue".
- Terminal and Green Core: covers of games not played yet under the commands, until something was started.
- Pocket Quest: covers under a short quest log. Cards: the card to go for under the binder; a game without achievements shows its pictures there.
- Files: ui/LowerMore.kt, LowerCompanions.kt, LowerCompanions2.kt, LowerCompanions3.kt. Tests: Companion838RoboTest.aNewLibraryIsNotAnEmptyPage (every layout, two text sizes), Continue844RoboTest. CLOUD RENDER; on hardware NOT TESTED (HW-61 step 18).

# Update 848 (1 Jan 2027, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - a fuller lower screen; the Thor's results of qa-847
Owner: "keep improving the 2nd screen". CLOUD RENDER; no handheld yet (HW-61 step 17).
- **Cinema's lower screen:** the song with its cover (a record without one), its bar and keys on top; under it the game goes on in pictures, with what to earn next and how long the story still is. Without music that is the whole page. It was an empty page with a note in the middle.
- **Magazine:** under a short story stand what is next and the game's length; a long story ends with a whole line and scrolls.
- **Fact sheet** (Spotlight, Hero carousel, Coverflow details): the length of everything and the next achievement too.
- **Short lists** (Console stack, Storage boxes, Library panel, Side menu, Channel grid, TV room, Arctic hub, Timeline): covers of games you haven't played yet stand in the free room, a press goes to one; with none of these, the ones left alone longest. Lists without room for covers stand a little wider.
- **Remote** (Channel grid, TV room): its keys fill it, three more at the foot: statistics, all achievements, cloud saves.
- **Tiles** (Icon bar, Blades, Cross menu, Hub): larger signs, and each says something: who is signed in, how it is sorted, which layout is on.
- **A to Z** (Voltcap row, Grid): under the letters stand the covers from your letter on, where there is room.
- **Arcade:** the high scores have their covers.
- **Galleries** (Airy home, Artwork library, Pocket camera): three or four small pictures fill their column.
- **File select, Memory card without a save:** the free slots are as large as the box allows.
- **From the AYN Thor (qa-847-f453166, QA device, 0 crashes, docs/qa-evidence/hw-20270101-847):** verified: D650 to D654, D645. New and fixed here: **D655** (no sign where an achievement's badge can't be loaded, Volt look; the unlock notice and the covers beside a game's details too).
- **Pocket Quest's game window (D656):** 847 made it so low that the first achievement was cut; found by the full check of qa-847, which failed for it. The window is as high as its picture again.
- **Files:** `ui/`: LowerCompanions, LowerCompanions2, LowerCompanions3, LowerMore, LowerHalf, LowerIcons, SecondScreenHome, SecondScreenVolt, SecondScreenDetails, CompanionHub, WinScenesStyled. Tests: Continue844RoboTest, ThorFixes847RoboTest (it no longer depends on settings other tests leave behind).
- **Checked (simulator):** every companion at two sizes, x1.0 and x1.3, with every part on and with every key pressed; the tests that name a changed file; static checks strict; QA self-tests. **NOT TESTED:** on hardware.

# Update 847 (1 Jan 2027, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - the Thor's results of qa-846
CLOUD RENDER; no handheld yet (HW-61 step 16).
- **Library panel (D650):** a game's name stands in its window when its logo can't be loaded.
- **Game windows (D651):** no empty lines under a short name, in every window that kept room for two.
- **File select (D652):** the story stops at the end of a sentence, with as much of it as the room takes.
- **Lower screen (D653, D654):** Music with nothing playing has a sign, a line and the key to the players in the Lyrics stage too; a game whose picture can't be loaded stands on its console's colour.
- **Files:** `ui/`: HomeCollections, LyricsStage, SecondScreenHome, SecondShowcase, WinSceneStudio, WinScenes, WinScenesHomes, WinScenesHomes2, WinScenesMore, WinScenesStyled, WinScenesWii. Test: ThorFixes847RoboTest (new).
- **Checked (simulator):** every test that names a changed file, all 52 window families drawn, static checks strict. **NOT TESTED:** on hardware.

# Update 846 (1 Jan 2027, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - backgrounds without straight cuts, long song names whole, easier to read names
The part of update 923 of `claude/volt-iq-museum` that fits here. CLOUD RENDER, the backgrounds drawn in a browser; no handheld yet (HW-61 step 15).
- **Backgrounds (D645):** straight cuts gone from Leaf shade, Night drift, Summer festival, Terra, Mountains forming, Hex lattice, Handheld boot and Summer sky; Cover tunnel's turned frames whole and without a jump; the covers on 16-bit cartridge and Handheld and the suns of Comic pages keep their shape.
- **Long song names (D646)** on a label (tape, polaroid, holo card ...) take two lines; they shrank to a sixth and were cut with "...".
- **File select (D647):** a name on a yellow or pastel file is dark, on the block and in its window; the page's name and the stars stand on a dark tab.
- **Hero carousel:** the names beside the wheel are larger and brighter.
- **From the AYN Thor (qa-844-d93f33e, QA device, 0 crashes, docs/qa-evidence/hw-20270101-844):** verified: D625 (never played), D632, D633, D635, D636. Its two new ones, called D637 and D638 there, are D648 and D649 here:
  - **Edit Home, + Add (D648):** "Done" was cut in half; it stands under the scrolling list now.
  - **Side panels, lower screen (D649):** both words of a lit status row are dark on the light green.
- **Strips of tabs** bring the one you are on back into view whenever they come to rest (924 of the other branch).
- **Files:** `tools/themes/scenes/` (12 scenes) and ui/ThemeShaders; `ui/`: HomeEdit, LowerCompanions3, WholeChipRow, NowPlayingScene, WinScenes, WinPagesFile, StyleFileSelect, StatusLooks, HeroCarousel. Tests: ThorFixes846RoboTest, StripRest924RoboTest, SongLines923Test, ShaderCompile923RoboTest (new), Batch478Test.
- **Checked (simulator):** every test that names a changed file, all scenes through the shader compiler, static checks strict, QA self-tests. **NOT TESTED:** on hardware.

# Update 845 (1 Jan 2027, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - game windows without empty halves, pictures for words
The same work as update 922 of `claude/volt-iq-museum`, carried over here; 844's new files were read through once more, nothing to correct.
- **Popups of six more layouts wear their look (D640):** Rental shop (the yellow tag), Cardboard box, Record crate, Storage boxes, Disc station and Game shelf opened plain dark popups and Settings. They take the layout's own paper, ink, accent, frame and corner now, as the others do since 838. Case stacks, Case flow and Coverflow details have no paper of their own and keep your theme. "Windows follow the home layout" off: as before.
- **The R1 panel wears the layout's look too (D641)**, in every layout, its small words readable on the pale ones. Pale panels are clean instead of greyish at the foot (D642). Live tiles' frames match their windows (D643). Category screens: small labels read, no name half hidden (D644).
- **Empty pages** (no guide, no shortcuts, no apps, nothing running ...) say so under a sign in the middle, as on the museum line, not in one small line in a corner.
- **Lower screen:** File select and Memory card with no save show free slots, not one line in a large empty box; the signs on the menu and tile companions are larger.
- **Options in a game's window:** each line has its sign (star, music note, book, flag ...) in 28 window styles; the styles with marks of their own keep them; TV room is as it was.
- **Empty halves of windows** carry the game's story, whole sentences only; nothing is made up for a game without one.
- **The dashboard's pages:** few folders fill the Games page, Music with nothing playing shows a record, a game without pictures stands on its console's colour, taller boxes on Performance, signs on the Widgets board.
- **Stats:** the number first. **Save vault, Inspect:** a save without a 3D icon stands there flat (it was a line of text on an empty page). D637 to D639.
- **Files:** `ui/`: WindowLook, VoltUi, CategoryLooks, PlatformBrowser, NotificationsPanel, QuickSettings, DialogChrome (EmptyState) and the pages that use it, LowerIcons, LowerCompanions, LowerCompanions2, WinOptionIcon, WinRestStory (new), GameWindow (StoryPreview), StyleHomes (playedWords), WinScenes*, WinPages*, PerfPage, PerfSettingsCard, SecondGamesPage, SecondScreenHome, SecondScreenDetails, WidgetBoard, GuideSecondScreen, StyleTimelineHistory, StatsContent, SaveInspect, SaveExplorer; tests Polish922RoboTest (new), Batch478Test, Batch497Test, WindowFamilies838RoboTest, R1Panel831RoboTest, NativePagesDisc682azTest.
- **Checked - CLOUD RENDER / simulator only:** every test that names a changed file; the companions and popups drawn again and looked at; strict static checks; QA self-tests.
- **NOT TESTED:** on hardware (HW-61 step 14).

# Update 844 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - the lower screen goes on where the main one ends; the Thor's findings of qa-843
Owner: "i dont want the 2nd screen to be the same stuff as on the main screen i want it to be more like a continuation of it and make it more nice to look at but also keep all the other stuff in the same layout style". Thor results: docs/qa-evidence/hw-20261231-843.
- **One room over two screens (D635, `ui/LowerGround.kt`, new):** the lower screen's ground is the home's own scene running on - Bubble home's blue, Night menu's sky, the rental shop, the terminal's glass ... turned over at the seam - as a STILL picture (no clock runs for it). Where the home shows the game's picture, its light falls down from the seam; a theme's scene runs on too. The words and keys take the scene's tone (`lowerLookFor`: a pale window on a dark scene keeps its paper as the keys' paper; Live tiles, Channel grid, Hero tiles and Airy stay pale). The frame is open at the top. Pocket camera and Terminal show pictures in their own shades.
- **Nothing said twice:** no lower screen repeats the name, the cover, the console, the time played, the achievements' count, the category, "3 / 12", the clock or the battery. "Clock and battery" (Second screen's parts) is OFF by default now; a choice you saved stays.
- **What it says instead (`ui/LowerMore.kt`, new):** the game's pictures (a tap shows the next; with none, what is in its box), the main story's hours still to go, the next achievement to earn, everything's length, the critics, who made it. The category keys carry the NEIGHBOURS' names.
- **Companions:** Case - Inside / Back / Manual; Disc station - its case and file; Picks - four other games with their covers, never one twice; Fact sheet - pictures instead of the cover; Record crate - notes and track list side by side (no side to turn); Magazine - pictures with the story; Card binder - the whole width for the cards; Gallery - one large, the others as a strip; Timeline - where your time went; Live widgets - Continue and Music as wide picture tiles, Next to earn. Two-screen layouts, Layout Studio, the dashboard and "Scene and facts" are untouched.
- **Icons, covers, no bare corners (owner: "wherever you can use icons and not too much blandness and empty spaces"; `ui/LowerIcons.kt`, new):** every game in a list has its small cover; keys wear their picture where all of a row have the room (words never get smaller for it); facts and status lines have theirs; consoles show their own logo where there is one; tiles have their picture on a plate, all in one line, and say something real (time played, achievements earned). A few rows in a high list stand further apart; the binder's cards are as large as all of them allow; Terminal, Green Core and Circuit board list what was started last under the commands.
- **Popups (D632):** Save sync, Cloud, No manual yet and the small cards take the layout's window; words in every popup read at 3 : 1 or better on the pale layouts. **D634:** a popup with a long name in Pocket camera never came to rest. **D625:** a quest of a game never played opens its details. **D633:** Play reads on Side panels, Bubble home, Disc station. **D636:** "Rare" and the other rarity words on the lit row of a dark window (Terminal 2.99 : 1) are lightened until they read. Sort games said the category twice.
- **Files:** `ui/LowerGround.kt`, `ui/LowerMore.kt`, `ui/LowerIcons.kt` (new), `ui/LowerHalf.kt`, `ui/LowerCompanions.kt`, `2`, `3`, `ui/LowerScenes.kt`, `ui/GameWindow.kt` (lowerLookFor), `ui/LauncherScreen.kt` (HomeGround), `ui/DialogChrome.kt`, `ui/WindowLook.kt`, `ui/FitText.kt`, `ui/ScrollingName.kt` and the popups' files. Nothing to copy (edited in `app/`).
- **Tests:** `Continue844RoboTest` (new: words on the REAL ground of all 47 layouts, the colours stay the layout's, what it says, four different picks, a still ground), `Dialogs844RoboTest`, `PopupRest844RoboTest`, `TextLoop844RoboTest` (new); `Companion838RoboTest` now fails when a lower screen repeats the main one.
- **Checked - CLOUD RENDER / simulator only:** all 47 pairs (main above lower) looked at before and after; the companion, lower, second-pad, popup, window and text tests; strict static checks; QA self-tests.
- **NOT TESTED:** everything of this on hardware (HW-61 step 13): how the two screens meet on the real panels, the idle drawing, the pictures loading while you browse.
- **After the full check (1 Jan 2027):** 3 tests failed there, none in the app: two counted the name printed on a case without a cover as the game's name said twice (the cloud has no covers; `LOWER_INSIDE` marks the drawn case now), one looked for an old line of source text. Build qa-844-d93f33e stands: the only change since is that mark, which nothing shows.

# Update 843 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - what the AYN Thor found in qa-842-b28664d (D626 - D631)
Results taken in: docs/qa-evidence/hw-20261231-842 (QA device, 0 crashes, all 47 companions PASS).
- **Menus follow the layout too (D627):** Sort games, a game's options, collections, stick lights and the other menu windows take the layout's window, as Settings and Achievements did.
- **Achievements on pale windows (D628):** the rarity words, the meter's outline and its empty cells can be seen. Dark windows are unchanged.
- **Lower screen:** on a lit row every word takes one ink that reads (D629; the test found the same white on orange in most layouts, not only Pocket Quest); "Player" / "Music" without a song open the music library (D630); a missing cover's name is dark on a pale tile on the pale layouts (D631); Live tiles' orange is deeper, for the lighter tiles on it too (D626).
- **Not changed:** the home draws at rest (step 7 of HW-61; with the old dashboard too, D18).
- **Files:** `ui/DialogChrome.kt`, `ui/AchievementViews.kt`, `ui/GameWindow.kt` (lowerLookFor, lowerKeyInk, litInk), `ui/LowerCompanions.kt`, `2`, `3`, `ui/LowerHalf.kt`, `ui/LauncherScreen.kt`; tests `ThorFixes843RoboTest` (new), `LowerFixes842RoboTest` (Live tiles' limit raised). Nothing to copy (edited in `app/`).
- **Checked - CLOUD RENDER / simulator only:** colours measured in every layout, pictures of the menus, achievements and missing covers looked at; the companion, window, half, second-pad and achievement tests; strict static checks.
- **Build:** qa-843-2f0baf8 (tools/qa/builds.json); full check on GitHub green.
- **NOT TESTED:** everything of this on hardware (HW-61 step 12); D630 has no automatic test.

# Update 842 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released) - review of the dual-screen work (838 - 840): eight defects found and fixed, D619 - D626
- **What was read:** the three companion files, LowerHalf, WindowLook, the seed in GameWindow, the settings, the modes / picks / parts in Features, SecondPad, the three test classes. The structure holds: nothing saved is migrated, a pick that doesn't exist falls back, the two-screen layouts are untouched, no control is out of the controller's reach by design.
- **Fixed:** D619 a held direction asked the servers about every game passed (now: the one you rest on, 0.3 s) - D620 the next story opened half-way down - D621 "null pts" on Steam achievements - D622 "Every achievement here is earned" for 3 of 40 while the list was still coming - D623 the size of a folder or a cue sheet shown as the game's - D624 "Not signed in" with Steam connected - D625 reading a time quest started the game - D626 Live tiles' lower screen: white on orange, now as deep as the layout's own tiles. Also: the three part switches are found by Settings search; the trophy shelf counts the category once, not at every redraw.
- **Files:** `ui/LowerHalf.kt` (LowerNeeds, lowerNoAchievements), `ui/LowerCompanions.kt`, `2`, `3`, `ui/GameWindow.kt` (lowerLookFor), `ui/SettingsIndex.kt`; tests `LowerFixes842RoboTest`, `LowerFixes842Test` (new), `Companion838RoboTest` (one line: Seasoned opens the details). Nothing to copy (edited in `app/`).
- **Checked - CLOUD RENDER / simulator only:** the five behaviour tests fail on 840's code and pass now; the companion, window, half, settings, second-pad and category tests; strict static checks. All 211 lower-screen and 52 window pictures made again and looked at.
- **After 841 was merged in:** the windows of the layouts that wear the theme (Voltcap row, Grid, TV room, Tile home, Console hub) read in every theme there is (`LowerFixes842RoboTest.theWindowsOfTheThemesOwnLayoutsReadInEveryTheme`) - 841 had only the test theme.
- **Not a defect, said for the record:** with "Windows follow the home layout" on (the default since 841), the older 17 layouts keep their earlier window families, so Rental shop, Record crate, Cardboard box, Storage boxes and Case stacks still open plain dark windows, not yellow / cream ones. A companion's list shows the rows that fit (no scrolling): the rest is in its window.
- **Numbers:** this branch left `main` at v0.7.2. The other line (`claude/volt-iq-museum`, updates to 917, defects to D963) uses the same update and defect numbers for OTHER things; joining the two needs its own work and the owner's yes.
- **Build:** qa-842-b28664d (tools/qa/builds.json); full check of b28664da on GitHub green.
- **NOT TESTED:** everything on hardware (HW-61, steps 1 to 11).

# Update 841 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released - for the owner's review) - "Windows follow the home layout" is ON by default (owner: "if we made it we should make it default")
- **The default:** `Features.windowsFollowLayout` (`windows_follow_layout`) is now `true`. Who never touched the switch gets layout-matching Settings, dialogs and Save vault frames; a choice you saved (on or off) is kept - nothing is migrated or rewritten. Off: the plain window everywhere, as before 839.
- **So that no theme loses its look by this:** a layout WITHOUT a paper of its own wears the theme (Voltcap row, Grid, TV room, Console hub, Tile home...). Its windows now stand on the THEME's own grounds - background, surface, raised panels (`layoutWindowSeedOf(..., theme)`, `LayoutWindowSeed.bg / raised`) - where they suit the look's ink; the layout gives the frame colour and the corner. Before (839, switch off by default) such a layout's window stood on a plain dark ground whatever the theme was. A layout with its own paper (Card binder, Pocket camera, Bubble home, Terminal...) keeps its own, as in 839.
- **Nothing to copy (edited in `app/`).** Files: `data/Features.kt` (the default), `ui/GameWindow.kt` (seed), `ui/WindowLook.kt` (tokens), `ui/VoltSettings.kt` (wording), tests `WindowFamilies838RoboTest.kt`, `Batch494Test.kt` (the default's pin).
- **Checked - SIMULATOR ONLY (cloud, Robolectric), with the new default in force:** 157 test classes / 1903 tests, 0 failed (every `*Settings*`, `*Win*`, `*Ach*`, `*Dialog*`, `*Save*`, `*Vault*`, `*Volt*`, `*Theme*`, `*Contrast*`, `*Confirm*`, `*Popup*`, `*Batch49*`, `*Fixes8*`, `Polish775`, `Rest835`, `WindowFamilies838RoboTest`); static checks strict PASS.
- **NOT tested:** nothing on hardware - HW-61 step 9 now matters for EVERY user (R26 popup gate on the Thor with the default on). Themes other than the test theme were not rendered per layout.

# Update 840 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released - for the owner's review) - seven more lower-screen companions, so fewer layouts share one (owner: "not just differently decorated versions of shared templates")
- **Why:** in 838 eight layouts shared the case, six the system menu, six the gallery, five the index. Now there are 23 companions for the 47 layouts and no companion is shared by more than four (`whatTheNewCompanionsWorkOut`).
- **New companions (`ui/LowerCompanions3.kt`, new; same rules as 838: real data, every control a key for touch + controller, nothing moves on a game / category change, no cut text):**
  SHEET "Fact sheet" (Coverflow details, Spotlight, Hero carousel) - released, genre, made by, published by, critics and Metacritic as meters, YOUR STORY (your play time against the main story's length, a meter that stops at full), achievements; `lowerSheet` (pure).
  CATALOGUE "Collections" (Storage boxes -> "Boxes", Console stack -> "Systems", Side menu -> "Menu", Library panel -> "Collections": `lowerShelfWord`) - your categories as a list (a tap opens one; the open one is marked), and what is in the open one: games, played, favorites, time (`lowerShelfCount`); Search, Sort.
  CHARTS "Top charts" (Rental shop: Top rentals / Just returned / Staff picks; Night menu: Most played / Played lately / Favorites) - three charts of the category, ranked, with a bar on Most played; a row takes you to that game (`lowerChart`).
  SLEEVE "Sleeve notes" (Record crate) - Side A: the notes on the sleeve (the description and credits, scrolls); Side B: the track list = the game's achievements numbered A1.. B1.. (`lowerTrackNo`), ticked when earned, with their points; a track opens the achievements.
  QUEUE "Up next" (Resume & discover, Hero tiles) - Continue (played, the latest first, with when) beside Not played yet (with the year where known); a row takes you there (`lowerQueue`).
  STATUS "System status" (Circuit board, Panel dashboard) - readouts: battery (meter, charging), storage (free of total, meter; read off the main thread once a minute), account, cloud saves, notifications, music, Settings - the ones that open something are keys (`lowerStorage`).
  TROPHIES "Trophy shelf" (Arctic hub) - the category's games that have achievements, the furthest first, with a bar; beside it the NEXT one to earn for this game (not earned, the one most players got: `lowerNextTrophy`) and All achievements (`lowerTrophies`).
- **Who has what now:** REMOTE TV room, Channel grid - CASE Game shelf, Case stacks, Case flow, Cardboard box - SHEET Coverflow details, Spotlight, Hero carousel - CATALOGUE Storage boxes, Console stack, Library panel, Side menu - CHARTS Rental shop, Night menu - SLEEVE Record crate - QUEUE Resume & discover, Hero tiles - STATUS Circuit board, Panel dashboard - TROPHIES Arctic hub - DRIVE Disc station - DECK Arcade cabinets - VAULT Memory card, File select - PAGES Game magazine - MEDIA Cinema - HISTORY Timeline - WIDGETS Live tiles, Tile home, Dashboard - QUESTS Pocket Quest - BINDER Card binder - CONSOLE Terminal, Green Core - SYSTEM Console hub, Blades, Cross menu, Icon bar - GALLERY Pocket camera, Artwork library, Airy home - INDEX Voltcap row, Grid - DICE Orbit deck, Cube menu, Bubble home.
- **Your settings:** nothing saved changes. Adaptive shows the layout's NEW companion on the 17 layouts above that got one; a Custom pick you made stays; all 23 are offered under Custom (Settings > Screens > "Second screen follows the layout").
- **Fix while reviewing:** the record crate's own Details key is called "Sleeve notes", so the two sides are keys "Side A" / "Side B" - no two keys on a screen share a name (asserted).
- **Nothing to copy (edited in `app/`).** Files: `ui/LowerCompanions3.kt` (new), `ui/LowerCompanions.kt` (the list, who has what, the dispatch), `ui/LowerCompanions2.kt` (`CMeter` shared), test `Companion838RoboTest.kt`.
- **Checked - SIMULATOR ONLY (cloud, Robolectric):** `Companion838RoboTest` 9 / 9 - every one of the 47 layouts whole on the Thor's lower screen and a low 16:9 one at x1.0 / x1.3, the least room (music + games strip + x1.3) for all 23, every key of the seven new ones, the pure functions; `LowerHalf836RoboTest`, `SecondPad*`, `TwinBack447Test`, `TileWalk329Test`, `SettingsTidy827*`, `CategoryStable394Test`, `Rest835*` pass; static checks strict PASS. Pictures: `VOLTCAP_COMPANION=1 [VOLTCAP_LOWER_GAME="Chrono Trigger"]` -> `app/build/companion838/` (CLOUD RENDER).
- **NOT tested / NOT done:** nothing on hardware (HW-61). 13 companions are still shared by two to four layouts - not every layout has one that is only its own.

# Update 839 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released - for the owner's review) - general windows follow EVERY layout (owner: "every existing window, popup, dialog ... must inherit the active layout's visual identity")
- **What was there (audit):** game windows follow all layouts (`lookFor`, 34 `WinPages*.kt`). GENERAL windows (Settings, the shared `ShelfDialog`s, the Save vault) followed only 17 layouts in 6 families (493 / 497: Channel, Cross, Arctic, Cinema, Desk, Shelf) - the other 35 kept the plain window - and only with Settings > Theme > Interface style > "Windows follow the home layout" on.
- **New: `WindowLook.Style.LAYOUT`** - every layout without a family of its own gets one MADE FROM ITS OWN GAME WINDOW: `layoutWindowSeed(layout)` (GameWindow.kt, beside `lookFor`) hands over the look's paper, inks, accent, frame colour, corner and typewriter face; `layoutWindowTokens(seed)` (WindowLook.kt) builds the whole family through the existing `windowTokens` maths (writing >= 7:1 on the ground, >= 4.5:1 on raised panels, muted >= 4.5:1, accent >= 3:1, words on the accent >= 4.5:1 - by construction), `WindowColors` then gives Material's tones as for the other families. So a window on Bubble home / Icon bar / Pocket classic is pale, Card binder's is cream paper, Pocket camera's green-grey, Terminal's black with green writing in the typewriter face and a square green frame, Arcade's square with its pink frame, Blades' green.
  Corner: the layout's own (`WindowLook.layoutCorner()`), kept between 2 dp and the plain window's (26 / 18 dp compact); pixel UI's square corners still win. Frame: the layout's frame colour, 1.5 dp. Faint lines (`winTint`, the Volt hairline) take the family's writing colour so they show on pale grounds.
  Layout Studio (CUSTOM) keeps the plain window (it has no look to hand on). The 17 layouts with a family keep theirs, unchanged.
- **The switch stays as you left it** (`windows_follow_layout`, off unless you turned it on): turning it on by default would change everyone's windows silently - the owner's call. Its description now says what it does. With it off nothing changes anywhere (`theSeedAndTheSwitch`).
- **Not changed:** game windows, the music players (standing rule: never redesigned), the Save vault's own scene (frame and colours follow, as before), window sizes and positions.
- **Nothing to copy (edited in `app/`).** Files: `ui/WindowLook.kt`, `ui/GameWindow.kt` (seed only), `ui/VoltUi.kt`, `ui/VoltSettings.kt` (wording), `ui/SettingsDialog.kt`, `ui/DialogChrome.kt`, `ui/SaveExplorer.kt` (corner), tests `WindowFamilies838RoboTest.kt` (new), `Batch494Test.kt`, `Batch496Test.kt` (pins updated).
- **Checked - SIMULATOR ONLY (cloud, Robolectric):** `WindowFamilies838RoboTest` (every layout has a look; all 35 made families meet the contrast floors; the seed, the corner, the face; off = nothing), `Batch494-498Test`, `SettingsSheet827RoboTest`, `Achievements831RoboTest` pass. Sample window per layout: `VOLTCAP_WINDOWS=1` -> `app/build/windows838/` (CLOUD RENDER).
- **NOT tested / NOT done:** nothing on hardware (HW-61 step 9; R26 popup gate with the switch on is a hardware check). Composition and motion of general windows do not change per layout - colours, frame, corner and face do.

# Update 838 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`; NOT merged, NOT released - for the owner's review) - one launcher on two screens: a COMPANION for every layout's lower screen, and three second-screen modes (owner: "One launcher, two screens - not two launchers ... meaningful lower-screen experiences for ALL existing layouts ... real data and functional controls ... Adaptive / Universal dashboard / Custom"); stage 1 of the "Unified dual-screen experience"; for the version after v0.7.2
- **What 836-837 left (audit):** every layout had a lower half in its own look (836) with a scene (837), but all 47 said the same four things - the picture, the facts, Play / Details / Achievements, the games beside it - which the upper screen shows already. The lower screen had 8 of the app's actions wired (`lowerCtx`), no music, saves, search, sort, manual or settings. There was one on / off switch. Built ON that work: the looks (`LowerLook`), keys, text, rows and scenes are reused; nothing of 836-837 was removed (it is the pick "Scene and facts").
- **Companions (`ui/LowerCompanions.kt`, `ui/LowerCompanions2.kt`, new):** what a layout's lower screen is FOR - sixteen of them (`LowerCompanion`), each layout has one (`HomeLayout.companion`), drawn in the layout's own look, so any of them can stand in any layout:
  REMOTE (TV room, Channel grid) - a remote: channel up / down (categories), previous / next game, OK = play, star, search, sort, notifications, quick settings, Settings; beside it the CHANNEL LIST (your categories: a tap tunes straight to one).
  CASE (Game shelf, Case stacks, Case flow, Coverflow details, Cardboard box, Storage boxes, Rental shop, Record crate) - the case in your hand: Front (the 837 scene + facts), Back (the back cover: the scraped description and credits - genre, developer, publisher, year, main-story time, critics), Manual (its first page when the manual is on the device, and "Open manual").
  DRIVE (Disc station, Console stack) - the game as media: its file, its size, system, played; Options (the game's own settings), Saves (its save sync).
  DECK (Arcade cabinets) - HIGH SCORES = the real play times of the category, most first (a row takes you to that game), stick keys, the coin key.
  VAULT (Memory card, File select, Resume & discover) - this game's real saves from the Save vault's own list (name, size, when), where they stand with the cloud; Sync saves, Save vault, Cloud.
  PAGES (Game magazine) - three pages you turn: Cover story (the description), Review (critics, Metacritic, time to beat, your time, achievements), Contents (the category's games, numbered; a tap goes there).
  MEDIA (Cinema) - the song that is playing: art, title, artist, how far it is, previous / pause / next, the player; "Nothing is playing" when nothing is.
  HISTORY (Timeline) - what you played and when, newest first, on a line (a row takes you there); games played here, time together, most played; Statistics.
  WIDGETS (Live tiles, Tile home, Dashboard) - eight live tiles: clock + date, battery, Continue (starts the game you played last), music (play / pause), achievements, notifications, cloud saves, search.
  QUESTS (Pocket Quest) - a quest log from real data: the achievements still to earn (the ones most players get first), and three made of your play time; done ones last. (Expeditions / Volt IQ / Museum do not exist in the app - nothing was invented for them.)
  BINDER (Card binder) - the game's card and its achievements as cards in pockets (badge when collected, face down when not).
  CONSOLE (Terminal, Circuit board, Green Core) - commands: run, info, achievements, saves, options, find, sort, favorite.
  SYSTEM (Console hub, Panel dashboard, Blades, Cross menu, Side menu, Icon bar) - Profile, Notifications, Search, Sort, Statistics, All achievements, Cloud saves, Settings.
  GALLERY (Pocket camera, Artwork library, Spotlight, Hero carousel, Hero tiles, Airy home) - the game's pictures one by one (cover, wide art, backdrop, logo).
  INDEX (Voltcap row, Grid, Night menu, Arctic hub, Library panel) - A to Z: jump straight to a letter (letters without games are not keys).
  DICE (Orbit deck, Cube menu, Bubble home) - Voltcap picks: Surprise me, Never played, A favorite, Longest ago (a rule with nothing to offer has no key).
  Every companion keeps the top line (category keys, name, place, Dashboard), the game's name, Play and the star.
- **Three modes (Settings > Screens > While you're in Voltcap > "Second screen follows the layout"):** Adaptive companion (each layout's own) / Universal dashboard (the same pages whatever the layout) / Custom companion (your pick for the layout that is on: its own, "Scene and facts" = the 837 half, Dashboard, or any other companion). **Nothing is migrated or reset:** 836's switch `second_own_half` still says "dashboard or not" (off = Universal dashboard); the new `second_mode` only tells Adaptive from Custom; picks are `second_per_layout`. All in `voltcap_features` (GLOBAL: backed up with the rest).
- **"On the lower screen" (same page):** Clock and battery in its top line (on), Music strip under any companion while something plays (on), Games beside it (off by default - the upper screen has them). `second_parts` remembers only a changed default.
- **Wiring (`ui/LauncherScreen.kt` `lowerCtx`):** the lower screen now does everything the main screen's buttons do: music keys, options, save sync, profile, Settings, notifications, cloud, quick settings, statistics, achievements, sort, search, and three new `StyleActions` (`manual`, `music`, `vault`).
- **Kept:** the five two-screen layouts and Layout Studio (their own lower screens, never touched: `lowerPickFor` reads them as before 836), the per-game / per-console second-screen page, the dashboard and its key, single-screen use (nothing here runs without a second screen). Music players are NOT redesigned (rule: "never replace or redesign a player") - the lower screen only got keys for what plays.
- **Rules held:** rule 11 (one-line text steps down then slides; long text scrolls - drag, or up / down on the controller while it is lit; lists make only the rows that fit whole), rule 14 (no entrance, fade or slide in either file; content swaps in place), no clock of our own (the system's minute tick), touch (tapOnly) and controller (padTarget / SecondPad) on every key, keys >= 44 dp, rows 38 dp.
- **Found and fixed on the way:** rows that had no room were only left unplaced, so they still existed for a screen reader and the test (0 x 0 keys) -> `CList` makes only the rows that fit; the manual's page could show the game before's for a frame (static check STALE-PRODUCE) -> tagged with its game.
- **Files:** new `ui/LowerCompanions.kt`, `ui/LowerCompanions2.kt`, test `Companion838RoboTest.kt`; changed `ui/LowerHalf.kt` (pieces opened for reuse, companion branch, status in the top line), `ui/StyleHomes.kt` (3 actions), `ui/LauncherScreen.kt` (`lowerCtx`), `data/Features.kt` (mode, picks, parts), `ui/ScreenLayoutsUi.kt` + `ui/SettingsIndex.kt` (Settings), `LowerHalf836RoboTest.kt` (runs the 837 half as the pick "Scene and facts"). **Nothing to copy (edited in `app/`).**
- **Checked (SIMULATOR ONLY - Robolectric in the cloud, no device):** `Companion838RoboTest` 8 / 8 - every companion on all 47 layouts at the Thor's lower screen (553 x 482 dp) and a low 16:9 one, at x1.0 and the largest text: name there, every key whole, >= 24 dp, none overlapping, Play / category / Dashboard keys there; again with every part on and music playing (least room); the keys of all sixteen do what they say (real actions logged); modes and picks resolve as documented; your pick stands in another layout; no animation / ellipsis in the sources. `LowerHalf836RoboTest` 6 / 6, `TileWalk329Test`, `TwinBack447Test` pass. Static checks strict PASS. Pictures: 188 companion renders + upper / lower pairs for all 47 (CLOUD RENDER composites - the upper is the layout's own gallery render).
- **NOT done yet (next stages, honest list):** (a) section 3 of the request - windows / popups following the layout: the game windows already do for all 53 layouts (`lookFor`), general windows only for 17 layouts and only when "Windows follow the home layout" is on (update 493 / 497); extending that to every layout and reviewing each window is not started; (b) several layouts still SHARE a companion kind (8 share the case, 6 the system menu, 6 the gallery, 5 the index) - own variants per layout are next; (c) paired previews of secondary windows (music player, achievements, details, Save vault) per layout; (d) performance / battery measurements and everything on hardware - **NOT TESTED on any device or real second screen** (HW-61).

# Update 837 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`) - a scene of its own for each layout's second-screen half (owner: "make the layout-specific scenes too, like the tv room console ... polish whatever needs it ... but keep it all in the same style"); for the version after v0.7.2
- **What 836 left:** the halves were one design in four arrangements and each layout's colours. Now all 47 are DRESSED as their layout (`ui/LowerScenes.kt`, new; 34 in the first pass, the rest in the third): a STAGE for the picture (`lowerStage`: where it stands and what stands round it)
  and, for 20, a still BACKDROP for the whole half (`lowerBackdrop`). The arrangement, keys, text, look and behaviour are 836's - nothing moved, no key added or removed.
- **The stages:** TV room - the wooden set on its legs on the sideboard, the game on its screen (scanlines, glass), dials and speaker, the console on the shelf under it with its lead and its light. Game shelf - the case in the shelf's bay (board above, board under), dark red-brown spines beside it. Case stacks - the row of dark cases falling away
  to both sides, the dock. Case flow / Coverflow details - the floor it is mirrored in / its strip of wood. Cardboard box - the case standing in the open carton (far wall and flaps behind, near wall and tape in front). Storage boxes - the pale-blue
  pocket with its dark rim. Rental shop - the shop's purple wall and shelf, the neon over it and under the shelf's lip, a NEW! flag. Disc station - the game as the disc in the player (rim, hub, three lights). Console stack - the game standing in the console's slot. Record crate - the
  sleeve with the record half out, in the crate's slats. Card binder - the card (rim, name bar, window, pips). Arcade cabinets - marquee, the game on the screen, stick and three buttons, coin door. Cube menu - the cover as the near face of the glass cube (its top and side behind it, the light under it).
  Console hub - a lit plinth. Orbit deck - the disc among its orbits and stars. Bubble home - the game in its glossy bubble (it moved from "wide picture" to "something you hold": a bubble is one). Cinema - a frame of film. Game magazine - the
  FEATURE flag and rule. Timeline - the line and this game's mark. Spotlight - the lamp's beam (the top corners outside it dimmed, softly; the name's corner untouched). Dashboard - the panel's corner marks. Artwork library - a gilt frame. Airy home - the white card. Panel dashboard - the game's panel with its lit edge, the next panels smaller and smaller behind it.
  Resume & discover - a RESUME flag. Terminal - the "[ PREVIEW ]" window. Memory card - the block in the card's light. File select - the file's slab. Circuit board - the game as the chip, with legs and traces. Pocket camera - the viewfinder's
  corners. Pocket Quest - its white selection corners. Green Core - the wire globe. Library panel - the panel's card.
- **The backdrops (faint - every word reads as before):** TV room's lamp, the shelf's uprights, the arcade carpet's confetti, scanlines (Terminal, Pocket camera, Channel grid), the board's grid and pads, File select's diamonds, stars (Orbit),
  sparks (Cube), bubbles (Bubble / Airy home), the Blades' edges, the Night menu's moon and slant, the Cross menu's ribbon, Arctic's streaks, Green Core's rings, Storage's dotted lining, Panels' light, Memory card's glow.
- **Third pass (same day, owner: "make scenes for the others"): the last 13 are dressed too - every one of the 47 halves now.** Voltcap row - the card you're on, its lit rim and glow. Tile home - the rimmed tile between the edges of the
  tiles beside it. Hero carousel - the carousel's dots on the picture. Hero tiles - the hero's card on the edges of the tiles under it. Live tiles - the big tile and two small flat ones beside it. Side menu - the side panel, its edge lit.
  Cross menu - the game where the row and the column cross, the row's other entries beside it. Night menu - the cover on its leaning white card, the pointer to the list. Blades - the glossy blade, the next blades' edges. Arctic hub - a sheet of
  frosted glass. The three walls of covers have no single picture to stage, so the WALL is dressed (`lowerWallDress`, behind the covers, from `lowerWallCells`): Grid - the grid's marks where covers meet and along its top and bottom;
  Channel grid - each game on its white channel tile; Icon bar - the bar each row sits on.
- **Same style, by construction:** every stage is drawn in the half's own look (`LowerLook.ink / accent`) or the layout's fixed wood / card / metal, with no clock and no animation (rule 14: nothing to replay; and nothing to keep the screen awake).
  A picture on a stage keeps its own frame out (the scene is the frame). A game without a picture on a disc's stage shows its name plate as before (a name can't be read on a disc).
- **R25:** the scenes are set dressing - generic shapes drawn for Voltcap, no console's, maker's or game's shape, mark or label, and NOT a media model: no cartridge / card / disc / box / case model, real scan or art pick is touched; the cover
  on a stage is the same picture the strip shows. Four printed words (FEATURE, RESUME, NEW!, [ PREVIEW ]) are decoration, marked `QaClip.Decor`.
- **Polish:** the header says where you are in the category ("5 / 12", `lowerPlace`), as most of the layouts' own screens do.
- **Second pass (same day, owner: "see if any need improvement and continue"):** all 36 dressed halves looked at at full size against the layouts' own screens. Redrawn: TV room (the set was small with the console adrift under it - now one piece of
  furniture), Game shelf and Rental shop (empty room over the cover - now the bay / the shop's wall), Case stacks (the spines were the shelf's coloured ones; the layout's are near black with the name down them), Cube menu (a faint wire frame taller
  than the cover - now a cube), Panel dashboard (the fanned panels read as scroll bars), Spotlight (the light did not show). Then every half drawn again with a tall cover, a wide cover and a game with no picture
  (`VOLTCAP_LOWER_GAME`, new in the test's pictures): nothing to fix - a cover of any shape stands in its scene; a game without a picture shows its name plate in the scene (on the TV's and the cabinet's screen, on the cube's face,
  as the sleeve in the crate), and on the three disc scenes the plain plate as before.
- **Nothing to copy** (edited in `app/`). Files: `ui/LowerScenes.kt` (new), `ui/LowerHalf.kt` (`LowerStaged`, the backdrop, `lowerPlace`, Bubble home's arrangement); test `LowerHalf836RoboTest.kt`; docs: this entry, CURRENT_TASK.md,
  docs/claude/DEV_HANDOVER.md, docs/claude/HARDWARE_QA_QUEUE.md (HW-60 step 9).
- **Checked:** compiled in the cloud (debug, no Discord bridge). `LowerHalf836RoboTest` 6/6 - the 836 geometry again with the scenes on (47 layouts x two screens x x1.0 / x1.3 = 188 renders: every key whole, >= 24 dp, none overlapping), the keys,
  and new: every stage keeps its picture inside its box and >= 40 dp in six box shapes at 1 and 2.75 px to the dp, a disc is round, the noise is steady, no animation or clock in LowerScenes.kt. All 188 pictures redrawn; the Thor sheets and a
  low-screen x1.3 sheet looked at (CLOUD RENDER). Around it: 25 classes / 121 tests (SecondPad, Twin, Pocket, R1 tiles, category-stable 394, Steady 830, NoBlankNoBlur 829, Movement 826, small tap targets), 0 failed. Static checks strict PASS (no new finding).
- **Not tested:** on a second screen (none in the cloud) - HW-60 still blocks 836 and 837. Whether the faint backdrops are faint ENOUGH on a real panel, and how the scenes read at arm's length, can only be judged there (HW-60 step 9).
  A tall, a wide and a missing cover were drawn on every stage in the cloud (752 renders in all) - on the handheld they are step 9's last line.

# Update 836 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`) - every layout's own second-screen half (owner: "The 2nd screen on devices like the AYN Thor already has fitting styles with some layouts - which can we expand on?" - "Do many more than just those"); for the version after v0.7.2
- **Before:** five layouts were built for two screens (Twin desk / icons / showcase, Pocket classic / ribbon: `TwinScreens.kt`). The other 48 showed the same dashboard on the second screen (`SecondScreenHome`), whatever they looked like.
- **Now:** 47 of them draw their own lower half there (`ui/LowerHalf.kt`; Layout Studio is left alone - it is the owner's to build): the game you're on - its picture, name, console, time played, when, achievements with a bar -
  Play / Details / Achievements / Favorite, the games beside it, and the category (◀ ▶ as L2 / R2). Each in the SAME hand as the game window that layout opens: its panel, frame, inks, key shapes, type and words
  ("Press start", "Power on", "Rent & play", "Sleeve notes", "Run" ...), read from the window's own look (`lookFor` through the new `lowerLookFor` / `LowerLook` in `GameWindow.kt`) - one source, nothing copied.
- **Four arrangements (`HomeLayout.lowerKind`):** SPLIT - a case in your hand: cover upright, facts and keys beside it, the games beside it as a strip (TV room, Game shelf, Case stacks, Case flow, Cardboard box, Storage boxes,
  Rental shop, Disc station, Console stack, Record crate, Card binder, Coverflow details, Arcade cabinets, Cube menu, Console hub, Orbit deck). BANNER - the wide picture with the name on it, keys under it (Voltcap row, Tile home,
  Hero carousel, Hero tiles, Spotlight, Cinema, Dashboard, Live tiles, Resume, Game magazine, Art library, Airy home, Bubble home, Timeline, Panel dashboard). LIST - the games as a list of names in the layout's type, picture and
  keys beside it (Side menu, Cross menu, Terminal, File select, Memory card, Library panel, Night menu, Blades, Green Core, Pocket Quest, Pocket camera, Arctic hub, Circuit board). GRID - a wall of covers, the biggest that show
  the whole category on one page (Grid, Channel grid, Icon bar).
- **Touch and controller:** every key and game is a tap (a tap on the game you're on opens its window); a drag steps through the games (sideways on a strip, up / down on a list, a page on the wall). The controller comes down with ▼
  past the main screen's last row as before (`SecondPad`: every key is a `padTarget`), B goes back up. Nothing scrolls: the games shown are a window round the one you're on, as many as fit whole (`lowerWindowStart`, `lowerFit`,
  `lowerWall`); facts that have no room are left out whole (`LowerWholeRows`). All text through `FitText` (whole, then slides - rule 11). No entrance, fade or slide anywhere in the file (rule 14: a category change swaps the games in place).
- **The dashboard stays one key away:** the half's Dashboard key (Layout options > "Open normal second screen", as on the Twin layouts) opens the pages and the dock; the arrow in the dashboard's header comes back (`TwinBackButton`,
  the same as the Twin layouts'). A game or console whose profile sets its own second-screen page keeps that page. The game window open on the main screen: the half dims and a tap closes the window (as update 507 does for Twin).
  The R1 Magnifier tile is greyed with the reason while a half is up, as on the Twin layouts.
- **Setting:** Settings > Screens > "Second screen matches the layout" (`Features.secondOwnHalf`, key `second_own_half` in `voltcap_features` - backed up with the other switches, no scope entry needed). ON by default: the owner
  asked for the halves. Off = exactly as before 836. No existing setting changed, renamed or moved.
- **What stays approximate:** the ten layouts without a window look of their own (Voltcap row, Tile home, Orbit deck, Airy home, Night menu, Cinema, Arctic hub, Coverflow details, Art library - and Layout Studio, which has no half) use the theme's colours,
  as their game windows' shared base does. The halves are one design in four arrangements and 43 looks, not 47 separately drawn scenes; a layout-specific scene (the TV room's console on the lower screen, the crate's sleeve) is the next step where the owner wants one.
- **835's achievement descriptions, put right (D618, found by GitHub's check on `ebc3242b`):** two lines (D614) made a closed row about 18 dp taller at the largest text; on the smallest handheld (640 x 427 dp, x1.3) the list in ten game windows
  (Side menu, Timeline, Memory card, Cardboard box, Airy home, Cube menu, Live tiles, Disc station, Layout Studio, Pocket classic) is lower than that row, so the first achievement opened cut - the 529r P0. The second line is now given only
  where the list has the room for a two-line row whole (`NativeRows` records its room before its rows are built; `winAchRestLines()` / `winAchRestLinesFor` in `FitText.kt`, used by all 34 pages); a lower list keeps one line that slides when lit,
  as before 835. `AchFirstRowRoboTest` 313 / 0 failed, `AchFirstRowRpc682rRoboTest`, lazy rows, list head, NativePages, WinFocus, NoStrayPlay: 36 classes / 1485 tests, 0 failed. Lesson kept in the hand-over: after touching the game windows' pages, run `*AchFirstRow*` before pushing.
- **Nothing to copy** (edited in `app/`). Files: `ui/NativePageKit.kt`, `ui/FitText.kt`, the 34 `ui/WinPages*.kt` (D618); `ui/LowerHalf.kt` (new), `ui/GameWindow.kt` (`LowerLook`, `lowerLookFor`), `ui/LauncherScreen.kt` (`lowerCtx`, `lowerPageOverridden`, the second screen's branch, the way back),
  `data/Features.kt` (`secondOwnHalf`), `ui/ScreenLayoutsUi.kt` (the switch), `ui/SettingsIndex.kt`, `ui/R1TileRules.kt`; tests `LowerHalf836RoboTest.kt` (new), `TwinBack447Test.kt`, `TileWalk329Test.kt` (the new rule), `Rest835RoboTest.kt` (D618); docs: this entry, tools/qa/defects.json (D618),
  CURRENT_TASK.md, docs/claude/DEV_HANDOVER.md, docs/claude/HARDWARE_QA_QUEUE.md (HW-60), README.md.
- **Checked:** compiled in the cloud (debug, no Discord bridge). `LowerHalf836RoboTest` 5/5: which layouts have a half; the window of games / the wall / the key widths (pure); all 47 halves x the Thor's lower screen
  (553 x 482 dp) and a low 16:9 one (640 x 360 dp) x text x1.0 and x1.3 = 188 renders - the game's name there, every key whole on the screen, >= 24 dp, none overlapping, the category, Achievements and Dashboard keys present; the keys do what
  they say (category, achievements, favorite, select, open, play, `SecondPad.enter()`, Dashboard); no animation in the file and the second screen's branch order (source). The 188 pictures looked at as sheets (CLOUD RENDER);
  fixed from them: the two category arrows side by side and a worded Dashboard key, no empty framed slot round an upright cover, the Cross menu's lit name and key on a plate (they had no fill), all four facts and the bar in the lists,
  Play on its own line on a low screen at x1.3 ("Catalogue card" was squeezed), bigger covers on the wall. Live tiles' Play key: near-black words on its white key (the accent's words were hard to read). Around it: 60 classes / 826 tests (R1 tiles, Settings index / sheet / focus, Twin and Pocket, SecondPad, category-stable 394, Steady 830,
  game-window pages, backup scopes), 0 failed after two older tests were brought in line with the new behaviour (`TwinBack447Test` the way back's condition, `TileWalk329Test` the Magnifier's rule - it now also checks the switch off). Static checks strict PASS; QA self-tests OK (336).
- **Not tested:** anything on a second screen - the cloud has none. The pictures are the half drawn alone at the Thor's lower screen size (CLOUD RENDER); whether it comes up on the real lower screen, the controller's ▼ / B, touch and drag,
  the dim under an open window, the way to the dashboard and back are HW-60. Until HW-60 passes this is not release-ready.

# Update 835 (31 Dec 2026, cloud session, `claude/sleepy-darwin-fo12qy`) - whole-UI review (owner: "go through the whole app's UI ... see what needs fixing and can be polished"): empty tiles for pictures that can't be loaded, the Side menu's small print, Settings wording (D607-D617); for the version after v0.7.2
- **Looked at (CLOUD RENDER, 640 x 427 dp, x1.0 and x1.3):** every Settings page (61), all 53 home layouts (crowded library, with and without pictures), every layout's game window (Info, Details, Achievements,
  Options: 530 pictures), the R1 panel (both pages). Themes: the readability tests for every theme (the moving scenes don't draw in the cloud).
- **A picture that can't be loaded (D607):** a game whose cover link fails (file gone, card out, no network) was an EMPTY tile with no name in the layouts that draw their own cards - Voltcap row, Grid, Airy, Bubbles,
  Blades, Card binder, File select, Orbit deck, Memory card, Pocket ribbon, Pocket camera, Rental shop, the TV room's tiles and plain covers - while the others showed the console's picture and the name (810). Now the same everywhere:
  the shared picture slot (`SlotImage`), `HeldImage` and the 3D pieces' loader remember a failed link (`StyleArtFailed`); `StyleCtx.cover / wide / backdrop`, the row's card, Grid and the TV room count it as none
  (`String?.loadable()`; the shared case art `ShelfGameArt` too: TV room, Pocket classic), so each place shows what it shows for a game without that picture. Asked again after 5 minutes, as before. No setting, no stored art choice touched.
- **Side menu (D608):** the console and the time played under the capsule had one line that shrank to 6 sp. A line each, 8.5 sp down to 7 sp at the least, in the same 160 dp the capsule kept free.
- **Settings wording (D609), words only:** slider values read "42 %" like every other value (were "42%"); "Settings › Updates & downloads" (was "Settings > Updates", twice); "Build 83" without "installed ?" when the
  system gives no install date; the note under Artwork names the button as it is called ("Fetch everything missing"); single space before "(needed)" / "(optional)" in Permissions.
- **Settings header at larger text (D612):** on a 640 dp wide screen at x1.3 the description under the page's name ended mid-sentence ("... size and text, effects and") on seven pages. It now steps down to fit
  (`FitText`, 12 sp to 9.5 sp, whole words) and the search field is 200 dp instead of 280 dp on a window narrower than 760 dp (`settingsSearchWidth`). The rest of the "42 %" wording: every slider in the layouts' own
  options, the R1 panel, the tuner and the sound-volume chips (SettingsHeader835Test keeps it that way).
- **Third pass - the owner, 31 Dec: "use favorite and fix the rest too" (D610, D611, D613-D617):**
  - **One spelling (D610):** every text the app shows writes "Favorite" / "Favorites" (54 lines in 28 files; words only - no stored name, key or category id). The other spelling still finds the settings in the search.
  - **A case without a cover (D611):** the game's name stands in the case's window - when no cover was found and when its link failed. It is the name plate Game shelf had (829), now drawn by `CoverCase` itself (`title`), so the TV room,
    Pocket classic, the row / Grid in a case look and Game shelf agree. Covers, scans, custom art: untouched. Shown to the owner as before / after (R25).
  - **Arctic hub (D613):** one clock - while "Clock on the rail" is on the status bar leaves its own out (`OwnClock.Mark`, Update 333's rule).
  - **Achievements in the game windows (D614):** a closed row's description takes two lines before it slides (`WIN_ACH_REST_LINES`) in the 34 windows that gave it one; a row that fits one line is as tall as before. The terminal keeps one line.
  - **Settings side menu (D615):** "Updates & downloads" on one line like the rest (`FitText`, 14 sp to 12 sp; wraps whole at larger text).
  - **Circuit board (D616):** the silkscreen labels (U1, U2 ...) are printed between the chip and the line, at the chip's outer corner, 10 dp on screen at every text size (`circuitLabelSp`) - beside the chip "U10" and, at larger text, every label stood half behind the next chip.
  - **Record crate's window (D617):** at larger text the track list showed one row and most of the next above PLAY - its row was measured without its padding. It ends on a whole row now.
- **Still open:** the sliding one-line labels (D444) wait for the triage in docs/claude/D444_TRIAGE_PROPOSAL.md.
- **Looked wrong in the cloud pictures but is the simulator, not graded:** empty case seats in the Console hub / Console stack windows and on Game shelf / Case stacks / Rental shop (3D pieces don't draw there) -> HW-59.
- **Files:** SlotImage, StyleArtRequests, StyleHomes, GameCard, GridHome, TvRoomHome, Carousel, Motion, RealMedia, StyleMemoryCard, StylePocketQuest, PocketRibbon, StyleSideMenu, SettingsSlider, SettingsDialog, UpdatesUi,
  NotificationsPanel, PermissionsSetup, data/ShelfNotificationListener, QuickSettings, TunerContent, LyricsStage, GreenCoreSettings, PocketQuestSettings and nine Style* files (the "%" only); tests FailedArt835RoboTest, SideFacts835Test, SettingsHeader835Test, Rest835RoboTest (new). Third pass: CoverCases, ShelfHome, StyleArctic, StyleCircuit, WinScenesMore, FitText, SettingsIndex, 34 WinPages* files (one number each) and the 28 files of the spelling. Nothing to copy (edited in `app/`).
- **Checked:** (CLOUD RENDER, tests) the app and its tests compile; FailedArt835RoboTest and SideFacts835Test pass and fail without the fix (the slot's fix switched off: 2 of 4 fail, as on 834); before / after pictures of the 15 touched layouts looked at (the two fixture games whose pictures are missing: console picture and name where the tile was empty; the Side menu's two lines). Regression: 31 test classes around the touched code and the ones that walk every layout (dead / no art 810 - 834, category change 394, steady 830 / 832, settings, R1 panel, text fields, theme contrast): 688 tests, 0 failed (149 skipped: picture tests that need their switch). Second pass (D612, the "%"): SettingsHeader835Test 3/3, Settings / R1 panel / whole-words tests 47/47, the five headers redrawn at x1.3 and looked at; the other x1.3 Settings pages looked at (Accounts, Emulators, Performance, Device, Controls, Themes, Screens, Overlay, Sync: whole). Static checks strict pass, QA self-tests pass (336). Third pass (D610, D611, D613 - D617): compiles; Rest835RoboTest 7/7; 60 test classes around the touched code (window pages, whole words, steady, dead / no art, category change 394, settings, Crate, Circuit, Arctic) and the picture tools: 925 tests, 0 failed (149 skipped); after moving Circuit's labels: Rest835RoboTest, the Circuit, steady 830 and category-change tests again, 0 failed. Before / after pictures looked at: TV room (the game's name in the two cases without a cover, x1.0 and x1.3), Arctic (one clock), Circuit (U1 - U12 all readable at x1.0 and x1.3), the 64 achievement pages that changed (two lines, nothing cut, the buttons where they were), Record crate's window at x1.3 (the second fact whole above Play), the Settings side menu at x1.0. Static checks strict pass, QA self-tests pass (336). Rest835RoboTest was not run against the old code. The whole suite runs on GitHub after the push. **Not tested:** anything on a handheld (HW-59, the popup geometry gate included); Settings at x1.3 after the first pass beyond the pages named; the moving theme scenes.

# Update 834 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the third Flip 2 check: v0.7.2's crash is gone; six small ones fixed (D601-D606); goes into v0.7.2
- **The check (HARDWARE, LEVEL 1, QA app qa-833-328546c, session on the owner's PC):** HW-57 PASS, 0 crashes, D597 - D600 fixed; docs/qa-evidence/hw-20261225-833/RESULTS.md.
- **Text fields (D601, D602):** opened by touch, the field's box is lit after B / the tick and the D-pad goes on from there; the cursor stands behind the words that are there.
- **Dashboard at larger text (D603):** "Library", "Network", "On this device" whole; the card's lines step down together.
- **No cover (D604):** the achievements badge no longer lies on the name: a thin bar along a cartridge's foot (Handheld ribbon, Pocket Quest), on the picture's side of a wide tile (Cross menu). The ribbon drops the console badge on a
  cartridge without a scan (the console stands under it). Tiles and cartridges with art as before.
- **Console names (D605):** a folder the scanner keeps under its own name ("wonderswancolor", "ngpc", "atari5200", "sg-1000") shows the console's name. For the words only: keys, categories, settings as before.
- **Cover details window (D606), large text on a small 4:3 screen:** beside a long game name its pages got 40 % of the screen and broke words ("Unbreaka / ble"): never under half now.
- **Files:** ConsoleNames, DialogChrome, NoArtCover, StyleHomes, StyleDashboard, PocketRibbon, WinScenesStyled; tests Flip834RoboTest (new), LongConsole822RoboTest, PageBars529Test, TwinTileNames418RoboTest. Nothing to copy (edited in `app/`).
- **Checked:** (CLOUD RENDER, tests) the new test fails on the old code for D602, D604 and D605 and passes now, every layout walked for the badge; D601 and D603 did not show in the old cloud render, only on the device.
  Static checks strict pass. QA self-tests pass. Full suite: 5,794 tests, 2 failed: one compares a source line that changed (updated), the other found D606 (a value left by the new test, but a real case); both and their neighbours green after the fix (30 tests); the whole suite again on GitHub. **Not tested:** the fixes on a handheld (HW-58).

# Update 833 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the second Flip 2 check (D597-D600): a crash in every text field; goes into v0.7.2 with 825 - 832 (owner, 25 Dec 2026: "Everything in v0.7.2")
- **The check (HARDWARE, LEVEL 1, QA app qa-832-292226b, session on the owner's PC):** Arctic, Artwork library and the clocks PASS; docs/qa-evidence/hw-20261225-832/RESULTS.md. **The v0.7.2 draft has the crash: don't publish it.**
- **Text fields (D597, release blocking):** touching any place to type closed the app - Settings search, RetroAchievements / Steam / ScreenScraper sign-in, names, searches. A field's label is blended from one theme style
  to another, and 819 had given one of them a line height in em (`BODY_LINE`). It now sits in the text style around the content (`PlainTextLines`, used by the theme, WindowColors and PopupType); plain texts look as before.
- **R1 panel (D598):** opened with R1 the first tile is lit at once and the D-pad moves (its window could be in touch mode, where no tile takes a focus). After touch the first D-pad press lights the first tile.
- **Settings opened with a search (D599):** the first result is lit; the side menu only where nothing is found.
- **Whole words (D600):** Artwork library's category name steps down in size instead of breaking inside a word; Dashboard's "PWR" at x1.3 too. A test walks every layout with the longest console names.
- **Files:** theme/Theme, WindowLook, PopupLab, NotificationsPanel, QuickSettings, R1Extras, SettingsDialog, StyleArtLibrary, StyleDashboard; tests TextField833RoboTest, WholeWords833RoboTest (new), R1Panel831RoboTest,
  SettingsExtras486RoboTest. Nothing to copy (edited in `app/`).
- **Checked:** the new tests fail on the old code with the handheld's own findings (the same crash message) and pass now. Static checks strict and the QA self-tests pass; full suite 5,790 tests: one failed (Batch493Test compares a theme line word for word; it asks for the new line now), rerun green. **Not tested:** the fixes on a handheld (HW-57).

# Update 832 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - what the Flip 2 check found (D593-D596); for the version after v0.7.2
- **The check (HARDWARE, LEVEL 1, QA app qa-831-319ffb7, session on the owner's PC):** 0 crashes, unlock animations and achievements PASS, four new bugs; docs/qa-evidence/hw-20261225-831/RESULTS.md.
- **R1 panel (D593):** L1 / R1 turn the page as soon as the panel is open (they did nothing until a D-pad press); the first tile has the focus then, so the first D-pad press moves too. After touch nothing is
  lit, the buttons work all the same. The R1 that opened the panel, still held, doesn't turn its page.
- **Arctic (D594):** the rows no longer move down and up when a game's facts take two lines on a 16:9 screen. The story no longer runs over the console's picture of a game without a cover.
- **Artwork library (D595):** a game without a cover: its name is no longer written over a bright picture of the console; the console stands large and faint behind the panel.
- **Clocks (D596):** Arctic, Circuit, the console homes, Case stacks, Trophies, the screensavers and the R1 panel change with the status bar's minute (they looked every 10 - 20 s): `rememberMinuteNow()`.
- **Settings search:** with words in the search field the D-pad goes to the results (it went to the side menu). **Achievements list:** the game's name as everywhere else, without "(USA)".
- **Not changed (needs the owner's OK, R25):** a game without a cover on Case flow / Case stacks is a plain coloured case with its name.
- **Files:** NotificationsPanel, QuickSettings, StyleArctic, StyleArtLibrary, NoArtCover, AppIcons, SmartArt, HeroCarousel, HomeChrome, StyleCircuit, StyleConsoleHomes, StacksArch, CrossTrophies, ScreenSaver,
  SettingsDialog, AchievementListDialog; tests Artless832RoboTest (new), SteadyWide832RoboTest, R1Panel831RoboTest, SettingsExtras486RoboTest. Nothing to copy (edited in `app/`).
- **Checked:** (CLOUD RENDER, tests) the new tests and their neighbours pass; every layout walked at the Flip 2's size (853 x 480 dp, seven consoles): no button, fact or heading moves with the
  game; pictures of Artwork library and Arctic without covers looked at; static checks strict. Full suite: 5775 tests, 0 failed. **Not tested:** the fixes on a handheld (HW-56).

# Update 831 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - achievements, Steam achievements, unlock animations, R1 tiles (D584-D592); for the version after v0.7.2
- **Owner:** "Check the R1 tiles, that the new settings alignment works well, Steam achievements as well, how the achievements look, and we said to improve those animations."
- **Steam games use the same achievements page as every other game** (four views, filters, sorting, progress; `SteamAchievementsDialog` -> `AchievementListDialog`) and have it inside every
  layout's own window, on Y, Trophies and Hero too (`Game.hasAchievements`). `SteamAchievements.asDetails`: Steam's list as `RaAchievementDetail` with IDs below zero, no points (rows say how
  many players have it; tiers by rarity), no comments. Saved like the others; another account or AppID drops the old list. **Bug (D584):** when Steam didn't answer, everything
  showed as locked without a word: now it says so, and never replaces a list that has your unlocks.
- **New unlocks play where you look at them** (`ui/UnlockMoment.kt`): opening a layout's own Achievements page plays them once over the window; any button or a tap skips it, the page and the
  D-pad's place stay. They used to play only in the full list, and stayed NEW on the cover.
- **Three animations to pick from:** Settings > Achievements > Unlock animations > "How a new unlock appears": Volt capsule (as before, the default), Trophy flip, Glow burst, with "Play it" (`Features.unlockLook`).
  Many at once take about ten seconds in all, not 1.6 s each; one clock that stops, drawn only (each badge redrew the page for good); the mastered screen's stamp has a gold ring and goes on with a tap / A.
- **No empty badge frames:** a trophy mark under every badge picture.
- **R1 on a 4:3 screen (D591):** the tiles were squeezed and touched, at larger text captions lost their second line or were cut, the date ran under the Wi-Fi sign. The panel is a little
  wider there, tiles are squares with a gap, every caption is whole; the brightness / volume sign and value no longer stand on the focus outline.
- **Steam in every window (D592):** 14 windows still wrote "0 pts", "0 G" or a dash: the percent of players now; no "(no date)", no "Softcore" for Steam.
- **R1, more:** TV room's Size tile did nothing after the first press (it aimed for Large, TV room's games stop at 100 %): Medium / Small now, the room itself as it was. A long layout name is shown
  short under the tile ("Pocket camera", "Arcade"; the list has them whole); "Changed: ..." beside Undo is whole.
- **A percent or points at the end of a row** is clear of the scroll bar in every window's list (`NativeRows`; Card binder, Record crate, Cube, Storage, Terminal, Circuit, Game shelf).
- **R1 test:** `R1Panel831RoboTest` presses every tile on every layout and checks the grid at 640x480 / 960x540, x1.0 / x1.3. Holding Corners, Game header, Cross menu's logos and Battery watcher did nothing: they open their setting.
- **Alignment (Settings > Home > Name & logo):** looked at again; positions are measured by `Align774Test`; no change needed.
- **Case flow's and Tiles' windows (left from 830):** the room they opened with stays when the cover comes in late.
- **Checked (CLOUD RENDER, tests):** full suite 5,763 tests, 8 failed from three causes (the scroll bar room made long names wrap in Airy and Disc station: only the lists that end in a
  number have it now; the new test's pictures reached a later test; a test that counts lines) - fixed, those and their neighbours rerun: 1,525 tests, 0 failed. Then only Case flow's genre
  moved to the end of its line: `Steady830RoboTest` (TILES, CASEFLOW, window) and the window tests again: 1,707 tests, 0 failed; Play and the buttons stay put (left: the genre moves 25 px when the achievement count comes in). Static checks strict, QA self-tests 336 OK. Every R1 tile on all 53 layouts and
  the Steam page in the windows looked at. **Not tested:** a handheld (HW-55), a real Steam sign-in.

# Update 830 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - nothing jumps or changes size from game to game (D583); for the version after v0.7.2
- **Owner:** "What's next that needs fixing, I don't like stuff jumping around and in size."
- **Found by measuring:** `Steady830RoboTest` (review tool, `VOLTCAP_STEADY=ALL` or layout names; `_MIXED`, `_FONT`, `_AT`, `_WIN`) walks every home through games with a short / long
  name, with / without facts and achievements, covers of other shapes, and lists each label or button that stands elsewhere; also when facts or a cover come in late.
- **Fixed:** Bar's name and buttons (up to 76 px), Artwork library's name and facts (128 px), Library's cover and boxes (59 px), Terminal's picture, Storage grid's
  picture, Green core, Disc station, Arcade, Arctic, Circuit, Magazine, Classic's name on the wide card, Orbit deck's and Case stacks' 3 px, Resume, Cinema; "Play" is as wide as "Continue"
  (the button beside it moved); Hero carousel's text no longer steps 14 dp when a cover comes in.
- **Game windows too** (`VOLTCAP_STEADY_WIN`): opened before the game's details were in, nearly every layout's window was small and grew when they came: Play moved 30 to 60 px
  under the thumb. A window opened during the lookup now has the full room from its first frame ("—" where a fact is coming, "Looking up this game's story.") and keeps
  it until it closes: `rememberWinHold`, `keepRoom`, `heldStory` (`Steady.kt`), `WinSceneCtx.held` / `trophiesRoom` / `headYear`. Saved details, or no source to look in: as before.
  Twin screen's window never showed a year, maker or genre that came in after it opened: fixed. TV room untouched.
- **Rule for layouts:** a part one game has and the next hasn't keeps its room: `ui/Steady.kt` (`SteadyPart`, `SteadyWord`, `Modifier.roomOnly`), `reserve` on `FitText` / `FullText` /
  `FullTextOrShort`, `StyleCtx.anyAchievements` / `anyStories` (no room for what nothing in the library has).
- **Left as is:** things that move because they are the game (its card, its label), idle bobbing, the TV room.
- **Checked (CLOUD RENDER, 640x480, 960x540, x1.0 and x1.3):** the review tool above, static checks strict, QA self-tests 336 OK; full suite 5,838 tests, 4 failed - three source tests (two older lines
  kept as written, the Terminal one now asks for the title's kept room) and the new test's own Cinema step - all four fixed and rerun green with the window, text and 8xx tests.
  Left: Case flow's and Tiles' buttons move once when a late COVER comes in (the case / picture changes shape). Not on hardware: HW-54.

# Update 829 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - no empty pictures, no blurred or jagged ones (D578-D582); for the version after v0.7.2
- **Owner:** "improve all you can, polish everything up, don't leave anything without any logo or picture, don't pixelate or blur photos."
- **A game without a cover** shows its console: Voltcap's own picture of it, else its logo, on the console's colour, with the name beside or under it (never over it):
  every layout, lists and small pictures, game windows, year recap, second screen, and the home background (it was nearly black). `ui/NoArtCover.kt`:
  `NoArtCover` (tile with a name), `NoArtThumb` (picture only), `ConsolePicture`, `ArtlessHome` (background). Settings > "Missing wide artwork": Automatic (the
  default) does this, As designed / Crop stay as they were. TV room untouched; cases, discs and cartridges look as before, except that Game shelf's pulled-out case names a game without a cover in its empty window.
- **13 consoles / stores got a logo** (SG-1000, Famicom Disk System, CD-i, Atari 5200, Epic, GOG, Amazon Games ...; sources in `CREDITS.txt`). Switch 2: none free to use, its name.
- **Sharp pictures:** `ui/SlotImage.kt` (use it instead of `AsyncImage` for a `rememberStyleArtRequest` picture): the shared copy at once, then one read at the size
  really drawn. `data/SmoothPng.kt`: Android shrinks a PNG by dropping pixels; now every pixel counts (all covers in the app). `ui/SharpImage.kt`: small logos not jagged.
- **Second pass (large text x1.3, long names, 16:9):** Artwork library and Custom had an empty background without art (console / its colour now); about 27
  `FitText` names could end in "…" (they slide, or stay whole and condensed when unselected - `gameNamesNeverEndInDots`); a cartridge label cut a long name after
  three lines ("The Legend of") and a template cartridge's label was empty (`labelLines`, `nameLabelPicture`); Pocket Camera's Switch 2 photo was blank
  (`wordPicture`); no logo ghosted behind a name; Library's small tiles show the console alone (the name is under them); long names keep off a tile's edge.
- **Checked:** `NoBlankNoBlur829Test`, `SmoothPng829RoboTest`, static checks strict, QA self-tests; all 53 layouts without a cover at 640x480 x1.0, x1.3 with a long name and at 960x540, and the sharpness pictures, looked at (CLOUD RENDER). Full unit suite with the heavy walks after the first pass: 5716 run, one failure, fixed (`HardwareBitmapGuardTest`, passes); again after the second pass: 5718 run, one failure (`Fixes810Test` pinned a line that now also slides - it asks for the new line), its class and the 829 ones pass. **Not tested:** a handheld (HW-53) - speed with many PNG covers is the thing to look at.

# Update 828 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - everything looked through (D567-D577); for the version after v0.7.2
- **Owner:** "Anything else to fix first? Please check everything thoroughly."
- **Looked at (CLOUD RENDER):** all 53 home layouts at 640x480 (x1.0, x1.3, Steam discs, apps) and on the wide gallery (x1.0, x1.3); every layout's game window
  (app x1.0 / x1.3, console game); all 61 Settings pages with every group open. Read again: the BIOS Manager (the only new part of v0.7.2 that writes or deletes files):
  its delete keeps the last copy your emulators need, checks each file again and always asks; nothing to hold v0.7.2 back.
- **Fixed, layouts:** console logos that never showed in Arctic's rail, Art library and Side menu (`StopMark`); Arctic's rail shows whole entries only, Settings always
  there, the clock on one line; Panels lost "played" at large text, and ~14 other one-line names could be cut the same way; Record crate's card clear of the status
  pieces; Rental shop: few cases in the middle, no slide on a category change; Live tiles: the selected category no longer alone at the far right; Custom: one clock;
  Circuit board: discs on a glow instead of a brown box; "1 game / 1 system" instead of "1 games" (`countOf`).
- **Fixed, Settings:** headings that repeat their group, "Arrows between pages" twice, one label style, even gaps.
- **Fixed, BIOS Manager:** a verified file found later replaces the doubtful copy Voltcap made itself before (your files untouched); an empty import says so.
- **Fixed, Steam ids:** an AppID typed in while Voltcap was still asking Steam is kept (code review; no test of its own).
- **Logos in a small square:** one wider than 2.6 times its height shows as the console's short name ("GBA", "Genesis") - as a picture it was a streak.
- **Rule:** a console's or category's name on one line is never a plain `Text(maxLines = 1)`: `FullText` / `FullTextOrShort` (`Fixes828Test` checks it).
- **Checked:** `Fixes828Test`, `Bios820Test`, the test classes of every file touched, the heavy layout walks, static checks strict, QA self-tests. **Not tested:** a handheld (HW-52).

# Update 827 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - Settings polished and tidied (D564-D566); for the version after v0.7.2
- **Owner:** "settings need a lot of polishing"; "tidied up in the right categories, for example achievements should show Steam achievements settings as well".
- **Looks (all pages):** chips equally tall, one style for small labels, even gaps between label, chips, note and card, an icon on every group, a slider's name inside
  its frame, a page's name not repeated under it, a tick only on chips where several can be on, a single card takes the whole width.
- **Moved (before -> now; stored values untouched, search and R1's hold go to the new place):**
  | Setting | Before | Now |
  |---|---|---|
  | Steam achievements (profile, key) | Accounts only | also Achievements > RetroAchievements & Steam (the same account) |
  | A Steam game's achievements: badges / list | Achievements on cards & pop-ups, "Badge wall" | Achievements > Achievement views |
  | Home app | Screens | Device |
  | In-game Quick menu | Device | Overlay |
  | Cover light | Theme > Interface style | Game look > Cards |
  | Charge gauge battery | Theme > Interface style | Home > Extras > Status bar details |
  | Phone remote | under every Controls page | its own Controls page |
  | Smart Continue & Living Library | above the ROM folders | its own group under them |
- **Second copies removed (the setting itself stays):** Game header (stays in Home > Next to the row), soft blur (Theme > Background), Cover -> wide capsule (Home > Layout options / Animations).
- **New links:** Achievements > "Elsewhere": achievements over a game (Overlay), flash the lights on an unlock (Theme > Controller lights).
- **Files:** `ui/{DialogChrome,SettingsDialog,SettingsIndex,SettingsSlider,FoldGroup,VoltSettings,DockBacking,GameJourneyUi,LivingLibrary,StatusBarSettingsCard,StatusBar2Settings,...}.kt`.
- **Checked:** pictures of all 61 pages at 960 dp x1.0 and 640 dp x1.3 (CLOUD RENDER); a controller walk through the real window reaches every moved setting (HOOKS);
  `SettingsTidy827Test`; the Settings, search and focus tests; static checks strict; QA self-tests. **Not tested:** a handheld (HW-51).

# Update 826 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - movement reviewed in every home layout (D558-D563); for the version after v0.7.2
- **Owner:** "what else can be polished, such as this jumping back and forward and bugs like that".
- **Done:** every home layout filmed frame by frame while moving (`MotionReview826RoboTest`, by hand; it flags hops, steps back, blinks and rebuilt cards).
- **Fixed:** the hop of 2-6 px at the end of a glide (`glideSpring`, ~23 layout files); Game shelf's spines moving left and right between two games (`shelfHandOver`); Cross menu's name
  hopping as the lines under it came and went; Case stacks' reflection going out for every move (the side spines have one now); File select's block sliced at its edges
  while it turned; cards thrown away and built again on every step in Cross, Cube hub, Coverflow, Orbit deck,
  Arctic, Cinema, Game shelf, Bubbles, Rental shop, the Dashboard category picker and the second screen's showcase (the blink while moving).
- **Rule for layouts:** never `continue` / `if` around a `key()` in a loop over the games in view; pick the range first (`Movement826Test` checks it). Glide a place in games with `glideSpring`.
- **Left as designed:** idle bobbing (File select, Bubbles), Rental shop's neon flicker, a case turning on Game shelf / Case stacks, new pages coming in.
- **After the first push (CI on a576363f red, 28 cases of the heavy `EndlessOnceRoboTest`):** the more exact end of a glide kept the unseen second copy of a game (short Endless rows)
  built for ~0.2 s longer; it goes as soon as it shows a hundredth or less (`rememberOnceGlide`). Heavy tests run by hand: `:app:testDebugHeavyRoboUnitTest --tests ...`.
- **Also:** the 825 caption test broke the frame-step rule (`RoboFramesApply529Test`; CI on 75bf6fb3 red, tests only); fixed.
- **Checked:** the review again after the fixes (CLOUD RENDER); `Movement826Test`; the shelf, few-games, walk and category tests; static checks strict; QA self-tests. **Not tested:** a handheld (HW-50).

# Update 825 (25 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - the R1 panel's tile captions are whole (D514); for the version after v0.7.2
- **Seen on the RP Classic (3 Dec):** "Stock · sessi", "Device · Stoc", AutoTDP read "Aut", and the toast after a press ended in "…".
- **Now:** each caption line fits by itself, so a long value no longer spoils the short name above it: the shared size, else a little
  condensed, else a short form of a live value ("Smooth −14 % now" -> "Smooth −14%"; "· session" -> "· once"), a slide only as the last way. The
  whole value stays the accessible name; holding the tile shows it all. The toast is two short lines (Android cuts it after two).
- **Files:** `ui/QuickSettings.kt` (TileCaption, tileLineForms, tileCaptionSize), `device/tune/Tuner.kt` (PerfChange.toast), `device/tune/GameNotification.kt`.
- **Checked:** `TileCaption825RoboTest` on a 40 dp cell at x1.0 and x1.3 (nothing cut, nothing slides), pictures looked at (CLOUD RENDER), the tuner and
  R1 tile tests, static checks. **Not tested:** a handheld (HW-49). **Open:** the first touch right after the panel opens being ignored (D514).
- Not in v0.7.2: its signed build (run 51650400290, `main` 05e877a2) was already made.

# Update 824 (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`) - a row with only a few games moves one way (D557); goes into v0.7.2 (owner, 24 Dec: "yes add it to v0.7.2")
- **Owner:** "still somewhat weird when it's only 2 or a bit more games, like skips back and forward".
- **Cause (Endless on, each game once - the defaults):** the one copy of each game to draw was picked by where the selection is, not by where the row is, so
  while the row slid a game vanished on one side and stood on the other in one frame. Panels and Custom never went round: the whole row ran back. Tiles that
  all fit swapped places under the highlight and crept along the screen.
- **Fix:** `OnceGlide` / `onceFade` (`ui/EndlessRow.kt`): while the row glides both copies are drawn, one fading out as the other fades in; settled each game stands
  once, as before. Used by the Voltcap row, Tiles (held at one place), Hero, the carousel look, Airy, Arcade (both views), Artwork library, Bar / Hub / Spotlight / Cube menu
  (`AnchoredStrip`), Cards, Case stacks, Circuit, Console stack, Cross, Cube hub, Night, Pocket Quest, Record crate, Twin desk. Panels and Custom go round now.
  Tiles moving to the edges and Cinema: a row that shows all its games stands still, the frame walks along it.
- **Also:** three games showed as two in the Voltcap row and in Cross (one was kept out of sight before yours); Artwork library put every other game of a short list above yours.
- **Unchanged:** Fill the row, Endless off, long rows (except Panels and Custom, which go round there too, and small-icon rows fading instead of dropping the leaving icon).
- **Files:** ui/{EndlessRow,AnchoredStrip,Carousel,CubeHub,GameDock,HeroCarousel,StyleAiryHome,StyleArcade,StyleArtLibrary,StyleCardBinder,StyleCaseStacks,StyleCinema,StyleCircuit,
  StyleConsoleStack,StyleCrossMenu,StyleCustom,StyleNightMenu,StylePanels,StylePocketQuest,StyleRecordCrate,TileHome,TwinDesk}.kt + 3 test files.
- **Checked:** pictures of the movement with 2 and 3 games (CLOUD RENDER, `FewGames824SheetTest`, by hand: VOLTCAP_FEW824=ALL); `FewGames824RoboTest` fails on the old code;
  `OnceGlide824Test`; the related endless / walk / category tests; static checks strict; QA self-tests.
- **Found in the movement pictures of Hero and the carousel look (2, 3 and 5 games):** Tiles with the carousel look cut a moving card at its old place (the new fade
  sat outside the layer that moves the card). The fade is inside that layer now (`TileHome`, `GameDock`); pictures again: whole.
- **Release:** the first v0.7.2 draft (7e1b0abc) does not have this; it is replaced by a new signed build from `main`. Release notes extended (this and Timeline's heading, D556).
- **CI on 50fd0f9b: 3 of 4 runs green, one failed in `WalkTiming779RoboTest[BOX n=5]` (D539, second time).** Cause found, in the test: it never answered the scan
  lookup, so the Cardboard box held its cases back and the test pressed on an empty box. It gives the answer now and waits for the cases; the limits are the same.
- **Not tested:** any handheld (HW-48).

# Update 823 (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, after v0.7.2 was merged) - the signed v0.7.2 tried on an emulator; one small Timeline fix for the next version
- **v0.7.2 draft** built and signed on GitHub (run 51608867445, `main` 7e1b0abc; not published). Same signer as v0.7.1, 83 after 82, same permissions and native
  libraries, service address built in.
- **New: `tools/qa/emulator/update_test.sh`** (workflow "Emulator QA trial", input `update_run` = the release build's run): installs the last published release, sets
  a ROM folder and a layout, installs the new signed files over it, checks version, start, games, a game's window, crashes, settings. Refuses anything but an emulator.
  Result for v0.7.2, normal and compat: every check on the new version PASS (EMULATOR, 1920x1080). Not real-handheld evidence.
- **Fixed for the next version (D556, NOT in v0.7.2):** Timeline's period heading ("Never played") lost the tails of p and y; older than v0.7.1's Timeline changes.
  `StyleTimelineHistory.kt`; `TimelineHeading823RoboTest` fails on the old code.
- **Not tested:** v0.7.2 on any handheld (HW-47).

# Update 822 (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, with 821) - game windows on 4:3 with large text; release builds on GitHub prepared
- **Owner:** "polish further and fix any bugs you find"; "yes" to release builds on GitHub, so a release doesn't need the PC.
- **Found** in the emulator pictures of every game window at the Nova's screen (821's tour), x1.0 and x1.3, with a Super Nintendo game:
  File select's window fell apart (D542), Bubbles' last key was cut in half and the console's name too (D543), Pocket ribbon broke a word (D544),
  the blurred ground of a picture was drawn past its place in Dashboard and Side menu (D541, `SmartArt`, so everywhere).
- **Why no test saw it:** the window survey (WindowWordsSurvey682Test) used a PlayStation 2 game on a 3:2 screen. `LongConsole822RoboTest` runs the same
  rules at 640 x 480 dp with the longest console name on every window, More and its pages, and also fails on a key shown in part.
- **Terminal** (D545): a value's second line started under its label; label and value are two columns.
- **Found by that test and its pictures:** broken words on Cube's plate (D546) and Pocket camera's Details (D547), Cinema's title strip (D548); windows
  that named the console two or three times say it once (D549); Dashboard's name against the card's edge; Spotlight's second line off-centre.
- **Emulator tours of 29f9d5ff looked at (53 layouts, home and game window, x1.0 and x1.3; EMULATOR):** Cinema's and Arctic's cover clear the clock (D537),
  File select, Bubbles, Terminal, Dashboard, Side menu whole (D541-D545). New: Twin icons dark purple on black (D552), the shop's Play key (D553), Night's
  scroll line (D554) - fixed. Arcade, Grid and Orbit windows were caught while still opening, so those pictures judge nothing.
- **CI on 29f9d5ff FAILED (11 of 5,647, both runners):** Cover details broke the long console name (D550, a real bug the local run missed); Pocket ribbon's
  first achievement was 14 px short after D549 (D551); Spotlight's centred line ran past its own box (6 tests); Fixes815Test still looked for the
  Timeline line D534 changed on purpose. All fixed in the next commit. The QA APK of 29f9d5ff has these faults - use the later one.
- **Release builds on GitHub (prepared, NOT active, nothing merged or published):** `.github/workflows/release-build.yml` (by hand, `main` only, waits for
  the owner's approval of each run, makes a DRAFT), `tools/release/ci_release.py` (version, green checks, signer, secret scan, files),
  `tools/release/setup_release_ci.ps1` (once, on the PC with the key). How: `tools/release/GITHUB_RELEASE.md` section 5. The key is never seen by a cloud
  session. `verify-update-310.yml` now also runs on `main` (the release build needs green checks there). Not run yet: it can only start from `main`.
- **Files:** ui/{SmartArt,WinScenes,WinScenesConsole,WinScenesMore,WinScenesHomes2,WinScenesStyled,WinSceneFamilies,WinSceneStudio,WinSceneTwin,WinPagesCamera,
  WinPagesCinema,WinPagesShelf,WinPagesSpot}.kt + the tests.
- **Checked:** static checks strict PASS, QA self-tests 335 OK; 793 tests in 83 window / popup / Smart Artwork classes, 0 failed, 147 skipped (LongConsole822 at x1.0 and x1.3:
  no finding in 52 windows, More and their pages; CLOUD RENDER). 8d75c4dd does not compile (fixed in the next commit) - never build from it.
  After the CI fixes: 3288 tests in 125 classes, 0 failed, 160 skipped, with every class that had failed; the full CI on b16f112f is GREEN
  (both runners). After D552-D554: 3,371 tests in 120 classes, 0 failed, 160 skipped; the full suite is CI's, on that commit.
- **HomeCut342RoboTest (D510)** failed once more on one of four CI jobs of 0053e42f: a found cut is now measured again at rest and where it was is printed; a
  lasting cut still fails (proved with a planted one). Cause not known.
- **First release build on GitHub (run 51572625647) failed, D555:** out of memory - release and compat compiled side by side in one 4 GB heap.
  `release-build.yml` builds them one after the other now, 6 GB for the Kotlin compiler (TestReleaseCi821). No draft was made; nothing published.
- **Not tested:** any handheld (HW-47); the release build and its setup script (no PowerShell here).

# Update 821 (24 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of 820) - the Voltcap row on 4:3 and every game look on every layout
- **Owner:** on the RP Nova (4:3) the Voltcap row's games don't reach the end of the screen; look for other visual bugs; "some looks don't display
  well on some layouts".
- **Voltcap row (D538):** with "first game wide" on, the row kept the wide card's extra room after you left the first game and ended short of the edge.
  1,404 rows measured at 640 x 480 dp and others: 0 short (before: 25-34 of 234 per screen).
- **Looked at:** 53 layouts x 10 looks at 640 x 480 dp (530 pictures); the real app on an emulator with the Nova's screen, all layouts, x1.0 and x1.3.
- **Badge on the piece (D529, `BadgeLane.kt` laneArt / badgeOnArt):** a cartridge, disc or case is smaller than its tile and the console badge hung in the
  air over it; it now sits on the piece's edge (a disc's rim). Covers and wide cards exactly as before. Not on a case printing its console (D532).
- **On the floor (D530):** cases and discs in Case stacks and the Cube menu stand on the floor with their reflection.
- **Spines (D531, D534, D535):** the frame hugs the spine; Grid names the selected spine only, readable; no two-letter dates in Timeline.
- **Wide cards at 4:3 (D533):** Dashboard and Side menu show the selected one whole (`rowBefore`); a followed row moves as soon as its place changes
  (`FollowFocus`), it waited for the next press.
- **Hero carousel (D536):** the Wide, Hero and Screenshot looks were offered but showed covers; the wheel has wide cards now.
- **Voltcap row, Wide look (D540):** on the short 4:3 card the name starts under the console badge, it touched it.
- **Cinema, Arctic (D537):** a cover-only game's cover starts under the clock and battery.
- **Smaller ones at 4:3 (D522-D528):** Timeline history's fade, Case stacks' centred name, Twin icons, Record crate, Twin showcase, Custom (name twice),
  File select.
- **Not changed:** TV room (owner: leave it), Circuit's pin numbers, Terminal's fixed columns.
- **Files:** ui/{BadgeLane,StyleHomes,ShelfHome,GridHome,GameCard,TileHome,HeroCarousel,StyleCaseStacks,CubeHub,EndlessRow,GameDock,SmartArt,StyleCinema,
  StyleArctic,StyleTimelineHistory,FitText,TwinIcons,TwinShowcase,StyleRecordCrate,StyleCustom,StyleFileSelect,LauncherScreen}.kt. Tools:
  `tools/qa/device/homes821.sh` + `tools/qa/tools/homes821.py` (the emulator tour), `StatusGallery791RoboTest` modes looks / looksw.
- **Checked:** static checks strict PASS; 4247 tests in 237 related classes, 0 failed, 177 skipped; CLOUD RENDER of every layout and look; EMULATOR tour (Nova's
  screen, x1.0 and x1.3, 53 layouts) on the build before the last fixes.
- **Not tested:** any handheld (HW-47).

# Update 820 (23 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of 819) - BIOS Manager
- **Owner:** scan my BIOS collection, know valid files by hash, find duplicates and missing files, build an organised folder with only what my
  emulators and consoles need, official names and folders, set the paths where possible, keep the originals, portable, simple screen, import /
  export; no downloads.
- **Settings > Emulators > BIOS Manager** (replaces "BIOS check", which only looked for names). One row per console, the ones lacking something
  first: each emulator Ready / Missing / Optional; A opens the files, where they are, what is missing. Then files that are not right,
  duplicates, good files nothing needs.
- **Requirements:** `assets/bios/requirements.json` (names, sizes, checksums only) made by `tools/bios/gen_requirements.py` from the libretro
  core info files and libretro-database System.dat; standalone emulators in `data/BiosEmulators.kt` from their own documentation. Only the
  consoles you have games or an emulator set for, and only installed emulators.
- **Recognition** (`data/BiosDb.kt`): MD5 / SHA-1, whatever the file is called; PS2 by its own version record, DS firmware by its header, arcade
  sets by name (their content changes with every MAME version - shown as "?", not as verified). Zips in your folders are read too.
- **Set up** (`data/BiosManager.kt`): copies into `Voltcap/BIOS/<emulator>/` and adds missing files to RetroArch's shared system folder. Your
  files are only read here; a different file in the way stays and is named; every copy is checked after writing; a copy no longer needed goes only
  while the same content exists elsewhere.
- **Import / export:** one zip (your file picker); a zip can't write outside `Voltcap/BIOS/Imported`, unknown files are left out.
- **Delete what you don't need** (owner, same day): under "not right", "duplicates" and "not needed" every file has its own Delete, plus Delete all for the
  first and last; it always asks, Keep first. The last copy of a file an emulator here needs stays, as do files in emulators' folders, beside
  your games and inside zips.
- **Limits:** Android hides other apps' own folders, so DuckStation, NetherSX2, ARMSX2, melonDS and the like need the prepared folder chosen once in
  their own settings - the row says where. Switch keys / firmware, PS3 and Vita system software are not covered.
- **Files:** data/Bios{Db,Emulators,Manager}.kt, ui/BiosManagerCard.kt, ui/DialogChrome.kt (MenuRow `tint`), SettingsDialog / Extras / Index;
  data/BiosCheck.kt removed. Pref file "bios_check" (your added folders) kept.
- **Checked (cloud only):** static checks strict PASS, QA self-tests 326 OK; one run for 819 + 820: 2977 tests in 133 related classes, 0 failed, 151 skipped; `Bios820Test` (made-up files only: identify, wrong / duplicate / missing, set up twice, originals byte- and
  date-identical, export -> import, zip paths), `BiosCard820RoboTest` (every row opens, no text cut at x1.0 / x1.3). **Not tested:** any
  device, real BIOS files, real emulators (HW-46).

# Update 819 (23 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of 818) - app icons in every game window, collisions, Achievements key, ScreenScraper address; v0.7.2 prepared
- **Owner:** the "A / Android" plate shows for every app; some layouts are oddly placed and collide; ScreenScraper still asks for a developer
  ID; "instead of Inspect everywhere on the popup I'd prefer Achievements". Then: get the next version ready.
- **ScreenScraper / IGDB (D518, release-blocking):** the published v0.7.1 APK has no address of Voltcap's own service (0.6.70, 0.6.73, 0.7.0
  have it): it was built in a folder without `voltcap_api.properties`. So it falls back to asking for developer keys. Nothing in the app was
  wrong and saved accounts are kept, but it needs a new release. Now: release / compat builds stop without the address (`-PvoltcapNoService=true`
  for a fork), `apk_secret_scan.py` fails such an APK, and cloud QA builds take the repository variable `VOLTCAP_API_BASE` (not set yet).
- **App icons (D519):** every game window shows the app's own icon where it has no art (`WinAppArt`, `WinCover`, `WinNoPicture` in
  WinSceneFamilies.kt); a game without art shows its console's plate instead of an empty frame. Homes: Hero wheel, TV room list, shelf cases,
  Pocket camera, Terminal, Hero tiles and Airy's little screen drew apps blank - fixed.
- **Collisions at 640 x 480 dp (D520):** Circuit, Grid, Night, Pocket, Crate, Pocket camera, Art library, Magazine, Orbit, Airy, Arcade windows; and the
  base text's fixed 24 sp line, which put an empty line's worth of air inside every small two-line note (`BODY_LINE`).
- **Narrow windows** (Grid, Tiles, Hub, Shelf, Cube at 640 dp): the word "Achievements" is so wide that the row slid that key out of view; such a
  row says "Trophies" (UniformKeyRow `shortPin`). Resume and Case stacks show two keys and slide to it, as they did with Inspect.
- **D-pad right after B (D521):** a press could land on a row of the page still sliding away and be lost; the full suite showed it on Night x1.3 with
  the new key order. A leaving row keeps the focus it has but no longer takes it (NativeItem, every layout's own pages).
  Storage's ▶ no longer loses its point at x1.3.
- **Achievements key:** windows with a More key show Play, Details, Achievements, More; Inspect is the last one behind More (`PopupLab.PINNED`).
  A plain app has no achievements, so it shows Play, Details, More. Windows that show every key put Achievements right after Details.
- **v0.7.2 / 83:** version set, notes and path in docs/claude/RELEASE_0.7.2_NOTES.md. NOT merged, tagged or published - waits for the owner.
- **Checked (cloud only):** static checks strict PASS, QA self-tests 326 OK, the related unit / Robolectric classes (list and count: Update 820's
  entry - one run on both updates), renders of every window at 640 x 480 dp x1.0 / x1.3 looked through (`docs/qa-evidence/cloud-819-windows/`,
  CLOUD RENDER). **Not tested:** any device (HW-45); the release guard in Gradle (release tasks can't run here without the Discord library).
- **NOT TESTED:** any hardware (HW-45, with HW-44). Before / after CLOUD RENDERS: docs/qa-evidence/cloud-819-windows.

# Update 818 (23 Dec 2026, cloud session, `claude/beautiful-edison-au83l0`, on top of v0.7.1) - Steam achievements for DroidDeck games, Steam's CD label, RP Nova layouts
- **Owner:** Steam achievements don't load for games added through DroidDeck even with ID + key; many layouts messed up on the RP Nova; Steam
  games' CD shows without the Steam label.
- **Steam achievements (D515):** games from DroidDeck (pinned shortcut or `.droiddeck` file) had no Steam AppID, so Steam was never asked - the
  ID and key were fine. New `data/SteamAppIds.kt` finds it: set by hand -> the id in the file / shortcut -> one exact title match in Steam's
  store search (only with a Steam account connected; no key sent; not found = tried again after 7 days). Two games with one title are left
  alone, never guessed; a shortcut id that could be a counter or a hash says nothing (DroidDeck does not document them) - the title decides. The achievements window says the real reason (key refused, private profile, no answer, no
  achievements, game not recognised) and takes an AppID or store link. New prefs file `steam_app_ids` (this device only, SettingsScopes).
- **Steam CD label (D516):** Steam's logo is a dark emblem with WHITE lettering; the average picked the light band, so "STEAM" was white on
  white. A logo with real white lettering gets the dark band now (only Steam's changes). The second screen and the console preview drew
  Steam's disc with no branding at all - fixed. Other consoles' discs and real scans unchanged.
- **RP Nova, 1280 x 960 = 640 x 480 dp (D517):** all 53 layouts rendered at that size, x1.0 and x1.3. Fixed: Library (narrow tiles: two-line
  names; low panel: picture beside the name), Live (names on up to three lines), Magazine (headline no longer over the cover), Twin desk /
  Twin icons (stacked screens start under the status bar), and the console's short name ("SNES") where the official one slid - Cinema, Blades,
  Pocket camera, File select, Storage boxes, Arctic, Timeline, TV room, Pocket classic. Same rules help other small screens.
- **Files:** data/SteamAppIds.kt (new), data/SteamAchievements.kt, data/SettingsScopes.kt, LauncherViewModel.kt, ui/SteamAchievementsUi.kt,
  GameDetailsOverlay.kt, GenericDisc.kt, PhysicalMedia.kt, GameLookPicker.kt, FitText.kt, GameTitles.kt, TwinScreens.kt, StyleLibrary.kt,
  StyleLiveTiles.kt, StyleMagazine.kt, StyleCinema.kt, StyleBlades.kt, StylePocketCamera.kt, StyleFileSelect.kt, StyleStorageBoxes.kt,
  StyleArctic.kt, StyleTimelineHistory.kt, TvRoomHome.kt, PocketClassic.kt. Edited in `app/` directly (cloud flow).
- **Checked:** (cloud) compile; new tests SteamAppIds818Test, SteamDisc818Test, Nova818Test and the related suites, 424 tests, 0 failed; static checks strict; QA
  self-tests 323; before / after CLOUD RENDERS in docs/qa-evidence/cloud-818-nova. Full suite: CI. Render-only oddities, whole on real devices:
  Card binder's cut fan, File select's square-cut tilted block. NOT TESTED: any hardware - DroidDeck's real shortcut id, live unlocks with the owner's account, the Nova itself (HW-44).

# Update 817d (3 Dec 2026, local PC session, `claude/release-0.7.1`) - D512: a killed tuner no longer leaves its caps behind as "stock"
- **Cause (found on hardware, HW-40 T2, RP Classic):** `Tuner.write` recorded "limits on the chip" (`dirty`) only after a write where every root
  batch succeeded. One refused file (a governor, a vendor list) and nothing was recorded; killed under Eco, the reopened app read the leftover
  caps as stock and wrote them back. Same gate in 0.7.0.
- **Fix:** the mark is committed BEFORE a limit is written (`commit()`, so a kill right after still finds it) and cleared only after a fully
  successful stock write. Test hook `TuneSim.refuse` (simulated refused file; tests only). Files: `device/tune/Tuner.kt`, `TuneHardware.kt`,
  `TuneSim.kt`; test `DirtyMark817dTest` (2; the recovery case fails on the old gate). All 62 tuner tests pass. Hardware: NOT TESTED yet
  (combined D511 + D512 RP Classic session). Defect D512 (release-blocking).

# Update 817c (3 Dec 2026, local PC session, `claude/release-0.7.1`) - D511: Restore stock no longer pins the CPU at its lowest step
- **Cause:** before its first limit the tuner saves msm_performance's `cpu_max_freq` and writes it back when the limit goes. On the RP Classic it
  reads `0:0 1:0 ... 7:0` (no cap); written back, 0 is a cap and the kernel raises it to the lowest step - after Restore stock on 0.7.0 the CPUs
  sat at 499 / 691 MHz until a reboot (observed read-only on the owner's handheld; cleared by an owner-authorized reboot).
- **Fix:** `Tuner.msmNoCap` - each `cpu:0` in a cpu_max_freq list is written back as that CPU's cluster top speed; min lists and boosts as saved;
  a CPU without a known top -> nothing written. Files: `device/tune/Tuner.kt`; test `VendorCapRestore817Test` (2; fails on the old write-back).
  Hardware Stock -> Eco -> Stock on the fixed QA build: NOT TESTED yet. Defect D511 (release-blocking).

# Update 817b (3 Dec 2026, local PC session, `claude/release-0.7.1`) - KONKR: tuner page names the unsupported Mali GPU (information only)
- Owner: "Prepare the KONKR information-only patch regardless of the remaining AutoTDP results". `TuneHardware.unsupportedGpu()` returns
  "Mali" when `/sys/class/misc/mali0` or `/proc/gpufreq` exists and the tuner has no GPU (never in the simulator; only checks that the paths
  exist - no root command, no write). `TunerContent` shows "GPU tuning off: this handheld's Mali graphics chip isn't supported." in the
  'no root service' card (the KONKR's case), before the GPU rows of the tuner editor and the underclock card. No setting, choice or write
  changes (the CPU / GPU chips stay). The rest of AutoTDP stays on `claude/autotdp-071` (HW-40 / HW-39 / HW-36 open).
- Files: `device/tune/TuneHardware.kt`, `ui/TunerContent.kt`; test `KonkrGpuNote816Test` (3) - passes locally. KONKR hardware view: NOT TESTED.


## Update 873 (28 Dec 2026) - cartridge labels laid out like the real ones (behind a switch, off by default)

**Owner:** "the custom cartridges being the same as the real ones, so should the labels replicate it, do a deep dive there as well".
- What was wrong: a drawn cartridge's sticker was a small box cover in the middle with its own colours blurred beside it. No real sticker looks like that.
- New `ui/RealLabels.kt`: the picture fills the sticker, with that console's own borders, rows and strips (Game Boy's side rows, the SNES's black field and right column, Genesis' grid and plate, Master System's red name strip, Atari 2600 / 5200 / 7800, Lynx, Famicom, Game Gear, 32X, HuCard and the rest). 35 shells measured on photographs: `docs/physical_media/CART_LABELS_873.md` (sources, what is measured, what is approximate, what is not modelled).
- The picture is the cover when at least 72 % of it stays; else the game's background art with its logo; else the cover beside a panel in its own strong colour with the name. No word is broken, no name twice, nothing blurred. No maker's logos, seals, ratings or invented codes.
- Also on your cartridge pack's shapes that have a real cartridge, and on the piece lying in an opened case (it is the same as the one taken out).
- Settings > Game look > More look options: "Labels laid out like the real ones" shows under "Realistic cartridge shapes". It does nothing while that switch is off, and that stays OFF until the owner has said yes to the side by side (R25). Pictures of real labels, your own labels and models are unchanged.
- New pref `real_labels` (Features, so in the backup). Files: `ui/RealLabels.kt` (new), `CartShells.kt`, `CustomCarts.kt`, `GeneratedLabels.kt`, `CaseFaces.kt`, `Case3D.kt`, `PhysicalMedia.kt`, `LauncherScreen.kt`, `SettingsDialog.kt`, `SettingsIndex.kt`, `data/Features.kt`; tests `RealLabels873Test`, `CartSheet859RoboTest`.
- Checked: CLOUD RENDERS of every shell with and without a logo, beside photographs. NOT TESTED on a device (HW-82).

## Update 872 (28 Dec 2026) - every game in a row the same size

**Owner:** "I don't like games being different sizes in rows".
- The cause was "Whole covers" (update 853 / 866, my own idea, never in a release): each tile took its cover's shape. It is off by default now: every tile in a row, grid or strip has one size and the cover fills it, nothing blurred behind it. The switch stays (Settings > Game look: "Whole covers"), its text says what it does.
- A cover standing alone (game windows, Night menu, Blades / Library / Green Core previews, Pocket Quest's big picture) is still shown whole (`alone = true`).
- Hero layout: the small arrows beside the page names turn the page on a tap.
- The "original boxes" looks still show each console's real box shape: that is what those looks are.
- Files: `data/Features.kt`, `ui/SmartArt.kt`, `TileHome.kt`, `StyleHomes.kt`, `StyleNightMenu.kt`, `StyleBlades.kt`, `StyleLibrary.kt`, `StyleGreenCore.kt`, `StylePocketQuest.kt`, `WinSceneFamilies.kt`, `HeroCarousel.kt`, `SettingsDialog.kt`; test `EvenRows872Test`.
- Checked: 32 tests and 101 CLOUD RENDERS of 33 layouts looked at. NOT TESTED on a device (HW-82).

## 817 - 0.7.1 consolidated integration (`claude/release-0.7.1`, owner 3 Dec; nothing merged into main / published)
- Branch `claude/release-0.7.1` = `claude/statusbar-2` (f7a8860d) + `claude/smart-art-fallback` (43cd004f) + `claude/native-runtimes` (133bf1fc,
  incl. Joey64). Code merged clean; doc conflicts unioned (defects.json per id, the release line's newer D503 kept). AutoTDP
  (`claude/autotdp-071`, local session) is the last, conditional step - not in this build.
- Smart Artwork: "Missing wide artwork" defaults to Automatic (`Features.missingArt`); a stored As designed / Crop to fill is read back
  unchanged (EnumPref default only for an absent key). Test: MissingArtDefault816Test.
- Controller lights, Theme colour (owner): softer by default - saturation share 60 % (was 68 %), brightness share 35 % (unchanged), the same
  hue; both are sliders in Controller lights (Theme colour only, live dot preview); picked colours, their brightness and the launcher's own
  theme colours untouched; writes settle 150 ms (no hardware write per slider step / hue-bar step); single-colour lights use the
  brightness only (ControllerLights as before). Files: data/AppearanceStore.kt (LightsTheme.level / soft), data/Features.kt (2 prefs,
  backed up with voltcap_features), ui/LightsPopup.kt (ThemeLightShares), ui/LauncherScreen.kt (level, settle). Test: ThemeLights816Test.
- Checked (cloud): targeted suites 32 / 32, static checks strict; full suite in CI. NOT TESTED on hardware: Automatic default walk
  (I1), upgrade keeps choices (I2), HW-42 / Peanuts replay (I3), D494 / D503 (I4), lights sliders on the sticks + popup gate (popclip)
  for the Controller lights popup (new I7).
# Update 816-tdp (3 Dec 2026, local PC session, `claude/autotdp-071` = PR #25 rebased on the 0.7.1 candidate) - real tables, Mali, D504, HW-36 / HW-39 sim
- PR #25's 10 commits rebased on `claude/statusbar-2` (new branch, no force-push to the PR); only docs logs conflicted (kept both).
- **TuneSim real tables** (HW-38, read-only 3 Dec): `realTables("RPC" | "KONKR")`, hook `voltcap_test_tunesim table:RPC|KONKR`.
- **Mali:** `TuneHardware.unsupportedGpu()`; the tuner page says "GPU tuning off: this handheld's Mali graphics chip isn't supported. Only the CPU
  is limited." where the GPU rows would be, and drops the CPU and GPU / CPU only choice. No GPU write path exists for it (none added).
- **HW-36 on a device:** `temp:none` (no reading), `fan` (simulated PWM fan), `global:<UC>|<auto>|<FanMode>`; the sim log line adds blind / temp /
  fan / duty / gpu / badGpu / clusters. Script `tools/qa/device/tunesim816.sh` (hooks only, nothing real).
- **D504:** freqtables781.sh identifies USB handhelds on Windows through guard.js check-target (stricter); network / unknown serials refused.
- **HW-40 ABORTED** before any write: the isolated QA app can't reach the root service (update 500) and no app-independent recovery could be verified.
- Checks (Windows): TuneReal816Test 4 / 4 (new), AutoTDP / Heat Guard / fail-safe suites (779-782, 682bd) all PASS, QA selftests 323 OK.
  PqRealShots779RoboTest fails on Windows only (also on statusbar-2; CI Verify green) - environmental, not this change.

# Update 782 (30 Nov 2026, cloud session, PR #25) - every performance control on the active game (owner decision)
- One action system (Tuner.perfAction / perfStep / PerfPatch) for the R1 Power, AutoTDP and Underclock tiles, the Quick Settings Power
  and Underclock tiles, the notification's power action and the overlay chips: the recognised game's own profile -> saved; inherited
  (console / emulator / device-wide) or QA test -> this session only (patch, never written); no recognised game -> device-wide as before.
  Steps touch only their own fields (governor, power target, floors, Underclock Off kept). Displays read the applied profile and say
  the scope; toasts after each press; Save for this game / Undo (session-bound) in the R1 sheets and the overlay panel.
- Tests: PerfControls782Test (controls x entry points x profile sources, switching, persistence). Files: device/tune/Tuner.kt,
  GameNotification.kt, TunerTileService.kt, UnderclockTileService.kt; device/DeviceControls.kt; ui/QuickSettings.kt, R1Extras.kt
  (PerfScopePopup), OverlayControlActivity.kt, PerfOverlayService.kt. Not on hardware (HW-39).

# Update 781 (30 Nov 2026, cloud session, branch claude/autotdp-audit) - R1 AutoTDP on the active game; target fix verified; hint
- Owner approved the target fix for the development PR / QA (not merge / release). Verified on 13 simulated cases + game switching
  (docs/qa-evidence/cloud-781-autotdp/verify781.md): 0 false targets; budget limits reported as intentional. 781 additions: straight
  raise to the profile's caps while the target is unknown; a target found under the budget / a heat or thermal restriction is found
  again once it lifts; panel-counter readings may raise too.
- R1 AutoTDP tile (approved design): own game / app profile -> saved there; inherited console / emulator / device-wide or QA test ->
  this session only (Save for this game on hold; never for QA); no game -> device-wide as before. Toast + tile + hold sheet say which
  profile and whether saved or temporary; Undo. The tile reads the profile Tuner applied (fix: a device-wide game showed the stored
  profile). Hint on the tuner page / notification when Efficient's budget or a power target holds the game back - the mode is never
  changed.
- HW-38 read-only script: tools/qa/device/freqtables781.sh (USB only, cat / getprop only).
- Files: device/tune/Tuner.kt, AutoTdpController.kt, TuneService.kt, GameNotification.kt; device/DeviceControls.kt; ui/QuickSettings.kt,
  R1Extras.kt (AutoTdpPopup), TunerContent.kt; tests AutoTdpR1781Test.kt (new), AutoTdpPractical780Test.kt; tools/qa/device/
  freqtables781.sh (new); docs AUTOTDP_HEATGUARD_AUDIT_779.md, HARDWARE_QA_QUEUE.md. Not on hardware.

# Update 780 (30 Nov 2026, cloud session, branch claude/autotdp-audit) - AutoTDP practical audit (owner: real-world behaviour)
- SIMULATED (TuneSim dense SD8G2-class tables, ESTIMATED; the real Tuner.compute, AutoTdpController and AutoUnderclock driven as
  TuneService drives them; MODELLED games and power). 144-row cap matrix + Heat guard table; 75 game sessions. Evidence
  docs/qa-evidence/cloud-780-autotdp; findings P1-P6, L1-L3, R1 in docs/claude/AUTOTDP_HEATGUARD_AUDIT_779.md (780).
- FIXED on this branch (awaiting approval, not merged): P1 the first target was found at the session's start level and locked a
  60-fps-capable game at 45 (6 / 70 sessions starved) - now found at the profile's own caps; P2 Efficient's starting underclock
  blocked detection (2 more) - its underclock aims for the screen's rate until the target is known. After: 0 / 70 starved; light
  games still drop to the floor (2D 0.35, PS1 0.50). Cost: ~3 s at the profile's caps at the start of a session.
- Labels: the power line names a tier below Max under AutoTDP ("Eco tier + AutoTDP Balanced"), the power target ("Power 70 %") and
  AutoTDP's live cut ("AutoTDP −40 % now"); the R1 AutoTDP tile shows the profile in charge (a game's own while it runs) and its
  live cut. Open (owner): should the R1 tile's cycle edit the game's profile while one is in charge?
- No clamp added (P3: the floor is only reached by light games). Recommended, not done: Balanced as the suggested AutoTDP style
  for PS2+ consoles (P5); a tuner-page hint when a power target caps AutoTDP (P4). HW-38: read the real clock tables (read-only).
- Files: device/tune/AutoTdpController.kt, TuneService.kt, TuneSim.kt, GameNotification.kt; device/DeviceControls.kt; test
  AutoTdpPractical780Test.kt (new); docs AUTOTDP_HEATGUARD_AUDIT_779.md, HARDWARE_QA_QUEUE.md (HW-38).

# Update 779 (30 Nov 2026, cloud session, branch claude/autotdp-audit) - O1 compounded limits checked on simulated hardware
- TuneCaps779Test: all 64 tier x power target x AutoTDP level combinations through Tuner.compute on TuneSim - 0 problems (caps real
  and in range, floors under caps, lower level / target never faster, profile floors hold). Effective-cap table written to
  docs/qa-evidence/cloud-779-autotdp. Finding: at the AutoTDP floor the caps reach the chip's lowest speeds (Max 100 %: Big 499 /
  Prime 595 MHz) - O4's starvation risk quantified; no tuning change (owner decision, HW-36). No real clocks, fan or thermal files.
- Files: test device/tune/TuneCaps779Test.kt (new); docs AUTOTDP_HEATGUARD_AUDIT_779.md.

# Update 779 (30 Nov 2026, cloud session, branch claude/autotdp-audit from main) - AutoTDP / Heat Guard safety audit
- Owner: comprehensive AutoTDP and Heat Guard audit as an independent, high-priority workstream; tuning changes separate, evidence,
  no invasive real-clock testing without approval. Audit: docs/claude/AUTOTDP_HEATGUARD_AUDIT_779.md (14 safety properties).
- Fixed (cloud-tested on the QA simulator, NOT hardware): F1 a Curve / Hold-temp fan stayed at its last (possibly quiet) speed while
  the temperature couldn't be read - now held at >= 80 % after 6 s (TuneFailSafe); F2 a manual fan was left without its driver when
  the tuner service stopped - released to the handheld's own mode (Tuner.releaseManualFan); F3 a Heat Guard without readings said
  "not restricting" - now says it can't read the temperature (and keeps any step it holds).
- Tests: TuneFailSafe779Test.kt (TuneFailSafeRules779Test 2, HeatGuardBlind779Test 1, ManualFanRelease779Test 2); full unit suite
  0 failed. Static PASS. HW-36 queued (simulator first; real fan / clocks only with the owner's approval).
- Files: device/tune/TuneFailSafe.kt (new), Tuner.kt, TuneService.kt, TuneSim.kt (opt-in fan), GameNotification.kt; ui/R1Extras.kt,
  ui/TunerContent.kt.
# Update 816b (3 Dec 2026, local PC session, `claude/statusbar-2`) - D494 Pocket tabs, D503 Hero tiles title, master checklist
- **D494:** `WholeChipRow` gets `wideChips` (default false): every chip may take the strip's width, not only the kept one. Only
  `StylePocketQuest` turns it on - its crowded unselected tabs ('Continue playing', 82 px of 243 on fb5b600) no longer slide in a sliver.
  Every other strip keeps the fade cap; the kept chip and D501's glide are unchanged. **StripWide816RoboTest** (3: wide with the opt-in,
  capped without, a growing selected tab still brought clear of the fade one glide after each L2); Align815Test pin updated.
- **D503:** Hero tiles' hero title: a logo address that fails to load gave an empty logo and no name (RP Classic, reproduced settled).
  A failed logo now gives way to the name (`logoFailed` / `onError`, as `GameWindowBanner`). **HeroTitle816Test**.
- Checks (Windows): StripWide816 3 / 3, StripGrow815b, Align815 4 / 4, HeroTitle816, Strips812, ChipStrip810, GlidingChips, ChipGlide529,
  Pocket* (5 suites), CategoryStable394 - all PASS; static_checks PASS. Hardware for D494 / D503: NOT TESTED (needs this push's QA APK).
- `docs/claude/VOLTCAP_COMPLETION_CHECKLIST.md`: the owner's physical-controller checks and the Smart Artwork approvals (galleries, then
  Automatic as default) recorded. Files: WholeChipRow.kt, StylePocketQuest.kt, StyleHeroTiles.kt, 2 new tests, Align815Test, defects.json.
# Update 816b-art (3 Dec 2026, local PC session, `claude/smart-art-fallback` - NOT the release line) - consolidated Smart Artwork smoke
- Merged `claude/statusbar-2` 6bcb8760 (D502 Windows CRLF tests; Fixes809Test now 6 / 6 in this checkout on Windows, 703a / 707a 2 / 2).
- QA build `qa-816art-71b94e4` (71b94e44, APK 96fe28b3, pinned `release-qa-71b94e4/`) on the RP Classic, hw34 r38r (HOOKS, LEVEL 1): As designed vs
  Automatic on Tiles / Hero tiles / Hub at x1.0 with real art + two library apps: clashcheck PASS (12 dumps), D500 holds, production unchanged,
  setting restored. Final comparison gallery `docs/qa-evidence/hw-20261203-71b94e4/gallery/` (1.0 MB). D503 suspect (Hero tiles title, both modes).
- Missing artwork default still As designed (`Features.missingArt`); Automatic as the default waits for the owner's gallery approval.
- Files: `tools/qa/builds.json`, `tools/qa/defects.json` (D503), `docs/claude/HARDWARE_QA_QUEUE.md`, the evidence folder. No app code changed.


# Update 816 (3 Dec 2026, local PC session, `claude/statusbar-2`) - D502 (Windows CRLF test portability), D494 re-run, short-name approval
- **D502:** `HomeEditFullText703aTest`, `HomeEditLegendFullText707aTest` and `Fixes809Test` read the source as-is and compare pins that span
  lines with `
`; a Windows checkout (`core.autocrlf=true`) has CRLF, so they failed on Windows only (CI on Linux passed). The read now
  normalises line endings (`.readText().replace("
", "
")`); every pin and assertion is unchanged. Windows: 2 / 2 / 6 PASS (before: 703a and
  707a 1 failure each; Fixes809 failed in the smart-art checkout).
- **D494 (targeted re-run, QA build fb5b600, RP Classic, INJECTED):** still FAIL - Pocket x1.3 crowded 'Continue playing' slides in 82 px of
  243. Cause: the shared WholeChipRow caps every unselected chip at the strip width minus both fades (only the kept chip gets the whole
  strip). Proposed fix (not implemented): a Pocket-only opt-in. Evidence `docs/qa-evidence/hw-20261203-815b/rpc/d494_*`.
- **Owner approval (3 Dec):** a short console name where space is limited, if it respects regional naming and the full name stays available
  elsewhere. Checked: `ConsoleNames.short` gives each key its own region's name; the game panel keeps the full name. Recorded on D498.
- Files: the three tests above, `tools/qa/defects.json`, the 815b evidence README. Nothing in `app/src/main` changed.

# Update 816-art (3 Dec 2026, local PC session, `claude/smart-art-fallback` - NOT the release line) - landscape covers in small tiles; HW-34 performance tools
Owner, 3 Dec: "preserve landscape covers whole inside small square tiles rather than aggressively cropping them. Ensure the composition looks
intentional and does not make the artwork unnecessarily small." Complete HW-34 on the RP Classic (scrolling, memory, background smoothing,
real app icons); verify D497. Smart Artwork stays isolated; Automatic becomes the default only after the owner approves the galleries.

- **The tile band** (`SmartArt.kt` `SmartFill.tileBand`, `SmartArt(tile = true)`; callers: SmartTileArt's cover tile, StyleHomes' square
  cover-only tile, TileHome's cover-only tile): a cover that would lose more than 16 % to a fill now sits in a band that spends that same
  16 % budget (a landscape cover loses only its sides, a portrait one only its foot) and grows towards the tile, edge to edge on its long
  side, with a faint hairline on each long edge over the soft copy. A 16:9 cover in a square tile: a full-width band 67 % of the tile's
  height (bare fit: 56 %; As designed's crop: 56 % of its width cut away). Popups and every other SmartArt caller unchanged (tile = false).
- Merged `claude/statusbar-2` 8abbcbcb (cloud 815 + local 815b + D499) - builds.json / SUMMARY append conflicts kept both sides.
- **QA tools:** `tools/qa/device/hw34perf.sh` + `tools/qa/tools/hw34perfrun.sh` - As designed vs Automatic per layout: rapid selection
  (N x RIGHT then N x LEFT, INJECTED gamepad keys only while the QA app has the focus), `dumpsys gfxinfo` (frames, janky, 50 / 90 / 95 /
  99th percentile) and `dumpsys meminfo` PSS before / after, an end frame + QaClip; the same restore as hw34.sh; production read-only check.
- **Tests:** SmartTileBand816Test (4); with the smart-art suites (SmartArt776 / 779 / 811Robo / 812Robo / Gallery777Robo / Hero780Robo,
  WideCapsules373, DeadArt810Robo, Align815, Fixes815, SettingsJump815Robo) PASS locally.
- **Failed pictures (RP Classic HW-34 on 7e13c9d, art=real):** two cover-only Tiles under Automatic stayed black - their cover link
  failed and SmartArt kept its well up. SmartArt now shows its caller's noArt once its picture fails (every caller); Tiles notes the
  failure (StyleArtFailed) and draws the console's plate + the name, as for a game without art. As designed unchanged.
  SmartArtFailed816RoboTest (fails on 7e13c9d).
- Merged `claude/statusbar-2` 6650000e (Hero tiles title edge, the cloud's Fixes809Test pin).
- **Hardware (RP Classic, QA builds 7e13c9d then f8a54d2, LEVEL 1, HOOKS + INJECTED keys; docs/qa-evidence/hw-20261203-7e13c9d/README.md):**
  D497 verified (wide covers that fill their slot unchanged); the band shows landscape covers whole over the soft copy in Hero tiles / Hub /
  Resume / Spot / Twin showcase (gallery for the owner's approval - the grader's "real art unchanged" rule counts it, exit 1, by design);
  real app icons sharp; the black cover-only Tiles found here = **D500**, fixed in f8a54d2 and verified (r37r); performance 7 layouts x 80
  injected presses: Automatic within noise of As designed, PSS flat within the pass. clashcheck PASS on every run. Production vc81 unchanged.
  NOT TESTED: second screen, physical controller, RP x1.3, KONKR band re-check (the KONKR ran the stabilization build).
- QA tools: hw34.sh / hw34perf.sh no longer lift the launch block at the end (test_qa TestLaunchGuard caught it; 489c rule). Self-tests 322 OK.
- Pins: release-qa-7e13c9d/, release-qa-f8a54d2/ (claude/qa-apk-pins); builds.json qa-816art-7e13c9d / qa-816art-f8a54d2.

# Update 815-art (3 Dec 2026, local PC session, branch `claude/smart-art-fallback` ONLY - not merged, not the release line)
HW-34 on the KONKR (QA build fd70684, LEVEL 1, QA app only, injected intents / hooks - no physical input) and the fix for what it found.
- **HW-34 results (KONKR x1.0, 19 layouts x 4 games - Dolphin and Obtainium (installed apps), Mario Kart 64, Okami - As designed vs
  Automatic, hw34cmp.py):** `art=covers` - Automatic changes the art-less / cover-only tiles on every layout that has them (as designed),
  Grid and Classic's apps unchanged; clashcheck PASS on all 76 Automatic dumps. `art=real` (the QA library as it is) - same picture: only
  art-less and cover-only tiles change; clashcheck PASS 76. `art=wide` (every game a 16:9 picture) - **12 layouts unchanged (48 PASS), 7 FAIL
  (D497):** Arctic, Cinema, Hero tiles, Hub, Resume, Spot, Twin showcase shrank every 16:9 "cover" into a framed box on a soft copy.
  The Hero carousel's ground: under the fixture its backdrop reads the fixture's art (no picture for Dolphin / Obtainium) while the home's
  background layer reads the library's - Automatic's app colour field then covers a picture As designed shows through; a fixture artefact,
  not a real-art change (same model in both modes, HeroCarousel.kt).
- **D497 fix:** `WideCoverRules.mode(w, h, aspect)` + `CoverInWideSlot` (ui/SmartArt.kt): a cover whose measured shape (CoverAspects, noted by
  every presented cover) already fills the slot is drawn filling it, exactly as As designed; landscape pictures may lose up to 45 % (scenery,
  SmartFill.maxCropFor), portrait / square covers 16 % as before. A portrait box in a wide slot is still presented. Until a picture has been
  measured once it is presented as before (one switch per picture per run).
- **QA tools:** `tools/qa/device/hw34.sh` (on-device As designed / Automatic capture: wakes the display, QA app in front or STOP, preview mode +
  Features snapshot, restores the setting, apps, fixture, scale and snapshot), `tools/qa/tools/hw34run.sh` (PC side: guard check, production
  read-only before / after, pull, grade), `tools/qa/tools/hw34cmp.py` (pixel comparison below the status band; `art=wide` must be unchanged,
  covers / none / real reported; clashcheck on the Automatic dumps; `--gallery` in parts under 24 MB).
- **Checked:** local compile + SmartArtRules779Test (new D497 case) and all SmartArt*RoboTest (15 tests) PASS. **Hardware (QA 5c74711 = this
  commit, KONKR):** wide fixture - Arctic / Cinema now unchanged; small square tiles (Resume, Hub, Hero tiles, Spot, Twin showcase) still show a
  landscape cover whole (812-art's 16 % rule - owner decision); covers x1.3 clashcheck only D490. Evidence docs/qa-evidence/hw-20261203-fd70684/
  (galleries ~5 MB each). **NOT TESTED:** RP Classic HW-34, perf on rapid selection, second screen.
- Files: app/src/main/java/com/shelf/launcher/ui/SmartArt.kt, app/src/test/java/com/shelf/launcher/ui/SmartArt779Test.kt, tools/qa/device/hw34.sh,
  tools/qa/tools/hw34run.sh, tools/qa/tools/hw34cmp.py, SUMMARY.md.

# Update 812-art (2 Dec 2026, local session, branch `claude/smart-art-fallback` ONLY - not merged, not the release line)
Owner, 2 Dec: finish the Smart Artwork surfaces (Hub big tile, Dashboard Now playing, Panels, details overlay, screen saver, Tile home,
cover-only hero grounds); attractive icon-based art for Android apps / emulators / utilities in every shape; cover-only games whole on a
matching ground; real art and per-game overrides untouched; a full comparison gallery; As designed stays the default.
- **App artwork:** `AppArtScene` (ui/AppIcons.kt) - one composition per slot shape (wide card, hero, banner, square, portrait, tiny; pure
  `appSceneOf` / `appScenePlace`): the icon's own colour field, light, glow, two faint rings, contact shadow, the sharp icon, the name
  whole where the layout doesn't print it. `AppIconArt` uses it for every shape under Automatic; `StyledAppCapsule` = TV banner or scene.
  Reserved bands (`reserveTop` / `reserveBottom`) keep the icon clear of a clock or a caption; a tile's icon never outgrows the room left.
- **Covers:** `SmartHeroGround` (Cinema, Arctic Fanart, Dashboard Now playing) presents a cover-only game's cover whole beside the words;
  square tiles (StyleArt square path = Hub big tile / Resume / Twin icons, Tile home, SmartTileArt) show it whole over its soft copy
  instead of a 33 % crop; Panels faces (soft ground + SmartTileArt); details banner (`DetailsBannerArt`); screen saver (`saverSlides`:
  cover-only games and apps fill a slideshow with fewer than 24 heroes).
- **No art:** the console plate (Tile home, Dashboard, details banner with the console's logo); apps get their icon scene.
- **Tests:** SmartArt812RoboTest (pure rules; real art 0 px changed on Cinema, Arctic, Dashboard, Hub, Panels, Resume, Magazine, Twin
  showcase, Live, Channel, Spotlight, Tile home, details; saver slides unchanged); SmartArt811 / 776 pass locally now (their test pictures'
  `C:` paths never loaded on Windows - JvmImageDecoding, test only); the other SmartArt tests, RealScans464, CategoryStable394 pass;
  static checks PASS.
- **Gallery:** `docs/qa-evidence/cloud-812-smartart/` (CLOUD RENDER, Robolectric, labelled; synthetic art).
- **Not done:** hardware (HW-34 + these surfaces), the owner's approval, launch animation. Nothing merged.
Files: ui/AppIcons.kt, SmartArt.kt, HeroCarousel.kt, StyleCinema.kt, StyleArctic.kt, StyleDashboard.kt, StylePanels.kt, StyleHomes.kt,
TileHome.kt, GameDetailsOverlay.kt, ScreenSaver.kt, LauncherScreen.kt; tests SmartArt812RoboTest, JvmImageDecoding (+ path fix in
SmartArt776Test, SmartArt811RoboTest, SmartArtGallery777RoboTest); tools/qa/tools/smartart_gallery812.py; docs SMART_ART_776.md, checklist.

# Update 811-art (2 Dec 2026, cloud session, branch `claude/smart-art-fallback` ONLY - not v0.7.1, not the 810 QA build)
Owner, 2 Dec: while build 810 is on hardware, recover and audit `claude/smart-art-fallback` (47 commits, galleries, approved designs,
unfinished requirements) and continue the fallback artwork for wide capsules, hero cards, banners, Android app icons and coverless
entries - isolated from the release branch, reusing what exists, performance first, real retail covers preserved.
- **Audit:** 39 of the 47 commits are PR #24's own line, 8 are Smart Artwork (776-780 + HW-34 packet); owner decisions kept (As designed
  default, Automatic opt-in, real art / scans / overrides untouched). Details and a coverage table: `docs/claude/SMART_ART_776.md` "811".
- **Merged the 810 release line into the branch:** StyleArt combines 777-779 with 810 (failed-picture memo, name-beside, showPlate); the
  card path's plate moved into 809's no-art branch.
- **New shared pieces (ui/SmartArt.kt):** `SmartTileArt` and `SmartBackdrop` (+ pure `smartTileChoice`) - the layout's own drawing under
  As designed and for any real picture; presented covers, styled app cards and console plates for the rest under Automatic.
- **Applied (Automatic):** Cinema and Arctic tiles + hero ground, the game window banner, Magazine's cover page, Twin showcase's top screen;
  811b: every coverless tile / card / list thumbnail in the style homes (StyleArt) and Night's rows + preview stand on the console plate under
  their name - one look across tiles, cards and lists (TwinTileNames418 pin follows the moved line).
- **Tests:** SmartArt811RoboTest (real art pixel-identical in all four layouts, artless improved; animations off, stable captures);
  the existing SmartArt tests, BadgeLane676, RealScans464, CategoryStable394 and the 810 set pass on the branch; static strict PASS.
- **Gallery:** `docs/qa-evidence/cloud-811-smartart/` (CLOUD RENDER).
- **Not done:** HW-34 (hardware), the owner's side-by-side approval, cover-only hero grounds, Hub / Dashboard / Panels /
  details overlay / screen saver. Nothing merged into the release line.
Files: ui/SmartArt.kt, StyleCinema.kt, StyleArctic.kt, GameWindowBanner.kt, StyleMagazine.kt, TwinShowcase.kt, StyleHomes.kt (merge);
test SmartArt811RoboTest; docs SMART_ART_776.md, VOLTCAP_COMPLETION_CHECKLIST.md, cloud-811-smartart.
# Update 815c (3 Dec 2026, local PC session, `claude/statusbar-2`) - D501 (strip glide held back by a growing tab), aligncheck knows Channel
- **D501 (regression from 815b's D498 fix):** `WholeChipRow.kt` - the scroll effect was keyed on the kept chip's width; a selected tab
  that grows over several frames (Library 'All' gaining its game count) restarted it every frame and cancelled the glide, so 'All' stayed
  off screen ~0.5-1 s after L2 on the RP Classic (814 had it whole at 0.5 s). Now the width is followed inside one run: aim, then re-aim
  after each new width (sequential - never cancels the glide). D498's whole-strip kept chip unchanged. **StripGrow815bRoboTest** fails on
  6650000 and passes; Align815Test pin updated; strip / chip suites (13, 90 tests) and static checks PASS.
- **aligncheck.py:** a Channel home (dump homeLayout CHAN) is reported DELIBERATE - the owner's kept centred grid (3 Dec) - never PASS,
  never graded; every other layout as before. test_qa TestAligncheckEdges815 + 1 (323 OK).
- **Hardware on 6650000 (QA, LEVEL 1; docs/qa-evidence/hw-20261203-815b/README.md):** KONKR + RP Classic aligncheck PASS (Hero tiles
  0-1.5 dp, Hub / Bar / Classic / Live / Resume 0-1 dp); RP clashcheck 14 -> 1 and homecut 8 -> 1 FAIL vs 812 (the rest D492 grader cases).
- **Hardware on fb5b600 (QA build qa-815c-fb5b600):** D501 verified - RP Classic strip812 Library L2 x22 PASS (6650000 FAIL), the settle
  check identical to the 814 baseline, KONKR whole at 0.5 s. D485 / D486 (KONKR, 8abbcbc), D456 / D491 / D498 (RP Classic) verified.
  Pinned release-qa-fb5b600/; builds.json qa-815-8abbcbc, qa-815b-6650000, qa-815c-fb5b600. NOT TESTED: Thor, physical controller, all2.
- Files: `app/src/main/java/com/shelf/launcher/ui/WholeChipRow.kt`, tests `StripGrow815bRoboTest.kt`, `Align815Test.kt`;
  `tools/qa/tools/aligncheck.py`, `tools/qa/selftest/test_qa.py`, `tools/qa/defects.json`.

# Update 815b (3 Dec 2026, local PC session, `claude/statusbar-2`) - D486 root cause, D496 Hub / Bar / Hero tiles, D498 shared strip; merged with the cloud 815
Owner, 3 Dec: the Classic alignment approved; the same principle for Hub, Bar and Hero tiles (Channel's centred grid stays); D498 the selected
chip readable at every scale; consolidate D485 / D486 / D456 / D491 / D496 / D498. No new features, no redesign.
This session and the cloud session both fixed D485 / D456 / D491 / D498 in parallel. The merge keeps the cloud's D485 (the heading hands the
focus DOWN), D456 and D491 code, and adds what only this session had:

- **D486 Settings DOWN jumps to the top - root cause** (`AccessoryStatus.kt`, `StatusBar2Settings.kt`; the cloud could not reproduce it):
  diagnosed on the KONKR (QA, INJECTED) - the Status Bar 2.0 preview draws the REAL accessory chip (a USB pad) as a focusable, clickable
  target between 'Hidden' and 'Bring in a notification'; the 2D search failed past it and Compose's View-interop fallback
  (`moveFocusInChildren`) wrapped the focus to the window's top. `LocalStatusPreview` makes the preview's chips neither focusable nor
  clickable. SettingsJump815RoboTest.downPassesOverAPreviewsControllerChip_D486.
- **D485 setting rows** (`SettingsDialog.kt` RowChoice, `StyleHomeSettings.kt` StyleChoice): label + choices sit inside the jump anchor, so a
  hit on a row's label finds its first choice directly (the cloud's heading hand-off covers SectionLabel headings).
- **D498 shared strip** (`WholeChipRow.kt`): the selected chip may take the whole strip width (others keep the fade cap) and the fades
  narrow to what it leaves (`StripScroll.keptFade`). Without it the cloud's Pocket Quest rule measured the name against room the strip then
  took away again; together the full name stands whole where it fits, the console's short name only where it cannot.
- **D496 alignment, Hub / Bar / Hero tiles** (`HomeEdit.kt` MovableWidget `defaultLeftRootPx`, `HomeInset.kt` `categoryTitleEdgePx`,
  `LauncherScreen.kt`, `StyleConsoleHomes.kt`, `StyleIconBar.kt`, `StyleHeroTiles.kt`):
  - Hub: the category title's default place moves sideways onto the content's left edge (the layout's registered 'top' part); a title the
    user moved keeps its place. The tile strip's 2 dp start pad is gone.
  - Bar: one `BAR_EDGE` (2 dp) for the tab, the tiles and the title column (was 6 dp on the title).
  - Hero tiles: `ContinuousGrid(restEdge)` + `gridSpread()` spread the grid so the resting (0.84) frames meet the panel's edges; the gap
    never drops below the design gap. Channel's centred grid unchanged.
  - QA: `alignEdgeTag()` semantics + QaClip "edges"; `aligncheck.py` grades a tagged pill / tile frame at its own edge.
  - **Hero tiles title (KONKR 815b hardware, aligncheck x1.3: pill 16 px, panel + tiles 20 px = 2.7 dp):** the title's default place takes the
    panel's edge too (`contentEdge()` / `contentEdgeId()` in HomeInset.kt - an `edge:` key, so the title never steps out of the panel it sits on).
    Align815Test.theHeroTilesTitleTakesThePanelsEdgeWithoutAvoidingIt_D496.
- **Tests:** Align815Test (D491 pure, D498 strip, D496 grid), SettingsJump815RoboTest (D485 with the cloud behaviour, D486), test_qa
  TestAligncheckEdges815; TileRowsTest pin (MovableWidget's `f` became `fBase`, same order).
- **D499 TestCiWatchdog673 on Windows (investigated separately, nothing suppressed):** `tools/ci/watchdog.py` crashed on its first poll
  (`os.getloadavg` does not exist on Windows; the AttributeError passed `except OSError`) and left the watched command running with
  the inherited pipes, so the test timed out. No load average now counts as 0 (as meminfo / biggest already do off Linux); `stop()` without
  process groups ends the tree with `taskkill /T /F`. TestCiWatchdog673 4 / 4 PASS on Windows; the Linux path is unchanged.
- **Copy:** cloud workflow - edits are in `app/` directly.
- **NOT TESTED yet:** hardware (KONKR / RP Classic) - the pinned QA build of this merge follows.

# Update 815 (3 Dec 2026, cloud session, `claude/statusbar-2`) - the app findings of the 812 hardware re-run
On top of 814 (the local session's Classic content inset, D495). The local session logged the 812 re-run (D490-D494, hw_812 notes) and
keeps D495 / D496 (alignment) and the QA-infra items (D492 grader, D493 sb2run). This update takes the app defects:
- **D491 a failed picture's name twice (Live / Channel / Hub):** `nameOnPicture` asks what StyleArt asks - no link, or a link that failed
  (`pictureMissing`). Render test `DeadArt810RoboTest.aFailedPictureNeverShowsItsNameTwice`.
- **D485 search pick leaves the focus on the back arrow:** reproduced on the REAL Settings window in the cloud - the entry's anchor was a
  heading ('Alignment') with nothing to focus. A heading becomes a focus stop for that moment only and hands the focus DOWN ('As designed').
- **D456 % lost in the KONKR x1.3 reveal:** under 520 dp the Volt gauge hid it at once; now it stays until the search icon and pads go.
- **D498 (814-HW) Pocket Quest selected chip cut at x1.3:** a console name that can't stand whole in its tab at the strip's real height
  takes the console's short name (shared FullTextOrShort rule).
- **D490 Timeline 'Never played' slid:** the shared short-label rule (FitText). **D494 Pocket tab slid at x1.3 crowded:** tabs take their
  own width in the scrolling strip (`pqTabTextMax`), not update 456's cap.
- **D486** still not reproduced: the real window, the search-pick path, four sizes - DOWN from 'Hidden' always goes to the control below.
- Tests: Fixes815Test, SettingsExtras486RoboTest (real window: D485 + D486 at four sizes), DeadArt810 (+D491 - fails on the old rule);
  pins PqTabs456Test. Full suite 5 478 / 5 478 (before the D498 change; its tests + the strip / plate suites re-run: 52 / 52), static strict PASS.
  NOT TESTED on hardware (needs a QA build with 814 + 815).
- Files: `app/src/main/java/com/shelf/launcher/ui/` StyleHomes, HomeChrome, SettingsJump, StyleTimelineHistory, StylePocketQuest; tests
  above; `tools/qa/defects.json`.

# Update 814 (3 Dec 2026, local PC session, `claude/statusbar-2`) - Classic: one shared content inset (D495) + the 812 hardware findings logged
Owner, 3 Dec (screenshot of the Classic / Voltcap row): the title, metadata, Play button, category strip and game row don't share one
horizontal alignment - fix it with a shared content inset, not independent paddings; same right margin for controls / platform labels;
the same breathing room round the strip; focus frames and scaling accounted for; natural scrolling kept; audit the other layouts (x1.0 / x1.3).
Not a redesign.

- **Measured first (812 QaClip, KONKR x1.0, density 1.5):** title 24 px, 'All' pill 12 px, focused first card 9 px; x1.3 28 / ~14 / 10 px;
  RP Classic 32 / ~18 / 12 px. The strip sat on the card's focus frame (0 dp below, ~6 dp above). Three paddings: the game header
  16 / 24 dp (LauncherScreen HomeHeaderBlock), `dockTextStart()` = max(card gap, 8 dp), GameDock's left end max(gap, 6 dp) / 0 dp unframed.
- **Fix - `ui/HomeInset.kt` (new):** `HomeInset.inset(screenWidthDp)` = 16 dp under 700 dp, else 24 dp (the header's own values, so the text
  column keeps its place) and `HomeInset.stripGap` = 8 dp. Read by the header's side padding, `dockTextStart()` (strip start, category label,
  name line, info panel - every caller is the Classic family), GameDock's left-end `focusX` (framed or not) and the strip's right margin
  (`PlatformFilterRow` endPadding). The strip: 8 dp above (was 6) and 8 dp + the user's Game row > Spacing below (was the spacing alone,
  0 dp at Tight). The card's focus frame is drawn inside the card (Modifier.border) and no card or pill scales on focus, so the card's edge
  is the visible edge; the glow reaches outward into the inset. The row and the strip still scroll edge to edge (the game before peeks
  into the inset as the row slides). Carousel / centred focus unchanged.
- **Audit (D496) - new grader `tools/qa/tools/aligncheck.py`** (text column vs first card; 3-14 dp = near miss FAIL, more = deliberate
  SKIP), run on all 812 dumps and checked by eye: the same issue in Hub (category pill ~18 dp left of the content), Hero tiles (panel +
  pill / grid / title on three edges) and Bar (~3 dp); Live, Resume, Library aligned; Channel (centred grid) and Pocket (pixel frame) are
  other structures. Left for a per-layout follow-up on HomeInset (not in this change).
- **812 hardware re-run (R0d) logged:** D490-D494 new (Timeline 'Never played' short marquee; D491 no-art name twice when the picture
  FAILED to load - nameOnPicture ignores StyleArtFailed; D492 grader false positives on stacked / edge tiles; D493 sb2run's py launcher
  crashed Git Bash; D494 Pocket crowded tab), `hw_812` notes on D445 / D452 / D455 / D456 / D459 / D464 / D465 / D467 / D477 / D485 (FAIL) /
  D486. Evidence README follows with the RP Classic interaction checks.
- **Checked:** `:app:compileDebugKotlin` (local, Windows, VOLTCAP_CLOUD=1, no Discord SDK) BUILD SUCCESSFUL; `HomeInset814Test` 2/2 (its
  source checks fail on the 812 code), `CategoryStable394Test` 6/6; QA self-tests incl. the new `TestAligncheck814`.
  **Hardware (same day, QA APK fb4376f = this commit, 3f1f63e4, pinned `release-qa-fb4376f/`; KONKR + RP Classic, LEVEL 1, HOOKS stills):**
  aligncheck Classic KONKR 10.0 / 12.0 / 12.0 dp -> **0.0 / 0.0 / 0.0** (x1.0 / x1.3 / crowded), RP Classic 10.0 / 11.5 / 11.5 -> **0.0**;
  clashcheck / homecut / statuscheck as on 812 (only the known D490 / D491 / D492). RP Classic interaction checks on this build (INJECTED):
  D488 wrap PASS (longest frame 37-91 ms, was 433), D489 PASS, D475 Library / Settings strips PASS; **D498 new** (Pocket Quest x1.3: the
  selected 'Sega Mega Drive / Genesis' chip cut, 253 of 393 px); D456 Arcade still drops the % on the reveal (Bar keeps it). D473 / D487
  PASS by eye. Evidence `docs/qa-evidence/hw-20261203-529913e/README.md`. NOT TESTED: Thor, physical controller, CI Verify's full suite.
- Files: `app/src/main/java/com/shelf/launcher/ui/HomeInset.kt` (new), `GameDock.kt`, `LauncherScreen.kt`, `HomeChrome.kt`,
  `app/src/test/java/com/shelf/launcher/ui/HomeInset814Test.kt` (new), `tools/qa/tools/aligncheck.py` (new), `tools/qa/selftest/test_qa.py`,
  `tools/qa/defects.json`, `SUMMARY.md`.

# Update 812 (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - the 810 hardware findings: shared layout rules, not patches
Owner, 2 Dec, after the 810 re-run (evidence `docs/qa-evidence/hw-20261202-14897f7/`, D476-D489): too many repeated text / position / focus
regressions - fix the shared constraints. Selected categories always whole; selection and games in sync while scrolling / wrapping; room for
the status bar and the layout's own controls before titles; never one label drawn twice; readable text and whole controls at both scales;
Settings previews = the home; predictable D-pad in chip rows / cards / search; battery % before RA points everywhere; D480 approved;
Pocket's typography kept; QA-only defects separate; reproduce in the cloud and look at the frames before an APK; one pinned QA build;
no merge, no release. Details per defect: `tools/qa/defects.json` `audit_812`.

**Shared rules (one cause, many places)**
- **One label per thing (D477, D459):** the parts layer draws the Category name part only where the layout doesn't name the category itself
  (`categoryPartDrawn`) - Resume had both since update 204's part + 810's own title. Cover details now reserves its own category line ABOVE
  its title (the floating title stays away) instead of two parts dodging each other's rectangles.
- **Text that would slide (Resume / Pocket 'Achievements', short labels):** with larger text FitText may step under its floor, never under
  115 % of x1.0's size (`largeTextFloor`); a short label (<= 12 letters) a few % too wide is condensed a little (>= 0.85) instead of sliding.
- **Whole names on no-art tiles (D445, RP Classic 'The Legend Of Zelda Ocarina Of Time'):** FullText's still form condenses until the WHOLE
  text fits its lines, not only its longest word (`stillLinesK`); plates count lines by measuring them; tiny plates 2 / 1 dp margins, 1.1 em,
  up to 5 lines, condense floor 0.6. Cloud plate rule (every style layout x KONKR / RP Classic x 1.0 / 1.3 / display-only 1.3): 29 -> 0 cut.
- **Pocket screens (D464 / D465 / D481):** one pocket line steps down (>= 80 %) in its dots until it fits instead of sliding - footer
  'No music playing', the ribbon's date + time, 'Achievements'. The dot typography stays.
- **Category strips (D488, D489, D466):** a long way (a wrap, a jump) snaps the strip in the same frame, a near step glides; the kept tab
  follows the selection in the same frame. Live tiles: the previous word only gets the room the selected word leaves. Pocket Quest: a
  selected tab too wide drops its stop icon and tightens.
- **Status cluster (D456):** one rule for both forms - the RA points never show without the battery % (the Volt gauge's compact rule had
  dropped the % one level before the points in the whole-bar reveal).
- **Chip rows and search (D455, D485):** ChipFlow's exit rule is the group's own (it sat after `focusGroup()` and applied to nothing - found
  by reproducing it); LEFT / RIGHT keep to a chip's own line in a wrapped row. A search jump asks for the focus until it is inside the result.
- **Previews = the home (D452):** the Voltcap row publishes what it draws (name line or not, where); the Alignment preview shows that.

**Per layout:** D469 Hero side list still (the big title shows the name); D484 Dashboard Now playing keeps the name at every height; D487
Pocket camera 'CAMERA' where 'POCKET CAMERA' doesn't fit; D473 Memory card's points in the header's ink.

**Graders (QA-only, separate):** D478 clashcheck - the same words twice on one line (fails exactly the 810 Resume frames); D479 - a fanned
card's cut text under the lit card is not a clash; D482 deliberate (hook artefact). Self-tests 320 OK.

**Cloud reproduction before the APK (CLOUD RENDER / INJECTED - not hardware)**
- PlateRule809RoboTest + the Zelda name + display-only x1.3 (failed: 29 cut; passes). Strips812RoboTest: wrap and rapid R2 / L2, the selected
  tab whole within 2 frames. SettingsFocus812RoboTest: the Extras chips with injected D-pad keys - RIGHT left the card on 810 exactly as on the
  KONKR (fails on 810, passes on 812). Fixes812Test: every rule above (pure + where it is used).
- Gallery `docs/qa-evidence/cloud-812-gallery/` (x1.0 / x1.3 / crowded) reviewed by Claude - notes there. Found in that review and fixed
  before the build: Pocket camera's console line ended in '...' at x1.3 (FitText's last resort) - now the short name ('SNES') where the
  official one doesn't fit two lines.

**Not fixed / not claimed**
- D486 (Extras DOWN to the search box) NOT reproduced in the cloud - the shared pieces behave; hardware re-run decides.
- D488's 433 ms frame beside the old panel - not the strip; needs a hardware frame profile.
- D483 TV room art - an owner decision (an original image; side-by-side first).
- Physical controller checks: NOT TESTED (cloud keys are INJECTED).

Files: `app/src/main/java/com/shelf/launcher/ui/` LauncherScreen, StyleCoverDetails, StyleConsoleHomes, FitText, StyleHomes, PocketClassic,
StyleDashboard, StylePocketCamera, HeroCarousel, WholeChipRow, StyleLiveTiles, StylePocketQuest, HomeChrome, StatusLooks, DialogChrome,
SettingsJump, TextAlignPrefs, GameDock, SettingsDialog; tests Fixes812Test, Strips812RoboTest, SettingsFocus812RoboTest, PlateRule809RoboTest
(+ Zelda, display-only x1.3), ChanPlateOneLine678rTest (pin); `tools/qa/tools/clashcheck.py`, `tools/qa/selftest/test_qa.py`,
`tools/qa/defects.json`.

# Update 811-HW (2 Dec 2026, local PC session, `claude/statusbar-2`) - R0c hardware re-run of the 810 build (14897f7), galleries
Owner: install the pinned 810 QA APK on the KONKR and RP Classic only, test D457-D475 and the open defects, the Settings / Library strips
(D-pad, touch, focus), every affected layout at x1.0 / x1.3 / crowded, Pocket text readable, owner checks by automation, full-resolution
galleries, Claude's own look at the frames; no merge, no release.
- **Build:** APK SHA-256 23125c6d... = ledger qa-810-14897f7; QA app only; production vc81 unchanged on both (read-only check).
- **Results** (details: `docs/qa-evidence/hw-20261202-14897f7/README.md`; HW-41 R0c in docs/claude/HARDWARE_QA_QUEUE.md): fixed on hardware
  D457 D458 D460 D461 D463 D468 D470 D471 D472 D475 D448 D453 D454, '+N' counters gone everywhere; still failing D459, D467 (-> regression
  D477), D473 Memory card, D452, D455, D445 (RP Classic Bar), D456 reveal; partly D464 / D465 / D466 / D469. New defects D476-D489.
- **Tools:** `tools/qa/tools/ownerauto.py` hw32 compares the value, not the dump's type prefix ("s:CENTER", D476) + selftest case (fails on
  the old code). Working scripts (strips, swipes, first press, wrap recording, galleries) copied to the evidence `scripts/`.
- **Galleries:** five self-contained HTML files (affected / indirect per device, interactions), every frame embedded at full pixel size,
  808 before / 810 after, grader lines + Claude notes - branch `claude/qa-gallery-14897f7` (`galleries/`), hashes in the evidence folder.
- **Not tested:** physical controller (all input INJECTED / HOOKS), badges (no two-badge tile), Thor / Flip 2 / Odin, KONKR popup gate
  (unchanged since 808). Selftest: the hw32 case passes; the full suite has 2 Windows-only errors in untouched tools (badgecheck stdout,
  watchdog timeout).
- **Copy:** nothing for the app (QA tooling + docs only): `tools/qa/tools/ownerauto.py`, `tools/qa/selftest/test_qa.py`, `tools/qa/defects.json`.

# Update 810 (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - the D457-D475 batch and the open defects, shared fixes first
Owner, 2 Dec: the complete D457-D475 list and the remaining defects; fix the shared component where several layouts share a cause; natural
horizontal scrolling for category strips (Settings, Library ...) instead of '+N' counters; coverless vs art, long vs short names, selected vs
not, small screens / x1.3, crowded bars, controller + touch, each layout's identity; tests that fail before and pass after; one consolidated QA
APK and a gallery (x1.0, x1.3, crowded); no merge, no release; Status Bar 2.0 stays the only bar; AutoTDP separate.
Details per defect: `tools/qa/defects.json` `audit_810`.

**Shared fixes (one cause, many layouts)**
- **Category strips (D475, D472, D462, D466):** `WholeChipRow` rewritten as the one scrolling strip - every tab laid out at its own width,
  the D-pad keeps the focused tab whole (`StripScroll.target`), touch swipes it, soft edge fades, no '+N' counters, no hidden tabs. Settings,
  Library, Pocket Quest, Stacks' tools, Spotlight's icons, Live tiles (right-edge fade, counter gone) and the rest of its callers.
- **Top rows vs the status cluster (D457 Hub, D458 Stacks, D459 Cover details, D462 Spotlight, D467 Resume):** `clearOfStatus()` /
  `keepPartsClear()` on each layout's own top row; new `clearOfStatusOrBelow(minRoom)` (D471 Timeline): a header stays beside the cluster only
  while the room left holds its readable minimum, else it starts under the cluster at full width.
- **Pictures that fail to load (D451 Dashboard Fill, D469 Hero RP Classic, Night previews):** `StyleArtFailed` - a failed link is remembered
  (5 min, observable); StyleArt's square / wide and card paths, Night's preview + rows, Hero's / Spotlight's logos and the RA logo part show the
  name / title instead of a blank tile. Root cause of D451 (badge only, no name, focused or not) and D469 (the 54 dp gap with no title).
- **Duplicate names (D463):** `StyleCtx.nameOnPicture` - a caption repeating a no-art tile's own plate is left out (Channel, Hub, Live tiles);
  Twin showcase's no-art background draws no second plate.
- **Tiny no-art tiles (D445 rest):** the tiny plate condenses to 0.66 and at x1.3 its floor steps under 7.5 sp to no less than 115 % of x1.0's
  on-screen size (`NAME_PLATE_TINY_CONDENSE`, `tinyPlateMin`). Cloud plate rule: 653 plates, 0 cut (was 8: 'WWE SmackDown', 'Kirby
  Superstar', 'Pokemon Emerald', 'Shadow Of The Colossus', 'Spyro: Enter the Dragonfly' on Bar / Circuit at 40-50 dp).
- **Pocket text at x1.3 (D464 Pocket classic, D465 Pocket ribbon):** root cause `PocketScope.sp(dots)` converted at text scale 1 - every label
  was drawn 1.3x in boxes measured in dots. The pocket screen's text now grows with the screen like its boxes, pixel font and icons.
- **No '…' in names (D469):** `ScrollingName` (Hero's side list and its other callers) never ends in an ellipsis: lines that don't hold an
  unfocused name take FullText's still form; the focused one slides whole as before.
- **Contrast on light bars (D473):** `statusGround` / `statusReadable` - the RA points (4.5:1) and the trophy's gold (3:1) move in lightness only
  against what the bar's type is read on; the trophy count takes the bar's ink. Looks that already read are unchanged.
- **Accent chips (D454, D455):** shared `Chip` / `focusRing(filled)` - the Volt focus on an accent chip is the two-tone ring; `ChipFlow` keeps
  RIGHT on a row's last chip (LEFT / UP / DOWN unchanged).

**Layout-specific (no shared cause found)**
- D460 Airy: the name keeps clear of the preview panel (`airyNameWidth`). D461 Disc Station: controls size to the row, Play pill >= 34 dp.
- D467 Resume: the console card leaves its icon out when the title's word can't fit beside it (`wideCardKeepsIcon`); the category title is the
  layout's own part. D468 Circuit: Settings / Details as wide as 'SETTINGS' needs (`circuitButtonsWidth`).
- D469 Hero: the console line uses the short name when the official one doesn't fit (`FullTextOrShort`).
- D470 Night: the tags take 10 dp sides when needed (`nightTagPad`); the preview's no-art name stays inside the 12 % slant.
- D452 Alignment preview: shows what Classic draws (no name line with names inside a wide focused card - the banner, left) and says why.
- D453 Settings search: 'Alignment: game & app names' and 'Alignment: category row'.
- D456 status levels: the RA points go before the battery percentage (points at level 2, percentage at 5).

**Graders (D474) - would have caught this round**
- `statuscheck.py`: texts count by where they are SHOWN (hidden / paged / off-screen words are not the cluster's - D472 / D410 false FAIL);
  decorative texts (`QaClip.Decor`, Night's approved watermark - D411) are never a collision.
- New `clashcheck.py` (run by `sb2run.sh`): a layout control under the status cluster; the same words shown twice within 24 dp; a control
  narrower than its label; a short label (<= 12 chars) or a box under 40 % of its text sliding.
- Dump fields: texts carry `decor` and `slides`. The Hub's icons and Case stacks' tools are buttons to accessibility and the dump
  (their tap as a semantics click) - clashcheck can see them beside the cluster; Circuit's silkscreen 'U20' labels are decoration.
- **Proven on the real 808 hardware dumps** (336 of `docs/qa-evidence/hw-20261202-8baf13a/`): clashcheck FAILs exactly where the owner saw
  D459, D462, D463 (Channel, Hub, Live, Twin showcase - and Magazine, which the review missed), D465, D466, D468, D470, D471; self-test
  `test_the_808_dumps_fail_where_the_owner_saw_it`. Tuned on those dumps so by-design cases stay out: a caption under a tile and a layout's
  title area (not duplicates), names in a scrolling grid (faded at rest, D405), turned cards, line boxes touching by a few px, the owner's
  by-design marquees (Terminal path / 'Directory of', Hero / Cinema console names). D457 / D458 / D461 were invisible to the dumps (no
  click semantics / no text) - D457 / D458 now visible; D461 stays with the cloud audit.
- Found by the new grader and fixed: Magazine's product shot repeated the headline's name (`StyleArt(showPlate = false)`); Arcade's
  console line slid 'SUPER NINTENDO ENTERTAINMENT SYSTEM' in 220 px of 700 (short name where it doesn't fit, Night's rule); Library's stat
  value 'Never played' slid at x1.3 (two whole-word lines); Card binder's console line ran into the card number (a gap).

**Gallery round (the cloud gallery of every affected layout, x1.0 / x1.3 / x1.3 crowded, reviewed before the build)**
- Found and fixed before any hardware time:
  - Cover details: the 810 head clearing crushed it - `clearOfStatus` assumes a row that spans the screen. New shared
    `clearOfStatusWhereItMeets(minRoom)`: clears only what really meets the cluster, from where the block sits.
  - Hub: icons ran into the profile and were cut - now the shared strip.
  - Spotlight menu icons shrank to dots at x1.3 crowded - spread while each share holds an icon (`spotIconsSpread`), else the strip.
  - Resume's title 'All g' at x1.3 crowded - `clearOfStatusOrBelow`.
  - Night 'SNES' still lost a letter to the tag's slant - 18 dp sides kept, both tags step down to >= 10 sp, measured in the drawn style
    (`nightTagSize`).
  - Twin desk: a gap before '2 / 6'.
  - Focused console lines that slid 'Super Nintendo Entertainment System' at x1.3 now use the short name where the official one doesn't
    fit (`FullTextOrShort`): Library panel, Magazine page, Disc Station, Circuit readout (a plain `Text` that CUT the name - rule 11),
    Twin desk, Hero.
  - Library narrow stat line: the value takes its own line when it doesn't fit beside the label.
- Pocket classic / ribbon at x1.3: whole labels, clock, calendar (the D464 / D465 root-cause fix) - confirmed in the renders.
- Known harness limits: Hero and Cards render incomplete in this Robolectric harness (not style homes) - they need the hardware run.

**Gallery:** `docs/qa-evidence/cloud-810-gallery/` (6 sheets, CLOUD RENDER).

**Tests (fail before, pass after)**
- `DeadArt810RoboTest` (D451: Dashboard + Bar, every cover a missing file - FAILED on 809 with no plate names, passes now).
- `PlateRule809RoboTest` with the 806 / 808 names: 8 cut -> 0. `ChipStrip810RoboTest` (no '+', chips unsqueezed, focused chip whole, swipe).
- `StatusAudit790RoboTest` now finds layout controls under the cluster (failed on Hub / Spotlight before the fixes).
- `Fixes810Test` (pure + source pins for every item above). Pins updated: CubeFacet676iTest (status levels).
- QA self-tests: `TestStatusCheck810`, `TestClashCheck810` (with the real 808 dumps) - 317 OK. Full unit suite: 5447 tests; its 4 failures were stale pins of replaced code (TwinDeskFullText695a, Batch480 roomMax) and the frame-step rule in two new tests (RoboFramesApply529) - updated, those classes pass; static checks strict PASS; guard 101 OK.

**Not tested / owner decisions**
- Physical controller checks (D455 RIGHT, strip D-pad scrolling): NOT TESTED - hardware re-run (injected keys are labelled INJECTED).
- Pocket's text no longer grows with the text-size setting inside the pocket screen (it grows with the screen) - owner may prefer otherwise.
- Night KONKR: MAKER stays one scroll away (809 note) - unchanged.
- clashcheck is new: its first hardware run may report pre-existing cases outside this batch - triage them, don't read them as regressions.

Files: `app/src/main/java/com/shelf/launcher/ui/` WholeChipRow, StyleLiveTiles, StylePocketQuest, StyleConsoleHomes, StyleMagazine, StyleArcade, StyleLibrary, StyleCardBinder, StyleCaseStacks,
StacksArch, StyleSpotlight, StyleCoverDetails, StyleDiscStation, StyleAiryHome, StyleHomes, TwinShowcase, FitText, StyleArtRequests,
Motion, HeroCarousel, HomeParts, ScrollingName, PocketShared, StyleCircuit, StyleNightMenu, StyleTimeline, StatusLooks, HomeChrome, TwinDesk, StyleDiscStation,
SettingsDialog, SettingsIndex, TextAlignPrefs, DialogChrome, QaClip; tests above; `tools/qa/tools/` statuscheck.py, clashcheck.py (new),
sb2run.sh; `tools/qa/selftest/test_qa.py`; `tools/qa/defects.json`.

# Update 809 (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - the R0 findings resolved to the owner's rules; D410 / D411 sheets; owner checks automated
Owner, 2 Dec: Status Bar 2.0 stays the permanent replacement (no legacy bar, no preview toggle); resolve D445-D450 to the stated rules;
D410 / D411 comparison screenshots before any design change; investigate related layouts; one pinned QA APK for a short KONKR + RP Classic
re-run; automate the owner checks where possible (never claim a physical-controller PASS); coordinate with the local session via GitHub.
Built on the 808 code; the local session's 808 hardware run (809-HW below) came in while this was being written - its D448 FAIL (cut 18 px) and the RP Classic Bar 'WWE SmackDown' case are handled in the follow-up below. 808's D445 grader rule and D448 give-way are withdrawn. Details: defects.json `audit_809`.
- **D450 (status bar tap target):** `statusTouchArea` - the controller chip's (and search's / the bell's) tap and focus node is >= 24 x 24 dp,
  centred, while the bar lays the piece out at its own size: the bar's height, the pieces' places, the chip, its focus ring and ripple don't
  change (808's `heightIn` grew them). Every 807 dump swept: the accessory chip was the only control under 24 dp.
- **D446 (Green core header) - root cause:** not a regression of 806. The 803 dump marks the same header text as sliding too; homecut read the
  moving text's unclipped 172 px box there and the 159 px clip on 806. Fix: 10 sp floor + spacing to 0 (808), then the category alone, then
  the console's short name ("GBA") before any slide (`TrackedFitText` `shortest`).
- **D445 (no-art names) - the owner's rule, consistently:** homecut accepts a faded plate only on the SELECTED tile with the same name whole
  in a dedicated title area (QaClip.Title) within 24 dp (Bar's name pill, marked - unchanged on screen); 808's "whole anywhere" is gone.
  Everything else gets room: 808's rule now also reaches StyleArt's card path (Library's cards faded under the badge band) and tiles without a
  band; a picture too small for any readable name whose own whole title is beside it (Twin desk rows, Library's panel) shows no name text.
  `PlateRule809RoboTest`: every style home, KONKR + RP Classic, x1.0 + x1.3, the long name selected - 543 plates, 0 cut.
- **D449 (Arcade tube) - reproduced, not an app overlap:** `ArcadeTube809RoboTest` reproduces readcheck's straight-box overlap at RP Classic
  x1.3 (and x1.0, KONKR x1.0), but in the screen face's own coordinates the two lines never cross; the render agrees. No app change; 808's
  tilted marking stays (readcheck WARN) and the test fails if the drawn lines ever cross.
- **D448 (Storage save line) - preserved:** it stays under the menu where it fits, else moves under the name plate (the picture gives way);
  never left out. `WinFacts809RoboTest` incl. two stress screens: in view on every one.
- **D447 (Night MAKER):** facts stack per row only where they must (`nightRowStacks`), so short values sit beside their label; 808's whole-row
  end of the panel stays. Cloud: RP Classic x1.3 - MAKER with its value in view; KONKR x1.3 - one scroll away in the panel's scroll list,
  never split from its value. **Owner decision:** must MAKER be in view at rest on the KONKR (that needs a different panel layout)?
- **D410 / D411:** comparison sheets sent (HARDWARE frames of build 794 + the 806 statuscheck boxes): Library x1.0's "covered" words are
  folded tabs (not drawn); Night's picture sits on the faint "ALL" watermark. No design change. New `cmpsheet.py` (+ `--run`, sb2run `cmp410`)
  makes the same sheets from any run's stills - the x1.3 one from the 806 PNGs on the PC.
- **Owner checks automated (sb2run `owner`):** D252 - INJECTED touch on an empty spot + one D-pad press, graded from the dumps
  (`ownerauto.py d252`); HW-32 - alignment kept across a restart (HOOKS). Reported as INJECTED / HOOKS, never physical. Still the owner's
  (physical): HW-41 reveal on a controller connect, the hotkey on a pad, the Settings card with a pad; D67 big logo.
- **Tests:** new `PlateRule809RoboTest`, `ArcadeTube809RoboTest`, `WinFacts809RoboTest` (every layout's window, long name, x1.3, the device
  graders' facts rules + stress screens), `StatusTouch809RoboTest`, `Fixes809Test` (replaces Fixes808Test); pins updated (Batch478Test,
  FitHelpers800Test, TwinTileNames418RoboTest); QA self-tests for title_beside, ownerauto, cmpsheet.
- **Files:** ui/AccessoryStatus.kt, HomeChrome.kt, StyleHomes.kt, StyleIconBar.kt, StyleGreenCore.kt, FitText.kt, WinScenes.kt, TwinDesk.kt,
  StyleLibrary.kt, ArcadeCabinets.kt, QaClip.kt, QaTrace.kt; tools/qa/tools/homecut.py, readcheck.py, ownerauto.py (new), cmpsheet.py (new),
  sb2run.sh; tools/qa/selftest/test_qa.py; tools/qa/defects.json; CURRENT_TASK.md, plan, checklist, handover.
- **Checked (cloud):** full unit suite 5 429 tests, 186 skipped, 2 failures - a source pin of FitText's slide fallback (D446 changed the line)
  and NightBar778RoboTest Bar: a two-line version of Bar's name pill tried here broke its CJK check -> the pill stays one line as before;
  both re-run green (13 / 13), CI runs the full suite again. Targeted 809 tests 136 / 136; static strict PASS; QA self-tests 308 OK.
  **Not done:** the 809 hardware re-run (packet in `docs/claude/hw_handoffs/`), the physical owner checks, the owner's D410 / D411 / D447
  decisions, Thor R3; nothing merged or released.
# Update 809-HW (2 Dec 2026, local PC session, `claude/statusbar-2`) - R0b re-run on the 808 build, owner checks automated, Status Bar 2.0 gallery
Hardware QA only (no app code changed). LEVEL 1, QA app `com.shelf.launcher.qa`, build `qa-808-8baf13a`; KONKR `BW0306N230000845` + RP Classic
`MC94516AQF091001112` over USB; production vc81 unchanged on both. Evidence and the full table: `docs/qa-evidence/hw-20261202-8baf13a/README.md`.
- **808 fixes on hardware:** D446, D447, D449, D450 **PASS**; D445 **PASS on the KONKR** (every suite), **FAIL on the RP Classic** - a new
  instance on Bar x1.3 (the unfocused no-art tile 'WWE SmackDown', one line 202 px clipped to 101; new coverage: the category was All, not
  Game Boy as on 806). **D448 still FAIL** (Storage window, 'Save sync is not set up' cut by 18 px at x1.3 with a very long name).
- **Unchanged:** statuscheck only D410 Library / D411 Night - Claude's look: grader false alarms; owner design approval asked with a
  gallery of all 53 layouts (KONKR) + the core / extra layouts (RP Classic) at x1.0 / x1.3 / crowded.
- **Owner checks automated (all PASS):** D252 (6 / 6, KONKR), reveal x4 (fake controller hook, KONKR), hotkey Select + B -> Show the whole
  status bar (RP Classic Arcade, 446 -> 628 px for ~4 s), Status bar 2.0 settings card (D-pad only), HW-32 alignment, D67 big logo
  (lifted clear of the row out of Edit Home), Dashboard Fill video (806) by frame review.
- **New findings:** D451 Dashboard no-art names late (suspect), D452 Alignment preview vs Classic first-wide, D453 Settings search has no
  Alignment, D454 accent-chip focus hard to see, D455 RIGHT leaves the card into the tab row, D456 the whole status bar drops the battery %
  for the score on the RP Classic (suspect).
- **NOT TESTED:** Thor R3 (not connected); a physical controller plug (the hook covers the reveal logic, not input-device detection);
  Twin icons badgecheck (no tile with two badges, as every run).
- **Files:** `docs/qa-evidence/hw-20261202-8baf13a/` (README, run folders, frames, gallery sheets, scripts); `tools/qa/defects.json`;
  `docs/claude/HARDWARE_QA_QUEUE.md` (HW-41, HW-32 DONE, HW-31, HW-18); `docs/claude/DEV_HANDOVER.md`;
  `docs/claude/RELEASE_COMPLETION_CHECKLIST.md` (A3, A6). Nothing to copy into `app/`.

# Update 808 (2 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the 806 re-run's findings D445-D450
From the R0 re-run (`docs/qa-evidence/hw-20261201-8e8b677/README.md`). Each fix from the device evidence; details in defects.json `audit_808`.
- **D450 (regression of 806) - status bar tap targets:** the accessory chips (controller / headset), the search button and the bell are at
  least 24 dp (`STATUS_TOUCH_MIN`); the look is unchanged (transparent room, content centred).
- **D445 - no-art name plates on mid-size tiles (KONKR x1.3):**
  - app: a tile whose name would not fit under the console badge's band at the readable minimum takes the roomy plate (no badge, no corner
    chips), as tiles under 56 dp have since 801 (`namePlateFitsUnderBand`);
  - homecut: a plate name shown whole elsewhere on the screen (the focused game's name beside it) counts as reachable (`whole_elsewhere`).
    **This grader part was one of the two owner-decision options - say if it should go; the app part stands on its own.**
- **D446 - Green core header 'GAME BOY' sliding (RP Classic x1.3):** the header's TrackedFitText may close its letter spacing to 0 sp before
  it slides (`minSpacing = 0.sp`).
- **D447 - Night window, MAKER's value off view (KONKR x1.3, long names; pre-existing since 0.7.0):** at rest the facts panel ends at a
  whole fact row (`nightSnapViewport`) - a label always comes with its value; the scroll cue shows the rest. The 471 rule is unchanged.
- **D448 - Storage window, 'Save sync is not set up' 0 x 0 (KONKR x1.3, long names; pre-existing since 0.7.0):** a plain status line gives
  way whole (WholeRows / GivesWay) when the menu takes the column - the status is one press away on SAVE SYNC; an urgent save problem keeps
  its place.
- **D449 - Arcade tube lines "over each other" (RP Classic x1.3): a grading artefact.** The tube's words are drawn on a turned / skewed face
  (AffineBox); their straight boxes cross, the words don't. JVM sweep `ArcadeAttract808RoboTest` (tube 24x16 - 170x120 dp, x1.0 / x1.3):
  the lines are always stacked. AffineBox now marks its content `QaClip.Tilted` (QA builds only), the dump carries `tilt` on texts and
  readcheck grades an overlap of turned texts as a WARN (as sliding / auto-sized ones); not turned, the same boxes still FAIL.
- **Tests:** new `Fixes808Test`, `ArcadeAttract808RoboTest`; `TwinTileNames418RoboTest` (+ a namePlateFitsUnderBand test, pin updated),
  `FitHelpers800Test` and `Batch478Test` pins; test_qa self-tests for D445 and D449.
- **Files:** `ui/AccessoryStatus.kt`, `ui/HomeChrome.kt`, `ui/StyleHomes.kt`, `ui/StyleGreenCore.kt`, `ui/WinScenes.kt`, `ui/ArcadeCabinets.kt`,
  `ui/QaClip.kt`; tools/qa/tools/homecut.py, readcheck.py; tools/qa/selftest/test_qa.py; tools/qa/defects.json; plan, checklist, handover.
- **Build:** **808 QA build:** `voltcap-qa-8baf13a.apk`, SHA-256 `d81bd3b52f39001d6d4d3669c7c2e34129b5599d1a04729afc1df61c01b44e6c`, 0.7.1-qa (82), commit 8baf13a (all CI green), pinned `claude/qa-apk-pins` / `release-qa-8baf13a/`, ledger `qa-808-8baf13a`; packet **`docs/claude/hw_handoffs/20261202-8baf13a.md`** (R0b re-run + owner checks).
- **Checked (cloud):** full unit suite 5 323 tests, 186 skipped, 1 failure (Batch478Test's source pin of the search icon, which D450 wrapped in its 24 dp box) - pin updated, Batch478Test 11 / 11; CI runs the full suite again; static strict PASS; QA self-tests 306 OK; targeted 1 281 tests 0 failures. **Not done:** the 808
  hardware re-run (packet `docs/claude/hw_handoffs/20261202-8baf13a.md`), owner checks R1, Thor R3; nothing merged or released.

# Update 807 (2 Dec 2026, local PC session, `claude/statusbar-2`) - R0 re-run on the 806 build (8e8b677)
- **Build:** qa-806-8e8b677 (0.7.1-qa / 82, APK dc147014...) from `release-qa-8e8b677/`. Guarded install on KONKR + RP Classic (LEVEL 1).
  - Production vc81 unchanged on both. The Thor was not connected (R3 NOT TESTED); the Flip 2 was not touched.
- **Canonical results:** `docs/qa-evidence/hw-20261201-8e8b677/README.md`.
- **The RP Classic's first attempt was blocked** by the "Use USB for" dialog (D423); every suite INFRA, nothing pressed.
  - Claude tapped CANCEL under the owner's standing OK; no setting changed. The run was then restarted.
- **PASS:**
  - `prefs806` on both (no `status_v2_preview`, status settings kept);
  - stills on every suite;
  - Fill 6 / 6 on both;
  - KONKR extra + all2 homecut; RP Classic core / core2 homecut and core2 / extra statuscheck;
  - Channel's own-bar placement on the RP Classic;
  - pop13 51 / 53 on the RP Classic, badges PASS b1-b5.
- **statuscheck:** only the known suspects D410 (Library) and D411 (Night watermark).
- **New FAIL:**
  - D445 - KONKR x1.3: focused no-art plates on Bar / Hero tiles / Channel; Channel's 'Pokemon Emerald'.
  - D446 - RP Classic x1.3 Green core header 'GAME BOY' slides; same geometry as 803, which passed.
  - D447 - long271 Night window: MAKER's value off view.
  - D448 - long271 Storage window: the save line gets no room.
  - D449 - RP Classic Arcade cabinet screen lines overlap.
  - **D450 - new with 806:** the status bar's controller item is a 41 px touch target in the Bubbles window.
- **Files:** tools/qa/defects.json (D445-D450, D410 / D411 / D423 notes), the queue, the checklist, the handover, the evidence folder. Nothing compiled.

# Update 806 (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - Status Bar 2.0 REPLACES the original status bar (owner correction)
Owner: "Status Bar 2.0 is intended to completely replace the original status bar in v0.7.1, not coexist as an optional preview ... Do not
maintain two competing status bar systems permanently. Keep Git history and previous APKs available for rollback."
- **One status bar:** every `Features.statusV2` branch is gone (placement gate, lane glide guard, native-header alerts, Circuit's readout,
  Channel's native battery, Memory card's shade, the Settings switch). The old band is drawn on no layout; `BAND` remains only for the
  own-header layouts (Channel, Pocket x3) and a hidden bar. **Channel with its own "Status bar" option on** (the only layout that still took
  the band) now floats the cluster and starts under it (`statusPlacementOf`, `statusStartsBelow`).
- **Migration:** `Features.migrateStatusBar2` removes the obsolete `status_v2_preview` key at start (once, idempotent); show / hide,
  Follow layout / Always / Minimal, layout look / plain, per-layout overrides, the reveal time and the per-layout "Status bar" options keep
  their values. The "Status bar on <layout>" card is always in Settings › Home › Extras.
- **Nothing lost:** both were the same composable; parity table, kept settings and rollback (804 / `release-qa-5b5f4e2/`, commits 5b5f4e2 /
  e90389b) in `docs/claude/STATUS_BAR_2_REPLACEMENT_806.md`.
- **Tests:** new `StatusBar2Replace806Test` (migration on real SharedPreferences, every layout's placement without a switch, no switch /
  second bar left in the sources); `StatusAudit790RoboTest` reworked (no old-bar parameter; runs on every build at x1.0 / x1.3; the
  layout's own controls checked against the bar HIDDEN, focus stops against the layout's design; Channel's floating bar now graded);
  `StatusBar2Preview790Test` (off-by-default test retired - replaced by the above), `StatusMotion791RoboTest`, `StatusGallery791RoboTest`
  (no "before" shots).
- **QA tools:** `sb2session.sh` takes only the 2.0 stills (`on_x10 / on_x13 / on_x13c`), Green core MENU at x1.0 / x1.3, and Channel with its
  bar on (`CHAN_bar_on_*`); no preview pref anywhere (`ownerprep.sh` too); runcheck knows the `_bar_on_` names; self-tests.
- **Docs:** release notes (the new status bar is the headline), plan (candidate = 806; R0 = its re-run), checklist (scope, A3, C),
  handover, runbook, `STATUS_BAR_2_790.md` note.
- **Build:** **806 QA build (release-candidate code):** `voltcap-qa-8e8b677.apk`, SHA-256 `dc147014f8214d242933b9349f544799aafbd1840dba5f2a46ac02a2e3dd11ee`, 0.7.1-qa (82), commit 8e8b677 (all CI green), pinned `claude/qa-apk-pins` / `release-qa-8e8b677/`, ledger `qa-806-8e8b677`; packet **`docs/claude/hw_handoffs/20261201-8e8b677.md`** (R0 re-run + owner checks). Rollback: 804 / `release-qa-5b5f4e2/`. CI: ubuntu-24.04 source check re-run once (attempt 1 lost its NDK download before any code ran).
- **Checked (cloud):** full unit suite 5 316 tests, 0 failures, 0 errors (186 skipped - StatusAudit790RoboTest now runs on every build); static strict PASS;
  QA self-tests 304 OK; guard 101 OK; hw_handoff tests OK; StatusBar2Replace806Test, StatusAudit790RoboTest x1.0 / x1.3 PASS. **Not done:** the R0 hardware re-run (packet above); owner checks; nothing merged or released.

# Update 805 (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - v0.7.1 release preparation (nothing merged or published)
Owner: "Build 804 is accepted as the final QA candidate, subject to the remaining owner checks. Prepare the final v0.7.1 release."
- **Version 0.7.1 / 82** in `app/build.gradle.kts` (the 0.7.x = 81 + patch rule, `Batch512Test`). No behaviour change on top of 804.
- **Plan:** `docs/claude/RELEASE_0.7.1_PLAN.md` - what is genuinely open (R1-R6), what is verified / outdated / deferred, the merge
  sequence (PR #26 -> PR #24 -> main, merge commits, PR #25 stays separate), the PC build (R8 with Discord, release signer, secret scan
  with the real values, `freeze_rc.py`), install over 0.7.0 (owner-approved production step) and publishing from the frozen files.
- **Checklist reconciled:** `RELEASE_COMPLETION_CHECKLIST.md` A-C rewritten from the evidence: A4 done, A9 N/A, A7 done in the cloud;
  open: A1 / A2 / A3 / A5 (owner checks + approval), **A6**, A8 (PC build), **A10 (new: Thor)**.
- **A6 / D271 - still outstanding, as hardware evidence:** the code fix is complete and test-guarded (`Batch478Test`, static TRUNCATE),
  but the long-name fixture ran only on the Odin (0.6.68); the 13 KONKR window scenes never did, and the popup gate 53 / 53 used real
  names. New QA suite `long271` (`pop529.sh` `QA_FIXTURE`, x1.3, 2 batches, popclip) closes it in ~15 min unattended.
- **Device compatibility:** Thor never ran a 79x-80x build while this round changed the Twin layouts and the home status bar ->
  R3 `core cold` (HW-26 optional: its fix was already in 0.7.0; HW-19 deferred - LEVEL 2, unchanged code); if the Thor is unavailable, an explicit
  owner decision with the risk stated. Odin 2 Portal `core` recommended. Nothing changed in second-screen, start-up,
  manifest, sync, launching, scanning or device code since v0.7.0 (git diff). New settings live in `voltcap_features` (backed up, GLOBAL).
- **Release notes final:** `docs/claude/RELEASE_0.7.1_NOTES.md` (was the draft): exact Settings paths, the D64 idle-clip default for weak
  handhelds added (owner-approved behaviour change), a paste-ready GitHub text.
- **Deferred to the next release (documented):** performance track (D24, D61, D109, D12 / D13, D165 / D172), D207, D332 (Flip 2), HW-13..16,
  Save Sync two-device, D444, GB track, Smart Artwork, pixel font, Status Bar 2.0 default-on, AutoTDP (PR #25).
- **Files:** `app/build.gradle.kts`, `tools/qa/device/pop529.sh`, `tools/qa/tools/sb2run.sh`, `tools/qa/selftest/test_qa.py`, `tools/qa/defects.json`
  (D271 `audit_805`), docs (plan, notes, checklist, handover, packet).
- **Checked (cloud):** Batch512Test, UpdateVariantTest, StatusBar2Preview790Test, DataIntegrity682bdTest PASS on 0.7.1 / 82; superseded by 806 (the same release commit carries the status bar replacement; its numbers are in 806).
  **Not done:** R1-R5 (owner / PC / devices); no merge, no tag, no release.

# Update 804 (1 Dec 2026, local PC session, `claude/statusbar-2`) - pop10 on 803 (owner: "do 2"), the Twin chip fix, 804 verified and pinned
- **pop10 on qa-803-b586656, RP Classic, all 53 layouts x1.0** (`docs/qa-evidence/hw-20261201-b586656/s2rpc7/`):
  - popclip 52 / 53;
  - **D434 fixed** - Consoles no longer flagged;
  - **new FAIL**: on Twin icons / Twin desk the focused tile without art drew its progress chip ('40%') over the name that 802's roomy plate spreads
    over the whole tile.
- **804 (5b5f4e2):** a roomy tile keeps no corner chips (console, progress, Metacritic); the game window shows the progress. TwinTileNames418RoboTest checks it.
- **Verified on 804 (`docs/qa-evidence/hw-20261201-5b5f4e2/`):**
  - RP Classic popup gate + badges on Consoles, Twin desk / icons / showcase at x1.0 and x1.3: **all PASS**. Driver `popsome.sh`, sb2run's popgate for chosen layouts.
  - KONKR `recheck` **all PASS**.
  - Production unchanged.
- **The build:** CI green on 5b5f4e2c (6 032 tests ended, 0 failed); APK aaec37ce... pinned `release-qa-5b5f4e2/`; ledger qa-804-5b5f4e2; packet `docs/claude/hw_handoffs/20261201-5b5f4e2.md`.
- **Left:** the owner's checks only (OWNER_CHECKS.md).
- **Files:** StyleHomes.kt, TwinTileNames418RoboTest.kt, builds.json, defects.json (D434, D418), handover, checklist, two evidence folders.

# Update 803 (1 Dec 2026, local PC session, `claude/statusbar-2`) - short re-runs on 801 / 802 / 803; 803 verified on hardware and pinned
- **801 (qa-801-5dd805b), `recheck pages` on KONKR + RP Classic** (`docs/qa-evidence/hw-20261201-5dd805b/`):
  - **D441 fixed on hardware:** pages PASS x1.0 / x1.3 on both, no crash. The ORDER key reads "ORDER / SET", each word whole.
  - Hero, Green core GAMES / MENU PASS on both.
  - **D418 still FAIL on the KONKR.** The Twin tray lays its tiles out at ~56-65 dp and draws the whole tray scaled to fit, so the < 56 dp test never fired.
- **802 (8393a55):** the Twin tray says its tiles are small (`smallTile`). KONKR **PASS** (D418 fixed on hardware). The RP Classic FAILED on Green core's header:
  - the category 'GAME BOY' slid, 86 of 172 px;
  - the path shared the free room 50 / 50 with the spacer before the keys;
  - 'ALL' fitted in its half, so 801 had passed.
- **803 (6db2103e, merged with the cloud's 802 docs = b586656):**
  - back key, path and count share one row that takes everything the keys leave;
  - GreenCoreGames408RoboTest.aLongerCategoryHeaderIsWhole fails on 802 exactly as the device.
  - **`recheck` all PASS on both**, plus a Game Boy-category capture on the RP Classic x1.3: 'GAME BOY' 172 / 172 px, homecut PASS.
- **The build:**
  - CI green on b586656e: 6 032 tests ended, 0 failed.
  - APK f45ca69b... pinned on `claude/qa-apk-pins` / `release-qa-b586656/`; ledger rows qa-802-8393a55 and qa-803-b586656.
  - Packet `docs/claude/hw_handoffs/20261201-b586656.md`.
- **Hardware-verified now:** D441, D436, D418, D408, D422, and D421's key.
- **Still open:**
  - the owner's checks (OWNER_CHECKS.md: D252, HW-41 controller parts, HW-32, D67, one video);
  - D434 needs pop10 (optional);
  - known, unchanged: D421's closed-entry line and blank cover, D410, D411.
- **Production vc81 unchanged on both throughout; LEVEL 1 only.** The cloud session was kept informed, and it paused pushes while 803 was verified.
- **Files:**
  - App: StyleHomes.kt, TwinIcons.kt, StyleGreenCore.kt + TwinTileNames418RoboTest, GreenCoreGames408RoboTest.
  - Records: tools/qa/builds.json, tools/qa/defects.json (`hw_20261201_shortrerun`), the queue, the checklist, the handover, three evidence folders.

# Update 802b (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft; docs only) - while the owner is away (the local session's 802 = commit 8393a55, a new D418 build; the checks below are of 801 / 5dd805b)
- **801 verified in the cloud:** full unit suite on 5dd805b (Linux) 5 312 tests, 0 failures, 0 errors; static strict, QA self-tests, guard PASS;
  CI green on 5dd805b and on the freeze e4a3351 (the red check on 99da989 is its cancelled runs); the pinned APK re-hashed (224e324b...).
- **Pre-release dry run** of what the cloud can check, and a **v0.7.1 release-notes draft**: `docs/claude/RELEASE_0.7.1_NOTES_DRAFT.md`
  (nothing tagged or bumped; version is still 0.7.0 (81) - the bump is an owner step).
- **D444 triage proposal:** `docs/claude/D444_TRIAGE_PROPOSAL.md` (one small change after the release, re-using TrackedFitText).
- **CLOUD RENDERS** (not hardware evidence) of the 801 code: Twin icons x1.3 - **misleading for the device**: the renderer sizes the tile directly, while the device's tray lays tiles out at ~56-65 dp and scales the tray (the 801 re-run still showed 'Mario K'; fixed by the local session's 802, 8393a55) - and Green core MENU x1.3
  with 2.0 (D422 subtitles whole) sent to the owner; Hero's wheel does not draw in the cloud renderer (HeroNameWholeWords436RoboTest covers it).
- **Not done:** the short hardware re-run and the owner checks (owner away; the cloud never reaches the devices).

# Update 801 (1 Dec 2026, local PC session, `claude/statusbar-2`) - on the cloud's 800: owner review recorded, D418 "More room", D436 / D441 / D434, one QA build
- **Why on 800:** this session and the cloud fixed the same findings in parallel. The owner chose to build on the cloud's 800 (its full suite was green).
  This entry adds only what 800 lacked; the cloud session was asked not to pin 800.
- **Owner review of the re-run 2 files** (`docs/qa-evidence/hw-20261201-ca32d9a/README.md`, "Owner review"):
  - today's bar x1.0 visual PASS on both, with baseline equivalence 50 / 52 stills identical to fdc18e5 (Green core differs only by its page);
  - G1 / G2 PASS;
  - G4: PS2 / Android confirmed by the owner, Game Boy cartridge "Disc View" and PS1 "CD-ROM" read from the QA app's dump (KONKR, LEVEL 1);
  - Fill: 5 / 6 videos PASS by eye; RP Classic Dashboard keeps its automated PASS.
  - Not marked passed: D252, the HW-41 controller parts, HW-32, D67 - prepared in `OWNER_CHECKS.md` + `tools/qa/tools/ownerprep.sh`.
- **App (all awaiting hardware):**
  - **D418** (owner: "More room"): a small square tile without art drops the console badge and its band (`namePlateRoomy`), on top of 800's 3 dp / 7.5 sp plate.
  - **D436:** a word too wide even at 800's 78 % condense limit is the still faded line (unfocused) or a slide (focused) - never 'Earth / Bound'.
  - **D441:** `nativeMeterLit` is one never-throwing rule for all eight achievement meters (800 fixed Camera only).
  - **D408:** no change. GreenCoreGames408RoboTest passes on 800's TrackedFitText and fails on ca32d9a.
- **QA tooling:** D434 - QaClip records `tile`, and badgecheck's own-tile rule uses it; new `ownerprep.sh`.
- **Tests:** MeterNeverThrows441Test, HeroNameWholeWords436RoboTest, TwinTileNames418RoboTest, GreenCoreGames408RoboTest, TestTools801.
- **The build:** CI green on 5dd805bf (6 028 tests ended, 0 failed; QA APK signed with the pinned key).
  - APK SHA-256 224e324b... pinned on `claude/qa-apk-pins` / `release-qa-5dd805b/`; ledger `qa-801-5dd805b`.
  - Packet `docs/claude/hw_handoffs/20261201-5dd805b.md`: `recheck pages` on both devices, pop10 optional for D434.
  - Full QA self-tests on Windows: 300 / 301; the one error is TestCiWatchdog673's Windows-only timing, in untouched code.
- **Run locally:**
  - 1 395 unit tests: 9 failures, all the known Windows-only CRLF source-slicing failures (NativePages*, files untouched). CI on Linux is the authority.
  - static strict PASS; QA self-tests (affected classes) OK; hw_handoff tests OK.
- **Files:**
  - App: NativePageKit.kt, WinPagesCamera / Core / Disc / Gallery / Panels / Shop / Pocket / MemCard.kt, ScrollingName.kt, StyleHomes.kt, QaClip.kt + the 4 tests.
  - Tools: badgecheck.py, ownerprep.sh, test_qa.py.
  - Records: defects.json (`audit_801`), the queue, the checklist, the handover, the evidence folder (README owner review, OWNER_CHECKS.md, check6_baseline_equivalence.md, g4disc/).

# Update 800 (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the S1 / S2 re-run 2 findings (799), one new QA build
Input: the owner's local session 799 (re-run 2 on ca32d9a; `docs/qa-evidence/hw-20261201-ca32d9a/`). Its dumps and frames were the reference.
- **D441 first (high, QA app crash on the Pocket camera pages, RP Classic):** `cameraMeterCells` threw on a one-cell meter (`coerceIn(1, 0)`) - the 797 ORDER-key fix had left the meter one cell wide. A single cell now lights only when everything is earned; the cell count is a pure helper that gives 0 cells when not even one fits (it was forced to 1 and drawn past its box). `CameraMeterD441Test` throws on ca32d9a's code.
- **D436 (Hero side names, both devices):** the 798 fix never engaged - the names are 10 sp and `fitMin(10 sp)` is 10 sp, so nothing could step down. Now 80 % (8 sp, 10.4 sp at x1.3, never under 7 sp), every word measured in px, and a word still too wide drawn condensed (FitText's still treatment, >= 78 %). 'Hedgehog' under the 3DS chip: the name's room also ends at the cover one row down.
- **D418 (Twin icons no-art tile names, KONKR x1.3):** a name plate on a tile under 56 dp keeps 3 dp padding and may go to 7.5 sp - 'Mario / Kart 64', 'Pokemon / Emerald' whole on two lines (from the device dump's 65 x 35 px). 'Shadow Of The Colossus' needs three lines and stays a still faded line on a 49 dp tile: owner decision.
- **D408 x1.3 (Green core GAMES page):** a new shared `TrackedFitText` (FitText.kt) for spaced-out labels - spacing tightens first, then the size steps down to a readable floor, then a standard short name (console line: `ConsoleNames.short`), and only then a slide; a 1.15 em line keeps 'ALL' inside the 30 dp header. Used for the panel label, PLAY / DETAILS, the console line and the header path.
- **D422:** the suites take Green core's MENU page again (x1.0 today's bar for the owner's glance, x1.3 off / on) beside the GAMES stills.
- **D442 (QA tooling):** homecut FAILs a no-art plate name or an app-marked label that slides at rest (QaClip `plate` / `label`). A broad upper-case rule was replayed on the 799 dumps and flagged 15 more layouts - recorded as **D444** (owner triage), not graded.
- **D443 (QA tooling):** `hw_handoff.py --build` (the PC checks out the commit with the APK's ledger row; refuses without it); coldsample reports the real compile state (the `error` entry no longer hides it); the pages walk asks once more for a lost dump.
- **New suite `recheck`** in sb2run (Hero, Twin icons, Green core GAMES + MENU) for the short re-run.
- **Files:** app `ui/WinPagesCamera.kt`, `ui/HeroCarousel.kt`, `ui/ScrollingName.kt`, `ui/FitText.kt`, `ui/StyleHomes.kt`, `ui/StyleGreenCore.kt`, `ui/QaClip.kt`; tests `CameraMeterD441Test`, `FitHelpers800Test` (new), `CubeFacet676iTest` (pin updated, stronger);
  tools `tools/qa/tools/homecut.py`, `runcheck.py`, `sb2run.sh`, `tools/qa/device/sb2session.sh`, `coldsample.sh`, `p2review.sh`, `tools/cloud/hw_handoff.py` (+ its test), `tools/qa/selftest/test_qa.py`; `tools/qa/defects.json` (`audit_800`, D444); docs.
- **Checked (cloud):** full unit suite 5 299 tests, 0 failures, 0 errors (188 skipped; one source-pin test, NameUnderBadge676zTest, updated to the plate's own 3 / 6 dp inset - it checks the box padding too); static strict PASS; QA self-tests 299 OK; guard 101 OK; hw_handoff tests OK. **Not tested:** everything on hardware (the packet's short re-run).

# Update 799 (1 Dec 2026, local PC hardware session, `claude/statusbar-2`) - S1 / S2 re-run 2 on the frozen 798 QA build ca32d9a
- **Build:** qa-798-ca32d9a (APK SHA-256 3aecdf46..., from `claude/qa-apk-pins` / `release-qa-ca32d9a/`). Guarded install on KONKR `BW0306N230000845` + RP Classic `MC94516AQF091001112` (LEVEL 1).
  Production vc81 unchanged on both (sb2run PASS every run); QA settings restored; Flip 2 connected but not touched; RP Nova not connected.
- **Canonical results:** `docs/qa-evidence/hw-20261201-ca32d9a/README.md`.
- **Fixed on hardware:**
  - D414 Bar x1.3 (RP Classic), D437 Terminal x1.3, D433 Hub x1.0;
  - D408 at x1.0 (the GAMES page is captured now; header clear of the 2.0 cluster);
  - QA tooling D438 (scaled cluster), D440b (core in two halves: 60 + 55 stills, no cap), D435 (every suite started on HOME);
  - popup gate x1.3 and x1.0 **53 / 53** on the RP Classic; HW-31 6/6 on both; HW-30 KONKR PASS x1.0 + x1.3.
- **D439 closed:** RP Classic cold 1819-1879 ms fresh (ART run-from-apk); after `cmd package compile` of the QA package only (owner-approved), 1273-1315 ms = the 93473b9 baseline. Not an app regression.
- **New:**
  - **D441 (high): the QA app crashes on the Pocket camera pages on the RP Classic** (x1.0 and x1.3): `cameraMeterCells` ends with `coerceIn(1, cells - 1)`, which throws when the meter has one cell. A regression from the D421 fix.
    The home app (the owner's Voltcap) came to the front after the crash; the guard stopped with nothing pressed, and the QA app was brought back with `am start` of the QA package only.
  - D442 (QA tooling): homecut misses the Green core GAMES x1.3 panel cuts and the Twin icons tile names.
  - D443 (QA tooling): the packet's build commit has no ledger row for its own APK, so popclip grades INFRA until it is added; coldsample's art reader shows `error`; one lost pages dump.
- **Still FAIL:** D436 Hero x1.3 (both), D418 Twin icons tile names (by eye), D408 x1.3 panel / header (both). D410 / Night avatar unchanged.
- **NOT TESTED:** D421 on the RP Classic (blocked by D441); D422 (the MENU page is no longer captured); D418 badges; D64 (no clip); the owner-only checks.
- **Files:** `tools/qa/defects.json` (D441-D443 + `hw_20261201_rerun2` fields), `docs/claude/HARDWARE_QA_QUEUE.md`, `docs/claude/RELEASE_COMPLETION_CHECKLIST.md`, `docs/claude/DEV_HANDOVER.md`, the evidence folder.
- **Compiled:** nothing (hardware session). No source or tool changes.

# Update 798 (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the S1 / S2 re-run findings (797), one new QA build
Input: the owner's local session 797 (re-run on fdc18e5; `docs/qa-evidence/hw-20261201-fdc18e5/`). Its device dumps were the reference.
- **App fixes (all awaiting the hardware re-run):**
  - **D414 / D418 (Bar small tiles, Twin icons tile name, x1.3):** `StyleNamePlate` picks the size and the line count together from the plate's height (lines = height / line height, 1-4). The 796 `roomLines` only capped FitText while the plate passed its own maxLines.
  - **D421 (Camera ORDER key 'ORDE / R / SET'):** the key measures its word's own minimum width; a word wider than its cap takes the meter row's whole width.
  - **D422 (Green core menu 'SETTING' cut, RP Classic x1.3):** the panel label is FitText (15 / 18 sp down to 10 sp, one line, slides when still cut); the sub line may step down to 6 sp, letter spacing 0.8 sp. **Visible at x1.0 too** (the sub's spacing is slightly tighter) - owner glance in the packet.
  - **D436 (Hero side list breaks inside words):** `ScrollingName(wholeWords = true)` with a new `WholeWordsFitAutoSize` (steps down 0.5 sp until the longest word fits without overflow); used by the Hero CoverWheel.
  - **D437 (Terminal x1.3 row cut):** the character-width cache is keyed on density and font scale.
  - **D408 (not reached on the re-run):** QA-only `--es voltcap_test_gcpage GAMES` (hooks only) - the suites take the GREENCORE stills on the GAMES page the 2.0 cluster had covered.
- **QA tooling:**
  - **D438:** statuscheck treats a uniformly scaled cluster / avatar (the D409 fit) as whole; a one-sided trim still FAILs.
  - **D440a:** the device-script self-test classes are skipped on Windows (need a POSIX sh). **D440b:** `core` runs as two halves (`core` + `core2`), each fresh with its own 15-minute cap; the second skips the G / Twin shots. **D440c:** explained (the idle-clip pause leaves only the glide's own frames; not comparable).
  - **D439 (RP Classic cold start +45 %):** nothing in 796 is on the Classic start path; likely the fresh install's compile state. `coldsample.sh` now records the QA app's ART compile state per sample, the cold suite pulls its stall stacks (it never did), and the runbook has an A/B protocol (QA package only; `cmd package compile` on the QA app approved by the owner 1 Dec).
  - **D435:** the owner's `qafresh.sh` fix kept; cloud self-test added.
- **Files:** app `ui/FitText.kt`, `ui/ScrollingName.kt`, `ui/HeroCarousel.kt`, `ui/StyleHomes.kt`, `ui/WinPagesCamera.kt`, `ui/StyleGreenCore.kt`, `ui/StyleTerminal.kt`, `ui/TestHooks.kt`; test `GcPageD408Test` (new);
  tools `tools/qa/tools/sb2run.sh`, `tools/qa/tools/statuscheck.py`, `tools/qa/device/sb2session.sh`, `tools/qa/device/coldsample.sh`, `tools/qa/selftest/test_qa.py`; `tools/qa/defects.json` (`audit_797`);
  docs `docs/claude/HW_VALIDATION_RUNBOOK.md`, `DEV_HANDOVER.md`, `RELEASE_COMPLETION_CHECKLIST.md`, the new packet.
- **Build (frozen for hardware validation):** ca32d9a, CI run 46625298530 (all 4 checks green), APK `voltcap-qa-ca32d9a.apk` SHA-256 `3aecdf4669b612715551cb7d42af403a3a3aaf72fcc6fcbf55aa8d26c879b54d` (signer 4d133dde), pinned `claude/qa-apk-pins` / `release-qa-ca32d9a/` (re-hashed after push), ledger `qa-798-ca32d9a`, packet `docs/claude/hw_handoffs/20261201-ca32d9a.md`.
- **Checked (cloud):** static checks strict PASS; `test_qa.py` OK; guard tests OK; targeted 93 / 93; full unit suite 5 291 tests, 0 failures, 0 errors (188 skipped); self-tests 295 OK; guard 101 OK. **Not tested:** everything on hardware (re-run checklist in the packet).

# Update 797 (1 Dec 2026, local PC hardware session, `claude/statusbar-2`) - S1 / S2 re-run on the 796 QA build fdc18e5
- **Build:** qa-796-fdc18e5 (APK SHA-256 fc86cc9b..., from `claude/qa-apk-pins`). Guarded install on KONKR `BW0306N230000845` + RP Classic `MC94516AQF091001112` (LEVEL 1).
  Production vc81 unchanged on both; QA settings restored; Flip 2 connected but not touched; RP Nova not connected.
- **Canonical results:** `docs/qa-evidence/hw-20261201-fdc18e5/README.md`.
- **Fixed on hardware:**
  - D409, D412, D413, D415, D416, D417 (KONKR homecut all2 82/82);
  - D419, D420, D430, D431 (RP Classic popup gate x1.3 **53 / 53**);
  - D424, D426, D427 (QA tooling); HW-31 6/6 on both.
- **Still FAIL:** D414 (Bar x1.3, RP Classic), D418 (Twin icons tile name), D421 (ORDER key 'ORDE / R / SET'), D422 (Green core menu 'SETTING' cut, RP Classic x1.3).
- **New:**
  - D436 Hero x1.3 words broken;
  - D437 Terminal x1.3 row cut;
  - **D439 RP Classic cold start +45 %** (1.81-1.86 s vs 1.27-1.29 s; KONKR flat);
  - D438 statuscheck false FAIL on a scaled cluster;
  - D440 the selftest hangs on Windows, the RP Classic core is over the 15-min cap, the glide sample is not like-for-like.
- **NOT TESTED:** D408 (Green core opened on MENU in the fresh process - the GAMES page was never captured), D433 (fix after this build), D64 (no clip), and the owner-only checks.
- **QA tooling fix (D435) - `tools/qa/device/qafresh.sh`:**
  - Wait for the QA window's focus. HOME must hold 6 s before the one guarded B, because the app writes HOME at ~1 s and opens the picker at ~3 s.
  - The first two attempts were INFRA: 'asleep' aborts, then a whole core suite on the picker. Both are kept in `aborted_attempts/`.
  - `test_qa.py` could not complete on Windows (D440): **the cloud must run it.**
- **Files:** `tools/qa/device/qafresh.sh`, `tools/qa/defects.json` (D435-D440 + `hw_20261201_rerun` fields), `docs/claude/HARDWARE_QA_QUEUE.md`, `docs/claude/RELEASE_COMPLETION_CHECKLIST.md`, `docs/claude/DEV_HANDOVER.md`, the evidence folder.
- **Compiled:** nothing (hardware session).

# Update 796 (1 Dec 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - fixes for the S1 / S2 hardware findings (795), one new QA build
Input: the owner's local session 795 (S1 KONKR + S2 RP Classic on the frozen build 93473b9; `docs/qa-evidence/hw-20261201-93473b9/`).
The device dumps committed there were the reference for every fix below (exact texts, boxes, line counts, badge rects).
- **QA tooling first (D424 was a false-PASS risk):**
  - **D424:**
    - Root cause in the QA app: `WithTestScale` switched between two composition trees. The first scale change rebuilt the launcher screen, whose "preview ended" effect ran again and put the saved layout (Classic) back mid-preview. Now one tree, and each preview end is handled once (`TestHooks.takePreviewEnd`, `PreviewEndD424Test`).
    - `runcheck --stills` now FAILs a still whose dump names another layout. The first-pass `extra` runs on both devices regrade FAIL (21 wrong stills each); the valid re-runs PASS.
    - `sb2run` starts every suite in a fresh QA process (new `qafresh.sh`).
  - **D425:** "Who's playing?" is passed with one guarded B (`qafresh.sh`, also inside `fill31.sh` / `sb2session.sh`).
  - **D426:** pages graded by the walk's own grader (new `p2grade.py` over `grade_trial.grade_p2_run`).
  - **D427:** popup gate in batches of <= 10.
  - **D428:** `picker.sh` samples an 8 x 8 grid (a dark Terminal frame read UNKNOWN).
  - **D429:** `sb2run` finds a working Python itself.
  - badgecheck: a uniformly scaled badge within 1.5 px of rounding is not "cut" (the D418 console-badge half).
- **App fixes (all awaiting hardware re-check):**
  - **D412 Arcade x1.3:** far tubes / signs use only the lines their box holds (new `FitText(roomLines)`: condensed to fit; no name where not even one line fits - it is whole on the machine you move onto). The Play / Details keys step down to fit.
  - **D413 / D415 / D416:** Cardboard box note, Resume cards and Bubbles names keep words whole.
  - **D414 Bar:** small tile names use only the lines the tile holds.
  - **D417:**
    - Art library (mixed category): the console line is measured first and fitted.
    - Card binder: the name bar and type line are fitted to their heights.
  - **D418:** the coverless name plate also fits its height.
  - **D419:** the Grid's coverless name is the shared plate, which joins the badge lane, so the progress chip keeps clear of it.
  - **D420:** Side menu banner initials are sized to the banner.
  - **D421 (part):** the Pocket camera ORDER key wraps its whole words.
  - **D422:** Green core menu subtitles and the Magazine score line are fitted.
  - **D408:** Green core GAMES headers go beside the 2.0 cluster, else under it.
  - **D409:** a status cluster that doesn't fit even at its most compact level is drawn smaller (<= 40 % less), never off the screen.
  - **From 795b (the finished RP Classic x1.3 popup gate, 48 / 53, merged here):**
    - D420 Cube: the no-art plate's initials are one fitted line.
    - D430: the Cardboard box / Panel dashboard status chips wrap ('Save sync is not set up' was cut).
    - D431: Cinema's no-art band leaves the console's name its line and makes it readable.
  - **From 795c (RP Classic x1.0 gate 51 / 53):**
    - D433: the Hub's focused caption band is kept clear by the tile's badges (the Channel fix). HubCaption433RoboTest guards the Hub but can't reproduce the device case in the cloud.
    - D434: suspect only (category tiles of the chooser vs game-card badges).
    - D432: owner decision (the uniform key row).
  - Not changed (suspects, owner glance): D410 Library, D411 Night watermark, and the rest of D421.
- **Test strengthened (A4 / D342, owner's 795 note "make the robo test match the device"):** `HomeCut342RoboTest` now also FAILs a
  word broken across lines (the device's homecut check the cloud lacked) and uses the hardware fixture's names. **On the old code
  (93473b9) it now fails with 29 cut texts** - Resume 'Achievements', Arcade tubes, Cardboard box, Bubbles (the device's class) and
  a new one beyond the hardware scales, Cinema 'More info' at x1.5 (fixed: the button label fits on its line). **On this code: 0 cut texts
  ** (all style homes x KONKR / RP Classic x 0.85 / 1.0 / 1.3 / 1.5). Cut-in-height by a parent stays a device check (Robolectric's
  fonts differ), so the re-run's homecut is still the final word.
- **Files:**
  - Kotlin: ui/{TestHooks, LauncherScreen, FitText, StyleArcade, StyleCardboardBox, StyleConsoleHomes, StyleBubbles, StyleArtLibrary, StyleCardBinder, StyleIconBar, StyleHomes, GridHome, WinScenesHomes2, WinPagesCamera, StyleGreenCore, StyleMagazine, HomeChrome, StyleCinema, WinSceneFamilies, WinScenes, WinScenesConsole, WinPagesCinema}.kt.
  - Tests: PreviewEndD424Test, StatusFitScaleD409Test (new), HomeCut342RoboTest.
  - Tools: tools/qa/device/{qafresh (new), fill31, sb2session, picker}.sh, tools/qa/tools/{sb2run.sh, runcheck.py, badgecheck.py, p2grade.py (new)}, selftests.
  - defects.json `audit_795`.
- **Source pins updated (same guarantees, plus the new ones):** CubeFacet676iTest (Arcade tube: still + whole words + roomLines),
  ConsoleHubFullText678kTest (Resume sub: + whole words), ChanPlateOneLine678rTest (FitText's remember keys: + roomLines).
- **Checked:** full unit suite 5 289 tests (with the 795c fix), **0 failures** (188 skipped: on-request gallery / diagnostic tests); static strict PASS;
  QA self-tests OK; guard tests OK.
- **NOT TESTED:** hardware (the re-run of S1 / S2 on the new build).

# Update 795 (1 Dec 2026, local PC hardware session, `claude/statusbar-2`) - S1 KONKR + S2 RP Classic on the frozen QA build 93473b9
- **No app code changed.** Hardware validation only: LEVEL 1, isolated QA app `com.shelf.launcher.qa`, APK `voltcap-qa-93473b9.apk`
  (SHA-256 2a01932d... verified, `claude/qa-apk-pins/release-qa-93473b9/`), guarded `install_apk`, USB serials BW0306N230000845 (KONKR) and
  MC94516AQF091001112 (RP Classic). Flip 2 connected but not touched. Production `com.shelf.launcher` install unchanged in every run;
  QA-app settings restored on both (snapshot verify OK, owner snapshot diff=0).
- **Results:** `docs/qa-evidence/hw-20261201-93473b9/README.md` (graded RESULT files, QaClip dumps, contact sheets of every layout,
  full-size frames behind each finding, re-encoded videos; original PNG / MP4 hashes in ORIGINALS.sha256, originals on the owner's PC).
  - PASS: HW-31 Fill 6/6 on both devices; RP Classic popup gate x1.3 **48 / 53** (FAIL Side, Cube D420, Box, Panels D430, Cinema D431) and x1.0 **51 / 53** (FAIL Hub D433, Cinema; Consoles badges D434); HW-41 touch PASS on the KONKR; D432 Pocket classic Start key size; G1 / G2 cases drawn on
    hardware; G3 console names whole; G4 real formats kept + 'Disc View' for an app; D399 header (KONKR); KONKR cold start ~0.4 s.
  - FAIL: D408 (2.0 over Green core's GAMES header), D409 (Bubbles crowded x1.3 off the edge), D342 reopened as D412-D417 (x1.3 home
    texts), D418 (Twin icons badge / name), D419 (Grid badge over title), D420 (Side menu window 'PS2'), D421 (HW-30 RP Classic x1.3).
    Suspect: D410, D411, D422. D24 still ~1.27 s on the RP Classic; D64 not measurable with the fixture.
  - QA tooling defects D423-D429 (D424: a second preview session in the same QA process falls back to Classic - sb2run's extra / d64
    stills after core were Classic and still graded PASS; re-run in fresh processes for valid results).
  - NOT TESTED (owner away): D252 physical controller, HW-41 controller / hotkey / settings card, HW-32, D67, the off_x10 glance; RP
    Classic x1.0 popup gate. Android's 'Use USB for' dialog (D423) was CANCELled by Claude at the owner's request, then the x1.3 gate finished.
- **Files:** `tools/qa/defects.json` (D408-D434 added; D24, D64, D67, D252, D342, D352, D399 updated), `docs/claude/HARDWARE_QA_QUEUE.md`
  (HW-41, 35, 33, 32, 31, 30, 18 results), `docs/claude/RELEASE_COMPLETION_CHECKLIST.md` (A2-A5, progress), `docs/claude/DEV_HANDOVER.md`,
  `docs/qa-evidence/hw-20261201-93473b9/`. Nothing to copy into `app/`. Nothing merged or released.

# Update 794 (30 Nov 2026, cloud session, PR #26 `claude/statusbar-2` - draft) - final cloud fixes before the QA build freeze
- **Owner decisions applied:**
  - Consolidated hardware QA approach approved.
  - **Disc station: "Disc View"** for games that never came on a disc (cartridges, cards, apps). The window's plate reads DISC VIEW (it said COMPACT DISC). Real disc games keep their real format (CD-ROM, DVD-ROM, Blu-ray, Mini disc, UMD); Switch keeps "Game card". `discKind` / `discKindPlate`; Batch506Test now fails on any "CD" for a cartridge console.
- **The three remaining low-priority defects:**
  - **D352 fixed.** Cause found: Twin layouts on one screen draw each half scaled (`TwinScaled`, 0.73 on the KONKR), so the badge lane's 6 dp was drawn as 4.4 dp. The lane now keeps 6 dp as drawn (`LocalBadgeDrawScale`, `laneGapPx`). `BadgeGap352RoboTest` (new, real laid-out badge bounds, KONKR / RP Classic, x1.0 / x1.3) reproduced 4.4 dp on the old code; 0 pairs under 6 dp now.
  - **D67 fixed.** The 359 rule shrank a placed logo to half its size at most, so a logo whose half still reached the games row covered the name line. It is now also lifted (never above the screen): `dockFit`, `DockFitD67Test`.
  - **D399 partly fixed.**
    - The Green core header shows "GAMES · <category>" whole, or the category alone where that doesn't fit (`FullTextOrShort`); no slide.
    - The RP Classic Details key slide is a rule-11 slide; its exact key isn't in the record, so S2's popup gate (pop13) locates it.
- **Release-validation fast path extended** (`tools/qa/tools/sb2run.sh SERIAL RUN "SUITES"`), covering every release-blocking hardware check that can be automated:
  - `core`, `extra`, `all1`, `all2`: 2.0 stills, plus homecut (A4), statuscheck, badgecheck (D352) and the gallery layouts G1-G4 / Disc View / D399.
  - `pages`: HW-30, via `p2review.sh`.
  - `fill`: HW-31, via the new `fill31.sh`; focuscheck with the row's game count, plus a recording for the owner.
  - `pop13` / `pop10`: the HW-18 / D332 popup gate, via `pop529.sh`.
  - `d64` and `cold` (D24).
  - QA-only additions in the app: the view state / QaClip dump carry the row's game count (`count` / `gameCount`).
- **Files:**
  - Kotlin: `ui/StyleDiscStation.kt`, `ui/WinScenesStyled.kt`, `ui/BadgeLane.kt`, `ui/TwinScreens.kt`, `ui/HomeEdit.kt`, `ui/StyleGreenCore.kt`, `ui/QaClip.kt`, `LauncherViewModel.kt`.
  - Tests: `BadgeGap352RoboTest.kt` (new), `DockFitD67Test.kt` (new), `Batch506Test.kt`.
  - Tools: tools/qa/tools/sb2run.sh, tools/qa/device/fill31.sh (new).
  - Docs: defects.json, DEFECT_AUDIT_792.md, RELEASE_COMPLETION_CHECKLIST.md, DEV_HANDOVER.md, the packet.
- **Checked:**
  - CI green on 4e0b05ec, the head before 794.
  - Targeted tests: BadgeGap352, DockFitD67, Batch506, BadgeLane676, BadgeOverlay680a, HomeCut342 (0 cuts).
  - Static strict PASS; QA self-tests and guard tests OK.
  - Full suite on this code: 5 282 tests, 0 failures (188 skipped: on-request gallery / diagnostic tests).
- **NOT TESTED:** hardware (S1-S4).

# Update 792 (30 Nov 2026, cloud session, PR #26 `claude/statusbar-2` - draft; stabilisation after the owner's gallery review)
- **Owner's evening decisions applied:**
  - Cardboard box marking: a thinner, fainter printed rule.
  - Live tiles: category tabs at 60 % (was 38 %) for contrast.
- **Gallery findings G1-G4:**
  - G1 / G2 (Rental shop / Box / Shelf without cases): a Robolectric renderer artefact, no app change. `Case3DIsolation792RoboTest` (VOLTCAP_CASEDIAG): offset-placed cases 12/12 draw, layer-translated 1/12. Confirmed on hardware by S1's `G_*` screenshots.
  - G3 (TV room / Magazine console name cut): the whole name, or the short one where it doesn't fit (`FullTextOrShort`), never a slice.
  - G4 (Disc station "Super Nintendo CD"): a deliberate abstraction; the "On CD" wording is proposed to the owner, not changed.
- **D64:** pause the idle gameplay clip by default on weak handhelds (`WeakClips`: MemoryBudget.small or a Retroid Pocket Classic).
  - Only while no choice is saved; the same MediaPlayer is paused / resumed.
  - Stronger devices are unchanged. `WeakClipsD64Test`.
- **Defect audit:** all 85 not-closed defects classified (`docs/claude/DEFECT_AUDIT_792.md`, `audit_792` in defects.json). None closed on cloud checks alone.
  - D24: now hardware-dependent (needs a device cold-start sample).
  - D138: fixed in QA tooling. Arctic / Cinema focus lines carry ` row=KEY:COL` (`QaTrace.rowSuffix`, set by `RowCursor`); `focuscheck.py` checks ◀ ▶ against the column inside one row. Self-test `test_row_order_d138`.
- **Hardware sessions S1 / S2 / S4 automated:**
  - New device script `tools/qa/device/sb2session.sh` (QA app only):
    - 2.0 OFF / ON at x1.0 / x1.3, plus x1.3 crowded, per layout;
    - G1 / G2 shots and the D352 Twin icons badge dumps;
    - the D64 on / off samples;
    - a QaClip dump per shot;
    - aborts with nothing pressed if the QA app loses the front; `--restore`.
  - New PC runner `tools/qa/tools/sb2run.sh SERIAL RUN [core|all1|all2]`:
    - guard.js check-target, push, run, pull;
    - grading: `runcheck.py --stills` (new mode), statuscheck, badgecheck;
    - the production app's install state read before / after (FAIL if changed).
- **QA safety fixes found while preparing the sessions:**
  - `coldsample.sh` cold-started the REAL Voltcap. Now the QA app, with qaguard + the launch-block file.
  - `picker.sh` looked for the production package, so every QA screen read UNKNOWN. Now `com.shelf.launcher.qa` (read-only either way).
  - `vqa.sh`:
    - `hooks` restarted `$PKG/.MainActivity`, a class the QA package doesn't have, so the QA app stayed stopped and a following `seq B` reached the home app. Now the full class name.
    - `seq` / `hold` / `onepress` press nothing unless the QA app is resumed.
  - `tools/adb_mcp/legacy_production_scripts.json`: the 106 pre-521 device scripts that still name the production app. guard.js already refuses them; guard.test.js now fails on any NEW one, and the list may only shrink.
- **Test fix:** `Case3DIsolation792RoboTest` frames now send apply notifications (RoboFramesApply529Test rule).
- **Files** (cloud: edited in `app/` directly):
  - Kotlin: `ui/QaTrace.kt`, `ui/HomeCollections.kt`, `ui/LauncherScreen.kt`, `ui/TvRoomHome.kt`, `ui/StyleMagazine.kt`, `ui/StyleLiveTiles.kt`, `ui/StatusLooks.kt`, `data/Features.kt`.
  - Tests: `Case3DIsolation792RoboTest.kt`, `WeakClipsD64Test.kt`.
  - Tools: tools/qa/device/{sb2session,coldsample,picker,vqa}.sh, tools/qa/tools/{sb2run.sh,runcheck.py,focuscheck.py}, tools/qa/selftest/test_qa.py, tools/adb_mcp/{legacy_production_scripts.json,test/guard.test.js}.
  - Docs: DEFECT_AUDIT_792.md, RELEASE_COMPLETION_CHECKLIST.md, DEV_HANDOVER.md, defects.json.
- **Checked:**
  - QA self-tests 286 OK; adb_mcp tests OK;
  - sb2session dry run with stubbed Android tools: 10/10 PASS, and production in front gives ABORT with nothing pressed;
  - full unit suite: 5 276 tests, 1 failure (Case3DIsolation792RoboTest broke the RoboFramesApply529 rule) - fixed, rerun green with the new edits (RoboFramesApply529Test, CategoryStable394Test, StatusAudit790RoboTest + 7 more); static checks strict PASS.
- **NOT TESTED:** everything on hardware (S1-S4).

# Update 791 (30 Nov 2026, cloud session, PR #26 `claude/statusbar-2` - draft, PREVIEW off by default) - Status Bar 2.0 for all 53 layouts, customisation, populated real-art gallery
- **Owner review of 790:**
  - The three directions are approved, with individual attention per layout.
  - Done per the notes:
    - Arcade: themed LED kept.
    - Bar: pills unified into one capsule.
    - Cardboard box: a marking printed on the carton, no paper label or tape.
    - Case flow: validated with real art.
    - Cinema, Night (left), Cube, Storage: kept.
    - Memory card: a soft top shade behind its header and the status in the header's outlined white, for contrast.
    - Classic / Hero: re-rendered populated.
    - Spotlight: previews with its own top and with Voltcap's bar.
- **Every layout designed individually** (`statusPlacement2`, reasons per layout in docs/claude/STATUS_BAR_2_790.md "791"):
  - 20 Floating, 4 Contextual, 25 Integrated.
  - 4 keep their own header (Channel, Pocket x3), which now shows battery + alerts while the preview is on.
  - Header hooks (shared tools: `clearOfStatus`, `besideStatus`, `belowStatus`, `statusHeaderLine(keepWidth, align)`, `statusStartsBelow`): Library, Timeline, File select, Terminal, Pocket camera, Bubbles, Storage, Memory card, Arcade, Bar.
  - Live tiles, Dashboard, Disc station, Magazine and Rental shop start under the cluster.
  - Grid / TV room start under the measured cluster.
  - Circuit board shows ONE clock (the bar's chip readout replaces its own clock LCD; today, with the bar on, both showed).
- **Look refinements (`refined2`):**
  - SEGMENTS become one capsule / one screen status line (Bar, Live tiles, Terminal, Pocket camera).
  - Box: a printed marking on a kraft ground (no tape).
  - Twin desk: a paper slip (its dark ink was invisible over art above its panels today).
  - Memory card: outlined white with the header shade.
- **Graceful crowding:**
  - the cluster never exceeds 58 % of the bar;
  - beside a header that keeps its width, it compacts with its existing StatusFit levels.
- **Smooth, no layout shifts:**
  - SmoothCluster: 240 ms resize from the screen-side edge, the lane measured once;
  - `clearOfStatus` eases in the layout phase (no recomposition per frame), and the first measurement snaps;
  - static SNAP-ANIMATE reviewed.
- **Customisation (preview on):**
  - `StatusBar2Settings` (Appearance > Status bar): per-layout placement override (`Features.statusV2Over`, only placements the layout allows), contextual reveal time (`Features.statusV2Reveal`, default 4 s, Never / 2 / 4 / 6 / 10), interactive live preview of the real bar with "Bring in a notification" / "Connect a controller".
  - New hotkey action "Show the whole status bar" (`HotkeyAction.SHOW_STATUS`, unbound by default - every home button already has a job; investigated, documented).
  - Follow layout / Always / Minimal unchanged.
- **Gallery harness `StatusGallery791RoboTest`** (on request, `VOLTCAP_SBGALLERY=main|variants|all`):
  - REAL RETAIL ARTWORK (12 games, libretro-thumbnails, `tools/qa/tools/fetch_realart.py` -> app/build/realart, never committed), populated library, the style homes' own back layer;
  - all 53 layouts before / after;
  - variants on 12 layouts: themes, x0.85 / x1.5, RP Classic / Flip 2 / Odin / Thor-bottom sizes, charging / low / Wi-Fi off, dark / bright art, Always / Minimal, every override;
  - QA-only TestHooks.statusFake "batt" / "chg" / "wifi".
- **Tests:**
  - StatusAudit790RoboTest v2 pass (CI) now covers all 49 designed layouts and reads VISIBLE bounds (clipped by every ancestor), so a tab scrolled out of sight is not an "overlap": 0 overlaps / 0 off screen.
  - StatusBar2Preview790Test: every layout has a design, the owner's notes pinned, override rules, reveal default.
  - Batch478Test / StatusFit677Test (CubeFacet676iTest.kt) pins updated to the restructured source (StatusFit still on every path; equal coverage, both sides + reserved path pinned).
- **Critical review of the full gallery fixed:**
  - File select / Library squeezed at x1.3 crowded (now besideStatus fallbacks);
  - Live tiles' strip cutting a word;
  - the Box marking off the carton;
  - empty cluster boxes on header-line layouts (offset first in the chain, resize margin).
- **Motion / overrides (owner follow-up):**
  - StatusMotion791RoboTest (CI): monotonic glide, settles < 0.3 s, no overlap, home recomposes 1-2x per change.
  - Fixed on the way: clipped-bounds lane (~7 relayouts per change -> 1), the clock jumping behind the resize clip, per-frame lane during the glide.
  - Override sweep in StatusAudit790RoboTest (CI): every allowed placement x x1.0 / x1.3 / crowded; no overlap, none off screen, controls unchanged, no added focus stop; found Layout Studio's title (now starts under).
- **D342 (release blocker A4, high) - FIXED in code, cloud-verified:**
  - New CI check HomeCut342RoboTest: every style home x KONKR / RP Classic x0.85 / x1.0 / x1.3 / x1.5, long real names, 720 cases. A text is cut when its visible part is < 60 % of its own laid-out height (the device rule).
  - Found and fixed:
    - File select at x1.5 ("Never played" cut at the card foot): the text column is drawn smaller, >= 75 %, when even the one-line block is too tall.
    - Arcade far marquees ("CASTLEVANIA: SYMPHONY OF" with "THE NIGHT" lost): the whole name where it fits, else the title's main part shown whole (the 779 FullTextOrShort pattern); the full name stays the accessible name and is whole on the machine you move onto.
  - Now 0 cut texts. The other layouts listed in D342 (16 Nov) were already fixed by later updates; the measurement confirms it.
  - RP-family hardware homecut recheck: session S2.
- **53 / 53 validated:**
  - 49 designed layouts: overlap + override + navigation sweep.
  - Spotlight / Channel / Hero tiles / Twin showcase also with their own "Status bar" option on; before this they passed trivially for showing no bar.
  - Channel + 3 Pocket native headers with the preview on: no overlapping words, the same controls.
  - Probe nodes: StatusFit's measuring probes are composed, never placed. They can't take focus or be drawn; today's bar has them too.
  - The home's D-pad never routes into the bar (zones: header, shortcuts, music).
- **Pinned AutoTDP QA APK preserved** on `claude/qa-apk-pins` @ a9425f13 (exact bytes, SHA-256 1178d545…, provenance) before the artifact expires 14 Dec.
- **Release phase:** `docs/claude/RELEASE_COMPLETION_CHECKLIST.md` (new): scope proposal for v0.7.1, blockers A1-A9, functional, polish, future, measurable progress.
- **Robustness:** the bar's crowded-room maths and Storage's header width read their own bounds (a second screen / split window), not the window.
- **Files:**
  - data/Features.kt, data/Hotkeys.kt;
  - ui/StatusLooks.kt, ui/HomeChrome.kt, ui/LauncherScreen.kt, ui/SettingsDialog.kt, ui/StatusBar2Settings.kt (new);
  - layouts: ui/StyleArcade.kt, ui/StyleIconBar.kt, ui/StyleMemoryCard.kt, ui/StyleStorageBoxes.kt, ui/StyleLiveTiles.kt, ui/StyleLibrary.kt, ui/StyleTimeline.kt, ui/StyleFileSelect.kt, ui/StyleCircuit.kt, ui/StyleTerminal.kt, ui/StylePocketCamera.kt, ui/StyleBubbles.kt, ui/StyleConsoleHomes.kt, ui/PocketShared.kt, ui/PocketClassic.kt, ui/PocketRibbon.kt, ui/StylePocketQuest.kt;
  - ui/StyleFileSelect.kt, ui/StyleArcade.kt (D342);
  - tests HomeCut342RoboTest (new), StatusGallery791RoboTest (new), StatusMotion791RoboTest (new), StatusAudit790RoboTest, StatusBar2Preview790Test, Batch478Test, CubeFacet676iTest;
  - tools/qa/tools/fetch_realart.py (new);
  - docs/claude/STATUS_BAR_2_790.md, DEV_HANDOVER.md (new, canonical), RELEASE_COMPLETION_CHECKLIST.md (new), HARDWARE_QA_QUEUE.md (HW-41), HANDOFF.md / COWORK_HANDOFF.md / CURRENT_TASK.md pointers.
- **NOT TESTED:**
  - hardware (HW-41: KONKR, RP Classic, Flip 2, Odin 2 Portal / 3 / 3 Ultra, Thor incl. dual screen);
  - transitions in motion and frame pacing;
  - the full LauncherScreen for Classic / Tiles / Hero / Grid / TV (rebuilt from parts in the renders).
- **Awaiting the owner:**
  - visual approval of the 53 per-layout designs (gallery);
  - whether HW-41 joins the next hardware session.

# Update 790 (30 Nov 2026, cloud session, branch claude/statusbar-2 - draft, PREVIEW) - Status Bar 2.0: audit, architecture, first prototypes
- Audit (StatusAudit790RoboTest, all 53 layouts, x1.0 / x1.3, plain / crowded; CLOUD RENDERS):
  - one shared row on 46 layouts (7 draw their own header);
  - every style home loses a full-width 46 dp band, while the bar needs 28 - 40 dp and its cluster 30 - 45 % of the width (crowded x1.3: 60 - 75 %);
  - 0 overlaps today (the band is what keeps them apart);
  - repeated outlined pills (SEGMENTS / CAPSULE on 11 layouts);
  - hardcoded `max(46 / 48 / 44 / 30 dp, bar + n)` insets listed in docs/claude/STATUS_BAR_2_790.md.
- Architecture: three placements chosen per layout (`statusPlacement2`), BAND = today's bar (StatusLooks.kt).
  - INTEGRATED: in the layout's own header line (`statusHeaderLine`, `clearOfStatus`, `besideStatus` - beside the header while it keeps a readable width, else under the cluster, rule 11).
  - FLOATING: a corner cluster with a soft local shade (`statusFloatShade`), no band.
  - CONTEXTUAL: time / battery / picture / what's waiting; the rest in R1; a 4 s peek when something changes.
  - The room is MEASURED (`LocalStatusLane` from the cluster's bounds, `contentTop`, `reach`), replacing `max(46 dp, ...)` for 2.0 layouts.
  - A header that keeps its width (`keepWidth`) makes a crowded cluster compact with its own levels instead of lying over it.
  - Follow layout / Always / Minimal reused unchanged.
- Prototypes (one set per family):
  - Floating: Classic, Hero, Spotlight, Cinema.
  - Contextual: Arcade (readout over the room, sign whole), Case flow, Night, Bar (on its tab line).
  - Integrated: Cube (facet over the library panel), Cardboard box, Storage boxes (tabs on the box-name line), Memory card (status over the game's name).
  - The rest stay BAND until approved.
  - Measured: Bar / Cube / Memory card / Box words start 34 dp higher, Night 21, Arcade 14, Storage 10 (its grid 34), Cinema 10.
- **Off by default**: `Features.statusV2` ("Status bar 2.0 (preview)", Appearance > Status bar; voltcap_features = backed up). Nothing changes for anyone who doesn't switch it on.
- Checks:
  - StatusAudit790RoboTest v2 pass, always in CI: no status piece over the layout's words, none off screen; 12 designed layouts, x1.0 / x1.3, plain / crowded; 0 / 0.
  - StatusBar2Preview790Test: off by default, BAND unchanged, the designed-layout map, no band outside BAND.
  - static_checks --strict PASS.
- Files:
  - data/Features.kt
  - ui/StatusLooks.kt
  - ui/HomeChrome.kt
  - ui/LauncherScreen.kt
  - ui/SettingsDialog.kt
  - ui/StyleArcade.kt
  - ui/StyleIconBar.kt
  - ui/StyleMemoryCard.kt
  - ui/StyleStorageBoxes.kt
  - tests StatusAudit790RoboTest, StatusBar2Preview790Test
  - docs/claude/STATUS_BAR_2_790.md
- NOT TESTED: hardware (KONKR, RP Classic, Flip 2, Odin, Thor, dual screen); themes other than the default; the other 41 layouts.

# Update 779 (30 Nov 2026, cloud session, PR #24) - owner review of Batch 778: Night's console tag, D404 real screenshots, D407 timing, behaviour tests
- Night at x1.3 (owner: "the category / console label is cut awkwardly at the left edge ... instead of exposing an arbitrary
  substring"): the console tag shows the whole official name when it fits on one line, else the console's short name ("SNES") -
  still, whole, never a sliding slice; the full name stays its accessible name. Shared `FullTextOrShort` (FitText.kt);
  collections / test names (no short form) keep FullText. NightConsoleTag779RoboTest (x1.0 / x1.3).
- D404 Pocket Quest (owner: "Render representative games with realistic screenshot aspect ratios and real image content ... If
  screenshots are missing or invalid, do not show meaningless coloured blocks"): the strip and the wide column draw a frame only
  for a shot that has loaded and is a usable picture (`pqShotAspect`: >= 64 x 48 px, 0.5-2.4 : 1), each at its own shape
  (GBA 3:2, SNES 8:7, PS1 4:3, 16:9 - `pqFrameW` / `pqStripFitCount`); while loading or with only broken shots: no frames, the
  column's unused thumbnail slots are empty space (were empty panels). One loader for both (`rememberPqLoadedShots`).
  PqRealShots779RoboTest: drawn game scenes at each console's resolution (SYNTHETIC FIXTURES - no real game captures bundled) plus a
  missing file, a 1x1 stub and a banner strip; PqShotRules779Test (pure).
- D407 (owner: "distinguish intentional animation duration from input lag"): WalkTiming779RoboTest measures per press, on the test
  clock, the first frame the highlight moves (input), the frame the highlighted piece draws the new game (identity) and the frame
  the motion stops (animation) - Stacks n=2 / 20, Cardboard box n=100 / 5, wrap back / wrap forward / forward. See D407 in
  tools/qa/defects.json: no input lag (the screen answers in 1-2 frames); Stacks shows the new game at 48 ms and glides 400 ms;
  Cardboard box's 100-game wrap slides the page first (highlight on the new game at 192-320 ms, settled ~500 ms). CLOUD
  measurement; the handheld's stays HW-35.
- Brittle tests (owner: behaviour over exact source formatting): BadgeLane676Test no longer counts the source line
  `else -> StyleNamePlate(..., lane = lane)`; CoverlessPlateLane779RoboTest renders Cube / Hero tiles (x1.0 / x1.3) with coverless
  long names and achievements and checks no badge covers the name (the safety check on BadgeLane stays).
- Files: ui/FitText.kt, ui/StyleNightMenu.kt, ui/StylePocketQuest.kt; tests PocketNight779Test.kt, WalkTiming779RoboTest.kt,
  CoverlessPlateLane779RoboTest.kt (new), Polish775Test.kt, BadgeLane676Test.kt. Not tested on hardware (HW-35).

# Update 777b + 778 (29 Nov 2026, cloud session, PR #24) - walk identifies the selected game; Night / Bar with unusual names
- 777b (owner: "identify the selected game, not just the highlight's position ... No false PASS"): qaLit(on, game) / qaLitGame
  (test-only semantics QaClip.LitGame) on the 14 art-only layouts (incl. the shared StyleArt, Game shelf's pulled case, Stacks'
  centre); the walk fails a step whose lit element draws another game (WRONG GAME) and a layout where it can read neither a name
  nor a game (NOT MEASURED). Full walk (VOLTCAP_FILLWALK=ALL): 47 / 47 lit every step; 14 / 14 art-only identified every step;
  0 NOT MEASURED; WRONG GAME on 2 of 376 rows - the highlight still travelling 0.64 s after a long wrap (D407; right game at
  150 frames - VOLTCAP_FILLWALK_SETTLE).
- 778 (owner: Night and Bar with unusual names / categories / alignment; D406): NightBar778RoboTest - 8 unusual names (64-char
  title, one 34-letter word, CJK, ™ / —, "B"), SNES's long category name, x1.0 / x1.3. Found and fixed: Bar's small tiles and the
  shared coverless name plate broke words inside ("NieR:Au / tomata"); Night x1.3 cut "Never played" (the console pill took the
  row); Night's unfocused rows all slid at once. Now: plate / tiles keep words whole (still - whole-word lines, condensed to >= 78 %
  where a word needs it, else one still line with a faded end; lines left out would be a cut by rule 11's gate, ShelfTextRoboTest); Bar's focused name whole words, slides if a word is too long; Night's time pill keeps
  its width, the console pill gives way, the tag stays on the frame side; Night's unfocused rows still at their own size with a
  faded end, the focused row slides (owner's D405 rule). FullText's still form keeps a non-shrinking text's size and runs one line
  to the edge (never a word-wrapped first line that hides the rest). Night / Bar don't take the alignment setting (their design) -
  checked.
- Tests: NightBar778RoboTest 4 (0 findings), FillWalk (ALL above), StillCaption775a, PixelCardWords774c, NoArtCaption684, *FullText*,
  Polish775 / 774bc, WholeWords677h, PqShotStrip775b, Align774 - see the commit for the full-suite result. Not tested on hardware
  (HW-35). Files: ui/QaClip.kt, FitText.kt, StyleHomes.kt, StyleNightMenu.kt, StyleIconBar.kt, ShelfHome.kt, StyleCaseStacks.kt +
  12 layouts' marks; tests FillWalk772aRoboTest.kt, NightBar778RoboTest.kt (new).

# Update 780 (30 Nov 2026, cloud session, branch claude/smart-art-fallback) - Smart Artwork: the hero carousel's backdrop
- Automatic only (As designed default, pixel-identical): a game with no hero and no cover gets a backdrop - an app its icon's colour
  field (AppAmbient, cached), a console game its console plate. Files: ui/HeroCarousel.kt (HeroArtlessBackdrop), ui/LauncherScreen.kt
  (passes the game); test SmartArtHero780RoboTest.kt (new). Evidence docs/qa-evidence/cloud-780-smartart. Not on hardware (HW-34).

# Update 779 (30 Nov 2026, cloud session, branch claude/smart-art-fallback) - Smart Artwork refinements (owner review of Batch 778)
- As designed stays the default (existing and new installs); everything below is Automatic only. Artwork overrides untouched.
- Cover in a wide slot presented, not pasted (`PresentedCover` / `CoverInWideSlot`): inset at its own shape with a rounded edge, a
  fine rim and a soft shadow over its own soft copy; on the Voltcap row's wide card above the Play / star / more row. Responsive
  (`WideCoverRules`): a narrow / short slot (Channel) fills with the cover's middle instead of a stamp-sized cover.
- Missing-art plates in the console's colour with grain, light and its logo; white title >= 4.5 : 1 on every console's plate.
- Icons never drawn above 1.5x their decoded size (48 px legacy icons stay crisp).
- Tests: SmartArtRules779Test, SmartArtGallery779RoboTest (CLOUD RENDER, real resolutions), SmartArt776RoboTest threshold for
  the smaller cover. Full unit suite: 5257 tests, 1 failure (that threshold, fixed and rerun green with the Smart Art tests).
  Gallery docs/qa-evidence/cloud-779-smartart. Not tested on hardware (HW-34). Doc: docs/claude/SMART_ART_776.md (779).
- Files: ui/SmartArt.kt, GameCard.kt, StyleHomes.kt, GridHome.kt, SecondScreenHome.kt, AppIcons.kt; tests SmartArt779Test.kt
  (new), SmartArt776Test.kt.

# Update 777 (29 Nov 2026, cloud session, branch claude/smart-art-fallback) - Smart Artwork: As designed default; attractive icon-only wide cards; every wide slot
- Owner: "Automatic currently changes existing users' screens" - Missing wide artwork is now As designed (default, exactly as before
  776) / Automatic / Crop to fill; new pref key missing_art_777. Every 776 / 777 look is behind Automatic.
- Automatic: icon-only apps / Android games get a wide card made from the icon (its colours as a soft field, calm reading side,
  icon whole on the right with light and shadow, sharp at its size, optional title); cover-only games show the whole cover on wide
  slots of every layout (Voltcap row right-aligned clear of the name; style homes, Channel, Live tiles, Grid wide tiles, second
  screen via SmartArt); no-art games a calm plate in their hue with the console logo faint. Cached per app (AppAmbient).
- Tests: ArtFallback776Test 6 (As designed default + pure rules + ambient sampling), SmartArt776RoboTest 1, SharpAppIcon776RoboTest 2,
  SmartArtGallery777RoboTest 1 (tier A pixel-identical under both settings; the icon-only card changes); regressions - see the
  commit. Gallery docs/qa-evidence/cloud-777-smartart. Not tested on hardware (HW-34); not owner-approved.
- Files: data/Features.kt, ui/SmartArt.kt, ui/AppIcons.kt, ui/GameCard.kt, ui/StyleHomes.kt, ui/GridHome.kt, ui/SecondScreenHome.kt,
  ui/SettingsDialog.kt; tests SmartArt776Test.kt, SmartArtGallery777RoboTest.kt.

# Update 776 (29 Nov 2026, cloud session, branch claude/smart-art-fallback) - Smart Artwork Fallback, first slice
- Owner request: tiers A-D for games / apps without landscape art. Inspected the existing pieces first (SmartFill, update 373, Batch
  523 Smart App Artwork, the artwork picker / app-icon override) - design note docs/claude/SMART_ART_776.md.
- Settings › Home › Game look (Wide): "Missing wide artwork" Automatic (default) / Crop to fill (Features.missingArt).
- Tier B: the Voltcap row's Cover look keeps a cover-only game's cover whole over its soft copy on the focused wide card (it cropped
  ~2/3 away); Crop to fill = the old look. Tier C: app icons drawn big load at 288 / 384 px (were 192 blown up); TV banners at their
  own size up to 640 x 360. Fix: the styled capsule's rings ran past the card's edges (clipped). One resolver: ArtFallback (SmartArt.kt).
- Visible change for existing users (Cover look, cover-only games; sharper big app icons) - owner approval needed before merge.
- Tests: ArtFallback776Test 4, SmartArt776RoboTest 1 (top band of the cover visible on the wide card: fails on the old crop),
  SharpAppIcon776RoboTest 1 (hero-size card loads the 384 px icon); regressions IconCells372, WideCapsules373, ThemedIcons371,
  Batch523*, GameCard*, Dock*, Settings*, PixelCardWords774c, NoArtCaption684 - 96 run, 0 failed. Static PASS.
- Evidence (CLOUD RENDER): docs/qa-evidence/cloud-776-smartart. Not tested: hardware (HW-34). Not owner-approved.
- Files: data/Features.kt, ui/SmartArt.kt, ui/GameCard.kt, ui/AppIcons.kt, ui/SettingsDialog.kt; test SmartArt776Test.kt.

# Update 775a-c + 776 audit (29 Nov 2026, cloud session) - D405 still captions; D404 screenshot strip; walk covers all 47 walked layouts; Game Boy family audit
- 775a (owner, D405: "a polished, controlled scrolling-title treatment ... Do not constantly animate titles or shrink them until
  they're unreadable"): FullText gets `still` (opt-in). Where a no-art card's caption can't fit at the readable minimum it no longer
  slides: its lines are laid out as wide as the longest word and drawn a little condensed (never under 78 %, STILL_CONDENSE_MIN),
  else one line from its start with a soft end fade (no "…"). Used by the Voltcap row's unfocused no-art captions only (the focused
  card's name line and the game window show the name whole). Every other FullText unchanged (still sliding where it did).
- 775b (owner, D404: "reposition screenshots responsively rather than disappearing"): Pocket Quest - where the screenshots column
  can't stand beside the buttons (pqShotsWidth 0: KONKR x1.0 / x1.3, RP Classic), the game's screenshots are a strip of small frames
  above the buttons, shown only when that game's text leaves the room (measured per game, inside the game's crossfade - nothing
  else moves). Play Game stays whole on one line; the side column where it fits is unchanged.
- 775c: walk instrumentation finished - QA highlight marks (test-only, QaClip.litMarks) on Coverflow details, Disc station, Magazine,
  Memory card, Orbit, Pocket classic, Rental shop, Storage, Twin desk, Twin icons, Resume; Green core's mark moved after its offset
  (it never moved) plus its game list, and the walk opens Green core's Games page. The walk now fails a step with no highlight
  (never a silent pass) and treats grids (Memory card, Storage, Twin icons, Rental shop) as grids (highlight present + on the right
  game; no direction check). Result VOLTCAP_FILLWALK=ALL: 47 / 47 walked layouts show the highlight on every step (both Fill modes,
  2 / 5 / 20 / 100 games); names checked inside it on 34; problems only on the known by-design / owner-call rows (roadmap).
- 776 (audit only, no model change): Game Boy family - docs/claude/GB_FAMILY_AUDIT_776.md + render sheet (GbFamilySheet776RoboTest,
  VOLTCAP_GBSHEET). No reference-proven error found; GBA stepped thickness BLOCKED on a measured side photo.
- Tests: Polish775Test 3 (pure), StillCaption775aRoboTest 2 (the hopeless caption is pixel-identical 3 s later - the old marquee
  moved; a slightly long word condensed whole), PqShotStrip775bRoboTest + Rpc 4 (strip present above the Play key, Play Game one
  line, not sliding - fails on 774b: no strip); regressions PixelCardWords774c, NoArtCaption684, every *FullText*, PqPlayKeyOneLine681p,
  PqTabs456, WholeWords677h, Polish774bc, LazyRowGoesRound772a, FillWalk REGRESSION rows - 119 run, 0 failed. Static checks PASS.
- Evidence (CLOUD RENDER): docs/qa-evidence/cloud-775ab (Pocket Quest strip KONKR / RP Classic x1.0 / x1.3), cloud-776-gb.
- Files: ui/FitText.kt, GameCard.kt, StylePocketQuest.kt, StyleGreenCore.kt, StyleCoverDetails.kt, StyleDiscStation.kt,
  StyleMagazine.kt, StyleMemoryCard.kt, StyleOrbitDeck.kt, PocketClassic.kt, StyleRentalShop.kt, StyleStorageBoxes.kt, TwinDesk.kt,
  TwinIcons.kt, StyleConsoleHomes.kt; tests Polish775Test.kt (new), GbFamilySheet776RoboTest.kt (new), FillWalk772aRoboTest.kt.
- Not tested: hardware (queued HW-33); not owner-approved.

# Update 774a-d (29 Nov 2026, cloud session) - name / category alignment setting; D404; D405; Fill walk coverage +8 layouts
- 774a (owner request): Settings › Home › Name & logo › Alignment - "Game & app names" As designed / Left / Centre / Right and
  "Category row" As designed / Left / Centre / Right / Like the names, live preview, D-pad via the usual RowChoice. Both As designed
  by default (nothing changes for anyone); per layout through "Save changes for: Only this layout" (LayoutOnly); persistence =
  Features prefs. Applies to the Voltcap row's name line (FocusedLine / LogoAndName: start / centre / end) and the shared category
  bar (pills and the current-category label) on the Voltcap row, Tile home, Grid and Layout Studio; other layouts keep their own
  design and Settings says so. Carousel / "first game wide" keep the name's left start (big logo). Text only - not the R1 Focus
  position, not the artwork; an explicit Console name pin still wins. ui/TextAlignPrefs.kt is the one resolver.
- 774b (D404): Pocket Quest home - screenshots column takes what the buttons leave (40 % max), hidden under 110 dp: "Play Game"
  whole at KONKR x1.0 (screenshots hidden there).
- 774c (D405): no-art card captions keep words whole (FullText wholeWords: hyphen breaks, size to the readable minimum, else slide)
  - fixed the global Pixel UI style and the normal font at x1.3; at KONKR x1.3 pixel the cards are too narrow for one word at the
  minimum, so it slides (owner question).
- 774d: 8 more layouts' highlight marked for the QA walk (test-only); no further Fill bounce; 10 layouts still unmarked (roadmap).
- Tests: TextAlignPrefs774Test 6, AlignSheet774RoboTest 4 (24 combos x Focus Left / Middle x x1.0 / x1.3), AlignSettings774RoboTest 1,
  Polish774bcTest 2, PixelCardWords774cRoboTest 4 (fails on the old caption), regressions (Dock / Chip / CategoryBar / CategoryStable394,
  every *FullText* suite, NoArtCaption, Pq*, WindowWordsSurvey Pocket, EndlessFillLit shards + EndlessOnce 740) - 0 failed. Static PASS.
- Evidence (CLOUD RENDER): docs/qa-evidence/cloud-774a (alignment), cloud-774bc (D404 / D405). Hardware: HW-32.
- Files: data/Features.kt; ui/TextAlignPrefs.kt (new), GameDock.kt, GameCard.kt, LauncherScreen.kt, SettingsDialog.kt, FitText.kt,
  StylePocketQuest.kt, + 8 layout files (qaLit marks); tests Align774Test.kt, Polish774bcTest.kt.

# Update 773a-b (29 Nov 2026, cloud session) - Pocket page keys whole at x1.3; Ribbon order key whole; Fill investigation; roadmap reconciled; font gallery extended
- Owner review of 772a: keep Fill ON continuous; CI on 2c110ba GREEN (Verify 310, both runners); QA tooling checks PASS.
- 773a (owner: fix the sizing, not the font): Pocket classic / ribbon x1.3 "Full details" / "Full list" - two lines at the theme's
  24 sp body line for a 12-13 sp word, horizontal padding only; volt_pixel has no descent, so each line's extra room went above it and
  the first line's was trimmed: "Full" flush on the key's top edge. The Pocket keys use their own line (1.2 x the word) and 3 dp
  inside (SceneKey padV, default 0 - other windows unchanged). Ink 3 px inside; the two-line row 50 px (was 57).
- 773b: Pocket ribbon's Records head - the order key slid in a sliver ("Order: Se"). Measured head: full count + whole key on one
  line where they fit; else "8/12" and the key at its readable minimum on that line; else the key under the count. (A plain wrap
  cost the first achievement its room - AchFirstRow 62 / 76 px - and was dropped.)
- Tests: PageKeyWhole773aRoboTest 32, PocketOrderKey773b (RP Classic + KONKR) 12, PocketHeadForm773bTest 2 (each fails on the old
  code); regressions PlayPlace682ab 104, AchFirstRow + Rpc Pocket 21, WindowWordsSurvey Pocket 30, NativePagesPocket745a 6,
  PocketMedals770a 2 - 221 run, 0 failed. Static checks PASS. Evidence docs/qa-evidence/cloud-773a (CLOUD RENDER).
- Fill (owner: investigate Game shelf, Timeline, Arctic, Hero carousel, Grid, TV room): Hero carousel continuous already (goes round
  from 2 games); Grid / TV case grid (2-D) and the physical shelves (Game shelf, TV spine shelf) left as they are - repeating covers /
  spines would be the unnatural result the owner ruled out; Timeline two ends; Arctic needs a hardware look. CORRECTION: the 772a
  walk measured 28 layouts; 19 have an unmarked highlight (not measured) - listed in docs/ROADMAP_POST_070.md, next batch.
- Roadmap reconciled with v0.7.0: Recomps, START > Categories (several per app) and R1 Focus position (2 supported layouts, 51 not
  offered by design) are released + hardware-checked; Task 1 row placement: code + tests, hardware NOT TESTED.
- Font experiment (claude/pixel-font-descent-exp, owner review): gallery extended with home screens, the global Pixel UI style and
  the controller legend, KONKR + RP Classic, x1.0 / x1.3; before = PR head, after = + font only; 287 guards PASS on that branch.
  New render tool PixelSheet773RoboTest (VOLTCAP_PIXELSHEET=1). Found (not font-related): D404 Pocket Quest home "Play Game" key
  slides at x1.0 KONKR; D405 global Pixel UI Classic card names break inside words.
- Files: ui/WinScenesMore.kt (SceneKey padV), ui/WinScenesStyled.kt, ui/WinPagesPocket.kt; tests PageKeyWhole773aRoboTest.kt,
  PixelSheet773RoboTest.kt; docs/ROADMAP_POST_070.md, HARDWARE_QA_QUEUE.md (HW-30 + 773), defects D404 / D405.

# Update 772a (29 Nov 2026, cloud session) - Fill mode: Dashboard / Side menu go round through every game; hourly task paused; draft PR #24; roadmap
- Owner 29 Nov (high priority): "with Fill mode on the selection bounces between the currently visible games". Reproduced in the
  cloud with a new walk (FillWalk772aRoboTest): every endless home (47 layouts incl. Classic) x 2 / 5 / 20 / 100 games x Fill ON /
  OFF, the D-pad held one way across the end and back, the highlight's place and the game under it recorded each step.
  Root cause: Dashboard and Side menu are lazy rows that went round only with more games than the screen shows
  (rememberLoopRow: games > max(8, fits) - update 174 / 226, meant for Each game once). Fill the row never reached them: with a
  short category the selection ran to the last game and jumped back to the first (3 -> 4 -> 0 drawn 152 px left), round and
  round over the same visible cards. Fix: lazyRowGoesRound - with Fill ON a lazy row goes round from two games (the copies Fill
  asks for); Each game once keeps the old rule. After: DASH / SIDE n = 2 / 5 / 20 / 100 Fill ON - the highlight stays put and the
  row slides through every game both ways (0 problems); Classic clean in every case before and after.
- Also found by the walk, NOT changed (both Fill modes, design questions in docs/ROADMAP_POST_070.md): Game shelf (bookcase shows
  every spine; wrap returns to the first), Timeline (two ends), Arctic hub (cursor side changes at the wrap), 2-D grids (Library,
  Circuit, Live tiles - next row by design). Not walked: Hero carousel, Grid, TV room (not style homes; Grid / TV room use the
  same "more games than fit" gate - a grid walk and an owner decision on Fill in grids come first).
- Tests: FillWalk772aRoboTest (CI rows: Dashboard / Side menu Fill ON 2 / 5 / 20 / 100 + Classic both modes; fails on the old
  code - BOUNCE at every wrap), LazyRowGoesRound772aTest 2; regression FollowFocus*, *Endless*Test, EndlessFillLit shards,
  EndlessOnceRoboTest (results in the PR). Hardware: HW-31 OPEN.
- Workflow: the old hourly task is PAUSED (enabled=false; branch, commits, history kept); its last run (771a name scrims) merged
  here first. Fresh-session check of the saved environment: SETUP SCRIPT WORKED (SDK + local.properties + variables present
  before the session started). Draft PR https://github.com/dzepdzep/Voltcap/pull/24. docs/ROADMAP_POST_070.md: post-v0.7.0
  workstreams (visual, D403 font, performance, Switch / Switch 2 native runtimes, PXPlay per-game PS5, the rest) with states.
- Pixel font experiment: branch claude/pixel-font-descent-exp (descent 374; outlines identical), gallery
  docs/qa-evidence/pixel-font-exp/ - owner review, not merged.
- Files: ui/EndlessRow.kt; tests ui/FillWalk772aRoboTest.kt; docs/ROADMAP_POST_070.md, docs/claude/HARDWARE_QA_QUEUE.md (HW-31),
  HANDOFF.md, AUTORUN_LOCK.md.

# Update 770a (29 Nov 2026, cloud session) - cloud-first workflow after v0.7.0; dev line merged; premium polish: Pocket camera ALBUM, Pocket classic MEDALS, "Order: Set"
- Workflow (owner 29 Nov): cloud-first, the PC only for real-handheld ADB and release signing. docs/claude/LOCAL_ADB_HANDOFF.md
  (commands, branches, the "QA app for handhelds" artifact as the only device build, cloud environment settings) and
  tools/cloud/hw_handoff.py (+ test_hw_handoff.py 5/5): one packet per hardware request for Claude Code running locally on the
  PC - exact commit, CI artifact + SHA-256, USB serials, Level 1 rules, the HW sections, where evidence goes. Refuses an
  unpushed / dirty commit. CLOUD_DEVELOPMENT.md points at it.
- Cloud toolchain verified 29 Nov (4 cores / 15 GB, JDK 21 running Gradle 9.5, Java 17 bytecode as CI): setup_android.sh
  (platform 36, build-tools 36, NDK 28.2, CMake 3.22.1), :app:compileDebugUnitTestKotlin 6m45s cold, targeted Robolectric
  tests, static checks, PageSheetRoboTest renders (VOLTCAP_SHEET) in ~1 min.
- Merged `claude/qa-0672-repair` 762a-769a into this branch (it was cut before v0.7.0; not on main). Conflicts: SUMMARY /
  defects.json kept both sides, AUTORUN_LOCK holder none here.
- Polish, found in the cloud render of the game windows at KONKR size (CLOUD RENDER evidence, handheld NOT TESTED - HW-30):
  - Pocket camera ALBUM (D400 fixed in code): the order key read "ORDER SET ORDER" / "ORDER LATEST EARNED FIRST" and slid in
    half the row ("ORDER S") - one camera word per order (cameraOrderWord), the key as wide as its words, the meter yields
    (3 cells min), the key's plate centred on the count's line; entry lines (number / title / award) no longer touch; a closed
    entry says the day ("GOT 2026-11-01"), the time joins when opened. A third entry now fits at x1.0.
  - Pocket classic MEDALS: the title's descenders ran into "GOT <date>" - room for the pixel font's descender under the title.
  - D403 (new, root cause): volt_pixel.ttf declares descent 0 while its glyphs reach -374/1000. Worked around where seen; the
    font fix (descent 374) would reflow every pixel layout - PROPOSAL for the owner, with a side-by-side first.
  - "Order: Set order" on ~40 layouts' Achievements pages: TrophyOrder.afterOrder ("Set"; the other orders unchanged) after
    any Order / Sort prefix (43 call sites); the settings list keeps "Set order". OrderWords770aTest scans the sources.
  - D336 was stale (fixed by 676r / D340) - status corrected.
- Tests: CameraAlbum770aRoboTest 2/2, CameraAlbumWords770aTest 3/3, PocketMedals770aRoboTest 2/2, OrderWords770aTest 2/2 (each
  fails on the old code: "ORDER SET ORDER", the slide, 0 px gaps); regression NativePagesCamera737aTest 4, NativePagesPocket745aTest
  6, PreviewFixes682bbTest 10, ListHeadTurn682arTest 8, AchFirstRowRoboTest CAMERA + POCKET* 24, WindowWordsSurvey682Test CAMERA /
  POCKET* / NIGHT 36 (+14 skipped by design) - 117 run, 0 failed. Static checks PASS (summary unchanged), QA selftests PASS.
  Full suite: CI on push.
- Files: data/Features.kt; ui/WinPagesCamera.kt, PocketShared.kt, WinPagesPocket.kt, GameWindow.kt and the 39 WinPages*.kt with an
  order key; test ui/CameraAlbum770aTest.kt; tools/cloud/hw_handoff.py, test_hw_handoff.py; docs/claude/LOCAL_ADB_HANDOFF.md,
  CLOUD_DEVELOPMENT.md, HARDWARE_QA_QUEUE.md (HW-30); tools/qa/defects.json (D336, D400, D403). Cloud edits go straight into
  app/ (no src_copy step). Not merged, not released; main / v0.7.0 untouched.

# Update 771a (29 Nov 2026, cloud run) - P12 contrast part 3: white names over cover art readable on any art
- CI first: Verify 310 on 89cd136 (770a) GREEN.
- Found: four white name labels over cover art (Live tiles, Console hub's focused tile, Icon bar's small tiles, the 462
  category tiles) used one gradient from fully clear at the label's top to 0.6-0.85 black at its bottom - the name's first
  line sat on ~10-30 % black: on a white / pale cover ~1.2-2.5:1.
- Fix: one shared shade, Modifier.nameScrim (ui/NameScrim.kt): it fades in ABOVE the text (the bottom-aligned label grows
  upward by 6-12 dp, the text stays exactly where it was) and holds at least 0.6 black behind the text (white >= 5.7:1 even
  on pure white art); each layout's own bottom darkness kept. Sizes, fonts, layout and focus untouched.
- Test: NameScrim771aTest 4/4 (the old shade failed on white art; every text row >= 4.5:1 on white / pale / grey / black
  art for each site's box; soft fade + bottom kept; the four sites use the shade) + LiveTileContrast770aTest 4/4. Compiled:
  :app:compileDebugUnitTestKotlin (cloud); tests run with plain JUnit on the compiled classes because Gradle's test task hit
  Maven Central 429 (infra) three times. Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 771a).
- Files: app/src/main/java/com/shelf/launcher/ui/NameScrim.kt (new), StyleLiveTiles.kt, StyleConsoleHomes.kt,
  StyleIconBar.kt, CategoryLooks462.kt; app/src/test/java/com/shelf/launcher/ui/NameScrim771aTest.kt; docs.

# Update 770a (29 Nov 2026, cloud run) - P12 contrast part 2: Live tiles' shortcut tiles readable with their white type
- CI first: Verify 310 on 38dc3d1 (769a) and 330d7ac GREEN. The 26 Nov 07:18 lock was 3 days old (that run never released
  it) - taken as stale.
- Found in 769a, fixed now: the Live tiles home's bottom shortcut tiles write a white icon and label on the Live colour (the
  first tile: theme accent, the game's hue or green) - on the theme accent that was ~2.5:1 (Voltcap orange) down to ~1.3:1
  (yellow themes).
- Fix: liveTileBg (StyleLiveTiles.kt) - a tile colour that doesn't reach 4.5:1 with white gets darker only, hue / saturation /
  alpha kept, just far enough (the same tone the 769a status bar uses, so bar and tile match); the green (5.4:1) and the dark
  slate tiles come back unchanged. White type, sizes, layout, focus border and the small focus dot untouched.
- Test: LiveTileContrast770aTest 4/4 (every theme's accent tile >= 4.5:1 with white; game hues every 5 degrees; green / slate
  unchanged; a yellow tile deepens with its hue kept, not pushed to black, alpha kept; source check). BarContrast769aTest 4/4.
  Compiled: :app:compileDebugUnitTestKotlin (cloud). Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 770a).
- Files: app/src/main/java/com/shelf/launcher/ui/StyleLiveTiles.kt, app/src/test/java/com/shelf/launcher/ui/LiveTileContrast770aTest.kt;
  docs (matrix P12, HANDOFF, HW queue, dashboard).

# Update 682be (26 Nov 2026) - v0.7.0 release candidate: Heat guard status on top, QA x1.3 reaches Settings and the R1 panel, version 0.7.0 (81)
- Owner GO (26 Nov 06:37): release v0.7.0 from `claude/v070-rc` once the release checks pass.
- Heat guard sheet: the "Now: ..." status (active restriction, vendor throttling) is the first line under the title - seen
  without scrolling at x1.0 and x1.3 (KONKR / RP Classic QA app, simulated tuner). The switch stays the first focus.
- QA only: `voltcap_test_scale` now reaches the Settings window and the R1 sheet (each a Dialog window providing its own
  density); null in production -> unchanged. Hardware: Performance page x1.3 on both, R1 panel x1.3 on RP Classic.
- Version 0.7.0 / versionCode 81 staged.
- QA findings for v0.7.1 (not release blocking): R1 panel tile labels crowd at x1.3 (RP Classic); KONKR R1 Device-tab tap
  in tunerprev hits the volume slider at x1.3 (guard put the volume back each time, D402).
- Files: ui/R1Extras.kt, ui/NotificationsPanel.kt, ui/SettingsDialog.kt, app/build.gradle.kts, tools/qa/device/tunerprev.sh.

# Update 682bd-2 (25 Nov 2026, live session) - v0.7.0 functional + data-integrity audit, Heat Guard rework, R1 Heat guard tile, Recents profile restore
- Audit report: docs/claude/AUDIT_0.7.0.md (also the project doc claude/AUDIT_0.7.0.md). Upgrade v0.6.73 -> v0.7.0 on both
  handhelds (QA app): 0 setting changes. Backup / restore / snapshot / cross-device import / migrations twice: identical
  (DataIntegrity682bdTest). Restart, rescan, layout previews, Edit Home discard: 0 changes (persist682.sh). HW-28 walk x1.3:
  56 runs, 0 launches, 56 confirmations cancelled, Play in place; popup gate 112 / 112 PASS after D397.
- Heat Guard: smoothed hottest-core reading, Gentle / Balanced / Aggressive, small % steps, hysteresis, recovery, limits under
  the firmware's first trip, firmware thermal never written; shown apart from the saved profile. R1 Heat guard tile (Device
  tab; hold = choices + status). A library Android game brought back from Recents gets its own profile (never guessed for
  emulator games). TuneSim: QA-only simulated tuner hardware + hooks; QA prefs dump hook.
- Fixed: D395 (watchdog), D396 (chain stdout), D397 (key row stopped between keys), D398 (gate false readings), D401
  (tuner_stock travelled with backups). Open minor: D399, D400.
- Tests: TuneOverride682bdTest 9, HeatGuard682bdTest 13, DataIntegrity682bdTest 5, StorePersistence682bdTest 2, selftests.
  Not tested: real clocks on AYN / Retroid (QA app never uses root), HW-28 walk at x1.0, Save Sync on hardware.
- Files: device/tune/{HeatGuard,TuneSim,TuneModel,Tuner,TuneHardware,TuneService,GameNotification,GameExtras}.kt,
  device/DeviceControls.kt, ui/{QuickSettings,R1Extras,TunerContent,GamePopupStatus,TestHooks,QaPrefsDump}.kt, MainActivity.kt,
  LauncherViewModel.kt, data/SettingsScopes.kt, tests above, tools/qa/{device/persist682.sh,tunesim682.sh,r1heat682.sh,
  qachain.sh,winguard.sh; tools/persistdiff.py; builds.json; defects.json}. Production untouched; no merge, no release.

# Update 682bd (25 Nov 2026, live session) - per-game performance profile: an explicit Underclock Off, and whose profile runs
- Audit (owner 25 Nov 20:58, "Underclock Off came back as AutoTDP Balanced · Underclock Light"): a game's saved Off is kept
  (TuneStore per_game under the game's stableKey = the package for an Android game; the launch reads the same key); AutoTDP moves
  the underclock only when it is "With power" (AUTO); the one-time migration (uc_with_power) only converts data from before
  Update 237. "AutoTDP Balanced · Underclock Light" = a profile whose underclock is With power (AUTO + Balanced = Light) - most
  likely the device-wide one: returning to Voltcap ends the game's profile, and a game brought back from Android's recents (no
  Voltcap launch) runs the device-wide profile; the notification never said whose profile it showed. Production prefs not read
  (the tool guard refuses the real app's files).
- Changes: TuneResolve (one rule for the launch and the popup), TuneSource + TunerStatus.sourceKind (Game / App / Emulator /
  Console / Device-wide), notification power line names the source and says "(with power)" or "Underclock Off"; tuner Now card
  and profile summaries the same; every save writes the migration flag (a profile saved now is never migrated). Heat guard
  (opt-in) can still lower an explicit Off while hot - shown as "hot: N lower"; owner decision pending.
- Tests: TuneOverride682bdTest (9: restart, legacy migration, flag on every save, backup restore, AutoTDP vs Off, resolve order,
  same key settings / launch, copy-to-console, source labels) + Tuner373 / 710a / Readability476 - PASS. Static checks unchanged.
- Files: device/tune/TuneModel.kt, Tuner.kt, GameNotification.kt, ui/TunerContent.kt, ui/GamePopupStatus.kt, test
  device/tune/TuneOverride682bdTest.kt. Hardware: NOT TESTED (QA app build pending). Production untouched.

# Update 682aw-682ba (25 Nov 2026, live session) - feature QA done, Disc station's own pages (53 / 53), v0.7.0 preview capture
- 723a / 724a / 725a hardware QA (QA app, both handhelds, x1.0 + x1.3): Focus position, Recomps + START Categories incl. touch,
  Collections picker + an existing custom collection, restart / rescan / same record - PASS. The QA text-scale switch did not reach
  ShelfDialog / ShelfMenuDialog windows (fixed QA-side, WithTestScale; re-runs PASS). APK-update persistence NOT TESTED on
  hardware (the install guard allows the QA app only). HooksIsolated682awTest PASS.
- Arcade B: experimental branch claude/exp-arcadeb-focus only (focus save no longer rebuilds the home; ~40-50 % fewer rebuilds,
  fewer slow frames; the ~100 ms change stall NOT improved). Not merged (owner 25 Nov 12:48).
- 682az / 682az2: Disc station's tracks play its own DISC INFO / PROGRAM / SETUP pages on the deck's LCD (WinPagesDisc.kt); Play
  stays put (it moved before). 3,058 tests, 0 failures. Native pages 53 / 53 implemented; not owner-approved.
- 682ba: p2review gallery mode, galchain.sh (runs of <= 15 layouts inside the 15-minute guard), gallery070.py (HTML + ZIP);
  Green core's window from the QA hook in p2review (its home A is a menu). Capture on both handhelds at x1.0 / x1.3 (owner allowed
  the full run for this gallery only).
- Files: app/src/main/java/com/shelf/launcher/ui/{WinPagesDisc.kt (new), WinScenesMore.kt, DialogChrome.kt}; tests
  NativePagesDisc682azTest (new), DiscTracks673Test, AchFirstRowRoboTest, ShelfTextRoboTest; tools/qa/device/{p2review.sh,
  galchain.sh (new)}; tools/qa/tools/{appcat.py, gallery070.py (new)}; selftest TestIsoab682ay on the experimental branch.
- Not tested: Disc station popclip on hardware; class C functional hardware QA (HW-28); owner visual approval of all 53.

# Update 769a (26 Nov 2026, cloud run) - P12 contrast: status-bar type readable on its own box, every layout x theme
- CI first: Verify 310 on 1b08d00 (768a) GREEN.
- Matrix P12, contrast. Every home layout's status-bar look (53 layouts x every theme x dark / pale backdrop, theme-coloured
  variants too) was measured: type on its own box (alpha >= 0.6, laid over the theme's background, or white where the layout
  has a pale backdrop) against 4.5:1, a specified accent (points, progress line) against 3:1.
- Found: Live tiles (theme colour, dark) wrote white on the theme's accent at 92 % - 200 of 203 themes below 4.5:1 (Voltcap
  orange 2.5:1, a yellow theme ~1.3:1); its pale-backdrop accent on 22 themes, and small misses on the Lobby theme's Side menu
  / Disc station / Circuit / Console stack bars.
- Fix: legibleBar (StatusLooks.kt) runs every look statusLookFor returns through one guard: looks that read come back
  unchanged (same instance); white / black type keeps its colour and the box gets a deeper / paler tone of the same hue (the
  Live tiles' bar: deeper tile, white type as designed); a tinted ink / accent only has its lightness moved (legibleOn, hue
  kept); white or black only when nothing else reaches. Pocket camera's four-shade palette is left as designed
  (StatusLook.ownPalette; its lightest-on-second shade is ~3.2:1) - owner decision recorded.
- Test: BarContrast769aTest 4/4 (Robolectric: every layout x theme x backdrop with defaults and with the theme-coloured
  variants; the guard is settled; only Pocket camera opts out; Live yellow / orange tiles deepen with white type; a tinted LCD
  ink moves itself; readable / boxless looks untouched; source check). Fails on 768a (helper missing / 57 unreadable looks).
  Compiled: :app:compileDebugUnitTestKotlin (cloud). Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 769a).
- Files: app/src/main/java/com/shelf/launcher/ui/StatusLooks.kt, app/src/test/java/com/shelf/launcher/ui/BarContrast769aTest.kt;
  docs (matrix P12, HANDOFF, HW queue, dashboard, owner actions).

# Update 768a (26 Nov 2026, cloud run) - P12 touch size: thin tap controls checked, Compose's touch target locked in by a test
- CI first: Verify 310 on 035c194 (767a) GREEN.
- Matrix P12, touch size >= 24 dp. Source scan of tap / drag targets drawn smaller than 24 dp: the music players' seek bars
  (MiniSeekBar 10 dp, NowPlayingPanel 18 dp, SeekBar 20 dp) and the mini player's 18 dp play / skip keys. The popup keys were
  settled in update 487.
- Tried and dropped: a layout helper giving the bars a 24 dp hit box with the same room in the row. A Robolectric test showed
  the old 10 dp bar already took a tap 4 dp (and 10 dp) off its edge, inside a panel with its own tap handler: Compose widens a
  pointerInput node's hit area to ViewConfiguration.minimumTouchTargetSize (48 dp) when nothing else is directly under the
  finger. No app code changed; the approved player designs stay as they are.
- Test: SmallTapTargets768aTest 4/4 (a thin bar takes taps 4 / 10 dp off its edge, not the panel's; 33 dp away the panel gets
  it; a key directly under the finger wins over the bar next to it; no app-wide ViewConfiguration override in the sources) -
  guards the safety net against a Compose update or an override. TapButtonLabels767aTest 3/3. Compiled:
  :app:compileDebugUnitTestKotlin (cloud; Maven Central 429 once, Google mirror). Static checks [PASS]. Full suite: CI.
  Hardware NOT TESTED (HW-24 768a: near taps on the three seek bars).
- Files: app/src/test/java/com/shelf/launcher/ui/SmallTapTargets768aTest.kt; docs (matrix P12, HANDOFF, HW queue, dashboard).

# Update 767a (26 Nov 2026, cloud run) - P12: TalkBack names for icon-only tap controls
- CI first: Verify 310 on b08dfd9 (766a) GREEN.
- Matrix P12 (TalkBack labels). Icon-only controls that react only to raw taps (pointerInput / detectTapGestures) had no
  name, no role and no click action - TalkBack read nothing and could not press them: Icon bar's three round buttons next to
  Play (Options, Save sync, Achievements) and the classic card's favourite star + More dots (GameCard MiniIcon). The other
  tap-only icon controls found by a scan already carry a name or sit next to their own text.
- Fix: shared modifier tapButtonSemantics(label, action) in DialogChrome.kt (contentDescription, Role.Button, onClick action
  named like the control); BarRound / MiniIcon take a label ("Options", "Save sync", "Achievements", "Add to favourites" /
  "Remove from favourites", "More options"). Touch, controller focus (StyleNav), look and second screen unchanged.
- Test: TapButtonLabels767aTest 3/3 (Robolectric: name, Button role, the semantics click presses it once; source checks of
  both controls - fails on 766a: tapButtonSemantics missing). Compiled: :app:compileDebugUnitTestKotlin (cloud). Static checks
  [PASS]. Full suite: CI. TalkBack on a handheld NOT TESTED (HW-24 767a).
- Files: app/src/main/java/com/shelf/launcher/ui/DialogChrome.kt, ui/StyleIconBar.kt, ui/GameCard.kt,
  app/src/test/java/com/shelf/launcher/ui/TapButtonLabels767aTest.kt; docs (matrix P12, HANDOFF, HW queue, dashboard).

# Update 766a (26 Nov 2026, cloud run) - P5 polish: Constellation's info column ends above the legend; the console in the light opens on a tap
- CI first: Verify 310 on dd3f057 (765a) GREEN.
- P5 third-priority polish, Constellation. KONKR 640 x 427 dp: the info column under the console in the light starts at
  0.64 h (273 dp) and grew down unbounded; above the legend (54 dp, as Generations keeps) it had ~100 dp. A two-line 24 sp
  name + facts + favourites needed ~103 dp at x1.0 and ~155 dp at x1.3 with the facts wrapped - ~55 dp behind the legend.
- Fix (CategoryLooks.kt): the column bounded (constellationInfoRoom = 0.36 h - 54 dp, min 44 dp; CONST_INFO_TOP 0.64 kept,
  under the object's foot at 0.60), the name weighted (gives way first: shrinks to 14.4 sp, then slides; reserve off), the
  facts (up to two lines) and favourites through FullText; "1 favourite" singular. Touch: the console in the light and its
  info take lookTap (a tap opens it; before only the dimmed ring node did). Ring, keys, second screen unchanged; rule 14
  unaffected (no new transition).
- Test: ConstellationInfoRoom766aTest 3/3 (fails on 765a: helpers missing; old overflow case asserted > 50 dp),
  CategoryLooksInventory759aTest 4/4, CategoryStable394Test 6/6, GenerationsInfoRoom761aTest 3/3. Compiled:
  :app:compileDebugUnitTestKotlin (cloud; one Maven Central 429, retried). Static checks [PASS]. Full suite: CI. Hardware NOT
  TESTED (HW-24 766a).
- Files: app/src/main/java/com/shelf/launcher/ui/CategoryLooks.kt,
  app/src/test/java/com/shelf/launcher/ui/ConstellationInfoRoom766aTest.kt; docs (CATEGORY_STYLES_P5, matrix P5, HANDOFF, HW queue,
  dashboard).

# Update 765a (26 Nov 2026, cloud run) - P5 polish: Pocket Dashboard's preview text stays inside the panel
- CI first: Verify 310 on b995c00 (764a) GREEN.
- P5 third-priority polish, Pocket Dashboard. KONKR 640 x 427 dp: the preview is 46 % of the height (~196 dp); inside its
  26 dp padding the text column had 144 dp. Facts + a two-line 30 sp name + games / favourites + "Last played" needed ~170 dp
  at x1.0 and more at x1.3 (any name) - the vertically centred column overflowed both ends of the rounded, clipped panel: the
  facts line and the last-played line were cut.
- Fix (CategoryLooks.kt): top / bottom padding 18 dp (sides 26 as before, DASH_PAD_H / DASH_PAD_V); the column bounded
  (dashboardTextRoom = preview less padding); the name weighted (gives way first), line height 1.133 em (= the old 34 sp at
  30 sp, now follows the shrink) and its largest size from the room (dashboardNameSp: 30 sp at x1.0 KONKR, ~24 sp at x1.3,
  30 sp on the Thor's top screen; never below 18), so even a name that slides is whole in height; facts through FullText
  (one line, slide if long). Icons row, glide, keys, second screen unchanged; rule 14 unaffected (no new transition).
- Test: DashboardTextRoom765aTest 3/3 (fails on 764a: helpers missing; old 144 dp overflow cases asserted),
  CategoryLooksInventory759aTest 4/4, CategoryStable394Test 6/6. Compiled: :app:compileDebugUnitTestKotlin (cloud). Static
  checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 765a).
- Files: app/src/main/java/com/shelf/launcher/ui/CategoryLooks.kt,
  app/src/test/java/com/shelf/launcher/ui/DashboardTextRoom765aTest.kt; docs (CATEGORY_STYLES_P5, matrix P5, HANDOFF, HW queue,
  dashboard).

# Update 764a (26 Nov 2026, cloud run) - P5 polish: Grid's ▲ ▼ stay in the column, ◀ ▶ in the row
- CI first: Verify 310 on 46666fc (763a) GREEN (the D358 Case flow flake did not recur).
- P5 third-priority polish, Grid (wide cards in two rows, filled column by column). ▲ ▼ stepped through the list (index ± 1,
  wrapping): ▲ on a top card jumped to the previous column's bottom, ▼ on a bottom card to the next column's top, ▼ on the
  last card of an odd count wrapped to the very first; ◀ from the first card landed in the middle column, ▶ from a bottom
  card skipped the shorter last column.
- Fix: gridStep (CategoryLooks.kt, pure): ▲ ▼ stay inside the column and stop at its top / bottom / an empty slot; ◀ ▶ keep
  the row and wrap round the columns (a shorter last column gives its card); picked up (Start / hold) it stops at the ends.
  Used by platformBrowserKey only for Grid's two-row case (other looks unchanged). A picked-up card's hint reads "◀ ▶ ▲ ▼"
  with wide cards (tall cards: one row, "◀ ▶"). Text room checked: KONKR x1.3 card ~141 dp high, logo + name + count ~107 dp.
- Test: GridSteps764aTest 5/5 (fails on 763a: gridStep missing; old index ± 1 values noted per case), CategoryLooksInventory759aTest
  4/4, CategoryStable394Test 6/6, PlatformBrowserFullText678jTest 1/1. Compiled: :app:compileDebugUnitTestKotlin (cloud).
  Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 764a).
- Files: app/src/main/java/com/shelf/launcher/ui/CategoryLooks.kt, app/src/main/java/com/shelf/launcher/ui/PlatformBrowser.kt,
  app/src/test/java/com/shelf/launcher/ui/GridSteps764aTest.kt; docs (CATEGORY_STYLES_P5, matrix P5, HANDOFF, HW queue, dashboard).

# Update 763a (26 Nov 2026, cloud run) - CI flake triage + P5 polish: System Vault's reader screen wraps, Wall's count whole
- CI first: Verify 310 on 7c5bf06 (762a) RED on one of two runners: EndlessFillLitRoboTestShard3 [CASEFLOW n=5 fill=true]
  "Unsupported concurrent change during composition" (Compose Recomposer.applyAndCheck; a state written by composition and by
  another thread in the same frame). The twin runner (ubuntu-latest) ran the same suite on the same commit GREEN; 762a touched
  only Slides' text (not Case flow). Recorded as flaky-test defect D358 (stack from the CI test report; the writer is not
  identified - candidates noted); this push re-runs the suite. No assertion weakened.
- P5 polish, System Vault: the reader's screen is ~202 dp of text width on the KONKR (640 x 427 dp); in monospace at x1.3 its
  "READING  ·  <SYSTEM>" header and its count / favourites / maker / year line need ~280 dp and only slid on one line. Both now
  wrap onto a second line first (VAULT_SCREEN_LINES = 2, reserved - the covers between them keep one height from system to
  system: ~90 dp KONKR x1.3, ~36 dp on a 360 dp-high phone). Rack modules, reader, motion and keys (▲ ▼) unchanged.
- Wall: the game count was a plain one-line Text in an editable box (cut when the box was made smaller in the wall editor) -
  now FullText (shrink, then slide; no reserve; box unchanged).
- Test: VaultWallText763aTest 3/3 (source guards fail on 762a), PlatformBrowserFullText678jTest 1/1 (FullText count 9 -> 10),
  SlidesFactsFullText762aTest 2/2, CategoryLooksInventory759aTest 4/4, CategoryStable394Test. Compiled:
  :app:compileDebugUnitTestKotlin (cloud). Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 763a).
- Files: app/src/main/java/com/shelf/launcher/ui/CategoryLooks.kt, app/src/main/java/com/shelf/launcher/ui/PlatformBrowser.kt,
  app/src/test/java/com/shelf/launcher/ui/VaultWallText763aTest.kt,
  app/src/test/java/com/shelf/launcher/ui/PlatformBrowserFullText678jTest.kt; tools/qa/defects.json (D358); docs.

# Update 762a (25 Nov 2026, cloud run) - matrix P5 polish: Slides' game count and maker / year line are never cut
- CI first: Verify 310 on 776a3c1 (761a) GREEN.
- P5 third-priority polish, third look (Slides). The slide's parts sit in boxes of a fixed share of the slide; the name and
  logo lines went through FullText (678j), but the game count and the maker / year line were plain one-line Texts that clip.
  On the KONKR (640 x 427 dp) the maker box is 192 dp wide: the built-in "MICROSOFT 2005" at x1.3 already needs ~179 dp, a
  scraped maker ("Sony Computer Entertainment 1994") or a box made smaller in the slide editor was cut off; "123 Games
  (45 Favorites)" at x1.3 needs ~290 of the count box's 320 dp.
- Fix (PlatformBrowser.kt SlidePart COUNT / MAKER): both through FullText (shrink to the readable minimum, then slide), no
  reserved height - the boxes and the slide's layout (and saved slide designs) are unchanged. Keys / swipe unchanged
  (◀ ▶, AnimatedContent keyed by the platform you're on, not a home category change).
- Test: SlidesFactsFullText762aTest 2/2 (source guards fail on 761a; maker box is tight at x1.3), PlatformBrowserFullText678jTest
  1/1 (FullText count 7 -> 9, still 0 ellipses), CategoryLooks527Test 7/7. Compiled: :app:compileDebugUnitTestKotlin (cloud).
  Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 762a, ~1 min KONKR).
- Files: app/src/main/java/com/shelf/launcher/ui/PlatformBrowser.kt,
  app/src/test/java/com/shelf/launcher/ui/SlidesFactsFullText762aTest.kt,
  app/src/test/java/com/shelf/launcher/ui/PlatformBrowserFullText678jTest.kt; docs (CATEGORY_STYLES_P5, matrix P5, HANDOFF,
  HW queue, dashboard).

# Update 761a (25 Nov 2026, cloud run) - matrix P5 polish: Generations' info block never rises into the handheld lane
- CI first: Verify 310 on 3beb14f (760a) GREEN.
- P5 third-priority polish, second look (Generations). Arithmetic on the KONKR (640 x 427 dp): the line sits at 46 % of the
  height, the focused handheld (scale 1.15) and its year end ~291 dp down, the info block's bottom is 54 dp above the screen's
  foot, so the block has ~82 dp. At x1.3 a two-line name needs ~125 dp; the block (unbounded, growing upwards) covered the
  focused handheld and its year.
- Fix (CategoryLooks.kt GenerationsLook): the block's height is capped at the handheld lane's foot (generationsInfoRoom;
  GEN_AXIS / GEN_YEAR_W / GEN_INFO_BOTTOM shared with the drawing; 56 dp minimum for short phone screens). The name has
  weight(fill = false), so the generation line and the facts (two lines) are measured first and the name gives way: FullText
  shrinks it to 10 sp, then slides it - never "...". The generation line and the facts now go through FullText too (they slide
  instead of being cut). At x1.0 a one-line name is unchanged.
- Test: GenerationsInfoRoom761aTest 3/3 (room arithmetic: x1.0 fits, x1.3 old need > room, the name keeps a readable line,
  phone minimum; source guards fail on 760a); StagePlateRoom760aTest 2/2, CategoryStable394Test 6/6. Compiled:
  :app:compileDebugUnitTestKotlin (cloud; Maven Central 429 twice, retried). Static checks [PASS]. Full suite: CI. Hardware
  NOT TESTED (HW-24 761a, ~1 min KONKR).
- Files: app/src/main/java/com/shelf/launcher/ui/CategoryLooks.kt,
  app/src/test/java/com/shelf/launcher/ui/GenerationsInfoRoom761aTest.kt; docs (CATEGORY_STYLES_P5, matrix P5, HANDOFF, HW queue,
  dashboard).

# Update 760a (25 Nov 2026, cloud run) - matrix P5 polish: System Stage's museum plate never rises over the plinth and the object
- CI first: Verify 310 on 359aa12 (759a) GREEN.
- P5 third-priority polish, first look (System Stage). Arithmetic on the KONKR (640 x 427 dp, plinth 26 % of the height): the
  plate's room on the plinth front is ~83 dp; at x1.3 a two-line name over two lines of facts needs ~100 dp, and the plate
  (unbounded) rose over the plinth's lit top and the foot of the console standing on it.
- Fix (CategoryLooks.kt StageLook): the plate's height is capped at the object's foot (stagePlateRoom; STAGE_FOOT_SINK /
  STAGE_PLATE_BOTTOM name the two factors both the plate and the object use). The name has weight(fill = false), so the facts
  (maker / year / count, two lines) are measured first and the name gives way: FullText shrinks it to 10 sp, then slides it -
  never "...". At x1.0 a one-line name over two lines of facts is unchanged.
- Test: StagePlateRoom760aTest 2/2 (room arithmetic: x1.0 fits, x1.3 old need > room, the name keeps a readable line; source
  guards fail on 759a); CategoryLooks527Test 7/7, CategoryLooksInventory759aTest 4/4. Compiled: :app:compileDebugUnitTestKotlin
  (cloud). Static checks [PASS]. Full suite: CI. Hardware NOT TESTED (HW-24 760a, ~1 min KONKR).
- Files: app/src/main/java/com/shelf/launcher/ui/CategoryLooks.kt,
  app/src/test/java/com/shelf/launcher/ui/StagePlateRoom760aTest.kt; docs (CATEGORY_STYLES_P5, matrix P5, HANDOFF, HW queue,
  dashboard).

# Update 759a (25 Nov 2026, cloud run) - matrix P5: the 17 category-screen looks reconciled; Blades + Pocket Dashboard key hints fixed
- CI first: Verify 310 on 7a73a1b (758a) GREEN.
- Next-item check: the HANDOFF "NEXT" lines of 756a-758a still named badgecheck D357 and the profile-picture corner - both were
  done in 680b / 681e (HANDOFF 17 Nov, 22 Nov 689a); H16 is guarded 53/53; owner Tasks 2-4 done in code (723a-725a); Save Sync
  port blocked in the cloud (the fix/save-sync branch exists only as a ~100 KB base64 project doc, not a git ref). Picked
  matrix P5 (OPEN: "list and per-style status to be reconciled").
- docs/claude/CATEGORY_STYLES_P5.md: the 17 looks (Features.PlatformView) with what draws each, its keys, the home layouts it
  follows, unit and hardware evidence (last: KONKR x1.0 / x1.3 12 Nov on an older branch), owner 0 / 17, remaining polish.
- Found on the way: Settings > Categories > Category screen told users to press ▲ ▼ for System Blades and Pocket Dashboard,
  but both step with ◀ ▶ only (lookNavOf ROW; ▲ ▼ do nothing). Lines now say ◀ ▶; Pocket Dashboard's no longer calls its row
  of round icons "a compact list". No behaviour change.
- Test: CategoryLooksInventory759aTest 4/4 (exactly 17 looks; each drawn by PlatformBrowser; each Settings line starts with the
  picker name; the arrows in a line = the keys that move it - fails on the 758a text); CategoryLooks527Test 7/7,
  PlatformBrowserFullText678jTest 1/1. Compiled: :app:compileDebugUnitTestKotlin (cloud). Static checks [PASS]. Full suite: CI.
  Hardware NOT TESTED (HW-24 759a, ~5 min KONKR).
- Files: app/src/main/java/com/shelf/launcher/ui/PlatformBrowserSettings.kt,
  app/src/test/java/com/shelf/launcher/ui/CategoryLooksInventory759aTest.kt; docs/claude/CATEGORY_STYLES_P5.md; docs (matrix P5,
  progress.json, HANDOFF, HW queue, dashboard).

# Update 758a (25 Nov 2026, cloud run) - rule 11: the home's category name and the Tiles game name no longer end in "..."
- CI first: Verify 310 on d8a7b15 (757b) GREEN.
- Rule 11 (no "..." truncation), the last two places in the app sources: the home's category name (LauncherScreen) goes
  through FullText - the same readable shrink as before, then it slides along its line; one line's full-size height is kept so
  nothing moves when a long name shrinks. It stays inside CategoryNameSwap, so a category change still swaps the name in place
  (rule 14). The Tiles layout's game name (TileHome) goes through FullText with its own one-go fitting kept (autoFit off - no
  pop-in, update 362) and its fixed name box kept (reserve off - the tile row never moves); a name too long for two lines at
  11 sp slides along one line. Unused TextOverflow import removed from TileHome.
- Test: CategoryTileFullText758aTest 3/3 (fails on the 757b sources); CategoryStable394Test 6/6. Static TRUNCATE 2 -> 0, [PASS].
  Compiled: :app:compileDebugUnitTestKotlin (cloud). Full suite: CI. Hardware NOT TESTED (HW-24 758a).
- Files: app/src/main/java/com/shelf/launcher/ui/LauncherScreen.kt, ui/TileHome.kt,
  app/src/test/java/com/shelf/launcher/ui/CategoryTileFullText758aTest.kt; docs (matrix P13, HANDOFF, HW queue, dashboard).

# Update 757b (25 Nov 2026, cloud run) - rule 11: printed case backs, custom layout texts and the Magazine story no longer end in "..."
- CI first: Verify 310 on dce5a85 (757a) GREEN.
- Rule 11 (no "..." truncation): the printed case back (CollectorBacks) draws its detail lines (publisher, release, players)
  and its foot note whole - a smaller size (to 70 %), then narrower letters - instead of TextUtils.ellipsize (new pure helper
  wholeLineFit). A custom layout's text pieces (StyleCustom) keep the piece's own line count but shrink to a readable size and
  then slide instead of "..." (FullText, no reserved height - the piece's box is the user's). The Magazine home's story keeps
  filling its column and, when it is longer, now ends on the "Full story on Details ›" cue line like every other cut summary
  (owner-approved D255). Kept on purpose with qa-ok: ScrollingName's unfocused name in a fixed-height row (the focused one
  slides whole), StoryLines (summary in the room left; whole on Details), the case back's title / paragraph StaticLayouts
  (only past their readable minimum).
- Test: CollectorFit757bTest 4/4 (fails on the 757a sources); DockBadgeFullText757aTest, LookTabsFullText756aTest,
  InputContract462Test, Batch503Test, Batch520Test PASS. Static TRUNCATE 8 -> 2 (LauncherScreen category name, TileHome game
  name - both need the rule 14 category-switch care). Cloud compiled (compileDebugUnitTestKotlin).
- Files: app/src/main/java/com/shelf/launcher/ui/{CollectorBacks,StyleCustom,StyleMagazine,ScrollingName,WholeRows}.kt,
  app/src/test/java/com/shelf/launcher/ui/CollectorFit757bTest.kt (cloud: edited in app/ directly).
- Not tested: hardware (HW-24 757b KONKR).

# Update 757a (25 Nov 2026, cloud run) - rule 11: classic row game name, badge wall line and Pocket Quest Play key show their text whole
- CI first: Verify 310 on afe1c5e (756a) GREEN.
- Rule 11 (no "..." truncation): GameDock's home game name (two lines, then a slow slide; same size as before - autoFit off -
  and no reserved second line, so nothing around it moves while the selection moves), BadgeWall's percentage / points line and
  Pocket Quest's Play / Continue key (readable size, then slide) move to FullText. HomeChrome's status-bar progress counters
  keep their ellipsis on purpose (qa-ok: live counters that change every second in the bar's leftover room - with the player
  there that box is nearly empty; the whole readouts are in the Background work dialog: tap them, or Notifications). FitText's
  doc comment marked qa-ok.
- Test: DockBadgeFullText757aTest 2/2 (fails on the 756a sources); 15 source-reading suites over the touched files PASS
  (PqTabs456Test, Batch478-521 set, CategoryBar453Test, ClipLightTest, ...). Static TRUNCATE 13 -> 8. Cloud compiled
  (compileDebugUnitTestKotlin).
- Files: app/src/main/java/com/shelf/launcher/ui/{GameDock,BadgeWall,StylePocketQuest,HomeChrome,FitText}.kt,
  app/src/test/java/com/shelf/launcher/ui/DockBadgeFullText757aTest.kt (cloud: edited in app/ directly).
- Not tested: hardware (HW-24 757a KONKR).

# Update 756a (25 Nov 2026, cloud run) - rule 11: state badges, Cube hub labels, Cross progress line, Volt tabs and second-screen names show their text whole
- CI first: Verify 310 on e0604ce (755a) GREEN. P2 branch moved (owner's 682bb) - untouched by this run.
- Rule 11 (no "..." truncation): six texts move from `maxLines + TextOverflow.Ellipsis` to FullText (wrap, readable size,
  then a slow slide): GameLookUi state badge (MASTERED / PERFECT ...), CubeHub console label (+ its "N games" line, which was
  clipped silently), StyleCrossMenu's "e / t achievements · N %" line (Trophies category; "loading…" is the text's own
  ellipsis), VoltUi tab names, SecondShowcase game name (3 lines, no reserved height - centred alone) and SecondScreen details
  name (2 lines, no reserved height, so the console line under it sits where it did).
- Test: LookTabsFullText756aTest 2/2 (fails on the 755a sources); PickerGuideFullText754aTest 2/2, CategoryStable394Test 6/6.
  Static TRUNCATE 19 -> 13, TRUNCATE-CLIP 269 (unchanged). Cloud compiled (compileDebugUnitTestKotlin).
- Files: app/src/main/java/com/shelf/launcher/ui/{GameLookUi,CubeHub,StyleCrossMenu,VoltUi,SecondShowcase,SecondScreen}.kt,
  app/src/test/java/com/shelf/launcher/ui/LookTabsFullText756aTest.kt (cloud: edited in app/ directly).
- Not tested: hardware (HW-24 756a KONKR; second screen with HW-26 Thor).

# Update 755a (25 Nov 2026, cloud run) - P2 emulator review: Cross's default Achievements list is now checked instead of left untested
- CI first: Verify 310 on 9e7a8de (754a) GREEN. P2 emulator review 45633462166 (P2:CROSS on 777afa8) VERDICT NOT TESTED at
  x1.3 + x1.0: the window walk itself was clean (all pages shot, destructive row armed and left, 0 launches, 0 FATAL, restore
  OK), but the walk logged Cross's default list (cross_trophies ON, update 127) as NOT TESTED, which the grader counts.
- P2 branch 8dfd4f6 (fast-forward on 777afa8): p2review's new menu_list() runs after the Cross walk with the setting back on
  (only when it was on before): opens the game's achievements the way the window's Achievements key does (QA hook
  voltcap_test_achlist = the same viewingAchievementsForGame state; no key that could start a game), requires the menu's own
  list as a QA-app dialog with the focus (not the home, no game window) and more "earned / total  ·  N %" lines than the home,
  then one B (wg_key_dlg, only while that list has the focus) must give the home back. Not opened / not closed = FAIL; a
  missing dump = NOT TESTED. Shots CROSS_mlist_home / _open / _closed. No assertion weakened.
- Selftest 282/282 (new behavioural test with stubbed device calls: opened + closed, not opened = FAIL with no key, B leaving it
  open = FAIL; fails on the old script). Review dispatched: run 45644606025 (P2:CROSS on 8dfd4f6).
- Copy: nothing for app/ (QA tools on the P2 branch only). Dev line: hand-off docs only.
- Result: review 45644606025 VERDICT PASS (x1.3 + x1.0; the menu list opened, count lines 0 -> 1, and B closed it to the home
  at both scales; 0 launches). Verify 310 on 8dfd4f6 GREEN. Every P2 review set now has an emulator PASS: one owner action
  (owner_actions.json) lists the runs holding the sheets and asks which Achievements view Cross should show by default.
- Not tested: hardware (none needed for a QA-script change). EMULATOR evidence only.

# Update 754a (25 Nov 2026, cloud run) - P2 emulator review: Cross's walk fixed (its achievements open the menu's own list by default); rule 11: emulator picker, first-run accounts, who-is-playing, presets, manual reader, second-screen guide / details and game-look options show their text whole
- CI first: Verify 310 on b56caf8 (753a) GREEN. P2 emulator review 45623176605 (GREENCORE ARTLIB CROSS LIVE on 3077309)
  VERDICT FAIL on CROSS only (x1.3 + x1.0); GREENCORE (two-step fix of 753a works), ARTLIB and LIVE PASS at both scales, 0
  launches, 0 FATAL, restore OK. Cause (QA script, no app defect): Cross's "Achievements in the menu's style" (cross_trophies,
  update 127, ON by default) opens the menu's own full-screen list from the window's Achievements key, so the window has only
  Game / Information / Options pages - six R1 presses came back to the first page and Down Down from Start game landed on
  Options. Nothing was pressed on a key (the guard held).
- P2 branch 777afa8 (fast-forward on the owner's live 4dfb336): p2review turns cross_trophies off for the Cross walk only (QA
  app; old value read from the app's own log and put back, also when the window does not open; the snapshot restores every
  setting anyway), so the window's own Achievements page (742a) is reviewed; the default list is logged NOT TESTED by this walk.
  Selftest 281/281 (1 new, fails on the old script). Review dispatched: run 45633462166 (P2:CROSS).
- Design note for the owner (not decided here): with the default setting a player never sees Cross's 742a Achievements page -
  the update-127 menu list takes its place. Which one Cross should show by default is the owner's call.
- Dev line, rule 11 (matrix P13): EmulatorPickerDialog.kt (subtitle, two lines), FirstRunDialog.kt ("Connected" mark),
  WhoIsPlaying.kt (player name), PresetsCard.kt (preset name), ManualReader.kt (title + page), GuideSecondScreen.kt (guide title,
  two lines), GameLookPicker.kt (option label, two lines), SecondScreenDetails.kt (console label) go through FullText (wrap,
  readable size, then slide). 8 TRUNCATE places -> 0.
- Test: PickerGuideFullText754aTest 2/2 PASS in the cloud (fails on 753a: 8 Ellipsis); FolderAppsFullText753aTest 2/2 PASS.
  App + tests compiled. Static checks PASS, TRUNCATE 27 -> 19.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/EmulatorPickerDialog.kt, ui/FirstRunDialog.kt, ui/WhoIsPlaying.kt,
  ui/PresetsCard.kt, ui/ManualReader.kt, ui/GuideSecondScreen.kt, ui/GameLookPicker.kt, ui/SecondScreenDetails.kt,
  app/src/test/java/com/shelf/launcher/ui/PickerGuideFullText754aTest.kt.
- Not tested: hardware (HW-24 754a KONKR x1.3 + x1.0; the second-screen pieces on the Thor with HW-26).

# Update 753a (25 Nov 2026, cloud run) - P2 emulator review: Green Core's game window opened as a two-step home; rule 11: folders, artwork gallery, apps library, settings groups / sliders, L1 shortcuts and the Tiles achievement count show their text whole
- CI first: Verify 310 on b8d00ea (752a) GREEN. P2 emulator review 45612718815 (CAMERA PANELS SHOP GREENCORE on 12f3b28)
  VERDICT INFRA: x1.0 PASS (all four), x1.3 CAMERA / PANELS / SHOP PASS, GREENCORE aborted safely ("game window expected",
  nothing pressed). Cause (QA script, no app defect): Green Core's home opens on its MENU page - its first A opens GAMES, the
  window is one A further (StyleGreenCore greenCoreKey); x1.0 only passed because GAMES was still open from the x1.3 walk.
- P2 branch 3077309 (fast-forward on the owner's live c4dbd6e): p2review TWO_STEP="CUBE GREENCORE" (the existing "already
  open" check covers a GAMES page left open). Selftest 280/280 (1 new, fails on the old script). Review dispatched: run
  45623176605 (P2:GREENCORE ARTLIB CROSS LIVE).
- Dev line, rule 11 (matrix P13): FolderIcons.kt (folder menu name, top-screen preview name), ArtworkGallery.kt (label line),
  AppsLibraryDialog.kt (app name), FoldGroup.kt (summary), SettingsSlider.kt (value), ShortcutsPanel.kt (app name, two lines)
  and TileHome.kt (achievement count pill; the home's game name is a later batch) go through FullText (wrap, readable size,
  then slide). 8 TRUNCATE places -> 0.
- Test: FolderAppsFullText753aTest 2/2 PASS in the cloud (fails on 752a: 8 Ellipsis); ShowcaseFullText752aTest 2/2,
  CategoryStable394Test 6/6 PASS. App + tests compiled (Maven Central 429 -> VOLTCAP_MAVEN_MIRROR). Static checks PASS,
  TRUNCATE 35 -> 27.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/FolderIcons.kt, ui/ArtworkGallery.kt, ui/AppsLibraryDialog.kt,
  ui/FoldGroup.kt, ui/SettingsSlider.kt, ui/ShortcutsPanel.kt, ui/TileHome.kt,
  app/src/test/java/com/shelf/launcher/ui/FolderAppsFullText753aTest.kt.
- Not tested: hardware (HW-24 753a, KONKR x1.3 + x1.0, with 749a-752a).

# Update 752a (25 Nov 2026, cloud run) - P2 review of Case flow / Orbit / Airy / Bubble home PASS; rule 11: quick-settings tiles, Arch stacks, Twin showcase and cartridge shell picker show their text whole
- CI first: Verify 310 on 4f14f72 (751a) GREEN; on the P2 branch 12f3b28 (owner's live 682az) GREEN. P2 emulator review
  45603942465 (P2:CASEFLOW ORBIT AIRY BUBBLES on 1dbd311) VERDICT PASS at x1.3 and x1.0, 0 launches. Next set dispatched:
  run 45612718815 (P2:CAMERA PANELS SHOP GREENCORE, on 12f3b28).
- Dev line, rule 11 (matrix P13): QsTilesCard.kt (tile name, "In the menu" mark), StacksArch.kt (game name - StableFullText so
  it never pops in late inside its gameSwap - and the storage / games line), TwinShowcase.kt (category name, game name under the
  grid, both StableFullText) and CartShellPicker.kt (shell name, edition name - two lines kept so the cards line up) go through
  FullText (wrap, readable size, then slide). 8 TRUNCATE places -> 0.
- Test: ShowcaseFullText752aTest 2/2 PASS in the cloud (fails on 751a: 8 Ellipsis); CategoryStable394Test 6/6 PASS.
  App + tests compiled. Static checks PASS, TRUNCATE 43 -> 35.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/QsTilesCard.kt, ui/StacksArch.kt, ui/TwinShowcase.kt,
  ui/CartShellPicker.kt, app/src/test/java/com/shelf/launcher/ui/ShowcaseFullText752aTest.kt.
- Not tested: hardware (HW-24 752a, KONKR x1.3 + x1.0, with 749a-751a).

# Update 751a (25 Nov 2026, cloud run) - P2 emulator review fixed for "remove" confirmations and Bubble home; rule 11: save inspector, save sync, Steam import and RomM browser show their text whole
- CI first: Verify 310 on aaf96c1 (750a) GREEN. P2 emulator review 45593862011 (CASEFLOW ORBIT AIRY BUBBLES, on a524ded)
  VERDICT INFRA: (1) CASEFLOW / ORBIT / AIRY "A on 'Hide from library' showed no confirmation" at x1.3 and x1.0 - the screenshots
  and dumps show "Press A again to remove · move away to cancel" on screen; p2review's confirmtext only knew "again to confirm"
  (a QA false FAIL, not an app defect). (2) BUBBLES aborted: Bubble home's A unfolds the LiveArea inside the home (no game
  window), and the LiveArea's A is Start = Play - winguard stopped correctly, nothing more pressed.
- P2 branch 1dbd311 (fast-forward on the owner's 79d19e3): confirmtext also accepts "again to remove"; HOOK_OPEN="BUBBLES" opens
  that layout's game window with the QA hook voltcap_test_window (never starts a game) instead of an A on the home. Selftest
  279/279 (2 new; both fail on the old script). Review re-dispatched: run 45603942465 (P2:CASEFLOW ORBIT AIRY BUBBLES on 1dbd311).
- Dev line, rule 11 (matrix P13): SaveInspect.kt (controls hint, object name), SaveSyncUi.kt (sync badge label, status line),
  SteamImportDialog.kt (row name, detail / source line) and RommBrowser.kt (ROM tile name - keeps two lines of room - and the
  dialog title) go through FullText (wrap, readable size, then slide). 8 TRUNCATE places -> 0.
- Test: SaveImportFullText751aTest 2/2 PASS in the cloud (fails on 750a: 8 Ellipsis); ArrivalLaunchFullText750aTest 2/2 PASS.
  App + tests compiled. Static checks PASS, TRUNCATE 51 -> 43.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/SaveInspect.kt, ui/SaveSyncUi.kt, ui/SteamImportDialog.kt,
  ui/RommBrowser.kt, app/src/test/java/com/shelf/launcher/ui/SaveImportFullText751aTest.kt.
- Not tested: hardware (HW-24 751a, KONKR x1.3 + x1.0, with 749a / 750a).

# Update 750a (25 Nov 2026, cloud run) - rule 11: new-arrival card, glance window, launch animation and companion screen show their text whole
- CI first: Verify 310 on e510120 (749a) GREEN. P2 emulator review 45584303713 (HERO_TILES MEMCARD BOX FILESELECT, x1.3 + x1.0,
  on a524ded) VERDICT PASS, 0 launches, every destructive row armed and cancelled, crash log empty - sheets in its artifact. Next
  set dispatched: run 45593862011 (P2:CASEFLOW ORBIT AIRY BUBBLES) on a524ded (read-only dispatch; the P2 branch is untouched).
- Dev line, rule 11 (matrix P13): NewArrival.kt (name while it types in - keeps two lines of room so the card never grows - and the
  console / "+N more" tail), GlanceWindow.kt (title, no reserve because its size places the art; facts line 1 / 4 lines),
  LaunchAnimation.kt (centred title + console line) and CompanionActivity.kt (game title + console, Performance page title) go
  through FullText (wrap, readable size, then slide). 9 TRUNCATE places -> 0.
- Test: ArrivalLaunchFullText750aTest 2/2 PASS in the cloud (fails on 749a: 9 Ellipsis); Batch523cTest, PlayWhileClosing412Test,
  PopupReview443Test, PopupShade461Test PASS (read these files). App + tests compiled. Static checks PASS, TRUNCATE 60 -> 51.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/NewArrival.kt, ui/GlanceWindow.kt, ui/LaunchAnimation.kt,
  ui/CompanionActivity.kt, app/src/test/java/com/shelf/launcher/ui/ArrivalLaunchFullText750aTest.kt.
- Not tested: hardware (HW-24 750a, KONKR x1.3 + x1.0, with 749a).

# Update 749a (25 Nov 2026, cloud run) - rule 11: play stats, performance tiles and game popup status rows show their text whole
- CI first: Verify 310 on 435538a (748a) GREEN. P2 emulator review 45576064795 (CIRCUIT CHAN TIMELINE HERO, x1.3 + x1.0) VERDICT
  PASS, 0 launches, every destructive row armed and cancelled - sheets in its artifact. Next set dispatched: run 45584303713
  (P2:HERO_TILES MEMCARD BOX FILESELECT) on a524ded.
- The owner's live session is pushing to claude/v0674-native-pages (682av, 09:10-10:08 Berlin, KONKR hardware results) - this
  run left that branch alone apart from the read-only review dispatch.
- Dev line, rule 11 (matrix P13): GamePlayStats.kt (stat value + label), PerfPage.kt (tile value + sub line, the sub keeps its two
  lines so all six tiles stay one size) and GamePopupStatus.kt (status row label + value) go through FullText (wrap, readable size,
  then slide; reserve = false where the row height must stay). 6 TRUNCATE places -> 0.
- Test: StatsFullText749aTest 2/2 PASS in the cloud (fails on 748a: 6 Ellipsis); Batch482Test 7/7 + Tuner373Test 3/3 PASS (touch
  GamePopupStatus). App + tests compiled. Static checks PASS, TRUNCATE 66 -> 60.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/GamePlayStats.kt, ui/PerfPage.kt, ui/GamePopupStatus.kt,
  app/src/test/java/com/shelf/launcher/ui/StatsFullText749aTest.kt.
- Hardware NOT TESTED: HW-24 749a (KONKR, with 713a).

# Update 748a (25 Nov 2026, cloud run) - P2 emulator review works again: the review walk reads the app's screen dumps without the device's grep (QA tooling, native-pages branch)
- CI first: Verify 310 on 4d6b6b9 (dev lock) GREEN; 9be5fab (P2) superseded by this push; ae4ad42 (P2) GREEN.
- Item (handoff NEXT): review 45566681915 on 9be5fab still INFRA at both scales, but 747c's kept files settled it: both kept
  dumps ended in '}' and held "popupGame" (null / the Okami path), yet the device's grep -o found no popupGame in the same file
  ("no popupGame read"). Both carried non-ASCII page text ('·' / '›') in the dump's one long line. The same review's
  "Pocket classic: A on 'Hide from library' showed no confirmation" was the same fault: the kept dump says "PRESS A AGAIN TO
  CONFIRM · MOVE AWAY TO CANCEL" and the device's grep -qiE missed it. GNU grep and Debian toybox 0.8.9 find both (the device
  uses Android's own regex), so the exact grep defect is not reproduced off-device; the reads no longer depend on it.
- 748a (P2 ae4ad42): winguard.sh wg_jval - the popupGame field read by the shell itself (no grep / regex / other program), used
  by wg_popup and by the abort line; p2review.sh confirmtext - the armed / disarmed confirmation read like onhide (short lines
  split on '{', fixed strings). Checked in dash, bash and mksh on the two real kept dumps.
- Tests: two new selftests with a grep stand-in that finds nothing in a >4 KB line with a non-ASCII byte (a model of the device,
  labelled as such): wg_popup / the abort line read popupGame, confirmtext sees "AGAIN TO CONFIRM" - both FAIL on 9be5fab's
  scripts, PASS now. Selftest 277/277. Static checks PASS (no app code changed).
- EMULATOR result: review 45570243363 on ae4ad42 (P2:POCKET_CLASSIC POCKET_RIBBON POCKET CUSTOM) VERDICT PASS - x1.3 and x1.0
  walks complete for Pocket classic, Pocket ribbon, Pocket Quest and Layout Studio; each destructive row armed (confirmation
  shown) and left, never confirmed; 0 launches; restore OK. First complete P2 emulator review since 18 Nov. The look stays
  the owner's review (sheets in the run's artifact). Emulator evidence only - not handheld.
- Dispatched: review 45576064795 (P2:CIRCUIT CHAN TIMELINE HERO).
- Copy: nothing for the owner's PC (QA tools on branch claude/v0674-native-pages: tools/qa/device/winguard.sh,
  tools/qa/device/p2review.sh, tools/qa/selftest/test_qa.py). Hardware: not needed for this change (HW-28 unchanged).

# Update 747a-c (25 Nov 2026, cloud run) - P2 emulator review restarted: the review walk's "no dump" stops diagnosed and narrowed (QA tooling, native-pages branch)
- CI first: Verify 310 on b44d63f (dev line) and 86344b2 (P2) GREEN.
- Item: the emulator p2review sheet of the newest native pages (handoff NEXT). Every P2 emulator review since 18 Nov stopped as
  INFRA "game window expected / home expected, QaClip: 'no dump'"; reproduced on 86344b2 (run 45560074265, Pocket classic /
  ribbon / Pocket Quest / Layout Studio): Pocket classic walked at x1.3 and x1.0 (sheet captured), then the guard stopped.
- 747a (P2 dc5f873): winguard's abort says why a dump did not come; waits up to 15 s more while a dump is being written.
- 747b (P2 e13bbd1): wg_popup reads the dump ONCE (the old code looked three times; a dump being replaced in between read as
  none). Selftest churn test fails on the old code (ok=7/8), passes on the new.
- Rerun 45563249574 on e13bbd1: still INFRA, but the new line shows the dump WAS written ("request taken, the dump is there")
  while the read gave up within ~1 s - so not a slow app. 747c (P2 9be5fab): such an abort keeps that dump beside the log
  (<tag>_wg_late.json) with its size / last byte / popupGame as the reader sees it. Review re-dispatched: run 45566681915.
- Also seen (rerun, x1.3): Pocket classic "A on 'Hide from library' showed no confirmation" - the first run armed it fine on
  the same code; likely the same dump-read problem (the check reads a dump), not counted as an app defect yet.
- Checked: tools/qa/selftest/test_qa.py 275/275 (P2 worktree). No app code changed. Hardware: NOT TESTED (QA tooling;
  emulator evidence only). Files (P2 branch): tools/qa/device/winguard.sh, tools/qa/selftest/test_qa.py.

# Update 746a (25 Nov 2026, cloud run) - P2 branch CI fix: the native-pages test follows the finished set
- CI first: Verify 310 on 2ed1c9f (dev line) GREEN; on df0f0c3 (P2, Pocket family) RED - 4963 tests, 1 failure:
  PopupNativeStorageTest.storageKeepsItsOwnPages asserted "some scenes still use the shared pages". 745a converted the last one,
  so every WinScene is now in NATIVE_PAGE_SCENES and the assumption no longer holds.
- Fix (test only, `claude/v0674-native-pages` 86344b2): the test now requires that no scene is left on the shared pages and that
  nativePages() is true for every scene - a scene falling back to the shared pages fails. The per-scene check stays.
- Checked: PopupNativeStorageTest 9/9 (cloud, P2 worktree); static checks PASS. No app code changed; nothing to copy for the dev
  line. Hardware: NOT TESTED (not needed - test change only). Files: app/src/test/java/com/shelf/launcher/ui/PopupNativeStorageTest.kt (P2 branch).

# Update 745a (25 Nov 2026, cloud run) - P2 class C: the Pocket family gets its own pages, all three faces (native-pages branch)
- CI first: Verify 310 on 0337ee9 (dev line) and 89ab1d6 (P2, Layout Studio) GREEN. Dev line merged into the P2 branch first
  (docs only; the shallow clone needed --deepen to find the merge base).
- Task 5 on `claude/v0674-native-pages` (worktree), 89ab1d6 -> df0f0c3: the last class C scene. POCKET_LCD is one scene with three
  faces; each now draws its own pages (WinPagesPocket.kt): Pocket classic's handheld menu (title bar names the page "‹ DATA ›"
  "2/4"; DATA / MEDALS / MENU in pixel type, ten pixel blocks, a drawn ▶ cursor, the LCD stepping the menu in four hard steps),
  Pocket ribbon's white sheet (pixel ribbon of page names underlined in the accent; Details table on grey rules, Records with a
  hairline bar, Settings rows with ›; slides in from its side), Pocket Quest's cut-corner panel (chips Overview / Status / Quest
  log / Commands; stat lines, a ten-cell gauge, deep wells, cut-corner buttons; a scan line runs once). Own designs 52 / 53.
- Play stays put: the window grows upward only on its pages and, beside the tall art (ribbon, Quest), keeps the room the first
  page left under its keys (PocketPlace.keyGap). Without it the ribbon's Play sat 80 px (RP Classic 161 px) lower on its pages.
  PlayPlace (+ Rpc) + a temporary first-page probe: Play's bottom edge equal on all pages in every face, x1.0 / x1.3.
- Found by the tests on the way: ribbon x1.3 first record cut (bar now carries the name on a short window); classic cursor's blank
  glyph cut at x1.3 (drawn now); PlayPlace never found Pocket Quest's Play ("Play game") and ShelfText not its Details ("Status") -
  both taught.
- Files (P2 branch only): ui/WinPagesPocket.kt (new), ui/WinScenesStyled.kt, ui/WinPageFlow.kt; tests NativePagesPocket745aTest
  (new), AchFirstRowRoboTest, ShelfTextRoboTest, PlayPlace682abRoboTest; docs/claude/NATIVE_PAGES_P2.md. Dev line: docs only.
- Checked (cloud): compile; 3,050 targeted tests (PlayPlace*, AchFirstRow*, NoStrayPlay682j, WinFocus, ShelfText, WindowWordsSurvey,
  NativeConfirm681, NativePages*, UniformKeys673, Pocket source tests) - 3 ribbon x1.3 failures fixed, touched suites rerun green;
  static PASS. NOT TESTED: hardware (HW-28 extended), emulator review; not owner-approved.

# Update 744a (25 Nov 2026, cloud run) - P2 class C: Layout Studio gets its own pages (native-pages branch)
- CI first: Verify 310 on 5fb6ff6 (dev line) and 63f0b52 (P2, Live tiles) GREEN (50e4a3f was cancelled by the next push).
- Task 5 on `claude/v0674-native-pages` (worktree), 63f0b52 -> 89ab1d6: the nineteenth class C scene (batch 8). Layout Studio's
  panel (layout grid, framed art well with crop marks, the layout's colours) keeps its first page (Canvas); its pages use the
  editor's language under a rounded tab strip (Canvas / Properties / Milestones / Actions, the shown one filled in the accent):
  Properties (inspector rows - spaced-capital labels left, values right, dashed guide lines; the description in a text frame),
  Milestones ("N / M", per cent, a ruler with a tick every tenth - one earned always shows, full only when all are earned - the
  order chip; layer rows with the badge in a framed well, "Earned <date>" / "Not yet", "+N" chip; A opens text + rarity),
  Actions (rounded buttons like the keys; removing ones red-outlined, second A). Pages snap in from one grid step below; none
  with Motion Off. Own designs 49 / 53.
- Play stays put: key row keeps the first page's slots, the panel grows upward only on its pages (livePageHeight, as Live 743a).
  PlayPlace CUSTOM (+ Rpc) x1.0 / x1.3 + a temporary first-page probe: Play's top-left within 1 px on all four pages.
- Found on the way: AchFirstRow CUSTOM x1.3 showed the first milestone half (37 of 75 px) - on a short window the pages now drop
  the console line (it is in Properties), the name goes to 16 sp / two lines and the milestone header steps down; PASS after.
- Checked (cloud): NativePagesStudio744aTest 4/4 (new; fails on the old code: no studioPageName, STUDIO_PANEL not native); CUSTOM
  added to AchFirstRow (+ Rpc, PlayPlace via NATIVE) + ShelfText; with PlayPlace*, NoStrayPlay682j, WindowWordsSurvey682,
  Popup421, Batch506, Layouts330, R1Compat326, WinFocus*, UniformKeys673, NativeConfirm681, NativePages* - 2,903 tests,
  0 failures. Static PASS. (Maven Central answered 429; the run used the settings' VOLTCAP_MAVEN_MIRROR switch with Google's
  Maven Central mirror.)
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesStudio.kt (new), ui/WinSceneStudio.kt (StudioPanel, StudioTitle), ui/WinPageFlow.kt; tests
  NativePagesStudio744aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 743a (25 Nov 2026, cloud run) - P2 class C: the Live tiles panel gets its own pages (native-pages branch)
- CI first: Verify 310 on 73c1053 (dev line) and 7477b77 (P2, Cross menu) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 7477b77 -> 63f0b52: the eighteenth class C scene (batch 7). The Live tiles panel
  (flat, dark, turning in like a turnstile) keeps its flat tile language on its pages under a pivot heading - the page names in
  large thin lower case, the shown one white and first, the others after it in turn, dim: about (lower-case accent labels over thin
  white values, the description on a flat tile), achievements (big thin per cent, "N of M", a flat accent bar - one earned always
  shows, full only when all are earned - the order as a flat tile; each achievement a flat row with its badge on a square tile,
  the row you are on filled in the accent; A shows the whole text and rarity), options (flat tiles; removing ones red, second A).
  The next page turns in like the panel itself (turnstile from the left edge, text drawn flat first - D285); none with Motion Off.
  Own designs 48 / 53.
- Found and fixed on the way (a PlayPlace probe of the first page, not only the pages): grown to the window's height, the centred
  panel put Play 8 dp lower on its pages (RP Classic: 60 dp). On its pages the panel now grows upward only (livePageHeight: half
  the free room, measured with More closed), so Play's top-left is identical on the first page and all three pages (x1.0 / x1.3,
  both screen sizes). Play is wider on the pages, as on every layout whose first-page row scrolls.
- Checked (cloud): NativePagesLive743aTest 5/5 (new; fails on the old code: no livePageName, LIVE_PANEL not native); LIVE added to
  AchFirstRow (+ Rpc, PlayPlace via NATIVE) + ShelfText; with PlayPlace*, NoStrayPlay682j, InputContract462, WindowWordsSurvey682,
  Visual426, Popup421, WinFocus*, Layouts344, Readability476, Batch505, PopupMore451, WinPresentation*, NativeConfirm681,
  NativePages*, UniformKeys673, PopupNativeStorage* - 2,909 tests, 0 failures. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesLive.kt (new), ui/WinScenesHomes2.kt (LiveTilesPanel, livePageHeight), ui/WinPageFlow.kt; tests
  NativePagesLive743aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 742a (25 Nov 2026, cloud run) - P2 class C: the Cross menu reads out its own pages (native-pages branch)
- CI first: Verify 310 on 993d193 (dev line) and 9831e03 (P2, Art library) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 9831e03 -> 7477b77: the seventeenth class C scene (batch 6; the last class C
  scene that still showed the shared bodies through sharedPageFor's own Cross exception). The Cross menu reads its pages out on the
  left in its thin white type under a "cross bar" (one small icon per page on a fine line, the shown one bright and named):
  Information (system-information list - grey labels right-aligned against a fine divider, white values beside them, stacked on a
  narrow column; the description as one row of the menu), Trophies (cup, "N / M", per cent + a fine progress line - one earned
  always shows, full only when all are earned - the order as a band key; each trophy a row of the menu, its icon drawn larger on
  the row you are on; A shows the whole text and how rare it is), Options (rows of the menu; removing ones in warning orange,
  second A). The next page slides in along the bar from the side you moved to; none with Motion Off. Own designs 47 / 53.
- Found and fixed on the way (PlayPlace CROSS, newly reachable): the centred options column put Play 26 dp (x1.0) / 54 dp (x1.3)
  lower on the pages than on the first page. The first page stays centred as before; the pages' keys keep the page slots and start
  where the first page's keys did; the column's scroll starts at its top on every page. PlayPlace had skipped Cross (its Play is
  "Start game", its Details "Information") - both words taught to PlayPlace / ShelfText.
- Checked (cloud): NativePagesCross742aTest 4/4 (new; fails on the old code: no crossPageName, CROSS_OPTIONS not native); CROSS added
  to AchFirstRow (+ Rpc, PlayPlace via NATIVE) + ShelfText; PlayPlace / PlayPlaceRpc CROSS x1.0 / x1.3 Play at the same place on the
  first page and all three pages; with NoStrayPlay682j, InputContract462, WindowWordsSurvey682, Popup421, WinFocus*, Layouts344,
  Readability476, Batch505, Visual426, PopupMore451, WinPresentation, NativeConfirm681, NativePages*, UniformKeys673,
  PopupNativeStorage - 2,499 tests, 0 failures. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesCross.kt (new), ui/WinScenesHomes2.kt (CrossOptions, KeyColumn slots / scrollKey), ui/WinPageFlow.kt;
  tests NativePagesCross742aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest, PlayPlace682abRoboTest, UniformKeys673Test; docs
  NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 741a (24 Nov 2026, cloud run) - P2 class C: the Art library's gallery wall gets its own pages (native-pages branch)
- CI first: Verify 310 on c466cf8 (dev line) and 945bb17 (P2, Green core) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 945bb17 -> 9831e03: the sixteenth class C scene (batch 6). The Art library's
  gallery wall hangs its own pages on the pale mat where the work hangs, in the placard's serif and ink, lit in the layout's
  colour: Catalogue (each fact a catalogue line - label in small grey capitals over the value, hairlines between - then the
  story on a white card headed "Notes"), Collection (cup, "N of M acquired", a hang of 10 small frames - one acquired always fills
  one, all only when every one is acquired - the order as a slim key; each achievement a framed badge beside its placard: title,
  "Acquired <date>" / "Not yet acquired", "+N"; A shows the whole text and how rare it is), Curator (each option a small placard;
  removing ones in deep red, second A). Heading = the page's name in serif italic + "ROOM N OF M", after the old page has gone;
  the next page comes up like the gallery lights as you step up to the wall (fade + slight scale); none with Motion Off. On its
  pages the wall keeps its size and its keys keep the page slots (Play first), so Play stays put; on a short wall's pages the
  placard keeps the name alone. Was the shared page bodies on the mat. Own designs 46 / 53.
- Checked (cloud): NativePagesGallery741aTest 4/4 (new; fails on the old code: no galleryPageName, GALLERY_PLACARD not native);
  ARTLIB added to AchFirstRow (+ Rpc, PlayPlace via NATIVE) + ShelfText; PlayPlace / PlayPlaceRpc ARTLIB x1.0 / x1.3 found Play at
  the same place on all three pages; with NoStrayPlay682j, InputContract462, WindowWordsSurvey682, Popup421, WinFocus*,
  Layouts344 / 374, Batch505, NativeConfirm681, NativePages*, UniformKeys673, PopupNativeStorage - 2,803 tests, 0 failures.
  Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesGallery.kt (new), ui/WinScenesMore.kt (GalleryPlacard), ui/WinPageFlow.kt; tests
  NativePagesGallery741aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 740a (24 Nov 2026, cloud run) - P2 class C: Green core's console gets its own pages (native-pages branch)
- CI first: Verify 310 on aa0e172 (dev line) and 982dfb1 (P2, Rental shop) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 982dfb1 -> 945bb17: the fifteenth class C scene (batch 6; Arctic already had
  its own pages since 682y). Green core's glowing system console reads out its own pages under its glow rule, in its monospace
  capitals and the picked glow colour: SPEC (each fact a readout line - label in the dim glow over the value, a glow tick down its
  left - then the story in a cut-corner well headed "// DESCRIPTION"), UNLOCKS (cup, "N / M", a 12-cell core charge bar - one
  earned always charges one, all only when every one is earned - the order as a cut-corner key; each achievement a cut-corner
  line: badge, title, "UNLOCKED <date>" / "LOCKED", "+N"; A shows the whole text and how rare it is), CONTROL ("> " command lines;
  removing ones in alarm red, second A). Heading = "> " + the page's name + a cut-corner cell per page, after the old page has gone;
  the next page opens from one glowing line across its middle like the console's boot; none with Motion Off. On its pages the
  console keeps one height and its keys keep the page slots (Play first), so Play stays put. Was the cover with the shared page
  bodies in the facts' place. Own designs 45 / 53.
- Checked (cloud): NativePagesCore740aTest 4/4 (new; fails on the old code: no corePageName, CORE_PANEL not native); GREENCORE
  added to AchFirstRow (+ Rpc, PlayPlace via NATIVE) + ShelfText; PlayPlace / PlayPlaceRpc GREENCORE x1.0 / x1.3 found Play at the
  same place on all three pages; with NoStrayPlay682j, InputContract462, WindowWordsSurvey682, Popup421, WinFocus*, Layouts344,
  NativeConfirm681, NativePages*, UniformKeys673, PopupNativeStorage - 2,570 + 88 tests, 0 failures. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesCore.kt (new), ui/WinScenesMore.kt (CorePanel), ui/WinPageFlow.kt; tests NativePagesCore740aTest
  (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 739a (24 Nov 2026, cloud run) - P2 class C: Rental shop's tag gets its own pages (native-pages branch)
- CI first: Verify 310 on 5d6a422 (dev line) and fb72ff4 (P2, Panel dashboard) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), fb72ff4 -> 982dfb1: the fourteenth class C scene (first of batch 6). Rental
  shop's yellow rental tag prints its own pages under the title in its black capitals, lit in the shop's neon: CATALOGUE CARD
  (opened by the tag's own CATALOGUE CARD key: facts label over value between dashed rules, the story under a black bar headed
  THE STORY), REWARDS CARD (a member punch card: cup, "N / M", ten punch holes - one earned always punches one, all only when every
  one is earned - the order as a black stamp; each achievement a line with its square badge, title, "EARNED <date>" / "NOT YET",
  "+N PTS"; A shows the whole text and how rare it is), COUNTER (black punched rows; removing ones orange, second A). Heading = the
  page's name (wraps, never cut) + a punch hole per page, after the old page has gone; the next page drops in from above like the
  next card on the tag's string; none with Motion Off. On its pages the tag keeps one size and one row of punched keys (two page
  slots, RENT & PLAY first), so Play stays put. No made-up rental period / due date / price. Was the shared pages in a black frame
  with "▸" words under it. Own designs 44 / 53.
- Found on the way (tests): PlayPlace never checked the Rental shop - it knew neither RENT & PLAY nor CATALOGUE CARD, so it skipped
  the layout; ShelfText could not open its Details. Both now know the shop's words (stronger, not weaker), and PlayPlace SHOP finds
  Play at the same place on all three pages at x1.0 / x1.3.
- Checked (cloud): NativePagesShop739aTest 4/4 (new; fails on the old code: no shopPageName, SHOP_TAG not native); SHOP added to
  AchFirstRow (+ Rpc, PlayPlace via NATIVE) + ShelfText; with PlayPlace*, NoStrayPlay682j, Layouts344, WindowWordsSurvey682,
  Batch505, PopupShade461, Pickups672, ShopTag673, NativeConfirm, PopupNativeStorage, WinFocus, UniformKeys673, NativePages* -
  2,639 tests, 0 failures. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesShop.kt (new), ui/WinScenesConsole.kt (RentalTagCard), ui/WinPageFlow.kt; tests
  NativePagesShop739aTest (new), AchFirstRowRoboTest, PlayPlace682abRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line:
  hand-off docs only.

# Update 738a (24 Nov 2026, cloud run) - P2 class C: Panel dashboard gets the panel's own pages (native-pages branch)
- CI first: Verify 310 on ca697b9 (dev line) and 5e1b096 (P2, Pocket camera) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 5e1b096 -> fb72ff4: the thirteenth class C scene. Panel dashboard's swung-round
  panel shows its own pages on its right side, flat like the dashboard, in the picked palette: OVERVIEW (each fact a flat tile with
  a colour bar down its left, label over value; the story in a flat panel headed ABOUT under a colour bar), ACHIEVEMENTS (cup,
  "N / M", a 10-segment flat meter - one earned always lights one, all only when every one is earned - the order as a flat tile;
  each achievement a flat row with its square badge, title, "Unlocked <date>" / "Locked" and points, lit like the commands; A shows
  the whole text and how rare it is), MANAGE (flat rows like the command column; removing ones in the warning orange, second A).
  Heading = the page's name + a flat segment per page, after the old page has gone; the next page slides in from its side like the
  next panel coming round; none with Motion Off. The art strip now names the console alone (the page name was said twice). Was
  the shared pages in a thin frame. Own designs 43 / 53.
- Checked (cloud): NativePagesPanels738aTest 4/4 (new; fails on the old code: no panelPageName, PANEL_DETAIL not native); PANELS
  added to AchFirstRow (+ PlayPlace / PlayPlaceRpc via NATIVE) + ShelfText; AchFirstRow*, PlayPlace*, NoStrayPlay682j, ShelfText,
  WinFocus, Layouts344, WindowWordsSurvey682, NativeConfirm, PopupNativeStorage, UniformKeys673, NativePages* - 2,575 tests, 0
  failures. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesPanels.kt (new), ui/WinScenesConsole.kt (PanelDetail), ui/WinPageFlow.kt; tests
  NativePagesPanels738aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 737a (24 Nov 2026, cloud run) - P2 class C: Pocket camera gets the cartridge menu's own pages (native-pages branch)
- CI first: Verify 310 on 32e3610 (dev line) and 445fd1f (P2, Bubble home) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 445fd1f -> f2e65f0, merged with the owner session's 682au (Arcade FitText,
  p2review safety mode) -> 5e1b096: the twelfth class C scene. Pocket camera's cartridge menu shows its own pages under the name
  on its light screen, in the pixel font and the palette's four shades: DATA (LABEL / VALUE lines with dotted pixel rules + the
  story in a one-pixel frame headed ABOUT), ALBUM (pixel cup, "03/12", a meter of pixel cells - one earned always shows a cell,
  full only when all are earned - and the order as a menu row; each award a numbered album entry "NO.01" with its badge in a
  square pixel frame, the title, "GOT <date>" / "NOT YET" and the points; the row you are on dark, as on the menu; A shows the
  whole text and how rare it is), SETUP (menu rows with the arrow cursor; removing ones marked "!" and ask for a second A).
  Heading = the page's name + a pixel square per page, after the old page has gone; pages draw down the little screen in the
  window's own switch-on steps with a scan line; none with Motion Off. Was the shared pages in a dark box. Own designs 42 / 53.
- Found by tests and fixed before the push: Play sat a key lower on Options (Play alone there) - the camera's key column keeps
  two keys' room on every page (UniformKeyColumn slots, default unchanged for the other callers); at x1.3 on the RP Classic
  size the first award stood 346 dp tall (number + badge + points beside the title left it a letter wide) - the number and
  points now share the entry's first line.
- Checked (cloud): NativePagesCamera737aTest 4/4 (new; fails on the old code); AchFirstRow + Rpc, ShelfText, WinFocus,
  NoStrayPlay682j CAMERA; PlayPlace + PlayPlaceRpc all layouts; UniformKeys673, WindowWordsSurvey682, Layouts344,
  PopupNativeStorage, NativeConfirm, NativePages* - 848 tests, 0 failures. Post-merge (5e1b096): NativePagesCamera737aTest, AchFirstRowRpc + PlayPlaceRpc CAMERA, FitSearch682au 8/8. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesCamera.kt (new), ui/WinScenesConsole.kt (CameraMenu), ui/WinPageFlow.kt, ui/WinScenesMore.kt
  (UniformKeyColumn slots), ui/StylePocketCamera.kt (PX_TROPHY internal); tests NativePagesCamera737aTest (new),
  AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 736a (24 Nov 2026, cloud run) - P2 class C: Bubble home gets the card's own pages (native-pages branch)
- CI first: Verify 310 on 18d8051 (dev line) and 2e18249 (P2, Airy home + owner's 682at) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 2e18249 -> 445fd1f: the eleventh class C scene. Bubble home's LiveArea card
  shows its own pages on its white info panel, in the card's language: INFO (label / value lines with hairlines + the
  description in a pale box), AWARDS (one line: gold cup, "N / M", a slim round-ended meter in the card's blue, the order as a
  round-ended white key; each award a round-ended white key with a round badge, "Earned <date>" / "Not yet" and the points in a
  gold ring; A rounds it into a card with the whole text and how rare it is), SETTINGS (round-ended white keys with the card's
  white-to-grey face and blue ring; removing ones orange, second A). Heading = the page's name + a bubble per page, after the
  old page has gone; pages swell in like a bubble; none with Motion Off. The page panel was a dark see-through box around the
  shared pages - now white like the first page. Own designs 41 / 53 (class C 11 left).
- Play (the Start plate) stays the first key down the left on every page - PlayPlace BUBBLES x1.0 / x1.3 PASS.
- Checked (cloud): NativePagesBubble736aTest 4/4 (new; fails on the old code); AchFirstRow + Rpc, PlayPlace + Rpc, NoStrayPlay682j,
  ShelfText BUBBLES; WindowWordsSurvey682, PopupMore451, Layouts344, Batch505, Batch489, Visual426, PopupNativeStorage,
  NativeConfirm, UniformKeys, NativePages* - 694 tests, 0 failures. Static PASS. Full suite: CI.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesBubble.kt (new), ui/WinScenesConsole.kt (BubbleCard), ui/WinPageFlow.kt; tests
  NativePagesBubble736aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 735a (24 Nov 2026, cloud run) - P2 class C: Airy home gets the panel's own pages (native-pages branch)
- CI first: Verify 310 on 1eb9328 (dev line) and 6e8c897 (P2, Orbit deck) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 6e8c897 -> da3e595, merged with the owner session's 682at (charging light)
  -> 2e18249: the tenth class C scene. Airy home's floating white panel shows its own pages in its right column, in the same soft
  1999 language: ABOUT (each fact a white round-ended bubble + the story in a speech bubble), STARS (one line: "★ N of M", a
  bubble meter filled in the accent, the order as a round pill; each achievement a white rounded card with a round badge,
  "Got it <date>" / "Still to get" and a round points bubble), SETTINGS (round-ended pills with a dot; removing ones soft red,
  second A). Heading = the page's name in the light face + page dots, after the old page has gone; pages float up like a bubble;
  none with Motion Off. Own designs 40 / 53 (class C 12 left).
- Found by tests and fixed before the push: at x1.3 on the 640 x 427 window and the RP Classic the first star showed half a card
  (16 px, then 46 px of 73) - the stars header is one line now (the order pill's words slide, rule 11) and a tight panel's pages
  take the small round keys, a smaller heading and closer edges. Play keeps two page slots - same place on all three pages.
- Checked (cloud): NativePagesAiry735aTest 4/4 (new); AchFirstRow + AchFirstRowRpc + ShelfText + PlayPlace + PlayPlaceRpc AIRY,
  Airy477, WinFocus AIRY, NoStrayPlay682j all layouts, WindowWordsSurvey682, NativeConfirm, PopupNativeStorage, Layouts330,
  UniformKeys, NativePages* - 0 failures; after the merge NativePagesAiry + ChargeLight682at green. Static PASS. Full suite: CI.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesAiry.kt (new), ui/WinScenes.kt (AiryPanel), ui/WinPageFlow.kt; tests NativePagesAiry735aTest
  (new), AchFirstRowRoboTest, ShelfTextRoboTest; docs NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 734b (24 Nov 2026, cloud run) - P2 class C: Orbit deck gets the console's own screens (native-pages branch)
- CI first: Verify 310 on 00d7e9b (dev line) GREEN; P2 branch: ec5addf (owner session, Arcade) RED, fixed by the owner session's
  6a9e2d4 (GREEN, includes 734a's test fix) - nothing left for this run.
- Task 5 on `claude/v0674-native-pages` (worktree), 6a9e2d4 -> 6e8c897: the ninth class C scene. Orbit deck's console (chrome
  edge, scan lines, glow caps, mono readouts) shows its own screens: DATA (fact readouts + the story as a LOG panel), TRACKS (the
  count + lit-cell strip, each achievement a numbered track cell + badge + mono UNLOCKED / LOCKED line + "+N PTS"), COMMANDS
  ("▸ LABEL" command lines; removing ones amber-red, second A). Heading = page code + page cells + READY lamp, after the old page
  has gone; pages roll up like a terminal; none with Motion Off. Own designs 39 / 53 (class C 13 left).
- Found by tests and fixed before the push: Play moved on Options (the arc fan had one key fewer; it now keeps PAGE_SLOTS places
  on pages, the narrow row two slots); an existing defect - at x1.3 a long console name ran under READY (own line now).
  Test fixes: PlayPlace682ab's Play matcher missed Orbit's labelled + described narrow key ("play play"); NoStrayPlay682j named
  the focus by its text only, so on the icon-only arc it "reached Play" anywhere - a key with no text is named by its description.
- Checked (cloud): NativePagesOrbit734bTest 4/4 (new); PlayPlace + PlayPlaceRpc all native layouts; NoStrayPlay682j 80/80; every
  ORBIT / Orbit case (AchFirstRow, ShelfText 24, WindowWordsSurvey, WinFocus, LazyRows, OrbitSpin, OrbitKeyLabel); PopupNativeStorage;
  Layouts330 - 0 failures. Static PASS. Full suite: GitHub CI on the push.
- Not tested: hardware (HW-28 extended), emulator review; not owner-approved.
- Files (P2 branch): ui/WinPagesOrbit.kt (new), ui/WinScenes.kt, ui/WinPageFlow.kt; tests NativePagesOrbit734bTest (new),
  AchFirstRowRoboTest, ShelfTextRoboTest, PlayPlace682abRoboTest, NoStrayPlay682jTest; docs NATIVE_PAGES_P2.md, NATIVE_PAGES_AUDIT.md.
  Dev line: hand-off docs only.

# Update 734a (24 Nov 2026, cloud run) - CI fix on the native-pages branch (Case flow test expectation)
- CI first: Verify 310 on 194557a (dev line) GREEN; on d3907c7 (733a, P2 branch) RED - both runners: 4286 tests, 1 failed,
  PopupNativeStorageTest.storageKeepsItsOwnPages. The test named Case flow (CASE_MEDIA) as an example of a scene still on the
  shared pages; 733a gave Case flow its own pages, so the app was right and the test's example was out of date.
- Fix on `claude/v0674-native-pages` (worktree), d3907c7 -> 50cfb3f, test only: the check now walks every scene not in
  NATIVE_PAGE_SCENES (each must answer false, and at least one must remain), and Case flow is asserted native. No assertion
  weakened: the old single-scene check is a subset of the new one; the next P2 conversion can no longer turn it red.
- Checked (cloud): PopupNativeStorageTest 9/9 (failed on d3907c7 in CI). Static PASS. Full suite: GitHub CI on this push.
- Not tested: nothing new for hardware (test-only change; HW-28 unchanged).
- Files (P2 branch): app/src/test/java/com/shelf/launcher/ui/PopupNativeStorageTest.kt. Dev line: hand-off docs only.

# Update 733a (24 Nov 2026, cloud run) - P2 class C: Case flow gets the case's own pages (native-pages branch)
- CI first: Verify 310 on 3f6f2f6 (dev line) GREEN; on 91247df (732a, P2 branch) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 91247df -> d3907c7: the eighth class C scene. The case opened into its media
  keeps its dark glass stage, black glass well with a shine, accent-edged name band and glossy pills reflected on the floor; its
  pages take the picture's place in the glass well, like the menu of the disc inside: DETAILS (facts as glass strips with the
  name band's accent edge, the story in its own glass panel), EXTRAS ("N of M unlocked" over a glossy bar with its reflection;
  each achievement a glass slide - badge with reflection, title, "Unlocked <date>" / "Locked", points pill; A opens the whole
  text + rarity; lazy rows), SETUP (glossy option pills; removing ones red, second A). Heading: accent edge + page name + a pill
  per page, after the old page has gone; pages flow in like the next case; none with Motion Off. Before: the shared page body
  squeezed into the 110-300 dp picture band.
- Found by the tests: Play moved between pages (window sized by its content) -> on its pages the case keeps one size (the
  stage), pills two slots, Play the first. PlayPlace682ab's More matcher missed a labelled + described More key ("more more"), so
  for Case flow it compared Info with Details and never reached the other pages - it now reads More as AchFirstRow does (not a
  weaker check: it reaches more pages; all layouts still pass).
- Checked (cloud): compile OK; NativePagesCase733aTest 4/4 (new; fails on the old code: no casePageName, CASE_MEDIA not native);
  CASEFLOW added to AchFirstRow (+ PlayPlace / PlayPlaceRpc) + ShelfText; AchFirstRow / ShelfText / PlayPlace* / WinFocus /
  NoStrayPlay / NativeConfirm / PageHandoff / ListHeadTurn / UniformKeys / PopupMore451 / WindowWordsSurvey / Layouts330 /
  Pickups672 / Batch506 / NativePages*: 2286 tests 0 failures. Static PASS. Gradle with VOLTCAP_MAVEN_MIRROR.
- Not tested: hardware (HW-28 extended), emulator review; not visually approved. Native pages: 38 / 53 own designs on the P2 branch.
- Files (P2 branch): ui/WinPagesCase.kt (new), ui/WinScenes.kt (CaseFlowMedia), ui/WinPageFlow.kt, test NativePagesCase733aTest.kt
  (new), AchFirstRowRoboTest.kt, ShelfTextRoboTest.kt, PlayPlace682abRoboTest.kt, docs/claude/NATIVE_PAGES_P2.md + _AUDIT.md.
  Dev line: hand-off docs only.

# Update 732a (24 Nov 2026, cloud run) - P2 class C: File select gets the file's own screens (native-pages branch)
- CI first: Verify 310 on c157066 (dev line) GREEN; on ee74963 (731a, P2 branch) GREEN (run 45402171675).
- Task 5 on `claude/v0674-native-pages` (worktree), ee74963 -> 91247df: the seventh class C scene. The turned-over save file keeps
  its chunky bevelled block, outlined capitals, yellow lit state and dark inset; its pages are the file's own screens on that
  inset: DETAILS (each fact a fat rounded slot - yellow label, white value - and the story in its own slot), STARS (big star +
  "N / M STARS", a row of little stars, yellow for yours, outlined still to get, one standing for several past 24; each
  achievement a rounded row - star, round badge, outlined title, "GOT IT <date>" / "NOT YET", "+N"; A opens the whole text +
  rarity; lazy rows), OPTIONS (fat round slots like the file's buttons; removing ones red with "ERASE? PRESS A AGAIN"). The top row
  names the page with a round pip per page after the old page has gone (it showed the shared page name at once); the next screen
  pops in from 94 %; none with Motion Off.
- Found by the tests: Play moved between pages (PlayPlace682ab FILESELECT x1.0 + x1.3) -> two page slots, Play the first (as
  Box / Memory card); x1.3 tight file left the first achievement 62 of 73 px (AchFirstRow) -> the star row gives way there, the
  count line stays; no double padding in the inset.
- Checked (cloud): compile OK; NativePagesFile732aTest 5/5 (new; fails on the old code: no filePageName, FILE_CARD not native);
  FILESELECT added to AchFirstRow + ShelfText; FILESELECT cases of 8 Robolectric suites + NativeConfirm / PageHandoff / ListHeadTurn
  / UniformKeys / PopupMore451 / Layouts330 / WindowWordsSurvey / CubeFacet: 628 tests 0 failures; NativePages* + PopupNativeStorage
  + DiscTracks green. Static PASS. Gradle needed VOLTCAP_MAVEN_MIRROR (Maven Central 429).
- Not tested: hardware (HW-28 extended), emulator review; not visually approved. Native pages: 37 / 53 own designs on the P2 branch.
- Files (P2 branch): ui/WinPagesFile.kt (new), ui/WinScenes.kt (FileCardBack), ui/WinPageFlow.kt, test NativePagesFile732aTest.kt
  (new), AchFirstRowRoboTest.kt, ShelfTextRoboTest.kt, docs/claude/NATIVE_PAGES_P2.md + _AUDIT.md. Dev line: hand-off docs only.

# Update 731a (24 Nov 2026, cloud run) - P2 class C: Cardboard box gets the insert's own sheets + P2 branch CI fix (native-pages branch)
- CI first: Verify 310 on b2c90cc (dev line) GREEN. P2 branch RED on 911681e (run 45393737656): PlayPlace682ab / PlayPlaceRpc682ab
  MEMCARD x1.0 + x1.3 (4 of 4,139) - 730a's Memory card pages put Play alone in the middle on COMMANDS. Fixed here (two page slots,
  Play the first); the owner's live session pushed the same fix meanwhile (682as) - theirs kept in the merge (ee74963).
- Task 5 on `claude/v0674-native-pages` (worktree), 31f0a09 -> ee74963: the sixth class C scene. The Cardboard box's insert sheet
  keeps its cream paper, tape, typewriter face and rubber stamps; its pages are the slip's other sheets on the same paper:
  CONTENTS (the Details stamp's own name - numbered facts on dotted leaders, the story as REMARKS), CHECKLIST ("N OF M CHECKED"
  over one row of typed boxes; each achievement a [X] / [ ] line with badge, "CHECKED <date>" / "NOT YET", points; A opens the
  whole text + rarity; lazy rows), SERVICE (typed option lines, stamped in the accent when focused; removing ones red with a VOID?
  second A). Heading "SHEET n OF m" + page name + small sheet tabs after the old page has gone; the next sheet feeds up from
  under; none with Motion Off. The first page's header now says INSERT · INVENTORY (it said CONTENTS, the Details stamp's name).
- Found by the tests (BOX was in no text suite before): the first page's end-aligned fact values ('Never played', '140 / 160')
  were laid out across the whole room, reported 212 px past their own box (ShelfText BOX 12/24 FAIL) -> no longer end-aligned (the
  dotted leader puts them at the right). ShelfText / PlayPlace could not reach the box's controls (CONTENTS stamp; Options / More
  as icon-only stickers) -> matched by description / "contents" word (reaching, not loosening).
- Checked (cloud): compile OK; NativePagesBox731aTest 6/6 (new; fails before: no boxPageName / BOX_SHEET not native); BOX added to
  AchFirstRow + ShelfText (846 / 0); after merging the owner's 682ar4: 11 native-page suites 1,306 / 0; PlayPlace + PlayPlaceRpc
  151 / 0; AchFirstRowRpc682r + LazyRows682aq 315 / 0; after the 682as merge PlayPlace + 730a + 731a green. Static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not visually approved. Native pages: 36 / 53 own designs on the P2 branch.
- Files (P2 branch): ui/WinPagesBox.kt (new), ui/WinScenes.kt (BoxInsertSheet), ui/WinPageFlow.kt, test NativePagesBox731aTest.kt
  (new), AchFirstRowRoboTest.kt, ShelfTextRoboTest.kt, PlayPlace682abRoboTest.kt, docs/claude/NATIVE_PAGES_P2.md + _AUDIT.md.
  Dev line: hand-off docs only.

# Update 730a (24 Nov 2026, cloud run) - P2 class C: Memory card gets the save browser's own screens (native-pages branch)
- CI first: Verify 310 on d2d508f (dev line) GREEN; on 546f5b99 (729a, P2 branch) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 57ddc94 (merged with the owner session's 682ar3 push -> 579d131, doc e59f3c6):
  the fifth class C scene. The save browser keeps its grey screen, turning icon, yellow title and glowing choice words; its pages
  are the browser's own screens on the dark glass panel at the right: INFORMATION (label / value lines + the story as Notes),
  MEMORY BLOCKS ("N / M blocks saved" over one row of memory blocks, lit yellow for yours; each achievement a save entry - square
  badge, "Saved <date>" / "Empty block", points; A opens the whole text + rarity; lazy rows), COMMANDS (word lines with the
  choices' glow; removing ones red, second A). Heading: page name in yellow + one small block per page, the shown one lit, after
  the old page has gone. The panel now runs from under the title to above the choices (measured), the facts make way on a page.
- Found by the tests (Memory card was in no text suite before): at x1.3 a long console name ran one line under the save's title
  and was cut - also on the Info page (existing defect, ShelfText MEMCARD x1.3 6/24 FAIL) -> the card block keeps left of the
  title column and the name wraps; a wrapping 40-block strip left the first achievement 2 px short at x1.3 (AchFirstRow n=40) ->
  one row of blocks.
- Checked (cloud): compile OK; NativePagesMemCard730aTest 5/5 (new; fails on the old code); MEMCARD added to AchFirstRow +
  ShelfText; with WinFocus / NoStrayPlay / PopupMore451 / Layouts330 / WindowWordsSurvey682 / CubeFacet676i 581 tests 0 failures;
  after the merge 730a + WinFocus / NoStrayPlay MEMCARD + PageHandoff682ar + ListHeadTurn682ar green; QA selftest OK; static PASS.
- Not tested: hardware (HW-28 extended), emulator review; not visually approved. Native pages: 35 / 53 own designs on the P2 branch.
- Files (P2 branch): ui/WinPagesMemCard.kt (new), ui/StyleMemoryCard.kt, ui/WinPageFlow.kt, test NativePagesMemCard730aTest.kt (new),
  AchFirstRowRoboTest.kt, ShelfTextRoboTest.kt, docs/claude/NATIVE_PAGES_P2.md. Dev line: hand-off docs only.

# Update 729a (24 Nov 2026, cloud run) - P2 class C: Hero carousel / Hero tiles get the banner's own pages (native-pages branch)
- CI first: Verify 310 on e9092e9 (728a, dev line) GREEN; on 864e293 (P2 branch) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), b70895f0 (merged with the owner session's 682ar / 682ar2 pushes -> 546f5b99):
  the fourth class C scene, shared by two layouts. The Hero banner keeps its key art, gradient and logo; on its pages the name
  steps down to a smaller title, the banner's tab strip (all page names, the shown one underlined in white) takes the info line's
  place, the art darkens a shade and the text column widens a little. THE FEATURE (facts as big key figures with an accent rule;
  the story as a pull quote), HALL OF FAME (big "N / M" figure, slim progress bar, each achievement a billboard row - round
  badge, "Unlocked <date>" / "Locked", points pill; A opens the whole text + rarity; lazy rows), QUICK ACTIONS (big pill buttons;
  removing ones red, second A). The next page grows up out of the banner's lower left corner; none with Motion Off.
- Found by the tests: at x1.3 the full-size title (3 reserved lines) + info line left the Hall of Fame 0 px for its first
  achievement (AchFirstRow HERO / HERO_TILES big=true 6/6 FAIL) -> the compact heading on pages fixed it.
- Checked (cloud): compile OK; NativePagesHero729aTest 4/4 (new; fails on the old code); HERO + HERO_TILES added to AchFirstRow
  + ShelfText; with WinFocus / NoStrayPlay / LazyRows / PlayPlace / CategoryStable394 / NativeConfirm / UniformKeys /
  NativePagesTime728a: 1,884 tests 0 failures (100 Hero cases, none skipped); after merging 682ar: Hero cases + LazyRows /
  ListHeadTurn682ar / PageHandoff682ar 357 tests 0 failures. Static PASS, QA selftest OK. Hardware NOT TESTED (HW-28), not
  visually approved. Not on the dev line.
  Files (P2 branch): ui/WinPagesHero.kt (new), ui/WinScenesHomes2.kt (HeroBanner), ui/WinPageFlow.kt, tests
  NativePagesHero729aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest, docs/claude/NATIVE_PAGES_P2.md. Dev line: hand-off docs.
- Note: the owner's live session pushed 682ar / 682ar2 to the P2 branch while this run held the lock; merged (no conflicts), nothing overwritten.

# Update 728a (24 Nov 2026, cloud run) - P2 class C: Timeline gets its own Details / Achievements / Options (native-pages branch)
- CI first: Verify 310 on 678c10e (727a lock commit, dev line; 974c7bb itself was cancelled by the newer push) GREEN; on 8a73d96
  (P2 branch) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 864e293: the third class C layout. Timeline's entry (hanging from the year
  line) keeps its cover, name and console line; on its pages the facts area becomes the page, each its own small vertical
  timeline in the accent: CHRONICLE (facts as stops down the line, whole words; THE STORY SO FAR at its end, a D-pad stop),
  MILESTONES (each achievement a stop - filled node + "Reached <date>" when yours, open ring + "Ahead" when not - badge, title,
  "N pts"; "N of M milestones reached", order pill, A opens whole text + rarity; lazy rows), BRANCHES (each option a branch tick
  to a rounded tag; removing ones red, second A). Page name + a short page line (one tick per page) beside it after the old page
  has gone; pages come along the line of time (from the right forward, from the left back). Steady entry height on pages
  (max 480 dp); Play keeps its slot; L1 / R1 anywhere. The line is drawn behind each stop (no intrinsic measuring).
- Checked (cloud): compile OK; NativePagesTime728aTest 4/4 (new; fails on the old code - no timePageName, TIMELINE_ENTRY not
  native); TIMELINE added to AchFirstRow + ShelfText; with WinFocus / NoStrayPlay / LazyRows / PlayPlace (+ RPC) /
  WinPresentation / Batch508 / Visual426: 1,850 tests 0 failures (52 Timeline cases, none skipped); Hierarchy529 /
  CategoryStable394 / WindowWordsSurvey682 / NativePages681a / Batch2 / UniformKeys / NativeConfirm / PopupNativeStorage /
  Popup421 / NoArtCaption684: 597 tests 0 failures. Static PASS. Hardware NOT TESTED (HW-28), not visually approved. Not on
  the dev line.
  Files (P2 branch): ui/WinPagesTime.kt (new), ui/WinSceneFamilies.kt (TimelineHang), ui/WinPageFlow.kt, tests
  NativePagesTime728aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest, docs/claude/NATIVE_PAGES_P2.md. Dev line: hand-off docs.

# Update 727a (24 Nov 2026, cloud run) - P2 class C: Channel grid gets its own Details / Achievements / Options (native-pages branch)
- CI first: Verify 310 on 045fac8 (726a, dev line) GREEN; on 5d53277 (P2 branch) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 8a73d96: the second class C layout. Channel grid's window (the rounded
  preview card in the grid's palette) now draws the channel's own screens in its preview well instead of the shared page body:
  CHANNEL INFO (facts on one rounded info card, the story as the "About this channel" bubble), STAMPS (rounded pills with a
  round stamp - inked star when yours, empty ring when not - and points; "N of M stamps", order pill, A opens date / rarity;
  lazy rows), SETTINGS (big rounded pills; removing ones red and ask for a second A). Header with the screen name and pager
  dots; screens slide in from the side like channel pages. Info (banner) and its More page unchanged.
- Bugs found on the way (only reachable once the scene stays composed under its pages) and fixed: B from Options landed on
  More's first key; two key rows swapped per turn (now one row, Play in the same slot on every screen); an L1 / R1 storm left
  nothing lit because the opener (Details) sits behind the closed More key - the closed More key now answers for those keys.
- Checked (cloud): compile OK; NativePagesChan727aTest 4/4 (new; fails on the old code); CHAN in AchFirstRow / ShelfText /
  WinFocus / PlayPlace (+ RPC) / NoStrayPlay / LazyRows + NativeConfirm / WinPresentation / Batch2 / UniformKeys / Chip726a /
  PopupNativeStorage: 104 tests 0 failures; Hierarchy529 (source-shape string updated to the single row), Batch494/496/506/507,
  Popup421, Visual426, WindowWordsSurvey682, CategoryStable394: green. LazyRows n=0 now also accepts the card's "Start" key.
  Static PASS. Hardware NOT TESTED (HW-28), not visually approved. Not on the dev line.
  Files (P2 branch): ui/WinPagesChan.kt (new), ui/WinScenesWii.kt, ui/WinPageFlow.kt, tests NativePagesChan727aTest (new),
  AchFirstRowRoboTest, ShelfTextRoboTest, LazyRows682aqTest, Hierarchy529Test, docs/claude/NATIVE_PAGES_P2.md. Dev line: hand-off docs.

# Update 726a (24 Nov 2026, cloud run) - P2 class C: Circuit board gets its own Details / Achievements / Options (native-pages branch)
- CI first: Verify 310 on 55b7361 (725b, dev line) GREEN; on eb4af38 (P2 branch) GREEN.
- Task 5 on `claude/v0674-native-pages` (worktree), 5d53277: the first class C layout. Circuit board's window (the chip's
  datasheet on the board, Board colours) now draws its own sections in the sheet's monospace silkscreen instead of the shared
  page body: CHARACTERISTICS (PARAMETER / VALUE table between rules, the story as FUNCTIONAL DESCRIPTION), PIN STATES (each
  achievement a numbered pin with an LED, HIGH / LOW, "N PT", order key, A opens date / rarity; lazy rows), JUMPERS (J1 ...,
  the cap bridges the pins while focused; removing ones red and ask for a second A). Heading "SECTION n · NAME" under the name
  after the old section has gone; the signal slides in from the trace side; Play keeps its slot; L1 / R1 anywhere. Info
  (PINOUT) unchanged. New WinPagesChip.kt; ChipSheet (WinScenesHomes2.kt) uses NativePages; CHIP_SHEET in NATIVE_PAGE_SCENES.
- Checked (cloud): compile OK; NativePagesChip726aTest 4/4 (new; fails on the old code - no chipPageName, CHIP_SHEET not native);
  CIRCUIT added to AchFirstRow 6/6 (+ RPC), LazyRows 8/8, PlayPlace 2/2 (+ RPC 2/2), NoStrayPlay 2/2, WinFocus 8/8, ShelfText
  24/24; WinPresentation / Visual426 / PopupNativeStorage / NativePages681a / Review682ag / UniformKeys green. Static PASS (no
  finding in the new file). Hardware NOT TESTED (HW-28), not visually approved. Not on the dev line (P2 branch until the owner's
  comparison). Files (P2 branch): ui/WinPagesChip.kt (new), ui/WinScenesHomes2.kt, ui/WinPageFlow.kt, tests
  NativePagesChip726aTest (new), AchFirstRowRoboTest, ShelfTextRoboTest, docs/claude/NATIVE_PAGES_P2.md. Dev line: hand-off docs.

# Update 725b (24 Nov 2026, cloud run) - P2 branch: dev line merged in, QA selftest red fixed (QA tooling)
- CI first: Verify 310 on 35bb129 (725a) GREEN.
- Task 5 prep on `claude/v0674-native-pages` (worktree): the dev line (721a-725a, 31 commits) merged in (31e2931; one
  conflict, tools/qa/selftest/test_qa.py - both sides' new classes kept). The P2 branch's QA selftest was RED on 7110d79
  (TestWinGuard682jc: p2review.sh r714's k_home pressed raw `input keyevent KEYCODE_BUTTON_` around the window guard).
  Fixed in eb4af38: k_home -> wg_key_home (R1 only while the confirmed home holds the focus and says HOME); the B that closes
  the R1 panel -> new winguard wg_key_main (only while the QA app's confirmed main window holds the focus; anything else in
  front aborts with nothing pressed). +2 selftests (fail on the old code). The lock file on the P2 branch keeps its own state.
- Checked (cloud): merged P2 tree compiles (:app:compileDebugUnitTestKotlin OK); QA selftest 264 OK; static checks PASS.
  Targeted unit tests NOT RUN here (Maven Central 429 on the unit-test classpath) - CI on eb4af38 runs them.
- No app code changed on either line; no hardware. Files: P2 branch tools/qa/device/winguard.sh, tools/qa/device/p2review.sh,
  tools/qa/selftest/test_qa.py; dev line hand-off docs only.

# Update 725a (24 Nov 2026, cloud run) - Task 4: START > Categories (an installed app / Android game in several categories at once)
- CI first: Verify 310 on ff28c4f (724a) GREEN.
- Owner Task 4: START on an installed app or Android game now has "Categories…" (under Details; its subtitle names where it is
  listed). The dialog (AppCategoriesDialog): Automatic / Android games / Other apps (reuses forcedGames / forcedApps), Recomps
  (724a mark), Consoles (the library's consoles first, then the ones it is in; "More consoles…" lists every console Voltcap
  names; stores / Android / Other apps / aliases never offered) and a Collections… link to the existing picker. Every press
  applies at once. New LibraryAppsSettings.appConsoles (prefs library_apps "app_consoles", keyed by package: kept across
  rescans, restarts and APK updates, backed up with library_apps). A console lists those apps with its games (same record, once
  in All); a console with only an app appears in L2 / R2 and hides again when the last one is taken off (open -> back to All).
  An app listed anywhere by hand is in the library. Manual beats automatic: a recomp you set as an app is in Other apps too
  (automatic recomps still never are). Launch, saves, play time, art, achievements and metadata are keyed as before.
- Tests: AppCategories725aTest 6/6 (new; fails on the old code - no field / no console listing), Recomps724aTest 5/5,
  ContinueApps450Test 10/10, Batch482Test 7/7, CategoryStable394Test 6/6 PASS (cloud, compiled with the Maven mirror); static
  checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/data/AppCategories.kt (new), data/LibraryAppsStore.kt, data/ConsoleNames.kt,
  LauncherUiState.kt, LauncherViewModel.kt, ui/AppCategoriesDialog.kt (new), ui/GameOptionsDialog.kt, ui/LauncherScreen.kt,
  ui/LauncherUiFlags.kt; test app/src/test/java/com/shelf/launcher/data/AppCategories725aTest.kt (new).
- NOT TESTED: handheld (HW-24 725a: D-pad / touch, x1.3 popclip, restart). ROMs (a ROM in a second console) not offered - Task 4
  names installed games / apps.

# Update 724a (24 Nov 2026, cloud run) - Task 3: Recomps category (installed recomp / native-port apps, marked by hand)
- CI first: Verify 310 on c7f4430 (723a) GREEN.
- Owner 22:43 item 5 / Task 3: new platform key RECOMPS_PLATFORM ("Recomps"); LibraryAppsSettings.recomps (prefs library_apps
  "recomps", already backed up by SettingsScopes). Settings > Apps in your library: a "Recomp?" / "Recomp ✓" chip under each
  app's name (D-pad / touch). A marked app: in Recomps and in All (whatever the apps mode), never in Other apps; an Android game
  stays in Android games too (detector untouched); same Game record (launch, stable key, saves, play time, art, metadata
  unchanged; no duplicate in All). The category appears in L2 / R2 / tiles only while it has a game; taking the last mark off
  while Recomps is open goes back to All. Left out of the ROM-platform lists (collections dialog etc.). No auto-suggest: no
  reliable detector exists (no package-name guessing, Windows builds never assumed) - stays OPEN for a vetted list.
- Tests: Recomps724aTest 5/5 (new; fails on the old code - no key / no field), ContinueApps450Test 10/10, Batch482Test 7/7,
  CategoryStable394Test 6/6 PASS (cloud); static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/LauncherUiState.kt, LauncherViewModel.kt, data/LibraryAppsStore.kt,
  ui/AppsLibraryDialog.kt, ui/LauncherScreen.kt; test app/src/test/java/com/shelf/launcher/data/Recomps724aTest.kt.
- NOT TESTED: handheld (HW-24 724a). START -> multiple categories (Task 4) is the next item.

# Update 723a (24 Nov 2026, cloud run) - Task 2: new R1 Focus position tile (Voltcap row, Tile home) + 53-layout matrix
- CI first: Verify 310 on 4404495 GREEN (b57bf66's run cancelled by the newer push).
- Owner 22:43 item 4 / Task 2: audit of the 53 layouts (code): only the Voltcap row (FocusPosition, GameDock) and Tile home
  (TileFocus, TileHome) have a horizontal focus anchor; matrix docs/claude/R1_FOCUS_POSITION_723.md (SUPPORTED 2, NOT OFFERED 51,
  Hero's cover side is not a focus position). New R1 tile "Focus" (FocusPosTile723.kt): reuses those two settings (no new pref,
  nothing migrated); press = next choice (Left / Middle; Edges / Left / Middle / Right), hold = the list with the current one
  marked; hidden on the other 51 layouts; greyed with the reason while the carousel look (always middle) or the Voltcap row's
  "Covers · first one wide" keeps the game in one place. Goes after the saved R1 tiles (R1_APPENDED): saved order unchanged;
  pinnable to L1 ("Focus position"); in the R1 tile walk (TileCheck).
- Tests: FocusPosTile723aTest 4/4 (new; old code had no tile / rule), R1Compat326Test 6/6, Batch491Test 6/6, TileWalk329Test 7/7,
  RowTileExactHandler718aTest 3/3 PASS (cloud, compiled with the Maven mirror); static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/FocusPosTile723.kt (new), ui/QuickSettings.kt, ui/R1TileRules.kt,
  ui/R1Extras.kt, ui/R1Shortcuts.kt, ui/TileCheck.kt, data/BuiltinShortcuts.kt,
  app/src/test/java/com/shelf/launcher/ui/FocusPosTile723aTest.kt (new); docs/claude/R1_FOCUS_POSITION_723.md (new).
- Hardware NOT TESTED: HW-24 723a (KONKR x1.0 / x1.3: focus movement, Endless, category alignment, hold list by D-pad + touch).

# Update 722a (24 Nov 2026, cloud run) - Task 1: Edit Home / preset preview matches the real Home at Top
- CI first: Verify 310 on e77f9fa (721a) GREEN.
- Owner 22:43 item 3 ("Edit Home previews kept", preview = real Home): PresetPreview at Top drew the row at 0.2 with the game's
  name ABOVE it and the clock / battery bar at the TOP. The real Home at Top (Classic row, Tile home; not Grid, TV room or a style
  layout) puts the row right under the edge (16 dp / 60 dp), the name UNDER it (nameBelow) and the status bar at the BOTTOM,
  above the legend. New pure PreviewDock (same rule as LauncherScreen atBottom / barTop); Middle and Bottom drawn exactly as before.
- Tests: PreviewDock722aTest 4/4 PASS (new; fails on the old fixed 0.2 top) (cloud, compiled with the Maven mirror); static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/PresetPreview.kt,
  app/src/test/java/com/shelf/launcher/ui/PreviewDock722aTest.kt (new).
- Hardware NOT TESTED: HW-24 722a (by eye, KONKR, with 721a).

# Update 721a (24 Nov 2026, cloud run) - Task 1: Tile home Top keeps clear of the profile pictures AND a top-corner music player
- CI first: Verify 310 on a8a3ef6 (720a) GREEN.
- Owner 22:43 item 3 (Tile home Top vs the profile row, Batch 521 / Sprint 527 minimum): audited. Middle already keeps both
  floors (badgeFloor, musicFloor). Top did not: with Switch-style profile pictures shown it used maxOf(60 dp, pictures + 8 dp) and
  ignored the music player Home shows in a top corner (Sprint 528's floor applied only without the pictures), so a player at the
  top right (~112 dp bottom) sat on the tiles / first pill. New pure TileRows.topPadDp: 8 dp under whichever reaches lower; with
  only one of them (or neither) the result is exactly as before (60 / measured pictures / 10 dp / music + 8).
- Tests: TileTopMusic721aTest 3/3 (new; the old rule gives 60 dp for the 120 dp case), Batch521Test 4/4 + TileRowsTest 12/12
  (source checks moved to the helper), TileRowPlaceSpots714aTest 4/4 PASS (cloud, compiled); static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/LauncherScreen.kt, ui/TileRows.kt,
  app/src/test/java/com/shelf/launcher/ui/TileTopMusic721aTest.kt (new), Batch521Test.kt, TileRowsTest.kt.
- Hardware NOT TESTED: HW-24 721a (by eye, KONKR x1.0 / x1.3).

# Update 720a (24 Nov 2026, cloud run) - Task 1: QA path for the real Edit Home D-pad move of the added Play part (715a)
- CI first: Verify 310 on d11266d (719a) GREEN.
- Owner 22:43 item 3: "a safe path for the real Edit Home D-pad movement and the added Play part". New (QA app / hooks file only,
  normal use unchanged): voltcap_qa_edit ("EDIT <part>" while Edit Home is open, "HOME" otherwise) so a script presses D-pad
  keys in Edit Home only while it really is open on the part, and `--ez voltcap_test_reach true` logs one `reach` line built
  from the home's own prepareReach (the decision a real ▲ / ▼ uses): the Play part's saved / moving / drawn y, above / below,
  the zones up / down, the zone the D-pad is on, Edit Home on / off (PlayReach720.kt).
- tools/qa/device/play720.sh (LEVEL 1, QA app only, snapshot saved / restored; never A, R1 or taps; STOP with nothing pressed
  when a mark does not match): header off + "Play / Continue" added on the Voltcap row at y 0.44 -> ▲ reaches it; Edit Home,
  five real ▼ -> Done -> ▼ reaches it; ▲ ▲ + Y (Undo) = one step; Discard keeps the saved place; restart keeps it; Reset this
  part; Row Top through the R1 tile's handler (preview) -> ▲ reaches Play. tools/qa/tools/play720.py grades it (wrong
  direction, unsaved / wrong move, Undo / Discard / Reset mistakes, a missed key = FAIL; setup not applied, old build, STOP = INFRA).
- Tests: PlayReach720aTest 3/3 (new), HeaderReachDirection715aTest 3/3, RowCombo719aTest 3/3 PASS (cloud, compiled with the
  Maven mirror); QA selftest 235/235 incl. TestPlay720Grader720a 6/6; static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/PlayReach720.kt (new), ui/LauncherScreen.kt, ui/TestHooks.kt,
  app/src/test/java/com/shelf/launcher/ui/PlayReach720aTest.kt (new), tools/qa/device/play720.sh (new),
  tools/qa/tools/play720.py (new), tools/qa/selftest/test_qa.py.
- Hardware NOT TESTED: HW-24 720a (play720.sh x1.0 + x1.3 on the KONKR; RP Classic too if connected).

# Update 719a (23 Nov 2026, cloud run) - Task 1: QA path for 716a's real combination (header + news + every category + bar player)
- CI first: Verify 310 on d1c70cd (718a) GREEN.
- Owner 22:43 item 3: "716a passed with defaults - still the combination game header + game / news + full category bar + music /
  status widgets". The 22:03 live result said no QA hook could set those options. New (QA builds with the hooks file only,
  normal use unchanged): `--es voltcap_test_rowcombo on|off` previews that combination on the layout in use (RowCombo719.appearance:
  Game info + news, category bar of every category incl. the layout's own choice; Features.homeHeader on, held in memory
  during the preview; a fake song so the status bar's player shows; off puts the header and the song back) and
  `--ez voltcap_test_rowcol true` logs one `rowcol` line: where the Voltcap row's column landed (top / bottom) vs the status
  bar's bottom edge and the screen, in dp, plus which parts were really on.
- tools/qa/device/row716.sh (LEVEL 1, QA app only, snapshot saved / restored, no key / tap except B on a first-start picker):
  Classic, defaults at Middle / Bottom / Top, then the combination at Middle / Bottom / Top / Middle through the R1 tile's own
  step (voltcap_test_dock = rowTilePress). tools/qa/tools/row716.py: FAIL when the column starts under the bar or runs off the
  bottom although it fits; a taller-than-the-room column spilling at the bottom is noted (716a's design); combination not on,
  wrong layout or an old build = INFRA.
- Tests: RowCombo719aTest 3/3 (new), RowColumnUnderBar716aTest 4/4, RowTileQaLine717aTest 3/3, RowTileExactHandler718aTest 3/3 PASS
  (cloud, compiled); QA selftest 229/229 incl. TestRow716Grader719a 6/6; static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/RowCombo719.kt (new), ui/LauncherScreen.kt, ui/TestHooks.kt,
  app/src/test/java/com/shelf/launcher/ui/RowCombo719aTest.kt (new), tools/qa/device/row716.sh (new), tools/qa/tools/row716.py (new),
  tools/qa/selftest/test_qa.py.
- Hardware NOT TESTED: HW-24 719a (row716.sh x1.0 + x1.3 on the KONKR; RP Classic too if connected).

# Update 718a (23 Nov 2026, cloud run) - Task 1: the Row tile QA hook now runs R1's exact Row tile handler
- CI first: Verify 310 on bbe5c98 (owner backlog 22:43, contains 717a) GREEN; 0d7b630 / 886835d cancelled by the newer push.
- Owner 22:43 Task 1: "verify it is the exact handler". It was not quite: the R1 Row tile and the hook `voltcap_test_dock`
  each had their own copy of the change (Tile home reset + new place). Now both call one step, rowTilePress(a, to)
  (ui/QuickSettings.kt), and rowTileNext(a) gives the tile's cycle (Top -> Middle -> Bottom -> Top). The tile saves the result
  (unchanged behaviour), the hook previews it. `--es voltcap_test_dock NEXT` = one press of the tile (its own cycle).
- row714.sh: three NEXT presses added (Middle -> Bottom -> Top -> Middle), each graded on the place it lands on as well as the
  buttons' spots (row714.py: optional 4th expect field; older logs still grade).
- Tests: RowTileExactHandler718aTest 3/3 (new: the tile and the hook both call rowTilePress, no private copy, NEXT follows the
  cycle), RowTileQaLine717aTest 3/3, TileRowPlaceSpots714aTest 4/4, Batch521Test 4/4 PASS (cloud, compiled; two source-shape
  assertions moved to the shared step, same check); QA selftest 223/223 incl. TestRow714NextPress718a 2/2; static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/QuickSettings.kt, ui/LauncherScreen.kt, ui/TestHooks.kt,
  app/src/test/java/com/shelf/launcher/ui/RowTileExactHandler718aTest.kt (new), RowTileQaLine717aTest.kt, TileRowPlaceSpots714aTest.kt,
  Batch521Test.kt, tools/qa/device/row714.sh, tools/qa/tools/row714.py, tools/qa/selftest/test_qa.py.
- Hardware NOT TESTED: HW-24 714a (row714.sh x1.0 + x1.3 on the KONKR, now incl. the three tile presses).

# Update 717a (23 Nov 2026, cloud run) - Task 1: the Tile home Row-place check (714a) can run on a handheld without R1
- CI first: Verify 310 on 7bd1dea (716b) GREEN; the later docs-only pushes (HW notes, locks) were cancelled by newer pushes.
- Answers the live session's 22:15 note (714a NOT TESTED: R1 opens on its Quick row of system tiles, so no script may open it).
  The Row tile's own handler already had a QA hook (Batch 521, `--es voltcap_test_dock`, preview only); 717a makes it gradable:
  one QA log line per change, `rowtile TILES MIDDLE->TOP spot=ROW shortcuts=none kept=MIDDLE:0.3000,0.2000`
  (rowTileQaLine in ui/QuickSettings.kt, logged in LauncherScreen's testDock effect; QA builds with the hooks file only -
  normal use unchanged).
- New tools/qa/device/row714.sh (LEVEL 1, QA app only, no key / tap except B on a first-start picker while the QA app is in
  front, snapshot saved / restored, the owner's Voltcap process checked unchanged) and tools/qa/tools/row714.py (PASS / FAIL /
  INFRA; an old build without the line = INFRA, never PASS). HW-24 714a now names the exact run.
- Tests: RowTileQaLine717aTest 3/3, TileRowPlaceSpots714aTest 4/4, Batch521Test 4/4 PASS (cloud, compiled); QA selftest 221/221
  incl. TestRow714Grader717a 5/5; static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/QuickSettings.kt, ui/LauncherScreen.kt,
  app/src/test/java/com/shelf/launcher/ui/RowTileQaLine717aTest.kt (new), tools/qa/device/row714.sh (new),
  tools/qa/tools/row714.py (new), tools/qa/selftest/test_qa.py.
- Hardware NOT TESTED: HW-24 714a (row714.sh x1.0 + x1.3 on the KONKR).

# Update 716b (23 Nov 2026, cloud run) - CI fix: 716a's layout test stepped frames without the apply guard
- CI first: Verify 310 on 5d96b3d (716a) RED on both runners, same single failure (not infra): RoboFramesApply529Test - the
  716a test RowColumnUnderBar716aTest stepped Robolectric frames without Snapshot.sendApplyNotifications() (the 529 rule that
  keeps manual frames from reading stale state). App code unaffected; 2786 tests ran, 1 failed.
- Fix: the frame loop in RowColumnUnderBar716aTest sends apply notifications before each frame (same pattern as the other
  Robolectric tests). RowColumnUnderBar716aTest 4/4 + RoboFramesApply529Test 1/1 PASS (cloud, Maven mirror). Static checks PASS.
- Files to copy: app/src/test/java/com/shelf/launcher/ui/RowColumnUnderBar716aTest.kt.
- Hardware: none needed (test-only).

# Update 716a (23 Nov 2026, cloud run) - Task 1 Row-position: the Voltcap row never starts under the status bar
- CI first: Verify 310 on 2e865a2 (715a) GREEN.
- Audit finding (Voltcap row, status bar x Row place): Row Middle centred the row's column (game header, info / news, category
  bar, games) on the whole screen and Row Bottom stood it on the bottom edge, ignoring the status bar along the top. A column
  taller than the room the bar leaves (header + info + chips at x1.3 text, the music player in the bar) started under the clock /
  battery / player. New ui/RowColumnFit.kt keepUnderBar (applied between the Row-place alignment and rowTopPx): when the column
  fits, it stays exactly where it was (shift 0); otherwise its top stays below the bar (+4 dp), Middle also clears the legend
  band where both fit, and only a column taller than the whole free room spills at the bottom (top readable). Row Top unchanged
  (the bar is at the bottom there). Tile home and the other layouts unchanged.
- Test: RowColumnUnderBar716aTest 4/4 PASS (Robolectric layout: the old centring put a 380 dp column at 10 dp under a 40 dp
  bar, keepUnderBar at 40 dp; pure placement cases; source wiring); HeaderReachDirection715aTest 3/3 PASS. App + tests compiled
  in the cloud (Maven mirror). Static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/RowColumnFit.kt (new), ui/LauncherScreen.kt,
  app/src/test/java/com/shelf/launcher/ui/RowColumnUnderBar716aTest.kt.
- Hardware NOT TESTED: HW-24 716a (KONKR x1.3).

# Update 715a (23 Nov 2026, cloud run) - Task 1 Row-position: the D-pad reaches an added Play part where it is drawn
- CI first: Verify 310 on 37b32a1 (714a) GREEN; e23c26c (owner 18:23 backlog, docs) running.
- Audit finding (Voltcap row, Play controls x Row place): with the game header off, an added "Play / Continue" (or "Play &
  buttons") part is the only thing that publishes Play to the D-pad, but ▲ / ▼ were chosen from the row's place (Row Top -> ▼)
  or from a stored spot of the switched-off header - ▼ went to a Play drawn above the games (it sits upper right by default).
  Now HomeReach.headerAbove decides: header off + added Play part -> where that part is drawn (MovableWidget records its drawn
  fractions in PartRects.frac, a plain map read on key presses only); everything else as before. Other layouts unchanged.
- Test: HeaderReachDirection715aTest 3/3 PASS (fails on 714a: no headerAbove / frac); TileRowPlaceSpots714aTest 4/4 PASS.
  App + tests compiled in the cloud (Maven mirror). Static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/HomeReach.kt, ui/HomeEdit.kt, ui/LauncherScreen.kt,
  app/src/test/java/com/shelf/launcher/ui/HeaderReachDirection715aTest.kt.
- Hardware NOT TESTED: HW-24 715a (KONKR, with 714a).

# Update 714a (23 Nov 2026, cloud run) - Task 1 Row-position: Tile home keeps the round buttons' hand-placed spot per Row place
- CI first: Verify 310 on 8598c1c (713a code) GREEN; 3113e24 (P2-23c docs) running. P2 finish handed over by the live session
  (P2-23c) -> owner Task 1 (Row-position collisions) starts.
- Audit finding: changing Tile home's Row place (R1 Row tile, Settings "Where the tiles sit", the QA dock hook) DELETED the round
  buttons' spot saved "by the tiles" in Edit Home (Batch 521) - a silent erase of a saved customization (owner: never). Now the
  spot is kept aside for the place it was made at (widget_positions key "shortcuts@<PLACE>") and comes back when the tiles return
  there; at another place the buttons sit at their normal spot, so the Batch 521 collision fix stays. Other widgets untouched;
  Reset Layout clears everything as before. The row's old up / down move (no effect since Sprint 527) is still dropped.
- Test: TileRowPlaceSpots714aTest 4/4 PASS (fails on 713a: the spot was reset); Batch521Test 4/4 PASS (source strings updated).
  App + tests compiled in the cloud (Maven mirror). Static checks PASS.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/QuickSettings.kt, ui/SettingsDialog.kt, ui/LauncherScreen.kt,
  app/src/test/java/com/shelf/launcher/ui/TileRowPlaceSpots714aTest.kt, ui/Batch521Test.kt.
- Hardware NOT TESTED: HW-24 714a (KONKR).

# Update 713a (23 Nov 2026, cloud run) - rule 11: shared dialog chrome shows field values, menu titles and chip labels whole
- CI first: Verify 310 on 2f17a84 (712a) GREEN; the 711a rerun (run 45195727121, attempt 2) GREEN too - the NDK failure was infra.
- P2 finish still in the live session on claude/v0674-native-pages (pushes to 15:23 UTC) - left alone; Tasks 1-4 wait for P2.
- DialogChrome.kt (shared UI): 3 TRUNCATE places -> 0. ShelfTextField's shown value (1 line), the ShelfMenuDialog sheet title
  (2 lines) and every Chip label (1 line) go through FullText (shrink readably, then slide; reserve = false so sizes stay).
  Chips size to their label as before; they only slide where their row leaves too little room.
- Test: DialogChromeFullText713aTest 2/2 PASS in the cloud (fails on 712a: 3 Ellipsis); compiled with the Maven mirror on
  (Maven Central 429 without it). Static checks PASS, TRUNCATE 69 -> 66.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/DialogChrome.kt, app/src/test/java/com/shelf/launcher/ui/DialogChromeFullText713aTest.kt.
- Hardware NOT TESTED: HW-24 713a (KONKR, with 712a).

# Update 712a (23 Nov 2026, cloud run) - rule 11: RetroAchievements dialog shows its names whole
- CI first: Verify 310 on 38cd4fb (711a) FAILED on one runner only - infra: the ubuntu-24.04 runner's NDK 28 download was a bad
  zip ("Error on ZipFile unknown archive") before any build; the ubuntu-latest runner passed the full suite. Failed jobs rerun
  requested (run 45195727121).
- P2 finish still in the live session on claude/v0674-native-pages (pushes to 14:24 UTC) - left alone; Tasks 1-4 wait for P2.
- RetroAchievementsDialog.kt: 3 TRUNCATE places -> 0. Recent achievement's name + its game (2 lines each) and a saved account's
  name go through FullText (wrap, shrink readably, then slide; reserve = false).
- Test: RaDialogFullText712aTest (fails on 711a: 3 Ellipsis). App + tests compiled in the cloud; the Gradle test run here was blocked
  by Maven Central 429 (twice) - its assertions checked by an equivalent script (new code pass, 711a code fails); CI runs it. Static checks PASS, TRUNCATE 72 -> 69.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/RetroAchievementsDialog.kt, app/src/test/java/com/shelf/launcher/ui/RaDialogFullText712aTest.kt.
- Hardware NOT TESTED: HW-24 712a (KONKR, with 710a / 711a).

# Update 711a (23 Nov 2026, cloud run) - rule 11: Game Journey timeline shows its text whole
- CI first: Verify 310 on 838af2e (710a) GREEN.
- P2 finish still in the live session on claude/v0674-native-pages (pushes 13:23-13:57 UTC) - left alone; Tasks 1-4 wait for P2.
- GameJourneyUi.kt (GameJourneyTimeline: game popup journey + Hero carousel journey): 3 TRUNCATE places -> 0. Step title
  (2 lines), date (1 line) and detail (3 lines, was 2) go through FullText (wrap, shrink readably, then slide; reserve = false).
- Test: GameJourneyFullText711aTest 2/2 PASS in the cloud (fails on 710a: 3 Ellipsis); compiled with the mirror on.
  Static checks PASS, TRUNCATE 75 -> 72.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/GameJourneyUi.kt, app/src/test/java/com/shelf/launcher/ui/GameJourneyFullText711aTest.kt.
- Hardware NOT TESTED: HW-24 711a (KONKR, with 710a).

# Update 710a (23 Nov 2026, cloud run) - rule 11: game window performance rows show their text whole
- CI first: Verify 310 on 8f1ac4f (owner backlog 23 Nov 13:32) GREEN.
- P2 finish items (owner 13:32) left to the live session on claude/v0674-native-pages (pushes running there); Tasks 1-4 wait for P2.
- GameWindow.kt: 3 TRUNCATE places -> 0. Performance page rows: name (1 line) and value (2 lines) go through FullText (wrap,
  shrink readably, then slide; reserve = false). Main page story: kept as a short preview by design, marked qa-ok: the Details
  page (its button / a tap on the window) shows the whole story (WindowDetails, no line limit) - guarded by the test.
- Test: GameWindowFullText710aTest 3/3 PASS in the cloud (fails on 709a: 3 unmarked Ellipsis); compiled with the mirror on.
  Static checks PASS, TRUNCATE 78 -> 75.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/GameWindow.kt, app/src/test/java/com/shelf/launcher/ui/GameWindowFullText710aTest.kt.
- Hardware NOT TESTED: HW-24 710a (KONKR, with 709a).

# Update 709a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the R1 quick panel shows its text whole
- CI first: Verify 310 on d0e153e (708a) GREEN.
- P2 left alone (owner review of the before/after package pending).
- QuickSettings.kt (R1 quick panel): 3 TRUNCATE places -> 0. The undo strip's "Changed: <setting>" (1 line), the picked tile's
  name in the tile editor (2 lines) and a tile caption with spaces (2 lines in its fixed caption box) go through FullText
  (wrap, shrink readably, then slide; reserve = false). One-word and line-break captions keep their existing clip-and-shrink path.
- Test: QuickSettingsFullText709aTest 2/2 PASS in the cloud (fails on 708a: 3 Ellipsis); compiled with the mirror on.
  Static checks PASS, TRUNCATE 81 -> 78.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/QuickSettings.kt, app/src/test/java/com/shelf/launcher/ui/QuickSettingsFullText709aTest.kt.
- Hardware NOT TESTED: HW-24 709a (KONKR, with 707a / 703a).

# Update 708a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the second screen's folder games page shows game names whole
- CI first: Verify 310 on 673a1e0 (707a) GREEN.
- P2 left alone (owner review of the before/after package pending).
- SecondGamesPage.kt (second screen, a console folder's games): 3 TRUNCATE places -> 0. The List row name (2 lines), the
  missing-cover placeholder name (4 lines, centred, reserve = false) and the name under a tile (1 line, reserved so grid rows
  stay even) go through FullText (wrap, shrink readably, then slide). Unused TextOverflow import removed.
- Test: SecondGamesPageFullText708aTest 2/2 PASS in the cloud (fails on 707a: 3 Ellipsis); :app:compileDebugUnitTestKotlin
  BUILD SUCCESSFUL (mirror on). Static checks PASS, TRUNCATE 84 -> 81.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/SecondGamesPage.kt, app/src/test/java/com/shelf/launcher/ui/SecondGamesPageFullText708aTest.kt.
- Hardware NOT TESTED: HW-26 708a (Thor lower screen, with 690a).

# Update 707a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the home editor's toolbar shows its title and scope line whole
- CI first: Verify 310 on c917a78 (P2-23b, includes 706a's Maven mirror) GREEN - the mirror fix is confirmed.
- P2 left alone (owner review of the before/after package pending).
- HomeEditLegend.kt (home edit mode toolbar): 2 TRUNCATE places -> 0. "Edit Home · <widget>" (+ " (hidden)") and the
  widget's scope line go through FullText (shrink, then slide), reserve = false so the toolbar keeps its size. Unused
  TextOverflow import removed.
- Test: HomeEditLegendFullText707aTest 2/2 (fails on 706a: 2 Ellipsis) + HomeEditFullText703aTest 2/2 PASS in the cloud;
  :app:compileDebugUnitTestKotlin BUILD SUCCESSFUL (mirror on). Static checks PASS, TRUNCATE 86 -> 84.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/HomeEditLegend.kt, app/src/test/java/com/shelf/launcher/ui/HomeEditLegendFullText707aTest.kt.
- Hardware NOT TESTED: HW-24 707a (KONKR, ~1 min, with 703a's home edit check).

# Update 706a (23 Nov 2026, cloud run, CI fix) - CI and cloud runs fetch Maven Central artifacts from Google's mirror
- CI first: Verify 310 on 503d679 (705a) RED on both runners - Maven Central answered 429 to all three attempts (60 s / 120 s
  retries) for Robolectric's nativeruntime-dist-compat jar. App + tests COMPILED on both (compileDebugUnitTestKotlin ran); no
  test ran. Not a code failure. Maven Central refused this cloud container too (429 on the same .pom); Google's Maven Central
  mirror served it (200).
- Fix (CI / cloud only, off on the owner's PC): env VOLTCAP_MAVEN_MIRROR. settings.gradle.kts asks that mirror before
  mavenCentral() (plugins and dependencies; a 404 there still falls back to Maven Central); app/build.gradle.kts passes it to
  Robolectric's own android-all fetch (robolectric.dependency.repo.url). verify-update-310.yml sets it to
  https://maven-central.storage-download.googleapis.com/maven2/. Unset = the old repositories exactly.
- Evidence (cloud, mirror on): :app:compileDebugUnitTestKotlin BUILD SUCCESSFUL; CrossTrophiesFullText705aTest 2/2 (705a's
  test, its first run anywhere) + AchProgressCount681yTest 5/5 (Robolectric) PASS. Static checks PASS (TRUNCATE 86).
- Files to copy: settings.gradle.kts, app/build.gradle.kts, .github/workflows/verify-update-310.yml (project_copy paths).
- Hardware: none needed.

# Update 705a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the cross-bar trophy list shows achievement text whole
- CI first: Verify 310 on f54a2f9 (704a) GREEN on both runners.
- CrossTrophies.kt: 4 TRUNCATE places -> 0. Each row's achievement title (slides when long; no auto-fit, its size grows with
  focus), the focused row's description (2 lines) and meta line, and the comments panel title go through FullText,
  reserve = false so rows keep their spacing. Unused TextOverflow import removed.
- Test: CrossTrophiesFullText705aTest (fails on 704a: 4 Ellipsis). Static checks PASS, TRUNCATE 90 -> 86.
  Cloud :app:compileDebugUnitTestKotlin BLOCKED twice by Maven Central 429 - CI is the first compile.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/CrossTrophies.kt, app/src/test/java/com/shelf/launcher/ui/CrossTrophiesFullText705aTest.kt.
- Hardware NOT TESTED: HW-24 705a (KONKR, ~2 min).

# Update 704a (23 Nov 2026, cloud run, CI fix) - Verify 310 also retries when Robolectric itself is refused by Maven Central
- CI first: Verify 310 on 0288490 (703a): ubuntu-24.04 GREEN (whole suite, incl. HomeEditFullText703aTest); ubuntu-latest RED
  with 1134 failing tests - every one "Failed to fetch maven artifact org.robolectric:android-all-instrumented ... Server
  returned HTTP response code: 429". Robolectric downloads that jar itself when a test class starts, so the 429 shows up as
  failing tests ("There were failing tests"), which 702a still ruled a code failure - no retry.
- tools/ci/retry_infra.py: counts every failed test while the output streams (TestFailures; the 4000-line tail is far shorter
  than 1134 stack traces). Failing tests are infra only when EVERY printed failure is a 429 / 5xx fetch AND their number equals
  the "N tests completed, M failed" totals; one real failure, a hidden failure, a 404, a compile error -> code, no retry.
  The real 0288490 log classifies as infra.
- Selftest TestCiRetryInfra681q +3 (2 fail / error on the old script); test_qa 216/216. Static checks PASS. No app code.
- Files to copy: tools/ci/retry_infra.py, tools/qa/selftest/test_qa.py.
- Hardware: none needed.

# Update 703a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the home editor shows widget names and status lines whole
- CI first: Verify 310 on 628d827 (702a) GREEN.
- HomeEditSession.kt (home edit mode): 4 TRUNCATE places -> 0. The inspector's widget name and scope line, and the widget
  list's names and Hidden / Off the screen / scope lines go through FullText (shrink to a readable size, then slide),
  reserve = false so the panel keeps its spacing. Unused TextOverflow import removed.
- Test: HomeEditFullText703aTest (fails on 702a: 4 Ellipsis). Static checks PASS, TRUNCATE 94 -> 90.
  Cloud :app:compileDebugUnitTestKotlin PASSED; the test run was blocked by Maven Central 429 - CI runs it.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/HomeEditSession.kt, app/src/test/java/com/shelf/launcher/ui/HomeEditFullText703aTest.kt.
- Hardware NOT TESTED: HW-24 703a (KONKR, ~2 min).

# Update 702a (23 Nov 2026, cloud run, CI fix) - Verify 310 now retries when Maven Central refuses a test dependency
- CI first: Verify 310 on 9073da2 (701a): ubuntu-latest GREEN (whole suite, incl. RaSocialFullText701aTest); ubuntu-24.04 RED
  from Maven Central 429 only (Robolectric nativeruntime-dist-compat jar). Fourth Verify run in a row lost a runner this way.
- Cause found: tools/ci/retry_infra.py (681q) never retried these runs. When the 429 hits while :app:testDebugUnitTest
  resolves its classpath, Gradle prints "> Task :app:testDebugUnitTest FAILED" - and that line was a "code failure" sign, so
  the 429 was ruled code and the run stayed red after one attempt (the log shows no "Retrying" line). No test had run.
- Fix: a failed compile / test / lint task now counts as infra only when EVERY Gradle "What went wrong" block is a dependency
  download refused with 429 / 5xx. Failing tests, Kotlin / javac errors, the watchdog stop, a 404, a crashed test JVM or a
  failed task without any Gradle explanation all stay code - a real failure is still never retried into green.
- Checked: the real 9073da2 ubuntu-24.04 step output - old classifier "code", new "infra". Selftest TestCiRetryInfra681q
  +2 tests (the 23 Nov log shape, plain and with GitHub timestamps; five "never hide a real failure" cases); the new infra
  test FAILS on the old script. test_qa.py 213/213 OK. Static checks PASS (TRUNCATE 94, unchanged). No app code changed.
- Files: tools/ci/retry_infra.py, tools/qa/selftest/test_qa.py (CI tooling only - nothing to copy into app/).
- Hardware: none needed.

# Update 701a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the RetroAchievements social cards show their text whole
- CI first: Verify 310 on 0b13a64 (700a): RED on both runners from Maven Central 429 only (Robolectric nativeruntime jar download);
  :app:compileDebugKotlin and :app:compileDebugUnitTestKotlin PASSED in CI, so 700a's GuideScreen change compiles. No code failure.
- RaSocialUi.kt (Settings > Profile RetroAchievements cards): 4 TRUNCATE places -> 0. A friend's last-award line, and the
  Achievement of the Week's title, description and game · console line go through FullText (shrink to a readable size, then
  slide), reserve = false so the cards keep their spacing. Unused TextOverflow import removed.
- Test: RaSocialFullText701aTest (fails on 700a: 4 Ellipsis). Static checks PASS, TRUNCATE 98 -> 94.
  NOT compiled in the cloud: :app:compileDebugUnitTestKotlin failed twice on Maven Central 429 - CI is the first compile.
  Python mirror of the test's regexes: 1/1/1/1 on the new source.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/RaSocialUi.kt, app/src/test/java/com/shelf/launcher/ui/RaSocialFullText701aTest.kt.
- Hardware NOT TESTED: HW-24 701a (KONKR, ~2 min).

# Update 700a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the game guide screen shows its text whole
- CI first: Verify 310 on a08de4f (699a): RED on both runners from Maven Central 429 only (1134/1134 failures are Robolectric artifact downloads; no code failure); rerun on the lock commit 3d003e4 running.
- GuideScreen.kt (game guides): 5 TRUNCATE places -> 0. The guide's title and its attribution / source line (header), the
  section titles in the contents list, and a guide's title and subtitle in the guide picker (2 lines each) go through FullText
  (shrink to a readable size, then slide), reserve = false so rows keep their spacing. Unused TextOverflow import removed.
- Test: GuideScreenFullText700aTest (fails on 699a: 5 Ellipsis). Static checks PASS, TRUNCATE 103 -> 98.
  NOT compiled in the cloud: :app:compileDebugUnitTestKotlin failed twice on Maven Central 429 (dependency download) - CI is the
  first compile. Python mirror of the test's regexes: 1/1/1/1/1 on the new source, 0/0/0/0/0 on 699a (fails as intended).
- Files to copy: app/src/main/java/com/shelf/launcher/ui/GuideScreen.kt, app/src/test/java/com/shelf/launcher/ui/GuideScreenFullText700aTest.kt.
- Hardware NOT TESTED: HW-24 700a (KONKR, ~2 min).

# Update 699a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the achievement hub screens show their text whole
- CI first: Verify 310 on ab8dd64 (698a): GREEN.
- HubScreens.kt (achievement hub): 5 TRUNCATE places -> 0. Progress rows (game title, 2 lines; progress line and its note such
  as "Mastered", 1 line each) and the recent-unlocks timeline (achievement title and its game · console line, 2 lines each) go
  through FullText (shrink to a readable size, then slide), reserve = false so the rows keep their spacing. Unused
  TextOverflow import removed.
- Test: HubScreensFullText699aTest (fails on 698a: 5 Ellipsis). Static checks PASS, TRUNCATE 108 -> 103.
  Cloud compile PASSED (:app:compileDebugUnitTestKotlin); test run blocked by Maven Central 429 - CI runs it (Python mirror of
  its regexes 1/1/1/1/1, and of the Ellipsis check on the 698a source: fails as intended).
- Files to copy: app/src/main/java/com/shelf/launcher/ui/HubScreens.kt, app/src/test/java/com/shelf/launcher/ui/HubScreensFullText699aTest.kt.
- Hardware NOT TESTED: HW-24 699a (KONKR, ~2 min).

# Update 698a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the music player pages show their text whole
- CI first: Verify 310 on f1050e8 (697a): ubuntu-latest GREEN (697a compiles, full suite incl. QuickMenuFullText697aTest
  passes), ubuntu-24.04 infra only (Maven Central 429 on a Robolectric jar).
- PlayerPages.kt (music player pages): 5 TRUNCATE places -> 0. Spotify connect hint (2 lines), playlist names in the strip (2)
  and the grid (2, centred) and the current / next synced lyric line (1 each) go through FullText (shrink to a readable size,
  then slide), reserve = false so the rows keep their spacing. Player designs unchanged. Unused TextOverflow import removed.
- Test: PlayerPagesFullText698aTest (fails on 697a: 5 Ellipsis). Static checks PASS, TRUNCATE 113 -> 108.
  Cloud compile PASSED (:app:compileDebugUnitTestKotlin, after one Maven 429 retry); test run blocked by Maven Central 429 -
  CI runs it (Python mirror of its regexes 1/2/1/1).
- Files to copy: app/src/main/java/com/shelf/launcher/ui/PlayerPages.kt, app/src/test/java/com/shelf/launcher/ui/PlayerPagesFullText698aTest.kt.
- Hardware NOT TESTED: HW-24 698a (KONKR, ~2 min).

# Update 697a (23 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the in-game quick menu shows its text whole
- CI first: Verify 310 on 47ebe9b (696a) and ff677c5: ubuntu-latest GREEN (696a compiles, full suite passes), ubuntu-24.04
  infra only (Maven Central 429 on Robolectric jars).
- QuickMenuActivity.kt (quick menu over a running game): 5 TRUNCATE places -> 0. Achievements tab - game title (2 lines),
  missable lines (2), each achievement's title (1) and description (2) - and the Bluetooth tab's paired device names (1) go
  through FullText (shrink to a readable size, then slide), reserve = false so the rows keep their spacing. Unused TextOverflow
  import removed.
- Test: QuickMenuFullText697aTest (fails on 696a: 5 Ellipsis). Static checks PASS, TRUNCATE 118 -> 113.
  Cloud compile PASSED (:app:compileDebugUnitTestKotlin); test run blocked by Maven Central 429 - CI runs it (Python mirror of its
  regexes 5/5).
- Files to copy: app/src/main/java/com/shelf/launcher/ui/QuickMenuActivity.kt, app/src/test/java/com/shelf/launcher/ui/QuickMenuFullText697aTest.kt.
- Hardware NOT TESTED: HW-24 697a (KONKR, ~2 min).

# Update 696a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the home widget board shows app names whole
- CI first: Verify 310 on 492265c (695a): ubuntu-latest GREEN (695a compiles, full suite incl. TwinDeskFullText695aTest passes),
  ubuntu-24.04 infra only (Robolectric nativeruntime jar transform, no test ran).
- WidgetBoard.kt (home widget board, sound widget): 2 TRUNCATE places -> 0. The per-app rows and the single-app volume row show
  the app's name through FullText (shrink to a readable size, then slide), one line, reserve = false so the volume bars under them
  stay put. "Looking for apps playing sound…" is original text (kept). Unused TextOverflow import removed.
- Test: WidgetBoardFullText696aTest (fails on 695a: 2 Ellipsis). Static checks PASS, TRUNCATE 120 -> 118.
  Cloud compile blocked by Maven Central 429 (compose compiler plugin) - CI is the first compile.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/WidgetBoard.kt, app/src/test/java/com/shelf/launcher/ui/WidgetBoardFullText696aTest.kt.
- Hardware NOT TESTED: HW-24 696a (KONKR, ~2 min).

# Update 695a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the Twin desk layout shows every text whole
- CI first: Verify 310 on 6e8e88b (694a): ubuntu-latest GREEN (694a compiles, RowInfoPanelFullText694aTest passes), ubuntu-24.04
  infra only (Maven Central 429 on the Robolectric jar) - re-run requested.
- TwinDesk.kt (Twin desk home layout): 4 TRUNCATE places -> 0. Calendar month title, the focused game's console · playtime line,
  a list row's console name and the bottom bar's category / zone name go through FullText (shrink to a readable size, then
  slide), one line each, reserve = false so the desk keeps its layout; the bar label keeps its centred weight(1f) slot and
  swaps in the same frame on a category change (rule 14). Unused TextOverflow import removed.
- Test: TwinDeskFullText695aTest (fails on 694a: 4 Ellipsis, 0 FullText). Static checks PASS, TRUNCATE 124 -> 120.
  Cloud compile blocked by Maven Central 429 (compose compiler plugin) - Python mirror of its regexes 1/1/1/1; CI is the first compile.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/TwinDesk.kt, app/src/test/java/com/shelf/launcher/ui/TwinDeskFullText695aTest.kt.
- Hardware NOT TESTED: HW-24 695a (KONKR, ~2 min).

# Update 694a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the home row's info panel shows every text whole
- CI first: Verify 310 on 24d51ab (693a): GREEN on both runners (ubuntu-latest + ubuntu-24.04; MixerFullText693aTest passes).
- RowInfoPanel.kt (info panel beside the home row: game facts + news card): 5 TRUNCATE places -> 0. Facts line (year, genres,
  developer, console; 2 lines), score / time-to-beat / trophy chips, summary (2 lines), news source line and news headline
  (2 lines) go through FullText (shrink to a readable size, then slide), same line counts, reserve = false so the panel keeps
  its layout. Unused TextOverflow import removed.
- Test: RowInfoPanelFullText694aTest (fails on 693a: 5 Ellipsis, 0 FullText). Static checks PASS, TRUNCATE 129 -> 124.
  Cloud compile blocked by Maven Central 429 (plugin resolution) - Python mirror of its regexes 1/1/1/1; CI is the first compile.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/RowInfoPanel.kt, app/src/test/java/com/shelf/launcher/ui/RowInfoPanelFullText694aTest.kt.
- Hardware NOT TESTED: HW-24 694a (KONKR, ~2 min).

# Update 693a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the volume mixer shows every text whole
- CI first: Verify 310 on 74035e5 (692b): ubuntu-latest GREEN (full suite, 692b's matcher fix holds), ubuntu-24.04 infra only
  (Robolectric nativeruntime jar transform failed; no test ran there).
- MixerActivity.kt (volume mixer): 7 TRUNCATE places -> 0. Title, status line (2 lines), stream labels, app names, app notes
  ("Playing ..."), volume values and the app picker's names go through FullText (shrink to a readable size, then slide), same
  line counts, reserve = false so the rows keep their layout. Unused TextOverflow import removed.
- Test: MixerFullText693aTest (fails on 692b: 7 Ellipsis, 0 FullText). Static checks PASS, TRUNCATE 136 -> 129.
  Cloud: :app:compileDebugUnitTestKotlin PASSED (first cloud compile in several runs); running the test blocked by Maven Central
  429 (test runtime classpath) - Python mirror of its regexes 0/7/7, 1, 2; CI runs it.
- Files to copy: app/src/main/java/com/shelf/launcher/ui/MixerActivity.kt, app/src/test/java/com/shelf/launcher/ui/MixerFullText693aTest.kt.
- Hardware NOT TESTED: HW-24 693a (KONKR, ~2 min).

# Update 692b (22 Nov 2026, cloud run) - CI fix: GameCardFullText692aTest matcher
- CI first: Verify 310 on 956b1d8 RED on both runners - 2 of 2736 tests failed, both in 692a's own GameCardFullText692aTest
  (blankCardNameKeepsItsLineCount, recentUnlockSlidesInsideItsRow): their `[^)]*` regex stopped at the `)` of
  `Color.White.copy(alpha = ...)` / `if (veryTight)`. GameCard.kt is correct (no app change).
- Fix: the matcher is bounded to one FullText call (`(?:(?!FullText\()[\s\S])*?`), same assertions. Python mirror of the
  regexes on GameCard.kt: 1 / 1 / 1. Static checks PASS. Cloud Gradle run blocked (Maven Central 429) - CI is the check.
- Files to copy: app/src/test/java/com/shelf/launcher/ui/GameCardFullText692aTest.kt (test only).

# Update 692a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the shared game card shows every text whole
- CI first: Verify 310 on 673012d (691a): ubuntu-latest GREEN (full suite - first compile of 691a passes), ubuntu-24.04 Maven
  Central 429 infra only (Robolectric jar download; no test ran there) - failed jobs re-run requested.
- GameCard.kt (the game card of the classic row and every layout that draws it): 7 TRUNCATE places -> 0. The NEW unlock pill, the
  trophy count, the blank (no-art) card's name (3 lines), the wide capsule's title (1 / 2 lines), console line and 'Played ...'
  line, and the 'Recent unlock' achievement title now go through FullText (same line counts; shrink to a readable size, then
  slide; reserve = false so the cards keep their size). The recent-unlock title is bounded (weight(1f, fill = false)) so it slides
  beside its trophy icon.
- Static TRUNCATE 143 -> 136. Test: GameCardFullText692aTest (fails on the 691a sources). Static checks PASS.
  NOT compiled in the cloud (Gradle plugin resolution blocked) - CI is the first compile. Handheld NOT TESTED -> HW-24 692a (KONKR).
- Files to copy: src_copy/ui/GameCard.kt (app/src/main/java/com/shelf/launcher/ui/GameCard.kt); test
  app/src/test/java/com/shelf/launcher/ui/GameCardFullText692aTest.kt.

# Update 691a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the Twin icons home shows every text whole
- CI first: Verify 310 on c166ca7 (690a): ubuntu-latest GREEN (full suite - first compile of 690a passes), ubuntu-24.04 Maven
  Central 429 infra only (no real test failure; failed jobs re-run requested).
- TwinIcons.kt (home layout Twin icons): 7 TRUNCATE places -> 0. The focused game's name and console / playtime line, the category
  card's name and hint, the small labels under the category icons and the Open bar's category / game name now go through FullText
  (one line as before: shrink to a readable size, then slide; reserve = false so the tray keeps its layout). The 'Open · <category>'
  text is now bounded (weight(1f, fill = false)) so it slides inside the bar. Unused TextOverflow import dropped.
- Static TRUNCATE 150 -> 143. Test: TwinIconsFullText691aTest (fails on the 690a sources). Static checks PASS.
  NOT compiled in the cloud (Maven Central 429 twice) - CI is the first compile. Handheld NOT TESTED -> HW-24 691a (KONKR).
- Files to copy: src_copy/ui/TwinIcons.kt (app/src/main/java/com/shelf/launcher/ui/TwinIcons.kt); test
  app/src/test/java/com/shelf/launcher/ui/TwinIconsFullText691aTest.kt.

# Update 690a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the Volt second screen shows every text whole
- CI first: Verify 310 on 919d362 (689a) GREEN.
- SecondScreenVolt.kt (second screen style Volt - header, achievements board, game card): 8 TRUNCATE places -> 0. The clock beside
  the page tabs, the game name (2 lines) + console line, the filter labels, the list's achievement titles + descriptions (2 lines
  each), the picked achievement's title (3 lines) and the game card's console label now go through FullText (wrap to the old line
  count, shrink to a readable size, then slide; reserve = false so the panels keep their layout). Unused TextOverflow import dropped.
- Static TRUNCATE 158 -> 150. Test: SecondScreenVoltFullText690aTest (fails on the 689a sources). Static checks PASS.
  NOT compiled in the cloud (Maven Central 429 twice) - CI is the first compile. Handheld NOT TESTED -> HW-26 (Thor, not with the
  owner).
- Files to copy: src_copy/ui/SecondScreenVolt.kt (app/src/main/java/com/shelf/launcher/ui/SecondScreenVolt.kt); test
  app/src/test/java/com/shelf/launcher/ui/SecondScreenVoltFullText690aTest.kt.

# Update 689a (22 Nov 2026, cloud run, v0.6.74 turn) - rule 11: the classic game details window shows every text whole
- CI first: Verify 310 on ce88244 (688b) - ubuntu-latest GREEN (full suite, the TV room x1.3 guard passes with 688b's narrow
  achievements form); ubuntu-24.04 red = infra (Maven Central 429 on the Robolectric android-all jar, every Robolectric class) -
  failed job re-run requested.
- GameDetailsOverlay.kt (game popup style Classic, the full-screen details window): 13 TRUNCATE places -> 1 marked. Banner title,
  info line, 'Last session', stat labels + values, page tabs, milestone line, trophy strip count + 'to go', inline achievement
  titles + descriptions now go through FullText (wrap to the old line count, shrink to a readable size, then slide; reserve =
  false so the window's layout does not move). RetroAchievements comments wrap whole (the page scrolls) instead of 4 lines + "…".
- Bug found on the way: the summary was cut to 4 lines with "…" even when no More chip was shown (the chip only appears above
  ~260 characters; a shorter summary ran past 4 lines on a narrow window / x1.3 with no way to read the rest). Now collapsed
  only where More can open it (qa-ok: TRUNCATE marked on that one line).
- Static TRUNCATE 171 -> 158. Test: GameDetailsFullText689aTest 3/3 (fails on the 688b sources) + Batch497Test + Tuner373Test
  (cloud compiled, Robolectric). Static checks PASS. Handheld NOT TESTED -> HW-24 689a.
- Files to copy: src_copy/ui/GameDetailsOverlay.kt (app/src/main/java/com/shelf/launcher/ui/GameDetailsOverlay.kt); test
  app/src/test/java/com/shelf/launcher/ui/GameDetailsFullText689aTest.kt.

# Update 688b (22 Nov 2026, cloud run) - TV room achievements page at x1.3: names and "Set order" stay whole
- The new TV guard (688a) ran in CI on b257ffe: ubuntu-latest 2726 tests, 1 failed - WindowWordsSurvey682Test[TV x1.3].otherPages,
  a REAL finding: on the set's screen (~190 dp wide at KONKR x1.3) the Achievements page gave "Set order" 20 px on the count's line
  and the achievement names 80 px beside a 36 dp badge and the points - 'Set order', 'Unbreakable' and 'The Colossus of the
  Forbidden Lands' broke inside words. (ubuntu-24.04 red = infra: Robolectric android-all-instrumented fetch failed.)
- Fix (GameWindow.kt WindowTrophies): below TROPHIES_NARROW_BELOW (240 dp, not on native pages) the order takes its own line under
  the count (progress stays as a thin line beside the count) and the points go under a 28 dp badge, so the name gets the row's
  width. Wider pages are unchanged.
- Test: the TV x1.3 otherPages case is the regression test (fails on the old code, CI b257ffe). NOT compiled in the cloud (Maven
  Central 429) - CI Verify 310 on this push is the check. Static checks PASS. Handheld NOT TESTED -> HW-24 688b.
- Files to copy: src_copy/ui/GameWindow.kt (app/src/main/java/com/shelf/launcher/ui/GameWindow.kt).

# Update 688a (22 Nov 2026, cloud run, v0.6.74 turn) - H16: the TV room window joins the window guards (53 of 53 layouts listed)
- CI first: Verify 310 GREEN on b44e5e0 (687a).
- WindowWordsSurvey682Test.NEXT_688 = TV room. Its game window opens on the set's own screen, which GameWindow reads from
  TvScreen.rect (set by the room itself); the test now places that rect where TvRoomArt.place puts the set on a full KONKR-size home
  (640 x 427 dp, no bleed) and clears it after each case. All four guards (first page words, parent clip, More, Details / Options /
  Achievements) run on it x1.0 + x1.3. New tvWindowOpensOnTheSet proves the TV path was reached: the name sits in the strip under
  the set's screen, across the set's width (TvControls, update 125) - not the ordinary window.
- NOT compiled in the cloud this run: Maven Central answered 429 twice (documented one retry); a mirror init script was refused by
  the session's permission check. CI Verify 310 on this push compiles and runs it - if a guard finds a real TV cut, fixing it is
  the next run's first item.
- Static checks PASS. Handheld NOT TESTED (test-only change).
- Files: app/src/test/java/com/shelf/launcher/ui/WindowWordsSurvey682Test.kt (test only; nothing to copy into the app sources).

# Update 687a (22 Nov 2026, cloud run, v0.6.74 turn) - H16: the last game windows under the window guards (52 of 53 layouts)
- CI first: Verify 310 on cbf0226 (686a) still running at start; the lock commit fcb4998's red was infra (ubuntu-24.04 runner
  could not transform robolectric nativeruntime-dist-compat - dependency resolution, no test ran), ubuntu-latest GREEN.
- WindowWordsSurvey682Test.NEXT_687: Terminal (run screen), Arcade (cabinet menu), Arctic (drawer), Artwork library (placard),
  Layout Studio (studio panel), plus the layouts that share an already-guarded scene (Grid, Console stack, Coverflow details,
  Twin desk) joined all four guards (first page words, parent clip, More, Details / Options / Achievements) at KONKR size x1.0 + x1.3.
- Result: all 9 clean - no window changed. 52 of 53 layouts are now under the guards; only the TV room is not (its window opens
  on the TV's own screen and needs the home's tvRect, not reachable from GameWindow alone).
- Checks (cloud compiled): 66 survey cases pass + 6 skipped (no More on Terminal / Arcade / Arctic), ParentClipProbe683Test 5/5;
  static checks PASS. Cloud infra: Robolectric's android-all jar 429 from Maven Central again - fetched from the Google Maven
  Central mirror into ~/.m2. Handheld NOT TESTED (test-only change, nothing new to check on hardware).
- Files: app/src/test/java/com/shelf/launcher/ui/WindowWordsSurvey682Test.kt (test only; nothing to copy into the app sources).

