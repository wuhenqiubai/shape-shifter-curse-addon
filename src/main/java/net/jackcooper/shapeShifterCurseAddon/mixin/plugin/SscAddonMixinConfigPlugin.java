package net.jackcooper.shapeShifterCurseAddon.mixin.plugin;

import net.fabricmc.loader.api.FabricLoader;
import net.jackcooper.shapeShifterCurseAddon.compat.MixinSelection;
import net.onixary.shapeShifterCurseFabric.mixin.plugin.MixinConfigPlugin;
import net.onixary.shapeShifterCurseFabric.util.Accessory.AccessoryPriorityUtils;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;
import org.spongepowered.asm.util.Annotations;

import java.util.List;
import java.util.Set;

/**
 * 附属包 Mixin 条件加载 / 冲突自动让路插件（对应"mixin 冲突自动兼容"策略的 L3 层）。
 *
 * <p>提供两套「按 mod 是否加载决定要不要应用某个 mixin」的机制：</p>
 * <ul>
 *   <li><b>条件加载 {@code MixinSelection}</b>：某 mixin 依赖的可选 mod 没装时，直接跳过该 mixin，
 *       避免因目标类缺失而崩溃（等价于原版 SSC 的 requiredMods 机制）。</li>
 *   <li><b>自动让路 {@code MixinSelection}</b>：检测到某个「已知会和我们硬冲突」的 mod 时，
 *       主动跳过自己的 mixin 让对方生效，避免两边抢同一注入点互相破坏。</li>
 * </ul>
 *
 * <p><b>使用边界（重要）</b>：让路会让附属放弃这条 mixin 的功能，只用于「确实无法共存的硬冲突」。
 * 大多数情况应优先用 MixinExtras 的可组合注解（{@code @WrapOperation}/{@code @ModifyExpressionValue}）
 * 与其它 mod <b>共存</b>，而不是让路——附属现有 mixin 已普遍这么做，故本表初始为空。</p>
 *
 * <p><b>IronsSpellbooksAnimationMixin 的处理</b>：已登记条件加载（modId {@code irons_spellbooks}，
 * 据其 jar 内 {@code META-INF/mods.toml} 权威确认）——未装 Iron's Spellbooks 时更早、更明确地跳过。
 * 它同时保留 {@code @Pseudo} + 字符串 target（编译期附属无此 Forge 类，必须如此才能编译）：
 * {@code @Pseudo} 负责编译期、本插件的 mod 检测负责运行期，二者互补。Iron's Spellbooks 是 Forge mod，
 * 经 Sinytra Connector 加载时 Connector 会保留其 Forge modId，故 {@code isModLoaded("irons_spellbooks")} 可正确检测。</p>
 *
 * <p>未登记的 mixin 一律默认应用（{@link #shouldApplyMixin} 返回 {@code true}），
 * 因此本插件对现有全部 mixin 的行为零影响，只是预留了随时可用的扩展点。</p>
 */
