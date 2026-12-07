package cpw.mods.fml.common.registry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
public final class GameRegistry {
 public static final Map<String,Item> items=new HashMap<String,Item>();
 public static final Map<String,Block> blocks=new HashMap<String,Block>();
 public static ItemStack findItemStack(String mod,String name,int count){Item item=items.get(mod+":"+name);return item==null?null:new ItemStack(item,count);}
 public static Block findBlock(String mod,String name){return blocks.get(mod+":"+name);}
}
