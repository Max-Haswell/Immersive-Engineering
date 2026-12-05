package blusunrize.immersiveengineering.common.util;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.item.ItemStack;
public class Utils {
 private static final Map<Integer,ItemStack[]> records=new HashMap<Integer,ItemStack[]>(); private static int id;
 public static NBTTagList writeInventory(ItemStack[] stacks){ ItemStack[] c=new ItemStack[stacks.length]; for(int i=0;i<c.length;i++) if(stacks[i]!=null)c[i]=stacks[i].copy(); records.put(++id,c); NBTTagCompound n=new NBTTagCompound();n.setInteger("id",id);NBTTagList l=new NBTTagList();l.appendTag(n);return l; }
 public static ItemStack[] readInventory(NBTTagList n,int size){ItemStack[] r=new ItemStack[size]; if(n.tagCount()>0){ItemStack[] c=records.get(n.getCompoundTagAt(0).getInteger("id"));if(c!=null)for(int i=0;i<Math.min(size,c.length);i++)if(c[i]!=null)r[i]=c[i].copy();}return r;}
}
