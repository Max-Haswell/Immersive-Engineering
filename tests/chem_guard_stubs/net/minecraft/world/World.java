package net.minecraft.world;
public class World {
 public net.minecraft.block.Block block=new net.minecraft.block.Block(); public int meta; public net.minecraft.tileentity.TileEntity tile; public boolean isRemote,loaded=true;public int height=256;
 public boolean blockExists(int x,int y,int z){return loaded;}
 public net.minecraft.block.Block getBlock(int x,int y,int z){return block;} public int getBlockMetadata(int x,int y,int z){return meta;} public net.minecraft.tileentity.TileEntity getTileEntity(int x,int y,int z){return tile;} public int getActualHeight(){return height;}
}
