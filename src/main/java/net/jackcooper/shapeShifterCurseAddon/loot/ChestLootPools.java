package net.jackcooper.shapeShifterCurseAddon.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.item.Item;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.entry.EmptyEntry;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LeafEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.MathHelper;

public final class ChestLootPools {
    private ChestLootPools() {
    }

	/** Each registration keeps its own pool and its position in the loot callback order. */
	public static void register(Item item, float chance, RegistryKey<LootTable>... tables) {
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			for (RegistryKey<LootTable> table : tables) {
				if (table.equals(key)) {
					builder.pool(singleItem(ItemEntry.builder(item), chance));
					return;
				}
			}
		});
	}

    public static LootPool.Builder singleItem(LeafEntry.Builder<?> item, float chance) {
        // nextFloat() 有 2^24 个等概率结果。保留原 random_chance 判定的精度，也支持故事书配置的小数。
        int outcomes = 1 << 24;
        int hits = MathHelper.clamp(MathHelper.ceil(chance * outcomes), 0, outcomes);
        LootPool.Builder pool = LootPool.builder().rolls(ConstantLootNumberProvider.create(1));
        if (hits > 0) {
            pool.with(item.weight(hits));
        }
        if (hits < outcomes) {
            pool.with(EmptyEntry.builder().weight(outcomes - hits));
        }
        return pool;
    }
}
