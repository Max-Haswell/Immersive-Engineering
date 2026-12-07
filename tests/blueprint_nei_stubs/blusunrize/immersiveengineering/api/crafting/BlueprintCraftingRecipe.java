package blusunrize.immersiveengineering.api.crafting;
import java.util.*;
import net.minecraft.item.ItemStack;
public class BlueprintCraftingRecipe {
 public static ArrayList<String> blueprintCategories=new ArrayList<String>();
 public static Registry recipeList=new Registry();
 public static class Registry { public Map<String,List<BlueprintCraftingRecipe>> values=new HashMap<String,List<BlueprintCraftingRecipe>>(); public List<BlueprintCraftingRecipe> get(String key){if(!values.containsKey(key))values.put(key,new ArrayList<BlueprintCraftingRecipe>());return values.get(key);} }
 public ItemStack output; public Object[] inputs;
 public BlueprintCraftingRecipe(ItemStack out,Object...in){output=out;inputs=in;}
 public ArrayList<Object> getFormattedInputs(){ArrayList<Object> out=new ArrayList<Object>(); for(Object item:inputs)if(item!=null)out.add(item);return out;}
}
