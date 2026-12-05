package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public class TileEntityFluidPipe extends TileEntity {
    public ItemStack scaffoldCovering; public int colour=0xffffff, extra=0; public int[] sideConfig={0,0,0,0,0,0};
    public void writeToNBT(NBTTagCompound tag) { tag.setInteger("colour",colour); tag.setIntArray("sides",sideConfig); tag.setInteger("extra",extra); }
    public void readFromNBT(NBTTagCompound tag) { colour=tag.getInteger("colour"); sideConfig=tag.getIntArray("sides"); extra=tag.getInteger("extra"); }
}
