package cpw.mods.fml.common.registry;
import net.minecraft.item.ItemStack;
public class GameRegistry {public static ItemStack sponge;public static ItemStack findItemStack(String mod,String name,int count){return sponge==null?null:sponge.copy();}}
