package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

/** Legacy API: caller must reserve the source before invoking; do not refund after an uncertain write. */
@Deprecated
public final class ClocheInventoryTransfer
{
	private ClocheInventoryTransfer() {}
	public static int insert(IInventory target, ItemStack source, int maximum, int side)
	{
		if (target == null || source == null || maximum <= 0 || source.stackSize <= 0) return 0;
		int remaining = Math.min(maximum, source.stackSize), initial = remaining;
		int[] slots;
		ISidedInventory sided = target instanceof ISidedInventory ? (ISidedInventory)target : null;
		if (sided != null) slots = sided.getAccessibleSlotsFromSide(side);
		else
		{
			slots = new int[target.getSizeInventory()];
			for (int i = 0; i < slots.length; i++) slots[i] = i;
		}
		if (slots == null) return 0;
		// Fill matching stacks first, then empty slots.
		for (int pass = 0; pass < 2 && remaining > 0; pass++)
			for (int slot : slots)
			{
				if (remaining <= 0) break;
				if (slot < 0 || slot >= target.getSizeInventory()) continue;
				ItemStack existing = target.getStackInSlot(slot);
				if ((pass == 0 && existing == null) || (pass == 1 && existing != null)) continue;
				if (existing != null && (!existing.isItemEqual(source) || !ItemStack.areItemStackTagsEqual(existing, source))) continue;
				ItemStack probe = source.copy(); probe.stackSize = Math.min(remaining, probe.getMaxStackSize());
				if (!target.isItemValidForSlot(slot, probe) || (sided != null && !sided.canInsertItem(slot, probe, side))) continue;
				int limit = Math.min(target.getInventoryStackLimit(), source.getMaxStackSize());
				if (existing != null) limit = Math.min(limit, existing.getMaxStackSize());
				int count = Math.min(remaining, Math.max(0, limit - (existing == null ? 0 : existing.stackSize)));
				if (count <= 0) continue;
				ItemStack replacement = existing == null ? source.copy() : existing.copy();
				replacement.stackSize = (existing == null ? 0 : existing.stackSize) + count;
				target.setInventorySlotContents(slot, replacement);
				remaining -= count;
			}
		if (remaining != initial) target.markDirty();
		return initial - remaining;
	}
}
