package com.kasch_x.easyapothcompat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class EacAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EasyApothCompat.MODID);

    /**
     * Holds the in-progress enchanting item for Apothic's enchanting table (which uses the vanilla
     * {@link net.minecraft.world.level.block.entity.EnchantingTableBlockEntity}). This reproduces
     * Easy Magic's "items stay after closing" behaviour for Apothic's table.
     */
    public static final Supplier<AttachmentType<ItemStack>> STORED_ITEM =
            ATTACHMENT_TYPES.register("stored_item",
                    () -> AttachmentType.builder(() -> ItemStack.EMPTY)
                            .serialize(ItemStack.CODEC.fieldOf("item"), stack -> !stack.isEmpty())
                            .build());

    private EacAttachments() {}
}
