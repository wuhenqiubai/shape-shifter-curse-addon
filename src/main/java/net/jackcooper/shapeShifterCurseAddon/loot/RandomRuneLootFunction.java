package net.jackcooper.shapeShifterCurseAddon.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** Kept registered for old loot tables; natural scrolls no longer gain rune enhancements. */
public final class RandomRuneLootFunction extends ConditionalLootFunction {
    public static final MapCodec<RandomRuneLootFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            addConditionsField(instance).apply(instance, RandomRuneLootFunction::new));

    public static final LootFunctionType<RandomRuneLootFunction> TYPE = Registry.register(
            Registries.LOOT_FUNCTION_TYPE, Identifier.of("ssc_addon", "random_rune_formation"),
            new LootFunctionType<>(CODEC));

    private RandomRuneLootFunction(List<LootCondition> conditions) {
        super(conditions);
    }

    public static void register() { /* Initialize the type before loot tables are loaded. */ }

    @Override
    public LootFunctionType<? extends ConditionalLootFunction> getType() {
        return TYPE;
    }

    @Override
    protected ItemStack process(ItemStack stack, LootContext context) {
        return stack;
    }
}
