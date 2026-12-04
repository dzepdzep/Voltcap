# Owner's hands-on checks (what's left after re-run 2) - about 12 minutes

**You can do these now on the QA build already installed (ca32d9a).** None of them touches what builds 800 / 801 change.
Everything runs in the **QA app** ("Voltcap QA"), never your own Voltcap.

**Before each check:** run its prep line in Git Bash from the project folder, or just tell Claude "prep <check>".
- The prep only sets the QA app's own settings, through its test hooks; it presses nothing.
- If **"Who's playing?"** shows, press **B** once.
- When you're done with all of them: `sh tools/qa/tools/ownerprep.sh <serial> restore` puts the QA app's settings back as they were.

| Device | Serial |
|---|---|
| KONKR | `BW0306N230000845` |
| RP Classic | `MC94516AQF091001112` |

## 1. D252 - first D-pad press after a touch (KONKR + a physical controller, 1 min)
Prep: `sh tools/qa/tools/ownerprep.sh BW0306N230000845 d252` (Classic home).
1. Touch the screen once, anywhere on the empty background.
2. Press **D-pad right once**.

- **PASS:** that first press moves the selection to the next game.
- **FAIL:** nothing moves on the first press, and only the second press moves it.

## 2. HW-41 - Status Bar 2.0 with a controller (KONKR + controller, 3 min)
Prep for each layout:
- `sh tools/qa/tools/ownerprep.sh BW0306N230000845 hw41 ARCADE`
- then the same with `CASEFLOW`, `NIGHT` and `BAR`.

1. **Reveal.** On each layout, disconnect the pad and connect it again (or switch it on).
   - **PASS:** the whole status cluster shows for about 4 s, then goes back to the short form.
   - Nothing jumps or flickers.
2. **Hotkey** (once, on Arcade).
   - Bind *Show the whole status bar* to a Select combo: QA app, Settings › Controls › Hotkeys.
   - Press the combo. **PASS:** the whole cluster shows.
   - No other hotkey or button changes.
3. **Settings card** (once). With the D-pad only, open the QA app's Settings › Home › Extras on the home screen, then the
   "Status bar 2.0 on <layout>" card (placement chips, reveal time, preview buttons).
   - **PASS:** focus starts on the first chip, every chip is reachable, and **B** leaves.

## 3. HW-32 - name alignment setting (KONKR, 3 min)
Prep: `sh tools/qa/tools/ownerprep.sh BW0306N230000845 home`.
1. Open Settings › Home › Name & logo › Alignment.
2. Try each choice with the D-pad (**A** cycles). **PASS:** the live preview follows each choice.
3. Set "Save changes for: **Only this layout**" on Classic. **PASS:** Tile home stays *As designed*.
4. Restart the QA app. **PASS:** the choices are still there.
5. Set everything back to *As designed*. Restore puts it back anyway.

## 4. D67 - big logo above the games row (RP Classic, 1 min)
Prep: `sh tools/qa/tools/ownerprep.sh MC94516AQF091001112 home`.
1. Edit Home › add a **big game logo**, placed low on the screen.
2. Leave edit mode. **PASS:** the logo stays clear of the games row's name line.
3. Remove the logo (Undo).

## 5. One more video to watch (30 s)
`s2rpc3_fill_DASH_fillon.mp4` (RP Classic, Dashboard, Fill on). Claude sends it with this list.
- **PASS:** the highlight stays put and the games slide round; it never jumps back to the first card.
- Its automated grade (focuscheck) is already **PASS**.

## Then
`sh tools/qa/tools/ownerprep.sh BW0306N230000845 restore` and `sh tools/qa/tools/ownerprep.sh MC94516AQF091001112 restore`.

Tell Claude PASS / FAIL for 1-5. Add a photo or a few words for any FAIL.

## Already done - no need to repeat
- Today's status bar looks as before: your visual pass, plus 50 / 52 stills identical to fdc18e5 (`check6_baseline_equivalence.md`). Green core differs only because its page changed.
- Rental shop, Cardboard box and Game shelf.
- Disc station: PS2 → DVD-ROM; Android app → Disc View; Game Boy cartridge → **Disc View** and PS1 → **CD-ROM**, read from the app's own layout dump (`g4disc/`).
- The other five Fill videos.
