import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.client.nei.NEIMixerHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.oredict.OreDictionary;

public class MixerNEITest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static FluidStack fluid(String name){return new FluidStack(name,500,"");}
 public static void main(String[] args){
  Item sand=new Item(), clay=new Item(), bucket=new Item();
  OreDictionary.getOres("sand").add(new ItemStack(sand));
  Object[] inputs={"sand",new ItemStack(clay,2),"sand","sand","sand","sand","sand","sand",new ItemStack(clay)};
  MixerRecipe recipe=MixerRecipe.addRecipe(fluid("concrete"),fluid("water"),inputs,3200);
  check(recipe.acceptsIngredient(new ItemStack(sand)) && recipe.acceptsIngredient(new ItemStack(clay)));
  check(!recipe.acceptsIngredient(new ItemStack(bucket)));
  Object[] copy=recipe.getIngredients();((ItemStack)copy[1]).stackSize=99;copy[0]="other";
  check(((ItemStack)recipe.getIngredients()[1]).stackSize==2 && "sand".equals(recipe.getIngredients()[0]));
  MixerRecipe.getRecipes().clear();check(MixerRecipe.getRecipes().size()==1);
  NEIMixerHandler handler=new NEIMixerHandler();handler.loadUsageRecipes(new ItemStack(sand));check(handler.arecipes.size()==1);
  CachedRecipe cached=handler.arecipes.get(0);check(cached.getIngredients().size()==8 && cached.getIngredients().get(1).item.stackSize==2);
  handler.cycleticks=80;check(cached.getIngredients().size()==1 && cached.getIngredients().get(0).item.getItem()==clay);
  handler.drawBackground(0);handler.arecipes.clear();handler.loadCraftingRecipes("liquid",fluid("concrete"));check(handler.arecipes.size()==1);
  handler.arecipes.clear();handler.loadUsageRecipes("liquid",fluid("water"));check(handler.arecipes.size()==1);
  handler.arecipes.clear();handler.loadUsageRecipes("liquid",fluid("concrete"));check(handler.arecipes.isEmpty());
  FluidContainerRegistry.bucket=new ItemStack(bucket);FluidContainerRegistry.content=fluid("concrete");
  handler.loadCraftingRecipes(new ItemStack(bucket));check(handler.arecipes.size()==1);
  handler.arecipes.clear();handler.loadCraftingRecipes("ieMixer");check(handler.arecipes.size()==1);
  // The "item" route must check both the item itself and its registered fluid, without duplicate entries.
  MixerRecipe itemRecipe=MixerRecipe.addRecipe(fluid("other"),fluid("oil"),new Object[]{new ItemStack(bucket)},400);
  MixerRecipe bothRecipe=MixerRecipe.addRecipe(fluid("other"),fluid("concrete"),new Object[]{new ItemStack(bucket)},400);
  handler.arecipes.clear();handler.loadUsageRecipes("item",new ItemStack(bucket));
  check(handler.arecipes.size()==2);
  handler.arecipes.clear();handler.loadCraftingRecipes("item",new ItemStack(bucket));check(handler.arecipes.size()==1);
  handler.arecipes.clear();handler.loadUsageRecipes("item",new ItemStack(clay));check(handler.arecipes.size()==1);
  handler.arecipes.clear();handler.loadUsageRecipes("item");handler.loadCraftingRecipes("item",(Object)null);check(handler.arecipes.isEmpty());
  // Dynamic containers are queried on a detached copy, never filled or drained.
  final class Tank extends Item implements net.minecraftforge.fluids.IFluidContainerItem {
   boolean fail; public FluidStack getFluid(ItemStack stack){stack.energy=99;if(fail)throw new RuntimeException();return fluid("water");}
   public int getCapacity(ItemStack stack){return 1000;}public int fill(ItemStack stack,FluidStack f,boolean execute){throw new AssertionError();}
   public FluidStack drain(ItemStack stack,int amount,boolean execute){throw new AssertionError();}
  }
  Tank tank=new Tank();ItemStack held=new ItemStack(tank);handler.arecipes.clear();handler.loadUsageRecipes(held);
  check(handler.arecipes.size()==1 && held.energy==0);handler.arecipes.clear();handler.loadCraftingRecipes(held);check(handler.arecipes.isEmpty());
  MixerRecipe.addRecipe(fluid("water"),fluid("oil"),new Object[]{new ItemStack(tank)},200);
  handler.arecipes.clear();handler.loadCraftingRecipes(held);check(handler.arecipes.size()==1);
  handler.arecipes.clear();handler.loadUsageRecipes(held);check(handler.arecipes.size()==2);
  tank.fail=true;handler.arecipes.clear();handler.loadUsageRecipes(held);check(handler.arecipes.size()==1 && held.energy==0);
  handler.arecipes.clear();handler.loadCraftingRecipes(held);check(handler.arecipes.isEmpty());
  Item alternative=new Item();
  check(recipe.addExactIngredientAlternative(1,new ItemStack(clay,2),new ItemStack(alternative)));
  handler.arecipes.clear();handler.loadUsageRecipes(new ItemStack(alternative));check(handler.arecipes.size()==1);
  handler.cycleticks=0;check(handler.arecipes.get(0).getIngredients().get(1).item.stackSize==2);
  check(!recipe.addExactIngredientAlternative(1,new ItemStack(clay,2),new ItemStack(alternative)));
  // An empty ore ingredient is hidden, then appears after registration without rebuilding the recipe.
  MixerRecipe.addRecipe(fluid("special"),fluid("water"),new Object[]{"lateGravel"},100);
  handler.arecipes.clear();handler.loadCraftingRecipes("liquid",fluid("special"));check(handler.arecipes.isEmpty());
  OreDictionary.getOres("lateGravel").add(new ItemStack(clay));
  handler.arecipes.clear();handler.loadCraftingRecipes("liquid",fluid("special"));check(handler.arecipes.size()==1);

 }
}
