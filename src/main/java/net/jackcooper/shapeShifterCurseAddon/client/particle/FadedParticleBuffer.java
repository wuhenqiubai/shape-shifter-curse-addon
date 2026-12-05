package net.jackcooper.shapeShifterCurseAddon.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.lwjgl.opengl.GL11;

/** Faded particles blend with the scene without becoming opaque occluders in its depth buffer. */
public final class FadedParticleBuffer {
    private BufferBuilder vertices;

    public BufferBuilder vertices() {
        if (vertices == null) {
            vertices = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
        }
        return vertices;
    }

    public BuiltBuffer end() {
        if (vertices == null) return null;
        BuiltBuffer built = vertices.endNullable();
        vertices = null;
        return built;
    }

    public void draw() {
        BuiltBuffer built = end();
        if (built == null) return;
        if (built.getDrawParameters() == null || built.getDrawParameters().vertexCount() == 0) {
            built.close();
            return;
        }
        // Geometry construction only fills CPU buffers. Change the mask at GPU submission, not
        // around Particle.buildGeometry, and retain depth testing against blocks/entities.
        boolean writeDepth = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        RenderSystem.depthMask(false);
        try {
            BufferRenderer.drawWithGlobalProgram(built);
        } finally {
            RenderSystem.depthMask(writeDepth);
        }
    }

    public void discard() {
        BuiltBuffer built = end();
        if (built != null) built.close();
    }
}
