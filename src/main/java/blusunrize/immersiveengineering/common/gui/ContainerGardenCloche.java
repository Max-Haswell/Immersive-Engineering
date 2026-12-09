package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class ContainerGardenCloche extends Container
{
	private final TileEntityGardenCloche tile;
	private int lastProgress = -1, lastEnergy = -1, lastWater = -1, lastFertilizer = -1, lastCapacity = -1, lastRedstone = -1, lastOutput = -1;
	public ContainerGardenCloche(InventoryPlayer player, final TileEntityGardenCloche tile)
	{
		this.tile = tile;
		final int[] xs = {62, 62, 8}, ys = {54, 34, 59};
		for (int i = 0; i < 3; i++)
		{
			final int index = i;
			addSlotToContainer(new Slot(tile, i, xs[i], ys[i]) {
				@Override public boolean isItemValid(ItemStack item) { return tile.isItemValidForSlot(index, item); }
				@Override public int getSlotStackLimit() { return index<2 ? 1 : 64; }
			});
		}
		for (int i = 0; i < 4; i++)
			addSlotToContainer(new IESlot.Output(this, tile, 3 + i, 116 + i % 2 * 18, 34 + i / 2 * 18));
		for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
			addSlotToContainer(new Slot(player, col + row * 9 + 9, 8 + col * 18, 85 + row * 18));
		for (int col = 0; col < 9; col++) addSlotToContainer(new Slot(player, col, 8 + col * 18, 143));
	}
	@Override public boolean canInteractWith(EntityPlayer player) { return tile.canAccessContainer(player); }
	@Override public boolean enchantItem(EntityPlayer player,int button)
	{
		if(player==null || player.openContainer!=this) return false;
		if(button==0) return tile.toggleRedstoneInverted(player);
		return button==1 && tile.toggleAutoOutput(player);
	}
	private boolean canChangeInventory(EntityPlayer player)
	{ return player!=null && player.openContainer==this && tile.canModifyInventoryForPlayer(player) && player.openContainer==this; }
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
		ItemStack original = slot.getStack(), copy = original.copy();
		if (index < 7)
		{
			if (!mergeItemStack(original, 7, 43, true)) return null;
		}
		else
		{
			boolean moved = false;
			for (int i = 0; i < 3; i++)
			{
				if (!tile.isItemValidForSlot(i, original)) continue;
				if (i<2)
				{
					// 1.7 mergeItemStack does not reliably honour slot-specific limits.
					Slot target=(Slot)inventorySlots.get(i);
					if (target.getHasStack() || original.stackSize<=0) continue;
					ItemStack single=original.copy(); single.stackSize=1;
					target.putStack(single); original.stackSize--; moved=true; break;
				}
				if (mergeItemStack(original, i, i + 1, false)) { moved = true; break; }
			}
			if (!moved) return null;
		}
		if (original.stackSize == 0) slot.putStack(null); else slot.onSlotChanged();
		if (original.stackSize == copy.stackSize) return null;
		slot.onPickupFromSlot(player, original);
		return copy;
	}
	@Override public void addCraftingToCrafters(ICrafting crafter)
	{
		super.addCraftingToCrafters(crafter);
		crafter.sendProgressBarUpdate(this, 0, tile.getProgress());
		crafter.sendProgressBarUpdate(this, 1, tile.getEnergy());
		crafter.sendProgressBarUpdate(this, 2, tile.getWater());
		crafter.sendProgressBarUpdate(this, 4, tile.getFertilizerCapacity());
		crafter.sendProgressBarUpdate(this, 3, tile.getFertilizerTicks());
		crafter.sendProgressBarUpdate(this, 5, tile.isRedstoneInverted() ? 1 : 0);
		crafter.sendProgressBarUpdate(this, 6, tile.isAutoOutputEnabled() ? 1 : 0);
	}
	@Override public void detectAndSendChanges()
	{
		super.detectAndSendChanges();
		int progress = tile.getProgress(), energy = tile.getEnergy(), water = tile.getWater(), fertilizer = tile.getFertilizerTicks(), capacity = tile.getFertilizerCapacity();
		int redstone=tile.isRedstoneInverted() ? 1 : 0, output=tile.isAutoOutputEnabled() ? 1 : 0;
		for (Object value : crafters)
		{
			ICrafting crafter = (ICrafting)value;
			if (redstone != lastRedstone) crafter.sendProgressBarUpdate(this, 5, redstone);
			if (output != lastOutput) crafter.sendProgressBarUpdate(this, 6, output);
			if (progress != lastProgress) crafter.sendProgressBarUpdate(this, 0, progress);
			if (energy != lastEnergy) crafter.sendProgressBarUpdate(this, 1, energy);
			if (water != lastWater) crafter.sendProgressBarUpdate(this, 2, water);
			if (capacity != lastCapacity) crafter.sendProgressBarUpdate(this, 4, capacity);
			if (fertilizer != lastFertilizer || capacity != lastCapacity) crafter.sendProgressBarUpdate(this, 3, fertilizer);
		}
		lastProgress = progress; lastEnergy = energy; lastWater = water; lastFertilizer = fertilizer; lastCapacity = capacity; lastRedstone=redstone; lastOutput=output;
	}
	@Override public void updateProgressBar(int id, int value)
	{
		if (id == 0) tile.setClientProgress(value);
		if (id == 1) tile.setClientEnergy(value);
		if (id == 2) tile.setClientWater(value);
		if (id == 3) tile.setClientFertilizerTicks(value);
		if (id == 4) tile.setClientFertilizerCapacity(value);
		if (id == 5) tile.setClientRedstoneInverted(value==1);
		if (id == 6) tile.setClientAutoOutputEnabled(value==1);
	}
}
