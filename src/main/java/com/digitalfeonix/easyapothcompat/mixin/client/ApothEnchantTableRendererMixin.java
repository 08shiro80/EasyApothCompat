package com.digitalfeonix.easyapothcompat.mixin.client;

import com.digitalfeonix.easyapothcompat.IStoredItemTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantTableRenderer.class)
public class ApothEnchantTableRendererMixin {

    @Inject(method = "render", at = @At("RETURN"))
    private void easyapothcompat$renderItem(EnchantmentTableBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLight, int combinedOverlay, CallbackInfo ci) {
        if (!(blockEntity instanceof ApothEnchantTile)) return;
        ItemStack item = ((IStoredItemTile)(Object) blockEntity).easyapothcompat$getStoredItem();
        if (item.isEmpty()) return;

        float hover = Mth.sin((blockEntity.time + partialTick) / 10.0F) * 0.1F + 0.25F;
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0F + hover, 0.5F);
        poseStack.mulPose(Axis.YP.rotation((blockEntity.time + partialTick) / 20.0F));
        Minecraft.getInstance().getItemRenderer().renderStatic(
            item, ItemDisplayContext.GROUND, combinedLight, combinedOverlay,
            poseStack, bufferIn, blockEntity.getLevel(), 0
        );
        poseStack.popPose();
    }
}
