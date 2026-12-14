package blusunrize.immersiveengineering.api;
import java.util.*;import net.minecraft.item.ItemStack;import net.minecraftforge.oredict.OreDictionary;
public class ApiUtils {
 public static Object convertToValidRecipeInput(Object in){return in instanceof String?OreDictionary.getOres((String)in):in;}
 public static boolean stackMatchesObject(ItemStack stack,Object input){if(stack==null)return false;if(input instanceof ItemStack)return OreDictionary.itemMatches((ItemStack)input,stack,false);if(input instanceof List)for(Object v:(List)input)if(stackMatchesObject(stack,v))return true;return false;}
 public static ComparableItemStack createComparableItemStack(ItemStack s){return new ComparableItemStack(s);}
 public static Map<String,Integer> sortMap(Map<String,Integer> m,boolean inverse){return m;}
}
