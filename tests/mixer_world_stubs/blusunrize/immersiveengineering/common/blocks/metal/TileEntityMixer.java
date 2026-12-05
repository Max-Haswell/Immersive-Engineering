package blusunrize.immersiveengineering.common.blocks.metal;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
public class TileEntityMixer extends TileEntity {
    public static final Block LIGHT=new Block("light"), REDSTONE=new Block("redstone"), PIPE=new Block("pipe"), SCAFFOLD=new Block("scaffold"), SHEET=new Block("sheet"), FENCE=new Block("fence"), MACHINE=new Block("machine");
    public static final int MASTER=13;
    public boolean formed,mirrored,empty=true; public int pos=-1,facing=2; public int[] offset={0,0,0};
    public void setOwner(net.minecraft.entity.player.EntityPlayer player) {}
    public boolean canAccessContainer(net.minecraft.entity.player.EntityPlayer player) { return player.edit; }
    public TileEntityMixer master() { TileEntity t=worldObj.getTileEntity(xCoord-offset[0],yCoord-offset[1],zCoord-offset[2]); return t instanceof TileEntityMixer && t!=this ? (TileEntityMixer)t : null; }
    private NBTTagCompound originalTileData;
    public void setOriginalTileData(NBTTagCompound data) { originalTileData=data==null?null:data.copy(); }
    public NBTTagCompound getOriginalTileData() { return originalTileData==null?null:originalTileData.copy(); }
    public static ItemStack getComponent(int pos) {
        MixerLayout.Part p=MixerLayout.part(pos/9-1,pos%9/3-1,pos%3-1);
        switch(p) {
            case LIGHT_ENGINEERING:return new ItemStack(LIGHT,0); case REDSTONE_ENGINEERING:return new ItemStack(REDSTONE,0);
            case PIPE:return new ItemStack(PIPE,0); case SCAFFOLDING:return new ItemStack(SCAFFOLD,0);
            case SHEET_METAL:return new ItemStack(SHEET,0); case STEEL_FENCE:return new ItemStack(FENCE,0);
            default:return null;
        }
    }
    public boolean isEmptyForDismantling() {
        TileEntity t=worldObj.getTileEntity(xCoord-offset[0],yCoord-offset[1],zCoord-offset[2]);
        return t instanceof TileEntityMixer && ((TileEntityMixer)t).formed && ((TileEntityMixer)t).empty;
    }
    public void writeToNBT(NBTTagCompound n) { n.setBoolean("formed",formed); n.setBoolean("mirrored",mirrored); n.setBoolean("empty",empty); n.setInteger("pos",pos); n.setInteger("facing",facing); n.setIntArray("offset",offset); if(originalTileData!=null) n.setTag("mixerOriginalTile",originalTileData.copy()); }
    public void readFromNBT(NBTTagCompound n) { formed=n.getBoolean("formed"); mirrored=n.getBoolean("mirrored"); empty=n.getBoolean("empty"); pos=n.getInteger("pos"); facing=n.getInteger("facing"); offset=n.getIntArray("offset"); setOriginalTileData(n.hasKey("mixerOriginalTile",10)?n.getCompoundTag("mixerOriginalTile"):null); }
}
