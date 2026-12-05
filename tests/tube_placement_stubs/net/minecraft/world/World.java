package net.minecraft.world;
import java.util.*;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
public class World {
 public boolean isRemote,spawned,collision; public int height=256; public Set<String> unloaded=new HashSet<String>();
 public static String key(int x,int y,int z){return x+","+y+","+z;}
 public int getActualHeight(){return height;} public boolean blockExists(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
 public boolean isAirBlock(int x,int y,int z){return true;}
 public boolean checkNoEntityCollision(Object box){return !collision;}
 public List<Object> getCollidingBoundingBoxes(EntityFluorescentTube t,Object box){return Collections.emptyList();}
 public boolean spawnEntityInWorld(EntityFluorescentTube e){spawned=true;return true;}
}
