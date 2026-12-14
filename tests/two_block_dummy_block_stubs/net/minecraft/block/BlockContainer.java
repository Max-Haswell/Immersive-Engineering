package net.minecraft.block;
import java.util.ArrayList;import net.minecraft.block.material.Material;import net.minecraft.entity.player.EntityPlayer;import net.minecraft.item.ItemStack;import net.minecraft.tileentity.TileEntity;import net.minecraft.util.AxisAlignedBB;import net.minecraft.world.*;import net.minecraftforge.common.util.ForgeDirection;
public abstract class BlockContainer extends Block {
 public float hardness,resistance;public BlockContainer(Material material){}
 public void setBlockName(String s){} public void setBlockTextureName(String s){} public void setHardness(float v){hardness=v;}public void setResistance(float v){resistance=v;}
 public abstract TileEntity createNewTileEntity(World w,int meta);
 public boolean canPlaceBlockAt(World w,int x,int y,int z){return true;}public boolean canPlaceBlockOnSide(World w,int x,int y,int z,int s){return true;}
 public int getRenderType(){return 0;}public boolean isOpaqueCube(){return true;}public boolean renderAsNormalBlock(){return true;}
 public int getMobilityFlag(){return 0;}public boolean isSideSolid(IBlockAccess w,int x,int y,int z,ForgeDirection s){return true;}
 public ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target,World w,int x,int y,int z,EntityPlayer p){return null;}
 public boolean removedByPlayer(World w,EntityPlayer p,int x,int y,int z,boolean h){return true;}public void onBlockExploded(World w,int x,int y,int z,Explosion e){}
 public ArrayList<ItemStack> getDrops(World w,int x,int y,int z,int m,int f){return new ArrayList<ItemStack>();}
 public net.minecraft.util.MovingObjectPosition collisionRayTrace(World w,int x,int y,int z,net.minecraft.util.Vec3 a,net.minecraft.util.Vec3 b){return null;}
 public AxisAlignedBB getCollisionBoundingBoxFromPool(World w,int x,int y,int z){return null;}public AxisAlignedBB getSelectedBoundingBoxFromPool(World w,int x,int y,int z){return null;}
}
