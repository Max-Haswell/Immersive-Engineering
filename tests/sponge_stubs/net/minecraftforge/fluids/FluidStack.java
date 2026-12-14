package net.minecraftforge.fluids;
public class FluidStack { public Fluid fluid;public int amount;public FluidStack(Fluid f,int n){fluid=f;amount=n;}public FluidStack copy(){return new FluidStack(fluid,amount);} }
