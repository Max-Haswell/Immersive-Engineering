package blusunrize.immersiveengineering.api;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
public class ApiUtils {
 public static Object convertToValidRecipeInput(Object input){if(input instanceof String){ArrayList<ItemStack> ores=OreDictionary.getOres((String)input);return ores.isEmpty()?null:ores;}return input;}
 public static boolean stackMatchesObject(ItemStack stack,Object input){if(stack==null)return false;if(input instanceof ItemStack)return OreDictionary.itemMatches((ItemStack)input,stack,false);if(input instanceof ArrayList)for(Object v:(ArrayList<?>)input)if(stackMatchesObject(stack,v))return true;return false;}
}
