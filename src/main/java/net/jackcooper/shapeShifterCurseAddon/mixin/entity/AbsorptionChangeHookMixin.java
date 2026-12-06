package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.ability.ParasiticAbsorptionAccess;
import net.jackcooper.shapeShifterCurseAddon.spell.FrostArmorAccess;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 吸收值变化时驱动霜甲/寄生吸收状态。1.21.1 的 setAbsorptionAmount 在 LivingEntity 上且为 final。
 */
@Mixin(LivingEntity.class)
abstract class AbsorptionChangeHookMixin {
    @Inject(method = "setAbsorptionAmount", at = @At("HEAD"))
    private void ssca$consumeFrostArmor(float amount, CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity self)) return;
        if (self instanceof ParasiticAbsorptionAccess access)
            access.ssca$parasiticAbsorption().onChanged(self, self.getAbsorptionAmount(), Math.max(0, amount));
        if (self instanceof FrostArmorAccess access && access.ssca$frostArmor() != null)
            access.ssca$frostArmor().onAbsorptionChanged(self.getAbsorptionAmount(), Math.max(0, amount));
    }
}
