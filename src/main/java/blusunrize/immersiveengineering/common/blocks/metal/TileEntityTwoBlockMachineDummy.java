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
    @Override public void readCustomNBT(NBTTagCompound nbt,boolean descPacket){linkStorage.read(nbt);}
    @Override public void writeCustomNBT(NBTTagCompound nbt,boolean descPacket){linkStorage.write(nbt);}
    /** Returns a validated dummy link only; it is not a permission or a reservation. */
    @Override public TwoBlockMachineLink getTwoBlockMachineLink()
    {
        World world=getWorldObj();int height=world==null?256:world.getActualHeight();
        return linkStorage.get(xCoord,yCoord,zCoord,height,true,-1);
    }
}
