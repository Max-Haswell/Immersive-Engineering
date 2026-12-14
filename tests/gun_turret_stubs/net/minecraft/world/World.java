package net.minecraft.world;
import java.util.*;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
public class World {
 public java.util.Random rand=new java.util.Random(42); public boolean isRemote,powered=true,loaded=true,blocked,air=true,dummyRay; public long time; public int queries, sounds; public String lastSound;
 public int unloadedFromX=Integer.MAX_VALUE; public boolean rejectSpawn; public int spawnAttempts,spawnLimit=Integer.MAX_VALUE; public Runnable spawnHook,powerHook; public TileEntity tile, below; public net.minecraft.block.Block firstBlock,secondBlock; public final List<Entity> entities=new ArrayList<Entity>();
 public Entity getEntityByID(int id){for(Entity e:entities)if(e.getEntityId()==id)return e;return null;}
 public int getActualHeight(){return 256;}
 public boolean isAirBlock(int x,int y,int z){return air;}
 public net.minecraft.util.MovingObjectPosition rayTraceBlocks(net.minecraft.util.Vec3 a,net.minecraft.util.Vec3 b){
  if(blocked)return new net.minecraft.util.MovingObjectPosition(a);
  if(dummyRay && below!=null){AxisAlignedBB box=AxisAlignedBB.getBoundingBox(below.xCoord,below.yCoord,below.zCoord,below.xCoord+1,below.yCoord+1,below.zCoord+1);
   return box.calculateIntercept(a,b);}
  return null;
 }
 public boolean spawnEntityInWorld(Entity e){spawnAttempts++;if(rejectSpawn || spawnAttempts>spawnLimit)return false;entities.add(e);if(spawnHook!=null)spawnHook.run();return true;}
 public void tickShots(){for(int i=0;i<24;i++){for(Entity e:new ArrayList<Entity>(entities))if(e.getClass().getSimpleName().equals("EntityTurretShot") && !e.isDead)e.onUpdate();}for(java.util.Iterator<Entity> it=entities.iterator();it.hasNext();)if(it.next().isDead)it.remove();}
 public boolean blockExists(int x,int y,int z){return loaded && x<unloadedFromX;}
 public TileEntity getTileEntity(int x,int y,int z){return tile!=null && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z ? tile : below!=null && below.xCoord==x && below.yCoord==y && below.zCoord==z ? below : null;}
 public net.minecraft.block.Block getBlock(int x,int y,int z){TileEntity t=getTileEntity(x,y,z);return t==tile && t!=null?firstBlock:t==below && t!=null?secondBlock:null;}
 public boolean isBlockIndirectlyGettingPowered(int x,int y,int z){if(powerHook!=null)powerHook.run();return powered;}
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
