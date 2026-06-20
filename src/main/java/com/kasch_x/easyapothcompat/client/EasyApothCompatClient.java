package com.kasch_x.easyapothcompat.client;

import com.kasch_x.easyapothcompat.EasyApothCompat;
import com.kasch_x.easyapothcompat.EasyApothConfig;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = EasyApothCompat.MODID, value = Dist.CLIENT)
public final class EasyApothCompatClient {

    @SubscribeEvent
    @SuppressWarnings("removal")
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!EasyApothCompat.enabled || !EasyApothConfig.ENABLE_REROLL.get()) return;
        if (!(event.getScreen() instanceof ApothEnchantmentScreen screen)) return;

        AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
        ApothEnchantmentMenu menu = (ApothEnchantmentMenu) containerScreen.getMenu();
        int x = containerScreen.getGuiLeft() + 14;
        int y = containerScreen.getGuiTop() + 16;

        RerollButton button = new RerollButton(x, y, menu, b -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, EasyApothCompat.REROLL_BUTTON_ID);
            }
        });
        event.addListener(button);
    }

    private EasyApothCompatClient() {}
}
