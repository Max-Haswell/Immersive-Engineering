/* Based on Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.util.inventory;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidTank;

/** Layered fluid storage for the mixer; last inserted distinct fluid is drained first. */
public final class MultiFluidTank implements IFluidTank
{
	private final int capacity;
	private final ArrayList<FluidStack> fluids = new ArrayList<FluidStack>();
	private int amount;

	public MultiFluidTank(int capacity)
	{
		if (capacity <= 0) throw new IllegalArgumentException("Tank capacity must be positive");
		this.capacity = capacity;
	}
	/** Returns detached snapshots, in insertion order. */
	public List<FluidStack> getFluids()
	{
		List<FluidStack> result = new ArrayList<FluidStack>(fluids.size());
		for (FluidStack fluid : fluids) result.add(fluid.copy());
		return result;
	}
	@Override public FluidStack getFluid() { return fluids.isEmpty() ? null : fluids.get(fluids.size()-1).copy(); }
	@Override public int getFluidAmount() { return amount; }
	@Override public int getCapacity() { return capacity; }
	@Override public FluidTankInfo getInfo()
	{
		FluidStack top = getFluid();
		return new FluidTankInfo(top, capacity - amount + (top == null ? 0 : top.amount));
	}
	@Override public int fill(FluidStack resource, boolean doFill)
	{
		if (resource == null || resource.getFluid() == null || resource.amount <= 0) return 0;
		int accepted = Math.min(resource.amount, capacity - amount);
		if (!doFill || accepted == 0) return accepted;
		for (FluidStack fluid : fluids)
			if (fluid.isFluidEqual(resource))
			{
				fluid.amount += accepted; amount += accepted; return accepted;
			}
		FluidStack added = resource.copy(); added.amount = accepted;
		fluids.add(added); amount += accepted;
		return accepted;
	}
	/** Restore a previously removed layer at its original position, without exceeding capacity. */
	public int restoreAt(FluidStack resource, int index)
	{
		if (resource == null || resource.getFluid() == null || resource.amount <= 0) return 0;
		int accepted = Math.min(resource.amount, capacity-amount);
		if (accepted <= 0) return 0;
		for (FluidStack fluid : fluids)
			if (fluid.isFluidEqual(resource)) { fluid.amount += accepted; amount += accepted; return accepted; }
		FluidStack restored = resource.copy(); restored.amount = accepted;
		fluids.add(Math.max(0, Math.min(index, fluids.size())), restored); amount += accepted;
		return accepted;
	}
	@Override public FluidStack drain(int maximum, boolean doDrain)
	{
		if (maximum <= 0 || fluids.isEmpty()) return null;
		FluidStack top = fluids.get(fluids.size()-1).copy(); top.amount = maximum;
		return drain(top, doDrain);
	}
	/** Drain a particular layer, matching both fluid and NBT. */
	public FluidStack drain(FluidStack resource, boolean doDrain)
	{
		if (resource == null || resource.getFluid() == null || resource.amount <= 0) return null;
		for (int i = 0; i < fluids.size(); i++)
		{
			FluidStack fluid = fluids.get(i);
			if (!fluid.isFluidEqual(resource)) continue;
			int drained = Math.min(resource.amount, fluid.amount);
			FluidStack result = fluid.copy(); result.amount = drained;
			if (doDrain)
			{
				fluid.amount -= drained; amount -= drained;
				if (fluid.amount == 0) fluids.remove(i);
			}
			return result;
		}
		return null;
	}
	public NBTTagCompound writeToNBT(NBTTagCompound nbt)
	{
		NBTTagList list = new NBTTagList();
		for (FluidStack fluid : fluids) list.appendTag(fluid.writeToNBT(new NBTTagCompound()));
		nbt.setTag("fluids", list); return nbt;
	}
	/** Invalid, empty or overflowing entries are discarded or clamped to capacity. */
	public void readFromNBT(NBTTagCompound nbt)
	{
		fluids.clear(); amount = 0;
		NBTTagList list = nbt.getTagList("fluids", 10);
		for (int i = 0; i < list.tagCount() && amount < capacity; i++)
			fill(FluidStack.loadFluidStackFromNBT(list.getCompoundTagAt(i)), true);
	}
}
