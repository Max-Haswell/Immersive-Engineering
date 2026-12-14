package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import net.minecraft.item.ItemStack;

/** Adapts only IE's own computed recycling outputs after a successful furnace preflight. */
public final class NexusRecyclingSync {
    private static volatile NexusStackMapping mapping;
    private NexusRecyclingSync() {}
    static void configure(NexusStackMapping enabled) { mapping=enabled; }
    public static ItemStack output(ItemStack original) {
        NexusStackMapping active=mapping;
        if(active==null || !active.isSource(original))return original;
        ItemStack converted=active.replacement(original);
        return converted==null?original:converted;
    }
}
