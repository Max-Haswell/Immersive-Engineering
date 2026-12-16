package blusunrize.immersiveengineering.api;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
public final class ApiUtils {
 public static boolean stackMatchesObject(ItemStack stack,Object ingredient) {
  if(ingredient instanceof ItemStack) {
   ItemStack expected=(ItemStack)ingredient;
   return expected.item==stack.item && (expected.meta==32767 || expected.meta==stack.meta);
  }
  if(ingredient instanceof ArrayList)for(Object option:(ArrayList<?>)ingredient)if(stackMatchesObject(stack,option))return true;
  return false;
 }
}
