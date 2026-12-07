package net.minecraftforge.fluids;
public class FluidStack {
 private final Fluid fluid; public int amount; public String tag;
 public FluidStack(Fluid f,int amount){this.fluid=f;this.amount=amount;}
 public Fluid getFluid(){return fluid;} public String getLocalizedName(){return fluid.name;}
 public FluidStack copy(){FluidStack r=new FluidStack(fluid,amount);r.tag=tag;return r;}
}
