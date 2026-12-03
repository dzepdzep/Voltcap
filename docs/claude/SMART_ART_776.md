# Smart Artwork Fallback (776 + 777, branch claude/smart-art-fallback) - CLOUD RENDER only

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

## 777 (owner decisions after 776)
- **Default is "As designed"** (Settings › Home › Game look › Missing wide artwork: As designed / Automatic / Crop to fill; new key
  `missing_art_777`). As designed draws every card exactly as before 776 - the Cover look still crops, app cards keep the Batch 523
  look and the 192 px icon; the only change for everyone is the fix for the rings drawing past a card's edge. Every new look is
  behind Automatic. No fresh-install marker exists in the app, so new installs get As designed too (owner question: Automatic for
  new installs would need a first-run marker).
- **Icon-only wide cards (Automatic, StyledAppCapsule):** the ground is the icon's own colours as a soft 3 x 2 field (coloured pixels
  only - its white / grey glyph and transparent corners left out; calm range: saturation 0.18-0.6, brightness 0.2-0.4); the left
  side shaded for the name; the icon whole on the right third (~58 % of the height, at most 30 % of the width and 176 dp, loaded
  at the size drawn) on a soft light in its colour with a contact shadow. Optional title on the calm side where a slot doesn't
  print one (FullText: wraps, never "…"). Cached per app (AppAmbient: one tiny bitmap + one colour), nothing per frame.
- **Cover-only console games (Automatic):** the Voltcap row's wide card keeps the whole cover on its right side (centred, the cover's
  own printed title ran into the card's name line); Channel / Live tiles / every style home's wide slot, Grid's wide tiles and the
  second screen's hero / background / showcase show the cover whole over its soft copy (SmartArt - crops instead where little is
  lost). Real scans, wide / hero art and screenshots are drawn as each layout draws them.
- **Completely missing artwork (Automatic, MissingArtPlate):** a calm plate in the game's hue; on the Voltcap row's wide card its
  console's logo faint on the right (off where a layout centres the name over the plate).
- **Layouts keep their presentation:** Arcade's cabinet screen, TV room's set, cases / discs / cartridges, spines - unchanged.
- **Per-game overrides:** the artwork picker's wide / hero choice wins (tier A; checked: a game with its own wide art draws
  pixel-identically under As designed and Automatic) and an app's "Use the app's icon as art".
- Gallery: `docs/qa-evidence/cloud-777-smartart/SMART_ART_777_GALLERY.png` (Android game, ordinary app, cover-only, no art,
  own wide art; big app card; Channel; Live tiles - before = As designed, after = Automatic).
- Still to do: TV room / Arcade only take the styled app card (their cover handling is their design); a per-game "missing art
  style" if the picker proves not enough; HW-34.

## 779 (owner review of Batch 778)
Owner: keep As designed the default (existing and new installs; Automatic opt-in); refine the cover pasted into an unrelated wide
card, cramped narrow Channel tiles and dark, generic missing-art plates; responsive, not one fallback for every layout; test real
artwork and icon resolutions; never change artwork overrides.
- **Cover in a wide slot is presented, not pasted (Automatic, `PresentedCover` / `CoverInWideSlot`, ui/SmartArt.kt):** the cover
  stands inset in the slot at its own shape (84 % of the height, at most half the width) with a 3 dp rounded edge, a fine light
  rim and a soft drop shadow, over its own blurred, dimmed copy and a gradient on the reading side - a framed print in the card,
  not a crop next to a hard edge. The Voltcap row's wide card keeps its foot clear: the cover sits above the Play / star / more
  row (`reserveBottom = 0.3`). Shared by the row, the style homes' wide slots, Grid's wide tiles and the second screen.
- **Responsive (`WideCoverRules.mode`):** only a slot >= 88 dp tall and >= 1.45 : 1 presents the cover; a narrow or short slot
  (Channel's small tiles) fills with the cover cropped round its middle (its artwork: a cut through the printed title at the tile edge or under the console badge read as a slice of a word) instead of a stamp-sized cover.
- **Missing-art plates (MissingArtPlate):** the console's own colour (the badge colour, else the game's hue) as a lit gradient,
  fine diagonal grain, a soft light and the console logo at 50 %; brighter than 777 and the white title keeps >= 4.5 : 1 contrast
  on every console's plate (`plateTones`, checked for all consoles in SmartArtRules779Test).
- **Real icon resolutions:** an app icon is never drawn above 1.5x its decoded size (`nativeIconPx`): a 48 px legacy icon stays a
  crisp smaller mark on its soft field instead of a blurred 176 dp enlargement; 192 / 432 px icons are unchanged.
- **Overrides:** unchanged - tier A (your wide / hero art) is drawn before any of this (pixel-identical As designed vs Automatic:
  SmartArt777 gallery tierA-diff = 0).
