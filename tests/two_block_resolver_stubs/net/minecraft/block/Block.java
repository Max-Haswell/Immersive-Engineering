package net.minecraft.block;
import net.minecraft.world.World;import net.minecraft.entity.player.EntityPlayer;
public class Block {public int activated,lastX,lastY,lastZ,lastSide;public Runnable onActivate;public boolean activationResult=true;
 public float getPlayerRelativeBlockHardness(EntityPlayer p,World w,int x,int y,int z){return 0.25f;}
 public void dropBlockAsItem(World w,int x,int y,int z,int meta,int fortune){drops++;if(onDrop!=null)onDrop.run();}
 public int drops;public Runnable onDrop;
 public boolean onBlockActivated(World w,int x,int y,int z,EntityPlayer p,int side,float hx,float hy,float hz){activated++;lastX=x;lastY=y;lastZ=z;lastSide=side;if(onActivate!=null)onActivate.run();return activationResult;}}
