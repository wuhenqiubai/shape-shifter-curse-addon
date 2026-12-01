package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import net.jackcooper.shapeShifterCurseAddon.client.NeoClient;
import net.jackcooper.shapeShifterCurseAddon.client.hud.SpellbookHudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class SpellbookHudLayerMixin {
    @Inject(method = "renderChat", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/hud/ChatHud;render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V"))
    private void ssca$spellbookBeforeChat(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        SpellbookHudRenderer.renderBeforeChat(context, MinecraftClient.getInstance().getRenderTickCounter());
        NeoClient.renderPixelBarBeforeChat(context, tickCounter.getTickDelta(true));
    }
}