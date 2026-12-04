package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.items.ItemMaintenanceKit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** A workbench backed by the kit, never by a block or a world inventory. */
public final class ContainerMaintenanceKit extends ContainerModWorkbench
{
	private final int kitIndex;
	private final ItemStack kit;
	private final World world;

	public ContainerMaintenanceKit(InventoryPlayer inventory, World world)
	{
		super(inventory, new PortableWorkbench(world, inventory.getCurrentItem()));
		this.world = world;
		this.kitIndex = inventory.currentItem;
		this.kit = inventory.getCurrentItem();
	}

	@Override
	public void rebindSlots()
	{
		// Both lists must be rebuilt together when the tool changes its slots.
		this.inventoryItemStacks.clear();
		super.rebindSlots();
		int lockedIndex = kit == null ? inventoryPlayer.currentItem : kitIndex;
		for (int i = 0; i < inventorySlots.size(); i++)
		{
			Slot slot = (Slot) inventorySlots.get(i);
			if (slot.inventory == inventoryPlayer && slot.getSlotIndex() == lockedIndex)
			{
				Slot locked = new LockedKitSlot(inventoryPlayer, lockedIndex, slot.xDisplayPosition, slot.yDisplayPosition);
				locked.slotNumber = slot.slotNumber;
				inventorySlots.set(i, locked);
				break;
			}
		}
	}

	private static final class LockedKitSlot extends Slot
	{
		LockedKitSlot(InventoryPlayer inventory, int index, int x, int y) { super(inventory, index, x, y); }
		@Override public boolean isItemValid(ItemStack stack) { return false; }
		@Override public boolean canTakeStack(EntityPlayer player) { return false; }
	}

	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		if (player == null) return false;
		ItemStack current = player.inventory.getStackInSlot(kitIndex);
		// Client synchronization can replace ItemStack instances; server keeps strict identity.
		return current != null && current.getItem() instanceof ItemMaintenanceKit
				&& (world.isRemote || current == kit);
	}

	private boolean isKitSlot(int index)
	{
		if (index < 0 || index >= inventorySlots.size()) return false;
		Slot slot = (Slot) inventorySlots.get(index);
		return slot.inventory == inventoryPlayer && slot.getSlotIndex() == kitIndex;
	}

	@Override
	public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player)
	{
		if (!canInteractWith(player) || isKitSlot(slot) || (mode == 2 && button == kitIndex)) return null;
		return super.slotClick(slot, button, mode, player);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int slot)
	{
		if (!canInteractWith(player) || isKitSlot(slot)) return null;
		return super.transferStackInSlot(player, slot);
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory)
	{
		if (toolInv != null && inventory == toolInv) toolInv.markDirty();
		((PortableWorkbench) tile).save();
	}

	@Override
	public void onContainerClosed(EntityPlayer player)
	{
		super.onContainerClosed(player);
		if (world.isRemote) return;
		PortableWorkbench portable = (PortableWorkbench) tile;
		ItemStack tool = portable.getStackInSlot(0);
		if (tool != null)
		{
			portable.setInventorySlotContents(0, null);
			if (!player.inventory.addItemStackToInventory(tool))
				player.dropPlayerItemWithRandomChoice(tool, false);
		}
	}

	/** Persists the working slot in the kit so a forced disconnect does not silently erase it. */
	private static final class PortableWorkbench extends TileEntityModWorkbench
	{
		private final ItemStack kit;
		private ItemStack tool;

		PortableWorkbench(World world, ItemStack kit)
		{
			this.kit = kit;
			setWorldObj(world);
			if (kit != null && kit.hasTagCompound() && kit.getTagCompound().hasKey("MaintenanceTool", 10))
				tool = ItemStack.loadItemStackFromNBT(kit.getTagCompound().getCompoundTag("MaintenanceTool"));
		}

		@Override public ItemStack getStackInSlot(int slot) { return slot == 0 ? tool : null; }
		@Override public void setInventorySlotContents(int slot, ItemStack value)
		{
			if (slot == 0) { tool = value; save(); }
		}
		@Override public void markDirty() { save(); }
		@Override public boolean isUseableByPlayer(EntityPlayer player) { return true; }

		void save()
		{
			if (kit == null || worldObj == null || worldObj.isRemote) return;
			if (!kit.hasTagCompound()) kit.setTagCompound(new NBTTagCompound());
			if (tool == null) kit.getTagCompound().removeTag("MaintenanceTool");
			else kit.getTagCompound().setTag("MaintenanceTool", tool.writeToNBT(new NBTTagCompound()));
		}
	}
}
