package net.minecraft.block;
import java.util.ArrayList;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.Explosion;
public abstract class BlockContainer extends Block {
 public BlockContainer(Material material) { super("container"); }
 public void setBlockTextureName(String n) {} public void setBlockName(String n) {} public void setHardness(float h) {} public void setResistance(float r) {}
 public abstract TileEntity createNewTileEntity(World w,int m);
 public int getRenderType(){return 0;} public boolean isOpaqueCube(){return true;} public boolean renderAsNormalBlock(){return true;} public int getMobilityFlag(){return 0;}
 public ArrayList<ItemStack> getDrops(World w,int x,int y,int z,int m,int f){return new ArrayList<ItemStack>();}
 public boolean removedByPlayer(World w,EntityPlayer p,int x,int y,int z,boolean h){w.remove(x,y,z);return true;}
 public void onBlockExploded(World w,int x,int y,int z,Explosion e){w.remove(x,y,z);}
 public boolean onBlockActivated(World w,int x,int y,int z,EntityPlayer p,int side,float hx,float hy,float hz){return false;}
}
