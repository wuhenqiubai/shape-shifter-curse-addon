package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughEffectLayers;
import net.jackcooper.shapeShifterCurseAddon.ability.snowfox.SnowRangedSkills;
import net.jackcooper.shapeShifterCurseAddon.effect.SpellPoison;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StatusEffectInstance.class)
abstract class StatusEffectOriginUpgradeMixin {
	// Upgrade can return true for a particle or icon change alone. Only a winning dose owns the layer.
	@Inject(method = "upgrade", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
		target = "Lnet/minecraft/entity/effect/StatusEffectInstance;duration:I"))
	private void ssca$adoptWinningOrigin(StatusEffectInstance incoming, CallbackInfoReturnable<Boolean> cir) {
		StatusEffectInstance self = (StatusEffectInstance) (Object) this;
		((BoughEffectLayers.Origin) self).ssca$setAbilityEffect(BoughEffectLayers.isAbility(incoming));
		((SpellPoison) self).ssca$setPoisonCaster(((SpellPoison) incoming).ssca$getPoisonCaster());
		((SnowRangedSkills.FrostOwner) self).ssca$setFrostOwner(((SnowRangedSkills.FrostOwner) incoming).ssca$frostOwner());
	}
}
