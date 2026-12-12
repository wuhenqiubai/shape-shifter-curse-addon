package net.jackcooper.shapeShifterCurseAddon.item;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughStance;
import net.jackcooper.shapeShifterCurseAddon.compat.DualAccessoryEquipment;
import net.jackcooper.shapeShifterCurseAddon.forms.BoughForm;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.items.accessory.AccessoryItem;

import java.util.List;

public class BoughTailWeaponItem extends AccessoryItem {
    private static final Identifier ATTACK_DAMAGE_MODIFIER_ID = Identifier.of("ssc_addon", "tail_weapon_attack_damage");
    private static final Identifier ATTACK_SPEED_MODIFIER_ID = Identifier.of("ssc_addon", "tail_weapon_attack_speed");
    public final Head head;
    public final int bonusDamage;
    public final Identifier texture;
    final String path;
    private final AttributeModifiersComponent handAttributes;
    private final int enchantability;
    private final Item repairIngredient;
    BoughTailWeaponItem(String path, Head head, int damage, int durability, int enchantability, Item repairIngredient) {
        super(repairIngredient == Items.NETHERITE_INGOT ? new Settings().maxDamage(durability).fireproof()
            : new Settings().maxDamage(durability));
        this.path = path;
        this.head = head;
        handAttributes = AttributeModifiersComponent.builder()
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, damage, EntityAttributeModifier.Operation.ADD_VALUE),
                AttributeModifierSlot.MAINHAND)
            .add(EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID, head.handSpeedModifier, EntityAttributeModifier.Operation.ADD_VALUE),
                AttributeModifierSlot.MAINHAND)
            .build();
        bonusDamage = damage;
        texture = Identifier.of("ssc_addon", "textures/entity/bough/" + path + ".png");
        this.enchantability = enchantability;
        this.repairIngredient = repairIngredient;
    }

    private static boolean belt(String path) {
        return path.equals("belt") || path.equals("legs/belt") || path.equals("trinket_group_legs-belt");
    }

    public static ItemStack equipped(PlayerEntity player) {
        if (!BoughStance.isBough(player)) return ItemStack.EMPTY;
        for (var slot : DualAccessoryEquipment.effective(player)) {
            if (belt(slot.name()) && slot.stack().getItem() instanceof BoughTailWeaponItem) return slot.stack();
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack mounted(PlayerEntity player) {
        ItemStack belt = equipped(player);
        if (!belt.isEmpty()) return belt;
        ItemStack hand = player.getMainHandStack();
        return hand.getItem() instanceof BoughTailWeaponItem && BoughForm.isProne(player) ? hand : ItemStack.EMPTY;
    }

    public static boolean isHammer(ItemStack stack) {
        return stack.getItem() instanceof BoughTailWeaponItem weapon && weapon.head == Head.HAMMER;
    }

    public static void wearOnHit(ItemStack stack, PlayerEntity player) {
        stack.damage(1, player, EquipmentSlot.MAINHAND);
    }

    // Only the eligibility checks use sword rules. Enchantability and the actual item stay unchanged.
    public static ItemStack enchantmentTarget(ItemStack stack) {
        return stack.getItem() instanceof BoughTailWeaponItem ? Items.IRON_SWORD.getDefaultStack() : stack;
    }

    @Override
    public AttributeModifiersComponent getAttributeModifiers() {
        return handAttributes;
    }

    @Override
    public boolean canEquip(ItemStack stack, LivingEntity wearer, SlotData destination) {
        if (!belt(destination.slot().getPath())) return false;
        for (var slot : DualAccessoryEquipment.slots(wearer)) {
            if (belt(slot.name()) && slot.stack().getItem() instanceof BoughTailWeaponItem
                && !destination.equals(slot.data())) return false;
        }
        return true;
    }

    @Override
    public int getEnchantability() {
        return enchantability;
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(repairIngredient);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof PlayerEntity player && BoughStance.contactAccessory(player) == stack) {
            wearOnHit(stack, player);
        } else {
            stack.damage(1, attacker, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        boolean hammer = head == Head.HAMMER;
        tooltip.add(Text.translatable(hammer ? "item.ssc_addon.meteor_hammer.bonus" : "item.ssc_addon.tail_blade.bonus",
                bonusDamage).formatted(Formatting.DARK_GREEN));
        tooltip.add(Text.translatable(hammer ? "item.ssc_addon.tail_blade.equipment" : "item.ssc_addon.tail_blade.sweep")
                .formatted(Formatting.GRAY));
        super.appendTooltip(stack, context, tooltip, type);
    }

    public enum Head {
        SPEAR("bough_tail_blade", -2.4), HAMMER("meteor_hammer", -3.0);

        public final Identifier model;
        final double handSpeedModifier;

        Head(String model, double handSpeedModifier) {
            this.model = Identifier.of("ssc_addon", "geo/equipment/" + model + ".geo.json");
            this.handSpeedModifier = handSpeedModifier;
        }
    }
}
