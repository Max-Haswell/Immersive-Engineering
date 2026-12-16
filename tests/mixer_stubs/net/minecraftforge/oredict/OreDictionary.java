package net.minecraftforge.oredict;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.item.ItemStack;
public class OreDictionary {
    public static final int WILDCARD_VALUE=32767;
    public static boolean itemMatches(ItemStack a,ItemStack b,boolean strict){return a!=null && b!=null && a.getItem()==b.getItem() && (a.getItemDamage()==WILDCARD_VALUE || a.getItemDamage()==b.getItemDamage());}
    private static final Map<String, ArrayList<ItemStack>> ORES = new HashMap<String, ArrayList<ItemStack>>();
    public static String[] getOreNames(){return ORES.keySet().toArray(new String[ORES.size()]);}
    public static ArrayList<ItemStack> getOres(String name) {
        if (!ORES.containsKey(name)) ORES.put(name, new ArrayList<ItemStack>());
        return ORES.get(name);
    }
}
