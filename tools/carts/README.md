# Cartridge fronts, lit like the real ones (update 859)

`relief.py` turns a cartridge described in millimetres (raised / sunken shapes, grooves, ridges, screws) into a picture of its light and
shadow only. The app lays that over the plastic's colour and puts the game's sticker on top. `specs/*.py` hold the cartridges, one file per
family, `gen.py` makes everything:

```bash
python3 tools/carts/gen.py --preview /some/folder n64 snes_na    # big previews
python3 tools/carts/gen.py                                       # res/drawable-nodpi/cr_*.webp + ui/CartReliefs.kt
```

Rules (CLAUDE.md, reference-first physical media):
- Start from photographs of that exact cartridge (console, region, revision). Write in `refs=` what was looked at (address + licence) and what
  was measured. No photograph: say `NO REFERENCE` and keep the old shape; never guess and call it real.
- Photographs are only looked at and measured. None is copied into the app or the repository.
- Keep the size in mm of `CartShells.kt` unless a measurement says otherwise.
- No makers' logos or names in the relief (the app writes the fitting console's name itself where the real one has it moulded).
- Label = the paper sticker as it is seen from the front. A folded-over part goes in `label_fold`.

References (photographs, what was measured, what is approximate): `docs/physical_media/CART_SHAPES_859.md`.
