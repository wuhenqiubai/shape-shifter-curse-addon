package net.jackcooper.shapeShifterCurseAddon.compat.jei;

import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import net.jackcooper.shapeShifterCurseAddon.compat.recipeviewer.SscGridClickTransfer;
import net.jackcooper.shapeShifterCurseAddon.compat.recipeviewer.SscTransferPlan.Outcome;
import net.jackcooper.shapeShifterCurseAddon.compat.recipeviewer.SscViewerRecipes;
import net.jackcooper.shapeShifterCurseAddon.compat.recipeviewer.SscViewerRecipes.Crafting;
import net.jackcooper.shapeShifterCurseAddon.compat.recipeviewer.SscViewerRecipes.Process;
import net.jackcooper.shapeShifterCurseAddon.recipe.UpgradeMoisturizerRecipe;
import net.jackcooper.shapeShifterCurseAddon.screen.EnergyBottlerScreenHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.recipe.SmithingTransformRecipe;
import net.minecraft.screen.*;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class SscClickTransferHandler<T extends ScreenHandler, R> implements IRecipeTransferHandler<T, R> {
    private final Class<T> container;
    private final RecipeType<R> type;
    private final IRecipeTransferHandlerHelper helper;

    public SscClickTransferHandler(Class<T> container, RecipeType<R> type, IRecipeTransferHandlerHelper helper) {
        this.container = container;
        this.type = type;
        this.helper = helper;
    }
    @Override public Class<T> getContainerClass() { return container; }
    @Override public Optional<ScreenHandlerType<T>> getMenuType() { return Optional.empty(); }

    @Override
    public RecipeType<R> getRecipeType() {
        return type;
    }

    /**
     * A null result lets JEI run the original handler, including other mods' contributions.
     */
    public static @Nullable Outcome transferVanilla(ScreenHandler menu, Object recipe, boolean checkOnly) {
        if (menu instanceof BrewingStandScreenHandler stand && recipe instanceof IJeiBrewingRecipe brewing) {
            var id = brewing.getUid();
            if (id != null && id.getNamespace().equals("ssc_addon")
                && !brewing.getPotionInputs().isEmpty() && !brewing.getIngredients().isEmpty()) {
                return SscGridClickTransfer.brew(stand, brewing.getPotionInputs().get(0), brewing.getIngredients().get(0), checkOnly);
            }
        }
        // JEI hands over the raw recipe, which no longer carries an id in 1.21; the click plan validates the inputs.
        if (menu instanceof SmithingScreenHandler smith && recipe instanceof SmithingTransformRecipe transform) {
            return SscGridClickTransfer.transfer(smith, transform, checkOnly);
        }
        // A pack can expose the recipe-book upgrade on JEI's ordinary crafting page.
        if (menu instanceof CraftingScreenHandler && recipe instanceof UpgradeMoisturizerRecipe upgrade
            && !upgrade.isIgnoredInRecipeBook()) {
            return SscGridClickTransfer.transfer(menu,
                SscViewerRecipes.examples(Identifier.of("ssc_addon", "portable_moisturizer_upgrade"), upgrade).get(0), checkOnly);
        }
        return null;
    }

    @Override
    public IRecipeTransferError transferRecipe(T menu, R recipe, IRecipeSlotsView slots,
                                                        PlayerEntity player, boolean maxTransfer, boolean doTransfer) {
        Outcome outcome;
        if (recipe instanceof Crafting crafting && SscGridClickTransfer.supports(menu, crafting)) {
            outcome = SscGridClickTransfer.transfer(menu, crafting, !doTransfer);
        } else if (recipe instanceof Process && menu instanceof EnergyBottlerScreenHandler bottler) {
            outcome = SscGridClickTransfer.transferBottle(bottler, !doTransfer);
        } else return helper.createInternalError();
        return outcome == Outcome.SUCCESS ? null : helper.createUserErrorWithTooltip(outcome.error());
    }
}
