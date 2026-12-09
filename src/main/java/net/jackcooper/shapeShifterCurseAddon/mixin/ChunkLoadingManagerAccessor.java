package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.minecraft.server.world.ServerChunkLoadingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerChunkLoadingManager.class)
public interface ChunkLoadingManagerAccessor {
    @Invoker("setViewDistance")
    void sscAddon$setViewDistance(int watchDistance);
}
