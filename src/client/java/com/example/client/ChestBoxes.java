package com.example.client;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;

public class ChestBoxes {
    private static final RenderPipeline THROUGH_WALLS = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("modid", "pipeline/chest_box_through_walls"))
                    .withDepthStencilState(Optional.empty())
                    .build());

    private static final ByteBufferBuilder ALLOCATOR = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
    private static final Vector3f MODEL_OFFSET = new Vector3f();
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static MappableRingBuffer vertexBuffer;

    private record BoxState(float x0, float y0, float z0, float x1, float y1, float z1,
                            float r, float g, float b, float a) { }

    private static List<BoxState> states = List.of();

    public static void register() {
        LevelRenderEvents.END_EXTRACTION.register(ChestBoxes::extract);
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(ChestBoxes::render);
    }

    private static void extract(LevelExtractionContext context) {
        if (!Hacks.on("ChestESP")) {
            states = List.of();
            return;
        }
        List<BoxState> out = new ArrayList<>();
        for (Object[] b : Overlay2D.chestBoxes()) {
            BlockPos bp = (BlockPos) b[0];
            int col = (Integer) b[1];
            String name = String.valueOf(b[2]);
            boolean small = name.equals("Sandık") || name.equals("Ender");
            float in = small ? 0.0625f : 0.0f;
            float top = small ? 0.875f : 1.0f;
            out.add(new BoxState(
                    bp.getX() + in, bp.getY(), bp.getZ() + in,
                    bp.getX() + 1 - in, bp.getY() + top, bp.getZ() + 1 - in,
                    ((col >> 16) & 255) / 255f, ((col >> 8) & 255) / 255f, (col & 255) / 255f, 0.4f));
        }
        states = out;
    }

    private static void render(LevelRenderContext context) {
        List<BoxState> list = states;
        if (list.isEmpty()) return;
        PoseStack matrices = context.poseStack();
        Vec3 camera = context.levelState().cameraRenderState.pos;

        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        BufferBuilder buffer = new BufferBuilder(ALLOCATOR, THROUGH_WALLS.getVertexFormatMode(), THROUGH_WALLS.getVertexFormat());
        for (BoxState s : list) {
            box(matrices.last().pose(), buffer, s);
        }
        matrices.popPose();

        drawFilled(Minecraft.getInstance(), buffer);
    }

    private static void box(Matrix4fc m, BufferBuilder v, BoxState s) {
        float x0 = s.x0(), y0 = s.y0(), z0 = s.z0(), x1 = s.x1(), y1 = s.y1(), z1 = s.z1();
        float r = s.r(), g = s.g(), b = s.b(), a = s.a();
        v.addVertex(m, x0, y0, z1).setColor(r, g, b, a);
        v.addVertex(m, x1, y0, z1).setColor(r, g, b, a);
        v.addVertex(m, x1, y1, z1).setColor(r, g, b, a);
        v.addVertex(m, x0, y1, z1).setColor(r, g, b, a);

        v.addVertex(m, x1, y0, z0).setColor(r, g, b, a);
        v.addVertex(m, x0, y0, z0).setColor(r, g, b, a);
        v.addVertex(m, x0, y1, z0).setColor(r, g, b, a);
        v.addVertex(m, x1, y1, z0).setColor(r, g, b, a);

        v.addVertex(m, x0, y0, z0).setColor(r, g, b, a);
        v.addVertex(m, x0, y0, z1).setColor(r, g, b, a);
        v.addVertex(m, x0, y1, z1).setColor(r, g, b, a);
        v.addVertex(m, x0, y1, z0).setColor(r, g, b, a);

        v.addVertex(m, x1, y0, z1).setColor(r, g, b, a);
        v.addVertex(m, x1, y0, z0).setColor(r, g, b, a);
        v.addVertex(m, x1, y1, z0).setColor(r, g, b, a);
        v.addVertex(m, x1, y1, z1).setColor(r, g, b, a);

        v.addVertex(m, x0, y1, z1).setColor(r, g, b, a);
        v.addVertex(m, x1, y1, z1).setColor(r, g, b, a);
        v.addVertex(m, x1, y1, z0).setColor(r, g, b, a);
        v.addVertex(m, x0, y1, z0).setColor(r, g, b, a);

        v.addVertex(m, x0, y0, z0).setColor(r, g, b, a);
        v.addVertex(m, x1, y0, z0).setColor(r, g, b, a);
        v.addVertex(m, x1, y0, z1).setColor(r, g, b, a);
        v.addVertex(m, x0, y0, z1).setColor(r, g, b, a);
    }

    private static void drawFilled(Minecraft client, BufferBuilder buffer) {
        MeshData built = buffer.buildOrThrow();
        MeshData.DrawState dp = built.drawState();
        VertexFormat format = dp.format();

        int size = dp.vertexCount() * format.getVertexSize();
        if (vertexBuffer == null || vertexBuffer.size() < size) {
            if (vertexBuffer != null) vertexBuffer.close();
            vertexBuffer = new MappableRingBuffer(() -> "modid chest boxes", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE, size);
        }
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView view = encoder.mapBuffer(vertexBuffer.currentBuffer().slice(0, built.vertexBuffer().remaining()), false, true)) {
            MemoryUtil.memCopy(built.vertexBuffer(), view.data());
        }
        GpuBuffer vertices = vertexBuffer.currentBuffer();

        built.sortQuads(ALLOCATOR, RenderSystem.getProjectionType().vertexSorting());
        GpuBuffer indices = THROUGH_WALLS.getVertexFormat().uploadImmediateIndexBuffer(built.indexBuffer());
        VertexFormat.IndexType indexType = built.drawState().indexType();

        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
                .writeTransform(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "modid chest boxes rendering",
                client.getMainRenderTarget().getColorTextureView(), OptionalInt.empty(),
                client.getMainRenderTarget().getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(THROUGH_WALLS);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", dynamicTransforms);
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(indices, indexType);
            pass.drawIndexed(0, 0, dp.indexCount(), 1);
        }
        built.close();
        vertexBuffer.rotate();
    }
}
