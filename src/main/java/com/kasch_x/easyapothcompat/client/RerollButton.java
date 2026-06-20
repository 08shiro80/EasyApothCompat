package com.kasch_x.easyapothcompat.client;

import com.kasch_x.easyapothcompat.EasyApothConfig;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

public class RerollButton extends ImageButton {

    private static WidgetSprites sprites(String name) {
        return new WidgetSprites(em(name), em(name + "_disabled"), em(name + "_highlighted"));
    }

    private static WidgetSprites orb(String name) {
        // Cost orbs ship no highlighted variant, so reuse the enabled sprite for hover.
        return new WidgetSprites(em(name), em(name + "_disabled"), em(name));
    }

    private static Identifier em(String path) {
        return Identifier.fromNamespaceAndPath("easymagic", "container/enchanting_table/" + path);
    }

    private static final WidgetSprites REROLL_SLOT_SPRITES = sprites("reroll_slot");
    private static final WidgetSprites REROLL_SPRITES = sprites("reroll");
    private static final WidgetSprites LEVEL_SMALL_SPRITES = orb("level_small");
    private static final WidgetSprites LEVEL_MEDIUM_SPRITES = orb("level_medium");
    private static final WidgetSprites LEVEL_LARGE_SPRITES = orb("level_large");
    private static final WidgetSprites LAPIS_SMALL_SPRITES = orb("lapis_small");
    private static final WidgetSprites LAPIS_MEDIUM_SPRITES = orb("lapis_medium");
    private static final WidgetSprites LAPIS_LARGE_SPRITES = orb("lapis_large");

    private final ApothEnchantmentMenu menu;

    public RerollButton(int x, int y, ApothEnchantmentMenu menu, OnPress onPress) {
        super(x, y, 38, 27, REROLL_SLOT_SPRITES, onPress);
        this.menu = menu;
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        soundManager.play(SimpleSoundInstance.forUI(SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F));
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.visible = !this.menu.getSlot(0).getItem().isEmpty();
        this.active = this.canReroll();
        if (!this.visible) return;
        super.extractContents(guiGraphics, mouseX, mouseY, partialTick);

        int lapisCost = EasyApothConfig.REROLL_LAPIS_COST.get();
        int xpCost = EasyApothConfig.REROLL_XP_COST.get();
        if (xpCost == 0 && lapisCost == 0) {
            this.blit(guiGraphics, REROLL_SPRITES, this.getX() + 12, this.getY() + 6, 15, 15);
        } else {
            this.blit(guiGraphics, REROLL_SPRITES, this.getX() + 3, this.getY() + 6, 15, 15);
            if (xpCost > 0 && lapisCost > 0) {
                this.costOrb(guiGraphics, this.getX() + (xpCost > 9 ? 17 : 20), this.getY() + 13, this.levelSprite(xpCost), xpCost, ChatFormatting.GREEN);
                this.costOrb(guiGraphics, this.getX() + (lapisCost > 9 ? 17 : 20), this.getY() + 1, this.lapisSprite(lapisCost), lapisCost, ChatFormatting.BLUE);
            } else if (xpCost > 0) {
                this.costOrb(guiGraphics, this.getX() + (xpCost > 9 ? 17 : 20), this.getY() + 7, this.levelSprite(xpCost), xpCost, ChatFormatting.GREEN);
            } else {
                this.costOrb(guiGraphics, this.getX() + (lapisCost > 9 ? 17 : 20), this.getY() + 7, this.lapisSprite(lapisCost), lapisCost, ChatFormatting.BLUE);
            }
        }
    }

    private boolean canReroll() {
        Player player = Minecraft.getInstance().player;
        if (player == null || this.menu.getSlot(0).getItem().isEmpty()) return false;
        if (player.getAbilities().instabuild) return true;
        int lapisCost = EasyApothConfig.REROLL_LAPIS_COST.get();
        int xpCost = EasyApothConfig.REROLL_XP_COST.get();
        if (lapisCost > 0 && this.menu.getSlot(1).getItem().getCount() < lapisCost) return false;
        if (xpCost > 0) {
            int available = EasyApothConfig.REROLL_TAKES_LEVELS.get() ? player.experienceLevel : getTotalXp(player);
            if (available < xpCost) return false;
        }
        return true;
    }

    private WidgetSprites levelSprite(int cost) {
        return cost < 5 ? LEVEL_SMALL_SPRITES : cost < 10 ? LEVEL_MEDIUM_SPRITES : LEVEL_LARGE_SPRITES;
    }

    private WidgetSprites lapisSprite(int cost) {
        return cost < 5 ? LAPIS_SMALL_SPRITES : cost < 10 ? LAPIS_MEDIUM_SPRITES : LAPIS_LARGE_SPRITES;
    }

    private void costOrb(GuiGraphicsExtractor guiGraphics, int x, int y, WidgetSprites widgetSprites, int cost, ChatFormatting color) {
        this.blit(guiGraphics, widgetSprites, x, y, 13, 13);
        Font font = Minecraft.getInstance().font;
        int argb = ARGB.opaque(this.active ? color.getColor() : ChatFormatting.RED.getColor());
        guiGraphics.text(font, Component.literal(String.valueOf(cost)), x + 8, y + 3, argb, true);
    }

    private void blit(GuiGraphicsExtractor guiGraphics, WidgetSprites widgetSprites, int x, int y, int width, int height) {
        Identifier sprite = widgetSprites.get(this.isActive(), this.isHoveredOrFocused());
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }

    private static int getTotalXp(Player player) {
        int level = player.experienceLevel;
        int fromLevels = level < 17 ? level * level + 6 * level
                : level < 32 ? (int) (2.5F * level * level - 40.5F * level + 360)
                : (int) (4.5F * level * level - 162.5F * level + 2220);
        return fromLevels + (int) (player.getXpNeededForNextLevel() * player.experienceProgress);
    }
}
