package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughPotions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StatusEffectInstance.class)
abstract class BoughEffectTickMixin {
    // 1.21.1 把定期生效挪进了 update(...) 里的 applyUpdateEffect 调用；跳过该调用即"存而不发"。
    @WrapOperation(method = "update", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/effect/StatusEffect;applyUpdateEffect(Lnet/minecraft/entity/LivingEntity;I)Z"))
    private boolean ssca$storePulse(StatusEffect type, LivingEntity bearer, int amplifier, Operation<Boolean> original) {
        if (BoughPotions.dormant(bearer, type)) return true;
        return original.call(type, bearer, amplifier);
    }
}
