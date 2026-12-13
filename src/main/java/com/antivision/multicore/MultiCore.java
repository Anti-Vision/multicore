package com.antivision.multicore;

import net.minecraft.TracingExecutor;
import net.minecraft.util.Util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Facade for the MultiCore client mod.
 *
 * <p>MultiCore runs Minecraft's chunk section meshing on a dedicated worker pool that is sized for
 * the machine it runs on. Minecraft itself queues those jobs on a pool shared with unrelated
 * background work, so giving meshing its own pool keeps it spread over the available cores instead
 * of waiting behind other tasks.</p>
 *
 * <p>The pool is created once when the client starts and is shut down when the client stops.</p>
 */
public final class MultiCore {
    public static final String MOD_ID = "multicore";
    public static final Logger LOGGER = LoggerFactory.getLogger("MultiCore");

    private static final Object LOCK = new Object();

    /** The live worker pool, or {@code null} when disabled or already shut down. */
    private static volatile MeshWorkerPool workerPool;

    private MultiCore() {
    }

    /**
     * Detects the available logical CPU cores. This honours the JVM and operating system view of the
     * machine (processor affinity and container limits included), which is what the game itself uses.
     */
    public static int logicalCores() {
        return Math.max(1, Runtime.getRuntime().availableProcessors());
    }

    /**
     * The automatic worker count. One core is deliberately left free for the game thread and the
     * render thread, so meshing never starves the thread that has to draw the frame.
     */
    public static int automaticThreadCount() {
        return Math.max(1, logicalCores() - 1);
    }

    /**
     * Resolves the pool size. A configured value of {@code 0} or less means automatic. Larger values
     * are clamped to the automatic maximum so the pool can never oversubscribe the machine.
     */
    public static int resolveThreadCount(int requested) {
        int automatic = automaticThreadCount();
        if (requested <= 0) {
            return automatic;
        }
        return Math.max(1, Math.min(requested, automatic));
    }

    /** Applies the configuration and creates the worker pool. Safe to call more than once. */
    public static void initialize(MultiCoreConfig config) {
        synchronized (LOCK) {
            shutdownLocked();

            int cores = logicalCores();

            if (!config.enabled) {
                LOGGER.info("MultiCore is disabled in the config; {} logical CPU cores detected, keeping Minecraft defaults", cores);
                return;
            }

            int threads = resolveThreadCount(config.workerThreads);
            MeshWorkerPool pool = MeshWorkerPool.create(threads);

            if (pool == null) {
                LOGGER.warn("MultiCore could not create its worker pool; keeping Minecraft defaults");
                return;
            }

            workerPool = pool;
            LOGGER.info("MultiCore detected {} logical CPU cores and is using {} worker threads for chunk meshing", cores, threads);
        }
    }

    /**
     * The executor Minecraft should use for chunk section meshing jobs. Falls back to the vanilla
     * background executor whenever MultiCore has no pool available, so the game always keeps working.
     */
    public static TracingExecutor meshExecutor() {
        MeshWorkerPool pool = workerPool;
        if (pool != null) {
            return pool.executor();
        }
        return Util.backgroundExecutor();
    }

    /** Stops the worker threads. Called when the client shuts down. */
    public static void shutdown() {
        synchronized (LOCK) {
            shutdownLocked();
        }
    }

    private static void shutdownLocked() {
        MeshWorkerPool pool = workerPool;
        workerPool = null;

        if (pool != null) {
            pool.close();
            LOGGER.info("MultiCore worker threads stopped");
        }
    }
}
