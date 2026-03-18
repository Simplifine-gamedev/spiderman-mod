package com.spiderman.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.spiderman.web.WebConnection;
import com.spiderman.web.WebManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class WebRenderer {

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(WebRenderer::renderWebs);
    }

    private static void renderWebs(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }

        // Render web for local player
        renderWebForPlayer(context, client.player);

        // Render webs for other players
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player != client.player) {
                renderWebForPlayer(context, player);
            }
        }
    }

    private static void renderWebForPlayer(WorldRenderContext context, PlayerEntity player) {
        WebConnection connection = WebManager.getInstance().getConnection(player);
        if (connection == null) {
            return;
        }

        Vec3d attachPoint = connection.getAttachmentPoint();
        Vec3d cameraPos = context.camera().getPos();

        // Calculate player hand position (where web comes from)
        float tickDelta = context.tickCounter().getTickDelta(true);
        Vec3d playerPos = player.getLerpedPos(tickDelta);
        Vec3d handPos = playerPos.add(0, player.getHeight() * 0.7, 0); // Approximate hand height

        // Offset by camera position for rendering
        Vec3d renderStart = handPos.subtract(cameraPos);
        Vec3d renderEnd = attachPoint.subtract(cameraPos);

        MatrixStack matrices = context.matrixStack();
        matrices.push();

        // Render the web line
        renderWebLine(matrices, context.consumers(), renderStart, renderEnd);

        matrices.pop();
    }

    private static void renderWebLine(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d start, Vec3d end) {
        if (consumers == null) {
            return;
        }

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());

        // Web color (white/silver)
        float r = 0.9f, g = 0.9f, b = 0.95f, a = 1.0f;

        // Draw multiple lines for thickness effect
        for (int i = 0; i < 3; i++) {
            float offset = (i - 1) * 0.02f;

            // Main line
            buffer.vertex(matrix, (float) start.x + offset, (float) start.y, (float) start.z)
                    .color(r, g, b, a)
                    .normal(0, 1, 0);
            buffer.vertex(matrix, (float) end.x + offset, (float) end.y, (float) end.z)
                    .color(r, g, b, a)
                    .normal(0, 1, 0);

            // Vertical offset line
            buffer.vertex(matrix, (float) start.x, (float) start.y + offset, (float) start.z)
                    .color(r, g, b, a)
                    .normal(0, 1, 0);
            buffer.vertex(matrix, (float) end.x, (float) end.y + offset, (float) end.z)
                    .color(r, g, b, a)
                    .normal(0, 1, 0);
        }
    }
}
