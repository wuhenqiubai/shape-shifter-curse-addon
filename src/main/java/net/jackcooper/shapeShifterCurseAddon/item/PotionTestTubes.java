package net.jackcooper.shapeShifterCurseAddon.item;

import io.github.apace100.apoli.component.PowerHolderComponent;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.effect.RegAddonEffects;
import net.jackcooper.shapeShifterCurseAddon.spell.NeoRuntime;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdMigration;
import net.jackcooper.shapeShifterCurseAddon.util.ItemNbt;
import net.jackcooper.shapeShifterCurseAddon.util.PotionStacks;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import net.onixary.shapeShifterCurseFabric.additional_power.ModifyPotionStackPower;
import net.onixary.shapeShifterCurseFabric.data.CodexData;
import net.onixary.shapeShifterCurseFabric.items.RegCustomPotions;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.status_effects.CTPUtils;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** One bottle is divided into three doses. Original potion NBT stays intact; scaling occurs on use. */
public final class PotionTestTubes {
    public static final int PORTIONS = 3;
    public static final int DEFAULT_STACK_LIMIT = 3;
    public static final int POWER_STACK_LIMIT = 16;
    private static final String BOTTLE_TICKS = "TestTubeBottleUseTicks";
    public static final Item EMPTY = new Item(new Item.Settings().maxCount(64));
    public static final FilledTube FILLED = new FilledTube();
    public static final StatusEffect RELIEF = new StatusEffect(StatusEffectCategory.BENEFICIAL, MoonDustReliefItem.COLOR) {
        @Override public boolean isInstant() { return true; }
        @Override public void applyInstantEffect(@Nullable Entity source, @Nullable Entity attacker,
                                                LivingEntity target, int amplifier, double proximity) {
            if (target instanceof ServerPlayerEntity player && Double.isFinite(proximity) && proximity > 0) {
                NeoRuntime.relieve(player, MoonDustReliefItem.BOTTLE.relief() / PORTIONS * Math.min(1, proximity));
            }
        }
    };
    public static final Potion MOON_DUST = new Potion(new StatusEffectInstance(SscAddon.entry(RELIEF), 1));

    private PotionTestTubes() {}

    /** 空试管是普通材料；只有装药试管使用玩家的药水堆叠资格。 */
    public static boolean isFilledTube(ItemStack stack) {
        return stack.isOf(FILLED) || stack.isOf(MoonDustReliefItem.VIAL);
    }

    /** 月尘瓶装与装药试管共用玩家资格，但各自保留不同的基础和提升上限。 */
    public static boolean hasCustomStackLimit(ItemStack stack) {
        return isFilledTube(stack) || MoonDustReliefItem.isBottled(stack);
    }

    /** 瓶装按power的数量，试管按3/16；水瓶限定power不扩大到其它药液。 */
    public static int stackLimit(ItemStack stack, @Nullable PlayerEntity player) {
        if (!hasCustomStackLimit(stack)) return stack.getMaxCount();
        boolean tube = isFilledTube(stack);
        if (player == null) return tube ? DEFAULT_STACK_LIMIT : 1;
        boolean water = stack.isOf(FILLED) && PotionStacks.isPotion(stack, Potions.WATER.value());
        int count = PowerHolderComponent.getPowers(player, ModifyPotionStackPower.class).stream()
                .filter(power -> power.isActive() && (!power.isOnlyWaterPotion() || water))
                .mapToInt(ModifyPotionStackPower::getCount).max().orElse(1);
        return tube ? count > 1 ? POWER_STACK_LIMIT : DEFAULT_STACK_LIMIT : Math.max(1, count);
    }

    public static void register() {
        Registry.register(Registries.ITEM, Identifier.of("ssc_addon", "test_tube"), EMPTY);
        Registry.register(Registries.ITEM, Identifier.of("ssc_addon", "test_tube_potion"), FILLED);
        Registry.register(Registries.STATUS_EFFECT, Identifier.of("ssc_addon", "moon_dust_tube_relief"), RELIEF);
        Registry.register(Registries.POTION, Identifier.of("ssc_addon", "moon_dust_tube"), MOON_DUST);
        PotionCarrierVisibility.register();
    }

    public static boolean isBottle(ItemStack stack) {
        return stack.isOf(MoonDustReliefItem.BOTTLE) || stack.getItem() instanceof PotionItem
                && !(stack.getItem() instanceof SplashPotionItem)
                && !(stack.getItem() instanceof LingeringPotionItem) && !stack.isOf(FILLED)
                && !PotionStacks.isPotion(stack, MOON_DUST)
            && !PotionStacks.isPotion(stack, RegAddonEffects.UNIVERSAL_ENERGY_POTION)
                && PotionTubeDose.isDivisible(stack);
    }

