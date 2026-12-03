# POVA5 Ultimate Optimizer 1.3.0

Client-side Forge mod for Minecraft 1.20.1 / Forge 47.4.29 / Java 17. Tuned conservatively for devices such as TECNO POVA 5 (Helio G99, Mali-G57 MC2), including Android launchers such as Zalith.

## Features
- Applies a reversible in-game baseline on entering a world: Fast graphics, clouds off, decreased particles, entity shadows off, render distance limited to 5–8 chunks, and simulation distance capped at 5.
- Samples FPS every 20 client ticks and smooths the readings with an exponential moving average.
- Uses hysteresis: three consecutive low-FPS samples (<35) reduce render distance by one; eight consecutive high-FPS samples (>=55) raise it by one.
- Waits 200 client ticks between distance changes to avoid rapid oscillation.
- HUD displays current and smoothed FPS, integrated single-player server tick duration, render distance, and auto mode status.
- F7 toggles the HUD. F8 toggles automatic render-distance adjustment.
- HUD and auto-mode choices are saved in `config/pova5optimizer-client.properties`.

## Modpack compatibility
- Intended to coexist with Embeddium, EMI, and AtomicStryker's Dynamic Lights 1.20.1.3 on Forge 47.4.29.
- Does not call private APIs or rewrite the configuration of Embeddium, EMI, or Dynamic Lights. Their own settings remain under the user's control.
- Dynamic Lights can add rendering work; this mod responds only to observed FPS by adjusting Minecraft render distance. It does not alter Dynamic Lights' light sources or update behavior.
- Compatibility has not been validated in every mod combination; test in a separate Zalith profile and share the log if a conflict appears.

## Safety and limitations
- Changes only reversible Minecraft video options.
- Does not overclock CPU/GPU, change thermal limits, modify Android system settings, edit worlds, or run memory cleaners.
- Server tick timing is diagnostic only; it does not change server tick rate or world settings. It is measured only for an integrated single-player server.
- FPS and tick timings are approximate. Performance depends on world generation, renderer, other mods, device temperature, and background load. No fixed FPS is guaranteed.
- If another mod also controls render distance or video settings, disable one of the competing automatic controllers.

## Build
Run `gradle build` from this directory with JDK 17 and internet access. The output JAR is in `build/libs/`.
