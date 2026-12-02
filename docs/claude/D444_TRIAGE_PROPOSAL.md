# D444 - home labels that slide at rest: triage proposal (for the owner; nothing changed)

**What:** replaying a broad homecut rule ("an upper-case label of up to three words that slides at rest is cut") over the
re-run 2 dumps (`docs/qa-evidence/hw-20261201-ca32d9a/`, QA build ca32d9a, KONKR + RP Classic, x1.3) flagged the labels below.
They pass today's gates (a slide counts as whole, rule 11) but read as cut in a still frame - the same class as Green core's
'SELECTED TITL' / 'DETAI' that 800 fixed with `TrackedFitText` (spacing first, then a readable size, then a short form, then a slide).
**Not graded** and **not in the frozen build** - a proposal for after the hardware sign-off.

| Layout | Label (shown / needed px at x1.3) | Short by | Proposed fix | Risk | When |
|---|---|---|---|---|---|
| Dash, Side menu | console chips '3DS' 25/27, 'GBA' 35/38, 'GENESIS' 53/57, 'NES' 21/27 | 2-6 px | TrackedFitText in the chip (spacing, then 0.5 sp) | very low | first after the release |
| Circuit | 'DETAILS' 95/100, 'SETTINGS' 95/114 | 5-19 px | TrackedFitText in its keys | low | first after the release |
| Green core (list rows) | console lines 'GAME BOY ADVANCE' 241/304, 'NINTENDO ENTERTAINMENT SYSTEM' 211/414, 'PLAYSTATION 2' | 63-203 px | TrackedFitText + `ConsoleNames.short` (as the panel's console line in 800) | low | with the above |
| Arcade | 'PLAYSTATION 2' 253/260 (and its 2/2 ticker 597/827 - a ticker by design) | 7 px | TrackedFitText on the console tag; the ticker stays a ticker | low | with the above |
| Pocket ribbon | 'START' 89/114 (x1.3), 52/87 | 25-35 px | TrackedFitText in the key | low | with the above |
| File select | 'GAME BOY ADVANCE' 233/370 | 137 px | short console name (GBA) when it can't fit | low | owner glance (the file-select look may want the long name) |
| Night | 'OTHER APPS' 64/232 | 168 px | short form | low | owner glance |
| Night | upper-case **game names** ('SONIC THE HEDGEHOG', 'SUPER MARIO BROS.', 'NIGHTS INTO DREAMS') | 36-172 px | none - these are names (Night draws names in capitals); its own name line shows them whole | - | not a defect (rule: a long name may slide) |
| Terminal | 'C:\GAMES\ALL' path 113/338 | 225 px | none - a prompt line by design, slides | - | owner decision |

**Recommendation:** one small change after the release, re-using the shared `TrackedFitText` (no new component): Dash / Side chips,
Circuit keys, Green core list consoles, Arcade's tag and Pocket ribbon's START. Then mark them as labels (QaClip `label`) so homecut
grades them from then on. Night's names and Terminal's path stay as they are. File select / Night 'OTHER APPS': owner glance.
