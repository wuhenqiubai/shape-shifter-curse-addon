package net.jackcooper.shapeShifterCurseAddon.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.networking.BytePayload;

/**
 * 1.21 payload API 的旧式调用形状适配：底层载荷/编解码一律复用 SSCU 的 {@link BytePayload}，
 * 这里只负责通道注册与「Identifier + PacketByteBuf」的收发签名。
 */
public final class ChannelPackets {

	/** 旧式响应发送器（1.21 已删 PacketSender，仅保留兼容签名）。 */
	public interface ResponseSender {
		void sendPacket(Packet<?> packet);

        /**
         * 通道式回复：内部包成 BytePayload 后走 C2S。
         */
        default void sendPacket(Identifier channel, PacketByteBuf buf) {
            BytePayload.registerC2S(channel);
            ClientPlayNetworking.send(new BytePayload(BytePayload.id(channel), buf));
        }
	}

	public interface ServerHandler {
		void receive(MinecraftServer server, ServerPlayerEntity player, ServerPlayNetworkHandler handler,
		             PacketByteBuf buf, ResponseSender responseSender);
	}

	public interface ClientHandler {
		void receive(MinecraftClient client, ClientPlayNetworkHandler handler, PacketByteBuf buf,
		             ResponseSender responseSender);
	}

	private static final ResponseSender IGNORED = packet -> { };

	private ChannelPackets() {
	}

    /**
     * 保留入口：通道类型改为「用时即注册」，不再双向预注册，避免 SSCU 自检误报未挂 receiver。
     */
	public static void registerAll(Class<?> holder) {
	}

	public static void send(ServerPlayerEntity player, Identifier channel, PacketByteBuf buf) {
        BytePayload.registerS2C(channel);
		ServerPlayNetworking.send(player, new BytePayload(BytePayload.id(channel), buf));
	}

	public static void sendToServer(Identifier channel, PacketByteBuf buf) {
        BytePayload.registerC2S(channel);
		ClientPlayNetworking.send(new BytePayload(BytePayload.id(channel), buf));
	}

    public static boolean canSendToServer(Identifier channel) {
        BytePayload.registerC2S(channel);
        return ClientPlayNetworking.canSend(BytePayload.id(channel));
    }

	public static boolean canSend(ServerPlayerEntity player, Identifier channel) {
        BytePayload.registerS2C(channel);
		return ServerPlayNetworking.canSend(player, BytePayload.id(channel));
	}

	public static void registerGlobalReceiver(Identifier channel, ServerHandler handler) {
        BytePayload.registerC2S(channel);
		ServerPlayNetworking.registerGlobalReceiver(BytePayload.id(channel), (payload, context) -> {
			MinecraftServer server = context.server();
			server.execute(() -> handler.receive(server, context.player(), context.player().networkHandler,
					payload.data(), IGNORED));
		});
	}

	public static void registerClientReceiver(Identifier channel, ClientHandler handler) {
        BytePayload.registerS2C(channel);
		ClientPlayNetworking.registerGlobalReceiver(BytePayload.id(channel), (payload, context) -> {
			MinecraftClient client = context.client();
			client.execute(() -> handler.receive(client, client.getNetworkHandler(), payload.data(), IGNORED));
		});
	}
}
