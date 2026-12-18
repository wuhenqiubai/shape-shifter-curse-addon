package net.jackcooper.shapeShifterCurseAddon.ability;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.jackcooper.shapeShifterCurseAddon.entity.*;
import net.jackcooper.shapeShifterCurseAddon.network.ChannelPackets;
import net.jackcooper.shapeShifterCurseAddon.spell.FormSpellStyle;
import net.jackcooper.shapeShifterCurseAddon.util.WhitelistUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.List;

final class WindWallReflection {
    private WindWallReflection() {}

    static boolean bounce(ServerWorld world, List<WindFields.Field> fields, ProjectileEntity shot) {
        Vec3d v = BoughProjectileParry.barrierStep(shot);
        double a = v.horizontalLengthSquared();
        if (a < 1e-9) return false;
        WindFields.Field first = null;
        double nearest = Double.POSITIVE_INFINITY;
        Vec3d start = shot.getPos();
        for (var f : fields) {
            if (!f.wall) continue;
            // 扫过有限高的圆柱侧面，检查两根，允许高速飞行物在一刻内穿过整个直径。
            double dx = start.x - f.pos.x, dz = start.z - f.pos.z;
            double b = dx*v.x + dz*v.z;
            double det = b*b - a*(dx*dx + dz*dz - f.radius*f.radius);
            if (det <= 0) continue;
            double root = Math.sqrt(det);
            double t = (-b-root)/a;
            if (!contact(f, start, v, t)) t = (-b+root)/a;
            if (!contact(f, start, v, t) || t >= nearest) continue;
            if (!(shot.getOwner() instanceof LivingEntity source) || source == f.owner
                    || WhitelistUtils.isProtected(f.owner, source)) continue;
            first = f;
            nearest = t;
        }
        if (first == null) return false;
        Vec3d hit = start.add(v.multiply(nearest));
        if (!BoughProjectileParry.clearFlight(world, shot, hit)) return false;
        LivingEntity sender = (LivingEntity) shot.getOwner();
        Vec3d out = v.negate();
        shot.setPosition(hit.add(out.normalize().multiply(.025)));
        // 三叉戟保留原物品与忠诚归属，其余攻击转交施法者，以免继续追踪原目标。
        if (!(shot instanceof TridentEntity)) shot.setOwner(first.owner);
        if (shot instanceof FoxFireballEntity fire) fire.setDirection(out);
        else if (shot instanceof ThrownWaterSpearEntity spear) spear.setDirection(out);
        else if (shot instanceof FrostThornEntity thorn) thorn.redirect(out);
        else shot.setVelocity(out);
        if (shot instanceof GuardianFoxfireEntity flame) flame.redirect(sender);
        if (shot instanceof LunarSpiritBoltEntity bolt) bolt.setTargetEntity(sender);
        if (shot instanceof FrostBallEntity frost) frost.setTrackingTarget(sender);
        if (shot instanceof FormSpellStyle.HomingProjectile guided && guided.ssca$isHoming()) guided.ssca$redirect(sender);
        shot.velocityModified = true;
        shot.velocityDirty = true;
        for (var player : PlayerLookup.around(world, hit, 48)) {
            if (!ServerPlayNetworking.canSend(player, WindFields.REBOUND)) continue;
            var buf = PacketByteBufs.create();
            buf.writeIdentifier(world.getRegistryKey().getValue());
            buf.writeDouble(hit.x).writeDouble(hit.y).writeDouble(hit.z);
            buf.writeFloat((float)out.x).writeFloat((float)out.y).writeFloat((float)out.z);
            ChannelPackets.send(player, WindFields.REBOUND, buf);
        }
        return true;
    }

    private static boolean contact(WindFields.Field f, Vec3d start, Vec3d v, double t) {
        if (t < 0 || t > 1) return false;
        double y = start.y + t*v.y - f.pos.y;
        return y >= 0 && y <= f.height;
    }
}
