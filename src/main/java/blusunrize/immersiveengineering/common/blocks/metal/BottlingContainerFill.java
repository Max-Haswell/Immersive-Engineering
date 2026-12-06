package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

/** Prepare a filled copy without allowing container callbacks to mutate the source or tank. */
public final class BottlingContainerFill
{
    public static final class Result
    {
        public final ItemStack stack;
        public final int amount;
        private Result(ItemStack stack, int amount) { this.stack=stack; this.amount=amount; }
    }
    private BottlingContainerFill() {}
    public static Result prepare(ItemStack source, FluidStack fluid)
    {
        if (source == null || source.stackSize != 1 || fluid == null || fluid.amount <= 0
                || !(source.getItem() instanceof IFluidContainerItem)) return null;
        IFluidContainerItem container = (IFluidContainerItem)source.getItem();
        int simulated = container.fill(source.copy(), fluid.copy(), false);
        if (simulated <= 0 || simulated > fluid.amount) return null;
        ItemStack result = source.copy();
        FluidStack offered = fluid.copy(); offered.amount = simulated;
        int actual = container.fill(result, offered, true);
        if (actual <= 0 || actual > simulated) return null;
        return new Result(result, actual);
    }
}
