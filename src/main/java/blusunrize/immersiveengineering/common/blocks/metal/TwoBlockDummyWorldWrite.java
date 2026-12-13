package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Low-level server write for a future guarded transaction, not an item or placement API.
 * It never checks player rights, handles the master, consumes an item or performs rollback.
 * A caller must authorize both positions, own a shared operation guard and treat UNCERTAIN
 * as a potentially successful write: never automatically refund or repeat the operation.
 */
public final class TwoBlockDummyWorldWrite
{
    public enum Result { REJECTED, INSTALLED, UNCERTAIN }
    private TwoBlockDummyWorldWrite() {}
    private static boolean air(World world,int x,int y,int z)
    {
        return y>=0 && y<world.getActualHeight() && world.blockExists(x,y,z)
                && world.getBlock(x,y,z)==Blocks.air && world.getBlockMetadata(x,y,z)==0
                && world.getTileEntity(x,y,z)==null;
    }
    private static boolean matches(World world,BlockTwoBlockMachineDummy block,int x,int y,int z,TileEntityTwoBlockMachineDummy tile)
    {
        return world.blockExists(x,y,z) && world.getBlock(x,y,z)==block && world.getBlockMetadata(x,y,z)==0
                && world.getTileEntity(x,y,z)==tile && tile.getWorldObj()==world && !tile.isInvalid()
                && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z;
    }
    private static boolean sameData(TileEntityTwoBlockMachineDummy tile,NBTTagCompound expected)
    {
        NBTTagCompound actual=new NBTTagCompound();tile.writeCustomNBT(actual,false);return expected.equals(actual);
    }
    /** A successful write is not a reservation; the caller must revalidate before continuing. */
    public static Result install(World world,BlockTwoBlockMachineDummy block,TwoBlockMachineLink link)
    {
        if(world==null || block==null || link==null || !link.isDummy() || world.isRemote)return Result.REJECTED;
        TwoBlockDummyFactoryCapture capture=TwoBlockDummyFactoryCapture.begin(world);
        if(capture==null)return Result.REJECTED;
        boolean attempted=false;
        try
        {
            TwoBlockMachineLayout.Position p=link.position();int x=p.x,y=p.y,z=p.z;
            if(!air(world,x,y,z))return Result.REJECTED;
            AxisAlignedBB bounds=AxisAlignedBB.getBoundingBox(x,y,z,(double)x+1,(double)y+1,(double)z+1);
            if(!world.checkNoEntityCollision(bounds) || !air(world,x,y,z))return Result.REJECTED;
            attempted=true;
            if(!world.setBlock(x,y,z,block,0,2))return Result.UNCERTAIN;
            if(!world.blockExists(x,y,z) || world.getBlock(x,y,z)!=block || world.getBlockMetadata(x,y,z)!=0)return Result.UNCERTAIN;
            TileEntity candidate=world.getTileEntity(x,y,z);
            if(!(candidate instanceof TileEntityTwoBlockMachineDummy) || !capture.owns((TileEntityTwoBlockMachineDummy)candidate))return Result.UNCERTAIN;
            TileEntityTwoBlockMachineDummy tile=(TileEntityTwoBlockMachineDummy)candidate;
            if(!matches(world,block,x,y,z,tile))return Result.UNCERTAIN;
            NBTTagCompound previous=new NBTTagCompound();tile.writeCustomNBT(previous,false);
            if(previous.hasKey("IETwoBlockLink"))return Result.UNCERTAIN;
            NBTTagCompound data=new NBTTagCompound();link.write(data);tile.readCustomNBT(data,false);
            if(!matches(world,block,x,y,z,tile) || !link.samePart(tile.getTwoBlockMachineLink()) || !sameData(tile,data))return Result.UNCERTAIN;
            tile.markDirty();world.markBlockForUpdate(x,y,z);
            if(!world.checkNoEntityCollision(bounds) || !matches(world,block,x,y,z,tile)
                    || !link.samePart(tile.getTwoBlockMachineLink()) || !sameData(tile,data))return Result.UNCERTAIN;
            return Result.INSTALLED;
        }
        catch(RuntimeException failure){return attempted?Result.UNCERTAIN:Result.REJECTED;}
        finally { capture.end(); }
    }
}
