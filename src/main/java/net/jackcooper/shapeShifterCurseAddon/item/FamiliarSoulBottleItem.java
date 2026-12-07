package net.jackcooper.shapeShifterCurseAddon.item;

import net.jackcooper.shapeShifterCurseAddon.familiar.FamiliarSoul;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class FamiliarSoulBottleItem extends Item {
    public FamiliarSoulBottleItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> lines, TooltipType type) {
        if (FamiliarSoul.id(stack) == null) return;
        String name = FamiliarSoul.name(stack);
        lines.add((name.isEmpty() ? Text.translatable(getTranslationKey() + ".unnamed")
            : Text.translatable(getTranslationKey() + ".named", name)).formatted(Formatting.GRAY));
    }
}
