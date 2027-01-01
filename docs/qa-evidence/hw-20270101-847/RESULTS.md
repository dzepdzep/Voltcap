# Check of qa-847-f453166 (HW-61 step 16, then what steps 13 to 15 left) - 1 Jan 2027, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 43d58fe3...abcbc3c7 = the one given, on the PC and on the device. Installed with `install -r` over qa-932.
Android 13, 1920x1080 and 1240x1080, text size 1.0. Made-up library and masteries, launches blocked. Battery 86 %, 27 degrees. On the device 14:13:26 to 14:21:14, 8 minutes. **0 crashes.**

| Point | Result |
|---|---|
| 16 Library panel, a logo that can't be loaded (D650) | **PASS**: the name on the first page, also 4 s later, and in Options |
| 16 a hole under a short name (D651) | **PASS** in seven windows |
| 16 File select's story (D652) | **PASS**, three files |
| 16 dashboard, Music with nothing playing (D653) | **PASS**: record, sign, line and key |
| 16 dashboard, Art without a picture (D654) | **PASS**: on the console's colour |
| 16 File select, Right after touches on the lower screen's edge | **PASS**, three rounds: it still moves |
| 14 File select and Memory card without a save: free slots | **PASS** |
| 15 the four backgrounds in a home that doesn't blur them (D645) | **PASS** |
| 13 ten games | PASS in Magazine, Cinema, Live tiles |
| dashboard, Achievements | **new: D655** |

- **D650:** Chrono Trigger in Library panel, as in qa-846. d650_library.jpg
- **D651:** Super Metroid in Voltcap row, Studio (CUSTOM), Live tiles, Case stacks, Resume, Circuit, Hero carousel: the line under the name follows at once. This game has no story, so some windows are empty further down. d651_windows.jpg
- **D652:** a yellow file and two blue ones: the story ends with "Synthetic text in the isolated QA app only." d652_story.jpg
- **D653, D654:** d653_d654_dashboard.jpg
- **Edge touches:** eleven on the right edge's middle, four along the right edge, six on the left edge; after each round Right four times: the lit file moves on each time, over the last page to the first as well. What was seen once in an earlier round did not come again. step16_edge.jpg
- **Free slots:** a disk and two empty slots beside each other, the words below them. Memory card says "No save for this game yet.", File select "The Save vault hasn't read the saves yet. Open it once to see them here." step14_slots.jpg
- **D645:** Leaf shade, Summer festival, Cover tunnel, Hex lattice behind Case stacks, sharp: the scene itself, no straight cut, no white slab. Two pictures 1 s apart each: leaves and lanterns move, Cover tunnel stands still without a song. d645_backgrounds.jpg
- **Ten games:** after 1, 5 and 10 presses the lower screen belongs to the lit game (Magazine, Live tiles) or to the music (Cinema). Hero carousel was in the run too, but there Right turns the pages of the game's card, not the games: NOT TESTED. Flashing was not filmed. step13_ten_games.jpg

## New: D655 (small)
Dashboard on the lower screen, Achievements: where an achievement's badge can't be loaded there is an empty place before the line, the same after 2 and after 8 s. 847 put a trophy there in `SecondScreenHome.kt` (BadgeOrSign), but with the Volt look the list is `VoltAchievementBoard` in `SecondScreenVolt.kt`, which still uses a plain AsyncImage (twice). The museum branch has BadgePicture at both places. d655_no_sign.jpg

## Left
13 with played games (this branch has no playfix hook), a game with several pictures, folder icon, guide pick in full, ten games in more layouts, D634 at rest in Pocket camera; 1 the largest text; 3 a song's keys by touch, Open manual with a manual; 6 popclip.sh; 7 battery comparison (20 minutes, only if the owner allows it); 9 a confirm dialog and more themes; 11 D619, D620, D621, D624, D625 with a played game. NOT TESTED, all of them.

## Put back
Every setting back to the state before, compared one by one. My edge touches had made a made-up game a favourite: taken away again, checked. `ach_place` stands at CORNER, as this build sets it and as it was before today's round. The theme entry VOLT comes from the qa-932 run (see there). The made-up library and my files removed, Android's settings unchanged, the real Voltcap 0.7.2 not touched. The QA app on the Thor is now qa-847.
