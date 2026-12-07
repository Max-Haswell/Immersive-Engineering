package net.minecraftforge.fluids;
public class FluidStack {
 public int amount; private final Fluid fluid; public int tag;
 public FluidStack(Fluid f,int n){fluid=f;amount=n;}
 public Fluid getFluid(){return fluid;} public FluidStack copy(){FluidStack c=new FluidStack(fluid,amount);c.tag=tag;return c;}
 public boolean isFluidEqual(FluidStack other){return other!=null && fluid==other.fluid && tag==other.tag;}
}
