package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;

/** Detached capacity check for the auto-workbench's sixteen input slots. */
public final class AutoWorkbenchRemainderPlan
{
    private AutoWorkbenchRemainderPlan() {}

    /**
     * Given already-resolved one-item remainders, calculate a detached post-consumption
     * inventory, or return null when invalid, callbacks fail, or leftovers do not fit.
     * This does not resolve Forge containers or modify the machine. Before committing,
     * callers must prevent reentrancy and revalidate the recipe, inventory, output,
     * energy, blueprint and structure after every external callback.
     */
    public static ItemStack[] plan(ItemStack[] inventory, int[] consumed, ItemStack[][] remainders)
    {
        try { return MixerRemainderPlan.planBounded(inventory,consumed,remainders,16); }
        catch (RuntimeException failedCallback) { return null; }
    }
}