- Tests: SmartArtRules779Test (mode, placement, the button row kept clear, plate contrast), SmartArtGallery779RoboTest (CLOUD
  RENDER: 600x900 / 300x450 / 1000x1000 / 640x466 covers, 48 / 192 / 432 px icons, missing art; Voltcap row, Channel, Live,
  app cards) -> docs/qa-evidence/cloud-779-smartart.
- Hardware (HW-34): readability and focus ring on the KONKR / Thor at x1.0 / x1.3 with Automatic on.

## 780 (owner after 779: continue; As designed stays the default; "other important wide-art slots")
- Hero carousel backdrop (HeroCarouselBackdrop, the Hero carousel home's full-screen ground): a game with no hero and no cover had a
  plain ground. Automatic: an app's own icon colour field (AppAmbient - one tiny picture per app, cached), a console game's console
  plate (MissingArtPlate, no logo - the covers and info sit over it); a picture that loads still fades in over it. As designed:
  pixel-identical (SmartArtHero780RoboTest asserts it, and that Automatic draws the new ground). Evidence:
  docs/qa-evidence/cloud-780-smartart/hero_<app|snes|gba>_<as_designed|automatic>.png (CLOUD RENDER).
- Next slices (not done): TV room / Arcade cover handling (their own design), a per-game "missing art style" if the picker proves not
  enough, HW-34 on the handhelds.

## 811 (owner 2 Dec: recover, audit and continue while build 810 is on hardware - isolated from the v0.7.1 branch)
**Audit of the branch's 47 commits** (ahead of main): 39 are PR #24's own line (already in the v0.7.1 candidate) and 8 are Smart
Artwork: 776 (setting, cover-only wide card, sharp icons), 777 (As designed default, icon-only wide cards, whole covers in wide slots,
missing-art plate), 777 source guard, 779 (presented covers, responsive narrow tiles, console plates >= 4.5:1, real icon
resolutions), its HW-34 packet (x3) and 780 (hero carousel backdrop). Owner decisions kept: **As designed is the default** for
existing and new installs (Automatic opt-in); real art, real scans, wide / hero art and per-game overrides are never changed; nothing
is stretched; layouts keep their own presentation; responsive, not one fallback for every layout. Previous galleries:
`docs/qa-evidence/cloud-776-smartart/`, `cloud-777-smartart/`, `cloud-779-smartart/`, `cloud-780-smartart/`. HW-34 (hardware) still OPEN.

**Brought up to date:** the release line (`claude/statusbar-2` at 810) merged in - StyleArt keeps 777-779's wide-slot cover and plate
with 810's failed-picture memo (StyleArtFailed), 809's name-beside rule and showPlate; the card path's missing-art plate moved into
809's no-art branch (it was unreachable there).

**One shared fallback for the remaining surfaces (ui/SmartArt.kt):**
- `SmartTileArt(game, own, cover, wide, title, asDesigned)` - for layouts that drew their own picture or a flat box with the name:
  own art -> the layout's own drawing (exactly); a wide slot with only the cover -> presented (CoverInWideSlot); a portrait slot ->
  the cover; an app -> its styled card (StyledAppCapsule) / icon; nothing -> the console plate with the name (MissingArtPlate).
  Choice is pure: `smartTileChoice`.
- `SmartBackdrop(game, url, cover, wideGround, asDesigned)` - full-bleed grounds: no picture -> the game's own artless ground
  (HeroArtlessBackdrop, 780: an app's icon colour field, a console plate); only the cover on a wide ground -> presented.
- Both draw `asDesigned()` under As designed; requests are remembered, plate tones / app colour fields cached - nothing per frame.

**Applied (Automatic only):** Cinema and Arctic hub tiles (were a dark box with the name; a cover-only game's wide tile had NO
picture although it has a cover) and their full-screen hero ground (black / slate -> the artless ground under the held picture);
the game window's banner (every layout's game window); Magazine's cover page; Twin showcase's top screen.

**Checked (CLOUD RENDER):** `SmartArt811RoboTest` - Cinema, Arctic, Magazine, Twin showcase, Night, Twin desk: a library with real art is
pixel-identical under As designed and Automatic (0 px in all four, two runs); an artless library (an app, a cover-only game, games
with nothing) changes under Automatic (4 900 - 28 400 px). RealScans464 unchanged; the 810 regression set passes on the merge.
Gallery: `docs/qa-evidence/cloud-811-smartart/SMART_ART_811_ARTLESS.jpg`, `SMART_ART_811_REAL_ART.jpg`.

**Coverage after 811** (big-picture surfaces; Automatic):
| Surface | State |
|---|---|
| Voltcap row wide card, style homes' wide slots, Grid wide tiles, Channel / Live tiles, second screen | done (776-779) |
| Hero carousel ground | done (780) |
| Cinema / Arctic tiles + hero ground, game window banner, Magazine cover page, Twin showcase top | done (811) |
| Cover-only hero grounds (Cinema / Arctic / Dashboard) | done (812): the cover presented whole on the far side of the words |
| List thumbnails and every coverless tile / card (Night rows + preview, Twin desk / Library lists, all style homes' square tiles and cards) | done (811b): the console plate under the name (logo where no name is printed) - one look across tiles, cards and lists |
| Hub big tile, Dashboard "Now playing", Panels, details overlay, screen saver, Tile home | done (812) |
| Launch animation | not in 812 (not in the owner's list) |
| TV room set, Arcade cabinet screen, cases / discs / cartridges, spines | their own design - unchanged (owner) |

**Remaining owner items:** side-by-side approval before Automatic becomes anyone's default; HW-34 on the KONKR / RP Classic
(sharpness, focus ring, readability at x1.0 / x1.3); per-game "missing art style" only if the picker proves not enough.

## 812 (2 Dec 2026, branch `claude/smart-art-fallback` only) - the remaining surfaces and real icon artwork
Owner, 2 Dec: finish the remaining surfaces (Hub big tile, Dashboard Now playing, Panels, details overlay, screen saver, Tile home,
cover-only hero grounds); "genuinely attractive icon-based artwork, not just colored rectangles with names" for Android apps, emulators
and utilities, composed for wide capsules, portrait tiles, square cards, banners and full-screen heroes; cover-only games keep the
whole cover on a matching ground; real retail art and per-game overrides untouched; a gallery of every relevant surface; As designed
stays the default until the owner approves the gallery; no merge into the release branch.

**App artwork - `AppArtScene` (ui/AppIcons.kt), one composition per shape (pure `appSceneOf` / `appScenePlace`):**
| Slot | Composition |
|---|---|
| wide card (>= 1.3:1, 88-300 dp high) | icon right (74 %), name on the shaded left (as 777's styled capsule) |
| hero (>= 300 dp high) | the same, icon <= 26 % of the width / 46 % of the height, never over 176 dp |
| banner (short strip or >= 3:1) | icon left, name beside it, vertically centred |
| square (0.8-1.3) | icon centred in the upper part, name centred under it (or a larger icon when the layout prints the name) |
| portrait (< 0.8) | the same, taller; the name may take 3 lines |
| tiny (< 56 dp) | the icon alone |
Ground: the icon's own colours as a soft field (AppAmbient, cached), a soft light from the top left, a glow in the icon's colour, two
faint rings round the icon, a contact shadow; the icon sharp at its drawn size (never > 1.5 x a bitmap icon's pixels). The name is
FullText (wraps, steps down, never cut). An app's TV banner still wins on wide cards (tier A). `AppIconArt` takes it for every shape
under Automatic (before: wide only), so every layout's app tile changes with it; SmartTileArt passes its title.

**Covers:** `SmartHeroGround` (Cinema billboard, Arctic fanart - Fanart mode only, Dashboard Now playing): only a cover -> presented
whole on the far side of the words, clear of the card's foot (`reserveBottom`); no picture -> the app's icon scene / the console's
plate under the held picture. Square tiles (StyleArt square path: Hub's big tile, Resume, Twin icons; Tile home; SmartTileArt's portrait
slot) show a cover-only game's cover whole over its soft copy where the square crop would cut more than 16 % (SmartArt). Panels: the
game face's ground is the cover's soft copy (not a crisp crop under the game's own cover), the other faces use SmartTileArt. Details
overlay banner (`DetailsBannerArt`, moved out of the overlay): cover presented right, app scene, console plate with its logo. Screen
saver (`saverSlides`): with fewer than 24 hero slides, Automatic adds the cover-only games (cover presented whole, clear of clock and
name) and apps (icon scene); games with nothing stay out.

**Unchanged:** As designed everywhere (the same drawing, moved code only); every game with a wide / hero picture; real scans, cases,
discs, cartridges, spines, TV room, Arcade; per-game picks (they are the pictures used).

**Checked (CLOUD RENDER, Robolectric - local Windows run):** `SmartArt812RoboTest` - pure rules (shapes; icon whole inside the slot,
<= 176 dp, readable; the name never over the icon; saver slides) and a library where every game has its own art: 0 px changed on
Cinema, Arctic, Dashboard, Hub, Panels, Resume, Magazine, Twin showcase, Live, Channel, Spotlight, Tile home and the details overlay;
the saver shows the same slides. SmartArt811RoboTest now passes locally too (0 px; Twin desk 26 px) and SmartArt776's cover test -
both had failed on Windows only because the test pictures' `C:\` paths never loaded (JvmImageDecoding, test only).
Gallery: `docs/qa-evidence/cloud-812-smartart/`.
