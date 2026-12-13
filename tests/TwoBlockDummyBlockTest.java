import blusunrize.immersiveengineering.common.blocks.metal.*;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public final class TwoBlockDummyBlockTest {
 static class Master extends TileEntity implements TwoBlockMachinePart {
  TwoBlockMachineLink link;Master(TwoBlockMachineLink l){link=l;}
  public TwoBlockMachineLink getTwoBlockMachineLink(){return link;}
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void bounds(AxisAlignedBB b,double x,double y,double z){check(b!=null && b.minX==x && b.minY==y && b.minZ==z && b.maxX==x+1 && b.maxY==y+1 && b.maxZ==z+1);}
 public static void main(String[] args){
  BlockTwoBlockMachineDummy block=new BlockTwoBlockMachineDummy();ItemBlockTwoBlockMachineDummy item=new ItemBlockTwoBlockMachineDummy(block);
  World world=new World();EntityPlayer player=new EntityPlayer();ItemStack stack=new ItemStack();
  check(block.hardness==-1 && block.resistance>1000 && block.getMobilityFlag()==2);
  check(block.createNewTileEntity(world,0) instanceof TileEntityTwoBlockMachineDummy);
  check(!block.canPlaceBlockAt(world,1,2,3));for(int side=0;side<6;side++)check(!block.canPlaceBlockOnSide(world,1,2,3,side));
  for(ForgeDirection dir:ForgeDirection.values())check(!block.isSideSolid(null,1,2,3,dir));
  check(!block.removedByPlayer(world,player,1,2,3,true) && !block.removedByPlayer(world,player,1,2,3,false));
  block.onBlockExploded(world,1,2,3,new Explosion());check(block.getDrops(world,1,2,3,0,0).isEmpty());
  check(!item.onItemUse(stack,player,world,1,2,3,1,0,0,0));check(!item.placeBlockAt(stack,player,world,1,2,3,1,0,0,0,0));
  bounds(block.getCollisionBoundingBoxFromPool(world,-3,70,7),-3,70,7);
  bounds(block.getSelectedBoundingBoxFromPool(world,Integer.MAX_VALUE,0,0),(double)Integer.MAX_VALUE,0,0);
  UUID id=new UUID(1,2);Block masterBlock=new Block();
  TwoBlockMachineLink masterLink=TwoBlockMachineLink.create(id,false,false,5,15,70,0,256);
  TwoBlockMachineLink dummyLink=TwoBlockMachineLink.create(id,false,true,5,15,70,0,256);
  Master master=new Master(masterLink);TileEntityTwoBlockMachineDummy dummy=(TileEntityTwoBlockMachineDummy)block.createNewTileEntity(world,0);
  NBTTagCompound tag=new NBTTagCompound();dummyLink.write(tag);dummy.readCustomNBT(tag,false);
  world.put(15,70,0,masterBlock,master);world.put(16,70,0,block,dummy);
  check(TwoBlockMachineResolver.partner(world,masterBlock,block,master)==dummy);
  check(TwoBlockMachineResolver.partner(world,block,masterBlock,dummy)==master);
 }
}
