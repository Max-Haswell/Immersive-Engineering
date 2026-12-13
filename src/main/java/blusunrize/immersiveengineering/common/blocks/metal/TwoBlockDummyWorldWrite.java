package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Low-level server write for a future guarded transaction, not an item or placement API.
 * It never checks player rights, handles the master, or consumes an item.
 * A caller must authorize both positions, own a shared operation guard and treat UNCERTAIN
 * as a potentially successful write: never automatically refund or repeat the operation.
 */
public final class TwoBlockDummyWorldWrite
{
    public enum Result { REJECTED, INSTALLED, UNCERTAIN }
    public enum RollbackResult { RESTORED, NOT_OWNED, UNCERTAIN }
    public static final class Outcome
    {
        public final Result result;
        public final Receipt receipt;
        private Outcome(Result result,Receipt receipt){this.result=result;this.receipt=receipt;}
    }
    /** One-shot evidence for a successful write, not a lock or permission. */
    public static final class Receipt
    {
        private final World world;private final BlockTwoBlockMachineDummy block;
        private final TileEntityTwoBlockMachineDummy tile;private final TwoBlockMachineLink link;
        private final NBTTagCompound data;private final int x,y,z;private boolean used;
        private Receipt(World world,BlockTwoBlockMachineDummy block,TileEntityTwoBlockMachineDummy tile,
                TwoBlockMachineLink link,NBTTagCompound data,int x,int y,int z)
        {this.world=world;this.block=block;this.tile=tile;this.link=link;this.data=data;this.x=x;this.y=y;this.z=z;}
        /** A snapshot check, not a reservation or permission. */
        public boolean isCurrent()
        {
            if(used || world.isRemote)return false;
            try{return matches(world,block,x,y,z,tile) && link.samePart(tile.getTwoBlockMachineLink()) && sameData(tile,data);}
            catch(RuntimeException failure){return false;}
        }
        /** Restore only this unchanged tile; a callback can still directly mutate the world. */
        public RollbackResult rollback()
        {
            if(used || world.isRemote)return RollbackResult.NOT_OWNED;
            TwoBlockDummyFactoryCapture capture=TwoBlockDummyFactoryCapture.begin(world);
            if(capture==null)return RollbackResult.NOT_OWNED;
            used=true;boolean attempted=false;
            try
            {
                if(!matches(world,block,x,y,z,tile) || !link.samePart(tile.getTwoBlockMachineLink()) || !sameData(tile,data))
                    return RollbackResult.NOT_OWNED;
                attempted=true;
                if(!world.setBlock(x,y,z,Blocks.air,0,2) || !air(world,x,y,z))return RollbackResult.UNCERTAIN;
                return RollbackResult.RESTORED;
            }
            catch(RuntimeException failure){return attempted?RollbackResult.UNCERTAIN:RollbackResult.NOT_OWNED;}
            finally {capture.end();}
        }
    }
    private static Outcome outcome(Result result){return new Outcome(result,null);}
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
    {return installWithReceipt(world,block,link).result;}
    public static Outcome installWithReceipt(World world,BlockTwoBlockMachineDummy block,TwoBlockMachineLink link)
    {
        if(world==null || block==null || link==null || !link.isDummy() || world.isRemote)return outcome(Result.REJECTED);
        TwoBlockDummyFactoryCapture capture=TwoBlockDummyFactoryCapture.begin(world);
        if(capture==null)return outcome(Result.REJECTED);
        boolean attempted=false;
        try
        {
            TwoBlockMachineLayout.Position p=link.position();int x=p.x,y=p.y,z=p.z;
            if(!air(world,x,y,z))return outcome(Result.REJECTED);
            AxisAlignedBB bounds=AxisAlignedBB.getBoundingBox(x,y,z,(double)x+1,(double)y+1,(double)z+1);
            if(!world.checkNoEntityCollision(bounds) || !air(world,x,y,z))return outcome(Result.REJECTED);
            attempted=true;
            if(!world.setBlock(x,y,z,block,0,2))return outcome(Result.UNCERTAIN);
            if(!world.blockExists(x,y,z) || world.getBlock(x,y,z)!=block || world.getBlockMetadata(x,y,z)!=0)return outcome(Result.UNCERTAIN);
            TileEntity candidate=world.getTileEntity(x,y,z);
            if(!(candidate instanceof TileEntityTwoBlockMachineDummy) || !capture.owns((TileEntityTwoBlockMachineDummy)candidate))return outcome(Result.UNCERTAIN);
            TileEntityTwoBlockMachineDummy tile=(TileEntityTwoBlockMachineDummy)candidate;
            if(!matches(world,block,x,y,z,tile))return outcome(Result.UNCERTAIN);
            NBTTagCompound previous=new NBTTagCompound();tile.writeCustomNBT(previous,false);
            if(previous.hasKey("IETwoBlockLink"))return outcome(Result.UNCERTAIN);
            NBTTagCompound data=new NBTTagCompound();link.write(data);tile.readCustomNBT(data,false);
            if(!matches(world,block,x,y,z,tile) || !link.samePart(tile.getTwoBlockMachineLink()) || !sameData(tile,data))return outcome(Result.UNCERTAIN);
            tile.markDirty();world.markBlockForUpdate(x,y,z);
            if(!world.checkNoEntityCollision(bounds) || !matches(world,block,x,y,z,tile)
                    || !link.samePart(tile.getTwoBlockMachineLink()) || !sameData(tile,data))return outcome(Result.UNCERTAIN);
            return new Outcome(Result.INSTALLED,new Receipt(world,block,tile,link,data,x,y,z));
        }
        catch(RuntimeException failure){return outcome(attempted?Result.UNCERTAIN:Result.REJECTED);}
        finally { capture.end(); }
    }
}
