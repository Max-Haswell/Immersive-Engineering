package blusunrize.immersiveengineering.common.items;

/** Bounds and selection for an inventory-only shield swap. */
public final class ShieldMagnetRules
{
	private ShieldMagnetRules() {}
	/** Return a different inventory slot, or -1 if no safe switch can be made. */
	public static int destination(int selected, boolean holdingShield, boolean magnetic, int savedSlot, boolean[] magnets)
	{
		if (selected < 0 || selected >= 9 || magnets == null || magnets.length != 36) return -1;
		if (holdingShield) return magnetic && savedSlot >= 0 && savedSlot < 36 && savedSlot != selected ? savedSlot : -1;
		for (int slot = 0; slot < 36; slot++) if (slot != selected && magnets[slot]) return slot;
		return -1;
	}
}
