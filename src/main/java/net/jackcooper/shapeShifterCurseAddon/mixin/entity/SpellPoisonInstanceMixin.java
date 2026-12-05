package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.effect.SpellPoison;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(StatusEffectInstance.class)
abstract class SpellPoisonInstanceMixin implements SpellPoison {
    @Unique private UUID ssca$poisonCaster;

    @Override public UUID ssca$getPoisonCaster() { return ssca$poisonCaster; }
    @Override public void ssca$setPoisonCaster(UUID caster) { ssca$poisonCaster = caster; }

    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void ssca$copyPoisonCaster(StatusEffectInstance other, CallbackInfo ci) {
        ssca$poisonCaster = ((SpellPoison) other).ssca$getPoisonCaster();
    }

    // Both stronger replacements and same-level extensions write duration, after the old layer is saved.
    @Inject(method = "upgrade", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/entity/effect/StatusEffectInstance;duration:I"))
    private void ssca$replacePoisonCaster(StatusEffectInstance other, CallbackInfoReturnable<Boolean> cir) {
        ssca$poisonCaster = ((SpellPoison) other).ssca$getPoisonCaster();
    }

    @Inject(method = "writeNbt", at = @At("RETURN"))
    private void ssca$writePoisonCaster(CallbackInfoReturnable<NbtElement> cir) {
        if (ssca$poisonCaster != null && cir.getReturnValue() instanceof NbtCompound nbt) {
            nbt.putUuid("SscaSpellPoisonCaster", ssca$poisonCaster);
        }
    }

    @Inject(method = "fromNbt", at = @At("RETURN"))
    private static void ssca$readPoisonCaster(NbtCompound nbt, CallbackInfoReturnable<StatusEffectInstance> cir) {
        StatusEffectInstance result = cir.getReturnValue();
        if (result == null || result.getEffectType().value() != StatusEffects.POISON.value()) return;
        if (nbt.containsUuid("SscaSpellPoisonCaster")) {
            ((SpellPoison) result).ssca$setPoisonCaster(nbt.getUuid("SscaSpellPoisonCaster"));
        }
    }
}
