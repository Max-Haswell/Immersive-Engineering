package blusunrize.immersiveengineering.common.entities;

import cofh.api.energy.IEnergyStorage;

/** Transient visual charge, paid once per Tesla field pulse. No world light is placed. */
public final class FluorescentTubeCharge
{
	public static final int DURATION=35;
	private int ticks;
	public boolean isActive() { return ticks>0; }
	public void tick() { if(ticks>0) ticks--; }
	public void clear() { ticks=0; }
	/** Caller verifies server side, loaded source and source identity before invoking. */
	public boolean pulse(IEnergyStorage energy,double dx,double dy,double dz,boolean lowPower)
	{
		double radius=lowPower ? 4.5 : 9.0;
		if(energy==null || !(Math.abs(dx)<=radius && Math.abs(dy)<=radius && Math.abs(dz)<=radius)
				|| energy.extractEnergy(1,true)!=1 || energy.extractEnergy(1,false)!=1) return false;
		ticks=DURATION; return true;
	}
}
