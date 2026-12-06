package codechicken.nei;
import net.minecraft.item.ItemStack;
public class PositionedStack { public ItemStack item;public int x,y;public PositionedStack(Object item,int x,int y){this.item=item instanceof java.util.List? (ItemStack)((java.util.List<?>)item).get(0) : (ItemStack)item;this.x=x;this.y=y;} }
