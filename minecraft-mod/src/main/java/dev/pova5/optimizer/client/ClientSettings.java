package dev.pova5.optimizer.client;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientSettings {
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("pova5optimizer-client.properties");
    private static boolean hudEnabled = true;
    private static boolean autoEnabled = true;

    static {
        load();
    }

    private ClientSettings() {}

    public static boolean isHudEnabled() {
        return hudEnabled;
    }

    public static boolean isAutoEnabled() {
        return autoEnabled;
    }

    public static void setHudEnabled(boolean enabled) {
        hudEnabled = enabled;
    }

    public static void setAutoEnabled(boolean enabled) {
        autoEnabled = enabled;
    }

    private static void load() {
        Properties properties = new Properties();
        if (!Files.isRegularFile(FILE)) return;
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            hudEnabled = Boolean.parseBoolean(properties.getProperty("hudEnabled", "true"));
            autoEnabled = Boolean.parseBoolean(properties.getProperty("autoEnabled", "true"));
        } catch (IOException ignored) {
            // Defaults are safe and the mod remains usable if config storage is unavailable.
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("hudEnabled", Boolean.toString(hudEnabled));
        properties.setProperty("autoEnabled", Boolean.toString(autoEnabled));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "POVA5 Ultimate Optimizer client settings");
            }
        } catch (IOException ignored) {
            // A failed config write must not interrupt gameplay.
        }
    }
}
