import blusunrize.immersiveengineering.common.blocks.metal.MixerRemainderPlan;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class MixerRemainderPlanTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static ItemStack s(Item item,int amount,int tag){ItemStack s=new ItemStack(item,amount);s.energy=tag;return s;}
 static ItemStack[][] rem(ItemStack[]... rows){return rows;}
 public static void main(String[] args){
  Item filled=new Item(), empty=new Item(), other=new Item();
  ItemStack[] original={s(filled,2,0),s(empty,63,5),null};
  ItemStack[] result=MixerRemainderPlan.plan(original,new int[]{2,0,0},rem(new ItemStack[]{s(empty,1,5),s(empty,1,5)},new ItemStack[0],new ItemStack[0]));
  check(result!=null && result[0].getItem()==empty && result[0].stackSize==1 && result[1].stackSize==64);
  check(original[0].stackSize==2 && original[1].stackSize==63 && original[2]==null);
  result[1].stackSize=1;check(original[1].stackSize==63);
  ItemStack[] full={s(filled,2,0),s(other,64,0)};
  check(MixerRemainderPlan.plan(full,new int[]{1,0},rem(new ItemStack[]{s(empty,1,0)},new ItemStack[0]))==null);
  check(full[0].stackSize==2 && full[1].stackSize==64);
  result=MixerRemainderPlan.plan(full,new int[]{2,0},rem(new ItemStack[]{s(empty,1,0),s(empty,1,0)},new ItemStack[0]));
  check(result!=null && result[0].getItem()==empty && result[0].stackSize==2);
  ItemStack[] tags={s(filled,1,0),s(empty,1,7),null};
  result=MixerRemainderPlan.plan(tags,new int[]{1,0,0},rem(new ItemStack[]{s(empty,1,8)},new ItemStack[0],new ItemStack[0]));
  check(result!=null && result[0].energy==8 && result[1].energy==7);
  result=MixerRemainderPlan.plan(tags,new int[]{1,0,0},rem(new ItemStack[]{null},new ItemStack[0],new ItemStack[0]));
  check(result!=null && result[0]==null && result[1].stackSize==1);
  check(MixerRemainderPlan.plan(tags,new int[]{2,0,0},rem(new ItemStack[]{null,null},new ItemStack[0],new ItemStack[0]))==null);
  check(MixerRemainderPlan.plan(tags,new int[]{-1,0,0},rem(new ItemStack[0],new ItemStack[0],new ItemStack[0]))==null);
  check(MixerRemainderPlan.plan(tags,new int[]{1,0,0},rem(new ItemStack[]{s(empty,2,0)},new ItemStack[0],new ItemStack[0]))==null);
  check(MixerRemainderPlan.plan(tags,new int[]{1,0,0},rem(new ItemStack[0],new ItemStack[0],new ItemStack[0]))==null);
  check(MixerRemainderPlan.plan(new ItemStack[9],new int[9],new ItemStack[9][])==null);
  Item dynamic=new Item(){public int getItemStackLimit(ItemStack stack){return stack.stackSize==1 ? 1 : 64;}};
  ItemStack[] dynamicSlots={s(filled,2,0),s(dynamic,2,0)};
  check(MixerRemainderPlan.plan(dynamicSlots,new int[]{1,0},rem(new ItemStack[]{s(dynamic,1,0)},new ItemStack[0]))==null);
  result=MixerRemainderPlan.plan(new ItemStack[]{s(filled,2,0),s(dynamic,2,0),null},new int[]{1,0,0},rem(new ItemStack[]{s(dynamic,1,0)},new ItemStack[0],new ItemStack[0]));
  check(result!=null && result[1].stackSize==2 && result[2].stackSize==1);
  Item limited=new Item(){public int unused(){return 0;}};
  ItemStack damaged=s(limited,1,10), more=s(limited,1,11);
  result=MixerRemainderPlan.plan(new ItemStack[]{s(filled,1,0),damaged,null},new int[]{1,0,0},rem(new ItemStack[]{more},new ItemStack[0],new ItemStack[0]));
  check(result!=null && result[0].energy==11 && result[1].energy==10);
 }
}
