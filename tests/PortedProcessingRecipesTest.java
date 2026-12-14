import java.util.*;
import blusunrize.immersiveengineering.api.crafting.*;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.crafting.PortedProcessingRecipes;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.compat.TConstructAlloys;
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
  // Conflicting recipes are never shadowed, including another variant in the same ore group.
  CrusherRecipe.recipeList.clear();DieselHandler.squeezerList.clear();MetalPressRecipe.recipeList.clear();
  ItemStack other=new ItemStack(new Object());OreDictionary.getOres("itemSlag").add(other);CrusherRecipe.addRecipe(new ItemStack(new Object()),other,10);
  check(PortedProcessingRecipes.registerCrusher()==3 && CrusherRecipe.findRecipe(slag)==null);
  DieselHandler.addSqueezerRecipe(new ItemStack(Items.rotten_flesh),80,new FluidStack(blood,7),null);check(!PortedProcessingRecipes.registerBlood());
  MetalPressRecipe.addRecipe(new ItemStack(new Object()),graphite,mold,10);check(!PortedProcessingRecipes.registerElectrode());
 }
}
