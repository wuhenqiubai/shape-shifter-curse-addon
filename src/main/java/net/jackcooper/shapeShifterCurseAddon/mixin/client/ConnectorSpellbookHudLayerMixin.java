package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import net.jackcooper.shapeShifterCurseAddon.client.NeoClient;
import net.jackcooper.shapeShifterCurseAddon.client.hud.SpellbookHudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 已禁用：NeoForge 21.1 无 ForgeGui/renderChat（改由 GuiLayerManager 接管），MixinSelection.select 直接返回 false。
 */
@Pseudo
@Mixin(targets = "net.minecraftforge.client.gui.overlay.ForgeGui", remap = false)
public abstract class ConnectorSpellbookHudLayerMixin {
    @Inject(method = "renderChat", at = @At("HEAD"), remap = false, require = 0)
    private void ssca$renderBeforeForgeChat(int width, int height, DrawContext context, CallbackInfo ci) {
        float tickDelta = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true);
        SpellbookHudRenderer.renderBeforeChat(context, MinecraftClient.getInstance().getRenderTickCounter());
        NeoClient.renderPixelBarBeforeChat(context, tickDelta);
    }
}
