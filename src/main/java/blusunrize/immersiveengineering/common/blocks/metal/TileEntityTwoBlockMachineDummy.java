package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Passive storage for the future auxiliary part. It has no inventory, energy,
 * targeting, automatic neighbour lookup, or removal/interaction behaviour.
 * No current block creates it. Unknown or malformed link data is preserved.
 */
public final class TileEntityTwoBlockMachineDummy extends TileEntityIEBase implements TwoBlockMachineResolver.Part
{
    private static final String LINK="IETwoBlockLink";
    private NBTBase rawLink;
    @Override public boolean canUpdate(){return false;}
    @Override public void readCustomNBT(NBTTagCompound nbt,boolean descPacket)
    {
        NBTBase value=nbt==null?null:nbt.getTag(LINK);
        rawLink=value==null?null:value.copy();
    }
    @Override public void writeCustomNBT(NBTTagCompound nbt,boolean descPacket)
    {
        if(rawLink==null)nbt.removeTag(LINK);
        else nbt.setTag(LINK,rawLink.copy());
    }
    /** Returns a validated dummy link only; it is not a permission or a reservation. */
    @Override public TwoBlockMachineLink getTwoBlockMachineLink()
    {
        if(rawLink==null)return null;
        NBTTagCompound tag=new NBTTagCompound();tag.setTag(LINK,rawLink.copy());
        World world=getWorldObj();int height=world==null?256:world.getActualHeight();
        TwoBlockMachineLink.ReadResult parsed=TwoBlockMachineLink.read(tag,xCoord,yCoord,zCoord,height);
        return parsed.state==TwoBlockMachineLink.State.LINKED && parsed.link.isDummy()?parsed.link:null;
    }
}
