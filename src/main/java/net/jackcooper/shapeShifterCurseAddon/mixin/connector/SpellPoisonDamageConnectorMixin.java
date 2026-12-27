package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.effect.SpellPoison;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

// Connector/Mojmap 版：注解字符串用 Mojmap 描述，方法体仍按 Yarn 写（Connector 会重映射类常量）。
@Pseudo
@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference", "InvalidInjectorMethodSignature"})
@Mixin(targets = "net.minecraft.world.effect.PoisonMobEffect", remap = false)
abstract class SpellPoisonDamageConnectorMixin {
    @WrapOperation(method = "applyEffectTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean ssca$attributeSpellPoison(LivingEntity target, DamageSource source, float amount, Operation<Boolean> original) {
        if (!target.getWorld().isClient && target.getStatusEffect(StatusEffects.POISON) instanceof SpellPoison poison) {
            UUID owner = poison.ssca$getPoisonCaster();
            PlayerEntity player = owner == null ? null : target.getWorld().getPlayerByUuid(owner);
            if (player != null) source = new DamageSource(source.getTypeRegistryEntry(), null, player);
        }
        return original.call(target, source, amount);
    }
}
