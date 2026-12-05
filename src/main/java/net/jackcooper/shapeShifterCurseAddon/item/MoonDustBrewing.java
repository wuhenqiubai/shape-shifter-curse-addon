package net.jackcooper.shapeShifterCurseAddon.item;

import net.minecraft.item.*;
import net.minecraft.potion.Potions;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.jackcooper.shapeShifterCurseAddon.util.PotionStacks;
import net.jackcooper.shapeShifterCurseAddon.util.ItemNbt;

/** Item-aware recipes: only drinking bottles may produce full-strength moon-dust potions. */
public final class MoonDustBrewing {
    private MoonDustBrewing() {}
    public static Item output(ItemStack input, ItemStack ingredient) {
        if (input.isOf(Items.POTION) && PotionStacks.potionOrNull(input) == Potions.AWKWARD
                && ingredient.isOf(RegCustomItem.UNTREATED_MOONDUST)) return MoonDustReliefItem.BOTTLE;
        if (input.isOf(MoonDustReliefItem.BOTTLE) && ingredient.isOf(Items.GUNPOWDER)) return MoonDustReliefItem.SPLASH;
        return null;
    }
    public static ItemStack craft(ItemStack input, Item output) {
        ItemStack result = new ItemStack(output, input.getCount());
        if (ItemNbt.has(input)) ItemNbt.set(result, ItemNbt.get(input));
        // Custom relief items own their dose; don't carry an awkward/base effect into the thrown entity.
        ItemNbt.edit(result, nbt -> {
            nbt.remove("Potion");
            nbt.remove("CustomPotionEffects");
        });
        return result;
    }
    public static boolean isBottle(ItemStack stack) {
        return stack.isOf(MoonDustReliefItem.BOTTLE) || stack.isOf(MoonDustReliefItem.SPLASH);
    }
}
