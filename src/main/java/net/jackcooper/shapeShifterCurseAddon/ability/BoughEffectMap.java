package net.jackcooper.shapeShifterCurseAddon.ability;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Vanilla exposes the mutable effect map. A same-size swap can bypass every effect callback. */
public final class BoughEffectMap extends HashMap<RegistryEntry<StatusEffect>, StatusEffectInstance> {
    private boolean dirty = true;
    private int previousSize;
    private Set<StatusEffect> previousImmunities;

    public void invalidate() { dirty = true; }

    public boolean needsReconciliation(Set<StatusEffect> immunities) {
        if (!dirty && previousSize == size() && previousImmunities == immunities) return false;
        dirty = false;
        previousSize = size();
        previousImmunities = immunities;
        return true;
    }

    // Removals (including through values/iterators) change size. These are all the HashMap
    // operations that can insert a new key and therefore hide a removal by restoring the size.
    @Override
    public StatusEffectInstance put(RegistryEntry<StatusEffect> key, StatusEffectInstance value) {
        dirty = true;
        return super.put(key, value);
    }

    @Override
    public void putAll(Map<? extends RegistryEntry<StatusEffect>, ? extends StatusEffectInstance> entries) {
        dirty = true;
        super.putAll(entries);
    }

    @Override
    public StatusEffectInstance putIfAbsent(RegistryEntry<StatusEffect> key, StatusEffectInstance value) {
        dirty = true;
        return super.putIfAbsent(key, value);
    }

    @Override
    public StatusEffectInstance computeIfAbsent(RegistryEntry<StatusEffect> key, Function<? super RegistryEntry<StatusEffect>, ? extends StatusEffectInstance> fn) {
        dirty = true;
        return super.computeIfAbsent(key, fn);
    }

    @Override
    public StatusEffectInstance compute(RegistryEntry<StatusEffect> key, BiFunction<? super RegistryEntry<StatusEffect>, ? super StatusEffectInstance, ? extends StatusEffectInstance> fn) {
        dirty = true;
        return super.compute(key, fn);
    }

    @Override
    public StatusEffectInstance merge(RegistryEntry<StatusEffect> key, StatusEffectInstance value, BiFunction<? super StatusEffectInstance, ? super StatusEffectInstance, ? extends StatusEffectInstance> fn) {
        dirty = true;
        return super.merge(key, value, fn);
    }
}
