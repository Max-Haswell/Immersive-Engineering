package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyStorage;

/** RF input and deliberate recovery are mutually exclusive. No world access. */
public final class MixerEnergyAccess
{
	private MixerEnergyAccess() {}
	public static int receive(IEnergyStorage storage, boolean export, boolean port, int amount, boolean simulate)
	{
		return storage == null || export || !port || amount <= 0 ? 0 : storage.receiveEnergy(amount, simulate);
	}
	public static int extract(IEnergyStorage storage, boolean export, boolean port, int amount, boolean simulate)
	{
		return storage == null || !export || !port || amount <= 0 ? 0 : storage.extractEnergy(Math.min(amount, 256), simulate);
	}
}
