package com.digitalfeonix.easyapothcompat.mixin;

import com.digitalfeonix.easyapothcompat.EasyApothCompat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Priority 2000 > EasyMagic's 500: our callback runs first, so we can provide the correct ticker
// for ApothEnchantTile (type == BlockEntityType.ENCHANTING_TABLE) before EasyMagic replaces it with null.
@Mixin(value = EnchantmentTableBlock.class, priority = 2000)
public class EnchantTableTickerMixin {

    @Inject(method = "getTicker", at = @At("HEAD"), cancellable = true)
    public <T extends BlockEntity> void easyapothcompat$getTicker(Level level, BlockState state, BlockEntityType<T> type, CallbackInfoReturnable<BlockEntityTicker<T>> cir) {
        EasyApothCompat.LOGGER.info("eac getTicker: isClient={}, type={}, enchTableType={}, match={}", level.isClientSide, type, BlockEntityType.ENCHANTING_TABLE, type == BlockEntityType.ENCHANTING_TABLE);
        if (!EasyApothCompat.enchModuleEnabled) return;
        if (!level.isClientSide) return;
        if (type != BlockEntityType.ENCHANTING_TABLE) return;
        EasyApothCompat.LOGGER.info("eac getTicker: providing bookAnimationTick for ApothEnchantTile");
        cir.setReturnValue(bookAnimationTicker());
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> BlockEntityTicker<T> bookAnimationTicker() {
        return (BlockEntityTicker<T>) (BlockEntityTicker<EnchantmentTableBlockEntity>) EnchantmentTableBlockEntity::bookAnimationTick;
    }
}
