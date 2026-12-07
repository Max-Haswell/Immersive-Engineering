import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidRegistry;
import blusunrize.immersiveengineering.common.util.compat.minetweaker.GardenCloche;
import minetweaker.MineTweakerAPI;
import minetweaker.IUndoableAction;
import minetweaker.api.item.IItemStack;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class GardenClocheMineTweakerTest {
 static void check(boolean value){if(!value) throw new AssertionError();}
 static class Stack implements IItemStack { final ItemStack stack; Stack(ItemStack s){stack=s;} public ItemStack getStack(){return stack;} public int getAmount(){return stack.stackSize;} }
 static class Liquid implements ILiquidStack { final FluidStack fluid; Liquid(Fluid f,int n){fluid=new FluidStack(f,n);} public FluidStack getFluid(){return fluid;} }
 static Stack stack(Object item,int size){return new Stack(new ItemStack(item,size,0,null));}
 public static void main(String[] args){
  Object seedItem=new Object(), soilItem=new Object(), fruit=new Object(); Block plant=new Block();
  Stack seed=stack(seedItem,1), soil=stack(soilItem,1), output=stack(fruit,3);
  GardenCloche.addRenderedRecipe(new IItemStack[]{output},seed,soil,stack(plant,1),7);
  check(MineTweakerAPI.actions.size()==1 && GardenClocheRecipe.isSeed(seed.stack) && GardenClocheRecipe.isSoil(soil.stack));
  GardenClocheRecipe recipe=GardenClocheRecipe.find(seed.stack,soil.stack);
  check(recipe!=null && recipe.getRenderBlock()==plant && recipe.getMaxStage()==7 && recipe.getOutputs()[0].stackSize==3);
  output.stack.stackSize=9;check(recipe.getOutputs()[0].stackSize==3);
  GardenCloche.addRecipe(new IItemStack[]{stack(fruit,1)},seed,soil);
  check(GardenClocheRecipe.find(seed.stack,soil.stack)==recipe);
  IUndoableAction second=MineTweakerAPI.actions.get(1), first=MineTweakerAPI.actions.get(0);
  second.undo(); first.undo(); check(GardenClocheRecipe.find(seed.stack,soil.stack)==null && !GardenClocheRecipe.isSeed(seed.stack));
  first.apply(); second.apply(); check(GardenClocheRecipe.find(seed.stack,soil.stack)==recipe);
  GardenCloche.addRecipe(new IItemStack[]{stack(fruit,1)},stack(seedItem,2),soil);
  GardenCloche.addRecipe(new IItemStack[]{null},seed,soil);
  GardenCloche.addRenderedRecipe(new IItemStack[]{stack(fruit,1)},seed,soil,stack(fruit,1),7);
  GardenCloche.addRenderedRecipe(new IItemStack[]{stack(fruit,1)},seed,soil,stack(plant,1),16);
  GardenCloche.addRecipe(new IItemStack[]{},seed,soil);
  GardenCloche.addRecipe(new IItemStack[]{new Stack(new ItemStack(fruit,1,net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE,null))},seed,soil);
  check(MineTweakerAPI.actions.size()==2 && GardenClocheRecipe.getRecipes().size()==2);
  Object fertilizer=new Object(), other=new Object(); Stack f=stack(fertilizer,1);
  GardenCloche.addFertilizer(f,1.5f); check(GardenClocheFertilizer.findMultiplier(f.stack)==1.5f);
  IUndoableAction a=MineTweakerAPI.actions.get(2);
  GardenCloche.addFertilizer(f,2f); IUndoableAction b=MineTweakerAPI.actions.get(3);
  check(GardenClocheFertilizer.findMultiplier(f.stack)==1.5f);
  b.undo(); check(GardenClocheFertilizer.findMultiplier(f.stack)==1.5f);
  a.undo(); check(GardenClocheFertilizer.findMultiplier(f.stack)==0f);
  a.apply(); b.apply(); check(GardenClocheFertilizer.findMultiplier(f.stack)==1.5f);
  a.undo(); check(GardenClocheFertilizer.findMultiplier(f.stack)==2f);
  b.undo(); check(GardenClocheFertilizer.findMultiplier(f.stack)==0f);
  GardenClocheFertilizer.register(stack(other,1).stack,1.25f);
  GardenCloche.addFertilizer(stack(other,1),2f); IUndoableAction c=MineTweakerAPI.actions.get(4);
  check(GardenClocheFertilizer.findMultiplier(stack(other,1).stack)==1.25f);
  c.undo();check(GardenClocheFertilizer.findMultiplier(stack(other,1).stack)==1.25f);
  GardenCloche.addFertilizer(null,1.5f); GardenCloche.addFertilizer(stack(other,2),1.5f);
  GardenCloche.addFertilizer(stack(other,1),Float.NaN); GardenCloche.addFertilizer(stack(other,1),4.1f);
  check(MineTweakerAPI.actions.size()==5);
  Fluid nutrient=new Fluid("nutrient"), existing=new Fluid("existing");
  GardenCloche.addFluidFertilizer(new Liquid(nutrient,1000),1.5f);
  IUndoableAction firstFluid=MineTweakerAPI.actions.get(5);
  check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==1.5f);
  GardenCloche.addFluidFertilizer(new Liquid(nutrient,250),2f);
  IUndoableAction duplicateFluid=MineTweakerAPI.actions.get(6);
  duplicateFluid.undo(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==1.5f);
  firstFluid.undo(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==0f);
  firstFluid.apply(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==1.5f);
  GardenClocheFluidFertilizer.register(existing,1.25f);
  GardenCloche.addFluidFertilizer(new Liquid(existing,1000),2f);
  MineTweakerAPI.actions.get(7).undo(); check(GardenClocheFluidFertilizer.findMultiplier(existing)==1.25f);
  Liquid tagged=new Liquid(new Fluid("tagged"),1000); tagged.fluid.tag=new Object();
  GardenCloche.addFluidFertilizer(tagged,1.5f);
  GardenCloche.addFluidFertilizer(new Liquid(FluidRegistry.WATER,1000),2f);
  GardenCloche.addFluidFertilizer(new Liquid(new Fluid("zero"),0),2f);
  GardenCloche.addFluidFertilizer(new Liquid(new Fluid("bad"),1000),Float.NaN);
  GardenCloche.addFluidFertilizer(null,2f);
  check(MineTweakerAPI.actions.size()==8 && GardenClocheFluidFertilizer.findMultiplier(FluidRegistry.WATER)==1f);
  firstFluid.undo(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==0f);
  duplicateFluid.apply(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==2f);
  firstFluid.undo(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==2f);
  duplicateFluid.undo(); check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==0f);
  Object advancedSeed=new Object(),advancedSoil=new Object();Stack advanced=stack(advancedSeed,1),advancedGround=stack(advancedSoil,1);
  GardenCloche.addRenderedGrowthRecipe(new IItemStack[]{stack(fruit,1)},advanced,advancedGround,stack(plant,1),7,200,50);
  GardenClocheRecipe advancedRecipe=GardenClocheRecipe.find(advanced.stack,advancedGround.stack);
  check(advancedRecipe!=null && advancedRecipe.getGrowthPercent()==200 && advancedRecipe.getResetPercent()==50 && advancedRecipe.getRenderBlock()==plant);
  IUndoableAction growthAction=MineTweakerAPI.actions.get(8);growthAction.undo();check(GardenClocheRecipe.find(advanced.stack,advancedGround.stack)==null);
  growthAction.apply();check(GardenClocheRecipe.find(advanced.stack,advancedGround.stack)==advancedRecipe);
  GardenCloche.addGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(new Object(),1),advancedGround,24,0);
  GardenCloche.addGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(new Object(),1),advancedGround,100,100);
  check(MineTweakerAPI.actions.size()==9);growthAction.undo();
  Object stackedSeed=new Object(),stackedSoil=new Object();Block stem=new Block(),top=new Block();
  GardenCloche.addStackedGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(stackedSeed,1),stack(stackedSoil,1),stack(stem,1),stack(top,1),150,25);
  GardenClocheRecipe stacked=GardenClocheRecipe.find(stack(stackedSeed,1).stack,stack(stackedSoil,1).stack);
  check(stacked!=null && stacked.getRenderBlock()==stem && stacked.getRenderTop()==top && stacked.getGrowthPercent()==150 && stacked.getResetPercent()==25);
  IUndoableAction stackedAction=MineTweakerAPI.actions.get(9);stackedAction.undo();check(GardenClocheRecipe.find(stack(stackedSeed,1).stack,stack(stackedSoil,1).stack)==null);
  stackedAction.apply();check(GardenClocheRecipe.find(stack(stackedSeed,1).stack,stack(stackedSoil,1).stack)==stacked);
  GardenCloche.addStackedGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(stackedSeed,1),stack(stackedSoil,1),stack(stem,1),stack(fruit,1),100,0);
  GardenCloche.addStackedGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(stackedSeed,1),stack(stackedSoil,1),stack(stem,1),stack(top,1),100,100);
  check(MineTweakerAPI.actions.size()==10);stackedAction.undo();
 }
}
