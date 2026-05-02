package com.digitalfeonix.easyapothcompat.mixin.client;

import com.digitalfeonix.easyapothcompat.EasyApothCompat;
import com.digitalfeonix.easyapothcompat.EasyApothConfig;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentScreen.class)
public abstract class ApothEnchantScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    protected ApothEnchantScreenMixin(EnchantmentMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "renderBook", at = @At("HEAD"), cancellable = true)
    private void easyapothcompat$suppressBook(GuiGraphics gfx, int x, int y, float partialTick, CallbackInfo ci) {
        if (((Object) this) instanceof ApothEnchantScreen) ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void easyapothcompat$handleClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!(((Object) this) instanceof ApothEnchantScreen)) return;
        if (!EasyApothConfig.ENABLE_REROLL.get() || !EasyApothCompat.enchModuleEnabled) return;
        if (easyapothcompat$isMouseOverReroll((int) mouseX, (int) mouseY)) {
            EnchantmentMenu menu = this.getMenu();
            if (menu.clickMenuButton(this.minecraft.player, 4)) {
                this.minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 4);
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F));
                cir.setReturnValue(true);
            }
        }
    }

    @Unique
    private boolean easyapothcompat$isMouseOverReroll(int mouseX, int mouseY) {
        int startX = this.leftPos + 14;
        int startY = this.topPos + 16;
        return startX < mouseX && mouseX <= startX + 38 && startY < mouseY && mouseY <= startY + 27;
    }
}
