import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerManualPotionTransfer;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.*;
public class MixerManualPotionTransferTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Ctx implements MixerManualPotionTransfer.Context {
  ItemStack held; boolean permitted=true; int slot=0,changed; Runnable onAllowed,onReplace;
  Ctx(ItemStack item){held=item;} public boolean allowed(){if(onAllowed!=null)onAllowed.run();return permitted;}
  public int selectedSlot(){return slot;}public ItemStack held(){return held;}
  public void replace(int i,ItemStack value){held=value;if(onReplace!=null)onReplace.run();}
  public void changed(){changed++;}
 }
 static ItemStack bottle(int meta){return new ItemStack(Items.potionitem,1,meta);}
 public static void main(String[] args){
  Fluid potion=new Fluid("potion");NBTTagCompound tag=new NBTTagCompound();tag.setInteger("IEPotionMeta",101);
  BottlingMachineRecipe.addRecipe(bottle(101),new ItemStack(Items.glass_bottle),new FluidStack(potion,250,tag));
  MixerManualPotionTransfer transfer=new MixerManualPotionTransfer();MultiFluidTank tank=new MultiFluidTank(1000);
  Ctx c=new Ctx(bottle(101));check(transfer.transfer(tank,potion,c));
  check(c.held.getItem()==Items.glass_bottle && c.changed==1 && tank.getFluidAmount()==250 && tank.getFluid().tag.getInteger("IEPotionMeta")==101);
  c=new Ctx(bottle(0));check(transfer.transfer(tank,potion,c) && tank.getFluidAmount()==500 && tank.getFluid().getFluid()==FluidRegistry.WATER);
  c=new Ctx(bottle(999));check(!transfer.transfer(tank,potion,c) && c.held.getItem()==Items.potionitem && tank.getFluidAmount()==500);
  c=new Ctx(bottle(101));c.held.stackSize=2;check(!transfer.transfer(tank,potion,c) && c.held.stackSize==2);
  c=new Ctx(bottle(101));c.held.stackTagCompound=new NBTTagCompound();check(!transfer.transfer(tank,potion,c));
  c=new Ctx(bottle(101));c.permitted=false;check(!transfer.transfer(tank,potion,c) && tank.getFluidAmount()==500);
  MultiFluidTank full=new MultiFluidTank(250);full.fill(new FluidStack(FluidRegistry.WATER,1),true);
  c=new Ctx(bottle(101));check(!transfer.transfer(full,potion,c) && c.held.getItem()==Items.potionitem && full.getFluidAmount()==1);
  final Ctx[] ref={new Ctx(bottle(101))}; final boolean[] nested={true};
  ref[0].onReplace=new Runnable(){public void run(){nested[0]=transfer.transfer(tank,potion,ref[0]);}};
  check(transfer.transfer(tank,potion,ref[0]) && !nested[0] && tank.getFluidAmount()==750);
  final Ctx blocked=new Ctx(bottle(101));blocked.onReplace=new Runnable(){public void run(){blocked.permitted=false;}};
  check(!transfer.transfer(tank,potion,blocked) && blocked.held.getItem()==Items.glass_bottle && tank.getFluidAmount()==750);
  Ctx changedSlot=new Ctx(bottle(101));changedSlot.onReplace=new Runnable(){public void run(){changedSlot.held.stackSize=3;}};
  check(!transfer.transfer(tank,potion,changedSlot) && tank.getFluidAmount()==750);
  // The reverse action always draws the top layer, not an eligible lower layer.
  MultiFluidTank source=new MultiFluidTank(1000);source.fill(new FluidStack(potion,500,tag),true);source.fill(new FluidStack(FluidRegistry.WATER,250),true);
  Ctx empty=new Ctx(new ItemStack(Items.glass_bottle));check(transfer.fillBottle(source,potion,empty));
  check(empty.held.getItem()==Items.potionitem && empty.held.getItemDamage()==0 && source.getFluidAmount()==500 && empty.changed==1);
  empty=new Ctx(new ItemStack(Items.glass_bottle));check(transfer.fillBottle(source,potion,empty));
  check(empty.held.getItemDamage()==101 && source.getFluidAmount()==250 && source.getFluid().tag.getInteger("IEPotionMeta")==101);
  empty=new Ctx(new ItemStack(Items.glass_bottle,2));check(!transfer.fillBottle(source,potion,empty) && source.getFluidAmount()==250);
  empty=new Ctx(new ItemStack(Items.glass_bottle));empty.held.stackTagCompound=new NBTTagCompound();
  check(!transfer.fillBottle(source,potion,empty) && source.getFluidAmount()==250);
  MultiFluidTank shortTank=new MultiFluidTank(1000);shortTank.fill(new FluidStack(FluidRegistry.WATER,249),true);
  empty=new Ctx(new ItemStack(Items.glass_bottle));check(!transfer.fillBottle(shortTank,potion,empty) && shortTank.getFluidAmount()==249);
  MultiFluidTank unknown=new MultiFluidTank(1000);NBTTagCompound bad=new NBTTagCompound();bad.setInteger("IEPotionMeta",999);
  unknown.fill(new FluidStack(potion,250,bad),true);empty=new Ctx(new ItemStack(Items.glass_bottle));
  check(!transfer.fillBottle(unknown,potion,empty) && unknown.getFluidAmount()==250);
  MultiFluidTank mixed=new MultiFluidTank(1000);mixed.fill(new FluidStack(FluidRegistry.WATER,250),true);mixed.fill(new FluidStack(new Fluid("oil"),250),true);
  empty=new Ctx(new ItemStack(Items.glass_bottle));check(!transfer.fillBottle(mixed,potion,empty) && mixed.getFluidAmount()==500);
  final Ctx deniedAfter=new Ctx(new ItemStack(Items.glass_bottle));final int[] calls={0};
  deniedAfter.onAllowed=new Runnable(){public void run(){if(++calls[0]==3)deniedAfter.permitted=false;}};
  check(!transfer.fillBottle(source,potion,deniedAfter) && source.getFluidAmount()==0 && deniedAfter.changed==1 && deniedAfter.held.getItem()==Items.glass_bottle);
  MultiFluidTank reentrantTank=new MultiFluidTank(500);reentrantTank.fill(new FluidStack(FluidRegistry.WATER,250),true);
  final Ctx nestedFill=new Ctx(new ItemStack(Items.glass_bottle));final boolean[] inner={true};
  nestedFill.onReplace=new Runnable(){public void run(){inner[0]=transfer.fillBottle(reentrantTank,potion,nestedFill);}};
  check(transfer.fillBottle(reentrantTank,potion,nestedFill) && !inner[0] && reentrantTank.getFluidAmount()==0);
  // Static Forge containers support both directions without invoking item callbacks.
  net.minecraft.item.Item fullItem=new net.minecraft.item.Item(), emptyItem=new net.minecraft.item.Item();
  Fluid oil=new Fluid("oil");
  FluidContainerRegistry.FluidContainerData mapping=new FluidContainerRegistry.FluidContainerData(new FluidStack(oil,1000),new ItemStack(fullItem),new ItemStack(emptyItem));
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{mapping};
  MultiFluidTank generic=new MultiFluidTank(2000);Ctx fullContainer=new Ctx(new ItemStack(fullItem));
  check(transfer.transfer(generic,potion,fullContainer) && generic.getFluidAmount()==1000 && fullContainer.held.getItem()==emptyItem);
  check(transfer.fillBottle(generic,potion,fullContainer) && generic.getFluidAmount()==0 && fullContainer.held.getItem()==fullItem);
  Ctx stackTwo=new Ctx(new ItemStack(fullItem,2));check(!transfer.transfer(generic,potion,stackTwo) && generic.getFluidAmount()==0);
  MultiFluidTank tooSmall=new MultiFluidTank(500);Ctx cannotFit=new Ctx(new ItemStack(fullItem));
  check(!transfer.transfer(tooSmall,potion,cannotFit) && cannotFit.held.getItem()==fullItem);
  MultiFluidTank layered=new MultiFluidTank(2000);layered.fill(new FluidStack(oil,1000),true);layered.fill(new FluidStack(FluidRegistry.WATER,250),true);
  Ctx emptyCan=new Ctx(new ItemStack(emptyItem));check(!transfer.fillBottle(layered,potion,emptyCan) && layered.getFluidAmount()==1250);
  final Ctx regChanged=new Ctx(new ItemStack(fullItem));
  regChanged.onReplace=new Runnable(){public void run(){FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[0];}};
  check(!transfer.transfer(generic,potion,regChanged) && generic.getFluidAmount()==0 && regChanged.held.getItem()==emptyItem);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{mapping};
  MultiFluidTank reverseDenied=new MultiFluidTank(1000);reverseDenied.fill(new FluidStack(oil,1000),true);
  final Ctx deniedGeneric=new Ctx(new ItemStack(emptyItem));final int[] genericChecks={0};
  deniedGeneric.onAllowed=new Runnable(){public void run(){if(++genericChecks[0]==3)deniedGeneric.permitted=false;}};
  check(!transfer.fillBottle(reverseDenied,potion,deniedGeneric) && reverseDenied.getFluidAmount()==0 && deniedGeneric.changed==1 && deniedGeneric.held.getItem()==emptyItem);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{new FluidContainerRegistry.FluidContainerData(new FluidStack(oil,1000),new ItemStack(fullItem),new ItemStack(fullItem))};
  Ctx identical=new Ctx(new ItemStack(fullItem));check(!transfer.transfer(generic,potion,identical) && generic.getFluidAmount()==0);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{mapping};
  MultiFluidTank changedMapTank=new MultiFluidTank(1000);changedMapTank.fill(new FluidStack(oil,1000),true);
  final Ctx changedMap=new Ctx(new ItemStack(emptyItem));final int[] mapChecks={0};
  changedMap.onAllowed=new Runnable(){public void run(){if(++mapChecks[0]==3)FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[0];}};
  check(!transfer.fillBottle(changedMapTank,potion,changedMap) && changedMapTank.getFluidAmount()==0 && changedMap.changed==1 && changedMap.held.getItem()==emptyItem);
  NBTTagCompound marker=new NBTTagCompound();marker.setInteger("type",42);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[]{new FluidContainerRegistry.FluidContainerData(new FluidStack(oil,1000,marker),new ItemStack(fullItem),new ItemStack(emptyItem))};
  MultiFluidTank untagged=new MultiFluidTank(1000);untagged.fill(new FluidStack(oil,1000),true);
  check(!transfer.fillBottle(untagged,potion,new Ctx(new ItemStack(emptyItem))) && untagged.getFluidAmount()==1000);
  Ctx taggedIn=new Ctx(new ItemStack(fullItem));check(transfer.transfer(generic,potion,taggedIn) && generic.getFluid().tag.getInteger("type")==42);
  check(transfer.fillBottle(generic,potion,taggedIn) && generic.getFluidAmount()==0 && taggedIn.held.getItem()==fullItem);
  FluidContainerRegistry.data=new FluidContainerRegistry.FluidContainerData[0];
  // Dynamic fluid item callbacks receive detached copies and both phases must agree.
  final class PortableTank extends net.minecraft.item.Item implements IFluidContainerItem {
   boolean mismatch,throwing,lie,mutateSimulation; Runnable hook;
   public FluidStack getFluid(ItemStack s){if(hook!=null)hook.run();return s.energy<=0?null:new FluidStack(oil,s.energy);}
   public int getCapacity(ItemStack s){return 1200;}
   public int fill(ItemStack s,FluidStack f,boolean execute){if(hook!=null)hook.run();if(throwing)throw new IllegalStateException();
    int n=Math.min(1200-s.energy,f.amount);if(execute)s.energy+=lie ? 0 : n;else if(mutateSimulation)s.energy=0;return execute && mismatch?n-1:n;}
   public FluidStack drain(ItemStack s,int amount,boolean execute){if(hook!=null)hook.run();if(throwing)throw new IllegalStateException();
    int n=Math.min(s.energy,amount);if(n<=0)return null;if(execute)s.energy-=lie ? 0 : n;else if(mutateSimulation)s.energy=0;
    return new FluidStack(oil,execute && mismatch?n-1:n);}
  }
  PortableTank portable=new PortableTank();ItemStack filledTank=new ItemStack(portable);filledTank.energy=1200;
  Ctx dynamicIn=new Ctx(filledTank);MultiFluidTank fluidTank=new MultiFluidTank(1000);
  check(transfer.transfer(fluidTank,potion,dynamicIn) && filledTank.energy==1200 && dynamicIn.held.energy==200 && fluidTank.getFluidAmount()==1000);
  Ctx dynamicOut=new Ctx(new ItemStack(portable));check(transfer.fillBottle(fluidTank,potion,dynamicOut));
  check(dynamicOut.held.energy==1000 && fluidTank.getFluidAmount()==0);
  portable.mutateSimulation=true;dynamicOut.held.energy=100;fluidTank.fill(new FluidStack(oil,800),true);
  check(transfer.fillBottle(fluidTank,potion,dynamicOut) && dynamicOut.held.energy==900 && fluidTank.getFluidAmount()==0);portable.mutateSimulation=false;
  portable.mismatch=true;fluidTank.fill(new FluidStack(oil,1000),true);ItemStack beforeDynamic=new ItemStack(portable);beforeDynamic.energy=100;
  Ctx mismatch=new Ctx(beforeDynamic);check(!transfer.fillBottle(fluidTank,potion,mismatch) && mismatch.held==beforeDynamic && fluidTank.getFluidAmount()==1000);
  check(!transfer.transfer(fluidTank,potion,new Ctx(filledTank)));portable.mismatch=false;
  portable.lie=true;check(!transfer.fillBottle(fluidTank,potion,mismatch) && fluidTank.getFluidAmount()==1000);portable.lie=false;
  portable.throwing=true;check(!transfer.fillBottle(fluidTank,potion,mismatch) && mismatch.held==beforeDynamic);portable.throwing=false;
  final Ctx revokedDynamic=new Ctx(new ItemStack(portable));portable.hook=new Runnable(){public void run(){revokedDynamic.permitted=false;}};
  check(!transfer.fillBottle(fluidTank,potion,revokedDynamic) && fluidTank.getFluidAmount()==1000 && revokedDynamic.held.energy==0);portable.hook=null;
  final Ctx changedHeld=new Ctx(new ItemStack(portable));portable.hook=new Runnable(){public void run(){changedHeld.held.energy=4;}};
  check(!transfer.fillBottle(fluidTank,potion,changedHeld) && fluidTank.getFluidAmount()==1000);portable.hook=null;
  MultiFluidTank dynamicNoRoom=new MultiFluidTank(250);dynamicNoRoom.fill(new FluidStack(oil,250),true);
  check(!transfer.transfer(dynamicNoRoom,potion,new Ctx(filledTank)) && dynamicNoRoom.getFluidAmount()==250);
  Ctx throwsDuringReplace=new Ctx(bottle(101));throwsDuringReplace.onReplace=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(!transfer.transfer(tank,potion,throwsDuringReplace) && tank.getFluidAmount()==750 && !transfer.isActive());
 }
}
