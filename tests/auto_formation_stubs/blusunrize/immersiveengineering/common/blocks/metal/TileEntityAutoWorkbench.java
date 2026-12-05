package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
public class TileEntityAutoWorkbench extends TileEntity {
 public boolean formed,mirrored,empty=true; public int pos,facing; public int[] offset; private NBTTagCompound original;
 public void setOriginalTileData(NBTTagCompound tag) { original=tag==null ? null : tag.copy(); }
 public NBTTagCompound getOriginalTileData() { return original==null ? null : original.copy(); }
 public boolean isEmptyForDismantling() {
  if(!formed || offset==null || worldObj==null) return false;
  TileEntity t=worldObj.getTileEntity(xCoord-offset[0],yCoord-offset[1],zCoord-offset[2]);
  return t instanceof TileEntityAutoWorkbench && ((TileEntityAutoWorkbench)t).formed && ((TileEntityAutoWorkbench)t).empty;
 }
 public void writeToNBT(NBTTagCompound n) {
  n.setBoolean("formed",formed);n.setBoolean("mirrored",mirrored);n.setBoolean("empty",empty);n.setInteger("pos",pos);n.setInteger("facing",facing);n.setIntArray("offset",offset);
  if(original!=null)n.setTag("original",original.copy());
 }
 public void readFromNBT(NBTTagCompound n) {
  formed=n.getBoolean("formed");mirrored=n.getBoolean("mirrored");empty=n.getBoolean("empty");pos=n.getInteger("pos");facing=n.getInteger("facing");offset=n.getIntArray("offset");
  original=n.hasKey("original",10)?n.getCompoundTag("original").copy():null;
 }
}
