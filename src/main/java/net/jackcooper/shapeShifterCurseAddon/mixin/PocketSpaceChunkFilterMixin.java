package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.spell.pocket.PocketSpaceManager;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.network.ChunkDataSender;

/**
 * 口袋维度逐玩家区块过滤：1.21 起区块数据只经 {@code ChunkDataSender.sendChunkData} 一处发出，
 * 在此拦下不属于玩家所在房间槽位的区块 → 客户端墙外永远只有虚空。其他维度不受影响。
 */
@Mixin(ChunkDataSender.class)
public abstract class PocketSpaceChunkFilterMixin {
	@Inject(method = "sendChunkData", at = @At("HEAD"), cancellable = true)
	private static void sscAddon$filterPocketChunks(ServerPlayNetworkHandler handler, ServerWorld world,
	                                                WorldChunk chunk, CallbackInfo ci) {
		if (!PocketSpaceManager.shouldSendChunk(handler.player, chunk.getPos())) {
			ci.cancel();
		}
	}
}