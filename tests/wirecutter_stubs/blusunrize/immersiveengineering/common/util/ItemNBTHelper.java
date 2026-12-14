package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
public class ItemNBTHelper {
 public static int getInt(ItemStack s,String k){return s.used;}
 public static void setInt(ItemStack s,String k,int v){s.used=v;}
}
