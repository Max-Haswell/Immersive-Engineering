package cpw.mods.fml.common.registry;import net.minecraft.block.Block;import net.minecraft.item.Item;public class GameRegistry {
 public static int calls;public static Block copper,lead;public static Item ingot;
 public static Block findBlock(String mod,String name){calls++;if(!mod.equals("haswellnexus"))throw new AssertionError();return name.equals("ore_copper")?copper:name.equals("ore_lead")?lead:null;}
 public static Item findItem(String mod,String name){calls++;return mod.equals("haswellnexus")&&name.equals("ingot")?ingot:null;}
}
