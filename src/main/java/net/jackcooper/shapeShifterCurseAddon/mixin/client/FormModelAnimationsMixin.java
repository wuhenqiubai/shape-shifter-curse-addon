package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import net.jackcooper.shapeShifterCurseAddon.client.BoughAnimation;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormAnimatable;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib 在 render 内先 handleAnimations 再 actuallyRender；bough 手写的骨骼姿态必须在动画应用之后重放一次。
 */
@Mixin(value = GeoModel.class, remap = false)
public abstract class FormModelAnimationsMixin {
    @Inject(method = "handleAnimations", at = @At("TAIL"))
    private void ssca$boughAfterAnimations(GeoAnimatable animatable, long instanceId,
                                           AnimationState<GeoAnimatable> animationState, float partialTick, CallbackInfo ci) {
        if (!((Object) this instanceof FormModel model)) return;
        if (!(animatable instanceof FormAnimatable form) || !(form.e instanceof PlayerEntity player)) return;
        BoughAnimation.applyAfterAnimations(model, player, partialTick);
    }
}
