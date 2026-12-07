import blusunrize.immersiveengineering.common.blocks.metal.MixerRemainderResolver;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class MixerRemainderResolverTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  final Item empty=new Item();
  final int[] calls={0};
  Item filled=new Item(){
   public boolean hasContainerItem(ItemStack stack){check(stack.stackSize==1);stack.stackSize=30;return true;}
   public ItemStack getContainerItem(ItemStack stack){check(stack.stackSize==1);calls[0]++;stack.energy=22;ItemStack result=new ItemStack(empty);result.energy=calls[0];return result;}
  };
  ItemStack live=new ItemStack(filled,2);live.energy=9;
  ItemStack[][] got=MixerRemainderResolver.resolve(new ItemStack[]{live,null},new int[]{2,0});
  check(got!=null && got[0].length==2 && got[0][0].energy==1 && got[0][1].energy==2 && got[1].length==0);
  check(live.stackSize==2 && live.energy==9);
  Item plain=new Item();
  check(MixerRemainderResolver.resolve(new ItemStack[]{new ItemStack(plain)},new int[]{1})[0][0]==null);
  Item missing=new Item(){public boolean hasContainerItem(ItemStack s){return true;}};
  check(MixerRemainderResolver.resolve(new ItemStack[]{new ItemStack(missing)},new int[]{1})==null);
  Item invalid=new Item(){public boolean hasContainerItem(ItemStack s){return true;} public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty,2);}};
  check(MixerRemainderResolver.resolve(new ItemStack[]{new ItemStack(invalid)},new int[]{1})==null);
  Item throwing=new Item(){public boolean hasContainerItem(ItemStack s){throw new IllegalStateException();}};
  check(MixerRemainderResolver.resolve(new ItemStack[]{new ItemStack(throwing)},new int[]{1})==null);
  Item throwingGet=new Item(){public boolean hasContainerItem(ItemStack s){return true;} public ItemStack getContainerItem(ItemStack s){throw new IllegalArgumentException();}};
  check(MixerRemainderResolver.resolve(new ItemStack[]{new ItemStack(throwingGet)},new int[]{1})==null);
  final Item tool=new Item(){public int getMaxDamage(){return 10;}};
  Item toolInput=new Item(){public boolean hasContainerItem(ItemStack s){return true;} public ItemStack getContainerItem(ItemStack s){ItemStack r=new ItemStack(tool);r.damage=11;return r;}};
  got=MixerRemainderResolver.resolve(new ItemStack[]{new ItemStack(toolInput)},new int[]{1});
  check(got!=null && got[0][0]==null);
  check(MixerRemainderResolver.resolve(new ItemStack[]{live},new int[]{3})==null);
  check(MixerRemainderResolver.resolve(new ItemStack[]{live},new int[]{-1})==null);
  check(MixerRemainderResolver.resolve(new ItemStack[]{null},new int[]{1})==null);
  check(MixerRemainderResolver.resolve(new ItemStack[9],new int[9])==null);
 }
}
