package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

// Connector/Mojmap 版：Yarn getBurnChance(WorldView, BlockPos) 对应 Mojmap getIgniteOdds(LevelReader, BlockPos)。
@Pseudo
@Mixin(targets = "net.minecraft.world.level.block.FireBlock", remap = false)
public interface BoughFireBlockAccessorConnectorMixin {
    @Invoker(value = "getIgniteOdds", remap = false)
    int ssca$burnChance(WorldView world, BlockPos pos);
}
