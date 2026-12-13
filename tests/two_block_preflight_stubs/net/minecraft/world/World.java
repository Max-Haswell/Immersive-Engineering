package net.minecraft.world;
import java.util.*;import net.minecraft.block.Block;import net.minecraft.init.Blocks;import net.minecraft.tileentity.TileEntity;import net.minecraft.util.AxisAlignedBB;
public class World {
 public boolean isRemote,collision=true;public int height=256,checks;public Runnable collisionHook;
 public double entityX=Double.NaN,entityY,entityZ;public AxisAlignedBB lastArea;
 public final Set<String> unloaded=new HashSet<String>();public final Map<String,Block> blocks=new HashMap<String,Block>();
 public final Map<String,TileEntity> tiles=new HashMap<String,TileEntity>();public final Map<String,Integer> metadata=new HashMap<String,Integer>();
 public static String key(int x,int y,int z){return x+","+y+","+z;}
 public int getActualHeight(){return height;}public boolean blockExists(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
 public Block getBlock(int x,int y,int z){Block b=blocks.get(key(x,y,z));return b==null?Blocks.air:b;}
 public int getBlockMetadata(int x,int y,int z){Integer i=metadata.get(key(x,y,z));return i==null?0:i;}
 public TileEntity getTileEntity(int x,int y,int z){return tiles.get(key(x,y,z));}
 public boolean checkNoEntityCollision(AxisAlignedBB b){checks++;lastArea=b;if(collisionHook!=null)collisionHook.run();return collision && !(entityX>b.x && entityX<b.maxX && entityY>b.y && entityY<b.maxY && entityZ>b.z && entityZ<b.maxZ);}
}
