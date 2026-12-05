package net.jackcooper.shapeShifterCurseAddon.network;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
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

	/** 反射注册持有类里所有 PACKET_ 开头的 Identifier 通道（双向）。 */
	public static void registerAll(Class<?> holder) {
		for (Field field : holder.getDeclaredFields()) {
			if (!Modifier.isStatic(field.getModifiers()) || field.getType() != Identifier.class) continue;
			if (!field.getName().startsWith("PACKET_")) continue;
			try {
				Identifier channel = (Identifier) field.get(null);
				if (channel == null) continue;
				BytePayload.registerS2C(channel);
				BytePayload.registerC2S(channel);
			} catch (IllegalAccessException ignored) {
				// 静态 final 字段可直接读取；失败说明声明异常，交给注册期显式排查。
			}
		}
	}

	public static void send(ServerPlayerEntity player, Identifier channel, PacketByteBuf buf) {
		ServerPlayNetworking.send(player, new BytePayload(BytePayload.id(channel), buf));
	}

	public static void sendToServer(Identifier channel, PacketByteBuf buf) {
		ClientPlayNetworking.send(new BytePayload(BytePayload.id(channel), buf));
	}

	public static boolean canSend(ServerPlayerEntity player, Identifier channel) {
		return ServerPlayNetworking.canSend(player, BytePayload.id(channel));
	}

	public static void registerGlobalReceiver(Identifier channel, ServerHandler handler) {
		ServerPlayNetworking.registerGlobalReceiver(BytePayload.id(channel), (payload, context) -> {
			MinecraftServer server = context.server();
			server.execute(() -> handler.receive(server, context.player(), context.player().networkHandler,
					payload.data(), IGNORED));
		});
	}

	public static void registerClientReceiver(Identifier channel, ClientHandler handler) {
		ClientPlayNetworking.registerGlobalReceiver(BytePayload.id(channel), (payload, context) -> {
			MinecraftClient client = context.client();
			client.execute(() -> handler.receive(client, client.getNetworkHandler(), payload.data(), IGNORED));
		});
	}
}
