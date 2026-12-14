import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusStackMapping;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusAuditCounts;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class NexusStackMappingTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void fails(Item a,Item b,Item c,Item d,Item e){try{new NexusStackMapping(a,b,c,d,e);throw new AssertionError();}catch(IllegalArgumentException expected){}}
 public static void main(String[] args){
  Item oldOre=new Item(),oldIngot=new Item(),cu=new Item(),pb=new Item(),ingot=new Item();
  fails(null,oldIngot,cu,pb,ingot);fails(oldOre,oldIngot,cu,cu,ingot);fails(oldOre,oldIngot,oldOre,pb,ingot);fails(oldOre,oldOre,cu,pb,ingot);
  NexusStackMapping m=new NexusStackMapping(oldOre,oldIngot,cu,pb,ingot);
  ItemStack[] sources={new ItemStack(oldOre,3,0),new ItemStack(oldOre,4,2),new ItemStack(oldIngot,9,0),new ItemStack(oldIngot,5,2)};
  Item[] expected={cu,pb,ingot,ingot};int[] metas={0,0,0,2};
  for(int i=0;i<sources.length;i++){ItemStack r=m.replacement(sources[i]);check(r!=null && r!=sources[i] && r.item==expected[i] && r.meta==metas[i] && r.stackSize==sources[i].stackSize);}
  NexusStackMapping limited=m.restrict(true,false);check(limited.isSource(sources[0]) && !limited.isSource(sources[1]) && limited.replacement(sources[3])==null);
  check(!limited.restrict(false,true).isSource(sources[0]));
  for(int meta:new int[]{1,3,4,32767}){check(!m.isSource(new ItemStack(oldOre,1,meta)));check(!m.isSource(new ItemStack(oldIngot,1,meta)));}
  check(m.replacement(null)==null && m.replacement(new ItemStack(new Item(),1,0))==null);
  ItemStack tagged=new ItemStack(oldIngot,1,0);tagged.tagged=true;check(m.isSource(tagged) && m.replacement(tagged)==null);
  check(m.replacement(new ItemStack(oldOre,0,0))==null && m.replacement(new ItemStack(oldIngot,-1,2))==null);
  NexusAuditCounts audit=new NexusAuditCounts(m);audit.inspect(sources[0]);audit.inspect(tagged);audit.inspect(new ItemStack(oldOre,1,1));check(audit.matches()==2 && audit.unsafe()==1);
  ingot.limit=4;check(m.replacement(new ItemStack(oldIngot,5,0))==null);
 }
}
