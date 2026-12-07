package cpw.mods.fml.common.registry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
public final class GameRegistry {
 public static final Map<String,Object> items=new HashMap<String,Object>();
 public static final Map<String,Block> blocks=new HashMap<String,Block>();
 public static ItemStack findItemStack(String mod,String name,int count) { Object item=items.get(mod+":"+name); return item==null ? null : new ItemStack(item,count,0,null); }
 public static Block findBlock(String mod,String name) { return blocks.get(mod+":"+name); }
}
