package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Read-only pair lookup for a future two-part machine. Never intentionally loads a chunk. */
public final class TwoBlockMachineResolver
{
    /** Implementations must expose an immutable link with a side-effect-free getter; null means unlinked. */
    public interface Part extends TwoBlockMachinePart {}
    private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<Boolean>();
    private TwoBlockMachineResolver() {}
    private static boolean at(World world,Block block,TileEntity tile,int x,int y,int z)
    {
        return tile!=null && tile instanceof TwoBlockMachinePart && tile.getWorldObj()==world && !tile.isInvalid()
                && tile.xCoord==x && tile.yCoord==y && tile.zCoord==z
                && y>=0 && y<world.getActualHeight() && world.blockExists(x,y,z)
                && world.getBlock(x,y,z)==block && world.getTileEntity(x,y,z)==tile;
    }
    private static boolean positionIs(TwoBlockMachineLink link,int x,int y,int z)
    {
        if(link==null)return false;
        TwoBlockMachineLayout.Position p=link.position();
        return p.x==x && p.y==y && p.z==z;
    }
    /**
     * Returns the other tile only if both currently loaded parts have matching links.
     * Null also covers unloaded, legacy, corrupt and changed parts. Never use this as
     * authorization or a reservation: revalidate immediately before each operation.
     * Third-party callbacks and direct world mutation cannot be made atomic here.
     */
    public static TileEntity partner(World world,Block block,TileEntity source)
    {return partner(world,block,block,source);}
    /** Source and partner may have different block types; callers must supply both expected identities. */
    public static TileEntity partner(World world,Block sourceBlock,Block partnerBlock,TileEntity source)
    {
        if(world==null || sourceBlock==null || partnerBlock==null || source==null || Boolean.TRUE.equals(ACTIVE.get()))return null;
        ACTIVE.set(Boolean.TRUE);
        try
        {
            int x=source.xCoord,y=source.yCoord,z=source.zCoord;
            if(!at(world,sourceBlock,source,x,y,z))return null;
            TwoBlockMachineLink first=((TwoBlockMachinePart)source).getTwoBlockMachineLink();
            if(!positionIs(first,x,y,z) || !at(world,sourceBlock,source,x,y,z))return null;
            TwoBlockMachineLayout.Position p=first.partnerPosition();
            // Test loadedness before either block or tile lookup; do not guess a pair.
            if(p.y<0 || p.y>=world.getActualHeight() || !world.blockExists(p.x,p.y,p.z))return null;
            TileEntity other=world.getTileEntity(p.x,p.y,p.z);
            if(!at(world,partnerBlock,other,p.x,p.y,p.z))return null;
            TwoBlockMachineLink second=((TwoBlockMachinePart)other).getTwoBlockMachineLink();
            if(!positionIs(second,p.x,p.y,p.z) || !first.matchesPartner(second))return null;
            if(!at(world,sourceBlock,source,x,y,z) || !at(world,partnerBlock,other,p.x,p.y,p.z))return null;
            // Part implementations are callbacks: verify both links again and then
            // check both tile identities/positions after the last callback.
            TwoBlockMachineLink firstNow=((TwoBlockMachinePart)source).getTwoBlockMachineLink();
            TwoBlockMachineLink secondNow=((TwoBlockMachinePart)other).getTwoBlockMachineLink();
            if(!first.samePart(firstNow) || !second.samePart(secondNow) || !firstNow.matchesPartner(secondNow))return null;
            if(!at(world,sourceBlock,source,x,y,z) || !at(world,partnerBlock,other,p.x,p.y,p.z))return null;
            return other;
        }
        catch(RuntimeException failure) { return null; }
        finally { ACTIVE.remove(); }
    }
}
