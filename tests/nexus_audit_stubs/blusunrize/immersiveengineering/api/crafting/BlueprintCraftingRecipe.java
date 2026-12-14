package blusunrize.immersiveengineering.api.crafting;
import java.util.*;import net.minecraft.item.ItemStack;
public class BlueprintCraftingRecipe {
 public ItemStack output;public Object[] inputs;public BlueprintCraftingRecipe(){}public BlueprintCraftingRecipe(ItemStack o,Object[] in){output=o;inputs=in;}
 public static class Multi {Map<String,List<BlueprintCraftingRecipe>> map=new LinkedHashMap<String,List<BlueprintCraftingRecipe>>();
  public void put(String k,BlueprintCraftingRecipe r){if(!map.containsKey(k))map.put(k,new ArrayList<BlueprintCraftingRecipe>());map.get(k).add(r);}
  public List<BlueprintCraftingRecipe> get(String k){return map.get(k);}public Set<String> keySet(){return map.keySet();}
  public Collection<BlueprintCraftingRecipe> values(){List<BlueprintCraftingRecipe> out=new ArrayList<BlueprintCraftingRecipe>();for(List<BlueprintCraftingRecipe> l:map.values())out.addAll(l);return out;}}
 public static Multi recipeList=new Multi();
}
