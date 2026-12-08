package net.minecraft.world;
import java.util.*;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
public class World {
 public boolean isRemote,powered=true,loaded=true,blocked,air=true; public long time; public int queries, sounds; public String lastSound;
 public TileEntity tile, below; public final List<Entity> entities=new ArrayList<Entity>();
 public Entity getEntityByID(int id){for(Entity e:entities)if(e.getEntityId()==id)return e;return null;}
 public int getActualHeight(){return 256;}
 public boolean isAirBlock(int x,int y,int z){return air;}
 public Object rayTraceBlocks(net.minecraft.util.Vec3 a,net.minecraft.util.Vec3 b){return blocked ? new Object() : null;}
 public boolean blockExists(int x,int y,int z){return loaded;}
 public TileEntity getTileEntity(int x,int y,int z){return tile!=null && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z ? tile : below!=null && below.xCoord==x && below.yCoord==y && below.zCoord==z ? below : null;}
 public boolean isBlockIndirectlyGettingPowered(int x,int y,int z){return powered;}
 public long getTotalWorldTime(){return time;}
 public void markBlockForUpdate(int x,int y,int z){}
 public void playSoundEffect(double x,double y,double z,String sound,float volume,float pitch){sounds++;lastSound=sound;}
 public List<Entity> getEntitiesWithinAABBExcludingEntity(Entity except,AxisAlignedBB box){
  List<Entity> out=new ArrayList<Entity>();for(Entity e:entities){e.boundingBox=AxisAlignedBB.getBoundingBox(e.posX-.3,e.posY,e.posZ-.3,e.posX+.3,e.posY+e.height,e.posZ+.3);if(e!=except && e.boundingBox.overlaps(box))out.add(e);}return out;
 }
 public List<Entity> getEntitiesWithinAABB(Class<?> type,AxisAlignedBB box){
  queries++; List<Entity> out=new ArrayList<Entity>(); for(Entity e:entities) if(type.isInstance(e) && e.posX>=box.a && e.posX<=box.d && e.posY>=box.b && e.posY<=box.e && e.posZ>=box.c && e.posZ<=box.f)out.add(e); return out;
 }
}
