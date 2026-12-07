package net.minecraftforge.oredict;
import java.util.IdentityHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class OreDictionary {
 public static final IdentityHashMap<Item,Integer> ids=new IdentityHashMap<Item,Integer>();
 public static int[] getOreIDs(ItemStack stack){Integer id=ids.get(stack.getItem());return id==null ? new int[0] : new int[]{id};}
 public static String getOreName(int id){return id==1 ? "sand" : "gravel";}
}
