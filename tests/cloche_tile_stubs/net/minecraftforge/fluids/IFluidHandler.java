package net.minecraftforge.fluids;
import net.minecraftforge.common.util.ForgeDirection;
public interface IFluidHandler {
 int fill(ForgeDirection from,FluidStack fluid,boolean doFill);FluidStack drain(ForgeDirection from,FluidStack fluid,boolean doDrain);FluidStack drain(ForgeDirection from,int maxDrain,boolean doDrain);boolean canFill(ForgeDirection from,Fluid fluid);boolean canDrain(ForgeDirection from,Fluid fluid);FluidTankInfo[] getTankInfo(ForgeDirection from);
}
