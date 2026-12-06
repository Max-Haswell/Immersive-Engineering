package net.minecraft.world;
public class World { public boolean isRemote,loaded=true; public int getActualHeight(){return 256;}
 public boolean blockExists(int x,int y,int z){return loaded;} public net.minecraft.block.Block getBlock(int x,int y,int z){return new net.minecraft.block.Block();} }
