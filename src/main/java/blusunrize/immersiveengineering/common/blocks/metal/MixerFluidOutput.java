package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraftforge.fluids.FluidStack;

/** Pull-only output selection. In normal mode only the top layer is accessible. */
public final class MixerFluidOutput
{
	private MixerFluidOutput() {}
	public static FluidStack drain(MultiFluidTank tank, FluidStack requested, boolean all, boolean execute)
	{
		if (tank == null || requested == null || requested.amount <= 0) return null;
		FluidStack top = tank.getFluid();
		if (!all && (top == null || !top.isFluidEqual(requested))) return null;
		return tank.drain(requested, execute);
	}
}
