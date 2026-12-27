package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.forms.FormEyeHeightAccess;
import net.jackcooper.shapeShifterCurseAddon.ability.OrcafisIncubation;
import net.jackcooper.shapeShifterCurseAddon.forms.FormEyeHeights;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs before Pehkui's LivingEntity#getEyeHeight multiplier, on both logical sides. */
@Mixin(Entity.class)
public abstract class FormEyeHeightEntityMixin {
    @Inject(method = "getEyeHeight(Lnet/minecraft/entity/EntityPose;)F", at = @At("RETURN"), cancellable = true)
    private void ssca$alignFormEyes(EntityPose pose, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof PlayerEntity player)) return;
        if (!((FormEyeHeightAccess) player).ssca$eyeProfileReady()) return;
        if (OrcafisIncubation.active(player)) {
            cir.setReturnValue(OrcafisIncubation.KEY.get(player).dimensions().height() * .64f);
            return;
        }
        cir.setReturnValue(FormEyeHeights.correct(player, pose, cir.getReturnValueF()));
    }
}
