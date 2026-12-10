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
  Object oreSeed=new Object(),oreSoil=new Object();
  GardenCloche.addOreSoilRecipe(new IItemStack[]{stack(fruit,1)},stack(oreSeed,1),"soilTest");
  IUndoableAction oreAction=MineTweakerAPI.actions.get(10);
  net.minecraftforge.oredict.OreDictionary.registerOre("soilTest",stack(oreSoil,1).stack);
  check(GardenClocheRecipe.find(stack(oreSeed,1).stack,stack(oreSoil,1).stack)!=null);
  oreAction.undo();check(GardenClocheRecipe.find(stack(oreSeed,1).stack,stack(oreSoil,1).stack)==null);
  oreAction.apply();check(GardenClocheRecipe.find(stack(oreSeed,1).stack,stack(oreSoil,1).stack)!=null);oreAction.undo();
  GardenCloche.addRenderedOreSoilGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(oreSeed,1),"soilTest",stack(plant,1),7,150,20);
  GardenClocheRecipe oreGrowth=GardenClocheRecipe.find(stack(oreSeed,1).stack,stack(oreSoil,1).stack);
  check(oreGrowth!=null && oreGrowth.getGrowthPercent()==150 && oreGrowth.getResetPercent()==20 && oreGrowth.getRenderBlock()==plant);
  MineTweakerAPI.actions.get(11).undo();
  GardenCloche.addStackedOreSoilGrowthRecipe(new IItemStack[]{stack(fruit,1)},stack(oreSeed,1),"soilTest",stack(stem,1),stack(top,1),200,30);
  GardenClocheRecipe oreStacked=GardenClocheRecipe.find(stack(oreSeed,1).stack,stack(oreSoil,1).stack);
  check(oreStacked!=null && oreStacked.getRenderTop()==top && oreStacked.getGrowthPercent()==200);MineTweakerAPI.actions.get(12).undo();
  GardenCloche.addOreSoilRecipe(new IItemStack[]{stack(fruit,1)},stack(oreSeed,1)," ");check(MineTweakerAPI.actions.size()==13);
  Object oreFertilizer=new Object();GardenCloche.addOreFertilizer("scriptFert",1.75f);
  IUndoableAction oreFertAction=MineTweakerAPI.actions.get(13);
  net.minecraftforge.oredict.OreDictionary.registerOre("scriptFert",stack(oreFertilizer,1).stack);
  check(GardenClocheFertilizer.findMultiplier(stack(oreFertilizer,1).stack)==1.75f);
  oreFertAction.undo();check(GardenClocheFertilizer.findMultiplier(stack(oreFertilizer,1).stack)==0f);
  oreFertAction.apply();check(GardenClocheFertilizer.findMultiplier(stack(oreFertilizer,1).stack)==1.75f);oreFertAction.undo();
  GardenCloche.addOreFertilizer("",2f);GardenCloche.addOreFertilizer("scriptFert",Float.NaN);check(MineTweakerAPI.actions.size()==14);
  Object slowSeedItem=new Object(),slowSoilItem=new Object(); Stack slowSeed=stack(slowSeedItem,1),slowSoil=stack(slowSoilItem,1);
  GardenCloche.addSlowGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,100,0,250);
  GardenClocheRecipe slow=GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack);check(slow!=null && slow.getGrowthDivisor()==250);
  IUndoableAction slowAction=MineTweakerAPI.actions.get(14);slowAction.undo();check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==null);slowAction.apply();check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==slow);slowAction.undo();
  GardenCloche.addRenderedSlowGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,stack(plant,1),7,100,0,5);
  check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack).getGrowthDivisor()==5);MineTweakerAPI.actions.get(15).undo();
  GardenCloche.addStackedSlowGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,stack(stem,1),stack(top,1),100,0,10);
  check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack).getRenderTop()==top);MineTweakerAPI.actions.get(16).undo();
  GardenCloche.addSlowOreSoilGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,"soilTest",100,0,7);
  check(GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack).getGrowthDivisor()==7);MineTweakerAPI.actions.get(17).undo();
  GardenCloche.addRenderedSlowOreSoilGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,"soilTest",stack(plant,1),7,100,0,8);
  check(GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack).getGrowthDivisor()==8);MineTweakerAPI.actions.get(18).undo();
  GardenCloche.addStackedSlowOreSoilGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,"soilTest",stack(stem,1),stack(top,1),100,0,9);
  check(GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack).getGrowthDivisor()==9);MineTweakerAPI.actions.get(19).undo();
  GardenCloche.addSlowGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,100,0,0);
  GardenCloche.addSlowGrowthRecipe(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,100,0,1001);check(MineTweakerAPI.actions.size()==20);
  GardenCloche.addSlowGrowthRecipeWithFertilizer(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,100,0,250,false);
  GardenClocheRecipe inert=GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack);check(inert!=null && !inert.isFertilizerEffective() && inert.getGrowthDivisor()==250);
  IUndoableAction inertAction=MineTweakerAPI.actions.get(20);inertAction.undo();check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==null);inertAction.apply();check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==inert);inertAction.undo();
  GardenCloche.addRenderedSlowGrowthRecipeWithFertilizer(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,stack(plant,1),7,100,0,5,false);check(!GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack).isFertilizerEffective());MineTweakerAPI.actions.get(21).undo();
  GardenCloche.addStackedSlowGrowthRecipeWithFertilizer(new IItemStack[]{stack(fruit,1)},slowSeed,slowSoil,stack(stem,1),stack(top,1),100,0,5,false);check(!GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack).isFertilizerEffective());MineTweakerAPI.actions.get(22).undo();
  GardenCloche.addSlowOreSoilGrowthRecipeWithFertilizer(new IItemStack[]{stack(fruit,1)},slowSeed,"soilTest",100,0,5,false);check(!GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack).isFertilizerEffective());MineTweakerAPI.actions.get(23).undo();
  GardenCloche.addRenderedSlowOreSoilGrowthRecipeWithFertilizer(new IItemStack[]{stack(fruit,1)},slowSeed,"soilTest",stack(plant,1),7,100,0,5,false);check(!GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack).isFertilizerEffective());MineTweakerAPI.actions.get(24).undo();
  GardenCloche.addStackedSlowOreSoilGrowthRecipeWithFertilizer(new IItemStack[]{stack(fruit,1)},slowSeed,"soilTest",stack(stem,1),stack(top,1),100,0,5,false);check(!GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack).isFertilizerEffective());MineTweakerAPI.actions.get(25).undo();
  // Removal is reversible and restores the priority of overlapping and unrelated recipes.
  GardenClocheRecipe firstCrop=GardenClocheRecipe.createRecipe(slowSeed.stack,slowSoil.stack,new ItemStack[]{stack(fruit,1).stack},null,0);
  GardenClocheRecipe middle=GardenClocheRecipe.createRecipe(stack(new Object(),1).stack,slowSoil.stack,new ItemStack[]{stack(fruit,1).stack},null,0);
  GardenClocheRecipe secondCrop=GardenClocheRecipe.createRecipe(slowSeed.stack,slowSoil.stack,new ItemStack[]{stack(fruit,2).stack},null,0);
  GardenClocheRecipe.registerRecipe(firstCrop);GardenClocheRecipe.registerRecipe(middle);GardenClocheRecipe.registerRecipe(secondCrop);
  GardenCloche.removeRecipes(slowSeed,slowSoil);IUndoableAction removal=MineTweakerAPI.actions.get(26);
  check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==null && GardenClocheRecipe.getRecipes().contains(middle));
  removal.undo();java.util.List<GardenClocheRecipe> restored=GardenClocheRecipe.getRecipes();
  check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==firstCrop && restored.indexOf(firstCrop)<restored.indexOf(middle) && restored.indexOf(middle)<restored.indexOf(secondCrop));
  removal.apply();check(GardenClocheRecipe.find(slowSeed.stack,slowSoil.stack)==null);removal.undo();
  GardenClocheRecipe.removeRecipe(firstCrop);GardenClocheRecipe.removeRecipe(middle);GardenClocheRecipe.removeRecipe(secondCrop);
  GardenClocheRecipe oreRemoval=GardenClocheRecipe.createOreSoilGrowthRecipe(slowSeed.stack,"soilTest",new ItemStack[]{stack(fruit,1).stack},null,0,100,0);
  GardenClocheRecipe.registerRecipe(oreRemoval);GardenCloche.removeRecipes(slowSeed,stack(oreSoil,1));
  IUndoableAction oreRemoveAction=MineTweakerAPI.actions.get(27);check(GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack)==null);
  oreRemoveAction.undo();check(GardenClocheRecipe.find(slowSeed.stack,stack(oreSoil,1).stack)==oreRemoval);GardenClocheRecipe.removeRecipe(oreRemoval);
  GardenCloche.removeRecipes(new Stack(new ItemStack(slowSeedItem,1,net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE,null)),slowSoil);
  GardenCloche.removeRecipes(null,slowSoil);check(MineTweakerAPI.actions.size()==28);
  // Optional fertilizer removal includes wildcard and ore entries and restores their order.
  Object special=new Object(),unrelated=new Object();
  GardenClocheFertilizer fFirst=GardenClocheFertilizer.createEntry(new ItemStack(special,1,net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE,null),1.25f);
  GardenClocheFertilizer fOther=GardenClocheFertilizer.createEntry(new ItemStack(unrelated,1,0,null),1.4f);
  GardenClocheFertilizer fOre=GardenClocheFertilizer.createOreEntry("removeFertTest",2f);
  net.minecraftforge.oredict.OreDictionary.registerOre("removeFertTest",new ItemStack(special,1,2,null));
  GardenClocheFertilizer.registerEntry(fFirst);GardenClocheFertilizer.registerEntry(fOther);GardenClocheFertilizer.registerEntry(fOre);
  Stack specialVariant=new Stack(new ItemStack(special,1,2,null));GardenCloche.removeFertilizer(specialVariant);
  IUndoableAction removeFert=MineTweakerAPI.actions.get(28);check(GardenClocheFertilizer.findMultiplier(specialVariant.stack)==0f);
  removeFert.undo();java.util.List<GardenClocheFertilizer> ferts=GardenClocheFertilizer.getEntries();
  check(GardenClocheFertilizer.findMultiplier(specialVariant.stack)==1.25f && ferts.indexOf(fFirst)<ferts.indexOf(fOther) && ferts.indexOf(fOther)<ferts.indexOf(fOre));
  removeFert.apply();check(GardenClocheFertilizer.findMultiplier(specialVariant.stack)==0f);removeFert.undo();
  GardenClocheFertilizer.removeEntry(fFirst);GardenClocheFertilizer.removeEntry(fOther);GardenClocheFertilizer.removeEntry(fOre);
  Fluid customFluid=new Fluid("remove-fluid");GardenClocheFluidFertilizer.Entry fluidEntry=GardenClocheFluidFertilizer.createEntry(customFluid,2f);
  GardenClocheFluidFertilizer.registerEntry(fluidEntry);GardenCloche.removeFluidFertilizer(new Liquid(customFluid,100));
  IUndoableAction removeFluid=MineTweakerAPI.actions.get(29);check(GardenClocheFluidFertilizer.findMultiplier(customFluid)==0f);
  removeFluid.undo();check(GardenClocheFluidFertilizer.getEntry(customFluid)==fluidEntry);removeFluid.apply();
  GardenClocheFluidFertilizer.Entry replacement=GardenClocheFluidFertilizer.createEntry(customFluid,1.5f);GardenClocheFluidFertilizer.registerEntry(replacement);
  removeFluid.undo();check(GardenClocheFluidFertilizer.getEntry(customFluid)==replacement && GardenClocheFluidFertilizer.findMultiplier(customFluid)==1.5f);
  GardenClocheFluidFertilizer.removeEntry(replacement);
  GardenCloche.removeFluidFertilizer(new Liquid(FluidRegistry.WATER,100));GardenCloche.removeFertilizer(null);
  check(MineTweakerAPI.actions.size()==30 && GardenClocheFluidFertilizer.findMultiplier(FluidRegistry.WATER)==1f);
  // Built-in exclusions are reversible, exact by item and metadata, and independently owned.
  Object otherSoil=new Object();GardenCloche.disableBuiltinRecipe(seed,soil);IUndoableAction x=MineTweakerAPI.actions.get(30);
  check(GardenClocheRecipe.isBuiltinExcluded(seed.stack,soil.stack) && !GardenClocheRecipe.isBuiltinExcluded(seed.stack,stack(otherSoil,1).stack));
  GardenCloche.disableBuiltinSeed(seed);IUndoableAction y=MineTweakerAPI.actions.get(31);
  check(GardenClocheRecipe.isBuiltinExcluded(seed.stack,stack(otherSoil,1).stack));
  x.undo();check(GardenClocheRecipe.isBuiltinExcluded(seed.stack,soil.stack));y.undo();check(!GardenClocheRecipe.isBuiltinExcluded(seed.stack,soil.stack));
  x.apply();y.apply();y.undo();check(GardenClocheRecipe.isBuiltinExcluded(seed.stack,soil.stack) && !GardenClocheRecipe.isBuiltinExcluded(seed.stack,stack(otherSoil,1).stack));x.undo();
  GardenCloche.disableBuiltinSeed(null);GardenCloche.disableBuiltinRecipe(seed,null);
  GardenCloche.disableBuiltinSeed(new Stack(new ItemStack(seedItem,1,net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE,null)));
  check(MineTweakerAPI.actions.size()==32);








 }
}
