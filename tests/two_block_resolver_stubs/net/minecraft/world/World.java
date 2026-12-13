package net.minecraft.world;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
public class World {
 public boolean isRemote;public int height=256,unloadedReads;public final Set<String> unloaded=new HashSet<String>();
 public final Map<String,Block> blocks=new HashMap<String,Block>();public final Map<String,TileEntity> tiles=new HashMap<String,TileEntity>();
 public static String key(int x,int y,int z){return x+","+y+","+z;}
 public int updates;public void markBlockForUpdate(int x,int y,int z){updates++;}
 public int getActualHeight(){return height;}
 public boolean blockExists(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
 public Block getBlock(int x,int y,int z){if(!blockExists(x,y,z))unloadedReads++;return blocks.get(key(x,y,z));}
 public TileEntity getTileEntity(int x,int y,int z){if(!blockExists(x,y,z))unloadedReads++;return tiles.get(key(x,y,z));}
 public void put(int x,int y,int z,Block b,TileEntity t){String k=key(x,y,z);blocks.put(k,b);tiles.put(k,t);t.setWorldObj(this);t.xCoord=x;t.yCoord=y;t.zCoord=z;}
}
