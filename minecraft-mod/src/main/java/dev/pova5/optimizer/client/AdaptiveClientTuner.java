package dev.pova5.optimizer.client;

import dev.pova5.optimizer.Pova5Optimizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Pova5Optimizer.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AdaptiveClientTuner {
    private static boolean configuredForWorld;
    private static int sampleTicks;
    private static int lowFpsWindows;
    private static int highFpsWindows;
    private static int cooldownTicks;
    private static int lastSampledFps;
    private static float smoothedFps;
    private static float smoothedServerMs = -1.0f;
    private static float lastServerTickMs = -1.0f;
    private static long serverTickStartNanos;
    private static String lastAction = "Ожидание мира";

    private static final int MIN_RENDER_DISTANCE = 5;
    private static final int MAX_RENDER_DISTANCE = 6;
    private static final int SAMPLE_INTERVAL_TICKS = 20;
    private static final int CHANGE_COOLDOWN_TICKS = 200;

    private AdaptiveClientTuner() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();

        while (ClientKeybinds.TOGGLE_HUD.consumeClick()) {
            ClientSettings.setHudEnabled(!ClientSettings.isHudEnabled());
            ClientSettings.save();
        }
        while (ClientKeybinds.TOGGLE_AUTO.consumeClick()) {
            ClientSettings.setAutoEnabled(!ClientSettings.isAutoEnabled());
            ClientSettings.save();
            lastAction = ClientSettings.isAutoEnabled() ? "Автонастройка включена" : "Автонастройка выключена";
            lowFpsWindows = 0;
            highFpsWindows = 0;
        }

        if (mc.level == null || mc.player == null) {
            configuredForWorld = false;
            sampleTicks = 0;
            lowFpsWindows = 0;
            highFpsWindows = 0;
            cooldownTicks = 0;
            lastSampledFps = 0;
            smoothedFps = 0.0f;
            lastAction = "Ожидание мира";
            return;
        }

        if (!configuredForWorld) {
            applySafeBaseline(mc);
            configuredForWorld = true;
            lastAction = "Безопасный профиль применён";
            mc.options.save();
        }

        if (cooldownTicks > 0) cooldownTicks--;
        if (++sampleTicks < SAMPLE_INTERVAL_TICKS) return;
        sampleTicks = 0;

        lastSampledFps = mc.getFps();
        if (lastSampledFps > 0) {
            smoothedFps = smoothedFps <= 0.0f
                    ? lastSampledFps
                    : (smoothedFps * 0.75f) + (lastSampledFps * 0.25f);
        }

        if (!ClientSettings.isAutoEnabled()) {
            lastAction = "Автонастройка выключена";
            return;
        }
        adaptRenderDistance(mc, smoothedFps);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!ClientSettings.isHudEnabled() || mc.level == null || mc.player == null) return;

        int x = 8;
        int y = 8;
        int color = 0xFFFFFF;
        event.getGuiGraphics().drawString(mc.font, "FPS: " + mc.getFps() + " | " + getHudLine(), x, y, color, true);
        event.getGuiGraphics().drawString(mc.font, "Прорисовка: " + mc.options.renderDistance().get() + " чанков", x, y + 11, color, true);
        event.getGuiGraphics().drawString(mc.font, getStatusLine(), x, y + 22, color, true);
        event.getGuiGraphics().drawString(mc.font, "F7: HUD | F8: авто", x, y + 33, color, true);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (!event.getServer().isSingleplayer()) return;

        if (event.phase == TickEvent.Phase.START) {
            serverTickStartNanos = System.nanoTime();
        } else if (serverTickStartNanos != 0L) {
            float tickMs = (System.nanoTime() - serverTickStartNanos) / 1_000_000.0f;
            lastServerTickMs = tickMs;
            smoothedServerMs = smoothedServerMs < 0.0f
                    ? tickMs
                    : (smoothedServerMs * 0.8f) + (tickMs * 0.2f);
        }
    }

    private static void applySafeBaseline(Minecraft mc) {
        mc.options.graphicsMode().set(GraphicsStatus.FAST);
        mc.options.cloudStatus().set(CloudStatus.OFF);
        mc.options.particles().set(ParticleStatus.DECREASED);
        mc.options.entityShadows().set(false);
        mc.options.renderDistance().set(clamp(mc.options.renderDistance().get(), MIN_RENDER_DISTANCE, MAX_RENDER_DISTANCE));
        mc.options.simulationDistance().set(Math.min(mc.options.simulationDistance().get(), 5));
    }

    private static void adaptRenderDistance(Minecraft mc, float fps) {
        if (fps <= 0.0f) {
            lastAction = "Ожидание данных FPS";
            return;
        }

        int current = mc.options.renderDistance().get();
        if (current > MAX_RENDER_DISTANCE) {
            mc.options.renderDistance().set(MAX_RENDER_DISTANCE);
            mc.options.save();
            current = MAX_RENDER_DISTANCE;
            lastAction = "Дальность ограничена 6 чанками";
        }

        if (fps < 35.0f) {
            lowFpsWindows++;
            highFpsWindows = 0;
        } else if (fps >= 55.0f) {
            highFpsWindows++;
            lowFpsWindows = 0;
        } else {
            lowFpsWindows = 0;
            highFpsWindows = 0;
        }

        if (cooldownTicks > 0) {
            lastAction = "Стабилизация после изменения";
            return;
        }

        if (lowFpsWindows >= 3 && current > MIN_RENDER_DISTANCE) {
            mc.options.renderDistance().set(current - 1);
            lastAction = "Низкий FPS — дальность снижена";
            lowFpsWindows = 0;
            cooldownTicks = CHANGE_COOLDOWN_TICKS;
            mc.options.save();
        } else if (highFpsWindows >= 8 && current < MAX_RENDER_DISTANCE) {
            mc.options.renderDistance().set(current + 1);
            lastAction = "FPS стабилен — дальность повышена";
            highFpsWindows = 0;
            cooldownTicks = CHANGE_COOLDOWN_TICKS;
            mc.options.save();
        } else if (current <= MIN_RENDER_DISTANCE && fps < 35.0f) {
            lastAction = "Минимальная дальность достигнута";
        } else if (current >= MAX_RENDER_DISTANCE && fps >= 55.0f) {
            lastAction = "Максимальная дальность достигнута";
        } else {
            lastAction = "Автонастройка активна";
        }
    }

    public static String getHudLine() {
        String fps = smoothedFps > 0.0f ? String.format(java.util.Locale.ROOT, "%.1f", smoothedFps) : "--";
        String server = smoothedServerMs >= 0.0f
                ? String.format(java.util.Locale.ROOT, "%.1f ms", smoothedServerMs)
                : "н/д";
        String tick = lastServerTickMs >= 0.0f
                ? String.format(java.util.Locale.ROOT, "%.1f ms", lastServerTickMs)
                : "н/д";
        return "FPS avg: " + fps + " | серверный тик: " + tick + " | средний тик: " + server;
    }

    public static String getStatusLine() {
        return "Авто: " + (ClientSettings.isAutoEnabled() ? "ВКЛ" : "ВЫКЛ")
                + " | " + lastAction;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
