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
  ItemStack[] shortSand={new ItemStack(sand),new ItemStack(clay),new ItemStack(gravel)};
  check(recipe.plan(f("water",500),shortSand)==null && recipe.plan(f("water",499),items)==null);
 }
}
