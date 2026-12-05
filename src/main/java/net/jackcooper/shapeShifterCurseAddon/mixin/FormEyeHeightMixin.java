package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.forms.FormEyeHeightAccess;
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
}
