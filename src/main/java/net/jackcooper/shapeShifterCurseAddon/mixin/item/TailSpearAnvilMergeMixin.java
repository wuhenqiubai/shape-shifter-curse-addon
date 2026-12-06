package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.jackcooper.shapeShifterCurseAddon.item.BoughTailBladeItem;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 创造模式会跳过 isAcceptableItem：铁砧在给牺牲书定价前先剔除尾部刀剑不该拿的附魔。
 */
@Mixin(AnvilScreenHandler.class)
abstract class TailSpearAnvilMergeMixin {
    @ModifyExpressionValue(method = "updateResult", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/enchantment/EnchantmentHelper;getEnchantments(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/component/type/ItemEnchantmentsComponent;", ordinal = 1))
    private ItemEnchantmentsComponent ssca$tailSpearBook(ItemEnchantmentsComponent incoming) {
        ItemStack target = ((AnvilScreenHandler) (Object) this).getSlot(0).getStack();
        if (!(target.getItem() instanceof BoughTailBladeItem)) return incoming;
        ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(incoming);
        builder.remove(entry -> BoughTailBladeItem.rejects(target.getItem(), entry));
        return builder.build();
    }
}
