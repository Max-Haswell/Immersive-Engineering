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
        if (source == null || source.stackSize != 1 || fluid == null || fluid.getFluid()==null || fluid.amount <= 0
                || !(source.getItem() instanceof IFluidContainerItem)) return null;
        try
        {
            IFluidContainerItem container = (IFluidContainerItem)source.getItem();
            ItemStack snapshot=source.copy(); FluidStack fluidSnapshot=fluid.copy();
            FluidStack before=container.getFluid(snapshot.copy());
            if(before!=null) before=before.copy();
            if(before!=null && (before.amount<=0 || !before.isFluidEqual(fluidSnapshot)))return null;
            int simulated = container.fill(snapshot.copy(), fluidSnapshot.copy(), false);
            if (simulated <= 0 || simulated > fluidSnapshot.amount || !ItemStack.areItemStacksEqual(source,snapshot)
                    || fluid.amount!=fluidSnapshot.amount || !fluid.isFluidEqual(fluidSnapshot)) return null;
            ItemStack result = snapshot.copy();
            FluidStack offered = fluidSnapshot.copy(); offered.amount = simulated;
            int actual = container.fill(result, offered, true);
            if (actual <= 0 || actual > simulated || result.stackSize!=1 || result.getItem()!=snapshot.getItem()) return null;
            FluidStack after=container.getFluid(result.copy());
            long expected=(before==null?0L:before.amount)+(long)actual;
            if(after==null || after.amount!=expected || !after.isFluidEqual(fluidSnapshot)
                    || result.getMaxStackSize()<1 || !ItemStack.areItemStacksEqual(source,snapshot)
                    || fluid.amount!=fluidSnapshot.amount || !fluid.isFluidEqual(fluidSnapshot))return null;
            return new Result(result, actual);
        }
        catch(RuntimeException failure) { return null; }
    }
}
