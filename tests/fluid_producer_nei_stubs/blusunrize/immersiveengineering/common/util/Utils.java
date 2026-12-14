package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
public class Utils {public static boolean stackMatchesObject(ItemStack a,Object b){return b instanceof ItemStack && ((ItemStack)b).getItem()==a.getItem() && ((ItemStack)b).getItemDamage()==a.getItemDamage();}}
