package blusunrize.immersiveengineering.client.nei;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

/** Read-only discovery; callbacks see a copy and no fill or drain operation is attempted. */
public final class FluidContainerNEILookup
{
    private FluidContainerNEILookup() {}
    public static FluidStack fluid(ItemStack stack)
    {
        if(stack==null || stack.stackSize<=0 || stack.getItem()==null) return null;
        FluidStack found=null;
        try { found=FluidContainerRegistry.getFluidForFilledItem(stack.copy()); } catch(RuntimeException ignored) {}
        if(found==null && stack.getItem() instanceof IFluidContainerItem)
            try { found=((IFluidContainerItem)stack.getItem()).getFluid(stack.copy()); } catch(RuntimeException ignored) {}
        try { return found==null || found.amount<=0 || found.getFluid()==null ? null : found.copy(); }
        catch(RuntimeException ignored) { return null; }
    }
}
