package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.nbt.NBTTagCompound;
import cofh.api.energy.EnergyStorage;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;

public class TileEntityTeslaCoil extends TileEntityIEBase
{
	/** Storage for the prepared Tesla pulse API; this tile is not registered or operational. */
	public final EnergyStorage energyStorage = new EnergyStorage(48000);

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		energyStorage.readFromNBT(nbt);
		energyStorage.setEnergyStored(energyStorage.getEnergyStored());
	}

	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		energyStorage.writeToNBT(nbt);
	}

	public static class LightningAnimation
	{

	}
}