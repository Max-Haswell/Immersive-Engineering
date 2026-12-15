import java.util.UUID;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
public final class TwoBlockTeslaOwnerTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static NBTTagCompound tag(TwoBlockMachineLink l){NBTTagCompound n=new NBTTagCompound();l.write(n);return n;}
 public static void main(String[] args){
  for(int dir=0;dir<6;dir++){
   final World w=new World();final TileEntityTeslaCoil base=new TileEntityTeslaCoil();base.worldObj=w;base.xCoord=15;base.yCoord=70;w.tile=base;
   final TileEntityTwoBlockMachineDummy aux=new TileEntityTwoBlockMachineDummy();aux.worldObj=w;
   TwoBlockMachineLink a=TwoBlockMachineLink.create(new UUID(1,2),false,false,dir,15,70,0,256),b=TwoBlockMachineLink.create(new UUID(1,2),false,true,dir,15,70,0,256);
   TwoBlockMachineLayout.Position p=b.position();aux.xCoord=p.x;aux.yCoord=p.y;aux.zCoord=p.z;w.below=aux;
   IEContent.blockTeslaCoilPrototype=w.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=w.secondBlock=new Block();
   base.readCustomNBT(tag(a),false);aux.readCustomNBT(tag(b),false);EntityPlayer owner=new EntityPlayer();owner.worldObj=w;base.setOwner(owner);base.receiveEnergy(ForgeDirection.UP,10,false);
   EntityFluorescentTube tube=new EntityFluorescentTube();tube.worldObj=w;tube.posX=18;tube.posY=70;tube.posZ=0;w.entities.add(tube);
   check(base.canActivate(tube,false));Protection.denyX=p.x;Protection.denyY=p.y;Protection.denyZ=p.z;check(!base.canActivate(tube,false));
   int before=base.getEnergyStored(ForgeDirection.UP);w.time=(base.xCoord^base.zCoord)&31;base.updateEntity();check(base.getEnergyStored(ForgeDirection.UP)==before && w.queries==0);
   Protection.denyX=Integer.MAX_VALUE;
   Protection.interactHook=new Runnable(){public void run(){w.below=null;}};check(!base.canActivate(tube,false));Protection.interactHook=null;w.below=aux;
   check(base.canActivate(tube,false));
  }
 }
}
