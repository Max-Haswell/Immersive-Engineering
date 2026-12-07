package blusunrize.immersiveengineering.api;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
public class ApiUtils {
 public static boolean stackMatchesObject(ItemStack stack,Object ingredient){
  if(ingredient instanceof ItemStack){ItemStack other=(ItemStack)ingredient;return stack.getItem()==other.getItem() && stack.getItemDamage()==other.getItemDamage();}
  if(ingredient instanceof ArrayList)for(Object o:(ArrayList<?>)ingredient)if(stackMatchesObject(stack,o))return true;
  return false;
 }
}
