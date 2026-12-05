package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

/** Unregistered prototype: emits only non-damaging pulses to permitted fluorescent tubes. */
public class TileEntityTeslaCoil extends TileEntityIEBase implements IEnergyReceiver
{
	public final EnergyStorage energyStorage=new EnergyStorage(48000,256,48000);
	private final Protection.TileOwner owner=new Protection.TileOwner(this);
	private boolean lowPower,emitting;
	public void setOwner(EntityPlayer player) { owner.setRealPlayer(player); markDirty(); }
	public boolean hasOwner() { return owner.hasOwner(); }
	public boolean isLowPower() { return lowPower; }
	/** Called by the receiving tube as well as the scanner; never load a chunk. */
	public boolean canActivate(EntityFluorescentTube tube,boolean pulseLowPower)
	{
		if(worldObj==null || worldObj.isRemote || !owner.hasOwner() || tube==null || tube.isDead || tube.worldObj!=worldObj
				|| pulseLowPower!=lowPower || !worldObj.blockExists(xCoord,yCoord,zCoord)
				|| worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this || !worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord)
				|| energyStorage.getEnergyStored()<1) return false;
		double radius=lowPower ? 4.5 : 9.0;
		if(!(Math.abs(tube.posX-(xCoord+.5))<=radius && Math.abs(tube.posY-(yCoord+.5))<=radius
				&& Math.abs(tube.posZ-(zCoord+.5))<=radius)) return false;
		int x=MathHelper.floor_double(tube.posX), y=MathHelper.floor_double(tube.posY), z=MathHelper.floor_double(tube.posZ);
		return worldObj.blockExists(x,y,z) && owner.canInteract(null,xCoord,yCoord,zCoord,1)
				&& owner.canInteract(null,x,y,z,1) && owner.canDamage(tube);
	}
	/** Require all chunks touched by the scan to be loaded; do not trigger chunk loading. */
	private boolean scanChunksLoaded(int radius)
	{
		int minX=(xCoord-radius)>>4,maxX=(xCoord+radius)>>4, minZ=(zCoord-radius)>>4,maxZ=(zCoord+radius)>>4;
		for(int x=minX;x<=maxX;x++) for(int z=minZ;z<=maxZ;z++)
			if(!worldObj.blockExists(x<<4,yCoord,z<<4)) return false;
		return true;
	}
	@Override public void updateEntity()
	{
		if(worldObj==null || worldObj.isRemote || emitting || !owner.hasOwner() || energyStorage.getEnergyStored()<1
				|| !worldObj.blockExists(xCoord,yCoord,zCoord) || worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this
				|| !worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord)
				|| (worldObj.getTotalWorldTime()&31)!=((xCoord^zCoord)&31)) return;
		int radius=lowPower ? 5 : 9;
		if(!scanChunksLoaded(radius) || !owner.canInteract(null,xCoord,yCoord,zCoord,1)) return;
		AxisAlignedBB box=AxisAlignedBB.getBoundingBox(xCoord+.5-radius,yCoord+.5-radius,zCoord+.5-radius,
				xCoord+.5+radius,yCoord+.5+radius,zCoord+.5+radius);
		List<?> targets=worldObj.getEntitiesWithinAABB(EntityFluorescentTube.class,box);
		emitting=true;
		try
		{
			int scanned=0;
			for(Object target:targets)
			{
				if(++scanned>64 || energyStorage.getEnergyStored()<1) break;
				if(target instanceof EntityFluorescentTube && canActivate((EntityFluorescentTube)target,lowPower))
					((EntityFluorescentTube)target).onHit(this,lowPower);
			}
		}
		finally { emitting=false; }
	}
	@Override public boolean canConnectEnergy(ForgeDirection from) { return from!=null && from!=ForgeDirection.UNKNOWN; }
	@Override public int receiveEnergy(ForgeDirection from,int amount,boolean simulate)
	{
		if(worldObj==null || worldObj.isRemote || !canConnectEnergy(from) || amount<=0) return 0;
		int accepted=energyStorage.receiveEnergy(amount,simulate); if(!simulate && accepted>0) markDirty(); return accepted;
	}
	@Override public int getEnergyStored(ForgeDirection from) { return energyStorage.getEnergyStored(); }
	@Override public int getMaxEnergyStored(ForgeDirection from) { return energyStorage.getMaxEnergyStored(); }
	@Override public void readCustomNBT(NBTTagCompound nbt,boolean descPacket)
	{
		energyStorage.readFromNBT(nbt); energyStorage.setEnergyStored(energyStorage.getEnergyStored()); lowPower=nbt.getBoolean("lowPower");
		if(!descPacket) owner.readFromNBT(nbt.getCompoundTag("teslaOwner"));
	}
	@Override public void writeCustomNBT(NBTTagCompound nbt,boolean descPacket)
	{
		energyStorage.writeToNBT(nbt); nbt.setBoolean("lowPower",lowPower);
		if(!descPacket) { NBTTagCompound tag=new NBTTagCompound(); owner.writeToNBT(tag); nbt.setTag("teslaOwner",tag); }
	}
	public static class LightningAnimation {}
}
