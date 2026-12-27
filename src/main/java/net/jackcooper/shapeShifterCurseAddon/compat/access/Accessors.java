package net.jackcooper.shapeShifterCurseAddon.compat.access;

import net.jackcooper.shapeShifterCurseAddon.compat.ConnectorCompat;
import net.jackcooper.shapeShifterCurseAddon.mixin.ChunkLoadingManagerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.PocketTerrainWorkerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.ServerPlayNetworkHandlerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.client.FigurineAudioManagerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.client.FrozenNativeStateAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.connector.*;
import net.jackcooper.shapeShifterCurseAddon.mixin.entity.*;
import net.jackcooper.shapeShifterCurseAddon.mixin.player.PlayerMovementAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.render.PlayerEntityModelAccessor;
import net.minecraft.block.FireBlock;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.world.ServerChunkLoadingManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.storage.RegionBasedStorage;
import net.minecraft.world.storage.StorageIoWorker;

import java.util.UUID;

/**
 * 访问器调度：Fabric 用原 @Accessor mixin，Connector 用 Mojmap 版（ssc_addon_connector.mixins.json）。
 * 两条配置由同一个 isConnector() 判定放行，这里必须用同一结论——否则会去强转未应用的 mixin 类。
 */
public final class Accessors {
    // 与 mixin 插件共用同一个判定，避免两边结论不一致（Fabric 判定成 Connector 会去强转未应用的 mixin）。
    private static final boolean CONNECTOR = ConnectorCompat.isConnector();

    public static void setViewDistance(ServerChunkLoadingManager manager, int distance) {
        if (CONNECTOR) ((ChunkLoadingManagerAccessorConnectorMixin) manager).sscAddon$setViewDistance(distance);
        else ((ChunkLoadingManagerAccessor) manager).sscAddon$setViewDistance(distance);
    }

    public static RegionBasedStorage storage(StorageIoWorker worker) {
        return CONNECTOR ? ((PocketTerrainWorkerAccessorConnectorMixin) worker).sscAddon$getStorage()
            : ((PocketTerrainWorkerAccessor) worker).sscAddon$getStorage();
    }

    public static ClientConnection connection(ServerCommonNetworkHandler handler) {
        return CONNECTOR ? ((ServerPlayNetworkHandlerAccessorConnectorMixin) handler).getConnection()
            : ((ServerPlayNetworkHandlerAccessor) handler).getConnection();
    }

	public static int movePacketsCount(ServerPlayNetworkHandler handler) {
		return CONNECTOR ? ((PlayerMovementAccessorConnectorMixin) handler).ssca$getMovePacketsCount()
			: ((PlayerMovementAccessor) handler).ssca$getMovePacketsCount();
	}

	public static int requestedTeleportId(ServerPlayNetworkHandler handler) {
		return CONNECTOR ? ((PlayerMovementAccessorConnectorMixin) handler).ssca$getRequestedTeleportId()
			: ((PlayerMovementAccessor) handler).ssca$getRequestedTeleportId();
	}

    public static UUID pickupOwner(ItemEntity drop) {
        return CONNECTOR ? ((ItemPickupOwnerAccessorConnectorMixin) drop).ssca$getPickupOwner()
            : ((ItemPickupOwnerAccessor) drop).ssca$getPickupOwner();
    }

    public static boolean tryUseTotem(LivingEntity entity, DamageSource source) {
        return CONNECTOR ? ((LivingEntityTotemInvokerConnectorMixin) entity).sscAddon$tryUseTotem(source)
            : ((LivingEntityTotemInvoker) entity).sscAddon$tryUseTotem(source);
    }

    public static GoalSelector goalSelector(MobEntity mob) {
        return CONNECTOR ? ((MobEntityGoalAccessorConnectorMixin) mob).ssca$getGoalSelector()
            : ((MobEntityGoalAccessor) mob).ssca$getGoalSelector();
    }

    public static GoalSelector targetSelector(MobEntity mob) {
        return CONNECTOR ? ((MobEntityGoalAccessorConnectorMixin) mob).ssca$getTargetSelector()
            : ((MobEntityGoalAccessor) mob).ssca$getTargetSelector();
    }

    public static boolean embedded(PersistentProjectileEntity arrow) {
        return CONNECTOR ? ((PersistentProjectileGroundAccessorConnectorMixin) arrow).ssca$isEmbedded()
            : ((PersistentProjectileGroundAccessor) arrow).ssca$isEmbedded();
    }

