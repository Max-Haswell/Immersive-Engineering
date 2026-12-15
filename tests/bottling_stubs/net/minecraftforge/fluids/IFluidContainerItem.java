package net.minecraftforge.fluids;
import net.minecraft.item.ItemStack;
public interface IFluidContainerItem { int fill(ItemStack stack, FluidStack fluid, boolean execute); FluidStack getFluid(ItemStack stack); }
