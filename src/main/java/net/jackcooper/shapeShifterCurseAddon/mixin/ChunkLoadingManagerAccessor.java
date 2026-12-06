package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.minecraft.server.world.ServerChunkLoadingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 暴露 ServerChunkLoadingManager 的受保护视距设置（口袋维度压到 3，只加载房间周围小区块）。
 */
@Mixin(ServerChunkLoadingManager.class)
public interface ChunkLoadingManagerAccessor {
    @Invoker("setViewDistance")
    void sscAddon$setViewDistance(int watchDistance);
}
