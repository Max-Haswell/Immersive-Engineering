import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchLayout;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MultiblockAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;
public class MultiblockAutoWorkbenchTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  MultiblockAutoWorkbench adapter=new MultiblockAutoWorkbench(AutoWorkbenchFormationTest.MACHINE);
  int count=0; for(ItemStack item:adapter.getTotalMaterials()) count+=item.stackSize; check(count==18);
  check(adapter.getStructureManual().length==2 && adapter.getStructureManual()[1][0][1]!=null);
  for(int f=2;f<=5;f++) for(boolean m:new boolean[]{false,true}) for(int point:new int[]{10,11}) {
   AutoWorkbenchFormationTest.TestWorld w=AutoWorkbenchFormationTest.prepare(f,m); int[] d=AutoWorkbenchLayout.partOffset(point,f,m);
   int side=ForgeDirection.getOrientation(f).getOpposite().ordinal();
   check(adapter.createStructure(w,10+d[0],20+d[1],30+d[2],side,AutoWorkbenchFormationTest.player));
   TileEntityAutoWorkbench master=(TileEntityAutoWorkbench)w.getTileEntity(10,20,30); check(master.formed && master.pos==13 && master.facing==f && master.mirrored==m && master.owner);
  }
  AutoWorkbenchFormationTest.TestWorld w=AutoWorkbenchFormationTest.prepare(2,false); int[] d=AutoWorkbenchLayout.partOffset(10,2,false);
  AutoWorkbenchFormationTest.player.rotationYaw=0; check(adapter.createStructure(w,10+d[0],20+d[1],30+d[2],1,AutoWorkbenchFormationTest.player));
  w=AutoWorkbenchFormationTest.prepare(2,false); Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
  check(!adapter.createStructure(w,10+d[0],20+d[1],30+d[2],3,AutoWorkbenchFormationTest.player));
  Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
  check(!adapter.createStructure(w,10+d[0],20+d[1],30+d[2],6,AutoWorkbenchFormationTest.player));
 }
}
