# AutoTDP target fix - verification (SIMULATED, real controller / Tuner, MODELLED games)

| Case | Target found | fps % of cap (last 60 s) | Levels | Expected target | Result |
|---|---|---|---|---|---|
| 30 fps game, 60 Hz | 30 | 100 | start level 0.85, end 0.58 | 30 | ok |
| 30 fps game, 120 Hz | 30 | 100 | start level 0.85, end 0.58 | 30 | ok |
| 60 fps game starting near 45 | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| same, fixed target 60 | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| same, learned start 0.35 | 60 | 99 | start level 0.45, end 0.93 | 60 | ok |
| same, Efficient | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| same, Smooth | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| same, on battery (Efficient budget) the whole time | 45 | 72 | start level 0.85, end 0.72 | (limit) | budget-limited (intentional) |
| battery for 120 s, then the charger | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| hot at the start (heat guard cutting), then cool | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| frame-rate reading lost 20 s mid-session | 60 | 100 | start level 0.85, end 0.94 | 60 | ok |
| no frame-rate reading at all | - | 91 | start level 0.85, end 0.85 | (limit) | no signal: holds, never lowers |
| panel counter (unverified) on a 60 Hz panel | 60 | 99 | start level 0.85, end 0.93 | 60 | ok |
| Switching games / back from Recents | new session (182 -> 184), session-only change dropped | - | - | - | ok |
