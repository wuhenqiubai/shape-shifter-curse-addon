package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.jackcooper.shapeShifterCurseAddon.client.FrozenAnimationDrivers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

@Mixin(value = GeoModel.class,remap = false)
public abstract class FrozenGeoPlaybackMixin {
    @ModifyVariable(method = "applyMolangQueries",at = @At("HEAD"),argsOnly = true)
    private double ssca$resumeMolangTime(double time) { return FrozenAnimationDrivers.animationTime(time); }
    @SuppressWarnings("unchecked")
    @WrapMethod(method = "handleAnimations")
    private void ssca$pauseControllers(GeoAnimatable animatable, long instanceId, AnimationState<GeoAnimatable> animationState, float partialTick, Operation<Void> original) {
        if (!FrozenAnimationDrivers.holdGeo((GeoModel<GeoAnimatable>) (Object) this, animatable, instanceId, animationState))
            original.call(animatable, instanceId, animationState, partialTick);
    }
}
