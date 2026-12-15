import blusunrize.immersiveengineering.common.util.SafeFluidContainerFill;
import net.minecraft.item.*;import net.minecraftforge.fluids.*;
public class SafeFluidContainerFillTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static final Fluid water=FluidRegistry.WATER;
 static class Bottle extends Item implements IFluidContainerItem {
  boolean fail,lie;
  public FluidStack getFluid(ItemStack s){return s.energy==0?null:new FluidStack(water,s.energy);}
  public int getCapacity(ItemStack s){return 1000;}
  public int fill(ItemStack s,FluidStack f,boolean execute){if(fail)throw new RuntimeException();int n=Math.min(f.amount,1000-s.energy);if(execute)s.energy+=lie?n-1:n;return n;}
  public FluidStack drain(ItemStack s,int n,boolean d){int taken=Math.min(n,s.energy);if(taken<=0)return null;if(d)s.energy-=taken;return new FluidStack(water,taken);}
 }
 static FluidTank tank(int amount){FluidTank t=new FluidTank(10000);t.fill(new FluidStack(water,amount),true);return t;}
 public static void main(String[] args){
  Bottle bottle=new Bottle();ItemStack input=new ItemStack(bottle,1,0);FluidTank t=tank(300);
  ItemStack result=SafeFluidContainerFill.fill(t,input,null);
  check(result!=null && result.energy==300 && input.energy==0 && t.getFluidAmount()==0);
  t=tank(700);ItemStack incompatible=new ItemStack(bottle,1,0);incompatible.energy=5;
  check(SafeFluidContainerFill.fill(t,input,incompatible)==null && input.energy==0 && t.getFluidAmount()==700);
  incompatible.energy=700;incompatible.stackSize=63;
  check(SafeFluidContainerFill.fill(t,input,incompatible)!=null && t.getFluidAmount()==0);
  t=tank(700);incompatible.stackSize=64;
  check(SafeFluidContainerFill.fill(t,input,incompatible)==null && t.getFluidAmount()==700);
  bottle.lie=true;t=tank(700);check(SafeFluidContainerFill.fill(t,input,null)==null && t.getFluidAmount()==700);bottle.lie=false;
  bottle.fail=true;check(SafeFluidContainerFill.fill(t,input,null)==null && t.getFluidAmount()==700);bottle.fail=false;
  Item empty=new Item(),full=new Item();FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{new FluidContainerRegistry.FluidContainerData(new FluidStack(water,1000),new ItemStack(full,1,0),new ItemStack(empty,1,0))};
  t=tank(1000);ItemStack in=new ItemStack(empty,4,0);result=SafeFluidContainerFill.fill(t,in,null);
  check(result!=null && result.getItem()==full && result.stackSize==1 && in.stackSize==4 && t.getFluidAmount()==0);
  t=tank(999);check(SafeFluidContainerFill.fill(t,in,null)==null && t.getFluidAmount()==999);
  t=tank(1000);ItemStack oversizedInput=new ItemStack(empty,65,0);
  check(SafeFluidContainerFill.fill(t,oversizedInput,null)==null && t.getFluidAmount()==1000);
  Item tricky=new Item(){public int getItemStackLimit(ItemStack s){return s.stackSize==1 ? 0 : 64;}};
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{new FluidContainerRegistry.FluidContainerData(new FluidStack(water,1000),new ItemStack(full,1,0),new ItemStack(tricky,1,0))};
  ItemStack oddInput=new ItemStack(tricky,2,0);
  check(SafeFluidContainerFill.fill(t,oddInput,null)==null && t.getFluidAmount()==1000 && oddInput.stackSize==2);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{new FluidContainerRegistry.FluidContainerData(new FluidStack(water,1000),new ItemStack(tricky,1,0),new ItemStack(empty,1,0))};
  FluidTank emptyTank=tank(0);
  check(SafeFluidContainerFill.drain(emptyTank,oddInput,null)==null && emptyTank.getFluidAmount()==0 && oddInput.stackSize==2);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{new FluidContainerRegistry.FluidContainerData(new FluidStack(water,1000),new ItemStack(full,1,0),new ItemStack(empty,1,0))};
  t=tank(0);ItemStack filled=new ItemStack(full,1,0),wrong=new ItemStack(bottle,1,0);
  check(SafeFluidContainerFill.drain(t,filled,wrong)==null && t.getFluidAmount()==0);
  result=SafeFluidContainerFill.drain(t,filled,null);check(result!=null && result.getItem()==empty && t.getFluidAmount()==1000);
  t=tank(0);ItemStack dynamic=new ItemStack(bottle,1,0);dynamic.energy=450;
  result=SafeFluidContainerFill.drain(t,dynamic,null);check(result!=null && result.energy==0 && dynamic.energy==450 && t.getFluidAmount()==450);
  t=tank(9900);check(SafeFluidContainerFill.drain(t,filled,null)==null && t.getFluidAmount()==9900);
  result=SafeFluidContainerFill.drain(t,dynamic,null);check(result!=null && result.energy==350 && dynamic.energy==450 && t.getFluidAmount()==10000);
 }
}
