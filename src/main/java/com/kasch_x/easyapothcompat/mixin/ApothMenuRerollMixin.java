package com.kasch_x.easyapothcompat.mixin;

import com.kasch_x.easyapothcompat.EasyApothCompat;
import com.kasch_x.easyapothcompat.EasyApothConfig;
import com.kasch_x.easyapothcompat.ExperienceUtil;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ApothEnchantmentMenu.class, remap = false)
public abstract class ApothMenuRerollMixin {

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true, remap = false)
    private void easyapothcompat$reroll(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id != EasyApothCompat.REROLL_BUTTON_ID) return;

        EnchantmentMenu menu = (EnchantmentMenu) (Object) this;
        if (!EasyApothCompat.enabled || !EasyApothConfig.ENABLE_REROLL.get()) {
            cir.setReturnValue(false);
            return;
        }
        if (menu.enchantSlots.getItem(0).isEmpty()) {
            cir.setReturnValue(false);
            return;
        }

        int lapisCost = EasyApothConfig.REROLL_LAPIS_COST.get();
        int xpCost = EasyApothConfig.REROLL_XP_COST.get();
        boolean takesLevels = EasyApothConfig.REROLL_TAKES_LEVELS.get();
        boolean creative = player.getAbilities().instabuild;
        ItemStack lapis = menu.getSlot(1).getItem();

        if (!creative) {
            if (lapisCost > 0 && lapis.getCount() < lapisCost) {
                cir.setReturnValue(false);
                return;
            }
            if (xpCost > 0) {
                int available = takesLevels ? player.experienceLevel : ExperienceUtil.getTotalXp(player);
                if (available < xpCost) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }

        menu.access.execute((world, pos) -> {
            int seed = player.getRandom().nextInt();
            menu.enchantmentSeed.set(seed);
            player.enchantmentSeed = seed;
            if (!creative) {
                if (lapisCost > 0) {
                    lapis.shrink(lapisCost);
                    menu.getSlot(1).set(lapis);
                }
                if (xpCost > 0) {
                    if (takesLevels) {
                        player.giveExperienceLevels(-xpCost);
                    } else {
                        player.giveExperiencePoints(-xpCost);
                    }
                }
            }
            menu.enchantSlots.setChanged();
            menu.slotsChanged(menu.enchantSlots);
        });
        cir.setReturnValue(true);
    }
}
