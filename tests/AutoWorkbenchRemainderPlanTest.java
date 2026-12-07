import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchRemainderPlan;
import blusunrize.immersiveengineering.common.blocks.metal.MixerRemainderPlan;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class AutoWorkbenchRemainderPlanTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static ItemStack stack(Item item,int size,String tag){
  ItemStack s=new ItemStack(item,size); if(tag!=null){s.stackTagCompound=new NBTTagCompound();s.stackTagCompound.setString("type",tag);} return s;
 }
 static ItemStack[][] empty(int[] used){ItemStack[][] r=new ItemStack[used.length][];for(int i=0;i<used.length;i++)r[i]=new ItemStack[used[i]];return r;}
 public static void main(String[] args){
  Item ingredient=new Item(), container=new Item(), other=new Item();
  ItemStack[] slots=new ItemStack[16];int[] used=new int[16];
  slots[0]=stack(ingredient,2,null);used[0]=2;
  slots[14]=stack(container,63,"a");slots[15]=stack(container,1,"b");
  ItemStack[][] leftovers=empty(used);leftovers[0][0]=stack(container,1,"a");leftovers[0][1]=stack(container,1,"b");
  ItemStack[] result=AutoWorkbenchRemainderPlan.plan(slots,used,leftovers);
  check(result!=null && result[0]==null && result[14].stackSize==64 && result[15].stackSize==2);
  check(slots[0].stackSize==2 && slots[14].stackSize==63 && slots[15].stackSize==1);
  result[14].stackTagCompound.setString("type","changed");
  check(slots[14].stackTagCompound.getString("type").equals("a"));
  check(MixerRemainderPlan.plan(slots,used,leftovers)==null); // mixer remains limited to eight slots
  slots[0]=stack(ingredient,2,null);used[0]=1; leftovers=empty(used);leftovers[0][0]=stack(container,1,"c");
  for(int i=1;i<16;i++)slots[i]=stack(other,64,null);
  check(AutoWorkbenchRemainderPlan.plan(slots,used,leftovers)==null && slots[0].stackSize==2);
  used[0]=2;leftovers=empty(used);leftovers[0][0]=stack(container,1,"c");leftovers[0][1]=stack(container,1,"c");
  result=AutoWorkbenchRemainderPlan.plan(slots,used,leftovers);
  check(result!=null && result[0].getItem()==container && result[0].stackSize==2);
  leftovers[0][1]=stack(container,2,"c");check(AutoWorkbenchRemainderPlan.plan(slots,used,leftovers)==null);
  check(AutoWorkbenchRemainderPlan.plan(new ItemStack[17],new int[17],new ItemStack[17][])==null);
  check(AutoWorkbenchRemainderPlan.plan(null,used,leftovers)==null);
 }
}
