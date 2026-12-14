package net.minecraftforge.fluids;
public class FluidStack {
 public Fluid fluid;public int amount;public Object tag;
 public FluidStack(Fluid f,int n){fluid=f;amount=n;}
 public String getLocalizedName(){return "fluid";}public Fluid getFluid(){return fluid;}
 public boolean isFluidEqual(FluidStack o){return o!=null && fluid==o.fluid && (tag==null?o.tag==null:tag.equals(o.tag));}
 public FluidStack copy(){FluidStack s=new FluidStack(fluid,amount);s.tag=tag;return s;}
}
