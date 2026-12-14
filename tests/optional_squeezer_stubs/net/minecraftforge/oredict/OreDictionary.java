package net.minecraftforge.oredict;
import java.util.*;import net.minecraft.item.ItemStack;
public class OreDictionary {public static Map<String,List<ItemStack>> ores=new HashMap<String,List<ItemStack>>();public static boolean itemMatches(ItemStack a,ItemStack b,boolean strict){return a!=null && b!=null && a.item==b.item && a.damage==b.damage;}public static boolean doesOreNameExist(String n){return ores.containsKey(n);}public static List<ItemStack> getOres(String n){List<ItemStack> v=ores.get(n);return v==null?Collections.<ItemStack>emptyList():v;}}
