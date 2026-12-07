package net.jackcooper.shapeShifterCurseAddon.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.jackcooper.shapeShifterCurseAddon.util.ItemNbt;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DataPool;

import java.util.List;

/**
 * Select the stack's NBT after the item roll so chest viewers see one entry for the whole item.
 */
final class WeightedNbtLootFunction extends ConditionalLootFunction {
    private static final MapCodec<WeightedNbtLootFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
        addConditionsField(instance).and(
            DataPool.createCodec(NbtCompound.CODEC).fieldOf("variants").forGetter(function -> function.variants)
        ).apply(instance, WeightedNbtLootFunction::new));

    private static final LootFunctionType<WeightedNbtLootFunction> TYPE = Registry.register(
        Registries.LOOT_FUNCTION_TYPE, Identifier.of("ssc_addon", "weighted_nbt"),
        new LootFunctionType<>(CODEC));

    private final DataPool<NbtCompound> variants;

    private WeightedNbtLootFunction(List<LootCondition> conditions, DataPool<NbtCompound> variants) {
        super(conditions);
        this.variants = variants;
    }

    static void register() {
        // Register before resource reload can deserialize loot functions.
    }

    static Builder<?> builder(DataPool<NbtCompound> variants) {
        return builder(conditions -> new WeightedNbtLootFunction(conditions, variants));
    }

    @Override
    public LootFunctionType<WeightedNbtLootFunction> getType() {
        return TYPE;
    }

    @Override
    protected ItemStack process(ItemStack stack, LootContext context) {
        ItemNbt.edit(stack, nbt -> nbt.copyFrom(variants.getDataOrEmpty(context.getRandom()).orElseThrow()));
        return stack;
    }
}
