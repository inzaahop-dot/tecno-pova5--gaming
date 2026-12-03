# POVA5 Ultimate Optimizer 1.2.0

Client-side Forge mod for Minecraft 1.20.1 / Forge 47.4.29 / Java 17. Tuned conservatively for devices such as TECNO POVA 5 (Helio G99, Mali-G57 MC2), including Android launchers such as Zalith.

## Features
- Applies a reversible in-game baseline on entering a world: Fast graphics, clouds off, decreased particles, entity shadows off, render distance limited to 5–8 chunks, and simulation distance capped at 5.
- Samples FPS every 20 client ticks and smooths the readings with an exponential moving average.
- Uses hysteresis: three consecutive low-FPS samples (<35) reduce render distance by one; eight consecutive high-FPS samples (>=55) raise it by one.
- Waits 200 client ticks between distance changes to avoid rapid oscillation.
- HUD displays current and smoothed FPS, recent integrated-server tick duration, smoothed server tick duration, render distance, and auto mode status.
- F7 toggles the HUD. F8 toggles automatic render-distance adjustment.
- HUD and auto-mode choices are saved in `config/pova5optimizer-client.properties`.

## Safety and compatibility
- Changes only reversible Minecraft video options.
- Does not overclock CPU/GPU, change thermal limits, modify Android system settings, edit worlds, or run memory cleaners.
- Server tick timing is diagnostic only; it does not change server tick rate or world settings.
- FPS and tick timings are approximate. Performance depends on world generation, renderer, other mods, device temperature, and background load. No fixed FPS is guaranteed.
- Test in a separate profile if other mods also control render distance or video settings.

## Build
Run `gradle build` from this directory with JDK 17 and internet access. The output JAR is in `build/libs/`.
