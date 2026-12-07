package net.jackcooper.shapeShifterCurseAddon.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class PhantomBellItem extends CooldownAccessoryItem {

	public static final int MAX_COOLDOWN = 1200;

    public PhantomBellItem(Item.Settings settings) {
        super(settings, MAX_COOLDOWN);
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType tooltipType) {
		tooltip.add(Text.translatable("item.ssc_addon.phantom_bell.desc.1").formatted(Formatting.BLUE));
		tooltip.add(Text.translatable("item.ssc_addon.phantom_bell.desc.2").formatted(Formatting.BLUE));

        tooltip.add(cooldownStatus("item.ssc_addon.phantom_bell"));

		tooltip.add(Text.translatable("item.ssc_addon.phantom_bell.tooltip.exclusive").formatted(Formatting.LIGHT_PURPLE));
		super.appendTooltip(stack, context, tooltip, tooltipType);
	}
}
