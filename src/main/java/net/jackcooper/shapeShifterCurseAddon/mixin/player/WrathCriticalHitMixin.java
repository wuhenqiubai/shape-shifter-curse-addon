package net.jackcooper.shapeShifterCurseAddon.mixin.player;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.ability.MancianimaSunset;
import net.jackcooper.shapeShifterCurseAddon.spell.WrathMark;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntity.class)
abstract class WrathCriticalHitMixin {
    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/player/PlayerEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z"))
    private boolean ssca$wrathPreventsCritical(PlayerEntity player, RegistryEntry<StatusEffect> effect, Operation<Boolean> original) {
        return original.call(player, effect) || effect == StatusEffects.BLINDNESS
                && (player.hasStatusEffect(SscAddon.entry(SscAddon.SAND_BLIND)) || WrathMark.isActive(player)
                        || MancianimaSunset.isActive(player));
    }
}
