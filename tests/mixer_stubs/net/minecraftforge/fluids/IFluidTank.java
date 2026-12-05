package net.minecraftforge.fluids;
public interface IFluidTank {
    FluidStack getFluid(); int getFluidAmount(); int getCapacity(); FluidTankInfo getInfo();
    int fill(FluidStack fluid, boolean execute); FluidStack drain(int amount, boolean execute);
}
