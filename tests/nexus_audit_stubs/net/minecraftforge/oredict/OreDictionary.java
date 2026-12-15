package net.minecraftforge.oredict;import java.util.*;import net.minecraft.item.ItemStack;public class OreDictionary {
 private static final Map<String,List<ItemStack>> ores=new HashMap<String,List<ItemStack>>();
 public static List<ItemStack> getOres(String name){List<ItemStack> l=ores.get(name);return l==null?Collections.<ItemStack>emptyList():l;}
 public static String[] getOreNames(){return ores.keySet().toArray(new String[ores.size()]);}
 public static void registerOre(String name,ItemStack stack){List<ItemStack> l=ores.get(name);if(l==null){l=new ArrayList<ItemStack>();ores.put(name,l);}l.add(stack);}
}
