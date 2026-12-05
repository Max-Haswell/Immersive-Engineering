package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Server-side processing logic. The owning tile must call this only on its server tick. */
public final class MixerProcess
{
	public enum Result { IDLE, PAUSED, PROGRESSED, COMPLETED }
	private MixerRecipe recipe;
	private FluidStack input;
	private int[] plan;
	private int progress;

	public int getProgress() { return progress; }
	public int getDuration() { return recipe == null ? 0 : recipe.getProcessTime(); }
	/** Unload/reset loses progress rather than allowing partially paid work to be duplicated. */
	public void reset() { recipe = null; input = null; plan = null; progress = 0; }

	/** The caller must mark the tile dirty after PROGRESSED or COMPLETED and sync as needed. */
	public Result tick(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory, boolean enabled)
	{
		if (tank == null || energy == null || inventory == null) { reset(); return Result.IDLE; }
		if (!enabled) return Result.PAUSED;
		MixerRecipe selected = null;
		FluidStack selectedInput = null;
		int[] selectedPlan = null;
		for (FluidStack candidate : tank.getFluids())
		{
			MixerRecipe possible = MixerRecipe.findRecipe(candidate, inventory);
			if (possible == null) continue;
			FluidStack needed = possible.getFluidInput(), result = possible.getFluidOutput();
			if ((long)tank.getFluidAmount() - needed.amount + result.amount > tank.getCapacity()) continue;
			int[] consumption = possible.plan(candidate, inventory);
			if (consumption == null) continue;
			selected = possible; selectedInput = needed; selectedPlan = consumption; break;
		}
		if (selected == null) { reset(); return Result.IDLE; }
		if (selected != recipe || input == null || !input.isFluidEqual(selectedInput) || !Arrays.equals(plan, selectedPlan))
		{
			recipe = selected; input = selectedInput; plan = selectedPlan; progress = 0;
		}
		int duration = recipe.getProcessTime();
		int totalEnergy = recipe.getEnergy();
		int cost = (int)(((long)totalEnergy*(progress+1))/duration - ((long)totalEnergy*progress)/duration);
		if (cost > 0 && energy.extractEnergy(cost, true) != cost) return Result.PAUSED;
		if (cost > 0) energy.extractEnergy(cost, false);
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
