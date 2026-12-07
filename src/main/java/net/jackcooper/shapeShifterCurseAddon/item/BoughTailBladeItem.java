package net.jackcooper.shapeShifterCurseAddon.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;

/**
 * 尾部刀剑：只吃剑类附魔，且拒绝横扫之刃（1.21.1 附魔为数据驱动，用翻译键识别原版附魔）。
 */
public final class BoughTailBladeItem extends BoughTailWeaponItem {
    private static final String SWEEPING_EDGE_KEY = "enchantment.minecraft.sweeping_edge";

    BoughTailBladeItem(String metal, int damage, ToolMaterial material, Item repair) {
        this(metal, damage, material.getDurability(), material.getEnchantability(), repair);
    }

    // 铜没有 ToolMaterial，直接给耐久/附魔度；物品 id 统一是 <金属>_tail_blade。
    BoughTailBladeItem(String metal, int damage, int durability, int enchantability, Item repair) {
        super(metal + "_tail_blade", Head.SPEAR, damage, durability, enchantability, repair);
    }

    public static boolean rejects(Item item, Enchantment enchantment) {
        return isSweepingEdge(enchantment) && item instanceof BoughTailBladeItem;
    }

    public static boolean rejects(Item item, RegistryEntry<Enchantment> enchantment) {
        return enchantment.matchesKey(Enchantments.SWEEPING_EDGE) && item instanceof BoughTailBladeItem;
    }

    private static boolean isSweepingEdge(Enchantment enchantment) {
        if (enchantment == null) return false;
        TextContent content = enchantment.description().getContent();
        return content instanceof TranslatableTextContent translatable && SWEEPING_EDGE_KEY.equals(translatable.getKey());
    }
}
