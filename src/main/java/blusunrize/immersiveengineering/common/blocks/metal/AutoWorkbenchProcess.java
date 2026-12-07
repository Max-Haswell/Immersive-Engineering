package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** One server-side blueprint operation. Not a registered tile or the upstream process queue. */
public final class AutoWorkbenchProcess
{
	public static final int DURATION = 180, ENERGY = 23040;
	public enum Result { IDLE, RESET, PAUSED, PROGRESSED, COMPLETED }
	private int progress;
	private NBTTagCompound fingerprint;
	private boolean ticking;

	public boolean isTicking() { return ticking; }
	public int getProgress() { return progress; }
	private boolean reset() { boolean changed = progress != 0 || fingerprint != null; progress = 0; fingerprint = null; return changed; }
	public NBTTagCompound writeToNBT()
	{
		NBTTagCompound tag = new NBTTagCompound();
		if (progress > 0 && fingerprint != null) { tag.setInteger("progress", progress); tag.setTag("fingerprint", fingerprint.copy()); }
		return tag;
	}
	public void readFromNBT(NBTTagCompound tag)
	{
		if (ticking) throw new IllegalStateException("Auto-workbench process is ticking");
		reset();
		if (tag == null) return;
		int saved = tag.getInteger("progress");
		if (saved > 0 && saved < DURATION && tag.hasKey("fingerprint", 10))
		{ progress = saved; fingerprint = (NBTTagCompound)tag.getCompoundTag("fingerprint").copy(); }
	}
	private static NBTTagCompound fingerprint(String category, int index, ItemStack output, ItemStack[] inputs, int[] plan)
	{
		NBTTagCompound result = new NBTTagCompound(); result.setString("category", category); result.setInteger("recipe", index);
		result.setInteger("duration", DURATION); result.setInteger("energy", ENERGY); result.setIntArray("plan", plan);
		result.setTag("output", output.writeToNBT(new NBTTagCompound()));
		NBTTagList stacks = new NBTTagList();
		for (int i = 0; i < inputs.length; i++) if (plan[i] > 0)
		{
			NBTTagCompound entry = new NBTTagCompound(); entry.setInteger("slot", i);
			entry.setTag("stack", inputs[i].writeToNBT(new NBTTagCompound())); stacks.appendTag(entry);
		}
		result.setTag("inputs", stacks); return result;
	}
	/**
	 * The caller validates the real blueprint and selected recipe, invokes only on the server,
	 * and marks dirty for RESET, PROGRESSED and COMPLETED. Output is a one-element internal buffer.
	 * Inputs with container items are refused until remainder handling is implemented.
	 */
	public Result tick(String category, int recipeIndex, Object[] ingredients, ItemStack product,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled)
	{
		if (ticking) return Result.PAUSED;
		ticking=true;
		try { return tickInternal(category,recipeIndex,ingredients,product,inputs,output,energy,enabled); }
		catch (RuntimeException failed) { reset(); return Result.RESET; }
		finally { ticking=false; }
	}
	private Result tickInternal(String category, int recipeIndex, Object[] ingredients, ItemStack product,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled)
	{
		if (!enabled) return Result.PAUSED;
		if (category == null || category.isEmpty() || recipeIndex < 0 || product == null || product.getItem() == null
				|| product.stackSize <= 0 || inputs == null || inputs.length > 16 || output == null || output.length != 1 || energy == null)
			return reset() ? Result.RESET : Result.IDLE;
		int[] plan = AutoWorkbenchIngredientPlan.plan(ingredients, inputs);
		if (plan == null) return reset() ? Result.RESET : Result.IDLE;
		for (int i = 0; i < plan.length; i++)
			if (plan[i] > 0 && inputs[i].getItem().hasContainerItem(inputs[i])) return reset() ? Result.RESET : Result.IDLE;
		ItemStack existing = output[0];
		if (product.stackSize > product.getMaxStackSize() || (existing != null && (!existing.isItemEqual(product)
				|| !ItemStack.areItemStackTagsEqual(existing, product) || existing.stackSize <= 0
				|| (long)existing.stackSize+product.stackSize > Math.min(existing.getMaxStackSize(), product.getMaxStackSize())))) return Result.PAUSED;
		NBTTagCompound current = fingerprint(category, recipeIndex, product, inputs, plan);
		boolean lostProgress = false;
		if (!current.equals(fingerprint)) { lostProgress = progress > 0; progress = 0; fingerprint = current; }
		int cost = (int)(((long)ENERGY*(progress+1))/DURATION - ((long)ENERGY*progress)/DURATION);
		if (energy.extractEnergy(cost, true) != cost) return lostProgress ? Result.RESET : Result.PAUSED;
		if (energy.extractEnergy(cost, false) != cost) { reset(); return Result.RESET; }
		progress++;
		if (progress < DURATION) return Result.PROGRESSED;
		for (int i = 0; i < plan.length; i++) if (plan[i] > 0)
		{
			inputs[i].stackSize -= plan[i]; if (inputs[i].stackSize == 0) inputs[i] = null;
		}
		if (existing == null) output[0] = product.copy(); else existing.stackSize += product.stackSize;
		reset(); return Result.COMPLETED;
	}
}
