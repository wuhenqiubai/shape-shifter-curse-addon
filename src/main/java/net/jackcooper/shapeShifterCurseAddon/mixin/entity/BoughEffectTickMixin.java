package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughEffectLayers;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughPotions;
import net.jackcooper.shapeShifterCurseAddon.effect.BoughBindingRootsEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StatusEffectInstance.class)
abstract class BoughEffectTickMixin implements BoughEffectLayers.Origin {
    @Shadow
    private int duration;
    @Shadow
    private StatusEffectInstance hiddenEffect;
    @Unique
    private boolean ssca$abilityEffect;
    @Unique
    private boolean ssca$boughPriority;

    @Inject(method = "fromNbt(Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/entity/effect/StatusEffectInstance;",
        at = @At("RETURN"))
    private static void ssca$readOrigin(NbtCompound nbt, CallbackInfoReturnable<StatusEffectInstance> cir) {
        if (!(cir.getReturnValue() instanceof BoughEffectLayers.Origin origin)) return;
        boolean poison = "minecraft:poison".equals(nbt.getString("id")) && nbt.containsUuid("SscaSpellPoisonCaster");
        origin.ssca$setAbilityEffect(nbt.getBoolean("SSCA.AbilityEffect") || poison);
        origin.ssca$setBoughPriority(nbt.getBoolean("SSCA.BoughPriority"));
    }

    @Override
    public boolean ssca$isAbilityEffect() {
        return ssca$abilityEffect;
    }

    @Override
    public void ssca$setAbilityEffect(boolean ability) {
        ssca$abilityEffect = ability;
    }

    @Override
    public boolean ssca$usesBoughPriority() {
        return ssca$boughPriority;
    }

    @Override
    public void ssca$setBoughPriority(boolean priority) {
        ssca$boughPriority = priority;
    }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void ssca$releaseDistantRoots(LivingEntity target, Runnable overwrite, CallbackInfoReturnable<Boolean> cir) {
        if (((StatusEffectInstance) (Object) this).getEffectType().value() instanceof BoughBindingRootsEffect
                && !target.getWorld().isClient && !Double.isFinite(BoughBindingRootsEffect.groundYInReach(target))) {
            // Let the normal expiry path remove the speed modifier and notify tracking clients.
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void ssca$storePulse(LivingEntity entity, Runnable overwriteCallback, CallbackInfoReturnable<Boolean> cir) {
        if (BoughPotions.dormant(entity, (StatusEffectInstance) (Object) this)) cir.cancel();
    }

    // Used by the copy constructor and when vanilla promotes a hidden layer.
    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void ssca$copyOrigin(StatusEffectInstance other, CallbackInfo ci) {
        ssca$abilityEffect = BoughEffectLayers.isAbility(other);
    }

    // Upgrade can return true for a particle or icon change alone. Only a winning dose owns the layer.
    @Inject(method = "upgrade", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
        target = "Lnet/minecraft/entity/effect/StatusEffectInstance;duration:I"))
    private void ssca$adoptWinningOrigin(StatusEffectInstance incoming, CallbackInfoReturnable<Boolean> cir) {
        ssca$abilityEffect = BoughEffectLayers.isAbility(incoming);
    }

    @Inject(method = "update", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/effect/StatusEffectInstance;updateDuration()I", shift = At.Shift.AFTER))
    private void ssca$skipExpiredStoredLayers(LivingEntity entity, Runnable overwrite, CallbackInfoReturnable<Boolean> cir) {
        if (!ssca$boughPriority || duration != 0) return;
        // A short stored potion may have expired behind a long-running ability.
        while (hiddenEffect != null && hiddenEffect.isDurationBelow(0))
            hiddenEffect = ((BoughEffectInstanceAccessor) (Object) hiddenEffect).ssca$hiddenEffect();
        if (!BoughEffectLayers.isAbility(hiddenEffect)) ssca$boughPriority = false;
    }

    @ModifyReturnValue(method = "writeNbt", at = @At("RETURN"))
    private NbtElement ssca$writeOrigin(NbtElement original) {
        if (!(original instanceof NbtCompound nbt)) return original;
        if (ssca$abilityEffect) nbt.putBoolean("SSCA.AbilityEffect", true);
        if (ssca$boughPriority) nbt.putBoolean("SSCA.BoughPriority", true);
        return nbt;
    }
}
