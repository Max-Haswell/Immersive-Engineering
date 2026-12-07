package net.minecraftforge.oredict;
import net.minecraft.item.ItemStack;
import java.util.*;
public final class OreDictionary {
 public static final int WILDCARD_VALUE=32767;
 private static final List<String> names=new ArrayList<String>();
 private static final Map<String,List<ItemStack>> values=new LinkedHashMap<String,List<ItemStack>>();
 public static void registerOre(String name,ItemStack stack){if(!values.containsKey(name)){names.add(name);values.put(name,new ArrayList<ItemStack>());}values.get(name).add(stack.copy());}
 public static List<ItemStack> getOres(String name,boolean create){List<ItemStack> result=values.get(name);return result==null?Collections.<ItemStack>emptyList():Collections.unmodifiableList(result);}
 public static int[] getOreIDs(ItemStack stack){List<Integer> ids=new ArrayList<Integer>();if(stack!=null && stack.getItem()!=null)for(int i=0;i<names.size();i++)for(ItemStack candidate:values.get(names.get(i)))if(candidate.getItem()==stack.getItem() && (candidate.getItemDamage()==WILDCARD_VALUE || candidate.getItemDamage()==stack.getItemDamage())){ids.add(i);break;}int[] ret=new int[ids.size()];for(int i=0;i<ret.length;i++)ret[i]=ids.get(i);return ret;}
 public static String getOreName(int id){return names.get(id);}
}
