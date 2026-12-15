package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraftforge.fluids.FluidStack;

/** Bounded, per-layer transfer. The caller is responsible for permissions and reentrancy. */
public final class MixerActiveFluidOutput
{
	public interface Receiver { int fill(FluidStack stack, boolean execute); }
	/** Called after simulated acceptance and immediately before draining the source. */
	public interface GuardedReceiver extends Receiver { boolean valid(); }
	private static boolean sameLayers(java.util.List<FluidStack> before,java.util.List<FluidStack> after)
	{
		if(before.size()!=after.size()) return false;
		for(int i=0;i<before.size();i++)
			if(before.get(i).amount!=after.get(i).amount || !before.get(i).isFluidEqual(after.get(i))) return false;
		return true;
	}
	private MixerActiveFluidOutput() {}
	public static int transfer(MultiFluidTank tank, Receiver receiver, int limit)
	{ return transfer(tank,receiver,limit,true); }
	/** When all is false, offer only the current top layer, never fall back to lower layers. */
	public static int transfer(MultiFluidTank tank, Receiver receiver, int limit, boolean all)
	{
		if (tank == null || receiver == null || limit <= 0) return 0;
		java.util.List<FluidStack> layers=tank.getFluids();
		if(!all && !layers.isEmpty()) layers=java.util.Collections.singletonList(layers.get(layers.size()-1));
		int total = 0;
		for (FluidStack layer : layers)
		{
			int offer = Math.min(layer.amount, limit-total);
			if (offer <= 0) break;
			FluidStack request = layer.copy(); request.amount = offer;
			java.util.List<FluidStack> beforeSimulation=tank.getFluids();
			// Check before even simulating: a previous layer's callback may have
			// invalidated the target, machine or permissions.
			if(receiver instanceof GuardedReceiver && !((GuardedReceiver)receiver).valid()) break;
			if(!sameLayers(beforeSimulation,tank.getFluids())) break;
			int simulated = receiver.fill(request.copy(), false);
			if (!sameLayers(beforeSimulation,tank.getFluids())) break;
			// A receiver claiming an impossible amount is unreliable; don't debit
			// any layer or continue to another layer based on that answer.
			if (simulated<0 || simulated>offer) break;
			if (simulated == 0) continue;
			if (receiver instanceof GuardedReceiver && !((GuardedReceiver)receiver).valid()) break;
			if (!sameLayers(beforeSimulation,tank.getFluids())) break;
			request.amount = simulated;
			int index = 0;
			for (FluidStack current : tank.getFluids()) { if (current.isFluidEqual(request)) break; index++; }
			FluidStack removed = tank.drain(request, true);
			if (removed == null) continue;
			// An exceptional receiver may already have inserted the fluid. Do not refund
			// an uncertain transfer, which could duplicate contents across machines.
			int accepted = removed.amount;
			java.util.List<FluidStack> afterDrain=tank.getFluids();
			boolean unchanged; boolean invalidReport=false;
			try {
				int reported=receiver.fill(removed.copy(), true);
				// An out-of-range report is not evidence that nothing was inserted.
				// Keep the debit and stop rather than refunding an uncertain transfer.
				if(reported<0 || reported>removed.amount) invalidReport=true;
				else accepted=reported;
			}
			finally
			{
				unchanged=sameLayers(afterDrain,tank.getFluids());
				if (unchanged && accepted < removed.amount)
				{
					FluidStack remainder = removed.copy(); remainder.amount -= accepted; tank.restoreAt(remainder, index);
				}
			}
			total += accepted;
			if(!unchanged || invalidReport) break;
		}
		return total;
	}
}
