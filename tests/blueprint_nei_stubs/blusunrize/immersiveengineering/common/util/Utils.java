package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
public class Utils { public static boolean stackMatchesObject(ItemStack stack,Object o){if(o instanceof java.util.List){for(Object x:(java.util.List<?>)o)if(stackMatchesObject(stack,x))return true;return false;} if(!(o instanceof ItemStack))return false;ItemStack i=(ItemStack)o;return stack.getItem()==i.getItem() && (i.getItemDamage()==32767 || stack.getItemDamage()==i.getItemDamage());} }
