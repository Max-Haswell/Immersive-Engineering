import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public final class TeslaArcRenderBoundsTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  World world=new World();world.isRemote=true;TileEntityTeslaCoil coil=new TileEntityTeslaCoil();
  coil.worldObj=world;coil.xCoord=16;coil.yCoord=64;coil.zCoord=-10;
  AxisAlignedBB initial=coil.getRenderBoundingBox();check(initial.a==15 && initial.b==63 && initial.c==-11 && initial.d==18 && initial.e==66 && initial.f==-8);
  NBTTagCompound packet=new NBTTagCompound();packet.setInteger("teslaArcSequence",1);packet.setInteger("teslaArcX",2560);
  packet.setInteger("teslaArcY",-2048);packet.setInteger("teslaArcZ",1536);coil.readCustomNBT(packet,true);
  AxisAlignedBB bounds=coil.getRenderBoundingBox();
  check(bounds.a==15 && bounds.b<=56.25 && bounds.c==-11 && bounds.d>=26.75 && bounds.e==66 && bounds.f>=-3.25);
  for(int i=0;i<6;i++)coil.updateEntity();AxisAlignedBB expired=coil.getRenderBoundingBox();
  check(expired.a==initial.a && expired.b==initial.b && expired.c==initial.c && expired.d==initial.d && expired.e==initial.e && expired.f==initial.f);
  packet.setInteger("teslaArcSequence",2);packet.setInteger("teslaArcX",2561);coil.readCustomNBT(packet,true);
  check(coil.getClientArcTicks()==0 && coil.getRenderBoundingBox().d==18);
 }
}
