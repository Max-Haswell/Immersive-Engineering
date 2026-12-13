package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Reserved auxiliary block; no production code places it yet. It deliberately
 * cannot be obtained through drops, placed as an item, moved, exploded or mined.
 * Direct world edits/commands remain outside these protections.
 */
public final class BlockTwoBlockMachineDummy extends BlockContainer
{
    public BlockTwoBlockMachineDummy()
    {
        super(Material.iron);
        setBlockName(ImmersiveEngineering.MODID+".twoBlockMachineDummy");
        setBlockTextureName("immersiveengineering:metal_multiblockTop");
        setHardness(-1f);setResistance(6000000f);
    }
    @Override public TileEntity createNewTileEntity(World world,int meta)
    {
        TileEntityTwoBlockMachineDummy tile=new TileEntityTwoBlockMachineDummy();
        TwoBlockDummyFactoryCapture.created(world,tile);
        return tile;
    }
    @Override public boolean canPlaceBlockAt(World world,int x,int y,int z){return false;}
    @Override public boolean canPlaceBlockOnSide(World world,int x,int y,int z,int side){return false;}
    @Override public int getMobilityFlag(){return 2;}
    @Override public boolean isSideSolid(IBlockAccess world,int x,int y,int z,ForgeDirection side){return false;}
    @Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean harvest){return false;}
    @Override public void onBlockExploded(World world,int x,int y,int z,Explosion explosion){}
    @Override public ArrayList<ItemStack> getDrops(World world,int x,int y,int z,int metadata,int fortune){return new ArrayList<ItemStack>();}
    @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world,int x,int y,int z)
    {return AxisAlignedBB.getBoundingBox(x,y,z,(double)x+1,(double)y+1,(double)z+1);}
    @Override public AxisAlignedBB getSelectedBoundingBoxFromPool(World world,int x,int y,int z)
    {return AxisAlignedBB.getBoundingBox(x,y,z,(double)x+1,(double)y+1,(double)z+1);}
}
