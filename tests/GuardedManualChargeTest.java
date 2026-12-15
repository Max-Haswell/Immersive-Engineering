import blusunrize.immersiveengineering.common.blocks.metal.GuardedManualCharge;
import cofh.api.energy.IEnergyStorage;
import cofh.api.energy.IEnergyContainerItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class GuardedManualChargeTest {
 static void check(boolean b) { if (!b) throw new AssertionError(); }
 static class Store implements IEnergyStorage {
  int value=500; public int receiveEnergy(int n,boolean sim){return 0;}
  public int extractEnergy(int n,boolean sim){int v=Math.min(n,value);if(!sim)value-=v;return v;}
  public int getEnergyStored(){return value;} public int getMaxEnergyStored(){return 500;}
 }
 static class State implements GuardedManualCharge.Context {
  ItemStack item; boolean allowed=true; int slot,dirty,replaced; Runnable onChanged;
  public boolean allowed(){return allowed;} public int selectedSlot(){return slot;} public ItemStack held(){return item;}
  public void replace(int slot,ItemStack result){check(slot==this.slot);item=result;replaced++;}
  public void changed(){dirty++;if(onChanged!=null)onChanged.run();}
 }
 static class Battery extends Item implements IEnergyContainerItem {
  Runnable callback;
  public int receiveEnergy(ItemStack s,int n,boolean sim){int accepted=Math.min(n,500-s.energy);if(!sim){s.energy+=accepted;if(callback!=null)callback.run();}return accepted;}
  public int extractEnergy(ItemStack s,int n,boolean sim){return 0;} public int getEnergyStored(ItemStack s){return s.energy;} public int getMaxEnergyStored(ItemStack s){return 500;}
 }
 public static void main(String[] args) {
  final Store store=new Store(); final State state=new State(); final GuardedManualCharge guard=new GuardedManualCharge();
  Battery item=new Battery();state.item=new ItemStack(item);ItemStack initial=state.item;
  item.callback=new Runnable(){public void run(){check(guard.isActive() && !guard.charge(store,state));}};
  check(guard.charge(store,state) && store.value==244 && state.item!=initial && state.item.energy==256 && initial.energy==0 && state.dirty==1);
  store.value=500;state.item=new ItemStack(item);state.replaced=0;state.dirty=0;
  item.callback=new Runnable(){public void run(){state.allowed=false;}};
  check(!guard.charge(store,state) && store.value==244 && state.item.energy==0 && state.replaced==0 && state.dirty==1);
  state.allowed=true;store.value=500;state.item=new ItemStack(item);state.replaced=0;
  item.callback=new Runnable(){public void run(){state.slot=1;}};
  check(!guard.charge(store,state) && store.value==244 && state.replaced==0); state.slot=0;
  store.value=500;state.item=new ItemStack(item);state.replaced=0;
  item.callback=new Runnable(){public void run(){state.item.energy=9;}};
  check(!guard.charge(store,state) && store.value==244 && state.item.energy==9 && state.replaced==0);
  store.value=500;state.item=new ItemStack(item);state.replaced=0;
  item.callback=new Runnable(){public void run(){throw new RuntimeException();}};
  check(!guard.charge(store,state) && store.value==244 && !guard.isActive());
  item.callback=null;state.onChanged=new Runnable(){public void run(){check(guard.isActive() && !guard.charge(store,state));}};
  check(guard.charge(store,state) && !guard.isActive());
  state.onChanged=null; store.value=500; state.item=new ItemStack(new Battery() {
   public int receiveEnergy(ItemStack s,int n,boolean sim){ if(sim) state.allowed=false; return n; }
  });
  check(!guard.charge(store,state) && store.value==500 && !guard.isActive());
  state.allowed=true; store.value=500; state.item=new ItemStack(item);
  state.onChanged=new Runnable(){public void run(){throw new RuntimeException();}};
  try { guard.charge(store,state); throw new AssertionError(); } catch(RuntimeException expected){check(!guard.isActive());}
 }
}
