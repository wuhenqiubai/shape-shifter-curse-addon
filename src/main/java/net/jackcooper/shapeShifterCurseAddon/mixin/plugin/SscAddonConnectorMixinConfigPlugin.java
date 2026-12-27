package net.jackcooper.shapeShifterCurseAddon.mixin.plugin;

import net.jackcooper.shapeShifterCurseAddon.compat.ConnectorCompat;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

// ssc_addon_connector.mixins.json 专用门禁：整份配置只在 Connector 运行期生效。
// @Pseudo 只能跳过目标类缺失的 mixin，挡不住 SSC/GeckoLib 这类两端都存在的类，
// 所以 Fabric 端必须在 apply 之前就整份拒绝。
public class SscAddonConnectorMixinConfigPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return ConnectorCompat.isConnector();
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
