import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.block.Block;import net.minecraft.item.*;import net.minecraft.item.crafting.FurnaceRecipes;
public class NexusFurnaceSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 static final FurnaceRecipes F=FurnaceRecipes.smelting();
 static Item cu,pb,target;static NexusStackMapping mapping;
 static void setup(){F.clear();IEContent.blockOres=new Block();IEContent.itemMetal=new Item();cu=new Item();pb=new Item();target=new Item();mapping=new NexusStackMapping(IEContent.blockOres.item,IEContent.itemMetal,cu,pb,target);}
 static ItemStack ore(int m){return new ItemStack(IEContent.blockOres,1,m);}
 static ItemStack dust(int m){return new ItemStack(IEContent.itemMetal,1,m);}
 static ItemStack ingot(int m){return new ItemStack(IEContent.itemMetal,1,m);}
 static void register(){F.func_151394_a(ore(0),ingot(0),.3f);F.func_151394_a(dust(10),ingot(0),.3f);F.func_151394_a(ore(2),ingot(2),.7f);F.func_151394_a(dust(12),ingot(2),.7f);F.func_151394_a(ore(1),ingot(1),.5f);}
 public static void main(String[] args){
  setup();register();check(NexusFurnaceSync.syncMetal(mapping,cu,0)==1 && NexusFurnaceSync.syncMetal(mapping,pb,2)==1);
  for(int[] a:new int[][]{{0,0},{2,2}}){ItemStack old=F.getSmeltingResult(ore(a[0]));check(old.item==target && old.meta==a[1] && old.stackSize==1);}
  check(F.getSmeltingResult(dust(10)).item==target && F.getSmeltingResult(dust(12)).meta==2);
  check(F.getSmeltingResult(new ItemStack(cu,1,0)).item==target && F.getSmeltingResult(new ItemStack(pb,1,0)).meta==2);
  check(F.getSmeltingResult(ore(1)).item==IEContent.itemMetal && F.getSmeltingResult(ore(1)).meta==1);
  check(F.func_151398_b(new ItemStack(target,1,0))==.3f && F.func_151398_b(new ItemStack(target,1,2))==.7f && F.list.size()==7);
  setup();register();Item other=new Item();F.func_151394_a(new ItemStack(cu,1,0),new ItemStack(other,1,0),.3f);int n=F.list.size();check(NexusFurnaceSync.syncMetal(mapping,cu,0)==0 && F.list.size()==n && F.getSmeltingResult(ore(0)).item==IEContent.itemMetal);
  setup();register();F.func_151394_a(new ItemStack(new Item(),1,0),new ItemStack(target,1,0),.9f);check(NexusFurnaceSync.syncMetal(mapping,cu,0)==0 && F.getSmeltingResult(ore(0)).item==IEContent.itemMetal);
  setup();register();target.xp=.8f;check(NexusFurnaceSync.syncMetal(mapping,cu,0)==0 && F.getSmeltingResult(dust(10)).item==IEContent.itemMetal);
  setup();register();F.getSmeltingResult(dust(10)).tagged=true;check(NexusFurnaceSync.syncMetal(mapping,cu,0)==0 && F.getSmeltingResult(ore(0)).item==IEContent.itemMetal);
  setup();register();F.func_151394_a(new ItemStack(cu,1,0),ingot(0),.3f);check(NexusFurnaceSync.syncMetal(mapping,cu,0)==0 && F.getSmeltingResult(ore(0)).item==IEContent.itemMetal);
  check(NexusFurnaceSync.syncMetal(mapping,cu,1)==0 && NexusFurnaceSync.syncMetal(null,cu,0)==0);
 }
}
