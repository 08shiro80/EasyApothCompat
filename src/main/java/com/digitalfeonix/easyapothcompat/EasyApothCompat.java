package com.digitalfeonix.easyapothcompat;

import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

@Mod(EasyApothCompat.MODID)
public class EasyApothCompat {
    public static final String MODID = "easyapothcompat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static boolean enchModuleEnabled = false;

    public EasyApothCompat() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EasyApothConfig.CONFIG_SPEC);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onCommonSetup);
        MinecraftForge.EVENT_BUS.register(EasyApothCompat.class);
        DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () ->
            MinecraftForge.EVENT_BUS.addListener(EasyApothCompatClient::onClientTick));
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            if (ModList.get().isLoaded("apotheosis") && ModList.get().isLoaded("easymagic")) {
                enchModuleEnabled = checkEnchModuleEnabled();
                if (enchModuleEnabled) {
                    LOGGER.info("EasyApothCompat: Apotheosis enchanting + Easy Magic reroll integration enabled");
                } else {
                    LOGGER.info("EasyApothCompat: Apotheosis Enchantment Module is disabled, skipping integration");
                }
            }
        });
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!enchModuleEnabled) return;
        if (!(event.getContainer() instanceof ApothEnchantmentMenu)) return;
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        EnchantmentMenu menu = (EnchantmentMenu) event.getContainer();
        menu.access.execute((world, pos) -> {
            BlockEntity tile = world.getBlockEntity(pos);
            if (!(tile instanceof IStoredItemTile stored)) return;
            ItemStack item = stored.easyapothcompat$getStoredItem();
            if (item.isEmpty()) return;
            stored.easyapothcompat$setStoredItem(ItemStack.EMPTY);
            menu.enchantSlots.setItem(0, item.copy());
            tile.setChanged();
            ((ServerLevel) world).getChunkSource().blockChanged(pos);
        });
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!enchModuleEnabled) return;
        Level world = (Level) event.getLevel();
        if (world.isClientSide) return;
        BlockPos pos = event.getPos();
        BlockEntity tile = world.getBlockEntity(pos);
        if (!(tile instanceof IStoredItemTile stored)) return;
        ItemStack item = stored.easyapothcompat$getStoredItem();
        if (!item.isEmpty()) {
            Block.popResource(world, pos, item);
            stored.easyapothcompat$setStoredItem(ItemStack.EMPTY);
        }
    }

    private static boolean checkEnchModuleEnabled() {
        try {
            Class<?> apothClass = Class.forName("dev.shadowsoffire.apotheosis.Apotheosis");
            Field field = apothClass.getField("enableEnch");
            return field.getBoolean(null);
        } catch (Exception e) {
            LOGGER.debug("Could not check Apotheosis ench module state: {}", e.getMessage());
            return false;
        }
    }
}
