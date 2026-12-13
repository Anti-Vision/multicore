package com.antivision.multicore;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.TracingExecutor;

/**
 * A small, dedicated worker pool for chunk meshing jobs.
 *
 * <p>Minecraft's meshing jobs are plain {@link Runnable}s that are submitted from the render thread
 * and re-submitted by themselves when more work is queued, so a work steeling pool with a fixed
 * number of threads fits well. Threads are created lazily and are daemon threads, so an idle pool
 * costs nothing and can never keep the game process alive.</p>
 */
final class MeshWorkerPool implements AutoCloseable {
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 3L;

    private final ForkJoinPool pool;
    private final TracingExecutor executor;

    private MeshWorkerPool(int threads) {
        AtomicInteger index = new AtomicInteger(1);

        // The override only matters once the client is closing: meshing jobs that were already
        // running try to re-queue themselves, and dropping that work while the game is shutting
        // down is correct, while throwing would raise a spurious crash report.
        this.pool = new ForkJoinPool(
                threads,
                forkJoinPool -> {
                    ForkJoinWorkerThread thread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(forkJoinPool);
                    thread.setName("MultiCore-Mesh-" + index.getAndIncrement());
                    thread.setDaemon(true);
                    return thread;
                },
                (thread, throwable) -> MultiCore.LOGGER.error("Chunk meshing worker {} failed", thread.getName(), throwable),
                true) {
            @Override
            public void execute(Runnable task) {
                if (isShutdown()) {
                    return;
                }
                try {
                    super.execute(task);
                } catch (RejectedExecutionException ignored) {
                    // Shutdown raced this submission; the client is closing, so drop the job.
                }
            }
        };

        this.executor = new TracingExecutor(this.pool);
    }

    /** Creates the pool, or returns {@code null} if it could not be created for any reason. */
    static MeshWorkerPool create(int threads) {
        if (threads < 1) {
            return null;
        }

        try {
            return new MeshWorkerPool(threads);
        } catch (RuntimeException e) {
            MultiCore.LOGGER.error("Failed to create {} worker threads", threads, e);
            return null;
        }
    }

    TracingExecutor executor() {
        return executor;
    }

    /** Queues a task, reporting {@code false} instead of throwing once the pool is shutting down. */
    boolean tryExecute(Runnable task) {
        if (pool.isShutdown()) {
            return false;
        }

        try {
            pool.execute(task);
            return true;
        } catch (RejectedExecutionException e) {
            return false;
        }
    }

    @Override
    public void close() {
        if (pool.isShutdown()) {
            return;
        }

        // Graceful first: queued meshing jobs finish, nothing is interrupted halfway through a mesh.
        pool.shutdown();

        try {
            if (!pool.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
