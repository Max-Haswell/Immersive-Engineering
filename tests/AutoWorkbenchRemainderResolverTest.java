import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchRemainderResolver;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchRemainderPlan;
import blusunrize.immersiveengineering.common.blocks.metal.MixerRemainderResolver;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class AutoWorkbenchRemainderResolverTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  final Item empty=new Item();final int[] calls={0};
  Item filled=new Item(){
   public boolean hasContainerItem(ItemStack s){check(s.stackSize==1);s.stackTagCompound.setString("variant","probe");return true;}
   public ItemStack getContainerItem(ItemStack s){check(s.stackSize==1 && s.stackTagCompound.getString("variant").equals("original"));calls[0]++;return new ItemStack(empty);}
  };
  ItemStack[] inventory=new ItemStack[16];int[] consumed=new int[16];
  inventory[15]=new ItemStack(filled,2);inventory[15].stackTagCompound=new NBTTagCompound();inventory[15].stackTagCompound.setString("variant","original");consumed[15]=2;
  ItemStack[][] resolved=AutoWorkbenchRemainderResolver.resolve(inventory,consumed);
  check(resolved!=null && resolved[15].length==2 && calls[0]==2 && resolved[15][0].getItem()==empty);
  check(inventory[15].stackSize==2 && inventory[15].stackTagCompound.getString("variant").equals("original"));
  ItemStack[] planned=AutoWorkbenchRemainderPlan.plan(inventory,consumed,resolved);
  check(planned!=null && planned[0].getItem()==empty && planned[0].stackSize==2 && inventory[15].stackSize==2);
  check(MixerRemainderResolver.resolve(inventory,consumed)==null);
  check(AutoWorkbenchRemainderResolver.resolve(new ItemStack[17],new int[17])==null);
  check(AutoWorkbenchRemainderResolver.resolve(inventory,new int[15])==null);
  consumed[15]=3;check(AutoWorkbenchRemainderResolver.resolve(inventory,consumed)==null);consumed[15]=1;
  Item bad=new Item(){public boolean hasContainerItem(ItemStack s){return true;}};
  inventory[15]=new ItemStack(bad);check(AutoWorkbenchRemainderResolver.resolve(inventory,consumed)==null);
  Item throwing=new Item(){public boolean hasContainerItem(ItemStack s){throw new IllegalStateException();}};
  inventory[15]=new ItemStack(throwing);check(AutoWorkbenchRemainderResolver.resolve(inventory,consumed)==null);
  Item brokenTool=new Item(){public int getMaxDamage(){return 10;}};
  Item toolSource=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){ItemStack r=new ItemStack(brokenTool);r.damage=11;return r;}};
  inventory[15]=new ItemStack(toolSource);resolved=AutoWorkbenchRemainderResolver.resolve(inventory,consumed);
  check(resolved!=null && resolved[15][0]==null);
 }
}
