package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.forms.FormEyeHeightAccess;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.ability.OrcafisIncubation;
import net.jackcooper.shapeShifterCurseAddon.forms.OrcafisBabyForm;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 构造期标记：Entity 构造时算眼高，此时组件尚未就绪。眼高注入在 FormEyeHeightEntityMixin。 */
@Mixin(PlayerEntity.class)
public abstract class FormEyeHeightMixin implements FormEyeHeightAccess {
    @Unique private boolean ssca$eyeProfileReady;

    @Override public boolean ssca$eyeProfileReady() { return ssca$eyeProfileReady; }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ssca$markEyeProfileReady(CallbackInfo ci) { ssca$eyeProfileReady = true; }

    // 1.21.1 的 getDimensions 为 final，基础碰撞箱改由 getBaseDimensions 提供。
    @ModifyReturnValue(method = "getBaseDimensions", at = @At("RETURN"))
    private EntityDimensions ssca$orcafisDimensions(EntityDimensions original, EntityPose pose) {
        if (!ssca$eyeProfileReady) return original;
        PlayerEntity player = (PlayerEntity)(Object) this;
        if (OrcafisIncubation.active(player)) return OrcafisIncubation.KEY.get(player).dimensions();
        return OrcafisBabyForm.is(player) && !player.hasStatusEffect(SscAddon.entry(SscAddon.MIST_FORM))
                ? OrcafisBabyForm.dimensions(pose, original) : original;
    }
}
