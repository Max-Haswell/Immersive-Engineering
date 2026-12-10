import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import blusunrize.immersiveengineering.common.util.compat.minetweaker.Mixer;
import cofh.api.energy.IEnergyStorage;
import minetweaker.MineTweakerAPI;
import minetweaker.IUndoableAction;
import minetweaker.api.item.*;
import minetweaker.api.oredict.IOreDictEntry;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraft.item.*;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
public class MixerMineTweakerTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Liquid implements ILiquidStack {FluidStack f;Liquid(String name){f=new FluidStack(name,500,"");}public FluidStack getFluid(){return f;} }
 static class Stack implements IItemStack {ItemStack stack;Stack(ItemStack s){stack=s;}public ItemStack getStack(){return stack;}public int getAmount(){return stack.stackSize;} }
 static class Ore implements IOreDictEntry {public String getName(){return "sand";}public int getAmount(){return 1;} }
 static class Energy implements IEnergyStorage {int value=100000;public int receiveEnergy(int n,boolean s){return 0;}public int extractEnergy(int n,boolean s){int used=Math.min(n,value);if(!s)value-=used;return used;}public int getEnergyStored(){return value;}public int getMaxEnergyStored(){return 100000;} }
 public static void main(String[] args){
  Item a=new Item(),sand=new Item();OreDictionary.getOres("sand").add(new ItemStack(sand));
  FluidStack water=new FluidStack("water",500,""), concrete=new FluidStack("concrete",500,"");
  MixerRecipe r0=MixerRecipe.addRecipe(concrete,water,new Object[]{new ItemStack(a,1)},3200);
  MixerRecipe r1=MixerRecipe.addRecipe(new FluidStack("other",500,""),water,new Object[]{new ItemStack(a)},200);
  MixerRecipe r2=MixerRecipe.addRecipe(concrete,water,new Object[]{new ItemStack(sand)},3200);
  Mixer.addRecipe(new Liquid("custom"),new Liquid("water"),new IIngredient[]{new Stack(new ItemStack(a,2)),new Ore(),new Ore()},800);
  check(MixerRecipe.getRecipes().size()==4);
  MixerRecipe r3=MixerRecipe.getRecipes().get(3);
  check(r3.plan(water,new ItemStack[]{new ItemStack(a,2),new ItemStack(sand,2)})!=null);
  Mixer.addRecipe(new Liquid("bad"),new Liquid("water"),new IIngredient[]{new IIngredient(){public int getAmount(){return 1;}}},800);
  Mixer.addRecipe(new Liquid("bad"),new Liquid("water"),new IIngredient[]{new Ore()},0);
  check(MineTweakerAPI.actions.size()==1);
  Mixer.addRecipe(new Liquid("counted"),new Liquid("water"),new IIngredient[]{new IngredientStack(new Ore(),3),new IngredientStack(new Stack(new ItemStack(a)),2)},400);
  check(MineTweakerAPI.actions.size()==2);
  MixerRecipe counted=MixerRecipe.getRecipes().get(4);
  check(counted.plan(water,new ItemStack[]{new ItemStack(sand,3),new ItemStack(a,2)})!=null);
  check(counted.plan(water,new ItemStack[]{new ItemStack(sand,2),new ItemStack(a,2)})==null);
  check(counted.plan(water,new ItemStack[]{new ItemStack(sand,3),new ItemStack(a,1)})==null);
  Mixer.addRecipe(new Liquid("bad"),new Liquid("water"),new IIngredient[]{new IngredientStack(new Ore(),0)},400);
  Mixer.addRecipe(new Liquid("bad"),new Liquid("water"),new IIngredient[]{new IngredientStack(new Ore(),65)},400);
  Mixer.addRecipe(new Liquid("bad"),new Liquid("water"),new IIngredient[]{new IngredientStack(new IIngredient(){public int getAmount(){return 1;}},2)},400);
  check(MineTweakerAPI.actions.size()==2);
  MineTweakerAPI.actions.remove(1).undo(); check(!MixerRecipe.getRecipes().contains(counted));
  Mixer.removeRecipe(new Liquid("concrete"));check(MixerRecipe.getRecipes().size()==2 && MixerRecipe.getRecipes().get(0)==r1);
  IUndoableAction remove=MineTweakerAPI.actions.get(1);remove.undo();
  check(MixerRecipe.getRecipes().get(0)==r0 && MixerRecipe.getRecipes().get(1)==r1 && MixerRecipe.getRecipes().get(2)==r2);
  remove.apply();remove.undo();check(MixerRecipe.getRecipes().get(0)==r0 && MixerRecipe.getRecipes().get(2)==r2);
  IUndoableAction add=MineTweakerAPI.actions.get(0);add.undo();check(!MixerRecipe.getRecipes().contains(r3));add.apply();check(MixerRecipe.getRecipes().contains(r3));
  Mixer.removeAll(); check(MixerRecipe.getRecipes().isEmpty());
  IUndoableAction all=MineTweakerAPI.actions.get(2); all.undo();
  check(MixerRecipe.getRecipes().size()==4 && MixerRecipe.getRecipes().get(0)==r0 && MixerRecipe.getRecipes().get(1)==r1 && MixerRecipe.getRecipes().get(2)==r2 && MixerRecipe.getRecipes().get(3)==r3);
  all.apply(); Mixer.addRecipe(new Liquid("new"),new Liquid("water"),new IIngredient[]{new Ore()},100);
  IUndoableAction after=MineTweakerAPI.actions.get(3); after.undo(); all.undo();
  check(MixerRecipe.getRecipes().size()==4 && MixerRecipe.getRecipes().get(0)==r0 && MixerRecipe.getRecipes().get(3)==r3);
  all.apply(); Mixer.removeAll(); IUndoableAction empty=MineTweakerAPI.actions.get(4);
  empty.undo(); check(MixerRecipe.getRecipes().isEmpty()); all.undo();
  check(MixerRecipe.getRecipes().size()==4 && MixerRecipe.getRecipes().get(2)==r2);
  remove.apply(); all.apply(); all.undo(); remove.undo();
  check(MixerRecipe.getRecipes().size()==4 && MixerRecipe.getRecipes().get(0)==r0 && MixerRecipe.getRecipes().get(1)==r1 && MixerRecipe.getRecipes().get(2)==r2 && MixerRecipe.getRecipes().get(3)==r3);
  all.apply(); all.undo(); check(MixerRecipe.getRecipes().size()==4);
  int before=MineTweakerAPI.actions.size();
  Mixer.removeByInputAndOutput(new Liquid("water"),new Liquid("concrete"));
  IUndoableAction pair=MineTweakerAPI.actions.get(before);check(MixerRecipe.getRecipes().size()==2 && MixerRecipe.getRecipes().get(0)==r1);
  pair.undo();check(MixerRecipe.getRecipes().get(0)==r0 && MixerRecipe.getRecipes().get(2)==r2);
  Mixer.removeByInput(new Liquid("water"));IUndoableAction input=MineTweakerAPI.actions.get(before+1);
  check(MixerRecipe.getRecipes().isEmpty());input.undo();check(MixerRecipe.getRecipes().size()==4 && MixerRecipe.getRecipes().get(3)==r3);
  Mixer.removeByInput(null);Mixer.removeByInputAndOutput(new Liquid("water"),null);check(MineTweakerAPI.actions.size()==before+2);
  MixerRecipe tagged=MixerRecipe.addRecipe(new FluidStack("concrete",500,""),new FluidStack("water",500,"special"),new Object[]{new ItemStack(a)},100);
  Liquid selector=new Liquid("water");selector.f.amount=1;
  Mixer.removeByInput(selector);IUndoableAction untagged=MineTweakerAPI.actions.get(before+2);
  check(MixerRecipe.getRecipes().size()==1 && MixerRecipe.getRecipes().get(0)==tagged);
  untagged.undo();check(MixerRecipe.getRecipes().size()==5 && MixerRecipe.getRecipes().get(4)==tagged);
  MixerRecipe.removeRecipe(tagged);

  MultiFluidTank tank=new MultiFluidTank(8000);tank.fill(water,true);ItemStack[] slots={new ItemStack(a)};MixerProcess process=new MixerProcess();
  check(process.tick(tank,new Energy(),slots,true)==MixerProcess.Result.PROGRESSED);
  MixerRecipe.removeRecipe(r0);MixerRecipe.removeRecipe(r1);
  check(process.tick(tank,new Energy(),slots,true)==MixerProcess.Result.RESET);
  check(tank.getFluidAmount()==500 && slots[0].stackSize==1);
 }
}
