package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughEffectLayers;
import net.jackcooper.shapeShifterCurseAddon.ability.BoughPotions;
import net.jackcooper.shapeShifterCurseAddon.compat.access.Accessors;
import net.jackcooper.shapeShifterCurseAddon.effect.BoughBindingRootsEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Connector/Mojmap 版：注解用 Mojmap 名称，方法体仍按 Yarn 写（Connector 会重映射类常量）。
@Pseudo
@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference", "InvalidInjectorMethodSignature"})
@Mixin(targets = "net.minecraft.world.effect.MobEffectInstance", remap = false)
abstract class BoughEffectTickConnectorMixin implements BoughEffectLayers.Origin {
    @Unique
    private boolean ssca$abilityEffect;
    @Unique
    private boolean ssca$boughPriority;

    @Inject(method = "load", at = @At("RETURN"))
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

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void ssca$releaseDistantRoots(LivingEntity target, Runnable overwrite, CallbackInfoReturnable<Boolean> cir) {
        if (((StatusEffectInstance) (Object) this).getEffectType().value() instanceof BoughBindingRootsEffect
                && !target.getWorld().isClient && !Double.isFinite(BoughBindingRootsEffect.groundYInReach(target))) {
            // Let the normal expiry path remove the speed modifier and notify tracking clients.
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void ssca$storePulse(LivingEntity entity, Runnable overwriteCallback, CallbackInfoReturnable<Boolean> cir) {
        if (BoughPotions.dormant(entity, (StatusEffectInstance) (Object) this)) cir.cancel();
    }

    // Used by the copy constructor and when vanilla promotes a hidden layer.
    @Inject(method = "setDetailsFrom", at = @At("TAIL"))
    private void ssca$copyOrigin(StatusEffectInstance other, CallbackInfo ci) {
        ssca$abilityEffect = BoughEffectLayers.isAbility(other);
    }

    // Upgrade can return true for a particle or icon change alone. Only a winning dose owns the layer.
    @Inject(method = "update", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
        target = "Lnet/minecraft/world/effect/MobEffectInstance;duration:I"))
    private void ssca$adoptWinningOrigin(StatusEffectInstance incoming, CallbackInfoReturnable<Boolean> cir) {
        ssca$abilityEffect = BoughEffectLayers.isAbility(incoming);
    }

    @Inject(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/effect/MobEffectInstance;tickDownDuration()I", shift = At.Shift.AFTER))
    private void ssca$skipExpiredStoredLayers(LivingEntity entity, Runnable overwrite, CallbackInfoReturnable<Boolean> cir) {
        StatusEffectInstance self = (StatusEffectInstance) (Object) this;
        if (!ssca$boughPriority || self.getDuration() != 0) return;
        StatusEffectInstance hidden = Accessors.effectHidden(self);
        // A short stored potion may have expired behind a long-running ability.
        while (hidden != null && hidden.isDurationBelow(0))
            hidden = Accessors.effectHidden(hidden);
        Accessors.effectSetHidden(self, hidden);
        if (!BoughEffectLayers.isAbility(hidden)) ssca$boughPriority = false;
    }

    @ModifyReturnValue(method = "save", at = @At("RETURN"))
    private NbtElement ssca$writeOrigin(NbtElement original) {
        if (!(original instanceof NbtCompound nbt)) return original;
        if (ssca$abilityEffect) nbt.putBoolean("SSCA.AbilityEffect", true);
        if (ssca$boughPriority) nbt.putBoolean("SSCA.BoughPriority", true);
        return nbt;
    }
}
