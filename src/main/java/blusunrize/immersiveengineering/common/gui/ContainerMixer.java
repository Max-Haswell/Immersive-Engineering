/* Based on the mixer container in Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class ContainerMixer extends Container
{
	private final TileEntityMixer tile;
	private int lastEnergy = -1, lastProgress = -1, lastEnergyExport = -1, lastOutputAllFluids = -1, lastRedstone = -1;
	public ContainerMixer(InventoryPlayer player, TileEntityMixer tile)
	{
		this.tile = tile;
		for (int i = 0; i < 8; i++) addSlotToContainer(new Slot(tile, i, 7 + i%2*21, 7 + i/2*18));
		for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
			addSlotToContainer(new Slot(player, col + row*9 + 9, 8 + col*18, 86 + row*18));
		for (int col = 0; col < 9; col++) addSlotToContainer(new Slot(player, col, 8 + col*18, 144));
	}
	@Override public boolean canInteractWith(EntityPlayer player) { return tile.canAccessContainer(player); }
	@Override public boolean enchantItem(EntityPlayer player, int button)
	{
		if (player == null || player.openContainer != this) return false;
		if (button == 5) return tile.toggleRedstoneInverted(player);
		if (!canInteractWith(player)) return false;
		if (button == 0) return tile.toggleEnergyExport(player);
		if (button == 1) return tile.toggleOutputAllFluids(player);
		if (button == 2) return tile.chargeHeldItem(player);
		if (button == 3) return tile.emptyHeldPotion(player);
		return button == 4 && tile.fillHeldPotion(player);
	}
	private boolean canChangeInventory(EntityPlayer player)
	{
		return player != null && player.openContainer == this && tile.canModifyInventory(player) && player.openContainer == this;
	}
	@Override public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player)
	{
		if (!canChangeInventory(player)) return null;
		return super.slotClick(slot, button, mode, player);
	}
	@Override public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		if (!canChangeInventory(player) || index < 0 || index >= inventorySlots.size()) return null;
		Slot slot = (Slot)inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) return null;
		ItemStack stack = slot.getStack(), original = stack.copy();
		if (index < 8 ? !mergeItemStack(stack, 8, 44, true) : !mergeItemStack(stack, 0, 8, false)) return null;
		if (stack.stackSize == 0) slot.putStack(null); else slot.onSlotChanged();
		if (stack.stackSize == original.stackSize) return null;
		slot.onPickupFromSlot(player, stack); return original;
	}
	@Override public void addCraftingToCrafters(ICrafting crafter)
	{
		super.addCraftingToCrafters(crafter);
		crafter.sendProgressBarUpdate(this, 0, tile.getStoredEnergy());
		crafter.sendProgressBarUpdate(this, 1, tile.getDisplayProgress());
		crafter.sendProgressBarUpdate(this, 2, tile.isEnergyExport() ? 1 : 0);
		crafter.sendProgressBarUpdate(this, 3, tile.isOutputAllFluids() ? 1 : 0);
		crafter.sendProgressBarUpdate(this, 4, tile.isRedstoneInverted() ? 1 : 0);
	}
	@Override public void detectAndSendChanges()
	{
		super.detectAndSendChanges();
		int energy = tile.getStoredEnergy(), progress = tile.getDisplayProgress(), energyExport = tile.isEnergyExport() ? 1 : 0;
		int outputAll = tile.isOutputAllFluids() ? 1 : 0, redstone=tile.isRedstoneInverted() ? 1 : 0;
		for (Object value : crafters)
		{
			ICrafting crafter = (ICrafting)value;
			if (redstone != lastRedstone) crafter.sendProgressBarUpdate(this, 4, redstone);
			if (energy != lastEnergy) crafter.sendProgressBarUpdate(this, 0, energy);
			if (progress != lastProgress) crafter.sendProgressBarUpdate(this, 1, progress);
			if (energyExport != lastEnergyExport) crafter.sendProgressBarUpdate(this, 2, energyExport);
			if (outputAll != lastOutputAllFluids) crafter.sendProgressBarUpdate(this, 3, outputAll);
		}
		lastEnergy = energy; lastProgress = progress; lastEnergyExport = energyExport; lastOutputAllFluids = outputAll; lastRedstone=redstone;
	}
	@Override public void updateProgressBar(int id, int value)
	{
		if (id == 0) tile.setClientEnergy(value);
		else if (id == 1) tile.setClientProgress(value);
		else if (id == 2) tile.setClientEnergyExport(value == 1);
		else if (id == 3) tile.setClientOutputAllFluids(value == 1);
		else if (id == 4) tile.setClientRedstoneInverted(value == 1);
	}
}
