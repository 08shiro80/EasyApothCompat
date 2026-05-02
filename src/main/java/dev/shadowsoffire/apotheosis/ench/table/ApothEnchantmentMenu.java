package dev.shadowsoffire.apotheosis.ench.table;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;

public class ApothEnchantmentMenu extends EnchantmentMenu {

    protected Player player;

    public ApothEnchantmentMenu(int containerId, Inventory inv) {
        super(containerId, inv, ContainerLevelAccess.NULL);
        this.player = inv.player;
    }
}
