package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.jackcooper.shapeShifterCurseAddon.item.BoughTailBladeItem;
import net.jackcooper.shapeShifterCurseAddon.item.BoughTailWeaponItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 尾部刀剑借用铁剑的 supported_items 判定，从而获得剑类附魔。
 */
@Mixin(Enchantment.class)
abstract class TailBladeAnvilMixin {
    @ModifyExpressionValue(method = "isAcceptableItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/item/ItemStack;getRegistryEntry()Lnet/minecraft/registry/entry/RegistryEntry;"))
    private RegistryEntry<Item> ssca$tailBladeSwordEnchantments(RegistryEntry<Item> entry) {
        Item item = entry.value();
        if (BoughTailBladeItem.rejects(item, (Enchantment) (Object) this)) return entry;
        return item instanceof BoughTailWeaponItem ? Registries.ITEM.getEntry(Items.IRON_SWORD) : entry;
    }
}
