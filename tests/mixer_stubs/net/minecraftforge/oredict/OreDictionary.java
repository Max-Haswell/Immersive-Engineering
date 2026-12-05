package net.minecraftforge.oredict;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.item.ItemStack;
public class OreDictionary {
    private static final Map<String, ArrayList<ItemStack>> ORES = new HashMap<String, ArrayList<ItemStack>>();
    public static ArrayList<ItemStack> getOres(String name) {
        if (!ORES.containsKey(name)) ORES.put(name, new ArrayList<ItemStack>());
        return ORES.get(name);
    }
}
