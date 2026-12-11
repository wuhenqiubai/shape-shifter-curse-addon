package net.jackcooper.shapeShifterCurseAddon.item;

import de.dafuqs.additionalentityattributes.AdditionalEntityAttributes;
import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.PowerTypeRegistry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.List;

public final class OrcafisScaleArmorItem extends ArmorItem {
    private static final Identifier SET_SOURCE = Identifier.of("ssc_addon", "orcafis_scale_armor");
    private static final Identifier AQUA_AFFINITY = Identifier.of("shape-shifter-curse", "aqua_affinity");
    private static final EntityAttributeModifier SWIM_SPEED = new EntityAttributeModifier(
        Identifier.of("ssc_addon", "orcafis_scale_swim"), 0.2,
        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    OrcafisScaleArmorItem(Type type) {
        super(OrcafisScaleArmorMaterial.INSTANCE, type, new Settings().fireproof());
    }

    public static double swimTargetY(PlayerEntity player, double targetY) {
        return player.getAttributeInstance(AdditionalEntityAttributes.WATER_SPEED).hasModifier(SWIM_SPEED.id())
            ? targetY * (1.0 + SWIM_SPEED.value()) : targetY;
    }

    public static void tickSetBonus(ServerPlayerEntity player) {
        boolean equipped = player.getEquippedStack(EquipmentSlot.HEAD).isOf(RegAddonItems.ORCAFIS_SCALE_HELMET)
                && player.getEquippedStack(EquipmentSlot.CHEST).isOf(RegAddonItems.ORCAFIS_SCALE_CHESTPLATE)
                && player.getEquippedStack(EquipmentSlot.LEGS).isOf(RegAddonItems.ORCAFIS_SCALE_LEGGINGS)
                && player.getEquippedStack(EquipmentSlot.FEET).isOf(RegAddonItems.ORCAFIS_SCALE_BOOTS);

        // 与美西螈形态共用同一能力。脱甲只移除套装提供的来源。
        PowerHolderComponent powers = PowerHolderComponent.KEY.get(player);
        PowerType<?> mining = PowerTypeRegistry.get(AQUA_AFFINITY);
        if (equipped != powers.hasPower(mining, SET_SOURCE)) {
            if (equipped) powers.addPower(mining, SET_SOURCE);
            else powers.removePower(mining, SET_SOURCE);
            powers.sync();
        }

        EntityAttributeInstance speed = player.getAttributeInstance(AdditionalEntityAttributes.WATER_SPEED);
        boolean swimming = equipped && player.isSwimming() && player.isSubmergedIn(FluidTags.WATER);
        if (swimming != speed.hasModifier(SWIM_SPEED.id())) {
            if (swimming) speed.addTemporaryModifier(SWIM_SPEED);
            else speed.removeModifier(SWIM_SPEED);
        }

        if (!equipped) return;
        StatusEffectInstance breathing = player.getStatusEffect(StatusEffects.WATER_BREATHING);
        if (breathing == null || (breathing.getAmplifier() == 0 && breathing.isDurationBelow(2))) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 20, 0, true, false, true));
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.ssc_addon.orcafis_scale_set").formatted(Formatting.AQUA));
        tooltip.add(Text.translatable("tooltip.ssc_addon.orcafis_scale_mining").formatted(Formatting.AQUA));
    }
}
