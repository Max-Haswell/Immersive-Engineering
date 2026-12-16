package blusunrize.immersiveengineering.api.crafting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
public class MixerRecipe {
 public static final List<MixerRecipe> recipes=new ArrayList<MixerRecipe>();
 private Object[] ingredients;
 public MixerRecipe(Object... ingredients){this.ingredients=ingredients;}
 public static List<MixerRecipe> getRecipes(){return new ArrayList<MixerRecipe>(recipes);}
 public Object[] getIngredients(){return ingredients.clone();}
 public boolean addExactIngredientAlternative(int index,ItemStack source,ItemStack target){
  if(!(ingredients[index] instanceof ItemStack))return false;
  ArrayList<ItemStack> options=new ArrayList<ItemStack>();options.add(source.copy());target=target.copy();target.stackSize=source.stackSize;options.add(target);ingredients[index]=options;return true;
 }
}
