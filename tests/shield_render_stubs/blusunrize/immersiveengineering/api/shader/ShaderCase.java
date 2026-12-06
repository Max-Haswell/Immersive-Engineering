package blusunrize.immersiveengineering.api.shader;
import net.minecraft.item.ItemStack;import net.minecraft.util.IIcon;
public class ShaderCase {public int getPasses(ItemStack a,ItemStack b,String name){return 1;}public IIcon getReplacementIcon(ItemStack a,ItemStack b,String n,int p){return new IIcon(){};}
 public int[] getRGBAColourModifier(ItemStack a,ItemStack b,String n,int p){return new int[]{255,255,255,255};}
 public void modifyRender(ItemStack a,ItemStack b,String n,int p,boolean pre,boolean inventory){}
}
