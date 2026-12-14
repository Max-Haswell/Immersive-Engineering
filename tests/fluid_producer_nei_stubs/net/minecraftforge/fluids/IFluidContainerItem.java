package net.minecraftforge.fluids;
import net.minecraft.item.ItemStack;
public interface IFluidContainerItem {
 FluidStack getFluid(ItemStack stack); int getCapacity(ItemStack stack);
 int fill(ItemStack stack,FluidStack fluid,boolean doFill); FluidStack drain(ItemStack stack,int amount,boolean doDrain);
}
