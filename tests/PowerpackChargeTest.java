import blusunrize.immersiveengineering.common.items.PowerpackCharge;
import cofh.api.energy.IEnergyContainerItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class PowerpackChargeTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Battery extends Item implements IEnergyContainerItem {
  int sim=120,actual=120; Context context; boolean mutateSource,mutateSlot,throwsAfter,mutateCount;
  public int receiveEnergy(ItemStack s,int amount,boolean simulation){
   if(simulation) { s.energy=999; return sim; }
   s.energy+=actual; if(mutateCount) s.stackSize=64;
   if(mutateSource) context.valid=false;
   if(mutateSlot) context.stack=new ItemStack(this);
   if(throwsAfter) throw new RuntimeException();
   return actual;
  }
  public int extractEnergy(ItemStack s,int n,boolean simulate){return 0;}
  public int getEnergyStored(ItemStack s){return s.energy;}
  public int getMaxEnergyStored(ItemStack s){return 1000;}
 }
 static class Context implements PowerpackCharge.Context {
  ItemStack stack; int energy=500,replacements; boolean valid=true;
  public boolean valid(){return valid;} public int available(){return energy;}
  public boolean reserve(int amount){if(!valid||energy<amount)return false;energy-=amount;return true;}
  public ItemStack current(){return stack;} public void replace(ItemStack result){stack=result;replacements++;}
 }
 static Context make(Battery b){Context c=new Context();c.stack=new ItemStack(b);b.context=c;return c;}
 public static void main(String[] args){
  Battery b=new Battery();Context c=make(b); ItemStack original=c.stack;
  check(PowerpackCharge.transfer(c,256)==120 && c.energy==380 && c.stack.energy==120 && original.energy==0 && c.replacements==1);
  b=new Battery();c=make(b);b.actual=60;check(PowerpackCharge.transfer(c,256)==60 && c.energy==380 && c.stack.energy==60);
  b=new Battery();c=make(b);b.sim=257;check(PowerpackCharge.transfer(c,256)==0 && c.energy==500 && c.replacements==0);
  b=new Battery();c=make(b);b.actual=121;check(PowerpackCharge.transfer(c,256)==0 && c.energy==380 && c.replacements==0);
  b=new Battery();c=make(b);b.mutateSource=true;check(PowerpackCharge.transfer(c,256)==0 && c.energy==380 && c.replacements==0);
  b=new Battery();c=make(b);b.mutateSlot=true;check(PowerpackCharge.transfer(c,256)==0 && c.energy==380 && c.replacements==0);
  b=new Battery();c=make(b);b.throwsAfter=true;check(PowerpackCharge.transfer(c,256)==0 && c.energy==380 && c.replacements==0);
  b=new Battery();c=make(b);b.mutateCount=true;check(PowerpackCharge.transfer(c,256)==0 && c.energy==380 && c.replacements==0 && c.stack.stackSize==1);
  b=new Battery();c=make(b);c.stack.stackSize=2;check(PowerpackCharge.transfer(c,256)==0 && c.energy==500);
 }
}
