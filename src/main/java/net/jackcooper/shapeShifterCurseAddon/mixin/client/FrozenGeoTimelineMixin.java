package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import net.jackcooper.shapeShifterCurseAddon.client.FrozenAnimationDrivers;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationProcessor;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
@Mixin(value = AnimationProcessor.class,remap = false)
public abstract class FrozenGeoTimelineMixin {
    @WrapMethod(method = "tickAnimation")
    private void ssca$resumePlayhead(GeoAnimatable animatable,GeoModel<GeoAnimatable> model,
            AnimatableManager<GeoAnimatable> manager,double time,AnimationState<GeoAnimatable> state,
            boolean crash,Operation<Void> original) {
        double playhead = FrozenAnimationDrivers.geoTime(manager,time);
        state.animationTick = playhead;
        original.call(animatable,model,manager,playhead,state,crash);
    }
}
