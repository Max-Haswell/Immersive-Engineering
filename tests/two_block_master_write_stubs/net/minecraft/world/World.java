package net.minecraft.world;
import net.minecraft.block.Block;import net.minecraft.init.Blocks;import net.minecraft.tileentity.TileEntity;import net.minecraft.util.AxisAlignedBB;
import blusunrize.immersiveengineering.common.blocks.metal.*;
public class World {
 public boolean isRemote,loaded=true,collision=true,failSet,throwSet,captureBlockSnapshots;
 public final java.util.ArrayList<net.minecraftforge.common.util.BlockSnapshot> capturedBlockSnapshots=new java.util.ArrayList<net.minecraftforge.common.util.BlockSnapshot>();
 public int notifications;public Runnable onNotify;
 public void notifyBlocksOfNeighborChange(int x,int y,int z,Block block){notifications++;if(onNotify!=null)onNotify.run();}public int height=256,setCalls,collisionCalls,updates;
 public Runnable onSet,onCollision,onUpdate;public Block current=Blocks.air;public TileEntity tile;public int meta;
 public int getActualHeight(){return height;}public boolean blockExists(int x,int y,int z){return loaded;}
 public Block getBlock(int x,int y,int z){return current;}public int getBlockMetadata(int x,int y,int z){return meta;}
 public TileEntity getTileEntity(int x,int y,int z){return tile;}
 public boolean checkNoEntityCollision(AxisAlignedBB box){collisionCalls++;if(onCollision!=null)onCollision.run();return collision;}
 public boolean setBlock(int x,int y,int z,Block block,int metadata,int flags){
  setCalls++;current=block;meta=metadata;
  if(block==Blocks.air)tile=null;else if(block instanceof BlockTeslaCoil)tile=((BlockTeslaCoil)block).createNewTileEntity(this,metadata);
  else if(block instanceof BlockGunTurretPrototype)tile=((BlockGunTurretPrototype)block).createNewTileEntity(this,metadata);
  else tile=((BlockTwoBlockMachineDummy)block).createNewTileEntity(this,metadata);
  if(tile!=null){tile.setWorldObj(this);tile.xCoord=x;tile.yCoord=y;tile.zCoord=z;}
  if(onSet!=null)onSet.run();if(throwSet)throw new IllegalStateException();return !failSet;
 }
 public void markBlockForUpdate(int x,int y,int z){updates++;if(onUpdate!=null)onUpdate.run();}
}
