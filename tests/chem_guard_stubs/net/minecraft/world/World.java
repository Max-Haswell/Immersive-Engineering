package net.minecraft.world;
public class World {
 public boolean isRemote,loaded=true;public int height=256;
 public boolean blockExists(int x,int y,int z){return loaded;}
 public int getActualHeight(){return height;}
}
