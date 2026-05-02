package com.digitalfeonix.easyapothcompat.mixin;

import com.digitalfeonix.easyapothcompat.EasyApothCompat;
import com.digitalfeonix.easyapothcompat.EasyApothConfig;
import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ApothEnchantmentMenu.class, remap = false)
public abstract class ApothMenuRerollMixin extends AbstractContainerMenu {

    protected ApothMenuRerollMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "m_6366_", at = @At("HEAD"), cancellable = true, remap = false)
    private void easyapothcompat$handleReroll(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id != 4) return;
        if (!EasyApothConfig.ENABLE_REROLL.get() || !EasyApothCompat.enchModuleEnabled) {
            cir.setReturnValue(false);
            return;
        }
        EnchantmentMenu enchMenu = (EnchantmentMenu) (Object) this;
        if (enchMenu.getSlot(0).getItem().isEmpty()) {
            cir.setReturnValue(false);
            return;
        }
        int lapisCost = EasyApothConfig.REROLL_LAPIS_COST.get();
        int xpCost = EasyApothConfig.REROLL_XP_COST.get();
        ItemStack lapisStack = enchMenu.getSlot(1).getItem();
        if (!player.getAbilities().instabuild) {
            if (lapisCost > 0 && lapisStack.getCount() < lapisCost) { cir.setReturnValue(false); return; }
            if (xpCost > 0 && easyapothcompat$getTotalXp(player) < xpCost) { cir.setReturnValue(false); return; }
        }
        enchMenu.access.execute((world, pos) -> {
            enchMenu.enchantmentSeed.set(player.getRandom().nextInt());
            if (!player.getAbilities().instabuild) {
                if (lapisCost > 0) {
                    lapisStack.shrink(lapisCost);
                    if (lapisStack.isEmpty()) enchMenu.getSlot(1).set(ItemStack.EMPTY);
                }
                if (xpCost > 0) player.giveExperiencePoints(-xpCost);
            }
            enchMenu.enchantSlots.setChanged();
            enchMenu.slotsChanged(enchMenu.enchantSlots);
        });
        cir.setReturnValue(true);
    }

    @Unique
    private static int easyapothcompat$getTotalXp(Player player) {
        int level = player.experienceLevel;
        int fromLevels = level < 17 ? level * level + 6 * level
            : level < 32 ? (int) (2.5F * level * level - 40.5F * level + 360)
            : (int) (4.5F * level * level - 162.5F * level + 2220);
        return fromLevels + (int) (player.getXpNeededForNextLevel() * player.experienceProgress);
    }
}
