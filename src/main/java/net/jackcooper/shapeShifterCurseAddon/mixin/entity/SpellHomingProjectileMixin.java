package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughWeapons.Handling;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughWeapons.Shot;
import net.jackcooper.shapeShifterCurseAddon.ability.WindSpiritWindPressureManager;
import net.jackcooper.shapeShifterCurseAddon.anomaly.SpellAnomalyContext;
import net.jackcooper.shapeShifterCurseAddon.anomaly.SpellAnomalyHits;
import net.jackcooper.shapeShifterCurseAddon.entity.LightEaterEntity;
import net.jackcooper.shapeShifterCurseAddon.entity.ReturningMoonEntity;
import net.jackcooper.shapeShifterCurseAddon.entity.SpellCurseMarkEntity;
import net.jackcooper.shapeShifterCurseAddon.entity.SpellFireBoltEntity;
import net.jackcooper.shapeShifterCurseAddon.entity.SpellFrostSpikeEntity;
import net.jackcooper.shapeShifterCurseAddon.entity.SpellMoonlightArrowEntity;
import net.jackcooper.shapeShifterCurseAddon.spell.AllaySpellLink;
import net.jackcooper.shapeShifterCurseAddon.spell.BatSpellLink;
import net.jackcooper.shapeShifterCurseAddon.spell.CourtSpellLink;
import net.jackcooper.shapeShifterCurseAddon.spell.FormSpellStyle;
import net.jackcooper.shapeShifterCurseAddon.spell.SpiderSpellLink;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/** 投射物携带发射时的武器姿态和法术来源，追踪目标与飞行速度由服务端权威结算。 */
@Mixin(ProjectileEntity.class)
public abstract class SpellHomingProjectileMixin implements Shot, FormSpellStyle.HomingProjectile,
        SpiderSpellLink.WebProjectile, AllaySpellLink.ProjectileData, BatSpellLink.ProjectileData,
        CourtSpellLink.ProjectileData, SpellAnomalyHits.ProjectileData {
    @Unique private Handling ssca$handling = Handling.ORDINARY;
    @Unique private SpellAnomalyContext ssca$anomaly;

    @Override public void ssca$setWeaponHandling(Handling handling) { ssca$handling = handling; }
    @Override public Handling ssca$weaponHandling() { return ssca$handling; }
    @Override public SpellAnomalyContext ssca$anomaly() { return ssca$anomaly; }
    @Override public void ssca$anomaly(SpellAnomalyContext context) { ssca$anomaly = context; }

    @Unique private CourtSpellLink.Cast ssca$court;
    @Unique private BatSpellLink.Cast ssca$bat;
    @Unique private AllaySpellLink.Cast ssca$allay;
    @Unique private final SpiderSpellLink.Impact ssca$weave = new SpiderSpellLink.Impact();

    @Override public AllaySpellLink.Cast ssca$allay() { return ssca$allay; }
    @Override public void ssca$allay(AllaySpellLink.Cast cast) { ssca$allay = cast; }
    @Override public SpiderSpellLink.Impact ssca$weave() { return ssca$weave; }
    @Override public CourtSpellLink.Cast ssca$court() { return ssca$court; }
    @Override public void ssca$court(CourtSpellLink.Cast cast) { ssca$court = cast; }
    @Override public BatSpellLink.Cast ssca$bat() { return ssca$bat; }
    @Override public void ssca$bat(BatSpellLink.Cast cast) { ssca$bat = cast; }

    // ProjectileEntity 是抽象类且不重写 initDataTracker，无法在 DataTracker.Builder 阶段注册追踪数据；
    // 转向/匀速由服务端权威结算，客户端仅按速度包回放，因此这里用实例字段代替追踪数据。
    @Unique private int ssca$targetId = -1;
    @Unique private float ssca$flightSpeed = 1F;
    @Unique private float ssca$launchSpeed;
    @Unique private UUID ssca$target;
    @Unique private Vec3d ssca$previous;
    @Unique private double ssca$remaining;

    @Unique private static boolean ssca$linear(ProjectileEntity entity) {
        return entity instanceof SpellFireBoltEntity
                || entity instanceof ReturningMoonEntity
                || entity instanceof LightEaterEntity
                || entity instanceof SpellFrostSpikeEntity
                || entity instanceof SpellMoonlightArrowEntity
                || entity instanceof SpellCurseMarkEntity;
    }

    @Unique
    private void ssca$beginRange(ProjectileEntity self, double range) {
        ssca$remaining = range;
        ssca$previous = self.getPos();
        if (self instanceof SpellFireBoltEntity bolt) bolt.setTrailLimit(ssca$previous, range);
    }

    @Override public void ssca$flight(double speedMultiplier, double maximumRange) {
        var self = (ProjectileEntity) (Object) this;
        if (self.getWorld().isClient || ssca$previous != null) return;
        ssca$flightSpeed = (float) speedMultiplier;
        self.setVelocity(self.getVelocity().multiply(speedMultiplier));
        ssca$launchSpeed = (float) self.getVelocity().length();
        ssca$beginRange(self, maximumRange);
    }

    @Override public double ssca$flightSpeedMultiplier() {
        return ssca$flightSpeed;
    }

    @Override public void ssca$syncFlightVelocity() {
        var self = (ProjectileEntity) (Object) this;
        if (ssca$flightSpeedMultiplier() == 1 || !ssca$linear(self)) return;
        double speed = ssca$launchSpeed;
        if (speed > 0 && self.getVelocity().lengthSquared() > 1e-12)
            self.setVelocity(self.getVelocity().normalize().multiply(speed));
    }

    @Override public void ssca$home(LivingEntity target, double range) {
        var self = (ProjectileEntity) (Object) this;
        if (ssca$previous == null) ssca$beginRange(self, range);
        ssca$target = target.getUuid();
        ssca$targetId = target.getId();
    }

    @Override public void ssca$redirect(LivingEntity target) {
        ssca$target = target.getUuid();
        ssca$targetId = target.getId();
    }

    @Override public boolean ssca$isHoming() {
        return ssca$targetId >= 0;
    }

    @Override public boolean ssca$hasRangeLimit() {
        return ssca$previous != null;
    }

    @Override public Vec3d ssca$guidedVelocity(Vec3d ordinary) {
        var self = (ProjectileEntity) (Object) this;
        var entity = self.getWorld().getEntityById(ssca$targetId);
        if (entity instanceof LivingEntity target && target.isAlive()) {
            Vec3d delta = target.getBoundingBox().getCenter().subtract(self.getPos());
            if (delta.lengthSquared() >= 1e-8) ordinary = delta.normalize().multiply(ordinary.length());
        }
        if (!self.getWorld().isClient && ssca$previous != null && ordinary.length() > ssca$remaining)
            ordinary = ordinary.normalize().multiply(Math.max(0, ssca$remaining));
        return ordinary;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void ssca$tick(CallbackInfo ci) {
        var self = (ProjectileEntity) (Object) this;
        ssca$updateFlight(self);
        WindSpiritWindPressureManager.tryApplySlow(self);
    }

    @Unique
    private void ssca$updateFlight(ProjectileEntity self) {
        // 折返后只追踪施法者，去程的锁敌和射程不再截断回程。
        if (self instanceof ReturningMoonEntity moon && moon.isReturning()) return;
        // 速度包按原版量化且限幅；匀速法术从同步快照恢复真实速度，不让高速配置在客机变慢。
        if (self.getWorld().isClient) ssca$syncFlightVelocity();
        if (!self.getWorld().isClient && ssca$previous != null) {
            ssca$remaining -= self.getPos().distanceTo(ssca$previous);
            ssca$previous = self.getPos();
            if (ssca$remaining <= 1e-7) { self.discard(); return; }
            var entity = ssca$target == null ? null : ((ServerWorld) self.getWorld()).getEntity(ssca$target);
            if (entity instanceof LivingEntity target && self.getOwner() instanceof ServerPlayerEntity owner
                    && FormSpellStyle.legalTarget(owner, target)) ssca$targetId = target.getId();
            else { ssca$target = null; ssca$targetId = -1; }
        }
        if (!ssca$isHoming() && ssca$previous == null) return;
        Vec3d velocity = ssca$isHoming() ? ssca$guidedVelocity(self.getVelocity()) : self.getVelocity();
        // 临近射程终点只走剩余距离，避免高速弹体多飞一整tick。
        if (!self.getWorld().isClient && ssca$previous != null && velocity.length() > ssca$remaining)
            velocity = velocity.normalize().multiply(ssca$remaining);
        self.setVelocity(velocity);
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        self.setYaw((float) Math.toDegrees(Math.atan2(-velocity.x, velocity.z)));
        self.setPitch((float) Math.toDegrees(Math.atan2(-velocity.y, horizontal)));
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void ssca$write(NbtCompound nbt, CallbackInfo ci) {
        if (ssca$handling == Handling.FERAL) nbt.putBoolean("SSCA.BoughFeralShot", true);
        if (ssca$handling == Handling.UPRIGHT) nbt.putBoolean("SSCA.BoughBlessedShot", true);
        ssca$weave.write(nbt);
        if (ssca$allay != null) nbt.put("SscaAllayLink", ssca$allay.write());
        if (ssca$bat != null) nbt.put("SscaBatLink", ssca$bat.write());
        if (ssca$court != null) nbt.put("SscaCourtLink", ssca$court.write());
        if (ssca$previous != null) {
            var self = (ProjectileEntity) (Object) this;
            // 本tick移动在super.tick之后发生，存档时也要结清，防反复卸载区块延长射程。
            nbt.putDouble("SscaHomingRemaining", Math.max(0, ssca$remaining - self.getPos().distanceTo(ssca$previous)));
            nbt.putFloat("SscaFlightSpeed", ssca$flightSpeed);
            nbt.putFloat("SscaLaunchSpeed", ssca$launchSpeed);
            if (ssca$target != null) nbt.putUuid("SscaHomingTarget", ssca$target);
        }
        if (ssca$anomaly != null) nbt.put("SscaSpellAnomaly", ssca$anomaly.write());
    }

    @Inject(method = "onEntityHit", at = @At("HEAD"))
    private void ssca$hit(EntityHitResult hit, CallbackInfo ci) {
        var self = (ProjectileEntity) (Object) this;
        if (!self.getWorld().isClient) ssca$weave.direct();
        if (!self.getWorld().isClient && hit.getEntity().getUuid().equals(ssca$target)) {
            // 穿刺弹命中锁定目标后继续向前，不能回头追逐已命中的同一个目标。
            ssca$target = null;
            ssca$targetId = -1;
        }
    }

    @Inject(method = "setOwner", at = @At("TAIL"))
    private void ssca$bindCast(Entity owner, CallbackInfo ci) {
        FormSpellStyle.bindWeaving(owner, ssca$weave);
        var court = CourtSpellLink.current();
        if (owner != null && court != null && owner.getUuid().equals(court.owner)) ssca$court = court;
        var cast = BatSpellLink.current();
        if (owner != null && cast != null && owner.getUuid().equals(cast.owner)) ssca$bat = cast;
        var context = SpellAnomalyHits.current();
        if (context != null && owner != null && context.casterUUID().equals(owner.getUuid())) {
            ssca$anomaly = context;
        }
    }

    @Inject(method = "onBlockHit", at = @At("HEAD"))
    private void ssca$ground(BlockHitResult hit, CallbackInfo ci) {
        var self = (ProjectileEntity) (Object) this;
        if (self.getOwner() instanceof ServerPlayerEntity caster && caster.getWorld() == self.getWorld())
            ssca$weave.ground(caster, hit);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void ssca$read(NbtCompound nbt, CallbackInfo ci) {
        var self = (ProjectileEntity) (Object) this;
        if (nbt.getBoolean("SSCA.BoughFeralShot")) ssca$handling = Handling.FERAL;
        else if (nbt.getBoolean("SSCA.BoughBlessedShot")) ssca$handling = Handling.UPRIGHT;
        else ssca$handling = Handling.ORDINARY;
        ssca$weave.read(nbt);
        ssca$allay = nbt.contains("SscaAllayLink")
                ? AllaySpellLink.Cast.read(nbt.getCompound("SscaAllayLink"), self.getWorld().getRegistryManager()) : null;
        ssca$bat = nbt.contains("SscaBatLink")
                ? BatSpellLink.Cast.read(nbt.getCompound("SscaBatLink"), self.getWorld().getRegistryManager()) : null;
        ssca$court = nbt.contains("SscaCourtLink")
                ? CourtSpellLink.Cast.read(nbt.getCompound("SscaCourtLink")) : null;
        if (nbt.contains("SscaHomingRemaining")) {
            double remaining = nbt.getDouble("SscaHomingRemaining");
            ssca$beginRange(self, Double.isFinite(remaining) ? Math.max(0, remaining) : 0);
            ssca$target = nbt.containsUuid("SscaHomingTarget") ? nbt.getUuid("SscaHomingTarget") : null;
            float factor = nbt.contains("SscaFlightSpeed") ? nbt.getFloat("SscaFlightSpeed") : 1;
            float launch = nbt.getFloat("SscaLaunchSpeed");
            ssca$flightSpeed = Float.isFinite(factor) && factor >= 1 && factor <= 5 ? factor : 1;
            ssca$launchSpeed = Float.isFinite(launch) && launch >= 0 ? launch : 0;
        }
        ssca$anomaly = nbt.contains("SscaSpellAnomaly", NbtElement.COMPOUND_TYPE)
                ? SpellAnomalyContext.read(nbt.getCompound("SscaSpellAnomaly")) : null;
    }
}
