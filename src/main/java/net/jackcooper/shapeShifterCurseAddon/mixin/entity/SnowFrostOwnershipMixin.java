package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.ability.snowfox.SnowRangedSkills;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Keep attribution on each effect layer, including when vanilla hides and later restores it.
 */
@Mixin(StatusEffectInstance.class)
abstract class SnowFrostOwnershipMixin implements SnowRangedSkills.FrostOwner {
    @Unique
    private UUID ssca$frostOwner;

    @Override
    public UUID ssca$frostOwner() {
        return ssca$frostOwner;
    }

    @Override
    public void ssca$setFrostOwner(UUID owner) {
        ssca$frostOwner = owner;
    }

    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void ssca$copyFrostOwner(StatusEffectInstance original, CallbackInfo ci) {
        ssca$frostOwner = ((SnowRangedSkills.FrostOwner) original).ssca$frostOwner();
    }

    // 1.21.1 的 Connector 无法改写带 Yarn owner 的 FIELD target，所以用 HEAD/RETURN 比对变化量替代。
    @Unique
    private int ssca$durationBefore;
    @Unique
    private int ssca$amplifierBefore;

    @Inject(method = "upgrade", at = @At("HEAD"))
    private void ssca$captureBefore(StatusEffectInstance incoming, CallbackInfoReturnable<Boolean> cir) {
        StatusEffectInstance self = (StatusEffectInstance) (Object) this;
        ssca$durationBefore = self.getDuration();
        ssca$amplifierBefore = self.getAmplifier();
    }

    // A rejected application or a particle-only update cannot take ownership.
    @Inject(method = "upgrade", at = @At("RETURN"))
    private void ssca$refreshFrostOwner(StatusEffectInstance incoming, CallbackInfoReturnable<Boolean> cir) {
        StatusEffectInstance self = (StatusEffectInstance) (Object) this;
        if (self.getDuration() != ssca$durationBefore || self.getAmplifier() != ssca$amplifierBefore) {
            ssca$frostOwner = ((SnowRangedSkills.FrostOwner) incoming).ssca$frostOwner();
        }
    }

    // 1.21.1 的状态效果走 codec 序列化，旧的 writeTypelessNbt(NbtCompound) 已删除。
    @ModifyReturnValue(method = "writeNbt", at = @At("RETURN"))
    private NbtElement ssca$saveFrostOwner(NbtElement nbt) {
        if (ssca$frostOwner != null && nbt instanceof NbtCompound tag) tag.putUuid("SscaFrostOwner", ssca$frostOwner);
        return nbt;
    }

    // 1.21.1 的 fromNbt 只收 NbtCompound，效果类型改从反序列化结果取，且结果可能为 null。
    @Inject(method = "fromNbt(Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/entity/effect/StatusEffectInstance;",
        at = @At("RETURN"))
    private static void ssca$loadFrostOwner(NbtCompound tag, CallbackInfoReturnable<StatusEffectInstance> cir) {
        StatusEffectInstance loaded = cir.getReturnValue();
        if (loaded == null || !tag.containsUuid("SscaFrostOwner")) return;
        StatusEffect type = loaded.getEffectType().value();
        if (type == SscAddon.FROST_FALL || type == SscAddon.FROST_FREEZE) {
            ((SnowRangedSkills.FrostOwner) loaded).ssca$setFrostOwner(tag.getUuid("SscaFrostOwner"));
        }
    }
}
