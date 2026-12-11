import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerConcreteRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

public class MixerConcreteRecipeTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Energy implements IEnergyStorage {
  int amount=3200;
  public int receiveEnergy(int n,boolean sim){return 0;}
  public int extractEnergy(int n,boolean sim){int used=Math.min(amount,n);if(!sim)amount-=used;return used;}
  public int getEnergyStored(){return amount;} public int getMaxEnergyStored(){return 3200;}
 }
 static FluidStack f(String name,int n){return new FluidStack(name,n,"");}
 public static void main(String[] args){
  Item sand=new Item(),clay=new Item(),gravel=new Item();
  OreDictionary.getOres("sand").add(new ItemStack(sand));
  FluidStack water=f("water",1000),concrete=f("concrete",1000);
  ItemStack clayInput=new ItemStack(clay,7), gravelInput=new ItemStack(gravel,3);
  MixerRecipe recipe=MixerConcreteRecipe.register(water,concrete,clayInput,gravelInput);
  check(water.amount==1000 && concrete.amount==1000 && clayInput.stackSize==7 && gravelInput.stackSize==3);
  check(recipe.getFluidInput().amount==500 && recipe.getFluidOutput().amount==500 && recipe.getEnergy()==3200 && recipe.getProcessTime()==500);
  ItemStack[] items={new ItemStack(sand,1),new ItemStack(sand,1),new ItemStack(clay),new ItemStack(gravel)};
  MultiFluidTank tank=new MultiFluidTank(8000);tank.fill(f("water",500),true);
  Energy energy=new Energy();MixerProcess process=new MixerProcess();
  for(int tick=0;tick<499;tick++) check(process.tick(tank,energy,items,true)==MixerProcess.Result.PROGRESSED);
  check(tank.getFluid().isFluidEqual(f("water",500)) && items[0]!=null);
  check(process.tick(tank,energy,items,true)==MixerProcess.Result.COMPLETED && energy.amount==0);
  check(tank.getFluidAmount()==500 && tank.getFluid().isFluidEqual(f("concrete",500)));
  for(ItemStack stack:items)check(stack==null);
  FluidStack fluidClay=f("clay",900); MixerRecipe clayRecipe=MixerConcreteRecipe.registerClay(fluidClay,concrete,gravelInput);
  check(clayRecipe!=null && fluidClay.amount==900 && concrete.amount==1000 && gravelInput.stackSize==3);
  check(clayRecipe.getFluidInput().amount==500 && clayRecipe.getFluidOutput().amount==500 && clayRecipe.getEnergy()==3200);
  ItemStack[] clayItems={new ItemStack(sand,2),new ItemStack(gravel)};
  MultiFluidTank clayTank=new MultiFluidTank(8000); clayTank.fill(f("clay",500),true); Energy clayEnergy=new Energy(); MixerProcess clayProcess=new MixerProcess();
  for(int tick=0;tick<499;tick++) check(clayProcess.tick(clayTank,clayEnergy,clayItems,true)==MixerProcess.Result.PROGRESSED);
  check(clayProcess.tick(clayTank,clayEnergy,clayItems,true)==MixerProcess.Result.COMPLETED && clayEnergy.amount==0);
  check(clayTank.getFluid().isFluidEqual(f("concrete",500)) && clayItems[0]==null && clayItems[1]==null);
  check(MixerConcreteRecipe.registerClay(null,concrete,gravelInput)==null);
  check(MixerConcreteRecipe.registerClay(concrete,concrete,gravelInput)==null);
  // Alternative gravel registrations may arrive later; vanilla remains a fallback.
  Item modGravel=new Item();ItemStack[] oreWaterItems={new ItemStack(sand,2),new ItemStack(clay),new ItemStack(modGravel)};
  ItemStack[] oreClayItems={new ItemStack(sand,2),new ItemStack(modGravel)};
  check(MixerRecipe.findRecipe(f("water",500),oreWaterItems)==null && MixerRecipe.findRecipe(f("clay",500),oreClayItems)==null);
  OreDictionary.getOres("gravel").add(new ItemStack(modGravel));
  check(MixerRecipe.findRecipe(f("water",500),oreWaterItems)!=null && MixerRecipe.findRecipe(f("clay",500),oreClayItems)!=null);
  check(MixerRecipe.findRecipe(f("water",500),new ItemStack[]{new ItemStack(sand,2),new ItemStack(clay),new ItemStack(gravel)})==recipe);
  MultiFluidTank oreTank=new MultiFluidTank(8000);oreTank.fill(f("water",500),true);Energy oreEnergy=new Energy();MixerProcess oreProcess=new MixerProcess();
  for(int tick=0;tick<499;tick++)check(oreProcess.tick(oreTank,oreEnergy,oreWaterItems,true)==MixerProcess.Result.PROGRESSED);
  check(oreProcess.tick(oreTank,oreEnergy,oreWaterItems,true)==MixerProcess.Result.COMPLETED && oreEnergy.amount==0 && oreTank.getFluid().isFluidEqual(f("concrete",500)));
  check(oreWaterItems[0]==null && oreWaterItems[1]==null && oreWaterItems[2]==null);
  MultiFluidTank oreClayTank=new MultiFluidTank(8000);oreClayTank.fill(f("clay",500),true);Energy oreClayEnergy=new Energy();MixerProcess oreClayProcess=new MixerProcess();
  for(int tick=0;tick<499;tick++)check(oreClayProcess.tick(oreClayTank,oreClayEnergy,oreClayItems,true)==MixerProcess.Result.PROGRESSED);
  check(oreClayProcess.tick(oreClayTank,oreClayEnergy,oreClayItems,true)==MixerProcess.Result.COMPLETED && oreClayEnergy.amount==0 && oreClayTank.getFluid().isFluidEqual(f("concrete",500)));
  check(oreClayItems[0]==null && oreClayItems[1]==null);
  ItemStack[] shortSand={new ItemStack(sand),new ItemStack(clay),new ItemStack(gravel)};
  check(recipe.plan(f("water",500),shortSand)==null && recipe.plan(f("water",499),items)==null);
 }
}
