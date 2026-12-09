package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Exact static Forge registry entries only; never calls an item fill or drain callback. */
public final class MixerRegisteredFluidContainer
{
    private MixerRegisteredFluidContainer() {}
    public static final class Transfer
    {
        public final FluidStack fluid;
        public final ItemStack filled, empty;
        private Transfer(FluidContainerRegistry.FluidContainerData data)
        { fluid=data.fluid.copy(); filled=data.filledContainer.copy(); empty=data.emptyContainer.copy(); }
    }
    public static Transfer fromFilled(ItemStack stack) { return find(stack,null,true); }
    public static Transfer fromEmpty(ItemStack stack,FluidStack fluid) { return find(stack,fluid,false); }
    private static Transfer find(ItemStack stack,FluidStack fluid,boolean filled)
    {
        if(stack==null || stack.stackSize!=1 || stack.getItem()==null || (!filled && fluid==null)) return null;
        try
        {
            for(FluidContainerRegistry.FluidContainerData data:FluidContainerRegistry.getRegisteredFluidContainerData())
            {
                if(data==null || data.fluid==null || data.fluid.getFluid()==null || data.fluid.amount<=0 || data.fluid.amount>8000
                        || data.filledContainer==null || data.emptyContainer==null || data.filledContainer.getItem()==null
                        || data.emptyContainer.getItem()==null || data.filledContainer.stackSize!=1 || data.emptyContainer.stackSize!=1
                        || ItemStack.areItemStacksEqual(data.filledContainer,data.emptyContainer)) continue;
                ItemStack expected=filled?data.filledContainer:data.emptyContainer;
                if(!ItemStack.areItemStacksEqual(stack,expected)) continue;
                if(!filled && (!data.fluid.isFluidEqual(fluid) || data.fluid.amount>fluid.amount)) continue;
                return new Transfer(data);
            }
        }
        catch(RuntimeException ignored) { return null; }
        return null;
    }
    public static boolean same(Transfer a,Transfer b)
    {
        return a!=null && b!=null && a.fluid.amount==b.fluid.amount && a.fluid.isFluidEqual(b.fluid)
                && ItemStack.areItemStacksEqual(a.empty,b.empty) && ItemStack.areItemStacksEqual(a.filled,b.filled);
    }
}
