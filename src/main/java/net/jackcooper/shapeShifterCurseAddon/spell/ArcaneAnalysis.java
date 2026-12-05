package net.jackcooper.shapeShifterCurseAddon.spell;

import net.minecraft.item.ItemStack;
import net.jackcooper.shapeShifterCurseAddon.util.ItemNbt;

public final class ArcaneAnalysis {
    public static final String UNANALYZED = "SscaUnanalyzed";

    private ArcaneAnalysis() {}

    public static boolean isUnanalyzed(ItemStack stack) {
        return !stack.isEmpty() && ItemNbt.has(stack) && ItemNbt.get(stack).getBoolean(UNANALYZED);
    }

    public static ItemStack markUnanalyzed(ItemStack stack) {
        if (!stack.isEmpty()) ItemNbt.edit(stack, nbt -> nbt.putBoolean(UNANALYZED, true));
        return stack;
    }

    public static void identify(ItemStack stack) {
        if (ItemNbt.has(stack)) ItemNbt.edit(stack, nbt -> nbt.remove(UNANALYZED));
    }
}