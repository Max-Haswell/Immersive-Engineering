package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.block.Block;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Reserved auxiliary block; no production code places it yet. It deliberately
 * cannot be obtained through drops, placed as an item, moved, exploded or mined.
 * Interaction is delegated only to a validated, authorized linked master.
 * Direct world edits/commands remain outside these protections.
 */
public final class BlockTwoBlockMachineDummy extends BlockContainer
{
    /** Set only by the client proxy; the server does not load client renderer classes. */
    public static int clientRenderId=0;
    @Override public int getRenderType(){return clientRenderId;}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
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
    @Override public boolean onBlockActivated(World world,int x,int y,int z,EntityPlayer player,int side,float hx,float hy,float hz)
    {return TwoBlockDummyInteraction.activate(world,this,x,y,z,player,side,hx,hy,hz);}
    @Override public float getPlayerRelativeBlockHardness(EntityPlayer player,World world,int x,int y,int z)
    {return TwoBlockPlayerRemoval.hardness(world,x,y,z,player);}
    /** Creative pick-block returns the actual machine, never the hidden technical item. */
    @Override public ItemStack getPickBlock(MovingObjectPosition target,World world,int x,int y,int z,EntityPlayer player)
    {
        if(world==null || !world.blockExists(x,y,z) || world.getBlock(x,y,z)!=this)return null;
        try
        {
            TileEntity tile=world.getTileEntity(x,y,z);
            if(!(tile instanceof TileEntityTwoBlockMachineDummy))return null;
            TwoBlockMachineLink link=((TileEntityTwoBlockMachineDummy)tile).getTwoBlockMachineLink();
            if(link==null || !link.isDummy())return null;
            Block base=link.isTurret()?IEContent.blockGunTurretPrototype:IEContent.blockTeslaCoilPrototype;
            if(base==null || TwoBlockMachineResolver.partner(world,this,base,tile)==null)return null;
            return new ItemStack(base,1,0);
        }
        catch(RuntimeException failure){return null;}
    }
    @Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean harvest)
    {return TwoBlockPlayerRemoval.remove(world,player,x,y,z,harvest);}
    @Override public void onBlockExploded(World world,int x,int y,int z,Explosion explosion){}
    @Override public ArrayList<ItemStack> getDrops(World world,int x,int y,int z,int metadata,int fortune){return new ArrayList<ItemStack>();}
    /** A missing, unloaded or invalid link retains the conservative full cube. */
    private AxisAlignedBB bounds(World world,int x,int y,int z)
    {
        try
        {
            if(world!=null && y>=0 && y<world.getActualHeight() && world.blockExists(x,y,z)
                    && world.getBlock(x,y,z)==this)
            {
                TileEntity tile=world.getTileEntity(x,y,z);
                if(tile instanceof TileEntityTwoBlockMachineDummy && !tile.isInvalid() && tile.getWorldObj()==world
                        && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z)
                {
                    TwoBlockMachineLink link=((TileEntityTwoBlockMachineDummy)tile).getTwoBlockMachineLink();
                    if(link!=null && link.isDummy() && world.blockExists(x,y,z)
                            && world.getBlock(x,y,z)==this && world.getTileEntity(x,y,z)==tile)
                    {
                        float[] b=link.dummyBounds();
                        return AxisAlignedBB.getBoundingBox(x+(double)b[0],y+(double)b[1],z+(double)b[2],
                                x+(double)b[3],y+(double)b[4],z+(double)b[5]);
                    }
                }
            }
        }
        catch(RuntimeException failure) { /* Fail closed for corrupt or unavailable tile data. */ }
        return AxisAlignedBB.getBoundingBox(x,y,z,(double)x+1,(double)y+1,(double)z+1);
    }
    @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world,int x,int y,int z)
    {return bounds(world,x,y,z);}
    @Override public AxisAlignedBB getSelectedBoundingBoxFromPool(World world,int x,int y,int z)
    {return bounds(world,x,y,z);}
    /** Ray selection follows the same per-part box as collision, without mutating shared block bounds. */
    @Override public MovingObjectPosition collisionRayTrace(World world,int x,int y,int z,Vec3 start,Vec3 end)
    {
        if(start==null || end==null)return null;
        MovingObjectPosition hit=bounds(world,x,y,z).calculateIntercept(start,end);
        return hit==null || hit.hitVec==null?null:new MovingObjectPosition(x,y,z,hit.sideHit,hit.hitVec);
    }
}
