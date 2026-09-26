package com.kasch_x.easyapothcompat.mixin.client;

import com.kasch_x.easyapothcompat.EasyApothCompat;
import com.kasch_x.easyapothcompat.EasyApothConfig;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ApothEnchantmentScreen.class, remap = false)
public abstract class EnchantmentScreenBookMixin {

    @Inject(method = "extractBook", at = @At("HEAD"), cancellable = true, remap = false)
    private void easyapothcompat$suppressBook(GuiGraphicsExtractor guiGraphics, int x, int y, CallbackInfo ci) {
        if (EasyApothCompat.enabled && EasyApothConfig.ENABLE_REROLL.get()) {
            ci.cancel();
        }
    }
}
