package net.minecraftforge.fluids;
public class FluidStack { public Fluid fluid;public int amount;public FluidStack(Fluid f,int n){fluid=f;amount=n;}public Fluid getFluid(){return fluid;}public boolean isFluidEqual(FluidStack o){return o!=null && fluid==o.fluid;}public FluidStack copy(){return new FluidStack(fluid,amount);} }