public class SscAddonMixinConfigPlugin implements IMixinConfigPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger("ssc-addon-mixin");
    private static final String ACCESSORIES_VANILLA_CONSUMER =
            "net.jackcooper.shapeShifterCurseAddon.mixin.client.AccessoriesVanillaVertexConsumerMixin";
    private static final String SODIUM_WRITER = "net/caffeinemc/mods/sodium/api/vertex/buffer/VertexBufferWriter";

    // Connector 用 Mojmap 版访问器（动态加载，不写进 mixin 配置以免 AP 按 Yarn 校验）；Fabric 保留原 @Accessor。
    private static final List<String> CONNECTOR_ONLY = List.of(
        ".connector.ChunkLoadingManagerAccessorConnectorMixin",
        ".connector.PocketTerrainWorkerAccessorConnectorMixin",
        ".connector.ServerPlayNetworkHandlerAccessorConnectorMixin",
        ".connector.ItemPickupOwnerAccessorConnectorMixin",
        ".connector.LivingEntityTotemInvokerConnectorMixin",
        ".connector.MobEntityGoalAccessorConnectorMixin",
        ".connector.PersistentProjectileGroundAccessorConnectorMixin",
        ".connector.ThrownEntityGravityAccessorConnectorMixin",
        ".connector.PlayerEntityModelAccessorConnectorMixin",
        ".connector.FrozenFormRootBoneConnectorMixin",
        ".connector.FrozenNativeStateAccessorConnectorMixin",
        ".connector.SpellPoisonDamageConnectorMixin"
    );
    private static final List<String> FABRIC_ONLY = List.of(
        ".ChunkLoadingManagerAccessor",
        ".PocketTerrainWorkerAccessor",
        ".ServerPlayNetworkHandlerAccessor",
        ".ItemPickupOwnerAccessor",
        ".LivingEntityTotemInvoker",
        ".MobEntityGoalAccessor",
        ".PersistentProjectileGroundAccessor",
        ".ThrownEntityGravityAccessor",
        ".PlayerEntityModelAccessor",
        ".FrozenFormRootBoneMixin",
        ".FrozenNativeStateAccessor",
        ".SpellPoisonDamageMixin"
    );


    @Override
    public void onLoad(String mixinPackage) {
        LOGGER.info("SscAddonMixinConfigPlugin loaded for package {}", mixinPackage);
    }

    @Override
    public String getRefMapperConfig() {
        return null; // 沿用 mixins.json 里声明的编译期 refmap
    }

    /**
     * 直接复用 SSCU 的检测（FabricLoader + NeoForge ModList 双通道）。
     */
    private static boolean isConnectorLoaded() {
        try {
            return MixinConfigPlugin.isConnectorLoaded();
        } catch (Throwable ignored) {
            return isConnectorRuntime();
        }
    }

    /**
     * 兜底：只认 Sinytra Connector 自己的类。NeoForge/Kilt 等环境也可能提供 FML 类，
     * 不能拿 NeoForge 类判断 Connector。
     */
    private static boolean isConnectorRuntime() {
        try {
            Class.forName("org.sinytra.connector.ConnectorEarlyLoader", false, SscAddonMixinConfigPlugin.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean connectorRuntime = isConnectorLoaded() || isConnectorRuntime();
        for (String suffix : CONNECTOR_ONLY) {
            if (mixinClassName.endsWith(suffix)) return connectorRuntime;
        }
        for (String suffix : FABRIC_ONLY) {
            if (mixinClassName.endsWith(suffix)) return !connectorRuntime;
        }
        if (ACCESSORIES_VANILLA_CONSUMER.equals(mixinClassName)) {
            var loader = FabricLoader.getInstance();
            return loader.isModLoaded("accessories") && !loader.isModLoaded("connectormod")
                    && !loader.isModLoaded("sodium")
                    && getClass().getClassLoader().getResource(SODIUM_WRITER + ".class") == null;
        }
        return MixinSelection.select(mixinClassName, mod -> FabricLoader.getInstance().isModLoaded(mod),
            () -> AccessoryPriorityUtils.getHighestPriorityPlugin());
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        // 无需处理
    }

    @Override
    public List<String> getMixins() {
        if (!(isConnectorLoaded() || isConnectorRuntime())) return null;
        return List.of(
            "connector.ChunkLoadingManagerAccessorConnectorMixin",
            "connector.PocketTerrainWorkerAccessorConnectorMixin",
            "connector.ServerPlayNetworkHandlerAccessorConnectorMixin",
            "connector.ItemPickupOwnerAccessorConnectorMixin",
            "connector.LivingEntityTotemInvokerConnectorMixin",
            "connector.MobEntityGoalAccessorConnectorMixin",
            "connector.PersistentProjectileGroundAccessorConnectorMixin",
            "connector.ThrownEntityGravityAccessorConnectorMixin",
            "connector.PlayerEntityModelAccessorConnectorMixin",
            "connector.FrozenFormRootBoneConnectorMixin",
            "connector.FrozenNativeStateAccessorConnectorMixin",
            "connector.SpellPoisonDamageConnectorMixin"
        );
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // 无需处理
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!ACCESSORIES_VANILLA_CONSUMER.equals(mixinClassName)) return;
        // Fabric Accessories adds its Sodium interface and bridge even on vanilla clients.
        // Remove just that upstream mixin's bridge. The original VertexConsumer collects the same vertices.
        boolean removed = targetClass.methods.removeIf(method -> method.name.equals("push")
                && method.desc.equals("(Lorg/lwjgl/system/MemoryStack;JILnet/caffeinemc/mods/sodium/api/vertex/format/VertexFormatDescription;)V")
                && "io.wispforest.accessories.fabric.mixin.sodium.MPOATVConstructingVertexConsumerMixin_SodiumImpl"
                    .equals(Annotations.getValue(Annotations.getVisible(method, MixinMerged.class), "mixin")));
        if (removed) targetClass.interfaces.remove(SODIUM_WRITER);
    }
}
