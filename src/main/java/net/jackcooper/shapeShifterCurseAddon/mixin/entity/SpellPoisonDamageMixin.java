package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.effect.SpellPoison;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(targets = "net.minecraft.entity.effect.PoisonStatusEffect")
abstract class SpellPoisonDamageMixin {
    // NeoForge 把毒伤换成了 POISON_DAMAGE 数据源，magic() 调用点已不存在；
    // hurt 调用两端一致，改在调用点替换伤害来源。
    @WrapOperation(method = "applyUpdateEffect", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/LivingEntity;hurt(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
    private boolean ssca$attributeSpellPoison(LivingEntity target, DamageSource source, float amount, Operation<Boolean> original) {
        if (!target.getWorld().isClient && target.getStatusEffect(StatusEffects.POISON) instanceof SpellPoison poison) {
            UUID owner = poison.ssca$getPoisonCaster();
            PlayerEntity player = owner == null ? null : target.getWorld().getPlayerByUuid(owner);
            if (player != null) source = new DamageSource(source.getTypeRegistryEntry(), null, player);
        }
        return original.call(target, source, amount);
    }
}
