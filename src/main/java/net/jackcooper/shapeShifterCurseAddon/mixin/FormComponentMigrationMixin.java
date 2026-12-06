package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughStance;
import net.jackcooper.shapeShifterCurseAddon.forms.BoughForm;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 形态切换后刷新树妖防御者状态。
 */
@Mixin(value = PlayerFormComponent.class, remap = false)
public abstract class FormComponentMigrationMixin {
    @Inject(target = {@Desc(value = "setForm", args = IForm.class), @Desc(value = "setForm", args = Identifier.class),
        @Desc("clear")}, at = @At("RETURN"), remap = false, require = 0)
    private void ssca$formAssigned(CallbackInfo ci) { ssca$updateBoughDefender(); }

    @Unique private void ssca$updateBoughDefender() {
        var component = (PlayerFormComponent)(Object)this;
        if (component.player instanceof ServerPlayerEntity player && player.getWorld() instanceof ServerWorld world) {
            boolean prone = component.nowForm instanceof BoughForm && component.nowForm.getBodyType() == PlayerFormBodyType.FERAL;
            BoughStance.updateDefender(world, player, prone);
        }
    }
}
