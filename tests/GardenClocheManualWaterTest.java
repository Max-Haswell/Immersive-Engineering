import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
public class GardenClocheManualWaterTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Setup {
  World w=new World();TileEntityGardenCloche t=new TileEntityGardenCloche();EntityPlayer p=new EntityPlayer();
  Setup(){w.put(0,10,0,3,t);w.put(0,11,0,1,new TileEntityGardenCloche());w.put(0,12,0,2,new TileEntityGardenCloche());p.worldObj=w;}
  void held(ItemStack s){p.inventory.items[0]=s;}
  boolean run(int y){return t.fillHeldWater(p,y,1);}
 }
 public static void main(String[] args){
  Setup b=new Setup();b.held(new ItemStack(Items.water_bucket));check(b.run(12));check(b.t.getWater()==1000 && b.p.getHeldItem().getItem()==Items.bucket);
  b.held(new ItemStack(Items.potionitem));check(b.run(11));check(b.t.getWater()==1250 && b.p.getHeldItem().getItem()==Items.glass_bottle);
  b.held(new ItemStack(Items.water_bucket));check(b.run(10));check(b.t.getWater()==2250);
  Setup full=new Setup();full.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,3500),true);full.held(new ItemStack(Items.water_bucket));check(!full.run(10));check(full.t.getWater()==3500 && full.p.getHeldItem().getItem()==Items.water_bucket);
  full.held(new ItemStack(Items.potionitem));check(full.run(10) && full.t.getWater()==3750);
  Setup bad=new Setup();bad.held(new ItemStack(Items.potionitem,1,1));check(!bad.run(10));bad.held(new ItemStack(Items.potionitem,2,0));check(!bad.run(10));ItemStack tagged=new ItemStack(Items.water_bucket);tagged.stackTagCompound=new NBTTagCompound();bad.held(tagged);check(!bad.run(10));check(bad.t.getWater()==0);
  Setup wrong=new Setup();Fluid other=new Fluid();GardenClocheFluidFertilizer.register(other,1.2f);wrong.t.fill(ForgeDirection.UP,new FluidStack(other,1000),true);wrong.held(new ItemStack(Items.water_bucket));check(!wrong.run(10) && wrong.t.getWater()==1000 && wrong.p.getHeldItem().getItem()==Items.water_bucket);
  Setup denied=new Setup();denied.held(new ItemStack(Items.water_bucket));Protection.deniedPosition="0,12,0";check(!denied.run(12) && denied.t.getWater()==0);Protection.deniedPosition=null;
  denied.p.edit=false;check(!denied.run(10));denied.p.edit=true;denied.p.distance=65;check(!denied.run(10));denied.p.distance=0;check(!denied.run(13));check(!denied.t.fillHeldWater(denied.p,10,6));
  Setup revoke=new Setup();revoke.held(new ItemStack(Items.water_bucket));revoke.p.inventory.hook=new Runnable(){public void run(){Protection.deny=true;}};check(!revoke.run(10));Protection.deny=false;check(revoke.t.getWater()==0 && revoke.p.getHeldItem().getItem()==Items.bucket);
  Setup nested=new Setup();nested.held(new ItemStack(Items.water_bucket));final boolean[] entered={false};nested.p.inventory.hook=new Runnable(){public void run(){entered[0]|=nested.run(10);check(nested.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true)==0);}};check(nested.run(10));check(!entered[0] && nested.t.getWater()==1000);
  Setup shifted=new Setup();shifted.held(new ItemStack(Items.water_bucket));shifted.p.inventory.hook=new Runnable(){public void run(){shifted.p.inventory.currentItem=1;}};check(!shifted.run(10) && shifted.t.getWater()==0);
  Setup failed=new Setup();failed.held(new ItemStack(Items.water_bucket));failed.p.inventory.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!failed.run(10) && failed.t.getWater()==0 && failed.t.canModifyInventory());
  Setup broken=new Setup();broken.held(new ItemStack(Items.water_bucket));broken.w.remove(0,12,0);check(!broken.run(10) && broken.t.getWater()==0);
  Setup remote=new Setup();remote.w.isRemote=true;remote.held(new ItemStack(Items.water_bucket));check(!remote.run(10) && remote.t.getWater()==0);
  Setup take=new Setup();take.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1500),true);
  take.held(new ItemStack(Items.bucket));check(take.t.drainHeldWater(take.p,12,1));
  check(take.t.getWater()==500 && take.p.getHeldItem().getItem()==Items.water_bucket);
  take.held(new ItemStack(Items.glass_bottle));check(take.t.drainHeldWater(take.p,11,1));
  check(take.t.getWater()==250 && take.p.getHeldItem().getItem()==Items.potionitem && take.p.getHeldItem().getItemDamage()==0);
  take.held(new ItemStack(Items.bucket));check(!take.t.drainHeldWater(take.p,10,1) && take.t.getWater()==250);
  Setup cannotTake=new Setup();cannotTake.t.fill(ForgeDirection.UP,new FluidStack(other,1000),true);cannotTake.held(new ItemStack(Items.bucket));
  check(!cannotTake.t.drainHeldWater(cannotTake.p,10,1) && cannotTake.t.getWater()==1000);
  take.held(new ItemStack(Items.glass_bottle,2));check(!take.t.drainHeldWater(take.p,10,1));
  take.held(new ItemStack(Items.glass_bottle));Protection.deniedPosition="0,12,0";
  check(!take.t.drainHeldWater(take.p,12,1) && take.t.getWater()==250);Protection.deniedPosition=null;
  Setup takeFail=new Setup();takeFail.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);
  takeFail.held(new ItemStack(Items.bucket));takeFail.p.inventory.hook=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(!takeFail.t.drainHeldWater(takeFail.p,10,1) && takeFail.t.getWater()==0 && takeFail.t.canModifyInventory());
  Fluid nutrient=new Fluid();GardenClocheFluidFertilizer.register(nutrient,1.5f);
  net.minecraft.item.Item fullItem=new net.minecraft.item.Item(), emptyItem=new net.minecraft.item.Item();
  net.minecraftforge.fluids.FluidContainerRegistry.data=new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData[]{
   new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData(new FluidStack(nutrient,1000),new ItemStack(fullItem),new ItemStack(emptyItem))};
  Setup nf=new Setup();nf.held(new ItemStack(fullItem));check(nf.t.fillHeldNutrient(nf.p,12,1));
  check(nf.t.getWater()==1000 && nf.p.getHeldItem().getItem()==emptyItem);
  nf.held(new ItemStack(fullItem));check(nf.t.fillHeldNutrient(nf.p,10,1) && nf.t.getWater()==2000);
  // Registered empty container extracts the matching nutrient and round-trips exactly.
  nf.held(new ItemStack(emptyItem));check(nf.t.drainHeldContainer(nf.p,11,1));
  check(nf.t.getWater()==1000 && nf.p.getHeldItem().getItem()==fullItem);
  Setup nshort=new Setup();nshort.t.fill(ForgeDirection.UP,new FluidStack(nutrient,999),true);nshort.held(new ItemStack(emptyItem));
  check(!nshort.t.drainHeldContainer(nshort.p,10,1) && nshort.t.getWater()==999);
  Setup nwrong=new Setup();nwrong.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);nwrong.held(new ItemStack(emptyItem));
  check(!nwrong.t.drainHeldContainer(nwrong.p,10,1) && nwrong.t.getWater()==1000);
  Setup nrefuse=new Setup();nrefuse.t.fill(ForgeDirection.UP,new FluidStack(nutrient,1000),true);nrefuse.held(new ItemStack(emptyItem));
  Protection.deniedPosition="0,12,0";check(!nrefuse.t.drainHeldContainer(nrefuse.p,12,1) && nrefuse.t.getWater()==1000);Protection.deniedPosition=null;
  Setup nreturnThrow=new Setup();nreturnThrow.t.fill(ForgeDirection.UP,new FluidStack(nutrient,1000),true);nreturnThrow.held(new ItemStack(emptyItem));
  nreturnThrow.p.inventory.hook=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(!nreturnThrow.t.drainHeldContainer(nreturnThrow.p,10,1) && nreturnThrow.t.getWater()==0 && nreturnThrow.t.canModifyInventory());
  Setup nmix=new Setup();nmix.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);nmix.held(new ItemStack(fullItem));
  check(!nmix.t.fillHeldNutrient(nmix.p,10,1) && nmix.t.getWater()==1000 && nmix.p.getHeldItem().getItem()==fullItem);
  Setup nfull=new Setup();nfull.t.fill(ForgeDirection.UP,new FluidStack(nutrient,3500),true);nfull.held(new ItemStack(fullItem));
  check(!nfull.t.fillHeldNutrient(nfull.p,10,1) && nfull.t.getWater()==3500);
  Setup ndenied=new Setup();ndenied.held(new ItemStack(fullItem));Protection.deniedPosition="0,12,0";
  check(!ndenied.t.fillHeldNutrient(ndenied.p,12,1) && ndenied.p.getHeldItem().getItem()==fullItem);Protection.deniedPosition=null;
  Setup nrevoke=new Setup();nrevoke.held(new ItemStack(fullItem));nrevoke.p.inventory.hook=new Runnable(){public void run(){Protection.deny=true;}};
  check(!nrevoke.t.fillHeldNutrient(nrevoke.p,10,1));Protection.deny=false;
  check(nrevoke.t.getWater()==0 && nrevoke.p.getHeldItem().getItem()==emptyItem);
  Setup ntag=new Setup();ItemStack unknown=new ItemStack(fullItem);unknown.stackTagCompound=new NBTTagCompound();ntag.held(unknown);
  check(!ntag.t.fillHeldNutrient(ntag.p,10,1));ntag.held(new ItemStack(fullItem,2));check(!ntag.t.fillHeldNutrient(ntag.p,10,1));
  Setup nnested=new Setup();nnested.held(new ItemStack(fullItem));final boolean[] nestedNutrient={false};
  nnested.p.inventory.hook=new Runnable(){public void run(){nestedNutrient[0]|=nnested.t.fillHeldNutrient(nnested.p,10,1);}};
  check(nnested.t.fillHeldNutrient(nnested.p,10,1) && !nestedNutrient[0] && nnested.t.getWater()==1000);
  Setup nchanged=new Setup();nchanged.held(new ItemStack(fullItem));nchanged.p.inventory.hook=new Runnable(){public void run(){
   net.minecraftforge.fluids.FluidContainerRegistry.data=new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData[0];}};
  check(!nchanged.t.fillHeldNutrient(nchanged.p,10,1) && nchanged.t.getWater()==0 && nchanged.p.getHeldItem().getItem()==emptyItem);
  net.minecraftforge.fluids.FluidContainerRegistry.data=new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData[]{
   new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData(new FluidStack(FluidRegistry.WATER,1000),new ItemStack(fullItem),new ItemStack(emptyItem))};
  Setup waterStatic=new Setup();waterStatic.held(new ItemStack(fullItem));check(waterStatic.t.fillHeldNutrient(waterStatic.p,10,1));
  waterStatic.held(new ItemStack(emptyItem));check(waterStatic.t.drainHeldContainer(waterStatic.p,10,1) && waterStatic.t.getWater()==0);
  Fluid unknownFluid=new Fluid();net.minecraftforge.fluids.FluidContainerRegistry.data=new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData[]{
   new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData(new FluidStack(unknownFluid,1000),new ItemStack(fullItem),new ItemStack(emptyItem))};
  Setup unknownN=new Setup();unknownN.held(new ItemStack(fullItem));check(!unknownN.t.fillHeldNutrient(unknownN.p,10,1));
  net.minecraftforge.fluids.FluidContainerRegistry.data=new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData[]{
   new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData(new FluidStack(nutrient,1000),new ItemStack(fullItem),new ItemStack(fullItem))};
  Setup identical=new Setup();identical.held(new ItemStack(fullItem));check(!identical.t.fillHeldNutrient(identical.p,10,1) && identical.t.getWater()==0);
  net.minecraftforge.fluids.FluidContainerRegistry.data=new net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData[0];
  final class Portable extends net.minecraft.item.Item implements net.minecraftforge.fluids.IFluidContainerItem {
   boolean mismatch,fail; Runnable hook;
   public FluidStack getFluid(ItemStack s){if(hook!=null)hook.run();return s.energy==0?null:new FluidStack(nutrient,s.energy);}
   public int getCapacity(ItemStack s){return 1200;}
   public int fill(ItemStack s,FluidStack f,boolean execute){if(hook!=null)hook.run();if(fail)throw new IllegalStateException();
    if(f.getFluid()!=nutrient)return 0;int n=Math.min(1200-s.energy,f.amount);if(execute)s.energy+=n;return execute && mismatch?n-1:n;}
   public FluidStack drain(ItemStack s,int amount,boolean execute){if(hook!=null)hook.run();if(fail)throw new IllegalStateException();
    int n=Math.min(s.energy,amount);if(n==0)return null;if(execute)s.energy-=n;return new FluidStack(nutrient,execute && mismatch?n-1:n);}
  }
  Portable portable=new Portable();ItemStack sourceStack=new ItemStack(portable);sourceStack.energy=1200;
  Setup dyn=new Setup();dyn.held(sourceStack);check(dyn.t.transferHeldDynamicFluid(dyn.p,12,1,true));
  check(dyn.t.getWater()==1200 && sourceStack.energy==1200 && dyn.p.getHeldItem().energy==0);
  check(dyn.t.transferHeldDynamicFluid(dyn.p,11,1,false) && dyn.t.getWater()==0 && dyn.p.getHeldItem().energy==1200);
  Setup dynPartial=new Setup();dynPartial.t.fill(ForgeDirection.UP,new FluidStack(nutrient,3500),true);
  ItemStack partialContainer=new ItemStack(portable);partialContainer.energy=1000;dynPartial.held(partialContainer);
  check(dynPartial.t.transferHeldDynamicFluid(dynPartial.p,10,1,true) && dynPartial.t.getWater()==4000 && dynPartial.p.getHeldItem().energy==500);
  Setup dynReject=new Setup();dynReject.held(sourceStack);portable.mismatch=true;
  check(!dynReject.t.transferHeldDynamicFluid(dynReject.p,10,1,true) && dynReject.t.getWater()==0 && dynReject.p.getHeldItem()==sourceStack);
  portable.mismatch=false;portable.fail=true;check(!dynReject.t.transferHeldDynamicFluid(dynReject.p,10,1,true) && dynReject.t.getWater()==0);portable.fail=false;
  portable.hook=new Runnable(){public void run(){Protection.deny=true;}};
  check(!dynReject.t.transferHeldDynamicFluid(dynReject.p,10,1,true) && dynReject.t.getWater()==0 && dynReject.p.getHeldItem()==sourceStack);
  portable.hook=null;Protection.deny=false;
  Setup dynRollback=new Setup();dynRollback.t.fill(ForgeDirection.UP,new FluidStack(nutrient,1000),true);dynRollback.held(new ItemStack(portable));
  dynRollback.p.inventory.hook=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(!dynRollback.t.transferHeldDynamicFluid(dynRollback.p,10,1,false) && dynRollback.t.getWater()==0 && dynRollback.t.canModifyInventory());
  World old=new World();TileEntityGardenCloche legacy=new TileEntityGardenCloche();old.put(0,10,0,0,legacy);EntityPlayer player=new EntityPlayer();player.worldObj=old;player.inventory.items[0]=new ItemStack(Items.water_bucket);check(legacy.fillHeldWater(player,10,1) && legacy.getWater()==1000);
 }
}
