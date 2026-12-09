package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

// 仅 Connector/Mojmap 运行期由插件 getMixins() 动态加载，不进 mixin 配置（避免 AP 按 Yarn 校验 Mojmap 名）。
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.projectile.ThrowableProjectile")
public interface ThrownEntityGravityAccessorConnectorMixin {
    @Invoker(value = "getDefaultGravity", remap = false)
    double ssca$gravity();
}
