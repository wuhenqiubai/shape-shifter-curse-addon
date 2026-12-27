package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.util.Knockback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(Explosion.class)
abstract class OrcafisBlastKnockbackMixin {
    // 1.21.1 将爆炸击退直接写入实体速度与客户端预测表，不再经过 ProtectionEnchantment。
    @WrapOperation(method = "collectBlocksAndDamageEntities",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V"))
    private void ssca$ignoreBlastImpulse(Entity target, Vec3d velocity, Operation<Void> original) {
        if (!Knockback.immune(target)) original.call(target, velocity);
    }

    @WrapOperation(method = "collectBlocksAndDamageEntities",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object ssca$removeClientBlastImpulse(Map<PlayerEntity, Vec3d> affected, Object key, Object value,
                                                 Operation<Object> original) {
        return original.call(affected, key, key instanceof Entity entity && Knockback.immune(entity) ? Vec3d.ZERO : value);
    }
}
