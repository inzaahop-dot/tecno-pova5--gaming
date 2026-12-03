package dev.pova5.optimizer.client;

import dev.pova5.optimizer.Pova5Optimizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Pova5Optimizer.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AdaptiveClientTuner {
    private static boolean configuredForWorld = false;
    private static int sampleTicks = 0;
    private static int lowFpsWindows = 0;
    private static int highFpsWindows = 0;
    private static int lastSampledFps = 0;
    private static String lastAction = "Ожидание данных";
    private static final int MIN_RENDER_DISTANCE = 5;
    private static final int MAX_RENDER_DISTANCE = 8;

    private AdaptiveClientTuner() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            configuredForWorld = false;
            sampleTicks = 0;
            lowFpsWindows = 0;
            highFpsWindows = 0;
            lastSampledFps = 0;
            lastAction = "Ожидание мира";
            return;
        }

        if (!configuredForWorld) {
            applySafeBaseline(mc);
            configuredForWorld = true;
            lastAction = "Применён безопасный профиль";
            mc.options.save();
        }

        if (++sampleTicks < 100) return;
        sampleTicks = 0;
        lastSampledFps = mc.getFps();
        adaptRenderDistance(mc, lastSampledFps);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        int x = 8;
        int y = 8;
        int color = 0xFFFFFF;
        event.getGuiGraphics().drawString(mc.font, "POVA5 Optimizer 1.1.0", x, y, color, true);
        event.getGuiGraphics().drawString(mc.font, "FPS: " + mc.getFps()
                + " | замер: " + (lastSampledFps > 0 ? lastSampledFps : "--"), x, y + 11, color, true);
        event.getGuiGraphics().drawString(mc.font, "Прорисовка: "
                + mc.options.renderDistance().get() + " чанков | авто: ВКЛ", x, y + 22, color, true);
        event.getGuiGraphics().drawString(mc.font, "Статус: " + lastAction, x, y + 33, color, true);
    }

    private static void applySafeBaseline(Minecraft mc) {
        // Change only reversible in-game video options; never alter system thermal or CPU policies.
        mc.options.graphicsMode().set(GraphicsStatus.FAST);
        mc.options.cloudStatus().set(CloudStatus.OFF);
        mc.options.particles().set(ParticleStatus.DECREASED);
        mc.options.entityShadows().set(false);
        mc.options.renderDistance().set(clamp(mc.options.renderDistance().get(), MIN_RENDER_DISTANCE, MAX_RENDER_DISTANCE));
        mc.options.simulationDistance().set(Math.min(mc.options.simulationDistance().get(), 5));
    }

    private static void adaptRenderDistance(Minecraft mc, int fps) {
        int current = mc.options.renderDistance().get();
        if (fps > 0 && fps < 35) {
            lowFpsWindows++;
            highFpsWindows = 0;
        } else if (fps >= 58) {
            highFpsWindows++;
            lowFpsWindows = 0;
        } else {
            lowFpsWindows = 0;
            highFpsWindows = 0;
        }

        if (lowFpsWindows >= 2 && current > MIN_RENDER_DISTANCE) {
            mc.options.renderDistance().set(current - 1);
            lastAction = "FPS низкий — дальность уменьшена";
            lowFpsWindows = 0;
            mc.options.save();
        } else if (highFpsWindows >= 6 && current < MAX_RENDER_DISTANCE) {
            mc.options.renderDistance().set(current + 1);
            lastAction = "FPS стабилен — дальность увеличена";
            highFpsWindows = 0;
            mc.options.save();
        } else {
            lastAction = fps > 0 ? "Автонастройка активна" : "Ожидание FPS";
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
