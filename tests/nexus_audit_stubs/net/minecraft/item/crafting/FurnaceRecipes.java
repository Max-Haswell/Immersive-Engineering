package net.minecraft.item.crafting;
import java.util.*;import net.minecraft.item.ItemStack;
public class FurnaceRecipes {
 private static final FurnaceRecipes INSTANCE=new FurnaceRecipes();
 public final Map<ItemStack,ItemStack> list=new LinkedHashMap<ItemStack,ItemStack>();
 public final Map<ItemStack,Float> experience=new LinkedHashMap<ItemStack,Float>();
 public static FurnaceRecipes smelting(){return INSTANCE;}
 public Map<ItemStack,ItemStack> getSmeltingList(){return list;}
 private boolean same(ItemStack a,ItemStack b){return a!=null && b!=null && a.item==b.item && (a.meta==b.meta || b.meta==32767);}
 public ItemStack getSmeltingResult(ItemStack in){for(Map.Entry<ItemStack,ItemStack> e:list.entrySet())if(same(in,e.getKey()))return e.getValue();return null;}
 public float func_151398_b(ItemStack out){if(out.item.xp!=-1)return out.item.xp;for(Map.Entry<ItemStack,Float> e:experience.entrySet())if(same(out,e.getKey()))return e.getValue();return 0;}
 public void func_151394_a(ItemStack in,ItemStack out,float xp){list.put(in,out);experience.put(out,xp);}
 public void clear(){list.clear();experience.clear();}
}
