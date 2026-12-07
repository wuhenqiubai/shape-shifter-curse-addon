package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.minecraft.network.ClientConnection;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露服务端网络 handler 的连接对象（1.21.1 中位于 ServerCommonNetworkHandler）。
 */
@Mixin(ServerCommonNetworkHandler.class)
public interface ServerPlayNetworkHandlerAccessor {
    @Accessor("connection")
    ClientConnection getConnection();
}
