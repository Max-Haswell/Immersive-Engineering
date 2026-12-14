import java.util.*;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.client.nei.NEIBlastFurnaceHandler;
import codechicken.nei.recipe.GuiRecipe;
import net.minecraft.item.ItemStack;
public class BlastFurnaceNEITest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  ItemStack in=new ItemStack(new Object()),out=new ItemStack(new Object()),slag=new ItemStack(new Object()),fuel=new ItemStack(new Object());NEIBlastFurnaceHandler h=new NEIBlastFurnaceHandler();
  h.drawBackground(0);BlastFurnaceRecipe.recipeList.add(null);BlastFurnaceRecipe.addRecipe(out,in,0,slag);BlastFurnaceRecipe.addRecipe(out,in,80,slag);
  h.loadCraftingRecipes(new String("ieBlastFurnace"));check(h.arecipes.size()==1);check(h.arecipes.get(0).getOtherStacks().size()==1);h.drawBackground(0);
  h.arecipes.clear();h.loadCraftingRecipes(slag);check(h.arecipes.size()==1);
  h.arecipes.clear();BlastFurnaceRecipe.addBlastFuel(fuel,100);BlastFurnaceRecipe.blastFuels.put(new ArrayList<ItemStack>(),100);h.loadUsageRecipes(fuel);check(h.arecipes.size()==1 && h.arecipes.get(0).getOtherStacks().size()==2);
  h.cycleticks=-100;check(h.arecipes.get(0).getOtherStacks().size()==2);check(h.handleItemTooltip(new GuiRecipe<Object>(),fuel,new ArrayList<String>(),1).size()==1);
  h.arecipes.clear();h.loadUsageRecipes(in);check(h.arecipes.size()==1);
 }
}
