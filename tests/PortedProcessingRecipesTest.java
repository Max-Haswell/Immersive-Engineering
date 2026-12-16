import java.util.*;
import blusunrize.immersiveengineering.api.crafting.*;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.crafting.PortedProcessingRecipes;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.compat.TConstructAlloys;
import blusunrize.immersiveengineering.common.util.compat.TConstructAluminumBrass;
import blusunrize.immersiveengineering.common.util.compat.EnderIOArcRecipes;
import blusunrize.immersiveengineering.common.util.compat.EnderIOLateAlloys;
import net.minecraft.init.*;import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.*;import net.minecraftforge.oredict.OreDictionary;
public class PortedProcessingRecipesTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static ItemStack ore(String name){ItemStack s=new ItemStack(new Object());OreDictionary.ores.put(name,new ArrayList<ItemStack>(Arrays.asList(s)));return s;}
 public static void main(String[] args){
  check(PortedProcessingRecipes.registerCrusher()==0 && !PortedProcessingRecipes.registerBlood() && !PortedProcessingRecipes.registerElectrode());
  ItemStack slag=ore("itemSlag"),sandstone=ore("sandstone"),clay=ore("blockClay"),coke=ore("blockFuelCoke"),salt=ore("dustSaltpeter");
  check(PortedProcessingRecipes.registerCrusher()==4);
  CrusherRecipe r=CrusherRecipe.findRecipe(slag);check(r.output.item==Blocks.sand && r.output.stackSize==1 && r.energy==1600);
  r=CrusherRecipe.findRecipe(sandstone);check(r.output.stackSize==2 && r.secondaryOutput.length==1 && r.secondaryOutput[0]==salt && r.secondaryChance[0]==.5f);
  r=CrusherRecipe.findRecipe(clay);check(r.output.item==Items.clay_ball && r.output.stackSize==4);
  r=CrusherRecipe.findRecipe(coke);check(r.output.item==IEContent.itemMetal && r.output.damage==17 && r.output.stackSize==9 && r.energy==4800);
  check(PortedProcessingRecipes.registerCrusher()==0);
  Fluid blood=new Fluid();FluidRegistry.fluids.put("blood",blood);check(PortedProcessingRecipes.registerBlood());
  DieselHandler.SqueezerRecipe sq=DieselHandler.findSqueezerRecipe(new ItemStack(Items.rotten_flesh));check(sq!=null && sq.time==80 && sq.fluid.fluid==blood && sq.fluid.amount==5 && sq.output.item==Items.leather);check(!PortedProcessingRecipes.registerBlood());
  ItemStack graphite=ore("ingotHOPGraphite"),mold=new ItemStack(IEContent.itemMold,1,2);check(PortedProcessingRecipes.registerElectrode());
  check(MetalPressRecipe.findRecipe(mold,graphite,true)==null);graphite.stackSize=4;
  MetalPressRecipe press=MetalPressRecipe.findRecipe(mold,graphite,true);check(press!=null && press.inputSize==4 && press.energy==4800 && press.output.item==IEContent.itemGraphiteElectrode && press.output.tag==48000);check(!PortedProcessingRecipes.registerElectrode());
  check(TConstructAlloys.register()==0);
  ItemStack alloy=ore("ingotManyullyn"),cobalt=ore("ingotCobalt"),ardite=ore("ingotArdite"),cobaltDust=ore("dustCobalt"),arditeDust=ore("dustArdite");
  check(TConstructAlloys.register()==4 && TConstructAlloys.register()==0);
  ItemStack[] samples={cobalt,cobaltDust,ardite,arditeDust};
  for(int i=0;i<samples.length;i++){
   ItemStack additive=(i<2?ardite:cobalt).copy();ArcFurnaceRecipe arc=ArcFurnaceRecipe.findRecipe(samples[i].copy(),new ItemStack[]{additive});
   check(arc!=null && arc.output.item==alloy.item && arc.output.stackSize==1 && arc.time==200 && arc.energyPerTick==512 && "Alloying".equals(arc.specialRecipeType));
  }
  check(cobalt.stackSize==1 && ardite.stackSize==1);
  ArcFurnaceRecipe.recipeList.clear();
  ArcFurnaceRecipe prior=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),cobalt.copy(),null,10,10,ardite.copy());
  check(TConstructAlloys.register()==3 && cobalt.stackSize==1 && ardite.stackSize==1);
  check(ArcFurnaceRecipe.findRecipe(cobalt.copy(),new ItemStack[]{ardite.copy()})==prior);
  ArcFurnaceRecipe.recipeList.clear();
  check(TConstructAluminumBrass.register()==0);
  ItemStack aluBrass=ore("ingotAluminumBrass"),copperIn=ore("ingotCopper"),copperDust=ore("dustCopper");
  ItemStack aluminium=ore("dustAluminum"),aluminiumAlt=ore("dustAluminium");
  check(TConstructAluminumBrass.register()==4 && TConstructAluminumBrass.register()==0);
  for(ItemStack base:new ItemStack[]{copperIn,copperDust})for(ItemStack dust:new ItemStack[]{aluminium,aluminiumAlt}) {
   ArcFurnaceRecipe brass=ArcFurnaceRecipe.findRecipe(base.copy(),new ItemStack[]{dust.copy(),dust.copy(),dust.copy()});
   check(brass!=null && brass.output.item==aluBrass.item && brass.output.stackSize==4 && brass.time==100 && brass.energyPerTick==512);
  }
  check(aluminium.stackSize==1 && copperIn.stackSize==1);
  ArcFurnaceRecipe.recipeList.clear();
  ArcFurnaceRecipe oldBrass=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),copperIn.copy(),null,10,10,aluminium.copy(),aluminium.copy(),aluminium.copy());
  check(TConstructAluminumBrass.register()==3 && ArcFurnaceRecipe.findRecipe(copperIn.copy(),new ItemStack[]{aluminium.copy(),aluminium.copy(),aluminium.copy()})==oldBrass);
  ArcFurnaceRecipe.recipeList.clear();
  ItemStack energetic=ore("ingotEnergeticAlloy"),energeticDust=ore("dustEnergeticAlloy"),iron=ore("ingotIron"),ironDust=ore("dustIron"),coal=ore("dustCoal");
  ItemStack phasedGold=ore("ingotPhasedGold"),phasedIron=ore("ingotPhasedIron"),dark=ore("ingotDarkSteel");
  check(EnderIOArcRecipes.register()==6 && EnderIOArcRecipes.register()==0);
  ItemStack[] bases={energetic,energeticDust,iron,ironDust};
  for(int i=0;i<bases.length;i++){
   ArcFurnaceRecipe arc=ArcFurnaceRecipe.findRecipe(bases[i].copy(),new ItemStack[]{new ItemStack(Items.ender_pearl)});
   check(arc!=null && arc.output.item==(i<2?phasedGold:phasedIron).item && arc.time==200 && arc.energyPerTick==512);
  }
  for(ItemStack ironBase:new ItemStack[]{iron,ironDust}){
   ArcFurnaceRecipe arc=ArcFurnaceRecipe.findRecipe(ironBase.copy(),new ItemStack[]{coal.copy(),new ItemStack(Blocks.obsidian)});
   check(arc!=null && arc.output.item==dark.item && arc.time==400 && arc.energyPerTick==512);
  }
  check(coal.stackSize==1 && iron.stackSize==1);
  ArcFurnaceRecipe.recipeList.clear();
  ArcFurnaceRecipe blocked=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),iron.copy(),null,10,10,new ItemStack(Items.ender_pearl));
  check(EnderIOArcRecipes.register()==5);
  check(ArcFurnaceRecipe.findRecipe(iron.copy(),new ItemStack[]{new ItemStack(Items.ender_pearl)})==blocked);
  // Late Ender IO variants resolve their ore groups after optional mods register.
  ArcFurnaceRecipe.recipeList.clear();
  ItemStack electrical=ore("ingotElectricalSteel"),conductive=ore("ingotConductiveIron"),soul=ore("ingotSoularium");
  ItemStack gold=ore("ingotGold"),goldDust=ore("dustGold"),silicon=ore("itemSilicon"),red=ore("dustRedstone"),glow=ore("dustGlowstone");
  check(EnderIOLateAlloys.register()==8 && EnderIOLateAlloys.register()==0);
  for(ItemStack base:new ItemStack[]{iron,ironDust}) {
   ArcFurnaceRecipe e=ArcFurnaceRecipe.findRecipe(base.copy(),new ItemStack[]{coal.copy(),silicon.copy()});
   ArcFurnaceRecipe c=ArcFurnaceRecipe.findRecipe(base.copy(),new ItemStack[]{red.copy()});
   check(e!=null && e.output.item==electrical.item && e.time==400 && e.energyPerTick==512);
   check(c!=null && c.output.item==conductive.item && c.time==100);
  }
  for(ItemStack base:new ItemStack[]{gold,goldDust}) {
   ArcFurnaceRecipe e=ArcFurnaceRecipe.findRecipe(base.copy(),new ItemStack[]{red.copy(),glow.copy()});
   ArcFurnaceRecipe so=ArcFurnaceRecipe.findRecipe(base.copy(),new ItemStack[]{new ItemStack(Blocks.soul_sand)});
   check(e!=null && e.output.item==energetic.item && e.time==200);
   check(so!=null && so.output.item==soul.item && so.time==200);
  }
  check(coal.stackSize==1 && silicon.stackSize==1 && gold.stackSize==1);
  ArcFurnaceRecipe.recipeList.clear();
  ArcFurnaceRecipe priority=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),iron.copy(),null,10,10,coal.copy(),silicon.copy());
  check(EnderIOLateAlloys.register()==7 && ArcFurnaceRecipe.findRecipe(iron.copy(),new ItemStack[]{coal.copy(),silicon.copy()})==priority);
  ArcFurnaceRecipe.recipeList.clear();
  OreDictionary.getOres("itemSilicon").add(null);
  check(EnderIOLateAlloys.register()==6);
  OreDictionary.getOres("itemSilicon").remove(null);
  ArcFurnaceRecipe.recipeList.clear();ItemStack pearlDust=ore("dustEnderPearl");
  check(EnderIOLateAlloys.register()==12 && EnderIOLateAlloys.register()==0);
  for(ItemStack base:new ItemStack[]{energetic,energeticDust,iron,ironDust}) {
   ArcFurnaceRecipe e=ArcFurnaceRecipe.findRecipe(base.copy(),new ItemStack[]{pearlDust.copy()});
   check(e!=null && e.output.item==(base==energetic || base==energeticDust?phasedGold:phasedIron).item && e.time==200);
  }
  check(pearlDust.stackSize==1);
  ArcFurnaceRecipe.recipeList.clear();
  for(int i=0;i<8;i++)OreDictionary.getOres("itemSilicon").add(new ItemStack(new Object()));
  check(EnderIOLateAlloys.register()==10); // More than eight silicon alternatives fail closed.
  while(OreDictionary.getOres("itemSilicon").size()>1)OreDictionary.getOres("itemSilicon").remove(1);


  // Conflicting recipes are never shadowed, including another variant in the same ore group.
  CrusherRecipe.recipeList.clear();DieselHandler.squeezerList.clear();MetalPressRecipe.recipeList.clear();
  ItemStack other=new ItemStack(new Object());OreDictionary.getOres("itemSlag").add(other);CrusherRecipe priorCrusher=CrusherRecipe.addRecipe(new ItemStack(new Object()),other,10);
  check(PortedProcessingRecipes.registerCrusher()==4 && CrusherRecipe.findRecipe(other)==priorCrusher);
  check(CrusherRecipe.findRecipe(slag)!=null && CrusherRecipe.findRecipe(slag).energy==1600 && PortedProcessingRecipes.registerCrusher()==0);
  // A conflicted group still preserves the byproduct and probability for an unhandled member.
  CrusherRecipe.recipeList.clear();ItemStack sandstoneOther=new ItemStack(new Object());OreDictionary.getOres("sandstone").add(sandstoneOther);
  CrusherRecipe existing=CrusherRecipe.addRecipe(new ItemStack(new Object()),sandstoneOther,10);
  ItemStack taggedSlag=new ItemStack(new Object());taggedSlag.tag=1;
  ItemStack wildcardSlag=new ItemStack(new Object(),1,32767);
  OreDictionary.getOres("itemSlag").add(taggedSlag);OreDictionary.getOres("itemSlag").add(wildcardSlag);
  CrusherRecipe.addRecipe(new ItemStack(new Object()),other,10);
  check(PortedProcessingRecipes.registerCrusher()==4 && CrusherRecipe.findRecipe(sandstoneOther)==existing);
  CrusherRecipe partial=CrusherRecipe.findRecipe(sandstone);
  check(partial!=null && partial.energy==1600 && partial.secondaryOutput[0]==salt && partial.secondaryChance[0]==.5f);
  check(CrusherRecipe.findRecipe(taggedSlag)==null && CrusherRecipe.findRecipe(wildcardSlag)==null && PortedProcessingRecipes.registerCrusher()==0);
  DieselHandler.addSqueezerRecipe(new ItemStack(Items.rotten_flesh),80,new FluidStack(blood,7),null);check(!PortedProcessingRecipes.registerBlood());
  MetalPressRecipe priorGraphite=MetalPressRecipe.addRecipe(new ItemStack(new Object()),graphite,mold,10);
  ItemStack alternative=new ItemStack(new Object()), taggedGraphite=new ItemStack(new Object());taggedGraphite.tag=1;
  OreDictionary.getOres("ingotHOPGraphite").add(alternative);OreDictionary.getOres("ingotHOPGraphite").add(taggedGraphite);
  check(PortedProcessingRecipes.registerElectrode());
  check(MetalPressRecipe.findRecipe(mold,graphite,false)==priorGraphite && MetalPressRecipe.findRecipe(mold,taggedGraphite,false)==null);
  check(MetalPressRecipe.findRecipe(mold,alternative,true)==null);alternative.stackSize=4;
  MetalPressRecipe freeGraphite=MetalPressRecipe.findRecipe(mold,alternative,true);
  check(freeGraphite!=null && freeGraphite.inputSize==4 && freeGraphite.energy==4800 && freeGraphite.output.tag==48000);
  check(!PortedProcessingRecipes.registerElectrode());
 }
}
