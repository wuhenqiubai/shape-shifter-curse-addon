package net.jackcooper.shapeShifterCurseAddon.recipe;

import net.jackcooper.shapeShifterCurseAddon.familiar.FamiliarSoul;
import net.jackcooper.shapeShifterCurseAddon.familiar.FamiliarSouls;
import net.jackcooper.shapeShifterCurseAddon.item.RegAddonItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public final class FamiliarSoulRecipe extends SpecialCraftingRecipe {
    private static final TagKey<Item> MEATS = TagKey.of(RegistryKeys.ITEM, Identifier.of("ssc_addon", "familiar_meats"));
    private final boolean meatball;

    public FamiliarSoulRecipe(CraftingRecipeCategory category, boolean meatball) {
        super(category);
        this.meatball = meatball;
    }

    public static List<ItemStack> meatOptions() {
        return Arrays.stream(Ingredient.fromTag(MEATS).getMatchingStacks()).filter(FamiliarSoulRecipe::meat).toList();
    }

    public boolean makesMeatball() {
        return meatball;
    }

    private static boolean meat(ItemStack stack) {
        return stack.isIn(MEATS) && !stack.isOf(Items.ROTTEN_FLESH) && !stack.isIn(ItemTags.FISHES);
    }

    private ItemStack ingredient(CraftingRecipeInput input) {
        if (meatball) {
            if (input.getWidth() != 3 || input.getHeight() != 3 || !input.getStackInSlot(4).isOf(RegAddonItems.FAMILIAR_SOUL_BOTTLE))
                return ItemStack.EMPTY;
            for (int i = 0; i < 9; i++) if (i != 4 && !meat(input.getStackInSlot(i))) return ItemStack.EMPTY;
            return input.getStackInSlot(4);
        }
        ItemStack soul = ItemStack.EMPTY;
        boolean compass = false;
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.isOf(RegAddonItems.FAMILIAR_SOUL) && soul.isEmpty()) soul = stack;
            else if (stack.isOf(Items.COMPASS) && !compass) compass = true;
            else return ItemStack.EMPTY;
        }
        return compass ? soul : ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        ItemStack soul = ingredient(input);
        UUID ownerId = FamiliarSoul.owner(soul);
        if (ownerId == null || FamiliarSoul.id(soul) == null) return false;
        if (!meatball || !(world instanceof ServerWorld server)) return true;
        ServerPlayerEntity owner = server.getServer().getPlayerManager().getPlayer(ownerId);
        // 1.21.1 的 CraftingRecipeInput 不再是 Inventory 实例，无法按槽位反查所属玩家，改由拥有者与配额校验。
        return owner != null && owner.getWorld() == server && !owner.isSpectator()
            && FamiliarSouls.get(server).mayCraftMeatball(owner, soul);
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        return FamiliarSoul.changeItem(ingredient(input), meatball ? RegAddonItems.FAMILIAR_MEATBALL : RegAddonItems.SOUL_COMPASS);
    }

    @Override
    public boolean fits(int width, int height) {
        return meatball ? width == 3 && height == 3 : width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return meatball ? RegAddonRecipeSerializers.FAMILIAR_MEATBALL : RegAddonRecipeSerializers.SOUL_COMPASS;
    }
}
