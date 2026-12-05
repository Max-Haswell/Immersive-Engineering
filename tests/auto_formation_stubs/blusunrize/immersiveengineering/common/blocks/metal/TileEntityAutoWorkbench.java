package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
public class TileEntityAutoWorkbench extends TileEntity {
 public boolean formed,mirrored; public int pos,facing; public int[] offset; private NBTTagCompound original;
 public void setOriginalTileData(NBTTagCompound tag) { original=tag==null ? null : tag.copy(); }
 public NBTTagCompound getOriginalTileData() { return original==null ? null : original.copy(); }
}
