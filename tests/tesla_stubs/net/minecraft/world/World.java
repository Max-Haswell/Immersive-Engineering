package net.minecraft.world;
import java.util.*;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
public class World {
 public boolean isRemote,powered=true,loaded=true,powerByCell,auxPower;public int powerReads,sounds; public String lastSound; public boolean soundFails; public double soundX,soundY,soundZ; public long time; public int queries;
 public Runnable queryHook,updateHook,powerHook; public TileEntity tile,below; public net.minecraft.block.Block firstBlock,secondBlock; public final List<Entity> entities=new ArrayList<Entity>();
 public Entity getEntityByID(int id){for(Entity e:entities)if(e.getEntityId()==id)return e;return null;}
 public int getActualHeight(){return 256;}
 public boolean blockExists(int x,int y,int z){return loaded;}
 public TileEntity getTileEntity(int x,int y,int z){return tile!=null && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z ? tile : below!=null && below.xCoord==x && below.yCoord==y && below.zCoord==z ? below : null;}
 public net.minecraft.block.Block getBlock(int x,int y,int z){TileEntity t=getTileEntity(x,y,z);return t==tile && t!=null?firstBlock:t==below && t!=null?secondBlock:null;}
 public boolean isBlockIndirectlyGettingPowered(int x,int y,int z){powerReads++;if(powerHook!=null)powerHook.run();return powerByCell && getTileEntity(x,y,z)==below?auxPower:powered;}
 public void playSoundEffect(double x,double y,double z,String name,float volume,float pitch){if(soundFails)throw new IllegalStateException();sounds++;lastSound=name;soundX=x;soundY=y;soundZ=z;}
 public long getTotalWorldTime(){return time;}
 public void markBlockForUpdate(int x,int y,int z){if(updateHook!=null)updateHook.run();}
 public List<Entity> getEntitiesWithinAABB(Class<?> type,AxisAlignedBB box){
  queries++; if(queryHook!=null)queryHook.run(); List<Entity> out=new ArrayList<Entity>(); for(Entity e:entities) if(type.isInstance(e) && e.posX>=box.a && e.posX<=box.d && e.posY>=box.b && e.posY<=box.e && e.posZ>=box.c && e.posZ<=box.f)out.add(e); return out;
 }
}
