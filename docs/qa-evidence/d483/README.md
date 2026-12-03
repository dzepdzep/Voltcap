# D483 - TV room artwork: what a replacement must keep (for the owner's own ChatGPT repaint)

**Decision (owner, 3 Dec 2026): keep the TV room as it was. No replacement art; this folder is kept only as reference.**

`app/src/main/res/drawable-nodpi/tv_room.webp` (1672 x 925) is the owner's painting; the TV room layout reads fixed places in it
(`ui/TvRoomHome.kt`, `TvRoomArt`). A replacement drops in with NO code change if it keeps these, in the picture's own pixels:

| Part | Place (px, 1672 x 925 picture) | Why |
|---|---|---|
| The TV's glass | x 574-1044, y 242-562, corner radius ~46 | the game you're on is drawn there |
| The set's right edge | x 1335 | the games column starts right of it |
| The floor under the set | x 574-1130, y 766-925 | the game's info is written there |
| The wall strip left of the set | x 384-458, y 338-690 | the recently unlocked badges hang there |
| The lamp-lit edge left of the set | x ~380 | the room is lined up on it |
| Whatever sits in front of the glass's lower-left corner | x 552-634, y 430-586 | `tv_room_front.png` (82 x 156, transparent) is that object cut out and drawn OVER the game - repaint it too, or replace it with a fully transparent PNG if nothing sits there |

What to change (CLAUDE.md: theme art must be original - no trademarks, characters, logos):
- the plush (a known game character) - any original object, or nothing;
- the red cap's 'M' logo - plain cap (done locally: candidate A in `D483_comparison.jpg`);
- the red-and-white ball with band and button - any other object;
- the belt's crowned 'W' crest above "WORLD" (a wrestling brand's mark) - plain engraving. The generic belt text can stay.

Tip for the prompt: give ChatGPT the painting and ask it to repaint ONLY those four items, keeping the composition, the TV, its screen
position and size, the lamp and the lighting identical; export at 1672 x 925. Hand the file over and the cloud session checks the
places above against it (and cuts the new front object to `tv_room_front.png`) before anything changes in the app - with your
side-by-side approval first.
