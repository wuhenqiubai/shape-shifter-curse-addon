package net.jackcooper.shapeShifterCurseAddon.mixin.effect;

import io.github.apace100.apoli.power.factory.action.EntityActions;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughEffectLayers;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Consumer;

@Mixin(value = EntityActions.class, remap = false)
abstract class ApoliEffectCloudMixin {
    // Apoli Legacy spawn_effect_cloud passes its reusable data-pack templates directly into the cloud.
    @ModifyArg(method = "lambda$register$12", require = 0, at = @At(value = "INVOKE",
        target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"))
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Consumer ssca$copyCloudEffects(Consumer addToCloud) {
        return template -> addToCloud.accept(BoughEffectLayers.fromAbility(new StatusEffectInstance((StatusEffectInstance) template)));
    }
}
