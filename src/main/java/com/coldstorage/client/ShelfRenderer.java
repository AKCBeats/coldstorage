package com.coldstorage.client;

import com.coldstorage.block.ShelfBlock;
import com.coldstorage.blockentity.ShelfBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

/** Desenha os itens guardados dentro da estante (2 prateleiras x 3 vaos). */
public class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity> {

    public ShelfRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ShelfBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(ShelfBlock.FACING)) return;

        Direction front = state.getValue(ShelfBlock.FACING);
        // a luz do proprio bloco e escura (esta dentro de um bloco solido): usa a luz do ar na frente
        int light = LevelRenderer.getLightColor(level, be.getBlockPos().relative(front));
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();

        // vetor "frente" (F) e vetor "direita de quem olha" (R)
        double fx = front.getStepX();
        double fz = front.getStepZ();
        double rx = fz;
        double rz = -fx;

        ItemStackHandler items = be.getItems();
        for (int slot = 0; slot < ShelfBlockEntity.SLOTS; slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            int col = slot % 3;
            int row = slot / 3;
            double along = (col - 1) * 0.25D;
            double x = 0.5D + rx * along + fx * 0.02D;
            double z = 0.5D + rz * along + fz * 0.02D;
            double y = row == 0 ? 0.28D : 0.72D;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - front.toYRot()));
            poseStack.scale(0.55F, 0.55F, 0.55F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, level, (int) be.getBlockPos().asLong() + slot);
            poseStack.popPose();
        }
    }
}
