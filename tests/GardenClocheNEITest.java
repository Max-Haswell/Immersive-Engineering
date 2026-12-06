import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import java.util.List;
public class GardenClocheNEITest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  Object seed=new Object(),soil=new Object(),first=new Object(),second=new Object();
  ItemStack s=new ItemStack(seed),d=new ItemStack(soil);
  GardenClocheRecipe.register(s,d,new ItemStack[]{new ItemStack(first),new ItemStack(second)},new Block(),7);
  GardenClocheRecipe.register(s,d,new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  // The extra recipe cannot override the built-in wheat rule.
  GardenClocheRecipe.register(new ItemStack(Items.wheat_seeds),new ItemStack(Blocks.dirt),new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  NEIGardenClocheHandler h=new NEIGardenClocheHandler();h.loadCraftingRecipes(new ItemStack(second));
  check(h.arecipes.size()==1);CachedRecipe c=h.arecipes.get(0);
  check(c.getIngredients().size()==2 && c.getResult().item.getItem()==first && c.getOtherStacks().get(0).item.getItem()==second);
  h.arecipes.clear();h.loadUsageRecipes(d);check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes(s);check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadCraftingRecipes("ieGardenCloche");check(h.arecipes.size()==4);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(Items.wheat_seeds));check(h.arecipes.size()==3);
  List<GardenClocheRecipe> snapshot=GardenClocheRecipe.getRecipes();snapshot.clear();check(GardenClocheRecipe.getRecipes().size()==3);
  ItemStack copy=GardenClocheRecipe.getRecipes().get(0).getSeed();copy.stackSize=0;check(GardenClocheRecipe.find(s,d)!=null);
 }
}
