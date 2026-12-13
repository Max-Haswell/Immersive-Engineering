package net.minecraft.world;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
public class World {
 public int x=999,y,z,reads,unloadedReads;public boolean unloaded,occupied,metadata,tile,throwsOnRead;
 public int getActualHeight(){return 256;}
 public boolean blockExists(int a,int b,int c){return !(unloaded && x==a && y==b && z==c);}
 public Block getBlock(int a,int b,int c){if(!blockExists(a,b,c))unloadedReads++;reads++;if(throwsOnRead)throw new IllegalStateException();return occupied && x==a && y==b && z==c?new Block():Blocks.air;}
 public int getBlockMetadata(int a,int b,int c){return metadata && x==a && y==b && z==c?1:0;}
 public Object getTileEntity(int a,int b,int c){return tile && x==a && y==b && z==c?new Object():null;}
}
