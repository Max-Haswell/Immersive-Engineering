package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyContainerItem;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;

/** Reserves RF before invoking the real charge callback on a detached copy. */
public final class MixerChargeItem
{
	public static final class Result
	{
		public final ItemStack stack;
		public final int transferred;
		private Result(ItemStack stack, int transferred) { this.stack = stack; this.transferred = transferred; }
	}
	public interface Check { boolean valid(); }
	private MixerChargeItem() {}
	public static Result charge(IEnergyStorage source, ItemStack original, int maximum)
	{
		return charge(source,original,maximum,null);
	}
	/** The optional check must revalidate the source, permissions and selected slot. */
	public static Result charge(IEnergyStorage source, ItemStack original, int maximum, Check check)
	{
		if (source == null || original == null || original.stackSize != 1 || maximum <= 0 || !(original.getItem() instanceof IEnergyContainerItem)) return null;
		ItemStack snapshot = original.copy();
		int sourceBefore=source.getEnergyStored(), sourceCapacity=source.getMaxEnergyStored();
		if(sourceBefore<0 || sourceCapacity<0 || sourceBefore>sourceCapacity) return null;
		int requested=Math.min(256,maximum);
		int available=source.extractEnergy(requested,true);
		if (available <= 0 || available>requested || available>sourceBefore
				|| source.getEnergyStored()!=sourceBefore || source.getMaxEnergyStored()!=sourceCapacity) return null;
		IEnergyContainerItem item = (IEnergyContainerItem)original.getItem();
		int storedBefore=item.getEnergyStored(snapshot.copy());
		int capacityBefore=item.getMaxEnergyStored(snapshot.copy());
		if(storedBefore<0 || capacityBefore<0 || storedBefore>capacityBefore || !ItemStack.areItemStacksEqual(original,snapshot)) return null;
		int accepted = item.receiveEnergy(snapshot.copy(), available, true);
		if (accepted <= 0 || accepted > available || !ItemStack.areItemStacksEqual(original,snapshot)
				|| (check!=null && !check.valid()) || source.getEnergyStored()!=sourceBefore
				|| source.getMaxEnergyStored()!=sourceCapacity) return null;
		ItemStack result = snapshot.copy();
		// A foreign item may cause side effects even on a detached stack or throw after charging.
		// Reserve first and never refund an uncertain or partial result: losing RF is safer than duplication.
		if (source.extractEnergy(accepted, false) != accepted) return null;
		if ((long)sourceBefore-source.getEnergyStored()!=accepted || source.getMaxEnergyStored()!=sourceCapacity
				|| !ItemStack.areItemStacksEqual(original,snapshot) || (check!=null && !check.valid())) return null;
		int inserted = item.receiveEnergy(result, accepted, false);
		if (inserted <= 0 || inserted > accepted || result.stackSize != 1 || result.getItem() != original.getItem()) return null;
		int storedAfter=item.getEnergyStored(result.copy());
		int capacityAfter=item.getMaxEnergyStored(result.copy());
		if(storedAfter<0 || capacityAfter<0 || storedAfter>capacityAfter || (long)storedAfter-storedBefore!=inserted
				|| !ItemStack.areItemStacksEqual(original,snapshot) || (check!=null && !check.valid())
				|| (long)sourceBefore-source.getEnergyStored()!=accepted || source.getMaxEnergyStored()!=sourceCapacity) return null;
		return new Result(result, inserted);
	}
}
