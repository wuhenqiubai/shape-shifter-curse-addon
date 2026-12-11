package net.jackcooper.shapeShifterCurseAddon.item;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;

/**
 * 1.21.1 的 ArmorMaterial 已是 record，按原版 ArmorMaterials 的方式注册成 RegistryEntry。
 */
final class OrcafisScaleArmorMaterial {
    static final RegistryEntry<ArmorMaterial> INSTANCE = Registry.registerReference(
        Registries.ARMOR_MATERIAL, Identifier.of("ssc_addon", "orcafis_scale"),
        new ArmorMaterial(defense(), 15, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.ofItems(RegAddonItems.ORCAFIS_SCALE),
            List.of(new ArmorMaterial.Layer(Identifier.of("ssc_addon", "orcafis_scale"))), 3.0F, 0.1F));

    private static EnumMap<ArmorItem.Type, Integer> defense() {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, 3);
        map.put(ArmorItem.Type.CHESTPLATE, 8);
        map.put(ArmorItem.Type.LEGGINGS, 6);
        map.put(ArmorItem.Type.BOOTS, 3);
        map.put(ArmorItem.Type.BODY, 11);
        return map;
    }

    private OrcafisScaleArmorMaterial() {
    }
}
