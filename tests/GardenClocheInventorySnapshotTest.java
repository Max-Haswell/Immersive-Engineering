import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheInventorySnapshot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class GardenClocheInventorySnapshotTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  Item item=new Item();ItemStack[] slots=new ItemStack[7];slots[0]=new ItemStack(item,1);slots[6]=new ItemStack(item,3);
  GardenClocheInventorySnapshot snap=GardenClocheInventorySnapshot.capture(slots);
  check(snap!=null && snap.unchanged(slots));check(!snap.unchanged(slots.clone()));
  slots[6].stackSize=4;check(!snap.unchanged(slots));slots[6].stackSize=3;check(snap.unchanged(slots));
  slots[2]=new ItemStack(item);check(!snap.unchanged(slots));slots[2]=null;
  slots[0].energy=1;check(!snap.unchanged(slots));slots[0].energy=0;
  check(snap.unchanged(slots) && GardenClocheInventorySnapshot.capture(new ItemStack[6])==null);
  slots[1]=new ItemStack(item){public ItemStack copy(){throw new RuntimeException();}};
  check(GardenClocheInventorySnapshot.capture(slots)==null);
 }
}
