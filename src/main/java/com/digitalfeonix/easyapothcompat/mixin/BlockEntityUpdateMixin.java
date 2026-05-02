package com.digitalfeonix.easyapothcompat.mixin;

import com.digitalfeonix.easyapothcompat.EasyApothCompat;
import com.digitalfeonix.easyapothcompat.IStoredItemTile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntity.class)
public class BlockEntityUpdateMixin {

    @Inject(method = "getUpdatePacket", at = @At("HEAD"), cancellable = true)
    private void easyapothcompat$getUpdatePacket(CallbackInfoReturnable<Packet<ClientGamePacketListener>> cir) {
        if (!EasyApothCompat.enchModuleEnabled) return;
        if (!(((Object) this) instanceof IStoredItemTile)) return;
        cir.setReturnValue(ClientboundBlockEntityDataPacket.create(
            (BlockEntity)(Object) this,
            be -> {
                CompoundTag tag = new CompoundTag();
                ItemStack item = ((IStoredItemTile) be).easyapothcompat$getStoredItem();
                if (!item.isEmpty()) {
                    tag.put("eac_item", item.save(new CompoundTag()));
                }
                return tag;
            }
        ));
    }
}
