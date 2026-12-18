package net.jackcooper.shapeShifterCurseAddon.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** 1.21 移除了 DrawContext.drawNineSlicedTexture，这里按原版九宫格语义补回面板绘制。 */
final class GuiPanel {
    private static final int SLICE = 4;
    private static final int SOURCE_WIDTH = 248;
    private static final int SOURCE_HEIGHT = 166;
    private static final int TEXTURE_WIDTH = 256;
    private static final int TEXTURE_HEIGHT = 256;

    private GuiPanel() {
    }

    static void draw(DrawContext ctx, Identifier texture, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        int left = Math.min(SLICE, width / 2);
        int right = Math.min(SLICE, width / 2);
        int top = Math.min(SLICE, height / 2);
        int bottom = Math.min(SLICE, height / 2);
        int centerWidth = width - left - right;
        int centerHeight = height - top - bottom;
        int sourceCenterWidth = SOURCE_WIDTH - left - right;
        int sourceCenterHeight = SOURCE_HEIGHT - top - bottom;

        blit(ctx, texture, x, y, left, top, 0, 0, left, top);
        blit(ctx, texture, x + left, y, centerWidth, top, left, 0, sourceCenterWidth, top);
        blit(ctx, texture, x + width - right, y, right, top, SOURCE_WIDTH - right, 0, right, top);

        blit(ctx, texture, x, y + top, left, centerHeight, 0, top, left, sourceCenterHeight);
        blit(ctx, texture, x + left, y + top, centerWidth, centerHeight, left, top, sourceCenterWidth, sourceCenterHeight);
        blit(ctx, texture, x + width - right, y + top, right, centerHeight, SOURCE_WIDTH - right, top, right, sourceCenterHeight);

        blit(ctx, texture, x, y + height - bottom, left, bottom, 0, SOURCE_HEIGHT - bottom, left, bottom);
        blit(ctx, texture, x + left, y + height - bottom, centerWidth, bottom, left, SOURCE_HEIGHT - bottom, sourceCenterWidth, bottom);
        blit(ctx, texture, x + width - right, y + height - bottom, right, bottom,
                SOURCE_WIDTH - right, SOURCE_HEIGHT - bottom, right, bottom);
    }

    private static void blit(DrawContext ctx, Identifier texture, int x, int y, int width, int height,
                             int u, int v, int regionWidth, int regionHeight) {
        if (width <= 0 || height <= 0 || regionWidth <= 0 || regionHeight <= 0) return;
        ctx.drawTexture(texture, x, y, width, height, u, v, regionWidth, regionHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
