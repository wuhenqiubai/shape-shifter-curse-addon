package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import net.jackcooper.shapeShifterCurseAddon.client.FrozenAnimationDrivers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AnimationStack.class,remap = false)
public abstract class FrozenPlayerAnimationStackMixin {
    @Inject(method = "tick",at = @At("HEAD"),cancellable = true)
    private void ssca$pausePlayback(CallbackInfo ci) {
        if (FrozenAnimationDrivers.paused((AnimationStack)(Object)this)) ci.cancel();
    }
    @ModifyVariable(method = "setupAnim",at = @At("HEAD"),argsOnly = true)
    private AnimationData ssca$pausePartialTick(AnimationData state) {
        state.setPartialTick(FrozenAnimationDrivers.partial((AnimationStack) (Object) this, state.getPartialTick()));
        return state;
    }
}