    public static ItemStack divide(ItemStack bottle) {
        if (!isBottle(bottle)) return ItemStack.EMPTY;
        boolean moon = bottle.isOf(MoonDustReliefItem.BOTTLE);
        ItemStack out = new ItemStack(moon ? MoonDustReliefItem.VIAL : FILLED, PORTIONS);
        if (ItemNbt.has(bottle)) ItemNbt.set(out, ItemNbt.get(bottle));
        ItemNbt.edit(out, nbt -> nbt.putInt(BOTTLE_TICKS, bottle.getItem().getMaxUseTime(bottle, null)));
        if (moon) {
            ItemNbt.edit(out, nbt -> {
                nbt.remove("Potion");
                // The old moon-dust bottle has no ordinary potion payload. Never double its relief effect.
                nbt.remove("CustomPotionEffects");
                if (!nbt.contains("CustomPotionColor")) nbt.putInt("CustomPotionColor", MoonDustReliefItem.COLOR);
            });
        }
        return out;
    }

    public static int drinkTicks(int bottleTicks) {
        return Math.max(1, (int) Math.ceil(Math.max(1, bottleTicks) * .4));
    }

    /** 查看器按实际药水区分试管；改名、药液染色和分装计时不应拆分同一种药水。 */
    public static NbtCompound subtypeData(ItemStack stack) {
        NbtCompound result = new NbtCompound();
        var potion = PotionStacks.potionOrNull(stack);
        if (potion != null) result.putString("Potion", Registries.POTION.getId(potion.value()).toString());
        NbtCompound custom = ItemNbt.get(stack);
        if (custom != null) {
            var effects = custom.getList("CustomPotionEffects", 10);
            if (!effects.isEmpty()) result.put("CustomPotionEffects", effects.copy());
            if (custom.contains("targetForm", 8)) {
                String form = custom.getString("targetForm");
                result.putString("targetForm", FormIdMigration.canonical(form));
            }
        }
        return result;
    }

    /** 每种基础药水都有对应分装示例，避免仅三种示例让其它药水查不到配方。 */
    public static List<ItemStack> fillingBottles() {
        List<ItemStack> result = new ArrayList<>();
        result.add(new ItemStack(MoonDustReliefItem.BOTTLE));
        Registries.POTION.stream().filter(p -> p != MOON_DUST).forEach(p -> {
            var bottle = PotionStacks.setPotion(new ItemStack(Items.POTION), p);
            if (isBottle(bottle)) result.add(bottle);
        });
        return result;
    }

    public static ItemStack moonDustStack() {
        ItemStack result = divide(new ItemStack(MoonDustReliefItem.BOTTLE));
        result.setCount(1);
        return result;
    }

    /** 无药效的水管、粗制药水管不占侧栏；持有它们时仍能查询实际分装配方。 */
    public static List<ItemStack> viewerStacks() {
        return fillingBottles().stream().filter(b -> b.isOf(MoonDustReliefItem.BOTTLE)
                || !PotionStacks.effects(b).isEmpty()).map(b -> {
                    ItemStack tube = divide(b); tube.setCount(1); return tube;
                }).toList();
    }

    public static List<StatusEffectInstance> doseEffects(ItemStack stack) {
        List<StatusEffectInstance> result = new ArrayList<>();
        for (var effect : PotionStacks.effects(stack)) {
            if (effect.getEffectType().value().isInstant()) result.add(new StatusEffectInstance(effect));
            else {
                NbtCompound nbt = (NbtCompound) effect.writeNbt();
                // Preserve flags and any hidden weaker effect, scaling its duration as well.
                for (NbtCompound part = nbt;; part = part.getCompound("HiddenEffect")) {
                    int duration = part.getInt("Duration");
                    if (duration > 0) part.putInt("Duration", Math.max(1, (int)(((long)duration + PORTIONS - 1) / PORTIONS)));
                    if (!part.contains("HiddenEffect", 10)) break;
                }
                var scaled = StatusEffectInstance.fromNbt(nbt);
                if (scaled != null) result.add(scaled);
            }
        }
        return result;
    }

    public static final class FilledTube extends PotionItem {
        private FilledTube() { super(new Item.Settings().maxCount(DEFAULT_STACK_LIMIT)); }

