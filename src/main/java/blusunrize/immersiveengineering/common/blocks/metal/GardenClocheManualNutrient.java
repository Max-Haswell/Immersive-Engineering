package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Exact static container mappings only; never calls an item fill or drain callback. */
public final class GardenClocheManualNutrient
{
    private GardenClocheManualNutrient() {}
    public static final class Transfer
    {
        public final FluidStack fluid;
        public final ItemStack filled, empty;
        private Transfer(FluidContainerRegistry.FluidContainerData data)
        { fluid=data.fluid.copy(); filled=data.filledContainer.copy(); empty=data.emptyContainer.copy(); }
    }
    public static Transfer resolve(ItemStack held) { return find(held,null,true); }
    public static Transfer resolveEmpty(ItemStack held,FluidStack fluid) { return fluid==null ? null : find(held,fluid,false); }
    /** Used to recognize an empty registered container; the server still validates the tank. */
    public static boolean recognizesEmpty(ItemStack held) { return find(held,null,false)!=null; }
    private static Transfer find(ItemStack held,FluidStack fluid,boolean filled)
    {
        if (held==null || held.stackSize!=1 || held.getItem()==null) return null;
        try
        {
            for (FluidContainerRegistry.FluidContainerData data : FluidContainerRegistry.getRegisteredFluidContainerData())
            {
                if (data==null || data.fluid==null || data.fluid.amount<=0 || data.fluid.amount>4000
                        || data.fluid.getFluid()==null || GardenClocheFluidFertilizer.findMultiplier(data.fluid.getFluid())<=0
                        || data.filledContainer==null || data.emptyContainer==null || data.filledContainer.getItem()==null
                        || data.filledContainer.stackSize!=1 || data.emptyContainer.stackSize!=1
                        || data.emptyContainer.getItem()==null || ItemStack.areItemStacksEqual(data.filledContainer,data.emptyContainer)) continue;
                if (!filled && fluid!=null && (!data.fluid.isFluidEqual(fluid) || data.fluid.amount>fluid.amount)) continue;
                ItemStack expected=filled?data.filledContainer:data.emptyContainer;
                if (ItemStack.areItemStacksEqual(held,expected)) return new Transfer(data);
            }
        }
        catch (RuntimeException ignored) { return null; }
        return null;
    }
    public static boolean same(Transfer a,Transfer b)
    {
        return a!=null && b!=null && a.fluid.amount==b.fluid.amount && a.fluid.isFluidEqual(b.fluid)
                && ItemStack.areItemStacksEqual(a.filled,b.filled) && ItemStack.areItemStacksEqual(a.empty,b.empty);
    }
}
