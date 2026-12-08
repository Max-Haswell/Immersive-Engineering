package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Resolve one explicitly registered static container, without calling its fill or drain methods. */
public final class GardenClocheManualNutrient
{
    private GardenClocheManualNutrient() {}
    public static final class Transfer
    {
        public final FluidStack fluid;
        public final ItemStack empty;
        private Transfer(FluidStack fluid, ItemStack empty) { this.fluid=fluid; this.empty=empty; }
    }
    public static Transfer resolve(ItemStack held)
    {
        if (held==null || held.stackSize!=1 || held.getItem()==null) return null;
        try
        {
            for (FluidContainerRegistry.FluidContainerData data : FluidContainerRegistry.getRegisteredFluidContainerData())
            {
                if (data==null || data.fluid==null || data.fluid.amount<=0 || data.fluid.amount>4000
                        || data.fluid.getFluid()==null || data.fluid.getFluid()==FluidRegistry.WATER
                        || GardenClocheFluidFertilizer.findMultiplier(data.fluid.getFluid())<=0
                        || data.filledContainer==null || data.emptyContainer==null
                        || data.filledContainer.stackSize!=1 || data.emptyContainer.stackSize!=1
                        || data.emptyContainer.getItem()==null
                        || ItemStack.areItemStacksEqual(data.filledContainer,data.emptyContainer)) continue;
                if (held.isItemEqual(data.filledContainer) && ItemStack.areItemStackTagsEqual(held,data.filledContainer))
                    return new Transfer(data.fluid.copy(),data.emptyContainer.copy());
            }
        }
        catch (RuntimeException ignored) { return null; }
        return null;
    }
}
