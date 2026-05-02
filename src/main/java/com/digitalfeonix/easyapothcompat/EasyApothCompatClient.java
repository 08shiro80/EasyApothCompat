package com.digitalfeonix.easyapothcompat;

import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantTile;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraftforge.event.TickEvent;

public class EasyApothCompatClient {

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!EasyApothCompat.enchModuleEnabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        BlockPos center = mc.player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -2, -8), center.offset(8, 2, 8))) {
            BlockEntity be = mc.level.getBlockEntity(pos);
            if (be instanceof ApothEnchantTile tile) {
                EnchantmentTableBlockEntity.bookAnimationTick(mc.level, pos, mc.level.getBlockState(pos), tile);
            }
        }
    }
}
