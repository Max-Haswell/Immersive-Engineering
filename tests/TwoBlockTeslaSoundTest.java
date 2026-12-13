import java.util.UUID;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
public final class TwoBlockTeslaSoundTest {
 static class Monster extends EntityLivingBase implements IMob {}
 static void check(boolean b){if(!b)throw new AssertionError();}
 static NBTTagCompound tag(TwoBlockMachineLink l){NBTTagCompound n=new NBTTagCompound();l.write(n);return n;}
 public static void main(String[] args){
  for(int facing=0;facing<6;facing++){
   World w=new World();TileEntityTeslaCoil coil=new TileEntityTeslaCoil();coil.worldObj=w;coil.xCoord=16;coil.yCoord=64;coil.zCoord=16;w.tile=coil;
   TileEntityTwoBlockMachineDummy aux=new TileEntityTwoBlockMachineDummy();aux.worldObj=w;
   TwoBlockMachineLink a=TwoBlockMachineLink.create(new UUID(7,8),false,false,facing,16,64,16,256);
   TwoBlockMachineLink b=TwoBlockMachineLink.create(new UUID(7,8),false,true,facing,16,64,16,256);
   TwoBlockMachineLayout.Position pos=b.position();aux.xCoord=pos.x;aux.yCoord=pos.y;aux.zCoord=pos.z;w.below=aux;
   IEContent.blockTeslaCoilPrototype=w.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=w.secondBlock=new Block();
   coil.readCustomNBT(tag(a),false);aux.readCustomNBT(tag(b),false);EntityPlayer actor=new EntityPlayer();actor.worldObj=w;coil.setOwner(actor);check(coil.toggleHostileMode(actor));
   Monster target=new Monster();target.worldObj=w;target.posX=18;target.posY=64;target.posZ=16;w.entities.add(target);
   check(coil.receiveEnergy(ForgeDirection.UP,256,false)==256 && coil.receiveEnergy(ForgeDirection.UP,256,false)==256);
   coil.updateEntity();double[] origin=TwoBlockMachineLayout.tesla(16,64,16,facing,256).teslaArcOrigin();
   check(target.attacks==1 && w.sounds==1 && "immersiveengineering:tesla".equals(w.lastSound));
   check(w.soundX==16+origin[0] && w.soundY==64+origin[1] && w.soundZ==16+origin[2]);
  }
 }
}
