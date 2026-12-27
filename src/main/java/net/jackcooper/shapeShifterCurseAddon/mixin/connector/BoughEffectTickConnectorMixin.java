package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughEffectLayers;
import net.jackcooper.shapeShifterCurseAddon.ability.snowfox.SnowRangedSkills;
import net.jackcooper.shapeShifterCurseAddon.effect.SpellPoison;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Connector/Mojmap 版：主配置 StatusEffectSourceMixin 的 upgrade FIELD 注入无法被 patch audit 自动转换，
// 这里用 Mojmap 目标补齐升级来源复制；其余效果来源逻辑仍由 StatusEffectSourceMixin 提供。
@Pseudo
@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference", "InvalidInjectorMethodSignature"})
@Mixin(targets = "net.minecraft.world.effect.MobEffectInstance", remap = false)
abstract class BoughEffectTickConnectorMixin {
    @Inject(method = "update", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
		target = "Lnet/minecraft/world/effect/MobEffectInstance;duration:I"))
    private void ssca$adoptWinningOrigin(StatusEffectInstance incoming, CallbackInfoReturnable<Boolean> cir) {
        StatusEffectInstance self = (StatusEffectInstance) (Object) this;
		((BoughEffectLayers.Origin) self).ssca$setAbilityEffect(BoughEffectLayers.isAbility(incoming));
		((SpellPoison) self).ssca$setPoisonCaster(((SpellPoison) incoming).ssca$getPoisonCaster());
		((SnowRangedSkills.FrostOwner) self).ssca$setFrostOwner(((SnowRangedSkills.FrostOwner) incoming).ssca$frostOwner());
    }
}
