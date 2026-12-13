package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Low-level write of an empty, UNOWNED master for a future guarded transaction.
 * This is not placement authorization: it does not set ownership, spend an item,
 * install the dummy, post placement events, or guarantee an atomic operation.
 */
public final class TwoBlockMasterWorldWrite
{
    public enum Result { REJECTED, INSTALLED, UNCERTAIN }
    public enum RollbackResult { RESTORED, NOT_OWNED, UNCERTAIN }
    public static final class Outcome
    {
        public final Result result;public final Receipt receipt;
        private Outcome(Result result,Receipt receipt){this.result=result;this.receipt=receipt;}
    }
    /** One-shot rollback evidence; external callbacks can still modify the world. */
    public static final class Receipt
    {
        private final World world;private final Block block;private final TileEntityIEBase tile;
        private final TwoBlockMachineLink link;private final NBTTagCompound data;private final int x,y,z;private boolean used;
        private Receipt(World world,Block block,TileEntityIEBase tile,TwoBlockMachineLink link,NBTTagCompound data,int x,int y,int z)
        {this.world=world;this.block=block;this.tile=tile;this.link=link;this.data=data;this.x=x;this.y=y;this.z=z;}
        /** A snapshot check, not a reservation or permission. */
        public boolean isCurrent()
        {
            if(used || world.isRemote)return false;
            try{return matches(world,block,tile,x,y,z,link) && unownedEmpty(tile) && sameData(tile,data);}
            catch(RuntimeException failure){return false;}
        }
        public RollbackResult rollback()
        {
            if(used || world.isRemote)return RollbackResult.NOT_OWNED;
            TwoBlockMasterFactoryCapture capture=TwoBlockMasterFactoryCapture.begin(world);
            if(capture==null)return RollbackResult.NOT_OWNED;
            used=true;boolean attempted=false;
            try
            {
                if(!matches(world,block,tile,x,y,z,link) || !unownedEmpty(tile) || !sameData(tile,data))return RollbackResult.NOT_OWNED;
                attempted=true;
                if(!world.setBlock(x,y,z,Blocks.air,0,2) || !air(world,x,y,z))return RollbackResult.UNCERTAIN;
                return RollbackResult.RESTORED;
            }
            catch(RuntimeException failure){return attempted?RollbackResult.UNCERTAIN:RollbackResult.NOT_OWNED;}
            finally {capture.end();}
        }
    }
    private TwoBlockMasterWorldWrite() {}
    private static Outcome outcome(Result result){return new Outcome(result,null);}
    private static boolean air(World world,int x,int y,int z)
    {return y>=0 && y<world.getActualHeight() && world.blockExists(x,y,z) && world.getBlock(x,y,z)==Blocks.air && world.getBlockMetadata(x,y,z)==0 && world.getTileEntity(x,y,z)==null;}
    private static boolean types(Block block,TileEntity tile,TwoBlockMachineLink link)
    {return link.isTurret()?block instanceof BlockGunTurretPrototype && tile instanceof TileEntityGunTurretPrototype:block instanceof BlockTeslaCoil && tile instanceof TileEntityTeslaCoil;}
    private static boolean unownedEmpty(TileEntityIEBase tile)
    {
        if(tile instanceof TileEntityGunTurretPrototype){TileEntityGunTurretPrototype t=(TileEntityGunTurretPrototype)tile;return !t.hasOwner() && t.isEmptyForRemoval();}
        if(tile instanceof TileEntityTeslaCoil){TileEntityTeslaCoil t=(TileEntityTeslaCoil)tile;return !t.hasOwner() && t.isEmptyForRemoval();}
        return false;
    }
    private static boolean matches(World world,Block block,TileEntityIEBase tile,int x,int y,int z,TwoBlockMachineLink link)
    {
        return types(block,tile,link) && world.blockExists(x,y,z) && world.getBlock(x,y,z)==block && world.getBlockMetadata(x,y,z)==0
                && world.getTileEntity(x,y,z)==tile && tile.getWorldObj()==world && !tile.isInvalid()
                && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z;
    }
    private static boolean sameData(TileEntityIEBase tile,NBTTagCompound expected)
    {NBTTagCompound actual=new NBTTagCompound();tile.writeCustomNBT(actual,false);return expected.equals(actual);}
    /** UNCERTAIN may represent a partial write: never automatically refund or retry. */
    public static Outcome install(World world,Block block,TwoBlockMachineLink link)
    {
        if(world==null || block==null || link==null || link.isDummy() || world.isRemote
                || (link.isTurret()?!(block instanceof BlockGunTurretPrototype):!(block instanceof BlockTeslaCoil)))return outcome(Result.REJECTED);
        TwoBlockMasterFactoryCapture capture=TwoBlockMasterFactoryCapture.begin(world);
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
            if(!(candidate instanceof TileEntityIEBase) || !capture.owns(candidate))return outcome(Result.UNCERTAIN);
            TileEntityIEBase tile=(TileEntityIEBase)candidate;
            if(!matches(world,block,tile,x,y,z,link) || !unownedEmpty(tile))return outcome(Result.UNCERTAIN);
            NBTTagCompound data=new NBTTagCompound();tile.writeCustomNBT(data,false);
            if(data.hasKey("IETwoBlockLink"))return outcome(Result.UNCERTAIN);
            link.write(data);tile.readCustomNBT(data,false);
            if(!matches(world,block,tile,x,y,z,link) || !unownedEmpty(tile) || !link.samePart(((TwoBlockMachinePart)tile).getTwoBlockMachineLink()) || !sameData(tile,data))return outcome(Result.UNCERTAIN);
            tile.markDirty();world.markBlockForUpdate(x,y,z);
            if(!world.checkNoEntityCollision(bounds) || !matches(world,block,tile,x,y,z,link) || !unownedEmpty(tile)
                    || !link.samePart(((TwoBlockMachinePart)tile).getTwoBlockMachineLink()) || !sameData(tile,data))return outcome(Result.UNCERTAIN);
            return new Outcome(Result.INSTALLED,new Receipt(world,block,tile,link,data,x,y,z));
        }
        catch(RuntimeException failure){return outcome(attempted?Result.UNCERTAIN:Result.REJECTED);}
        finally {capture.end();}
    }
}
