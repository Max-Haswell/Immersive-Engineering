import blusunrize.immersiveengineering.common.blocks.metal.MetalPressInventorySafety;
import net.minecraft.item.Item;import net.minecraft.item.ItemStack;
public class MetalPressInventorySafetyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]args){
  Item item=new Item(),other=new Item();ItemStack a=new ItemStack(item,3,0),b=new ItemStack(item,2,0);
  check(MetalPressInventorySafety.canMerge(null,b) && MetalPressInventorySafety.canMerge(a,b));
  check(!MetalPressInventorySafety.canMerge(a,new ItemStack(other,1,0)) && !MetalPressInventorySafety.canMerge(a,new ItemStack(item,1,1)));
  b.tag=1;check(!MetalPressInventorySafety.canMerge(a,b));b.tag=0;b.stackSize=0;check(!MetalPressInventorySafety.canMerge(a,b));
  check(!MetalPressInventorySafety.canMerge(a,null) && !MetalPressInventorySafety.canMerge(null,new ItemStack(null,1,0)));
  ItemStack[] inventory={a,null,null};check(MetalPressInventorySafety.stopped(0,inventory)==0 && MetalPressInventorySafety.stopped(1,inventory)==-1 && MetalPressInventorySafety.stopped(3,inventory)==-1 && MetalPressInventorySafety.stopped(-2,inventory)==-1);
  int[] target={10,11,12};MetalPressInventorySafety.loadProgress(target,new int[]{7},inventory,false);check(target[0]==7 && target[1]==-1 && target[2]==-1);
  target=new int[]{1,-1,3};MetalPressInventorySafety.loadProgress(target,new int[]{2,4,-1,999},inventory,true);check(target[0]==1 && target[1]==4 && target[2]==-1);
  MetalPressInventorySafety.loadProgress(target,new int[]{9,10,11,12},inventory,false);check(target[0]==9 && target[1]==10 && target[2]==11);
 }
}
