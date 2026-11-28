package dev.cmh.bookpiles;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.ChiseledBookshelfBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Paints each enchanted book of a chiseled bookshelf in its enchantment's colours, over the vanilla book.
 * Vanilla only tells the client which slots are occupied; the contents come from Easy Magic, which syncs
 * chiseled bookshelves to clients (without it, shelves simply keep their vanilla look).
 */
public class ChiseledShelfBooksRenderer implements BlockEntityRenderer<ChiseledBookshelfBlockEntity> {
    private static final RenderLayer BODY = RenderLayer.getEntityCutoutNoCull(new Identifier(CmhBookPiles.MOD_ID, "textures/block/shelf_book.png"));
    private static final RenderLayer BAND = RenderLayer.getEntityCutoutNoCull(new Identifier(CmhBookPiles.MOD_ID, "textures/block/shelf_band.png"));
    // Book area of each slot on the 16x16 front texture {u0, v0, u1, v1}, vanilla slot order (top row, left to right).
    private static final int[][] SLOTS = {{1, 2, 5, 7}, {6, 1, 10, 7}, {11, 1, 15, 7}, {1, 9, 5, 15}, {6, 10, 10, 15}, {11, 9, 15, 15}};

    @Override
    public void render(ChiseledBookshelfBlockEntity shelf, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider buffers, int light, int overlay) {
        World world = shelf.getWorld();
        BlockState state = shelf.getCachedState();
        if (world == null || !state.contains(Properties.HORIZONTAL_FACING)) return;
        Direction facing = state.get(Properties.HORIZONTAL_FACING);
        BlockPos pos = shelf.getPos();
        boolean started = false;
        for (int slot = 0; slot < SLOTS.length; slot++) {
            ItemStack stack = shelf.getStack(slot);
            int[] colors = stack.isEmpty() ? null : CmhBookPiles.colorsFor(stack);
            if (colors == null) continue;
            if (!started) {
                BlockPos front = pos.offset(facing);
                if (!Block.shouldDrawSide(state, world, pos, facing, front)) return;
                light = WorldRenderer.getLightmapCoordinates(world, front);
                matrices.push();
                // Model space has the front on the north face; rotate it to the block's facing.
                matrices.translate(0.5, 0.5, 0.5);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - facing.asRotation()));
                matrices.translate(-0.5, -0.5, -0.5);
                started = true;
            }
            quad(matrices, buffers.getBuffer(BODY), SLOTS[slot], colors[0], light, 0.002f);
            quad(matrices, buffers.getBuffer(BAND), SLOTS[slot], colors[1], light, 0.003f);
        }
        if (started) matrices.pop();
    }

    /** One quad over a slot of the north face, slightly in front of it; texture u runs from x=16 to x=0. */
    private static void quad(MatrixStack matrices, VertexConsumer buffer, int[] r, int rgb, int light, float offset) {
        Matrix4f pose = matrices.peek().getPositionMatrix();
        Matrix3f normal = matrices.peek().getNormalMatrix();
        int red = rgb >> 16 & 255, green = rgb >> 8 & 255, blue = rgb & 255;
        float u0 = r[0] / 16f, v0 = r[1] / 16f, u1 = r[2] / 16f, v1 = r[3] / 16f;
        float[][] corners = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
        for (float[] c : corners) {
            buffer.vertex(pose, 1 - c[0], 1 - c[1], -offset).color(red, green, blue, 255).texture(c[0], c[1])
                    .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(normal, 0, 0, -1).next();
        }
    }
}
