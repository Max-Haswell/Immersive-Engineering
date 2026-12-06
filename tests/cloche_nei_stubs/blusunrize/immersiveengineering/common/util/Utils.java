package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
public class Utils { public static boolean stackMatchesObject(ItemStack a,Object b){ItemStack x=(ItemStack)b;return x.getItem()==a.getItem() && (x.getItemDamage()==32767 || x.getItemDamage()==a.getItemDamage());} }
