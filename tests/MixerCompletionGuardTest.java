import blusunrize.immersiveengineering.common.blocks.metal.MixerCompletionGuard;
import blusunrize.immersiveengineering.common.blocks.metal.MixerRemainderResolver;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class MixerCompletionGuardTest {
 static class Energy implements IEnergyStorage {
  int value=10;
  public int getEnergyStored(){return value;}
  public int getMaxEnergyStored(){return 100;}
  public int extractEnergy(int n,boolean simulate){return 0;}
  public int receiveEnergy(int n,boolean simulate){return 0;}
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
 static FluidStack f(String name,int n,String tag){return new FluidStack(name,n,tag);}
 public static void main(String[] args){
  MultiFluidTank tank=new MultiFluidTank(100);tank.fill(f("water",10,"a"),true);tank.fill(f("oil",5,"b"),true);
  Energy energy=new Energy();ItemStack[] slots={new ItemStack(new Item(),2),null};
  MixerCompletionGuard guard=MixerCompletionGuard.capture(tank,energy,slots);
  check(guard!=null && guard.unchanged(tank,energy,slots));
  check(!guard.unchanged(tank,energy,slots.clone()));
  check(!guard.unchanged(new MultiFluidTank(100),energy,slots));
  check(!guard.unchanged(tank,new Energy(),slots));
  slots[0].stackSize--;check(!guard.unchanged(tank,energy,slots));slots[0].stackSize++;
  slots[0].energy=12;check(!guard.unchanged(tank,energy,slots));slots[0].energy=0;
  energy.value--;check(!guard.unchanged(tank,energy,slots));energy.value++;
  tank.drain(f("water",1,"a"),true);check(!guard.unchanged(tank,energy,slots));tank.fill(f("water",1,"a"),true);
  check(guard.unchanged(tank,energy,slots));
  tank.drain(f("water",10,"a"),true);tank.fill(f("water",10,"a"),true);
  check(!guard.unchanged(tank,energy,slots));
  check(MixerCompletionGuard.capture(null,energy,slots)==null);
  check(MixerCompletionGuard.capture(tank,energy,new ItemStack[9])==null);
  // A Forge callback can modify a different live slot, despite receiving a copy.
  final ItemStack[] mutable=new ItemStack[2];
  Item callback=new Item(){
   public boolean hasContainerItem(ItemStack s){return true;}
   public ItemStack getContainerItem(ItemStack s){mutable[1].stackSize--;return new ItemStack(new Item());}
  };
  mutable[0]=new ItemStack(callback);mutable[1]=new ItemStack(new Item(),2);
  MixerCompletionGuard beforeCallback=MixerCompletionGuard.capture(tank,energy,mutable);
  check(MixerRemainderResolver.resolve(mutable,new int[]{1,0})!=null);
  check(!beforeCallback.unchanged(tank,energy,mutable));
  IEnergyStorage throwing=new Energy(){public int getEnergyStored(){throw new IllegalStateException();}};
  check(MixerCompletionGuard.capture(tank,throwing,slots)==null);
  Energy broken=new Energy(){int calls;public int getEnergyStored(){if (++calls>1)throw new IllegalStateException();return 10;}};
  MixerCompletionGuard bad=MixerCompletionGuard.capture(tank,broken,slots);
  check(bad!=null && !bad.unchanged(tank,broken,slots));
 }
}
