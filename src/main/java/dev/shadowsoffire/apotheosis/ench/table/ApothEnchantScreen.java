package dev.shadowsoffire.apotheosis.ench.table;

import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;

public class ApothEnchantScreen extends EnchantmentScreen {

    public ApothEnchantScreen(EnchantmentMenu container, Inventory inv, Component title) {
        super(container, inv, title);
    }
}
