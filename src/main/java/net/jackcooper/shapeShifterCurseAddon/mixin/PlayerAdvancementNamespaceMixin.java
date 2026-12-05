package net.jackcooper.shapeShifterCurseAddon.mixin;

import com.google.gson.JsonElement;
import net.jackcooper.shapeShifterCurseAddon.util.LegacyAdvancementProgress;
import net.minecraft.advancement.PlayerAdvancementTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerAdvancementTracker.class)
public abstract class PlayerAdvancementNamespaceMixin {
    // 1.21 起 load 用 Streams.parse + Codec.parse(JsonOps) 读取 JsonElement。
    @ModifyVariable(method = "load", at = @At("STORE"), ordinal = 0)
    private JsonElement ssc_addon$migrateAdvancementIds(JsonElement entries) {
        return LegacyAdvancementProgress.migrate(entries);
    }
}
