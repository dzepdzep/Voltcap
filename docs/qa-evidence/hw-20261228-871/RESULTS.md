# Flip 2 check of qa-871-2fe4e1b (HW-81, HW-80, open parts of HW-78, 75 and 73) - 28 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 16:07 to 16:46 (38 of 60 minutes). Android 13, 1920x1080, 360 dpi (480 dp high), battery 79-80 %, 26 to 28 degrees.
APK SHA-256 a0bdd18a...f2a8 = CURRENT_TASK.md, installed over the older QA app with `install -r`. Made-up library, covers, achievements and saves, launches blocked. **0 crashes.**
L2 / R2 filmed at 60 frames a second, the rest at 30, looked at frame by frame. Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-81
- **1 PASS for D823 and D824; D825 but for Bubbles and Pocket Quest.** All 53 homes: in All nine steps on, R2, L2, on film. Right at once in the other homes those three name (Hero, TV room, Night menu, Cross menu, Consoles, Memory card, Magazine, Airy, Cube, Pocket ribbon, Custom, Arctic ...) and in most of the rest. What is left, all small:

| Home | What is seen | No. |
|---|---|---|
| Cinema, L2 | the row stands at its first games for 7 frames, then runs; there after 0.5 s | D826 |
| Pocket Quest, L2 and R2 | the new row for one frame, gone, slides in | D827 |
| Rental shop, L2 and R2 | the same; going back at the old camera for 6 frames | D828 |
| Cardboard box, L2 | the box empty for 12 frames | D829 |
| Bubbles, Twin showcase, Twin desk, Storage boxes, L2 | 6, 3, 1 and 1 frames at the first game | D830 |
| Blades (Games blade) | the list empty for 11 frames, then runs in | D832 |

  Seen, not counted: Cross menu's list empty for 4 to 5 frames, then fades in; Case stacks, Case flow, Cover details: the picked box plain for 1 to 2 frames; Disc station: a bare disc for 5 frames on R2; Hero tiles: banner 1 to 2 frames late. d826_cinema_l2_back.jpg, d827_pocket_quest_blink.jpg, d828_rental_shop.jpg, d829_box_empty.jpg, d832_blades_empty_list.jpg
- **2 PASS but for Record flip.** Held 3 s each way: Arctic in view (going left its left frame line loses a few pixels every other step), Cinema whole (D810), Channel grid whole (D761), the News card stands still (D818). **Record flip (D760): the picked game stays in the middle now, but as a miniature of about a sixth of its size in an empty gap until the button is let go.** d760_record_flip_held.jpg
- **3 PASS.** File select: the place after B is empty for 2 to 3 frames of 30 a second (was 0.3 s, D808). Library, Hero, Icon bar: the name is there, home and window, when the logo can't be loaded (D809). hw81_3_file_select.jpg, hw81_3_5_windows.jpg
- **4 PASS.** Resume (D812), Case flow (D813), Cube without an empty frame (D814), Record crate with whole rows at the largest text (D816). hw81_3_5_windows.jpg
- **5 PASS (D815).** Night menu, tall, square and wide cover, home and window. hw81_3_5_windows.jpg
- **6 PASS but for D831.** Frames round the cover in Hub, Icon bar, Hero tiles (D819); Arctic, Cinema, Live whole (D821); badge off the title in Hero carousel and Voltcap row's wide card (D817); Live tiles' corner mark clear (D811). **New, D831: the badge still stands on the title on the Voltcap row's small cards and on Live tiles' big tile.** hw81_6_covers.jpg, d831_badge.jpg
- **7 PASS.** Largest text: Spotlight leaves the description out, News and the hints are whole (D822); Arctic's facts and story end beside News (D782). hw81_7_largest_text.jpg
- **8 PASS (D820).** L1 and R1 nine presses each way, round both ends: every press lands on the next console's save, outlined; round the end it is there within two frames (30 a second). **Small, D834: with L1 the console's own heading stays just out of view above (8 of 9 presses).** d834_vault_heading.jpg

## HW-80
- **1 PASS for the look, scrolling in part.** All 15 layouts: facts side by side, the story in view, the bar beside the text (D803, D804); Timeline and Cardboard box keep one column, their story is in view too. hw80_1_details.jpg
  **"Up / Down scrolls the page as before" fails in Pocket Quest (D835):** a longer story shows three lines; Down goes from it straight to Back, Up stops at Full details, the rest can't be reached there. Channel, Cardboard box, Airy: the last line opens cut or half faded, Down leaves without scrolling, it is whole only after coming back with Up. d835_details_scroll.jpg
- **2 PASS for D805, new D833.** 120 achievements in Airy, Grid, Panels, Timeline, Case flow: "Order" at the line's end, reached and changed by pad and by touch in all five. **D833: in Grid, Panels and Timeline the list does not go to the start of the new order** (Panels, "Earned first" still shows locked ones; Timeline, "Most points first" shows the ones with the fewest points). Case flow and Airy were right in the two changes tried there, perhaps only because the row on top was not part of the new order (same list code). An achievement without a description: the made-up ones all have one, NOT TESTED. hw80_2_achievements.jpg
- **3 PASS (D806).** Size Large and Compact, Text size Larger, set in Settings and put back each time: Settings itself, the window in Classic, Pocket Quest, Cube and Record crate, and the R1 panel take it at once; Save Vault, Who's playing and the R1 panel's choice popups (Home layout, Game popup) in Larger and Large. Nothing cut. popclip at Larger and at Large, four windows each: opened, geometry, focus, buttons, readable, closed all PASS (its R1 and fast-press steps not part of the run). Opened and closed on film at Large (Voltcap row, Grid): the cover flies to its place, no jump. hw80_3_sizes.jpg, hw80_3_popups.jpg
- **4 PASS (D807) but for D836.** Pocket ribbon: Overview, Details, Records, Settings on one line. Record crate, normal and Large size: the keys at the foot before More, with More open and after B. **D836: at Text size Larger they still jump to the middle with More open, by pad and by touch, though all four facts fit.** hw80_4_tabs_keys.jpg, d807_crate_keys.jpg

## HW-78, what was open
- **1 PASS (D789).** A made-up 4:3 picture set as the game's background the way a user does it (full details, Artwork, A) and taken back afterwards: in Case flow, Cinema, Library, Panels and Side menu it fills the band from edge to edge. A picture that is the cover itself still stands whole in the middle. Opened with A and closed with B on film, ten films: nothing jumps. A picture that arrives after the window is open was again not seen (all pictures are local files). hw78_1_band.jpg

## HW-75 and HW-73, what was open
- **NOT TESTED: the recap with play time (73.1), golden frame and podium name (75.11).** The made-up library has no play time. This QA build is not debuggable, so its own files can't be filled in from outside (`run-as` refuses), and no test hook adds any. **Wish for the next build: a hook that adds play time for some games over the last weeks (this session only, like `voltcap_test_artfix`).**
- **NOT TESTED: the player's bar and buttons (75.6).** Needs real music. Steam sign-in and Peanuts: the owner's.

## Everything put back
Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density: as before. QA app: settings compared entry by entry before and after (1032 entries): only times, counters, the last place and the home presets' own notes differ; layout, theme, sizes and pictures as before. Its files: the same 85 as before (a few earlier QA readouts in qa_clip were written over by new ones of the same name). My files removed. Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again as at the start.
One trace, in the QA app only: "Undo" and the "in use" mark of the home presets now name the last preset tried (Voltcap row, Record flip).

**Next free number: D837.** Most worth fixing: D833 (Achievements, change of Order), D835 (Pocket Quest's story), D760 (Record flip while held); the rest is small.