    public static float dragInWater(PersistentProjectileEntity arrow) {
        return CONNECTOR ? ((PersistentProjectileGroundAccessorConnectorMixin) arrow).ssca$dragInWater()
            : ((PersistentProjectileGroundAccessor) arrow).ssca$dragInWater();
    }

    public static void setPierceLevel(PersistentProjectileEntity arrow, byte level) {
        if (CONNECTOR) ((PersistentProjectileGroundAccessorConnectorMixin) arrow).ssca$setPierceLevel(level);
        else ((PersistentProjectileGroundAccessor) arrow).ssca$setPierceLevel(level);
    }

    public static double gravity(ThrownEntity shot) {
        return CONNECTOR ? ((ThrownEntityGravityAccessorConnectorMixin) shot).ssca$gravity()
            : ((ThrownEntityGravityAccessor) shot).ssca$gravity();
    }

    public static void setUpdatedAt(AnimationState state, long value) {
        if (CONNECTOR) ((FrozenNativeStateAccessorConnectorMixin) state).ssca$updatedAt(value);
        else ((FrozenNativeStateAccessor) state).ssca$updatedAt(value);
    }

    public static void setTimeRunning(AnimationState state, long value) {
        if (CONNECTOR) ((FrozenNativeStateAccessorConnectorMixin) state).ssca$timeRunning(value);
        else ((FrozenNativeStateAccessor) state).ssca$timeRunning(value);
    }

    public static SoundSystem soundSystem(SoundManager manager) {
        return CONNECTOR ? ((FigurineAudioManagerAccessorConnectorMixin) manager).ssca$getSoundSystem()
            : ((FigurineAudioManagerAccessor) manager).ssca$getSoundSystem();
    }

    public static boolean thinArms(PlayerEntityModel model) {
        return CONNECTOR ? ((PlayerEntityModelAccessorConnectorMixin) model).ssca$hasThinArms()
            : ((PlayerEntityModelAccessor) model).ssca$hasThinArms();
    }

    public static void effectSetDuration(StatusEffectInstance effect, int duration) {
        if (CONNECTOR) ((BoughEffectInstanceAccessorConnectorMixin) (Object) effect).ssca$setDuration(duration);
        else ((BoughEffectInstanceAccessor) (Object) effect).ssca$setDuration(duration);
    }

    public static StatusEffectInstance effectHidden(StatusEffectInstance effect) {
        return CONNECTOR ? ((BoughEffectInstanceAccessorConnectorMixin) (Object) effect).ssca$hiddenEffect()
            : ((BoughEffectInstanceAccessor) (Object) effect).ssca$hiddenEffect();
    }

    public static void effectSetHidden(StatusEffectInstance effect, StatusEffectInstance hidden) {
        if (CONNECTOR) ((BoughEffectInstanceAccessorConnectorMixin) (Object) effect).ssca$setHiddenEffect(hidden);
        else ((BoughEffectInstanceAccessor) (Object) effect).ssca$setHiddenEffect(hidden);
    }

    public static void effectCopyFrom(StatusEffectInstance effect, StatusEffectInstance other) {
        if (CONNECTOR) ((BoughEffectInstanceAccessorConnectorMixin) (Object) effect).ssca$copyFrom(other);
        else ((BoughEffectInstanceAccessor) (Object) effect).ssca$copyFrom(other);
    }

    public static int burnChance(FireBlock block, WorldView world, BlockPos pos) {
        return CONNECTOR ? ((BoughFireBlockAccessorConnectorMixin) (Object) block).ssca$burnChance(world, pos)
            : ((BoughFireBlockAccessor) (Object) block).ssca$burnChance(world, pos);
    }

    public static UUID projectileOwnerUuid(ProjectileEntity projectile) {
        return CONNECTOR ? ((BoughProjectileAccessorConnectorMixin) (Object) projectile).ssca$getShooterUuid()
            : ((BoughProjectileAccessor) (Object) projectile).ssca$getShooterUuid();
    }

    public static boolean projectileCanHit(ProjectileEntity projectile, Entity target) {
        return CONNECTOR ? ((BoughProjectileAccessorConnectorMixin) (Object) projectile).ssca$canHit(target)
            : ((BoughProjectileAccessor) (Object) projectile).ssca$canHit(target);
    }

    private Accessors() {
    }
}
