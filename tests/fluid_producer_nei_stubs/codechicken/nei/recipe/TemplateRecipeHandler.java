package codechicken.nei.recipe;
import java.util.*;
import java.awt.Rectangle;
import codechicken.nei.PositionedStack;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.inventory.GuiContainer;
public abstract class TemplateRecipeHandler {
 public int cycleticks; public List<CachedRecipe> arecipes=new ArrayList<CachedRecipe>(); public List<RecipeTransferRect> transferRects=new ArrayList<RecipeTransferRect>();
 public class CachedRecipe { public PositionedStack getIngredient(){return null;} public List<PositionedStack> getIngredients(){return null;} public PositionedStack getResult(){return null;}public List<PositionedStack> getOtherStacks(){return null;} }
 public class RecipeTransferRect {public RecipeTransferRect(Rectangle r,String s){} }
 public List<PositionedStack> getCycledIngredients(int i,List<PositionedStack> stacks){return stacks;}
 public void loadUsageRecipes(String id,Object... items){} public void loadCraftingRecipes(String id,Object... items){} public void loadCraftingRecipes(ItemStack item){} public void loadUsageRecipes(ItemStack item){}
 public List<String> handleItemTooltip(GuiRecipe<?> g,ItemStack s,List<String> l,int r){return l;}
 public boolean keyTyped(GuiRecipe<?> g,char c,int k,int r){return false;} public boolean mouseClicked(GuiRecipe<?> g,int b,int r){return false;} public List<String> handleTooltip(GuiRecipe<?> g,List<String> l,int r){return l;}
 public abstract String getRecipeName(); public abstract String getGuiTexture(); public abstract String getOverlayIdentifier();
 public Class<? extends GuiContainer> getGuiClass(){return null;} public int recipiesPerPage(){return 1;} public void loadTransferRects(){} public void drawBackground(int n){}
}
