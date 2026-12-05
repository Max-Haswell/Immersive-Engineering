import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchFormation;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchDisassembly;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchLayout;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchStructureCheck;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConveyorBelt;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class AutoWorkbenchFormationTest {
 static final Block MACHINE=new Block("auto"); static final int X=10,Y=20,Z=30; static final EntityPlayer player=new EntityPlayer();
 static void check(boolean b) { if(!b) throw new AssertionError(); }
 static class TestWorld extends World {
  public boolean setBlock(int x,int y,int z,Block b,int m,int flags) {
   if(!super.setBlock(x,y,z,b,m,flags)) return false;
   if(b==MACHINE) putTile(x,y,z,b,m,new TileEntityAutoWorkbench());
   else if(b==AutoWorkbenchStructureCheck.componentBlock(AutoWorkbenchLayout.Part.CONVEYOR) && m==AutoWorkbenchStructureCheck.componentMeta(AutoWorkbenchLayout.Part.CONVEYOR))
    putTile(x,y,z,b,m,new TileEntityConveyorBelt());
   return true;
  }
 }
 static TestWorld prepare(int facing,boolean mirror) {
  TestWorld w=new TestWorld(); player.worldObj=w; player.distance=0; player.edit=true;
  for(int i=0;i<18;i++) {
   int[] d=AutoWorkbenchLayout.partOffset(i,facing,mirror); AutoWorkbenchLayout.Part p=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
   check(w.setBlock(X+d[0],Y+d[1],Z+d[2],AutoWorkbenchStructureCheck.componentBlock(p),AutoWorkbenchStructureCheck.componentMeta(p),3));
   if(p==AutoWorkbenchLayout.Part.CONVEYOR) ((TileEntityConveyorBelt)w.getTileEntity(X+d[0],Y+d[1],Z+d[2])).extra=42;
  }
  w.setCalls=0; return w;
 }
 static boolean form(TestWorld w,int facing,boolean mirror) { return AutoWorkbenchFormation.form(w,X,Y,Z,facing,mirror,player,MACHINE,0); }
 static void originals(TestWorld w,int facing,boolean mirror) {
  for(int i=0;i<18;i++) {
   int[] d=AutoWorkbenchLayout.partOffset(i,facing,mirror); AutoWorkbenchLayout.Part p=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
   check(w.getBlock(X+d[0],Y+d[1],Z+d[2])==AutoWorkbenchStructureCheck.componentBlock(p));
   if(p==AutoWorkbenchLayout.Part.CONVEYOR) check(((TileEntityConveyorBelt)w.getTileEntity(X+d[0],Y+d[1],Z+d[2])).extra==42);
  }
 }
 public static void main(String[] args) {
  for(int f=2;f<=5;f++) for(boolean m:new boolean[]{false,true}) {
   TestWorld w=prepare(f,m); check(form(w,f,m));
   for(int i=0;i<18;i++) {
    int[] d=AutoWorkbenchLayout.partOffset(i,f,m); TileEntityAutoWorkbench t=(TileEntityAutoWorkbench)w.getTileEntity(X+d[0],Y+d[1],Z+d[2]);
    check(t.formed && t.pos==i && t.facing==f && t.mirrored==m && java.util.Arrays.equals(t.offset,d));
    AutoWorkbenchLayout.Part p=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
    check(p==AutoWorkbenchLayout.Part.CONVEYOR ? t.getOriginalTileData().getInteger("extra")==42 : t.getOriginalTileData()==null);
   }
   TileEntityAutoWorkbench master=(TileEntityAutoWorkbench)w.getTileEntity(X,Y,Z); check(master.owner);
   master.empty=false; check(!AutoWorkbenchDisassembly.dismantle(w,master,player)); master.empty=true;
   int[] port=AutoWorkbenchLayout.partOffset(14,f,m); TileEntityAutoWorkbench selected=(TileEntityAutoWorkbench)w.getTileEntity(X+port[0],Y+port[1],Z+port[2]);
   check(AutoWorkbenchDisassembly.dismantle(w,selected,player)); originals(w,f,m);
   TestWorld failed=prepare(f,m); failed.failOnSet=17; check(!form(failed,f,m)); originals(failed,f,m);
   TestWorld failedDis=prepare(f,m); check(form(failedDis,f,m)); failedDis.setCalls=0; failedDis.failOnSet=17;
   check(!AutoWorkbenchDisassembly.dismantle(failedDis,(TileEntityAutoWorkbench)failedDis.getTileEntity(X,Y,Z),player));
   for(int i=0;i<18;i++) { int[] q=AutoWorkbenchLayout.partOffset(i,f,m); TileEntityAutoWorkbench t=(TileEntityAutoWorkbench)failedDis.getTileEntity(X+q[0],Y+q[1],Z+q[2]); check(t.formed && t.pos==i); }
   failedDis.failOnSet=-1; check(AutoWorkbenchDisassembly.dismantle(failedDis,(TileEntityAutoWorkbench)failedDis.getTileEntity(X,Y,Z),player)); originals(failedDis,f,m);
  }
  TestWorld denied=prepare(2,false); Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z;
  check(!form(denied,2,false)); originals(denied,2,false); Protection.blockedX=999; Protection.blockedY=999; Protection.blockedZ=999;
  final TestWorld race=prepare(2,false); final int[] d=AutoWorkbenchLayout.partOffset(14,2,false);
  race.hookOnSet=1; race.onSet=new Runnable(){ public void run(){ ((TileEntityConveyorBelt)race.getTileEntity(X+d[0],Y+d[1],Z+d[2])).extra=77; }};
  check(!form(race,2,false)); check(((TileEntityConveyorBelt)race.getTileEntity(X+d[0],Y+d[1],Z+d[2])).extra==77);
  TestWorld noData=prepare(2,false); check(form(noData,2,false)); int[] nd=AutoWorkbenchLayout.partOffset(14,2,false);
  ((TileEntityAutoWorkbench)noData.getTileEntity(X+nd[0],Y+nd[1],Z+nd[2])).setOriginalTileData(null);
  check(!AutoWorkbenchDisassembly.dismantle(noData,(TileEntityAutoWorkbench)noData.getTileEntity(X,Y,Z),player));
  TestWorld deniedDis=prepare(2,false); check(form(deniedDis,2,false)); Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z;
  check(!AutoWorkbenchDisassembly.dismantle(deniedDis,(TileEntityAutoWorkbench)deniedDis.getTileEntity(X,Y,Z),player)); Protection.blockedX=999; Protection.blockedY=999; Protection.blockedZ=999;
  TestWorld far=prepare(2,false); player.distance=65; check(!form(far,2,false)); originals(far,2,false);
 }
}
