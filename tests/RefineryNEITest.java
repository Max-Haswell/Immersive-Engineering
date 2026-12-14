import java.util.*;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.client.nei.NEIRefineryHandler;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.lib.gui.GuiDraw;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.*;

public final class RefineryNEITest {
 static class Tank implements IFluidContainerItem {
  Fluid fluid; Tank(Fluid f){fluid=f;}public FluidStack getFluid(ItemStack s){return new FluidStack(fluid,20);}
  public int getCapacity(ItemStack s){return 100;} public int fill(ItemStack s,FluidStack f,boolean d){throw new AssertionError();}public FluidStack drain(ItemStack s,int n,boolean d){throw new AssertionError();}
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Fluid a=new Fluid(),b=new Fluid(),out=new Fluid();NEIRefineryHandler nei=new NEIRefineryHandler();GuiRecipe<?> gui=new GuiRecipe<Object>();
  nei.drawBackground(0);check(!nei.keyTyped(gui,'a',1,0));check(!nei.mouseClicked(gui,0,0));check(nei.handleTooltip(gui,new ArrayList<String>(),0).isEmpty());
  DieselHandler.refineryList.add(null);DieselHandler.addRefineryRecipe(null,new FluidStack(b,20),new FluidStack(out,10));
  DieselHandler.addRefineryRecipe(new FluidStack(a,20),new FluidStack(b,0),new FluidStack(out,10));
  DieselHandler.addRefineryRecipe(new FluidStack(a,20),new FluidStack(b,20),null);
  DieselHandler.addRefineryRecipe(new FluidStack(a,24001),new FluidStack(b,20),new FluidStack(out,24001));
  check(DieselHandler.findIncompleteRefineryRecipe(new FluidStack(a,1),null)==DieselHandler.refineryList.get(4));
  check(DieselHandler.findRefineryRecipe(new FluidStack(b,1),new FluidStack(a,1))==DieselHandler.refineryList.get(4));
  nei.loadCraftingRecipes(new String("ieRefinery"));check(nei.arecipes.size()==1);nei.drawBackground(0);
  GuiDraw.mouse=new java.awt.Point(109,57);check(nei.mouseClicked(gui,0,0));check(nei.keyTyped(gui,'x',1,0));check(nei.handleTooltip(gui,new ArrayList<String>(),0).size()==2);
  GuiDraw.mouse=new java.awt.Point(109,59);check(!nei.mouseClicked(gui,0,0));
  nei.arecipes.clear();nei.loadCraftingRecipes(new String("liquid"),new FluidStack(out,1));check(nei.arecipes.size()==1);
  nei.arecipes.clear();FluidStack tagged=new FluidStack(out,1);tagged.tag="other";nei.loadCraftingRecipes("liquid",tagged);check(nei.arecipes.isEmpty());
  nei.loadCraftingRecipes(new ItemStack(new Tank(out)));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new String("item"),new ItemStack(new Tank(a)));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(new Tank(b)));check(nei.arecipes.size()==1);
  nei.arecipes.clear();FluidContainerRegistry.bucket=new ItemStack(new Object());FluidContainerRegistry.content=new FluidStack(b,1000);
  nei.loadUsageRecipes(FluidContainerRegistry.bucket);check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadCraftingRecipes("liquid",(Object[])null);nei.loadUsageRecipes("item",(Object[])null);check(nei.arecipes.isEmpty());
 }
}
