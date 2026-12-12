package net.jackcooper.shapeShifterCurseAddon.item;

import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.spell.ScrollData;
import net.jackcooper.shapeShifterCurseAddon.spell.Spell;
import net.jackcooper.shapeShifterCurseAddon.spell.SpellRegistry;
import net.jackcooper.shapeShifterCurseAddon.spell.research.*;
import net.jackcooper.shapeShifterCurseAddon.util.ItemNbt;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;

import java.util.List;

public final class SpellFormationItem extends Item {
    public SpellFormationItem(Settings settings){super(settings);}
    public static ItemStack create(WorldRuneState world,String spell,int level,int[] slots){
        ItemStack stack=new ItemStack(SscAddon.SPELL_FORMATION);var data=ItemNbt.getOrNew(stack);
        data.putUuid("World",world.worldId());data.putInt("Version",SlottedFormation.VERSION);
        ScrollData.writeNewSpellLevel(data,spell,level);data.putIntArray("Slots",slots);ItemNbt.set(stack,data);return stack;
    }
    public static ItemStack createEnhanced(WorldRuneState world,int level,int[] slots,RuneBuildEvaluator.Result result){
        if (!result.valid()) throw new IllegalArgumentException("Invalid rune scheme");
        if (!RuneLayout.hasEnhancements(level, slots, RuneLayout.VERSION))
            return ScrollData.create(result.recipe().spell(), level);
        ItemStack stack=create(world,result.recipe().spell(),level,slots);
        ItemNbt.edit(stack, nbt -> nbt.putInt("Version",RuneLayout.VERSION));
        ItemNbt.edit(stack, nbt -> nbt.put(RuneScheme.KEY,RuneScheme.create(world,level,slots,result)));return stack;
    }
    @Override public Text getName(ItemStack stack){
        var data=ItemNbt.get(stack);Spell spell=data==null?null:SpellRegistry.get(data.getString("Spell"));
        if (spell != null && !RuneScheme.isModified(stack)) return SscAddon.MAGIC_SCROLL.getName(stack);
        return spell==null?super.getName(stack):Text.translatable("research.ssc_addon.slotted.product",Text.translatable(spell.getNameKey()),ScrollData.getLevel(stack))
                .append(Text.translatable("research.ssc_addon.runes.modified_suffix"))
                .formatted(spell.getRarity(ScrollData.getLevel(stack)).color);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> lines, TooltipType tooltipType) {
        if (!RuneScheme.isModified(stack)) {
            SscAddon.MAGIC_SCROLL.appendTooltip(stack, context, lines, tooltipType);
            return;
        }
        RuneTooltips.append(stack,lines);
    }
}