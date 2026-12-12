package net.jackcooper.shapeShifterCurseAddon.compat.recipeviewer;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.onixary.shapeShifterCurseFabric.recipes.RecipeUtils;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapedRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapelessRecipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.recipe.RecipeEntry;

public record AltarViewerRecipe(Identifier id, List<Ingredient> grid, Ingredient catalyst, ItemStack fuel,
                                ItemStack output, Text time, boolean shapeless) {
    public static List<AltarViewerRecipe> list(RecipeManager manager) {
        List<AltarViewerRecipe> recipes = new ArrayList<>();
        for (RecipeEntry<AltarRecipe> entry : manager.listAllOfType(RecipeUtils.ALTAR_RECIPE)) {
            if (!entry.id().getNamespace().equals("ssc_addon")) continue;
            AltarRecipe recipe = entry.value();
            if (recipe instanceof AltarShapedRecipe shaped) {
                recipes.add(from(entry.id(), shaped, (int) Math.round(Math.sqrt(shaped.getIngredients().size())), shaped.catalyst, shaped.output, false));
            } else if (recipe instanceof AltarShapelessRecipe shapeless) {
                recipes.add(from(entry.id(), shapeless, 3, shapeless.catalyst, shapeless.output, true));
            }
        }
        return recipes;
    }

    private static AltarViewerRecipe from(Identifier id, AltarRecipe recipe, int width, Ingredient catalyst,
                                          ItemStack output, boolean shapeless) {
        List<Ingredient> grid = new ArrayList<>(Collections.nCopies(9, Ingredient.EMPTY));
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            grid.set(i / width * 3 + i % width, recipe.getIngredients().get(i));
        }
        int dust = (recipe.totalFuelUsage() + 799) / 800;
        Text time = Text.translatable("gui.shape_shifter_curse.jei.altar.time", recipe.recipeTime() / 20f);
        return new AltarViewerRecipe(id, grid, catalyst == null ? Ingredient.EMPTY : catalyst,
            new ItemStack(RegCustomItem.UNTREATED_MOONDUST, dust), output, time, shapeless);
    }
}
