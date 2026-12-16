import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchItemOutput;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

public class AutoWorkbenchItemOutputTest {
 static void check(boolean v) { if(!v)throw new AssertionError(); }
 static ItemStack stack(int n,String tag) { return new ItemStack("gear",n,64,tag); }
 static class Source implements AutoWorkbenchItemOutput.Source {
  ItemStack stack=stack(20,"a"); boolean allowed=true; int checks; Runnable onReserve;
  public ItemStack peek(){return stack;}
  public boolean allowed(ItemStack s){checks++; return allowed;}
  public boolean reserve(ItemStack expected,int n){
   if(stack==null || stack.stackSize!=expected.stackSize || !stack.isItemEqual(expected) || !ItemStack.areItemStackTagsEqual(stack,expected))return false;
   stack.stackSize-=n; if(stack.stackSize==0)stack=null; if(onReserve!=null)onReserve.run(); return true;
  }
 }
 static class Target implements ISidedInventory {
  ItemStack[] slots=new ItemStack[2]; boolean fail,deny; Source source; boolean revoke,changeSource; int side=-1,dirty,insertChecks;
  public int getSizeInventory(){return 2;} public ItemStack getStackInSlot(int i){return slots[i];}
  public int getInventoryStackLimit(){return 64;}
  public boolean isItemValidForSlot(int i,ItemStack s){ if(revoke)source.allowed=false; if(changeSource)source.stack.stackSize--; return !deny; }
  public boolean canInsertItem(int i,ItemStack s,int side){insertChecks++;this.side=side;return side==2;}
  public int[] getAccessibleSlotsFromSide(int side){return new int[]{-1,0,1,99};}
  public void setInventorySlotContents(int i,ItemStack s){slots[i]=s;if(fail)throw new RuntimeException("after write");}
  public void markDirty(){dirty++;}
 }
 public static void main(String[] args){
  Source source=new Source(); Target target=new Target();target.source=source;target.slots[0]=stack(60,"a");
  check(AutoWorkbenchItemOutput.transfer(source,target,2,16)==4);check(source.stack.stackSize==16 && target.slots[0].stackSize==64 && target.side==2 && target.dirty==1);
  check(AutoWorkbenchItemOutput.transfer(source,target,2,16)==16);check(source.stack==null && target.slots[1].stackSize==16);
  source=new Source();target=new Target();target.source=source;target.slots[0]=stack(1,"b");
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==8 && target.slots[0].stackSize==1 && target.slots[1].stackSize==8);
  source=new Source();target=new Target();target.source=source;target.revoke=true;
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==0 && source.stack.stackSize==20 && target.slots[0]==null && target.insertChecks==0);
  source=new Source();target=new Target();target.source=source;target.changeSource=true;
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==0 && target.slots[0]==null && target.insertChecks==0);
  source=new Source();target=new Target();target.source=source;
  final Source revoked=source; source.onReserve=new Runnable(){public void run(){revoked.allowed=false;}};
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==0 && source.stack.stackSize==12 && target.slots[0]==null);
  source=new Source();target=new Target();target.source=source;
  final Target replaced=target; source.onReserve=new Runnable(){public void run(){replaced.slots[0]=stack(7,"b");}};
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==0 && source.stack.stackSize==12 && target.slots[0].stackSize==7 && target.slots[0].tag.equals("b"));
  source=new Source();
  final int[] exposedSlots={0,0};
  target=new Target(){
   public int[] getAccessibleSlotsFromSide(int side){return exposedSlots;}
   public boolean isItemValidForSlot(int slot,ItemStack value){exposedSlots[1]=1;return slot==1;}
  };target.source=source;
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==0 && source.stack.stackSize==20 && target.slots[1]==null);
  // A lying source must never duplicate its stack into the target.
  source=new Source(){public boolean reserve(ItemStack expected,int n){return true;}};target=new Target();target.source=source;
  check(AutoWorkbenchItemOutput.transfer(source,target,2,8)==0 && source.stack.stackSize==20 && target.slots[0]==null);
  // The recipient must be asked about the exact count, not a larger preliminary offer.
  source=new Source();target=new Target(){public boolean isItemValidForSlot(int i,ItemStack s){return s.stackSize==4;}};target.source=source;target.slots[0]=stack(60,"a");
  check(AutoWorkbenchItemOutput.transfer(source,target,2,16)==4 && source.stack.stackSize==16 && target.slots[0].stackSize==64);
  source=new Source();target=new Target(){public boolean isItemValidForSlot(int i,ItemStack s){return s.stackSize>4;}};target.source=source;target.slots[0]=stack(60,"a");target.slots[1]=stack(64,"b");
  check(AutoWorkbenchItemOutput.transfer(source,target,2,16)==0 && source.stack.stackSize==20 && target.slots[0].stackSize==60);
  source=new Source();target=new Target();target.source=source;target.fail=true;
  try {AutoWorkbenchItemOutput.transfer(source,target,2,8);throw new AssertionError();} catch(RuntimeException expected){}
  check(source.stack.stackSize==12 && target.slots[0].stackSize==8);
  source=new Source();target=new Target();target.source=source;check(AutoWorkbenchItemOutput.transfer(source,target,3,8)==0 && source.stack.stackSize==20);
  source=new Source();source.stack=new ItemStack("dynamic",4,64,"a");target=new Target();target.source=source;target.slots[0]=new ItemStack("dynamic",4,64,"a");target.slots[1]=stack(64,"b");
  check(AutoWorkbenchItemOutput.transfer(source,target,2,1)==0 && source.stack.stackSize==4 && target.slots[0].stackSize==4);
  source=new Source();source.stack=new ItemStack("dynamic",4,64,"a");target=new Target(){public boolean isItemValidForSlot(int i,ItemStack s){return s.stackSize==2;}};target.source=source;target.slots[0]=new ItemStack("dynamic",2,64,"a");target.slots[1]=stack(64,"b");
  check(AutoWorkbenchItemOutput.transfer(source,target,2,4)==2 && source.stack.stackSize==2 && target.slots[0].stackSize==4);

 }
}
