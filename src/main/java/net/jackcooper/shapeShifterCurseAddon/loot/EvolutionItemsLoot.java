package net.jackcooper.shapeShifterCurseAddon.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.item.RegAddonItems;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.EmptyEntry;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * 月髓环（{@link SscAddon#SP_UPGRADE_THING}）与进化石（{@link SscAddon#EVOLUTION_STONE}）的自然宝箱生成。
 * <p>
 * 仅沉船 / 古城 / 堡垒遗迹（猪人城堡） / 末地船 的箱子生成：每个箱子 <b>3% 概率</b>触发，
 * 触发后在月髓环与进化石之间<b>二选一</b>（等权重各 50%）。
 * 注：战利品表粒度只能到结构级——堡垒遗迹 4 种箱子、沉船补给/宝藏箱、末地船共用末地城宝藏表，均一并覆盖。
 * 古城普通宝箱和末地城宝藏箱还会独立抽取一片忆形残片，概率为 50%。
 */
public final class EvolutionItemsLoot {
	private EvolutionItemsLoot() {
	}

	/** 目标原版结构箱子战利品表。 */
	private static final Set<Identifier> TARGET_CHESTS = Set.of(
			// 沉船（补给舱 + 宝藏舱）
			Identifier.of("minecraft", "chests/shipwreck_supply"),
			Identifier.of("minecraft", "chests/shipwreck_treasure"),
			// 古城
        Identifier.of("minecraft", "chests/ancient_city"),
			// 堡垒遗迹（猪人城堡）4 种箱子
			Identifier.of("minecraft", "chests/bastion_treasure"),
			Identifier.of("minecraft", "chests/bastion_other"),
			Identifier.of("minecraft", "chests/bastion_bridge"),
			Identifier.of("minecraft", "chests/bastion_hoglin_stable"),
			// 末地船（与末地城宝藏箱共用 end_city_treasure）
        Identifier.of("minecraft", "chests/end_city_treasure")
	);

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!TARGET_CHESTS.contains(key.getValue())) {
				return;
			}
            // JER 按池内总权重显示概率。用空条目表示落空，两件道具各占 3/200。
			tableBuilder.pool(LootPool.builder()
					.rolls(ConstantLootNumberProvider.create(1.0F))
					.with(ItemEntry.builder(SscAddon.SP_UPGRADE_THING).weight(3))
					.with(ItemEntry.builder(SscAddon.EVOLUTION_STONE).weight(3))
					.with(EmptyEntry.builder().weight(194)));
            if (key.getValue().equals(Identifier.of("minecraft", "chests/ancient_city"))
                || key.getValue().equals(Identifier.of("minecraft", "chests/end_city_treasure"))) {
				tableBuilder.pool(ChestLootPools.singleItem(ItemEntry.builder(RegAddonItems.FORM_MEMORY_SHARD), 0.5F));
			}
		});
	}
}
