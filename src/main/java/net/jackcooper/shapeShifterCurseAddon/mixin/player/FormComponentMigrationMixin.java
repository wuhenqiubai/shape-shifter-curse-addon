package net.jackcooper.shapeShifterCurseAddon.mixin.player;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughStance;
import net.jackcooper.shapeShifterCurseAddon.forms.BoughForm;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdMigration;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在玩家存档侧做形态 ID 迁移与树妖姿态持久化。
 * SSCU 的组件方法是 Mojmap 类型，无法在其类上写 Yarn handler，故改挂 PlayerEntity（Yarn 类型）。
 */
@Mixin(PlayerEntity.class)
abstract class FormComponentMigrationMixin {
    @Unique
    private static void ssca$refreshDefender(PlayerFormComponent component, ServerPlayerEntity player) {
        if (player.getWorld() instanceof ServerWorld world) {
            boolean prone = component.nowForm instanceof BoughForm && component.nowForm.getBodyType() == PlayerFormBodyType.FERAL;
            BoughStance.updateDefender(world, player, prone);
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void ssca$migrateOnLoad(NbtCompound nbt, CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayerEntity player)) return;
        PlayerFormComponent component = PlayerFormComponent.COMPONENT.get(player);
        if (component == null) return;
        Identifier canonical = FormIdMigration.canonical(component.nowForm.getFormID());
        if (canonical != null && !canonical.equals(component.nowForm.getFormID())) {
            component.setForm(canonical);
        }
        Identifier fallback = FormIdMigration.canonical(component.getFallbackForm().getFormID());
        if (fallback != null && !fallback.equals(component.getFallbackForm().getFormID())) {
            component.setFallbackForm(fallback);
        }
        if (nbt.getBoolean(BoughForm.PRONE_TAG) && component.nowForm instanceof BoughForm) {
            BoughForm.restoreProne(component);
        }
        ssca$refreshDefender(component, player);
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void ssca$savePosture(NbtCompound nbt, CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayerEntity player)) return;
        PlayerFormComponent component = PlayerFormComponent.COMPONENT.get(player);
        IForm form = component == null ? null : component.nowForm;
        if (form instanceof BoughForm && form.getBodyType() == PlayerFormBodyType.FERAL) {
            nbt.putBoolean(BoughForm.PRONE_TAG, true);
        } else {
            nbt.remove(BoughForm.PRONE_TAG);
        }
    }
}
