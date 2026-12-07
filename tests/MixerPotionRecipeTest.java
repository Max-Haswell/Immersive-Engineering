import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerPotionRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.*;
public class MixerPotionRecipeTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Energy implements IEnergyStorage {
  int value=6400;public int getEnergyStored(){return value;}public int getMaxEnergyStored(){return 6400;}
  public int extractEnergy(int n,boolean s){int v=Math.min(value,n);if(!s)value-=v;return v;}public int receiveEnergy(int n,boolean s){return 0;}
 }
 public static void main(String[] args){
  check(!MixerPotionRecipe.register(null));
  Fluid potion=new Fluid("ie_potion");check(MixerPotionRecipe.register(potion));
  check(MixerRecipe.getRecipes().size()==9 && BottlingMachineRecipe.recipes.size()==9);
  for(int i=1;i<=8;i++) {
   MixerRecipe r=MixerRecipe.getRecipes().get(i); BottlingMachineRecipe b=BottlingMachineRecipe.recipes.get(i);
   check(r.getFluidInput().tag.getInteger("IEPotionMeta")==16 && r.getFluidOutput().tag.getInteger("IEPotionMeta")==100+i);
   check(r.getEnergy()==6400 && b.fluid.isFluidEqual(r.getFluidOutput()) && b.output.getItemDamage()==100+i);
  }
  MixerRecipe recipe=MixerRecipe.getRecipes().get(0);
  BottlingMachineRecipe bottle=BottlingMachineRecipe.recipes.get(0);
  check(recipe.getEnergy()==6400 && recipe.getFluidInput().amount==1000 && recipe.getFluidOutput().amount==1000);
  check(recipe.getFluidOutput().tag.getInteger("IEPotionMeta")==16);
  check(bottle.fluid.amount==250 && bottle.fluid.getFluid()==potion && bottle.fluid.tag.getInteger("IEPotionMeta")==16);
  check(bottle.output.getItem()==Items.potionitem && bottle.output.getItemDamage()==16 && bottle.input.getItem()==Items.glass_bottle);
  FluidStack changed=recipe.getFluidOutput();changed.tag.setInteger("IEPotionMeta",17);
  check(recipe.getFluidOutput().tag.getInteger("IEPotionMeta")==16 && !changed.isFluidEqual(bottle.fluid));
  MultiFluidTank tank=new MultiFluidTank(8000);tank.fill(new FluidStack(FluidRegistry.WATER,1000),true);
  ItemStack[] items={new ItemStack(Items.nether_wart)};Energy e=new Energy();MixerProcess process=new MixerProcess();
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED);
  check(items[0]==null && e.value==0 && tank.getFluid().containsFluid(bottle.fluid));
  items[0]=new ItemStack(Items.sugar);e.value=6400;
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED && e.value==0);
  BottlingMachineRecipe speed=BottlingMachineRecipe.recipes.get(1);
  check(speed.output.getItemDamage()==101 && tank.getFluid().containsFluid(speed.fluid));
  check(!tank.getFluid().isFluidEqual(bottle.fluid));
  MixerRecipe fish=MixerRecipe.getRecipes().get(8);
  check(fish.plan(recipe.getFluidOutput(),new ItemStack[]{new ItemStack(Items.fish,1,0)})==null);
  check(fish.plan(recipe.getFluidOutput(),new ItemStack[]{new ItemStack(Items.fish,1,3)})!=null);
  check(fish.plan(changed,new ItemStack[]{new ItemStack(Items.fish,1,3)})==null);

 }
}
