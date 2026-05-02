package com.digitalfeonix.easyapothcompat.mixin;

import com.digitalfeonix.easyapothcompat.IStoredItemTile;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantTile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ApothEnchantTile.class, remap = false)
public class ApothEnchantTileMixin implements IStoredItemTile {

    @Unique
    private ItemStack easyapothcompat$storedItem = ItemStack.EMPTY;

    @Override
    public ItemStack easyapothcompat$getStoredItem() {
        return easyapothcompat$storedItem;
    }

    @Override
    public void easyapothcompat$setStoredItem(ItemStack item) {
        easyapothcompat$storedItem = item == null ? ItemStack.EMPTY : item;
    }

    @Inject(method = "m_183515_", at = @At("TAIL"), remap = false)
    private void easyapothcompat$save(CompoundTag tag, CallbackInfo ci) {
        if (!easyapothcompat$storedItem.isEmpty()) {
            tag.put("eac_item", easyapothcompat$storedItem.save(new CompoundTag()));
        }
    }

    @Inject(method = "m_142466_", at = @At("TAIL"), remap = false)
    private void easyapothcompat$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("eac_item")) {
            easyapothcompat$storedItem = ItemStack.of(tag.getCompound("eac_item"));
        } else {
            easyapothcompat$storedItem = ItemStack.EMPTY;
        }
    }

}
