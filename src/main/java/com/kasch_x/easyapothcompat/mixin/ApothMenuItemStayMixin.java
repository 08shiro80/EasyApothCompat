package com.kasch_x.easyapothcompat.mixin;

import com.kasch_x.easyapothcompat.EacAttachments;
import com.kasch_x.easyapothcompat.EasyApothCompat;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentMenu.class)
public abstract class ApothMenuItemStayMixin {

    @Inject(method = "removed", at = @At("HEAD"), cancellable = true)
    private void easyapothcompat$itemStay(Player player, CallbackInfo ci) {
        EnchantmentMenu self = (EnchantmentMenu) (Object) this;
        if (!EasyApothCompat.enabled || !(self instanceof ApothEnchantmentMenu)) return;

        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack carried = self.getCarried();
            if (!carried.isEmpty()) {
                if (player.isAlive() && !serverPlayer.hasDisconnected()) {
                    player.getInventory().placeItemBackInInventory(carried);
                } else {
                    player.drop(carried, false);
                }
                self.setCarried(ItemStack.EMPTY);
            }
        }

        self.access.execute((world, pos) -> {
            if (world.isClientSide()) return;
            ItemStack item = self.enchantSlots.getItem(0);
            if (!(world.getBlockEntity(pos) instanceof EnchantingTableBlockEntity be)) {
                if (!item.isEmpty() && player.isAlive()) player.drop(item, false);
                return;
            }
            be.setData(EacAttachments.STORED_ITEM.get(), item.copy());
            be.setChanged();
        });

        ci.cancel();
    }
}
