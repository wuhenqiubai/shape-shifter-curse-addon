package net.jackcooper.shapeShifterCurseAddon.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeMatcher;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.input.RecipeInput;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapedRecipe;

import java.util.List;

/**
 * 月环祭坛：3x3 内四角与中心固定，四边可互换（原版形状匹配不允许这种位移）。
 */
public final class MoonRingAltarRecipe extends AltarShapedRecipe {
    private MoonRingAltarRecipe(AltarShapedRecipe base) {
        super(base.pattern, base.output, base.catalyst, base.recipeTime, base.fuelCostPerTick,
            base.requireAdvancement, base.copyEnchantmentsFrom);
        // 3x3 约束在 matches 内按槽位校验，这里不再重复抛异常。
    }

    @Override
    public boolean matches(RecipeInput input, World world) {
        if (catalyst != null && input.getSize() > 9 && !catalyst.test(input.getStackInSlot(9))) return false;
        RecipeMatcher materials = new RecipeMatcher();
        List<Ingredient> ingredients = getIngredients();
        int slots = Math.min(9, input.getSize());
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = input.getStackInSlot(slot);
            // 3x3 网格里角与中心是偶数下标，只允许四条边互换。
            if (slot % 2 == 0 && (slot >= ingredients.size() || !ingredients.get(slot).test(stack))) {
                return false;
            }
            materials.addInput(stack, 1);
        }
        return materials.match(this, null);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RegAddonRecipeSerializers.MOON_RING_ALTAR;
    }

    /**
     * 复用 SSCU 的基础祭坛序列化，再把结果映射成本类。
     */
    public static final class Serializer implements RecipeSerializer<MoonRingAltarRecipe> {
        private final AltarShapedRecipe.Serializer base = new AltarShapedRecipe.Serializer();

        @Override
        public MapCodec<MoonRingAltarRecipe> codec() {
            return base.codec().xmap(MoonRingAltarRecipe::new, recipe -> recipe);
        }

        @Override
        public PacketCodec<RegistryByteBuf, MoonRingAltarRecipe> packetCodec() {
            return base.packetCodec().xmap(MoonRingAltarRecipe::new, recipe -> recipe);
        }
    }
}
