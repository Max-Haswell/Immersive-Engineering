package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

/** Server-side processing logic. The owning tile must call this only on its server tick. */
public final class MixerProcess
{
	public enum Result { IDLE, PAUSED, RESET, PROGRESSED, COMPLETED }
	private MixerRecipe recipe;
	private FluidStack input;
	private int[] plan;
	private int progress;
	private NBTTagCompound pending;

	public int getProgress() { return progress; }
	public int getDuration() { return recipe == null ? 0 : recipe.getProcessTime(); }
	public void reset() { recipe = null; input = null; plan = null; progress = 0; pending = null; }
	private boolean hasPaidProgress() { return progress > 0 || pending != null; }
	/** Persist paid progress with a recipe fingerprint; restoration is validated against live inputs. */
	public NBTTagCompound writeToNBT()
	{
		if (pending != null) return (NBTTagCompound)pending.copy();
		NBTTagCompound saved = new NBTTagCompound();
		if (recipe == null || progress <= 0 || plan == null || input == null) return saved;
		saved.setInteger("progress", progress);
		saved.setInteger("energy", recipe.getEnergy());
		saved.setIntArray("plan", plan);
		saved.setTag("input", input.writeToNBT(new NBTTagCompound()));
		saved.setTag("output", recipe.getFluidOutput().writeToNBT(new NBTTagCompound()));
		return saved;
	}
	public void readFromNBT(NBTTagCompound saved)
	{
		reset();
		if (saved != null && saved.getInteger("progress") > 0) pending = (NBTTagCompound)saved.copy();
	}
	private boolean matchesPending(MixerRecipe candidate, FluidStack fluid, int[] consumption)
	{
		if (pending == null) return false;
		FluidStack savedInput = FluidStack.loadFluidStackFromNBT(pending.getCompoundTag("input"));
		FluidStack savedOutput = FluidStack.loadFluidStackFromNBT(pending.getCompoundTag("output"));
		FluidStack output = candidate.getFluidOutput();
		int savedProgress = pending.getInteger("progress");
		return savedProgress > 0 && savedProgress < candidate.getProcessTime()
				&& pending.getInteger("energy") == candidate.getEnergy()
				&& savedInput != null && savedInput.amount == fluid.amount && savedInput.isFluidEqual(fluid)
				&& savedOutput != null && savedOutput.amount == output.amount && savedOutput.isFluidEqual(output)
				&& Arrays.equals(pending.getIntArray("plan"), consumption);
	}

	/** The caller must mark the tile dirty after PROGRESSED or COMPLETED and sync as needed. */
	public Result tick(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory, boolean enabled)
	{
		if (tank == null || energy == null || inventory == null) { boolean changed = hasPaidProgress(); reset(); return changed ? Result.RESET : Result.IDLE; }
		if (!enabled) return Result.PAUSED;
		MixerRecipe selected = null;
		FluidStack selectedInput = null;
		int[] selectedPlan = null;
		for (FluidStack candidate : tank.getFluids())
		{
			MixerRecipe possible = MixerRecipe.findRecipeThatFits(candidate, inventory, tank.getFluidAmount(), tank.getCapacity());
			if (possible == null) continue;
			FluidStack needed = possible.getFluidInput();
			int[] consumption = possible.plan(candidate, inventory);
			if (consumption == null) continue;
			selected = possible; selectedInput = needed; selectedPlan = consumption; break;
		}
		if (selected == null) { boolean changed = hasPaidProgress(); reset(); return changed ? Result.RESET : Result.IDLE; }
		boolean lostProgress = false;
		if (selected != recipe || input == null || !input.isFluidEqual(selectedInput) || !Arrays.equals(plan, selectedPlan))
		{
			int restoredProgress = matchesPending(selected, selectedInput, selectedPlan) ? pending.getInteger("progress") : 0;
			lostProgress = hasPaidProgress() && restoredProgress == 0;
			recipe = selected; input = selectedInput; plan = selectedPlan; progress = restoredProgress; pending = null;
		}
		int duration = recipe.getProcessTime();
		int totalEnergy = recipe.getEnergy();
		int cost = (int)(((long)totalEnergy*(progress+1))/duration - ((long)totalEnergy*progress)/duration);
		if (cost > 0 && energy.extractEnergy(cost, true) != cost) return lostProgress ? Result.RESET : Result.PAUSED;
		// A storage that violates the simulation contract must never grant unpaid progress.
		if (cost > 0 && energy.extractEnergy(cost, false) != cost) { reset(); return Result.RESET; }
		progress++;
		if (progress < duration) return Result.PROGRESSED;

		// All validation and consumption occur on the same server tick, without callbacks between them.
		tank.drain(input, true);
		for (int slot = 0; slot < plan.length; slot++)
			if (plan[slot] > 0)
			{
				inventory[slot].stackSize -= plan[slot];
				if (inventory[slot].stackSize == 0) inventory[slot] = null;
			}
		tank.fill(recipe.getFluidOutput(), true);
		reset();
		return Result.COMPLETED;
	}
}
