package com.digitalfeonix.easyapothcompat.mixin;

import com.digitalfeonix.easyapothcompat.EasyApothCompat;
import com.digitalfeonix.easyapothcompat.IStoredItemTile;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentMenu.class)
public abstract class ApothMenuItemStayMixin {

    @Inject(method = "removed", at = @At("HEAD"), cancellable = true)
    private void easyapothcompat$itemStay(Player player, CallbackInfo ci) {
        if (!EasyApothCompat.enchModuleEnabled) return;
        if (!(((Object) this) instanceof ApothEnchantmentMenu)) return;

        EnchantmentMenu menu = (EnchantmentMenu)(Object) this;

        // Replicate AbstractContainerMenu.removed - handle carried item
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack carried = menu.getCarried();
            if (!carried.isEmpty()) {
                if (player.isAlive() && !serverPlayer.hasDisconnected()) {
                    player.getInventory().placeItemBackInInventory(carried);
                } else {
                    player.drop(carried, false);
                }
                menu.setCarried(ItemStack.EMPTY);
            }
        }

        // Save enchanting item to tile instead of returning it to the player
        menu.access.execute((world, pos) -> {
            if (world.isClientSide) return;
            BlockEntity tile = world.getBlockEntity(pos);
            ItemStack item = menu.enchantSlots.getItem(0);
            if (!(tile instanceof IStoredItemTile stored)) {
                // Tile gone (block broken) - drop item so it's not lost
                if (!item.isEmpty() && player.isAlive()) player.drop(item, false);
                return;
            }
            stored.easyapothcompat$setStoredItem(item.copy());
            tile.setChanged();
            ((ServerLevel) world).getChunkSource().blockChanged(pos);
        });

        ci.cancel();
    }
}
