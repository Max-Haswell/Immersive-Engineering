package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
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

	public interface Context {
		AutoWorkbenchCompletionGuard capture(ItemStack product, ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, int index);
		boolean valid(AutoWorkbenchCompletionGuard guard, ItemStack product, ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, int index, int expectedEnergy);
	}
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
	 * Container remainders are accepted only with a validating controller context.
	 */
	public Result tick(String category, int recipeIndex, Object[] ingredients, ItemStack product,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled)
	{ return tick(category,recipeIndex,ingredients,product,inputs,output,energy,enabled,null); }

	public Result tick(String category, int recipeIndex, Object[] ingredients, ItemStack product,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled, Context context)
	{
		if (ticking) return Result.PAUSED;
		ticking=true;
		try { return tickInternal(category,recipeIndex,ingredients,product,inputs,output,energy,enabled,context); }
		catch (RuntimeException failed) { reset(); return Result.RESET; }
		finally { ticking=false; }
	}
	private static boolean valid(Context context, AutoWorkbenchCompletionGuard guard, Object[] ingredients, int[] plan,
			ItemStack product, ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, int index, int expectedEnergy)
	{
		if (context==null) return true; // Legacy standalone tests, never used by the tile.
		if (!context.valid(guard,product,inputs,output,energy,index,expectedEnergy)) return false;
		if (plan!=null && !Arrays.equals(plan,AutoWorkbenchIngredientPlan.plan(ingredients,inputs))) return false;
		return context.valid(guard,product,inputs,output,energy,index,expectedEnergy);
	}
	private Result tickInternal(String category, int recipeIndex, Object[] ingredients, ItemStack product,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled, Context context)
	{
		if (!enabled) return Result.PAUSED;
		if (category == null || category.isEmpty() || recipeIndex < 0 || product == null || product.getItem() == null
				|| product.stackSize <= 0 || inputs == null || inputs.length > 16 || output == null || output.length != 1 || energy == null)
			return reset() ? Result.RESET : Result.IDLE;
		AutoWorkbenchCompletionGuard guard=context==null ? null : context.capture(product,inputs,output,energy,recipeIndex);
		if (context!=null && guard==null) { reset(); return Result.RESET; }
		int initialEnergy=context==null ? 0 : guard.getStoredEnergy();
		if (!valid(context,guard,ingredients,null,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
		int[] plan = AutoWorkbenchIngredientPlan.plan(ingredients, inputs);
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
		if (plan == null) return reset() ? Result.RESET : Result.IDLE;
		boolean hasContainer=false;
		for (int i = 0; i < plan.length; i++) if (plan[i] > 0)
		{
			ItemStack probe=inputs[i].copy(); probe.stackSize=1;
			if (probe.getItem().hasContainerItem(probe)) hasContainer=true;
		}
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
		if (hasContainer && context==null) return reset() ? Result.RESET : Result.IDLE;
		ItemStack existing = output[0];
		boolean outputFits=product.stackSize <= Math.min(64,product.getMaxStackSize()) && (existing == null || (existing.isItemEqual(product)
				&& ItemStack.areItemStackTagsEqual(existing, product) && existing.stackSize > 0
				&& (long)existing.stackSize+product.stackSize <= Math.min(64,Math.min(existing.getMaxStackSize(), product.getMaxStackSize()))));
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
		if (!outputFits) return Result.PAUSED;
		NBTTagCompound current = fingerprint(category, recipeIndex, product, inputs, plan);
		boolean lostProgress = false;
		if (!current.equals(fingerprint)) { lostProgress = progress > 0; progress = 0; fingerprint = current; }
		int cost = (int)(((long)ENERGY*(progress+1))/DURATION - ((long)ENERGY*progress)/DURATION);
		boolean canPay=energy.extractEnergy(cost, true)==cost;
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
		if (!canPay) return lostProgress ? Result.RESET : Result.PAUSED;
		ItemStack[] finished=null; ItemStack finishedOutput=null;
		if (progress+1==DURATION)
		{
			ItemStack[][] remainders=AutoWorkbenchRemainderResolver.resolve(inputs,plan);
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
			if (remainders==null) { reset(); return Result.RESET; }
			finished=AutoWorkbenchRemainderPlan.plan(inputs,plan,remainders);
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
			if (finished==null) return lostProgress ? Result.RESET : Result.PAUSED;
			finishedOutput=existing==null ? product.copy() : existing.copy();
			if (existing!=null) finishedOutput.stackSize+=product.stackSize;
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy)) { reset(); return Result.RESET; }
		}
		if (energy.extractEnergy(cost, false) != cost) { reset(); return Result.RESET; }
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy-cost)) { reset(); return Result.RESET; }
		progress++;
		if (progress < DURATION) return Result.PROGRESSED;
		System.arraycopy(finished,0,inputs,0,inputs.length); output[0]=finishedOutput;
		reset(); return Result.COMPLETED;
	}

}
