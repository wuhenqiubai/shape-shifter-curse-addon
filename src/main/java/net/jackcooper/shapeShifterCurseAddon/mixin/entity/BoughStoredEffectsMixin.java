package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.ability.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

@Mixin(LivingEntity.class)
abstract class BoughStoredEffectsMixin implements BoughStoredEffects {
    @Shadow private boolean effectsChanged;

    @Unique
    private Set<RegistryEntry<StatusEffect>> ssca$dormant;
    @Unique
    private boolean ssca$hadStorageRules;

    @Shadow
    protected abstract void onStatusEffectUpgraded(StatusEffectInstance effect, boolean reapply, Entity source);

    @Unique
    private static RegistryEntry<StatusEffect> ssca$entry(StatusEffect type) {
        return Registries.STATUS_EFFECT.getEntry(type);
    }

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Maps;newHashMap()Ljava/util/HashMap;", remap = false))
    private HashMap<RegistryEntry<StatusEffect>, StatusEffectInstance> ssca$observePlayerEffects(HashMap<RegistryEntry<StatusEffect>, StatusEffectInstance> original) {
        return (Object)this instanceof ServerPlayerEntity && original.getClass() == HashMap.class && original.isEmpty()
                ? new BoughEffectMap() : original;
    }

    // HUD, packets, milk, stacking and expiry all use the original active effect instances.
    @ModifyReturnValue(method = "hasStatusEffect", at = @At("RETURN"))
    private boolean ssca$activeForGameplay(boolean original, RegistryEntry<StatusEffect> type) {
        if (!original || !((Object) this instanceof PlayerEntity player)) return original;
        return !BoughPotions.dormant(player, player.getActiveStatusEffects().get(type));
    }

    @ModifyReturnValue(method = "getStatusEffect", at = @At("RETURN"))
    private StatusEffectInstance ssca$activeInstance(StatusEffectInstance original, RegistryEntry<StatusEffect> type) {
        return original != null && BoughPotions.dormant((LivingEntity) (Object) this, original) ? null : original;
    }

    // A saved effect or a forced replacement can already contain weaker hidden doses.
    @ModifyVariable(method = {"addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z",
        "setStatusEffect"}, at = @At("HEAD"), argsOnly = true)
    private StatusEffectInstance ssca$orderIncomingChain(StatusEffectInstance effect) {
        if (net.jackcooper.shapeShifterCurseAddon.compat.access.Accessors.effectHidden(effect) != null
            && BoughPotions.canStore((LivingEntity) (Object) this, effect.getEffectType().value())) {
            BoughEffectLayers.reconcile(effect, true);
        }
        return effect;
    }

    @WrapOperation(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/effect/StatusEffectInstance;upgrade(Lnet/minecraft/entity/effect/StatusEffectInstance;)Z"))
    private boolean ssca$mergeStoredDose(StatusEffectInstance active, StatusEffectInstance incoming, Operation<Boolean> original) {
        if (BoughPotions.canStore((LivingEntity) (Object) this, incoming.getEffectType().value())) {
            return BoughEffectLayers.upgrade(active, incoming);
        }
        return original.call(active, incoming);
    }

    @WrapWithCondition(method = {"onStatusEffectApplied", "onStatusEffectUpgraded"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/effect/StatusEffect;onApplied(Lnet/minecraft/entity/attribute/AttributeContainer;I)V"))
    private boolean ssca$apply(StatusEffect type, AttributeContainer attributes, int amplifier) {
        LivingEntity bearer = (LivingEntity) (Object) this;
        if (!BoughPotions.dormant(bearer, bearer.getActiveStatusEffects().get(type))) return true;
        if (ssca$dormant == null) ssca$dormant = new HashSet<>();
        ssca$dormant.add(ssca$entry(type));
        return false;
    }

    @WrapWithCondition(method = {"onStatusEffectRemoved", "onStatusEffectUpgraded"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/effect/StatusEffect;onRemoved(Lnet/minecraft/entity/attribute/AttributeContainer;)V"))
    private boolean ssca$remove(StatusEffect type, AttributeContainer attributes) {
        return ssca$dormant == null || !ssca$dormant.remove(ssca$entry(type));
    }

    @Inject(method = "tickStatusEffects", at = @At("HEAD"))
    private void ssca$refreshOnLoadOrReload(CallbackInfo ci) { ssca$reconcileStoredEffects(); }

    @Override public void ssca$reconcileStoredEffects() {
        if (!((Object)this instanceof PlayerEntity player) || player.getWorld().isClient) return;
        var active = player.getActiveStatusEffects();
        if (active.isEmpty()) {
            if (ssca$dormant != null && !ssca$dormant.isEmpty()) ssca$dormant.clear();
            return;
        }
        Set<StatusEffect> wanted = BoughStance.isBough(player) ? BoughPotions.familiarList(player) : null;
        // Reloads replace the immunity set. Use the original full reconciliation for
        // foreign effect maps whose changes cannot be observed.
        if (active instanceof BoughEffectMap tracked) {
            if (!tracked.needsReconciliation(wanted)) return;
        } else if (wanted == null && !ssca$hadStorageRules && (ssca$dormant == null || ssca$dormant.isEmpty())) {
            return;
        }
        ssca$hadStorageRules = wanted != null;
        if (ssca$dormant != null) ssca$dormant.retainAll(active.keySet());
        for (StatusEffectInstance effect : active.values()) {
            RegistryEntry<StatusEffect> entry = effect.getEffectType();
            StatusEffect type = entry.value();
            boolean storedType = wanted != null && wanted.contains(type);
            if (BoughEffectLayers.reconcile(effect, storedType)) {
                onStatusEffectUpgraded(effect, true, null);
                continue;
            }
            if (storedType && !BoughEffectLayers.isAbility(effect)) {
                if (ssca$dormant == null) ssca$dormant = new HashSet<>();
                if (ssca$dormant.add(entry)) {
                    type.onRemoved(player.getAttributes());
                    effectsChanged = true;
                }
            } else if (ssca$dormant != null && ssca$dormant.remove(entry)) {
                type.onApplied(player.getAttributes(), effect.getAmplifier());
                effectsChanged = true;
            }
        }
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void ssca$saveDormancy(NbtCompound nbt, CallbackInfo ci) {
        if (ssca$dormant == null || ssca$dormant.isEmpty()) return;
        NbtList ids = new NbtList();
        for (RegistryEntry<StatusEffect> entry : ssca$dormant)
            ids.add(NbtString.of(Registries.STATUS_EFFECT.getId(entry.value()).toString()));
        nbt.put("SSCA.BoughDormant", ids);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void ssca$readDormancy(NbtCompound nbt, CallbackInfo ci) {
        if (ssca$dormant != null) ssca$dormant.clear();
        if (!((Object) this instanceof PlayerEntity player)) return;
        if (player.getActiveStatusEffects() instanceof BoughEffectMap tracked) tracked.invalidate();
        for (NbtElement element : nbt.getList("SSCA.BoughDormant", NbtElement.STRING_TYPE)) {
            Identifier id = Identifier.tryParse(element.asString());
            if (id == null || !Registries.STATUS_EFFECT.containsId(id)) continue;
            if (ssca$dormant == null) ssca$dormant = new HashSet<>();
            ssca$dormant.add(Registries.STATUS_EFFECT.getEntry(Registries.STATUS_EFFECT.get(id)));
        }
    }
}
