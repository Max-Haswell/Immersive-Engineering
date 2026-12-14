import blusunrize.immersiveengineering.common.blocks.metal.*;
import java.util.UUID;
import com.gamerforea.immersiveengineering.Protection;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition;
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

  IEContent.blockTeslaCoilPrototype=masterBlock;player.worldObj=world;player.held=stack;
  ItemStack picked=block.getPickBlock(null,world,16,70,0,player);
  check(picked!=null && picked.getItem()==net.minecraft.item.Item.getItemFromBlock(masterBlock) && picked.stackSize==1);
  world.unloaded.add(World.key(15,70,0));int readsBeforePick=world.unloadedReads;
  check(block.getPickBlock(null,world,16,70,0,player)==null && world.unloadedReads==readsBeforePick);world.unloaded.clear();
  check(block.onBlockActivated(world,16,70,0,player,4,.5f,.5f,.5f) && masterBlock.activated==1);
  player.held=null;check(block.onBlockActivated(world,16,70,0,player,4,.5f,.5f,.5f) && masterBlock.activated==2);player.held=stack;
  Protection.x=16;Protection.y=70;Protection.z=0;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));
  Protection.x=15;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));Protection.x=999;
  check(masterBlock.activated==2);
  player.edit=false;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));player.edit=true;
  player.isDead=true;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));player.isDead=false;
  player.distance=65;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));player.distance=0;
  Protection.hook=new Runnable(){public void run(){player.inventory.currentItem=1;}};
  check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));Protection.hook=null;player.inventory.currentItem=0;
  Protection.hook=new Runnable(){public void run(){player.capabilities.isCreativeMode=true;}};
  check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));Protection.hook=null;player.capabilities.isCreativeMode=false;
  Protection.hook=new Runnable(){public void run(){stack.tag++;}};
  check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));Protection.hook=null;stack.tag=0;
  Protection.hook=new Runnable(){public void run(){world.unloaded.add(World.key(15,70,0));}};
  int unloadedBefore=world.unloadedReads;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));
  check(unloadedBefore==world.unloadedReads);Protection.hook=null;world.unloaded.clear();
  Protection.fail=true;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));Protection.fail=false;
  final boolean[] nested={true};masterBlock.onActivate=new Runnable(){public void run(){nested[0]=block.onBlockActivated(world,16,70,0,player,4,0,0,0);}};
  check(block.onBlockActivated(world,16,70,0,player,4,0,0,0) && !nested[0] && masterBlock.activated==3);masterBlock.onActivate=null;
  world.isRemote=true;Protection.x=16;check(block.onBlockActivated(world,16,70,0,player,4,0,0,0));world.isRemote=false;Protection.x=999;
  check(!block.onBlockActivated(world,16,70,0,player,-1,0,0,0));
  NBTTagCompound wrong=new NBTTagCompound();TwoBlockMachineLink.create(new UUID(3,4),false,true,5,15,70,0,256).write(wrong);dummy.readCustomNBT(wrong,false);
  check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));dummy.readCustomNBT(tag,false);
  IEContent.blockTeslaCoilPrototype=new Block();check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));IEContent.blockTeslaCoilPrototype=masterBlock;

  masterBlock.onActivate=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(block.onBlockActivated(world,16,70,0,player,4,0,0,0));masterBlock.onActivate=null;
  stack.stackSize=0;check(!block.onBlockActivated(world,16,70,0,player,4,0,0,0));stack.stackSize=1;
  // Exercise both kinds and every permitted direction, from the auxiliary coordinates.
  for(int kind=0;kind<2;kind++)for(int direction=kind==1?2:0;direction<6;direction++){
   World other=new World();player.worldObj=other;Block primary=new Block();
   if(kind==1)IEContent.blockGunTurretPrototype=primary;else IEContent.blockTeslaCoilPrototype=primary;
   TwoBlockMachineLink a=TwoBlockMachineLink.create(id,kind==1,false,direction,30,80,30,256);
   TwoBlockMachineLink b=TwoBlockMachineLink.create(id,kind==1,true,direction,30,80,30,256);
   Master main=new Master(a);TileEntityTwoBlockMachineDummy aux=new TileEntityTwoBlockMachineDummy();
   NBTTagCompound data=new NBTTagCompound();b.write(data);aux.readCustomNBT(data,false);TwoBlockMachineLayout.Position pos=b.position();
   other.put(30,80,30,primary,main);other.put(pos.x,pos.y,pos.z,block,aux);
   ItemStack selection=block.getPickBlock(null,other,pos.x,pos.y,pos.z,player);
   check(selection!=null && selection.getItem()==net.minecraft.item.Item.getItemFromBlock(primary));
   check(block.onBlockActivated(other,pos.x,pos.y,pos.z,player,5,.1f,.2f,.3f));
   check(primary.activated==1 && primary.lastX==30 && primary.lastY==80 && primary.lastZ==30 && primary.lastSide==5);
  }
  player.worldObj=world;IEContent.blockTeslaCoilPrototype=masterBlock;



  // Original auxiliary hitboxes for all Tesla and turret orientations.
  for(int kind=0;kind<2;kind++)for(int direction=kind==1?2:0;direction<6;direction++){
   TwoBlockMachineLink link=TwoBlockMachineLink.create(id,kind==1,true,direction,30,80,30,256);
   TwoBlockMachineLayout.Position at=link.position();TileEntityTwoBlockMachineDummy part=new TileEntityTwoBlockMachineDummy();
   NBTTagCompound data=new NBTTagCompound();link.write(data);part.readCustomNBT(data,false);
   world.put(at.x,at.y,at.z,block,part);float[] expected=link.dummyBounds();
   AxisAlignedBB hit=block.getCollisionBoundingBoxFromPool(world,at.x,at.y,at.z);
   AxisAlignedBB select=block.getSelectedBoundingBoxFromPool(world,at.x,at.y,at.z);
   check(hit.minX==at.x+(double)expected[0] && hit.minY==at.y+(double)expected[1] && hit.minZ==at.z+(double)expected[2]);
   check(hit.maxX==at.x+(double)expected[3] && hit.maxY==at.y+(double)expected[4] && hit.maxZ==at.z+(double)expected[5]);
   check(select.minX==hit.minX && select.minY==hit.minY && select.minZ==hit.minZ && select.maxX==hit.maxX && select.maxY==hit.maxY && select.maxZ==hit.maxZ);
   // Ray tracing must hit the box face, not the old full-cube boundary.
   double yy=(hit.minY+hit.maxY)/2,zz=(hit.minZ+hit.maxZ)/2;
   MovingObjectPosition ray=block.collisionRayTrace(world,at.x,at.y,at.z,Vec3.createVectorHelper(at.x-1,yy,zz),Vec3.createVectorHelper(at.x+2,yy,zz));
   check(ray!=null && ray.blockX==at.x && ray.blockY==at.y && ray.blockZ==at.z && ray.sideHit==4 && ray.hitVec.xCoord==hit.minX);
   // A ray crossing an empty edge of the cell must not hit the auxiliary part.
   if(hit.minY>at.y)check(block.collisionRayTrace(world,at.x,at.y,at.z,Vec3.createVectorHelper(at.x-1,at.y+.01,zz),Vec3.createVectorHelper(at.x+2,at.y+.01,zz))==null);
   part.readCustomNBT(new NBTTagCompound(),false);bounds(block.getCollisionBoundingBoxFromPool(world,at.x,at.y,at.z),at.x,at.y,at.z);
   world.unloaded.add(World.key(at.x,at.y,at.z));int reads=world.unloadedReads;
   bounds(block.getSelectedBoundingBoxFromPool(world,at.x,at.y,at.z),at.x,at.y,at.z);check(world.unloadedReads==reads);world.unloaded.clear();
  }

 }
}
