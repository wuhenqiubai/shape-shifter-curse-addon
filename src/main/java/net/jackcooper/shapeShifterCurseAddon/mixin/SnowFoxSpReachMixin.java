package net.jackcooper.shapeShifterCurseAddon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.jackcooper.shapeShifterCurseAddon.compat.SnowFoxSpPerks;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 1.21.1 起交互距离由原版属性提供，不再依赖 ReachEntityAttributes。 */
@Mixin(PlayerEntity.class)
public abstract class SnowFoxSpReachMixin {
    @ModifyReturnValue(method = "getBlockInteractionRange", at = @At("RETURN"))
    private double ssca$elusivePawsBlockRange(double original) {
        return ssca$elusivePaws((PlayerEntity) (Object) this, original);
    }

    @ModifyReturnValue(method = "getEntityInteractionRange", at = @At("RETURN"))
    private double ssca$elusivePawsEntityRange(double original) {
        return ssca$elusivePaws((PlayerEntity) (Object) this, original);
    }

    private static double ssca$elusivePaws(PlayerEntity player, double original) {
        return SnowFoxSpPerks.hasElusivePaws(player) ? original * 1.5 : original;
    }
}
