package net.jackcooper.shapeShifterCurseAddon.recipe;

import net.jackcooper.shapeShifterCurseAddon.item.PotionTestTubes;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.item.*;
import net.minecraft.recipe.*;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/** Shapeless bottle + three tubes, keeping the glass bottle in its original grid slot. */
public final class TestTubeFillingRecipe extends SpecialCraftingRecipe {
    public static final RecipeSerializer<TestTubeFillingRecipe> SERIALIZER = new SpecialRecipeSerializer<>(TestTubeFillingRecipe::new);
    public TestTubeFillingRecipe(CraftingRecipeCategory category) { super(category); }
    public static void register() { Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of("ssc_addon", "test_tube_filling"), SERIALIZER); }

    private int bottleSlot(CraftingRecipeInput input) {
        int bottle = -1, tubes = 0;
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.isOf(PotionTestTubes.EMPTY)) tubes++;
            else if (bottle == -1 && stack.getCount() == 1 && PotionTestTubes.isBottle(stack)) bottle = i;
            else return -1;
        }
        return tubes == PotionTestTubes.PORTIONS ? bottle : -1;
    }
    @Override public boolean matches(CraftingRecipeInput inventory, World world) { return bottleSlot(inventory) >= 0; }
    @Override public ItemStack craft(CraftingRecipeInput inventory, RegistryWrapper.WrapperLookup registries) {
        int slot = bottleSlot(inventory);
        return slot < 0 ? ItemStack.EMPTY : PotionTestTubes.divide(inventory.getStackInSlot(slot));
    }
    @Override public DefaultedList<ItemStack> getRemainder(CraftingRecipeInput inventory) {
        var remainder = DefaultedList.ofSize(inventory.getSize(), ItemStack.EMPTY);
        int slot = bottleSlot(inventory);
        if (slot >= 0) remainder.set(slot, new ItemStack(Items.GLASS_BOTTLE));
        return remainder;
    }
    @Override public boolean fits(int width, int height) { return width * height >= 4; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER; }
}