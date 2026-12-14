import blusunrize.immersiveengineering.common.items.WirecutterCrafting;
import net.minecraft.item.ItemStack;
public class WirecutterCraftingTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  ItemStack s=new ItemStack();ItemStack r=WirecutterCrafting.remainder(s,250);
  check(r!=s && r.used==1 && s.used==0 && r.item==s.item && r.other.equals("preserved"));
  s.used=248;check(WirecutterCrafting.remainder(s,250).used==249);
  s.used=249;check(WirecutterCrafting.remainder(s,250)==null);
  s.used=-1;check(WirecutterCrafting.remainder(s,250)==null);
  s.used=Integer.MAX_VALUE;check(WirecutterCrafting.remainder(s,Integer.MAX_VALUE)==null);
  s.used=0;check(WirecutterCrafting.remainder(s,0)==null);
  s.stackSize=2;check(WirecutterCrafting.remainder(s,250)==null);
  s.stackSize=1;s.damage=0;check(WirecutterCrafting.remainder(s,250)==null);
  check(WirecutterCrafting.remainder(null,250)==null);
 }
}
