package net.jackcooper.shapeShifterCurseAddon.compat.access;

import net.jackcooper.shapeShifterCurseAddon.mixin.ChunkLoadingManagerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.PocketTerrainWorkerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.ServerPlayNetworkHandlerAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.client.FrozenNativeStateAccessor;
import net.jackcooper.shapeShifterCurseAddon.mixin.connector.*;
import net.jackcooper.shapeShifterCurseAddon.mixin.entity.*;
import net.jackcooper.shapeShifterCurseAddon.mixin.render.PlayerEntityModelAccessor;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import net.minecraft.server.world.ServerChunkLoadingManager;
import net.minecraft.world.storage.RegionBasedStorage;
import net.minecraft.world.storage.StorageIoWorker;

import java.util.UUID;

/**
 * 访问器调度：Fabric 用原 @Accessor mixin，Connector 用 Mojmap 版（插件动态加载）。
 * 判断依据是运行期是否存在 Mojmap 类名，Fabric dev/prod 都走 Fabric 分支。
 */
public final class Accessors {
    // 只认 Sinytra Connector 自己的类（NeoForge/Kilt 环境也会带 FML 类，不能用它们判断）。
    private static final boolean CONNECTOR = detectConnector();

    private static boolean detectConnector() {
        try {
            Class.forName("org.sinytra.connector.ConnectorEarlyLoader", false, Accessors.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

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

    public static boolean thinArms(PlayerEntityModel model) {
        return CONNECTOR ? ((PlayerEntityModelAccessorConnectorMixin) model).ssca$hasThinArms()
            : ((PlayerEntityModelAccessor) model).ssca$hasThinArms();
    }

    private Accessors() {
    }
}
