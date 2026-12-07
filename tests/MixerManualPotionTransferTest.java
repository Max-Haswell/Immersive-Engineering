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
  Ctx throwsDuringReplace=new Ctx(bottle(101));throwsDuringReplace.onReplace=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(!transfer.transfer(tank,potion,throwsDuringReplace) && tank.getFluidAmount()==750 && !transfer.isActive());
 }
}
