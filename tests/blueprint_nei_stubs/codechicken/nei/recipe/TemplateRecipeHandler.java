package codechicken.nei.recipe;
import java.util.*;
import java.awt.Rectangle;
import codechicken.nei.PositionedStack;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.inventory.GuiContainer;
public abstract class TemplateRecipeHandler {
 public int cycleticks; public List<CachedRecipe> arecipes=new ArrayList<CachedRecipe>(); public List<RecipeTransferRect> transferRects=new ArrayList<RecipeTransferRect>();
 public class CachedRecipe { public List<PositionedStack> getIngredients(){return null;} public PositionedStack getResult(){return null;}public List<PositionedStack> getOtherStacks(){return null;} public PositionedStack getOtherStack(){return null;} }
 public class RecipeTransferRect {public RecipeTransferRect(Rectangle r,String s){} }
 public List<PositionedStack> getCycledIngredients(int i,List<PositionedStack> stacks){return stacks;}
 public void loadCraftingRecipes(String id,Object... items){} public void loadCraftingRecipes(ItemStack item){} public void loadUsageRecipes(ItemStack item){} public void loadUsageRecipes(String id,Object... items){}
 public List<String> handleTooltip(GuiRecipe<?> gui,List<String> tooltip,int recipe){return tooltip;}
 public abstract String getRecipeName(); public abstract String getGuiTexture(); public abstract String getOverlayIdentifier();
 public Class<? extends GuiContainer> getGuiClass(){return null;} public int recipiesPerPage(){return 1;} public void loadTransferRects(){} public void drawBackground(int n){}
}
