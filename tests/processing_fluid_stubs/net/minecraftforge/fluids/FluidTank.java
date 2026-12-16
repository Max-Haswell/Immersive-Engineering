package net.minecraftforge.fluids;
public class FluidTank {
 private FluidStack fluid; private final int capacity;
 public FluidTank(int capacity){this.capacity=capacity;}
 public FluidStack getFluid(){return fluid;}
 public void setFluid(FluidStack f){fluid=f;}
 public int fill(FluidStack f,boolean execute){if(f==null || fluid!=null && !fluid.isFluidEqual(f))return 0;int n=Math.min(f.amount,capacity-(fluid==null?0:fluid.amount));if(execute&&n>0){if(fluid==null){fluid=f.copy();fluid.amount=n;}else fluid.amount+=n;}return n;}
 public FluidStack drain(int amount,boolean execute){if(fluid==null)return null;FluidStack r=fluid.copy();r.amount=Math.min(amount,fluid.amount);if(execute){fluid.amount-=r.amount;if(fluid.amount==0)fluid=null;}return r;}
}
