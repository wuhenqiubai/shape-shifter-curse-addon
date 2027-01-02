package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.jackcooper.shapeShifterCurseAddon.compat.MoistureHudRules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Connector/Mojmap 版：注解用 Mojmap 名称，方法体仍按 Yarn 写（Connector 会重映射类常量）。
// NeoForge 21.1 把原版 HUD 的空气条从 renderStatusBars 拆成 Gui#renderAirLevel，
// Fabric 版 MoistureHudVisibilityMixin 的 renderStatusBars 注入在 Connector 下不适用。
// NeoForge 的 renderAirLevel 仅在 isEyeInFluid(WATER) 或 air < max 时绘制空气条，
// 美西螈系在陆地上满湿润度时（例如加湿器刚补满 air）空气条会消失，下一次缺水又出现，表现为 HUD 抖动；
// 这里把湿润度形态在满湿润度时也视为浸水，保持与 Fabric 版一致的常显。
@Pseudo
@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference", "InvalidInjectorMethodSignature"})
@Mixin(targets = "net.minecraft.client.gui.Gui", remap = false)
abstract class MoistureHudVisibilityConnectorMixin {
	@ModifyExpressionValue(method = "renderAirLevel", remap = false, at = @At(value = "INVOKE", remap = false,
		target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
	private boolean ssca$showFullMoisture(boolean submerged) {
		return submerged || MinecraftClient.getInstance().getCameraEntity() instanceof PlayerEntity player
			&& MoistureHudRules.requiresBar(player);
	}
}
