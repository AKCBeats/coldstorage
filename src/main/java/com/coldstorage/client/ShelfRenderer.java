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

/** Desenha os itens guardados dentro da estante (2 prateleiras x 2 vaos). */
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

            int col = slot % 2;
            int row = slot / 2;
            double along = (col - 0.5D) * 0.40625D;    // dois vaos: -0.203 e +0.203 do centro (6,5 px entre os centros)
            // a estante tem meio bloco de profundidade, encostada no fundo: itens 0.25 "para tras" do centro
            double x = 0.5D + rx * along - fx * 0.25D;
            double z = 0.5D + rz * along - fz * 0.25D;
            double y = row == 0 ? 0.28D : 0.72D;      // centro de cada vao, entre as tabuas

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - front.toYRot()));
            poseStack.scale(0.34F, 0.34F, 0.34F);     // cabe dentro do vao (5 px de altura) sem tocar nas tabuas
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, level, (int) be.getBlockPos().asLong() + slot);
            poseStack.popPose();
        }
    }
}
