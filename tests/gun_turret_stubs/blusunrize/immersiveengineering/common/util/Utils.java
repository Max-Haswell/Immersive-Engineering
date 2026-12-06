package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
public class Utils {
 public static ItemStack[] readInventory(NBTTagList n,int size){ItemStack[] result=new ItemStack[size];for(int i=0;i<size;i++)result[i]=n.items[i]==null?null:n.items[i].copy();return result;}
 public static NBTTagList writeInventory(ItemStack[] items){NBTTagList n=new NBTTagList();for(int i=0;i<items.length;i++)n.items[i]=items[i]==null?null:items[i].copy();return n;}
}
