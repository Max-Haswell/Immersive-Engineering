package blusunrize.immersiveengineering.api.crafting;
import java.util.*;import net.minecraft.item.ItemStack;import blusunrize.immersiveengineering.api.ComparableItemStack;
public class MetalPressRecipe {
 public ItemStack output;public Object input;public ComparableItemStack mold;public int energy,inputSize;
 public MetalPressRecipe(){}
 public MetalPressRecipe(ItemStack o,Object in,ItemStack m,int e){output=o;input=in;mold=new ComparableItemStack(m);energy=e;inputSize=1;}
 public MetalPressRecipe setInputSize(int i){inputSize=i;if(input instanceof ItemStack)((ItemStack)input).stackSize=i;return this;}
 public static class Multi {Map<ComparableItemStack,List<MetalPressRecipe>> map=new LinkedHashMap<ComparableItemStack,List<MetalPressRecipe>>();
  public void put(ComparableItemStack k,MetalPressRecipe r){if(!map.containsKey(k))map.put(k,new ArrayList<MetalPressRecipe>());map.get(k).add(r);}
  public List<MetalPressRecipe> get(ComparableItemStack k){return map.get(k);}
  public Set<ComparableItemStack> keySet(){return map.keySet();}
  public Collection<MetalPressRecipe> values(){List<MetalPressRecipe> a=new ArrayList<MetalPressRecipe>();for(List<MetalPressRecipe> x:map.values())a.addAll(x);return a;}
 }
 public static Multi recipeList=new Multi();
}
