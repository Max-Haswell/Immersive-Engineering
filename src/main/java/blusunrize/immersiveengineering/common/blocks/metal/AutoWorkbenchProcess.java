package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import java.util.ArrayList;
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
	private ItemStack[] visualItems;
	private ItemStack visualProduct;

	public interface Context {
		AutoWorkbenchCompletionGuard capture(ItemStack product, ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, int index);
		boolean valid(AutoWorkbenchCompletionGuard guard, ItemStack product, ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, int index, int expectedEnergy);
	}
	public boolean isTicking() { return ticking; }
	public int getProgress() { return progress; }
	/** Detached, temporary representative of the selected input; never saved as process data. */
	public ItemStack getVisualItem() { ItemStack[] items=getVisualItems(); return items.length==0 ? null : items[0]; }
	/** Detached sample per used input slot; quantities are not represented visually. */
	public ItemStack[] getVisualItems()
	{
		try { if (visualItems==null) return new ItemStack[0]; ItemStack[] result=new ItemStack[visualItems.length];
			for(int i=0;i<result.length;i++) result[i]=visualItems[i].copy(); return result; }
		catch (RuntimeException failed) { return new ItemStack[0]; }
	}
	/** Preview only: the real product is committed exclusively at completion. */
	public ItemStack getVisualProduct() { try { return visualProduct==null?null:visualProduct.copy(); } catch(RuntimeException failure) { return null; } }
	private boolean reset() { boolean changed = progress != 0 || fingerprint != null; progress = 0; fingerprint = null; visualItems=null; visualProduct=null; return changed; }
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
	/** Bounded, persisted description of the recipe, including ore alternatives. */
	private static NBTTagCompound ingredientSignature(Object[] ingredients)
	{
		if (ingredients==null || ingredients.length==0 || ingredients.length>64) return null;
		NBTTagCompound signature=new NBTTagCompound(); NBTTagList entries=new NBTTagList(); int count=0;
		for (Object ingredient:ingredients)
		{
			NBTTagCompound entry=new NBTTagCompound(); NBTTagList choices=new NBTTagList();
			if (ingredient instanceof ItemStack)
			{
				ItemStack stack=(ItemStack)ingredient;
				if (stack.getItem()==null || stack.stackSize<=0) return null;
				entry.setInteger("type",0); choices.appendTag(stack.writeToNBT(new NBTTagCompound())); count++;
			}
			else if (ingredient instanceof ArrayList && !((ArrayList<?>)ingredient).isEmpty())
			{
				entry.setInteger("type",1);
				for (Object choice:(ArrayList<?>)ingredient)
				{
					if (++count>1024) return null;
					if (choice instanceof ItemStack)
					{
						ItemStack stack=(ItemStack)choice; if (stack.getItem()==null) return null;
						choices.appendTag(stack.writeToNBT(new NBTTagCompound()));
					}
				}
			}
			else return null;
			if (count>1024) return null;
			entry.setTag("choices",choices); entries.appendTag(entry);
		}
		signature.setTag("ingredients",entries); return signature;
	}
	private static ItemStack[] representatives(ItemStack[] inputs,int[] plan)
	{
		ArrayList<ItemStack> result=new ArrayList<ItemStack>();
		for (int i=0;i<plan.length;i++) if (plan[i]>0)
		{
			ItemStack item=inputs[i].copy(); item.stackSize=1; result.add(item);
		}
		return result.toArray(new ItemStack[result.size()]);
	}
	private static NBTTagCompound fingerprint(String category, int index, ItemStack output, ItemStack[] inputs, int[] plan, NBTTagCompound recipeSignature)
	{
		NBTTagCompound result = new NBTTagCompound(); result.setString("category", category); result.setInteger("recipe", index);
		result.setInteger("duration", DURATION); result.setInteger("energy", ENERGY); result.setIntArray("plan", plan);
		result.setTag("output", output.writeToNBT(new NBTTagCompound()));
		result.setTag("recipeInputs",recipeSignature.copy());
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
			ItemStack product, ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, int index, int expectedEnergy, NBTTagCompound signature, boolean[] excluded,boolean compact)
	{
		if (signature==null || !signature.equals(ingredientSignature(ingredients))) return false;
		if (context==null) return true; // Standalone mode does not check controller state.
		if (!context.valid(guard,product,inputs,output,energy,index,expectedEnergy)) return false;
		if (plan!=null && !Arrays.equals(plan,AutoWorkbenchIngredientPlan.plan(ingredients,inputs,excluded,compact))) return false;
		return context.valid(guard,product,inputs,output,energy,index,expectedEnergy)
				&& signature.equals(ingredientSignature(ingredients));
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
		NBTTagCompound signature=ingredientSignature(ingredients);
		boolean[] excluded=null; boolean compact=false;
		if (signature==null) return reset() ? Result.RESET : Result.IDLE;
		if (!valid(context,guard,ingredients,null,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		boolean inputValid=true;
		for (ItemStack stack:inputs) if (stack!=null && (stack.getItem()==null || stack.stackSize<=0
				|| stack.stackSize>Math.min(64,stack.getMaxStackSize()))) inputValid=false;
		if (!valid(context,guard,ingredients,null,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		if (!inputValid) return reset() ? Result.RESET : Result.IDLE;
		int[] plan = AutoWorkbenchIngredientPlan.plan(ingredients, inputs);
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		if (plan == null) return reset() ? Result.RESET : Result.IDLE;
		boolean hasContainer=false; boolean[] checked=new boolean[inputs.length], container=new boolean[inputs.length];
		Arrays.fill(container,true); // Unexamined slots must never enter the preferred allocation.
		for (int i = 0; i < plan.length; i++) if (plan[i] > 0)
		{
			ItemStack probe=inputs[i].copy(); probe.stackSize=1;
			checked[i]=true; container[i]=probe.getItem().hasContainerItem(probe);
			if (container[i]) hasContainer=true;
		}
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		if (hasContainer)
		{
			// Only inspect unused slots that can actually match an ingredient.
			for (int i=0;i<inputs.length;i++) if (!checked[i] && inputs[i]!=null && inputs[i].getItem()!=null && inputs[i].stackSize>0)
			{
				boolean matches=false;
				for (Object ingredient:ingredients) if (blusunrize.immersiveengineering.api.ApiUtils.stackMatchesObject(inputs[i],ingredient)) { matches=true; break; }
				if (matches) { ItemStack probe=inputs[i].copy(); probe.stackSize=1; container[i]=probe.getItem().hasContainerItem(probe); }
				else container[i]=false; // Cannot participate in this recipe or exclusion search.
			}
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
			int[] alternative=AutoWorkbenchIngredientPlan.plan(ingredients,inputs,container);
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
			if (alternative!=null) { plan=alternative; excluded=container; hasContainer=false; }
			else { compact=true; plan=AutoWorkbenchIngredientPlan.plan(ingredients,inputs,null,true); }
		}
		boolean checkedInitialRemainders=false, initialRemaindersFit=false;
		// Choose a viable fallback before paying for progress. Once paid, the stored
		// plan and its input snapshots remain authoritative across ticks and reloads.
		if (compact && context!=null && plan!=null)
		{
			int[] original=AutoWorkbenchIngredientPlan.plan(ingredients,inputs);
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
			if(original!=null && !Arrays.equals(original,plan))
			{
				boolean chooseOriginal=progress>0 && fingerprint!=null && Arrays.equals(original,fingerprint.getIntArray("plan"));
				if(progress==0)
				{
					ItemStack[][] compactRemainders=AutoWorkbenchRemainderResolver.resolve(inputs,plan);
					if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
					ItemStack[] compactResult=compactRemainders==null ? null : AutoWorkbenchRemainderPlan.plan(inputs,plan,compactRemainders);
					if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
					checkedInitialRemainders=true; initialRemaindersFit=compactResult!=null;
					if(compactResult==null)
					{
						ItemStack[][] originalRemainders=AutoWorkbenchRemainderResolver.resolve(inputs,original);
						if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
						ItemStack[] originalResult=originalRemainders==null ? null : AutoWorkbenchRemainderPlan.plan(inputs,original,originalRemainders);
						if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
						chooseOriginal=originalResult!=null; initialRemaindersFit=chooseOriginal;
					}
				}
				if(chooseOriginal) { plan=original; compact=false; }
			}
		}
		// Restore a previously selected single-slot exclusion before comparing the
		// saved fingerprint. Never replace paid progress with a different allocation.
		if(hasContainer && context!=null && compact && progress>0 && fingerprint!=null
				&& !Arrays.equals(plan,fingerprint.getIntArray("plan")))
		{
			for(int skip=0;skip<inputs.length;skip++) if(container[skip])
			{
				boolean[] mask=new boolean[inputs.length];mask[skip]=true;
				int[] candidate=AutoWorkbenchIngredientPlan.plan(ingredients,inputs,mask,true);
				if(!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
				if(candidate!=null && Arrays.equals(candidate,fingerprint.getIntArray("plan"))) { plan=candidate;excluded=mask;break; }
			}
		}
		// Recover a bounded two-slot fallback selected before saving.
		if(hasContainer && context!=null && compact && progress>0 && fingerprint!=null
				&& !Arrays.equals(plan,fingerprint.getIntArray("plan")))
		{
			int attempted=0;
			for(int a=0;a<inputs.length && attempted<28 && excluded==null;a++) if(container[a] && inputs[a]!=null)
				for(int b=a+1;b<inputs.length && attempted<28;b++) if(container[b] && inputs[b]!=null)
				{
					attempted++;boolean[] mask=new boolean[inputs.length];mask[a]=true;mask[b]=true;
					int[] candidate=AutoWorkbenchIngredientPlan.plan(ingredients,inputs,mask,true);
					if(!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
					if(candidate!=null && Arrays.equals(candidate,fingerprint.getIntArray("plan"))) { plan=candidate;excluded=mask;break; }
				}
		}
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		if (hasContainer && context==null) return reset() ? Result.RESET : Result.IDLE;
		if (hasContainer && progress==0)
		{
			if(!checkedInitialRemainders)
			{
				ItemStack[][] leftovers=AutoWorkbenchRemainderResolver.resolve(inputs,plan);
				if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
				ItemStack[] result=leftovers==null ? null : AutoWorkbenchRemainderPlan.plan(inputs,plan,leftovers);
				if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
				initialRemaindersFit=result!=null;
			}
			if(!initialRemaindersFit && compact)
			{
				// Try up to sixteen deterministic alternatives, excluding one known
				// container slot at a time. Every callback is followed by the same
				// controller and recipe snapshot validation as the default plan.
				for(int skip=0;skip<inputs.length;skip++) if(container[skip])
				{
					boolean[] mask=new boolean[inputs.length];mask[skip]=true;
					int[] candidate=AutoWorkbenchIngredientPlan.plan(ingredients,inputs,mask,true);
					if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
					if(candidate==null || Arrays.equals(candidate,plan))continue;
					ItemStack[][] remains=AutoWorkbenchRemainderResolver.resolve(inputs,candidate);
					if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
					ItemStack[] result=remains==null?null:AutoWorkbenchRemainderPlan.plan(inputs,candidate,remains);
					if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
					if(result!=null){plan=candidate;excluded=mask;initialRemaindersFit=true;break;}
				}
			}
			if(!initialRemaindersFit && compact)
			{
				// Avoid unbounded combinatorial work in a sixteen-slot machine.
				int attempted=0;
				for(int a=0;a<inputs.length && attempted<28 && !initialRemaindersFit;a++) if(container[a] && inputs[a]!=null)
					for(int b=a+1;b<inputs.length && attempted<28;b++) if(container[b] && inputs[b]!=null)
					{
						attempted++;boolean[] mask=new boolean[inputs.length];mask[a]=true;mask[b]=true;
						int[] candidate=AutoWorkbenchIngredientPlan.plan(ingredients,inputs,mask,true);
						if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
						if(candidate==null || Arrays.equals(candidate,plan))continue;
						ItemStack[][] remains=AutoWorkbenchRemainderResolver.resolve(inputs,candidate);
						if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
						ItemStack[] result=remains==null?null:AutoWorkbenchRemainderPlan.plan(inputs,candidate,remains);
						if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
						if(result!=null){plan=candidate;excluded=mask;initialRemaindersFit=true;break;}
					}
			}
			if(!initialRemaindersFit) { reset(); return Result.PAUSED; }
		}
		ItemStack existing = output[0];
		boolean outputFits=product.stackSize <= Math.min(64,product.getMaxStackSize()) && (existing == null || (existing.isItemEqual(product)
				&& ItemStack.areItemStackTagsEqual(existing, product) && existing.stackSize > 0
				&& (long)existing.stackSize+product.stackSize <= Math.min(64,Math.min(existing.getMaxStackSize(), product.getMaxStackSize()))));
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		NBTTagCompound current = fingerprint(category, recipeIndex, product, inputs, plan, signature);
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		boolean lostProgress = false;
		if (!current.equals(fingerprint)) { lostProgress = progress > 0; progress = 0; fingerprint = current; visualItems=null; visualProduct=null; }
		// After a reload, recover the display only after validating the current fingerprint.
		// This does not consume RF or change the paid progress when the output or power is blocked.
		if (progress>0 && visualItems==null)
		{
			ItemStack[] restored=representatives(inputs,plan); ItemStack restoredProduct=product.copy(); restoredProduct.stackSize=1;
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
			visualItems=restored; visualProduct=restoredProduct;
		}
		if (!outputFits) return lostProgress ? Result.RESET : Result.PAUSED;
		int cost = (int)(((long)ENERGY*(progress+1))/DURATION - ((long)ENERGY*progress)/DURATION);
		boolean canPay=energy.extractEnergy(cost, true)==cost;
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		if (!canPay) return lostProgress ? Result.RESET : Result.PAUSED;
		ItemStack[] visualCandidate=null; ItemStack productCandidate=null;
		if (progress+1<DURATION)
		{
			visualCandidate=representatives(inputs,plan); productCandidate=product.copy(); productCandidate.stackSize=1;
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		}
		ItemStack[] finished=null; ItemStack finishedOutput=null;
		if (progress+1==DURATION)
		{
			ItemStack[][] remainders=AutoWorkbenchRemainderResolver.resolve(inputs,plan);
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
			if (remainders==null) { reset(); return Result.RESET; }
			finished=AutoWorkbenchRemainderPlan.plan(inputs,plan,remainders);
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
			if (finished==null) return lostProgress ? Result.RESET : Result.PAUSED;
			finishedOutput=existing==null ? product.copy() : existing.copy();
			if (existing!=null) finishedOutput.stackSize+=product.stackSize;
			if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy,signature,excluded,compact)) { reset(); return Result.RESET; }
		}
		if (energy.extractEnergy(cost, false) != cost) { reset(); return Result.RESET; }
		if (!valid(context,guard,ingredients,plan,product,inputs,output,energy,recipeIndex,initialEnergy-cost,signature,excluded,compact)) { reset(); return Result.RESET; }
		progress++;
		if (progress < DURATION) { visualItems=visualCandidate; visualProduct=productCandidate; return Result.PROGRESSED; }
		System.arraycopy(finished,0,inputs,0,inputs.length); output[0]=finishedOutput;
		reset(); return Result.COMPLETED;
	}

}
