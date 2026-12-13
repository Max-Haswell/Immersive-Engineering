package net.minecraftforge.common.util;
import net.minecraft.world.World;import net.minecraft.block.Block;
public class BlockSnapshot {
 public final World world;public final int x,y,z;public final Block replacedBlock;
 private BlockSnapshot(World w,int x,int y,int z){world=w;this.x=x;this.y=y;this.z=z;replacedBlock=w.getBlock(x,y,z);}
 public static BlockSnapshot getBlockSnapshot(World w,int x,int y,int z){return new BlockSnapshot(w,x,y,z);}
}
