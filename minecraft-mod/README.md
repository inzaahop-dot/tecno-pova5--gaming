# POVA5 Ultimate Optimizer

Client-side Forge mod for Minecraft 1.20.1 / Forge 47.4.29 / Java 17. Intended for lower/mid-range Android devices such as TECNO POVA 5 (Helio G99, Mali-G57 MC2).

## Automatic behavior
- On entering a world: switches graphics to Fast, disables clouds and entity shadows, reduces particle density, caps render distance to 8 chunks and simulation distance to at most 5.
- Samples FPS every 100 client ticks. After sustained low FPS (<35) it lowers render distance by one, down to 5. After sustained high FPS (>=58) it raises render distance by one, up to 8.
- Saves changed video settings. No CPU/GPU overclocking, thermal-limit changes, memory cleaner, or world-file edits.

## Build
Run `gradle build` from this directory with JDK 17 and internet access. The output JAR is in `build/libs/`.

## Notes
This is a conservative first version. FPS readings are approximate and the mod cannot guarantee a target FPS. Other performance mods may also change video options; test compatibility in a separate profile first. The mod does not bundle renderer drivers or alter Forge internals.
