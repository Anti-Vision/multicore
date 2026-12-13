package com.antivision.multicore;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

/**
 * Client entrypoint. MultiCore has no server side at all, so everything happens here.
 */
public final class MultiCoreClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MultiCoreConfig config = MultiCoreConfig.load();
        MultiCore.initialize(config);

        // Stop the worker threads as soon as the client begins shutting down, before the renderer
        // and its chunk sections are torn down.
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> MultiCore.shutdown());
    }
}
