package cpw.mods.fml.common.registry;
import java.util.*;import net.minecraft.block.Block;import net.minecraft.item.ItemStack;
public class GameRegistry {
 public static ItemStack sponge;public static net.minecraft.item.Item powder; public static net.minecraft.item.Item findItem(String mod,String name){return powder;}public static final Map<String,Block> blocks=new HashMap<String,Block>();
 public static ItemStack findItemStack(String mod,String name,int count){return sponge==null?null:sponge.copy();}
 public static Block findBlock(String mod,String name){return blocks.get(mod+":"+name);}
}
