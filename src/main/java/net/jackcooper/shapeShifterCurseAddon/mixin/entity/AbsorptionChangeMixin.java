package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughFoodAccess;
import net.jackcooper.shapeShifterCurseAddon.ability.ParasiticAbsorptionAccess;
import net.jackcooper.shapeShifterCurseAddon.spell.FrostArmorAccess;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * setAbsorptionAmount 是 LivingEntity 的 final 方法，Mixin 无法从 PlayerEntity 注入继承方法，
 * 因此两个吸收值钩子集中到声明类，再用 instanceof 限定为玩家。
 */
@Mixin(LivingEntity.class)
public abstract class AbsorptionChangeMixin {

    @Inject(method = "setAbsorptionAmount(F)V", at = @At("HEAD"))
    private void ssca$beforeAbsorptionChange(float amount, CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity self)) return;
        if (self instanceof ParasiticAbsorptionAccess access) {
            access.ssca$parasiticAbsorption().onChanged(self, self.getAbsorptionAmount(), Math.max(0, amount));
        }
        ((FrostArmorAccess) self).ssca$frostArmor()
                .onAbsorptionChanged(self.getAbsorptionAmount(), Math.max(0, amount));
    }

    @Inject(method = "setAbsorptionAmount(F)V", at = @At("TAIL"))
    private void ssca$afterAbsorptionChange(float amount, CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity self)) return;
        BoughFoodAccess wood = (BoughFoodAccess) self;
        float total = self.getAbsorptionAmount();
        if (total < wood.ssca$woodHearts()) wood.ssca$setWoodHearts(total);
    }
}
