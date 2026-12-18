package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.UUID;

// Connector/Mojmap 版：字段 ownerUUID、方法 canHitEntity。
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.projectile.Projectile", remap = false)
public interface BoughProjectileAccessorConnectorMixin {
    @Accessor(value = "ownerUUID", remap = false)
    UUID ssca$getShooterUuid();

    @Invoker(value = "canHitEntity", remap = false)
    boolean ssca$canHit(Entity target);
}
