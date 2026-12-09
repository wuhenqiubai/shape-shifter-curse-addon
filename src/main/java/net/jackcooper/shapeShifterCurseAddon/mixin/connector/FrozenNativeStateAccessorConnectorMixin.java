package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

// Connector 版：PAL 的 AnimationState 被重映射后字段是源码名，refmap 里的 intermediary 名失效。
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.AnimationState")
public interface FrozenNativeStateAccessorConnectorMixin {
    @Accessor(value = "lastTime", remap = false)
    void ssca$updatedAt(long value);

    @Accessor(value = "accumulatedTime", remap = false)
    void ssca$timeRunning(long value);
}
