package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Passive storage for the future auxiliary part. It has no inventory, energy,
 * targeting, automatic neighbour lookup, or removal/interaction behaviour.
 * Existing prototypes do not place its block. Unknown or malformed link data is preserved.
 */
public final class TileEntityTwoBlockMachineDummy extends TileEntityIEBase implements TwoBlockMachineResolver.Part
{
    private final TwoBlockMachineLinkStorage linkStorage=new TwoBlockMachineLinkStorage();
    @Override public boolean canUpdate(){return false;}
    private void refreshBeforeRemoval()
    {
        World world=getWorldObj();
        if(world!=null && world.isRemote)refreshPartner(world,getTwoBlockMachineLink());
    }
    @Override public void invalidate(){refreshBeforeRemoval();super.invalidate();}
    @Override public void onChunkUnload(){refreshBeforeRemoval();super.onChunkUnload();}
    @Override public void readCustomNBT(NBTTagCompound nbt,boolean descPacket)
    {
        World world=getWorldObj();boolean refresh=descPacket && world!=null && world.isRemote;
        TwoBlockMachineLink before=refresh?getTwoBlockMachineLink():null;
        linkStorage.read(nbt);
        if(refresh)
        {
            TwoBlockMachineLink after=getTwoBlockMachineLink();
            if(before==null?after!=null:!before.samePart(after))
            {
                if(world.blockExists(xCoord,yCoord,zCoord))world.markBlockForUpdate(xCoord,yCoord,zCoord);
                refreshPartner(world,before);refreshPartner(world,after);
            }
        }
    }
    private void refreshPartner(World world,TwoBlockMachineLink link)
    {
        if(link==null)return;TwoBlockMachineLayout.Position p=link.partnerPosition();
        if(world.blockExists(p.x,p.y,p.z))world.markBlockForUpdate(p.x,p.y,p.z);
    }
    @Override public void writeCustomNBT(NBTTagCompound nbt,boolean descPacket){linkStorage.write(nbt);}
    /** Returns a validated dummy link only; it is not a permission or a reservation. */
    @Override public TwoBlockMachineLink getTwoBlockMachineLink()
    {
        World world=getWorldObj();int height=world==null?256:world.getActualHeight();
        return linkStorage.get(xCoord,yCoord,zCoord,height,true,-1);
    }
}
