package com.antivision.multicore;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Small properties file configuration, stored as {@code config/multicore.properties}.
 *
 * <p>There is intentionally no in game screen or command: the file is written with comments on the
 * first launch and read once at startup. Values outside the supported range are clamped instead of
 * crashing the game.</p>
 */
final class MultiCoreConfig {
    private static final String FILE_NAME = "multicore.properties";

    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_WORKER_THREADS = "workerThreads";

    /** Whether MultiCore should manage the meshing pool at all. */
    final boolean enabled;

    /** Requested worker thread count, or {@code 0} for automatic. */
    final int workerThreads;

    private MultiCoreConfig(boolean enabled, int workerThreads) {
        this.enabled = enabled;
        this.workerThreads = workerThreads;
    }

    static MultiCoreConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        Properties properties = new Properties();

        if (Files.isRegularFile(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                properties.load(in);
            } catch (IOException e) {
                MultiCore.LOGGER.warn("Could not read {}, using defaults", path, e);
                return defaults();
            }
        }

        boolean enabled = readBoolean(properties, KEY_ENABLED, true);
        int workerThreads = readInt(properties, KEY_WORKER_THREADS, 0);

        if (!Files.isRegularFile(path)) {
            writeDefaultFile(path);
        }

        return new MultiCoreConfig(enabled, workerThreads);
    }

    private static MultiCoreConfig defaults() {
        return new MultiCoreConfig(true, 0);
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        String raw = properties.getProperty(key);
        if (raw == null) {
            return fallback;
        }

        String value = raw.trim();
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }

        MultiCore.LOGGER.warn("Property {} should be true or false but was '{}'; using {}", key, raw, fallback);
        return fallback;
    }

    private static int readInt(Properties properties, String key, int fallback) {
        String raw = properties.getProperty(key);
        if (raw == null) {
            return fallback;
        }

        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            MultiCore.LOGGER.warn("Property {} should be a whole number but was '{}'; using {}", key, raw, fallback);
            return fallback;
        }
    }

    private static void writeDefaultFile(Path path) {
        String contents = """
                # MultiCore configuration
                #
                # enabled: true to use the dedicated chunk meshing worker pool, false to leave
                # Minecraft's threading untouched.
                #
                # workerThreads: number of background worker threads.
                #   0 means automatic, which is the detected logical CPU core count minus one, so
                #   the game thread and render thread always keep a core to themselves.
                #   Higher values are capped at that automatic amount.
                enabled=true
                workerThreads=0
                """;

        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream out = Files.newOutputStream(path)) {
                out.write(contents.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            MultiCore.LOGGER.warn("Could not write the default config to {}", path, e);
        }
    }
}
