package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;import net.minecraft.nbt.NBTTagCompound;import net.minecraft.nbt.NBTBase;
public class ItemNBTHelper {
 private static class Stored extends NBTBase {ItemStack stack;Stored(ItemStack s){stack=s.copy();}}
 public static boolean hasKey(ItemStack s,String key){return s.hasTagCompound() && s.getTagCompound().hasKey(key);}
 public static void setItemStack(ItemStack s,String key,ItemStack value){if(!s.hasTagCompound())s.setTagCompound(new NBTTagCompound());s.getTagCompound().setTag(key,new Stored(value));}
 public static ItemStack getItemStack(ItemStack s,String key){if(!hasKey(s,key))return null;NBTBase b=s.getTagCompound().getTag(key);return b instanceof Stored?((Stored)b).stack.copy():null;}
}
