import java.util.UUID;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class TeslaCoilPairPowerTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static boolean powered(TileEntityTeslaCoil t)throws Exception {java.lang.reflect.Method m=t.getClass().getDeclaredMethod("isPowered");m.setAccessible(true);return (Boolean)m.invoke(t);}
 static NBTTagCompound tag(TwoBlockMachineLink l){NBTTagCompound n=new NBTTagCompound();l.write(n);return n;}
 public static void main(String[] args)throws Exception {
  for(int dir=0;dir<6;dir++){
   World w=new World();w.powerByCell=true;w.powered=false;w.auxPower=true;
   TileEntityTeslaCoil base=new TileEntityTeslaCoil();TileEntityTwoBlockMachineDummy aux=new TileEntityTwoBlockMachineDummy();
   TwoBlockMachineLink a=TwoBlockMachineLink.create(new UUID(123,456),false,false,dir,15,70,0,256);
   TwoBlockMachineLink b=TwoBlockMachineLink.create(new UUID(123,456),false,true,dir,15,70,0,256);
   TwoBlockMachineLayout.Position p=b.position();base.worldObj=w;base.xCoord=15;base.yCoord=70;base.zCoord=0;
   aux.worldObj=w;aux.xCoord=p.x;aux.yCoord=p.y;aux.zCoord=p.z;w.tile=base;w.below=aux;
   IEContent.blockTeslaCoilPrototype=w.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=w.secondBlock=new Block();
   check(!powered(base)); // old one-block saves ignore the second cell
   base.readCustomNBT(tag(a),false);aux.readCustomNBT(tag(b),false);check(!powered(base)); // dummy redstone does not power upstream Tesla
   w.auxPower=false;check(!powered(base));w.powered=true;check(powered(base));
   NBTTagCompound inverse=tag(a);inverse.setBoolean("redstoneInverted",true);base.readCustomNBT(inverse,false);
   check(!powered(base));w.powered=false;check(powered(base));base.readCustomNBT(tag(a),false);
   w.loaded=false;check(!powered(base));w.loaded=true;w.powered=false;w.auxPower=true;
   aux.readCustomNBT(tag(TwoBlockMachineLink.create(new UUID(1,2),false,true,dir,15,70,0,256)),false);check(!powered(base));
   aux.readCustomNBT(tag(b),false);int beforeReads=w.powerReads;
   w.powerHook=new Runnable(){public void run(){w.loaded=false;}};
   check(!powered(base) && w.powerReads==beforeReads+1);w.powerHook=null;w.loaded=true;
   // Client removal/unload invalidates the loaded partner's cached block render.
   aux.readCustomNBT(tag(b),false);w.isRemote=true;final int[] updates={0};w.updateHook=new Runnable(){public void run(){updates[0]++;}};
   base.onChunkUnload();base.invalidate();check(updates[0]==2);w.updateHook=null;w.isRemote=false;
   NBTTagCompound corrupt=tag(a);corrupt.getCompoundTag("IETwoBlockLink").setInteger("version",99);base.readCustomNBT(corrupt,false);check(!powered(base));
  }
 }
}
