package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

// 仅 Connector/Mojmap 运行期加载：Yarn 的 movePacketsCount/requestedTeleportId 在 Mojmap 中分别为
// receivedMovePacketCount/awaitingTeleport。
@Pseudo
@Mixin(targets = "net.minecraft.server.network.ServerGamePacketListenerImpl")
public interface PlayerMovementAccessorConnectorMixin {
	@Accessor(value = "receivedMovePacketCount", remap = false)
	int ssca$getMovePacketsCount();

	@Accessor(value = "awaitingTeleport", remap = false)
	int ssca$getRequestedTeleportId();
}
