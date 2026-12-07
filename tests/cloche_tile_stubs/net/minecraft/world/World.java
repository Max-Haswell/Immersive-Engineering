package net.minecraft.world;
import java.util.*;import net.minecraft.block.Block;import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.common.IEContent;
public class World {
 private final Map<String,TileEntity> tiles=new HashMap<String,TileEntity>();
 private final Map<String,Integer> metas=new HashMap<String,Integer>();
 public final Set<String> unloaded=new HashSet<String>();public boolean isRemote,powered;public int updates,particles;public long time=1;public final Random rand=new Random(1);
 public static String key(int x,int y,int z){return x+","+y+","+z;}
 public void put(int x,int y,int z,int meta,TileEntity t){t.worldObj=this;t.xCoord=x;t.yCoord=y;t.zCoord=z;tiles.put(key(x,y,z),t);metas.put(key(x,y,z),meta);}
 public void remove(int x,int y,int z){tiles.remove(key(x,y,z));}
 public boolean blockExists(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
 public TileEntity getTileEntity(int x,int y,int z){return tiles.get(key(x,y,z));}
 public Block getBlock(int x,int y,int z){return tiles.containsKey(key(x,y,z))?IEContent.blockGardenCloche:null;}
 public int getBlockMetadata(int x,int y,int z){Integer m=metas.get(key(x,y,z));return m==null?0:m;}
 public boolean isBlockIndirectlyGettingPowered(int x,int y,int z){return powered;}
 public void markBlockForUpdate(int x,int y,int z){updates++;}
 public long getTotalWorldTime(){return time;}
 public int getActualHeight(){return 256;}
 public void spawnParticle(String type,double x,double y,double z,double a,double b,double c){particles++;}
}