        @Override public ItemStack getDefaultStack() {
            var result = divide(PotionStacks.setPotion(new ItemStack(Items.POTION), Potions.HEALING));
            result.setCount(1);
            return result;
        }

        @Override public int getMaxUseTime(ItemStack stack, LivingEntity user) {
            if (PotionStacks.isPotion(stack, MOON_DUST)) return drinkTicks(MoonDustReliefItem.BOTTLE.getMaxUseTime(new ItemStack(MoonDustReliefItem.BOTTLE),user));
            NbtCompound custom = ItemNbt.getOrNew(stack);
            int ticks = custom.contains(BOTTLE_TICKS) ? custom.getInt(BOTTLE_TICKS) : 32;
            return drinkTicks(ticks);
        }

        @Override public Text getName(ItemStack stack) {
            if (PotionStacks.isPotion(stack, MOON_DUST)) return Text.translatable("item.ssc_addon.moon_dust_vial");
            if (PotionStacks.isPotion(stack, Potions.WATER.value())) return Text.translatable("item.ssc_addon.test_tube_water");
            if (PotionStacks.potionOrNull(stack) == null) return Text.translatable("item.ssc_addon.test_tube_potion_empty");
            ItemStack bottle = new ItemStack(Items.POTION);
            if (ItemNbt.has(stack)) ItemNbt.set(bottle, ItemNbt.get(stack));
            return Text.translatable("item.ssc_addon.test_tube_potion", bottle.getName());
        }

        @Override public ActionResult useOnBlock(ItemUsageContext context) {
            // Vanilla PotionItem turns water and dirt into mud, returning a glass bottle. Tubes only drink.
            return ActionResult.PASS;
        }

        @Override public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (stack.isEmpty() || !stack.isOf(this)) return stack;
            PlayerEntity player = user instanceof PlayerEntity p ? p : null;
            if (player instanceof ServerPlayerEntity serverPlayer) Criteria.CONSUME_ITEM.trigger(serverPlayer, stack);
            if (!world.isClient) {
                if (player != null) {
                    var form = CTPUtils.getCTPFormIDFromNBT(ItemNbt.get(stack));
                    if (form != null) CTPUtils.setTransformativePotionForm(player, form);
                }
                for (var effect : doseEffects(stack)) {
                    if (effect.getEffectType().value().isInstant()) {
                        double dose = effect.getEffectType() == RELIEF ? 1 : 1.0 / PORTIONS;
                        PotionTubeDose.applyInstant(effect, player, user, dose);
                    } else user.addStatusEffect(effect);
                }
            }
            if (player != null) player.incrementStat(Stats.USED.getOrCreateStat(this));
            user.emitGameEvent(GameEvent.DRINK);
            if (player == null || !player.getAbilities().creativeMode) {
                stack.decrement(1);
                if (stack.isEmpty()) return new ItemStack(EMPTY);
                if (player != null) player.getInventory().offerOrDrop(new ItemStack(EMPTY));
            }
            return stack;
        }

        @Override public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> lines, TooltipType type) {
            if (PotionStacks.isPotion(stack, MOON_DUST)) {
                lines.add(Text.translatable("tooltip.ssc_addon.moon_dust_relief", (int)(MoonDustReliefItem.BOTTLE.relief() / PORTIONS)).formatted(Formatting.AQUA));
            } else {
                ItemStack shown = new ItemStack(Items.POTION);
                PotionStacks.setEffects(shown, doseEffects(stack));
                PotionStacks.contents(shown).buildTooltip(lines::add, 1f, 20f);
                if (PotionStacks.isPotion(stack, RegCustomPotions.CUSTOM_STATUE_FORM_POTION)) {
                    var form = CTPUtils.getCTPFormIDFromNBT(ItemNbt.get(stack));
                    if (form != null) {
                        var target = RegPlayerForms.getPlayerFormOrDefault(form,
                            RegPlayerForms.ORIGINAL_BEFORE_ENABLE);
                        lines.add(Text.translatable("tooltip.shape_shifter_curse.potion_target_form").append(
                            target.getContentText(CodexData.ContentType.NAME)));
                    }
                }
            }
            lines.add(Text.translatable("tooltip.ssc_addon.test_tube_dose").formatted(Formatting.GRAY));
            lines.add(Text.translatable("tooltip.ssc_addon.test_tube_stack").formatted(Formatting.GRAY));
            if (PotionStacks.isPotion(stack, Potions.WATER.value()) && PotionStacks.effects(stack).isEmpty()) {
                lines.add(Text.translatable("tooltip.ssc_addon.test_tube_water").formatted(Formatting.GRAY));
            }
        }
    }
}