import java.util.*;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.client.nei.*;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.lib.gui.GuiDraw;
import net.minecraftforge.fluids.IFluidContainerItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.fluids.*;

public class FluidProducerNEITest {
 static class Tank implements IFluidContainerItem {Fluid f;Tank(Fluid f){this.f=f;}public FluidStack getFluid(ItemStack s){return new FluidStack(f,50);}public int getCapacity(ItemStack s){return 100;} public int fill(ItemStack s,FluidStack f,boolean d){throw new AssertionError();}public FluidStack drain(ItemStack s,int n,boolean d){throw new AssertionError();}}
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Object item=new Object(),out=new Object();Fluid f=new Fluid();ItemStack seed=new ItemStack(item),result=new ItemStack(out);
  OreDictionary.ores.put("cropTest",new ArrayList<ItemStack>());
  DieselHandler.addSqueezerRecipe("cropTest",80,new FluidStack(f,80),null);
  DieselHandler.addFermenterRecipe("cropTest",80,new FluidStack(f,80),null);
  NEISqueezerHandler sq=new NEISqueezerHandler();NEIFermenterHandler fe=new NEIFermenterHandler();
  sq.loadCraftingRecipes(new String("ieSqueezer"));fe.loadCraftingRecipes(new String("ieFermenter"));
  check(sq.arecipes.isEmpty() && fe.arecipes.isEmpty());
  sq.drawBackground(0);fe.drawBackground(0);GuiRecipe<?> gui=new GuiRecipe<Object>();
  check(!sq.keyTyped(gui,'a',0,0) && !fe.mouseClicked(gui,0,0));
  check(sq.handleTooltip(gui,new ArrayList<String>(),0).isEmpty());
  OreDictionary.getOres("cropTest").add(null);OreDictionary.getOres("cropTest").add(seed);
  DieselHandler.addSqueezerRecipe(seed,0,new FluidStack(f,80),null);
  DieselHandler.addFermenterRecipe(seed,80,new FluidStack(f,0),null);
  DieselHandler.addSqueezerRecipe(seed,80,new FluidStack(f,24001),result);
  DieselHandler.addFermenterRecipe(seed,80,new FluidStack(f,24001),result);
  sq.loadCraftingRecipes(new String("ieSqueezer"));fe.loadCraftingRecipes(new String("ieFermenter"));
  check(sq.arecipes.size()==2 && fe.arecipes.size()==2);
  check(sq.arecipes.get(0).getIngredients().get(0).item.getItem()==item);
  check(sq.arecipes.get(0).getIngredients().get(0).item!=seed);
  check(FluidProducerNEI.input(new Object())==null && FluidProducerNEI.input(new ItemStack(null))==null);
  check(!FluidProducerNEI.validRecipe(seed,null,null,80) && !FluidProducerNEI.validRecipe(seed,result,null,0));
  sq.drawBackground(1);fe.drawBackground(1);GuiDraw.mouse=new java.awt.Point(111,14);check(sq.mouseClicked(gui,0,0) && fe.keyTyped(gui,'a',1,0));
  GuiDraw.mouse=new java.awt.Point(111,78);check(sq.mouseClicked(gui,1,1) && fe.mouseClicked(gui,0,1));
  sq.arecipes.clear();fe.arecipes.clear();
  sq.loadCraftingRecipes(new String("liquid"),new FluidStack(f,1));fe.loadCraftingRecipes(new String("liquid"),new FluidStack(f,1));
  check(sq.arecipes.size()==2 && fe.arecipes.size()==2);
  sq.arecipes.clear();fe.arecipes.clear();FluidStack tagged=new FluidStack(f,1);tagged.tag="different";sq.loadCraftingRecipes("liquid",tagged);fe.loadCraftingRecipes("liquid",tagged);check(sq.arecipes.isEmpty() && fe.arecipes.isEmpty());
  FluidContainerRegistry.bucket=new ItemStack(new Object());FluidContainerRegistry.content=new FluidStack(f,1000);
  sq.loadCraftingRecipes(FluidContainerRegistry.bucket);fe.loadCraftingRecipes(FluidContainerRegistry.bucket);
  check(sq.arecipes.size()==2 && fe.arecipes.size()==2);
  sq.arecipes.clear();fe.arecipes.clear();ItemStack tank=new ItemStack(new Tank(f));sq.loadCraftingRecipes(new String("item"),tank);fe.loadCraftingRecipes(new String("item"),tank);check(sq.arecipes.size()==2 && fe.arecipes.size()==2);
  sq.arecipes.clear();fe.arecipes.clear();sq.loadUsageRecipes(seed);fe.loadUsageRecipes(seed);check(sq.arecipes.size()==1 && fe.arecipes.size()==1);
  check(FluidProducerNEI.level(10,0)==0 && FluidProducerNEI.level(10,24001)==47 && FluidProducerNEI.progress(10,0)==0);
  check(FluidProducerNEI.level(-7,1)>=1 && FluidProducerNEI.level(Integer.MAX_VALUE,1)<=47);
  check(FluidProducerNEI.progress(-7,80)>=0 && FluidProducerNEI.progress(Integer.MAX_VALUE,80)<18);
 }
}
