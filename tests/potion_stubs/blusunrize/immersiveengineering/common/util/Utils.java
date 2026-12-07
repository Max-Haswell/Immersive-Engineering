package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
public class Utils {
 public static boolean stackMatchesObject(ItemStack stack,Object o){return stackMatchesObject(stack,o,false);}
 public static boolean stackMatchesObject(ItemStack stack,Object o,boolean tags){
  if(!(o instanceof ItemStack) || stack==null)return false;
  ItemStack target=(ItemStack)o;
  return stack.isItemEqual(target) && (!tags || ItemStack.areItemStackTagsEqual(stack,target));
 }
}
