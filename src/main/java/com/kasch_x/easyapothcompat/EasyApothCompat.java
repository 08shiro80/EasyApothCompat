package com.kasch_x.easyapothcompat;

import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EasyApothCompat.MODID)
public class EasyApothCompat {

    public static final String MODID = "easyapothcompat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    /** Menu button id used for reroll. Apothic's table has 3 valid slots (0-2), so 3 is free. */
    public static final int REROLL_BUTTON_ID = 3;

    public static boolean enabled = false;

    public EasyApothCompat(IEventBus modBus, ModContainer container) {
        EacAttachments.ATTACHMENT_TYPES.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, EasyApothConfig.SPEC);
        modBus.addListener(this::onCommonSetup);
        NeoForge.EVENT_BUS.register(this);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            enabled = ModList.get().isLoaded("apothic_enchanting") && ModList.get().isLoaded("easymagic");
            if (enabled) {
                LOGGER.info("EasyApothCompat: Apothic Enchanting + Easy Magic integration enabled");
            }
        });
    }

    @SubscribeEvent
    public void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!enabled) return;
        if (!(event.getContainer() instanceof ApothEnchantmentMenu menu)) return;
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        menu.access.execute((world, pos) -> {
            if (!(world.getBlockEntity(pos) instanceof EnchantingTableBlockEntity be)) return;
            ItemStack stored = be.getData(EacAttachments.STORED_ITEM.get());
            if (stored.isEmpty()) return;
            if (!menu.enchantSlots.getItem(0).isEmpty()) return;
            be.setData(EacAttachments.STORED_ITEM.get(), ItemStack.EMPTY);
            menu.enchantSlots.setItem(0, stored.copy());
            be.setChanged();
            menu.slotsChanged(menu.enchantSlots);
        });
    }

    @SubscribeEvent
    public void onBlockBreak(BreakBlockEvent event) {
        if (!enabled) return;
        if (!(event.getLevel() instanceof Level world) || world.isClientSide()) return;
        BlockPos pos = event.getPos();
        if (!(world.getBlockEntity(pos) instanceof EnchantingTableBlockEntity be)) return;
        ItemStack stored = be.getData(EacAttachments.STORED_ITEM.get());
        if (!stored.isEmpty()) {
            Block.popResource(world, pos, stored);
            be.setData(EacAttachments.STORED_ITEM.get(), ItemStack.EMPTY);
        }
    }
}
