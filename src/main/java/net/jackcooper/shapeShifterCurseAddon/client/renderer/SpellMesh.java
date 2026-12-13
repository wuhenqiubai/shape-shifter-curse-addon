package net.jackcooper.shapeShifterCurseAddon.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.*;
import org.joml.Matrix4f;

import java.util.function.Consumer;

/**
 * Fixed position/color quads. Only their model matrix changes between frames.
 */
final class SpellMesh {
    private final Consumer<VertexConsumer> build;
    private VertexBuffer buffer;

    SpellMesh(Consumer<VertexConsumer> build) {
        this.build = build;
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (buffer != null) buffer.close();
        });
    }

    void draw(Matrix4f transform) {
        BufferRenderer.resetCurrentVertexBuffer();
        try {
            if (buffer == null) {
                BufferBuilder upload = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                build.accept(upload);
                buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                buffer.bind();
                buffer.upload(upload.end());
            } else {
                buffer.bind();
            }
            Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(transform);
            buffer.draw(view, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        } finally {
            VertexBuffer.unbind();
        }
    }
}
