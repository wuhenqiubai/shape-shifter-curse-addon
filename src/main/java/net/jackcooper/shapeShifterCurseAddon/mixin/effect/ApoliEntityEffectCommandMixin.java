package net.jackcooper.shapeShifterCurseAddon.mixin.effect;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.CommandDispatcher;
import io.github.apace100.apoli.power.factory.action.EntityActions;
import net.jackcooper.shapeShifterCurseAddon.ability.PowerEffectCommands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityActions.class)
abstract class ApoliEntityEffectCommandMixin {
    @WrapOperation(method = "lambda$register$14", require = 0, at = @At(value = "INVOKE", remap = false,
        target = "Lcom/mojang/brigadier/CommandDispatcher;execute(Ljava/lang/String;Ljava/lang/Object;)I"))
    private static int ssca$executePowerCommand(CommandDispatcher<?> dispatcher, String command, Object source,
                                                Operation<Integer> original) {
        return PowerEffectCommands.execute(() -> original.call(dispatcher, command, source));
    }
}
