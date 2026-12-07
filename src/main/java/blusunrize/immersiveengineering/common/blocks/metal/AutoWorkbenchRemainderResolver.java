package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;

/** Resolves Forge containers for at most sixteen workbench input slots. */
public final class AutoWorkbenchRemainderResolver
{
    private AutoWorkbenchRemainderResolver() {}

    /**
     * Runs Forge container callbacks on detached single-item copies, returning one
     * result per consumed item, or null on invalid data or callback failure. Broken
     * damageable remainders are represented by null. Callbacks may mutate other live
     * state; the caller must reject any changes and prevent reentrant execution.
     * This helper does not change the workbench or apply any result.
     */
    public static ItemStack[][] resolve(ItemStack[] inventory, int[] consumed)
    {
        return MixerRemainderResolver.resolveBounded(inventory,consumed,16);
    }
}
