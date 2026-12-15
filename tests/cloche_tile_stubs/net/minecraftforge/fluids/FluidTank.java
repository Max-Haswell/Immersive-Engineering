package net.minecraftforge.fluids;
import net.minecraft.nbt.NBTTagCompound;
public class FluidTank {
 private FluidStack fluid; private final int cap;
 public FluidTank(int cap){this.cap=cap;} public FluidStack getFluid(){return fluid;} public void setFluid(FluidStack f){fluid=f;}
 public int getCapacity(){return cap;} public int getFluidAmount(){return fluid==null?0:fluid.amount;}
 public int fill(FluidStack f,boolean commit){if(f==null || fluid!=null && !fluid.isFluidEqual(f))return 0;int n=Math.min(f.amount,cap-getFluidAmount());if(commit&&n>0){if(fluid==null){fluid=f.copy();fluid.amount=n;}else fluid.amount+=n;}return n;}
 public FluidStack drain(int n,boolean commit){if(fluid==null)return null;FluidStack r=fluid.copy();r.amount=Math.min(n,fluid.amount);if(commit){fluid.amount-=r.amount;if(fluid.amount==0)fluid=null;}return r;}
 public FluidTankInfo getInfo(){return new FluidTankInfo(fluid,cap);}
 public void writeToNBT(NBTTagCompound n){if(fluid!=null){n.setInteger("amount",fluid.amount);n.setInteger("tag",fluid.tag);}}
 public void readFromNBT(NBTTagCompound n){int amount=n.getInteger("amount");fluid=amount<=0?null:new FluidStack(FluidRegistry.WATER,amount);if(fluid!=null)fluid.tag=n.getInteger("tag");}
}
