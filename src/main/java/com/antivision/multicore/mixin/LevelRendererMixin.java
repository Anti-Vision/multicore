package com.antivision.multicore.mixin;

import net.minecraft.TracingExecutor;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.util.Util;

import com.antivision.multicore.MultiCore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Points Minecraft's chunk section meshing at the MultiCore worker pool.
 *
 * <p>{@code LevelRenderer.invalidateCompiledGeometry} is where the game builds its section renderer
 * and hands it an executor. Vanilla passes {@link Util#backgroundExecutor()}, a pool shared with
 * world generation, resource loading and every other background job in the game. Redirecting this
 * single call moves only the meshing jobs to the dedicated pool, and leaves the rest of the game's
 * threading untouched.</p>
 *
 * <p>The queue, buffer pool, upload path and every other part of the vanilla renderer keep working
 * exactly as before, so the only change is which threads execute the mesh compile jobs.</p>
 */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Redirect(
            method = "invalidateCompiledGeometry",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/Util;backgroundExecutor()Lnet/minecraft/TracingExecutor;"
            )
    )
    private TracingExecutor multicoreMeshExecutor() {
        return MultiCore.meshExecutor();
    }
}
