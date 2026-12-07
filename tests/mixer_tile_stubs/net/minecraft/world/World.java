package net.minecraft.world;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
public class World {
 private final Map<String,TileEntity> tiles=new HashMap<String,TileEntity>();
 public final Set<String> unloaded=new HashSet<String>(); public boolean isRemote,powered; public int updates; public java.util.Random rand=new java.util.Random(1); public final Block block=new Block();
 public static String key(int x,int y,int z){return x+","+y+","+z;}
 public void put(int x,int y,int z,TileEntity t){t.worldObj=this;t.xCoord=x;t.yCoord=y;t.zCoord=z;tiles.put(key(x,y,z),t);}
 public void remove(int x,int y,int z){tiles.remove(key(x,y,z));}
 public boolean blockExists(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
 public TileEntity getTileEntity(int x,int y,int z){return tiles.get(key(x,y,z));}
 public Block getBlock(int x,int y,int z){return tiles.containsKey(key(x,y,z))?block:null;}
 public int getBlockMetadata(int x,int y,int z){return 1;}
 public boolean isBlockIndirectlyGettingPowered(int x,int y,int z){return powered;}
 public void markBlockForUpdate(int x,int y,int z){updates++;}
}
