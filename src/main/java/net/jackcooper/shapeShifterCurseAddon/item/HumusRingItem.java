package net.jackcooper.shapeShifterCurseAddon.item;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.loot.ChestLootPools;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.items.accessory.AccessoryItem;

import java.util.List;

/**
 * 腐殖之戒（寄生果蝠专属）。
 * 好处：敌方削弱果效果时长 +50%。
 * 坏处：友方增益果效果时长 -30%（更偏攻击 / 控制向）。
 * 数值逻辑在 ParasiticFruitSeedPower 的果实时长计算中按是否装备本饰品调整。
 *
 * 获取途径：20% 概率出现在废弃矿井战利品箱中。
 */
public class HumusRingItem extends AccessoryItem {

	private static final Identifier MINESHAFT_LOOT = Identifier.of("minecraft", "chests/abandoned_mineshaft");

	public HumusRingItem(Settings settings) {
		super(settings);
	}

	/**
	 * 注册腐殖之戒到废弃矿井战利品表（25% 概率）。
	 */
	public static void registerLootTable() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!MINESHAFT_LOOT.equals(key.getValue())) return;
            tableBuilder.pool(ChestLootPools.singleItem(ItemEntry.builder(SscAddon.HUMUS_RING), 0.20F));
		});
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType tooltipType) {
		tooltip.add(Text.translatable("item.ssc_addon.humus_ring.tooltip_1").formatted(Formatting.DARK_PURPLE));
		tooltip.add(Text.translatable("item.ssc_addon.humus_ring.tooltip_2").formatted(Formatting.GREEN));
		tooltip.add(Text.translatable("item.ssc_addon.humus_ring.tooltip_exclusive").formatted(Formatting.GOLD));
		super.appendTooltip(stack, context, tooltip, tooltipType);
	}
}