package com.digitalfeonix.easyapothcompat.mixin.client;

import com.digitalfeonix.easyapothcompat.EasyApothCompat;
import com.digitalfeonix.easyapothcompat.EasyApothConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = ApothEnchantScreen.class, remap = false)
public abstract class ApothEnchantRenderMixin extends AbstractContainerScreen<EnchantmentMenu> {

    private static final ResourceLocation EASYAPOTHCOMPAT_REROLL_TEXTURE =
        new ResourceLocation("easymagic", "textures/gui/container/enchanting_table_reroll.png");

    protected ApothEnchantRenderMixin(EnchantmentMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "m_88315_", at = @At("RETURN"), remap = false)
    private void easyapothcompat$renderRerollButton(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!EasyApothConfig.ENABLE_REROLL.get() || !EasyApothCompat.enchModuleEnabled) return;
        AbstractContainerMenu menu = this.getMenu();
        boolean canReroll = !menu.getSlot(0).getItem().isEmpty();
        int lapisCost = EasyApothConfig.REROLL_LAPIS_COST.get();
        int xpCost = EasyApothConfig.REROLL_XP_COST.get();
        boolean invalid = !this.minecraft.player.getAbilities().instabuild && (
            (lapisCost > 0 && menu.getSlot(1).getItem().getCount() < lapisCost) ||
            (xpCost > 0 && easyapothcompat$getTotalXp() < xpCost)
        );
        int buttonX = this.leftPos + 14;
        int buttonY = this.topPos + 16;
        boolean hovered = easyapothcompat$isMouseOverReroll(mouseX, mouseY);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(EASYAPOTHCOMPAT_REROLL_TEXTURE, buttonX, buttonY, 0, !canReroll || invalid ? 0 : hovered ? 54 : 27, 38, 27);
        if (canReroll) {
            if (xpCost == 0 && lapisCost == 0) {
                guiGraphics.blit(EASYAPOTHCOMPAT_REROLL_TEXTURE, buttonX + 12, buttonY + 6, 64, invalid ? 0 : hovered ? 30 : 15, 15, 15);
            } else {
                guiGraphics.blit(EASYAPOTHCOMPAT_REROLL_TEXTURE, buttonX + 3, buttonY + 6, 64, invalid ? 0 : hovered ? 30 : 15, 15, 15);
                if (xpCost > 0 && lapisCost > 0) {
                    easyapothcompat$renderCostOrb(guiGraphics, buttonX + (xpCost > 9 ? 17 : 20), buttonY + 13, 38, invalid ? 39 : 0, xpCost, invalid ? ChatFormatting.RED : ChatFormatting.GREEN);
                    easyapothcompat$renderCostOrb(guiGraphics, buttonX + (lapisCost > 9 ? 17 : 20), buttonY + 1, 51, invalid ? 39 : 0, lapisCost, invalid ? ChatFormatting.RED : ChatFormatting.BLUE);
                } else if (xpCost > 0) {
                    easyapothcompat$renderCostOrb(guiGraphics, buttonX + (xpCost > 9 ? 17 : 20), buttonY + 7, 38, invalid ? 39 : 0, xpCost, invalid ? ChatFormatting.RED : ChatFormatting.GREEN);
                } else {
                    easyapothcompat$renderCostOrb(guiGraphics, buttonX + (lapisCost > 9 ? 17 : 20), buttonY + 7, 51, invalid ? 39 : 0, lapisCost, invalid ? ChatFormatting.RED : ChatFormatting.BLUE);
                }
            }
        }
        if (hovered && canReroll) {
            easyapothcompat$renderRerollTooltip(guiGraphics, menu, mouseX, mouseY);
        }
    }

    @Unique
    private void easyapothcompat$renderRerollTooltip(GuiGraphics guiGraphics, AbstractContainerMenu menu, int mouseX, int mouseY) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("easyapothcompat.reroll").withStyle(ChatFormatting.GRAY));
        if (!this.minecraft.player.getAbilities().instabuild) {
            int lapisCost = EasyApothConfig.REROLL_LAPIS_COST.get();
            int xpCost = EasyApothConfig.REROLL_XP_COST.get();
            List<MutableComponent> costs = new ArrayList<>();
            if (lapisCost > 0) {
                int currentLapis = menu.getSlot(1).getItem().getCount();
                MutableComponent c = lapisCost == 1
                    ? Component.translatable("easyapothcompat.reroll.cost.lapis.one")
                    : Component.translatable("easyapothcompat.reroll.cost.lapis.many", lapisCost);
                costs.add(c.withStyle(currentLapis >= lapisCost ? ChatFormatting.GRAY : ChatFormatting.RED));
            }
            if (xpCost > 0) {
                int currentXp = easyapothcompat$getTotalXp();
                MutableComponent c = xpCost == 1
                    ? Component.translatable("easyapothcompat.reroll.cost.xp.one")
                    : Component.translatable("easyapothcompat.reroll.cost.xp.many", xpCost);
                costs.add(c.withStyle(currentXp >= xpCost ? ChatFormatting.GRAY : ChatFormatting.RED));
            }
            if (!costs.isEmpty()) {
                tooltip.add(Component.empty());
                tooltip.addAll(costs);
            }
        }
        guiGraphics.renderComponentTooltip(this.font, tooltip, mouseX, mouseY);
    }

    @Unique
    private boolean easyapothcompat$isMouseOverReroll(int mouseX, int mouseY) {
        int startX = this.leftPos + 14;
        int startY = this.topPos + 16;
        return startX < mouseX && mouseX <= startX + 38 && startY < mouseY && mouseY <= startY + 27;
    }

    @Unique
    private void easyapothcompat$renderCostOrb(GuiGraphics guiGraphics, int posX, int posY, int textureX, int textureY, int cost, ChatFormatting color) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(EASYAPOTHCOMPAT_REROLL_TEXTURE, posX, posY, textureX, textureY + Math.min(2, cost / 5) * 13, 13, 13);
        easyapothcompat$renderShadowedText(guiGraphics, posX + 8, posY + 3, String.valueOf(cost), color.getColor());
    }

    @Unique
    private void easyapothcompat$renderShadowedText(GuiGraphics guiGraphics, int posX, int posY, String text, int color) {
        guiGraphics.drawString(this.font, text, posX - 1, posY, 0, false);
        guiGraphics.drawString(this.font, text, posX + 1, posY, 0, false);
        guiGraphics.drawString(this.font, text, posX, posY - 1, 0, false);
        guiGraphics.drawString(this.font, text, posX, posY + 1, 0, false);
        guiGraphics.drawString(this.font, text, posX, posY, color, false);
    }

    @Unique
    private int easyapothcompat$getTotalXp() {
        int level = this.minecraft.player.experienceLevel;
        int fromLevels = level < 17 ? level * level + 6 * level
            : level < 32 ? (int) (2.5F * level * level - 40.5F * level + 360)
            : (int) (4.5F * level * level - 162.5F * level + 2220);
        return fromLevels + (int) (this.minecraft.player.getXpNeededForNextLevel() * this.minecraft.player.experienceProgress);
    }
}
