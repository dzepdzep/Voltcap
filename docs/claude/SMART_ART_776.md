# Smart Artwork Fallback (776, branch claude/smart-art-fallback) - first slice, CLOUD RENDER only

Owner request (29 Nov): tiers A-D for games / apps without landscape capsule art; never stretch an icon or a cover, never another
game's picture; cached, nothing expensive while navigating; reuse existing overrides; a global "Missing Artwork Style" with
Automatic as default; per-game choice; respect each layout's artwork shape; leave correct artwork alone.

## What already existed (inspected first)
- `ui/SmartArt.kt` SmartFill (Batch 523): crop when <= 16 % is lost, else the whole picture over a soft copy - used by the game
  windows' scenes.
- `ui/GameCard.kt` update 373: the Capsule look shows a cover-only game whole over its soft copy; `cardArtUrl` prefers wide, then
  hero, then cover. The Cover look's wide card (the focused game) CROPPED a portrait cover to a band (~2/3 cut away).
- `ui/AppIcons.kt` AppIconArt (Batch 523 "Smart App Artwork"): an app with no art -> its TV banner on wide cards, else its icon on a
  two-tone ground from the icon's colour (AppArtTones, cached per app), rings + soft light; no icon -> a neutral plate. Icons at
  192 px (LRU 96), banners at 320 x 180.
- Overrides: the artwork picker (per-game cover / wide / hero, ArtOverridesStore) and "Use the app's icon as art"
  (toggleAppIconArt). Both are the per-game choice - reused, nothing new.

## Tiers (ArtFallback, ui/SmartArt.kt - one resolver)
| Tier | When | Shown |
|---|---|---|
| A | own wide / hero art, an app's TV banner | as it is (unchanged) |
| B | a cover / screenshot only | cropped when little is lost (SmartFill), else whole over its soft copy |
| C | an app with no picture | its own icon, at its own proportions, loaded at the size it is drawn, on its own-colour ground |
| D | nothing | the neutral plate (the layout prints the name) |

## This slice (code)
1. Settings › Home › Game look (Wide): **Missing wide artwork** - Automatic (default) / Crop to fill (`Features.missingArt`,
   "missing_art_776", backed up with the other Features prefs). Live note explains each; D-pad via RowChoice.
2. Tier B on the Voltcap row's Cover look: the focused wide card keeps a cover-only game's cover whole over its soft copy
   (as the Capsule look already did). Crop to fill = the look before 776.
3. Tier C sharpness: an icon drawn bigger than ~220 px is loaded at 288 / 384 px (12-entry LRU, IO thread, the 192 copy shows
   until it is there); TV banners at their own size up to 640 x 360.
4. Fix found by the render: the styled capsule's rings drew past the card's edges - clipped.

## Visible change for existing users (needs the owner's approval before merge)
- Cover look + Wide focused card + a game with only a cover: the whole cover instead of a cropped band (before / after:
  `docs/qa-evidence/cloud-776-smartart/cover_only_CROP_before.png` vs `cover_only_AUTOMATIC_after.png`). Crop to fill restores
  the old look in one setting.
- Apps without art on big cards: sharper icons (`app_icon_192_vs_large.png`, `app_hero_card_after.png`).
- Everything else unchanged (real art, real scans, the Capsule look, every other layout).

## Remaining (next slices, each reviewable)
- Style homes' wide slots (StyleHomes styleAspect > 1, TV room hero, Arcade marquee, second screen) through ArtFallback.
- Tier B for screenshots (a 16:9 screenshot fills a 2:1 capsule with ~11 % lost) as an option where the cover's identity matters less.
- A per-game "missing artwork" choice in Artwork & details if the picker's wide / hero choice proves not enough.
- Platform-aware tier D plates (console colour / logo) - must not make layouts identical.
- Hardware check (HW-34): sharpness and the cover-whole wide card on the KONKR / Thor.
