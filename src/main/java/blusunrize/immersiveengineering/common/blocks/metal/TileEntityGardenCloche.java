package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.util.Utils;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Basic 1.7.10 garden cloche, using RF and water without modifying the world. */
public final class TileEntityGardenCloche extends TileEntityIEBase implements ISidedInventory, IEnergyReceiver, IFluidHandler
{
	public static final int MAX_PROGRESS = 200;
	private final EnergyStorage energy = new EnergyStorage(16000, 256);
	private final FluidTank water = new FluidTank(4000);
	private ItemStack[] inventory = new ItemStack[4];
	private int progress;
	private static final int[] INPUT = {0, 1, 2};
	private static final int[] OUTPUT = {3};

	public int getProgress() { return progress; }
	public int getWater() { return water.getFluidAmount(); }
	public int getEnergy() { return energy.getEnergyStored(); }
	public void setClientProgress(int value) { progress = value; }
	public void setClientEnergy(int value) { energy.setEnergyStored(value); }
	public void setClientWater(int value) { water.setFluid(value > 0 ? new FluidStack(FluidRegistry.WATER, value) : null); }

	private ItemStack harvest()
	{
		ItemStack soil = inventory[0], seed = inventory[1];
		if (soil == null || soil.getItem() != Item.getItemFromBlock(Blocks.dirt) || seed == null) return null;
		if (seed.getItem() == Items.wheat_seeds) return new ItemStack(Items.wheat, 1);
		if (seed.getItem() == Items.carrot) return new ItemStack(Items.carrot, 2);
		if (seed.getItem() == Items.potato) return new ItemStack(Items.potato, 2);
		if (seed.getItem() == IEContent.itemSeeds) return new ItemStack(IEContent.itemMaterial, 1, 3);
		return null;
	}

	@Override
	public void updateEntity()
	{
		if (worldObj == null || worldObj.isRemote) return;
		ItemStack result = harvest();
		if (result == null)
		{
			if (progress != 0) { progress = 0; markDirty(); }
			return;
		}
		ItemStack output = inventory[3];
		int present = output == null ? 0 : output.stackSize;
		if ((output != null && (!output.isItemEqual(result) || !ItemStack.areItemStackTagsEqual(output, result)))
				|| !GardenClocheLogic.canFit(present, result.stackSize, result.getMaxStackSize())) return;
		if (energy.getEnergyStored() < 8 || water.getFluidAmount() < 1 || water.getFluid() == null || water.getFluid().getFluid() != FluidRegistry.WATER) return;
		energy.extractEnergy(8, false);
		water.drain(1, true);
		boolean fertilized = inventory[2] != null;
		progress = GardenClocheLogic.advance(progress, fertilized, MAX_PROGRESS);
		if (progress >= MAX_PROGRESS)
		{
			if (output == null) inventory[3] = result;
			else output.stackSize += result.stackSize;
			if (fertilized && --inventory[2].stackSize <= 0) inventory[2] = null;
			progress = 0;
		}
		markDirty();
	}

	@Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		energy.readFromNBT(nbt);
		water.readFromNBT(nbt.getCompoundTag("water"));
		inventory = Utils.readInventory(nbt.getTagList("inventory", 10), 4);
		progress = Math.max(0, Math.min(MAX_PROGRESS, nbt.getInteger("progress")));
	}
	@Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		energy.writeToNBT(nbt);
		NBTTagCompound tank = new NBTTagCompound(); water.writeToNBT(tank); nbt.setTag("water", tank);
		nbt.setTag("inventory", Utils.writeInventory(inventory));
		nbt.setInteger("progress", progress);
	}
	@Override public int getSizeInventory() { return inventory.length; }
	@Override public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < inventory.length ? inventory[slot] : null; }
	@Override public ItemStack decrStackSize(int slot, int amount)
	{
		ItemStack stack = getStackInSlot(slot);
		if (stack == null || amount <= 0) return null;
		ItemStack removed;
		if (stack.stackSize <= amount) { removed = stack; inventory[slot] = null; }
		else { removed = stack.splitStack(amount); }
		if (slot == 0 || slot == 1) progress = 0;
		markDirty(); return removed;
	}
	@Override public ItemStack getStackInSlotOnClosing(int slot)
	{
		ItemStack stack = getStackInSlot(slot); if (stack != null) { inventory[slot] = null; markDirty(); } return stack;
	}
	@Override public void setInventorySlotContents(int slot, ItemStack stack)
	{
		if (slot < 0 || slot >= inventory.length) return;
		if ((slot == 0 || slot == 1) && !ItemStack.areItemStacksEqual(inventory[slot], stack)) progress = 0;
		inventory[slot] = stack;
		if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
		markDirty();
	}
	@Override public String getInventoryName() { return "container.ImmersiveEngineering.gardenCloche"; }
	@Override public boolean hasCustomInventoryName() { return false; }
	@Override public int getInventoryStackLimit() { return 64; }
	@Override public boolean isUseableByPlayer(EntityPlayer player)
	{
		return worldObj != null && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this && player.getDistanceSq(xCoord+.5, yCoord+.5, zCoord+.5) <= 64;
	}
	@Override public void openInventory() {}
	@Override public void closeInventory() {}
	@Override public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		if (stack == null) return false;
		if (slot == 0) return stack.getItem() == Item.getItemFromBlock(Blocks.dirt);
		if (slot == 1) return stack.getItem() == Items.wheat_seeds || stack.getItem() == Items.carrot || stack.getItem() == Items.potato || stack.getItem() == IEContent.itemSeeds;
		if (slot == 2) return stack.getItem() == Items.dye && stack.getItemDamage() == 15;
		return false;
	}
	@Override public int[] getAccessibleSlotsFromSide(int side) { return side == 0 ? OUTPUT.clone() : INPUT.clone(); }
	@Override public boolean canInsertItem(int slot, ItemStack stack, int side) { return side != 0 && isItemValidForSlot(slot, stack); }
	@Override public boolean canExtractItem(int slot, ItemStack stack, int side) { return side == 0 && slot == 3; }
	@Override public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		int received = energy.receiveEnergy(Math.max(0, amount), simulate); if (!simulate && received > 0) markDirty(); return received;
	}
	@Override public int getEnergyStored(ForgeDirection from) { return getEnergy(); }
	@Override public int getMaxEnergyStored(ForgeDirection from) { return 16000; }
	@Override public boolean canConnectEnergy(ForgeDirection from) { return true; }
	@Override public int fill(ForgeDirection from, FluidStack fluid, boolean doFill)
	{
		if (fluid == null || fluid.getFluid() != FluidRegistry.WATER || fluid.amount <= 0) return 0;
		int received = water.fill(fluid, doFill); if (doFill && received > 0) markDirty(); return received;
	}
	@Override public FluidStack drain(ForgeDirection from, FluidStack fluid, boolean doDrain) { return null; }
	@Override public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) { return null; }
	@Override public boolean canFill(ForgeDirection from, Fluid fluid) { return fluid == FluidRegistry.WATER; }
	@Override public boolean canDrain(ForgeDirection from, Fluid fluid) { return false; }
	@Override public FluidTankInfo[] getTankInfo(ForgeDirection from) { return new FluidTankInfo[]{water.getInfo()}; }
}
