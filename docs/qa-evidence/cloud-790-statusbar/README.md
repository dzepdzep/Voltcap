# 790 Status Bar 2.0 - CLOUD RENDERS (not hardware evidence)
Robolectric, KONKR size 640 x 427 dp, x1.0 and x1.3 (density x1.15, font x1.3), synthetic sky-to-dark artwork stand-in behind each layout.
`<LAYOUT>_<x10|x13>[_crowded][_settled]_v2.jpg` = Status Bar 2.0 preview on; without `_v2` = today's bar. Crowded = 2 controllers,
3 notifications, a trophy, 12345 RA points. metrics_*.tsv: every layout (all 53), bar height, band, cluster width, first word's top, collisions.
Regenerate: `VOLTCAP_SBAUDIT=1 ./gradlew :app:testDebugUnitTest --tests '*StatusAudit790RoboTest'` -> app/build/sbaudit790/.
