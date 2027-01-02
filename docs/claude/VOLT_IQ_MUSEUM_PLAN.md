# Volt IQ and the Volt Museum - plan (owner's wish, 31 Dec 2026)

Branch: `claude/volt-iq-museum` (made from the pinned test build qa-909; the stabilization branch is not touched).
**Expeditions (quests, XP, levels) are skipped for now**, by the owner. Nothing here merges, signs or publishes anything.

## 1. What is already there and is used (checked in the code, 31 Dec 2026)

| Needed | Already in Voltcap | What changes |
|---|---|---|
| Suggesting games with a reason | `data/PlaySuggest.kt`, `ui/WhatToPlayDialog.kt` ("What should I play?", hotkey, L1 shortcut, round button) | extended; the same three rows, the same ways in |
| How long games are played | `data/PlaytimeStore.kt` (`loadSessions`) | read only |
| Last played, status, favourites | `lastPlayedAt`, `playStatuses`, `favorites` in `LauncherUiState` | read only |
| Achievements | `raCompletionById`, `SteamTrophies.known` | read only |
| How long a game takes | `GameMetadata.hastilyHours / normallyHours / completelyHours` (IGDB) | read only; said as "usually" |
| Battery | `data/BatteryWatch.kt` (once a minute, per situation) | the same once-a-minute check also notes the game in front -> new `data/PlayMeasure.kt` |
| Frame rate | `data/perf/PerfSampler.kt` (only while the overlay runs) | noted only when it came from the game's own frames |
| Saves | `data/SyncStatusStore.kt`, `CloudSync`, `LauncherViewModel.syncGameNow` | read, and the existing sync started by hand |
| BIOS | `data/BiosManager.kt` | its report is remembered for the session |
| Getting games for a trip | `data/Romm.kt`, `ui/RommBrowser.kt` | opened from Travel |
| Mastery / completion dates | `RaCompletionEntry.HighestAwardKind / HighestAwardDate`, `GameJourney.parseRa`, `SteamTrophies.mastered` | read only |
| What a game is as a thing | `Case3D`, `CustomCarts`, `MediaInspect` | opened from an exhibit (the game window's own Inspect) |
| Second screen, Drive sync, backup | `SecondScreen`, `CloudSync`, `SettingsScopes` | new stores are listed there |

Not there: any 3D engine or OpenGL surface (the "3D" cases are drawn or pre-rendered pictures), and any mascot
(taken out in update 122). Both are new, and small.

## 2. Volt IQ

- `PlaySuggest.pick` keeps its behaviour when nothing is asked. New: `Ask(mode, minutes, battery)` and `Facts` per game.
- Modes: Anything, Continue Adventure, Achievement Hunter, Backlog Killer, Rediscover, Battery Saver, Travel.
- `PlayMeasure` (this handheld only, never synced): battery used per game, counted only when the handheld was unplugged from
  start to end, the game was really in front, and Voltcap was awake to see it. At least 20 minutes and 2 % before a number is
  shown. Without its own number a game uses the average of the same console, then of all games, and says so. Without any: no number.
- Every row says why it is there; estimates start with "about" and say what they come from.
- Ready to play: file there, emulator installed, BIOS (only when looked at), saves synced, needs the internet.
- Volt's own words are a switch. So is all of Volt IQ (off = the three plain picks from before).

## 3. The museum

- Own small renderer (OpenGL ES 2.0, no new library): `museum/` - plan (rooms) -> meshes with light baked into the corners ->
  one renderer. Rooms are modules: only the room you are in and the ones you see through its doors are in memory.
- Prototype: entrance hall + Hall of Mastery with genuine masteries (RetroAchievements "mastered" and Steam 100 %, each with its
  real date; "completed" in softcore is NOT shown as mastered). No other doors until this one is proven.
- Walking: left stick / D-pad, right stick looks, A looks at the exhibit in front, L1/R1 next exhibit, Y first / third person,
  X the map, B leaves. Touch: drag to look, tap to walk or open. The map is also a plain list (no 3D needed).
- An exhibit opens a card with real facts; from there the game's window (Inspect, achievements, Play).
- Quality: Automatic / Light / Full (resolution, how far you see, reflections, 30 or 60 pictures a second).
- Nothing draws while it is closed, covered, or in a game. One still room draws only when something moves.
- Your own arrangement (order, frame, wall and floor, light, decorations) is kept per profile and travels with the settings.
- More wings (Completion, Achievements, Steam, Consoles, Memory, Collection) only after the prototype is proven on a handheld.

## 4. Checks

- Plain unit tests for the choosing, the measuring, the plan of the rooms, walking and collisions; made-up QA data only.
- Pictures: the very same meshes, textures and shader text drawn by a browser's WebGL (CLOUD RENDER, never hardware evidence).
- On a handheld (docs/claude/HARDWARE_QA_QUEUE.md): controller, smoothness, memory, battery, two screens.

## 5. Where it stands (31 Dec 2026)

- Volt IQ: built (update 910), HW-109 open.
- Museum prototype: built (update 911): hall + Hall of Mastery, card, map, list, looks, quality; HW-111 open.
- Update 955 (owner's wish, 2 Jan 2027): Volt IQ as three picture cards, taste and critics; museum wings Most Played, Finished Games, Your Consoles. HW-142 open.
  A wing is worked out like the halls (lying to the north) and turned a quarter (`Turn`); a further wing needs a `RoomKind`, a list in `MuseumContent` and a piece for the plinth.
- Next: achievement galleries, memories (screenshots), your own collection;
  moving exhibits; what the second screen shows meanwhile. Expeditions: skipped for now by the owner.
