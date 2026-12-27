package net.jackcooper.shapeShifterCurseAddon.mixin.player;

import net.jackcooper.shapeShifterCurseAddon.block.OrcafisBedBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.21.1 的重生点解析已迁移至 ServerPlayerEntity#findRespawnPosition。 */
@Mixin(ServerPlayerEntity.class)
abstract class OrcafisBedRespawnMixin {
    @Inject(method = "getRespawnTarget(ZLnet/minecraft/world/TeleportTarget$PostDimensionTransition;)Lnet/minecraft/world/TeleportTarget;",
            at = @At("HEAD"), cancellable = true)
    private void ssca$orcafisBedSpawn(boolean alive, TeleportTarget.PostDimensionTransition post,
                                      CallbackInfoReturnable<TeleportTarget> cir) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        BlockPos pos = self.getSpawnPointPosition();
        if (pos == null) return;
        ServerWorld world = self.getServer().getWorld(self.getSpawnPointDimension());
        if (world == null || !(world.getBlockState(pos).getBlock() instanceof OrcafisBedBlock)
                || !BedBlock.isBedWorking(world)) return;
        var wake = OrcafisBedBlock.wakeUpPosition(world, pos);
        if (wake.isEmpty()) return;
        Vec3d target = wake.get();
        Vec3d toward = Vec3d.ofBottomCenter(pos).subtract(target).normalize();
        float yaw = (float) MathHelper.wrapDegrees(MathHelper.atan2(toward.z, toward.x) * 180.0F / (float) Math.PI - 90.0);
        cir.setReturnValue(new TeleportTarget(world, target, Vec3d.ZERO, yaw, 0.0F, post));
    }
}
