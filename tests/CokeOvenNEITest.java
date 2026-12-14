import java.util.*;
import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.client.nei.NEICokeOvenHandler;
import blusunrize.immersiveengineering.common.IEContent;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.lib.gui.GuiDraw;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.*;
public class CokeOvenNEITest {
 static class Tank implements IFluidContainerItem {public FluidStack getFluid(ItemStack s){return new FluidStack(IEContent.fluidCreosote,30);}public int getCapacity(ItemStack s){return 100;}public int fill(ItemStack s,FluidStack f,boolean b){throw new AssertionError();}public FluidStack drain(ItemStack s,int n,boolean b){throw new AssertionError();}}
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  IEContent.fluidCreosote=new Fluid();ItemStack input=new ItemStack(new Object()),output=new ItemStack(new Object());GuiRecipe<?> gui=new GuiRecipe<Object>();NEICokeOvenHandler h=new NEICokeOvenHandler();
  h.drawBackground(0);check(!h.mouseClicked(gui,0,0) && !h.keyTyped(gui,'x',1,0));
  CokeOvenRecipe.recipeList.add(null);CokeOvenRecipe.addRecipe(output,input,0,100);CokeOvenRecipe.addRecipe(null,input,80,100);CokeOvenRecipe.addRecipe(output,input,80,0);CokeOvenRecipe.addRecipe(output,input,80,24001);
  h.loadCraftingRecipes(new String("ieCokeOven"));check(h.arecipes.size()==2);h.drawBackground(0);h.drawBackground(1);
  GuiDraw.mouse=new java.awt.Point(125,77);check(h.mouseClicked(gui,0,1));check(h.keyTyped(gui,'x',1,1));check(h.handleTooltip(gui,new ArrayList<String>(),1).size()==2);
  GuiDraw.mouse=new java.awt.Point(125,13);check(!h.mouseClicked(gui,0,0));
  h.arecipes.clear();h.loadCraftingRecipes(new String("liquid"),new FluidStack(IEContent.fluidCreosote,1));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(new Tank()));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadCraftingRecipes(output);check(h.arecipes.size()==2);
  h.arecipes.clear();h.loadUsageRecipes(input);check(h.arecipes.size()==1);
  h.arecipes.clear();FluidStack tagged=new FluidStack(IEContent.fluidCreosote,1);tagged.tag="other";h.loadCraftingRecipes("liquid",tagged);check(h.arecipes.isEmpty());
 }
}
