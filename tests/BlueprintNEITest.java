import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.client.nei.NEIBlueprintHandler;
import blusunrize.immersiveengineering.client.nei.NEIAutoWorkbenchHandler;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;

public class BlueprintNEITest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Object result=new Object(),input=new Object();Object[] ingredients=new Object[8];
  for(int i=0;i<8;i++)ingredients[i]=new ItemStack(i==7?input:new Object());
  BlueprintCraftingRecipe.blueprintCategories.add("a");BlueprintCraftingRecipe.blueprintCategories.add("b");
  BlueprintCraftingRecipe.recipeList.get("a").add(new BlueprintCraftingRecipe(new ItemStack(result),ingredients));
  BlueprintCraftingRecipe.recipeList.get("b").add(new BlueprintCraftingRecipe(new ItemStack(new Object()),new ItemStack(input)));
  BlueprintCraftingRecipe.recipeList.get("b").add(null);
  NEIAutoWorkbenchHandler nei=new NEIAutoWorkbenchHandler();
  nei.loadTransferRects();check(nei.transferRects.size()==1 && nei.getGuiClass()==blusunrize.immersiveengineering.client.gui.GuiAutoWorkbench.class);
  nei.loadCraftingRecipes(new String("ieAutoWorkbench"));check(nei.arecipes.size()==2);
  check(nei.arecipes.get(0).getIngredients().size()==6);nei.cycleticks=80;check(nei.arecipes.get(0).getIngredients().size()==2);
  nei.arecipes.clear();nei.loadCraftingRecipes(new ItemStack(result));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(input));check(nei.arecipes.size()==2);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(IEContent.itemBlueprint,1,1));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(IEContent.itemBlueprint,1,-1));check(nei.arecipes.isEmpty());
  nei.loadUsageRecipes(new ItemStack(IEContent.itemBlueprint,1,9));check(nei.arecipes.isEmpty());
  nei.loadUsageRecipes(new ItemStack(IEContent.itemBlueprint,1,32767));check(nei.arecipes.size()==2);
  NEIBlueprintHandler manual=new NEIBlueprintHandler();manual.loadCraftingRecipes(new String("ieBlueprintCrafting"));check(manual.arecipes.size()==2);
 }
}
