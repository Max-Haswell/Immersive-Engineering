import java.util.UUID;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class TwoBlockDummyTileTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Master extends TileEntity implements TwoBlockMachineResolver.Part {
  TwoBlockMachineLink link;Master(TwoBlockMachineLink link){this.link=link;}
  public TwoBlockMachineLink getTwoBlockMachineLink(){return link;}
 }
 static NBTTagCompound tag(TwoBlockMachineLink link){NBTTagCompound n=new NBTTagCompound();link.write(n);return n;}
 public static void main(String[] args){
  UUID id=new UUID(2,3);Block block=new Block();World world=new World();
  for(int kind=0;kind<2;kind++)for(int dir=kind==1?2:0;dir<6;dir++){
   TwoBlockMachineLink base=TwoBlockMachineLink.create(id,kind==1,false,dir,15,70,0,256);
   TwoBlockMachineLink aux=TwoBlockMachineLink.create(id,kind==1,true,dir,15,70,0,256);
   TwoBlockMachineLayout.Position p=aux.position();Master master=new Master(base);TileEntityTwoBlockMachineDummy dummy=new TileEntityTwoBlockMachineDummy();
   world.put(15,70,0,block,master);world.put(p.x,p.y,p.z,block,dummy);
   check(!dummy.canUpdate() && dummy.getTwoBlockMachineLink()==null);
   NBTTagCompound n=tag(aux);dummy.readCustomNBT(n,false);
   check(dummy.getTwoBlockMachineLink().samePart(aux));
   check(TwoBlockMachineResolver.partner(world,block,master)==dummy && TwoBlockMachineResolver.partner(world,block,dummy)==master);
   // Data passed in and out is copied; external changes do not rewrite the tile.
   n.getCompoundTag("IETwoBlockLink").setInteger("version",99);
   NBTTagCompound saved=new NBTTagCompound();dummy.writeCustomNBT(saved,false);
   check(saved.getCompoundTag("IETwoBlockLink").getInteger("version")==1);
   saved.getCompoundTag("IETwoBlockLink").setInteger("version",99);
   check(dummy.getTwoBlockMachineLink().samePart(aux));
   NBTTagCompound packet=new NBTTagCompound();dummy.writeCustomNBT(packet,true);
   TileEntityTwoBlockMachineDummy client=new TileEntityTwoBlockMachineDummy();client.xCoord=p.x;client.yCoord=p.y;client.zCoord=p.z;client.readCustomNBT(packet,true);
   check(client.getTwoBlockMachineLink().samePart(aux));
   dummy.xCoord++;check(dummy.getTwoBlockMachineLink()==null);dummy.xCoord--;
   dummy.readCustomNBT(tag(base),false);check(dummy.getTwoBlockMachineLink()==null);
   dummy.readCustomNBT(new NBTTagCompound(),false);check(dummy.getTwoBlockMachineLink()==null);
   NBTTagCompound cleared=tag(aux);dummy.writeCustomNBT(cleared,false);check(!cleared.hasKey("IETwoBlockLink"));
  }
  // Client description changes invalidate both loaded render chunks; repeated identical packets do not.
  World clientWorld=new World();clientWorld.isRemote=true;Block clientBlock=new Block();
  TileEntityTwoBlockMachineDummy clientPart=new TileEntityTwoBlockMachineDummy();clientWorld.put(1,51,1,clientBlock,clientPart);
  TwoBlockMachineLink visible=TwoBlockMachineLink.create(new UUID(4,5),false,true,1,1,50,1,256);
  clientPart.readCustomNBT(tag(visible),true);check(clientWorld.updates==2);
  clientPart.readCustomNBT(tag(visible),true);check(clientWorld.updates==2);
  clientPart.readCustomNBT(new NBTTagCompound(),true);check(clientWorld.updates==4);
  clientWorld.unloaded.add(World.key(1,50,1));clientPart.readCustomNBT(tag(visible),true);check(clientWorld.updates==5);
  clientPart.onChunkUnload();check(clientWorld.updates==5);clientWorld.unloaded.clear();
  clientPart.onChunkUnload();check(clientWorld.updates==6);clientPart.invalidate();check(clientWorld.updates==7);
  TileEntityTwoBlockMachineDummy tile=new TileEntityTwoBlockMachineDummy();tile.xCoord=0;tile.yCoord=11;tile.zCoord=0;
  TwoBlockMachineLink aux=TwoBlockMachineLink.create(id,true,true,2,0,10,0,256);
  NBTTagCompound future=tag(aux);future.getCompoundTag("IETwoBlockLink").setInteger("version",42);future.getCompoundTag("IETwoBlockLink").setInteger("future",123);
  tile.readCustomNBT(future,false);check(tile.getTwoBlockMachineLink()==null);
  NBTTagCompound stored=new NBTTagCompound();tile.writeCustomNBT(stored,false);
  check(stored.getCompoundTag("IETwoBlockLink").getInteger("version")==42 && stored.getCompoundTag("IETwoBlockLink").getInteger("future")==123);
  NBTTagCompound malformed=new NBTTagCompound();malformed.setInteger("IETwoBlockLink",7);tile.readCustomNBT(malformed,false);check(tile.getTwoBlockMachineLink()==null);
  NBTTagCompound preserved=new NBTTagCompound();tile.writeCustomNBT(preserved,false);check(preserved.getInteger("IETwoBlockLink")==7);
  tile.readCustomNBT(tag(aux),false);world.height=11;tile.setWorldObj(world);check(tile.getTwoBlockMachineLink()==null);
  tile.readCustomNBT(null,true);check(tile.getTwoBlockMachineLink()==null);
 }
}
