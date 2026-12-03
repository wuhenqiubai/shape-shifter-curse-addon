package net.jackcooper.shapeShifterCurseAddon.compat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import net.minecraft.util.Identifier;

/** Keep the saved numeric IDs used by active effects, hidden effects and potion items on Fabric 1.20.1. */
public final class StatusEffectIdMigration {
    private static final Identifier EFFECT_REGISTRY = Identifier.of("minecraft", "mob_effect");
    private static final Map<Identifier, Identifier> RENAMED_EFFECTS = Map.of(
            Identifier.of("ssca_neomagic", "disorder"), Identifier.of("ssc_addon", "disorder"),
            Identifier.of("ssca_neomagic", "disintegration"), Identifier.of("ssc_addon", "disintegration"),
            Identifier.of("ssca_neomagic", "breakdown"), Identifier.of("ssc_addon", "breakdown"));

    private StatusEffectIdMigration() {}

    public static Identifier canonical(Identifier id) {
        return id == null ? null : RENAMED_EFFECTS.getOrDefault(id, id);
    }

    public static void migrate(Map<Identifier, Object2IntMap<Identifier>> registries) {
        Object2IntMap<Identifier> effects = registries.get(EFFECT_REGISTRY);
        if (effects == null) return;

        // Validate first: one registered effect cannot decode two distinct numeric IDs in the same save.
        RENAMED_EFFECTS.forEach((oldId, newId) -> {
            if (effects.containsKey(oldId) && effects.containsKey(newId)
                    && effects.getInt(oldId) != effects.getInt(newId)) {
                throw new IllegalStateException("Conflicting saved status effect IDs in data/fabricRegistry.dat: "
                        + oldId + "=" + effects.getInt(oldId) + ", " + newId + "=" + effects.getInt(newId));
            }
        });
        RENAMED_EFFECTS.forEach((oldId, newId) -> {
            if (effects.containsKey(oldId)) {
                int savedId = effects.removeInt(oldId);
                effects.put(newId, savedId);
            }
        });
    }
}
