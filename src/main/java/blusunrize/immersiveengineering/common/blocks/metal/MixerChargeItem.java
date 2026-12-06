package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyContainerItem;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;

/** Charges a detached copy; the caller replaces the player's stack only after a successful debit. */
public final class MixerChargeItem
{
	public static final class Result
	{
		public final ItemStack stack;
		public final int transferred;
		private Result(ItemStack stack, int transferred) { this.stack = stack; this.transferred = transferred; }
	}
	private MixerChargeItem() {}
	public static Result charge(IEnergyStorage source, ItemStack original, int maximum)
	{
		if (source == null || original == null || original.stackSize != 1 || maximum <= 0 || !(original.getItem() instanceof IEnergyContainerItem)) return null;
		int available = Math.min(Math.min(256, maximum), source.extractEnergy(Math.min(256, maximum), true));
		if (available <= 0) return null;
		IEnergyContainerItem item = (IEnergyContainerItem)original.getItem();
		int accepted = item.receiveEnergy(original.copy(), available, true);
		if (accepted <= 0 || accepted > available) return null;
		ItemStack result = original.copy();
		int inserted = item.receiveEnergy(result, accepted, false);
		if (inserted <= 0 || inserted > accepted || result.stackSize != 1 || result.getItem() != original.getItem()
				|| source.extractEnergy(inserted, false) != inserted) return null;
		return new Result(result, inserted);
	}
}
