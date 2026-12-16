package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidStack;

/** Server-side processing logic. The owning tile must call this only on its server tick. */
public final class MixerProcess
{
	public enum Result { IDLE, PAUSED, RESET, PROGRESSED, COMPLETED }
	private MixerRecipe recipe;
	private FluidStack input;
	private int[] plan;
	private ItemStack[] reservedItems;
	private int progress;
	private NBTTagCompound pending;
	private boolean ticking;
	public interface Context { boolean valid(ItemStack[] expectedInventory); }
	private static final Context ALWAYS_VALID = new Context() { public boolean valid(ItemStack[] inventory) { return true; } };

	public int getProgress() { return progress; }
	public boolean isTicking() { return ticking; }
	public int getDuration() { return recipe == null ? 0 : recipe.getProcessTime(); }
	/** External state replacement is forbidden during callbacks in an active tick. */
	public void reset() { ensureNotTicking(); clear(); }
	private void ensureNotTicking() { if (ticking) throw new IllegalStateException("Mixer process is ticking"); }
	private void clear() { recipe = null; input = null; plan = null; reservedItems = null; progress = 0; pending = null; }
	private boolean hasPaidProgress() { return progress > 0 || pending != null; }
	/** Persist paid progress with a recipe fingerprint; restoration is validated against live inputs. */
	public NBTTagCompound writeToNBT()
	{
		if (pending != null) return (NBTTagCompound)pending.copy();
		NBTTagCompound saved = new NBTTagCompound();
		if (recipe == null || progress <= 0 || plan == null || input == null || reservedItems == null) return saved;
		saved.setInteger("progress", progress);
		saved.setInteger("energy", recipe.getEnergy());
		saved.setIntArray("plan", plan);
		saved.setInteger("itemFingerprintVersion",1);
		NBTTagList itemList=new NBTTagList();
		for (int i=0;i<reservedItems.length;i++) if (reservedItems[i]!=null)
		{
			NBTTagCompound entry=new NBTTagCompound();
			entry.setInteger("slot",i);
			entry.setTag("stack",reservedItems[i].writeToNBT(new NBTTagCompound()));
			itemList.appendTag(entry);
		}
		saved.setTag("reservedItems",itemList);
		saved.setTag("input", input.writeToNBT(new NBTTagCompound()));
		saved.setTag("output", recipe.getFluidOutput().writeToNBT(new NBTTagCompound()));
		return saved;
	}
	public void readFromNBT(NBTTagCompound saved)
	{
		ensureNotTicking();
		clear();
		if (saved != null && saved.getInteger("progress") > 0) pending = (NBTTagCompound)saved.copy();
	}
	private boolean matchesPending(MixerRecipe candidate, FluidStack fluid, int[] consumption, ItemStack[] selectedItems)
	{
		if (pending == null) return false;
		FluidStack savedInput = FluidStack.loadFluidStackFromNBT(pending.getCompoundTag("input"));
		FluidStack savedOutput = FluidStack.loadFluidStackFromNBT(pending.getCompoundTag("output"));
		FluidStack output = candidate.getFluidOutput();
		int savedProgress = pending.getInteger("progress");
		return matchesSavedItems(pending,selectedItems) && savedProgress > 0 && savedProgress < candidate.getProcessTime()
				&& pending.getInteger("energy") == candidate.getEnergy()
				&& savedInput != null && savedInput.amount == fluid.amount && savedInput.isFluidEqual(fluid)
				&& savedOutput != null && savedOutput.amount == output.amount && savedOutput.isFluidEqual(output)
				&& Arrays.equals(pending.getIntArray("plan"), consumption);
	}

	/** Reject old or corrupt snapshots: paid progress must not follow replacement ingredients. */
	private static boolean matchesSavedItems(NBTTagCompound saved, ItemStack[] expected)
	{
		if (saved.getInteger("itemFingerprintVersion")!=1 || !saved.hasKey("reservedItems",9)) return false;
		NBTTagList list=saved.getTagList("reservedItems",10);
		int count=0; for (ItemStack stack:expected) if (stack!=null) count++;
		if (list.tagCount()!=count) return false;
		boolean[] seen=new boolean[expected.length];
		for (int i=0;i<list.tagCount();i++)
		{
			NBTTagCompound entry=list.getCompoundTagAt(i); int slot=entry.getInteger("slot");
			if (!entry.hasKey("slot",3) || !entry.hasKey("stack",10) || slot<0 || slot>=expected.length || seen[slot] || expected[slot]==null) return false;
			seen[slot]=true;
			ItemStack savedStack=ItemStack.loadItemStackFromNBT(entry.getCompoundTag("stack"));
			if (!ItemStack.areItemStacksEqual(savedStack,expected[slot])) return false;
		}
		return true;
	}
	private static ItemStack[] snapshotItems(ItemStack[] inventory,int[] used)
	{
		if (inventory.length!=used.length) return null;
		ItemStack[] snapshot=new ItemStack[inventory.length];
		for (int i=0;i<used.length;i++) if (used[i]>0)
		{
			if (inventory[i]==null || inventory[i].stackSize<used[i]) return null;
			snapshot[i]=inventory[i].copy();
		}
		return snapshot;
	}
	private static boolean sameItems(ItemStack[] left,ItemStack[] right)
	{
		if (left==null || right==null || left.length!=right.length) return false;
		for (int i=0;i<left.length;i++) if (!ItemStack.areItemStacksEqual(left[i],right[i])) return false;
		return true;
	}

	/** The caller must mark the tile dirty after PROGRESSED or COMPLETED and sync as needed. */
	public Result tick(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory, boolean enabled)
	{ return tick(tank,energy,inventory,enabled,ALWAYS_VALID); }
	public Result tick(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory, boolean enabled, Context context)
	{
		if (ticking) return Result.PAUSED;
		ticking=true;
		try { return tickInternal(tank,energy,inventory,enabled,context); }
		catch (RuntimeException failed) { clear(); return Result.RESET; }
		finally { ticking=false; }
	}
	private Result tickInternal(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory, boolean enabled, Context context)
	{
		if (context==null || tank == null || energy == null || inventory == null) { boolean changed = hasPaidProgress(); clear(); return changed ? Result.RESET : Result.IDLE; }
		if (!enabled) return Result.PAUSED;
		MixerCompletionGuard guard=MixerCompletionGuard.capture(tank,energy,inventory);
		if (guard==null) { clear(); return Result.RESET; }
		int initialEnergy=energy.getEnergyStored();
		boolean inputValid=true;
		for (ItemStack stack:inventory) if (stack!=null && (stack.getItem()==null || stack.stackSize<=0
				|| stack.stackSize>Math.min(64,stack.getMaxStackSize()))) inputValid=false;
		if (!context.valid(inventory) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		if (!inputValid) { boolean changed=hasPaidProgress(); clear(); return changed ? Result.RESET : Result.IDLE; }
		MixerRecipe selected = null;
		FluidStack selectedInput = null;
		int[] selectedPlan = null;
		for (FluidStack candidate : tank.getFluids())
		{
			MixerRecipe possible = MixerRecipe.findRecipeWithRemaindersThatFits(candidate, inventory, tank.getFluidAmount(), tank.getCapacity());
			if (possible == null) continue;
			FluidStack needed = possible.getFluidInput();
			int[] consumption = possible.planPreferred(candidate, inventory);
			if (consumption == null) continue;
			selected = possible; selectedInput = needed; selectedPlan = consumption; break;
		}
		if (!context.valid(inventory) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		if (selected == null) { boolean changed = hasPaidProgress(); clear(); return changed ? Result.RESET : Result.IDLE; }
		// Decide the fallback before paying, never substitute unreserved input on completion.
		// Container-free allocations keep priority. Each callback is followed by the
		// same inventory, tank, energy, ownership and recipe checks as completion.
		boolean checkedInitialRemainders=false, initialRemaindersFit=false;
		int[] noContainer=selected.plan(selectedInput,inventory);
		int[] original=selected.planWithRemainders(selectedInput,inventory);
		if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		int excludedSlot=-1, secondExcludedSlot=-1;
		int[] savedPlan=progress>0 && selected==recipe ? plan : pending!=null ? pending.getIntArray("plan") : null;
		if(noContainer==null && savedPlan!=null && !Arrays.equals(savedPlan,selectedPlan) && !Arrays.equals(savedPlan,original))
		{
			for(int slot=0;slot<inventory.length;slot++) if(inventory[slot]!=null)
			{
				int[] alternative=selected.planExcludingSlot(selectedInput,inventory,slot);
				if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
				if(Arrays.equals(savedPlan,alternative)) { selectedPlan=alternative;excludedSlot=slot;break; }
			}
		}
		// Reconstruct a saved two-slot fallback without changing its paid plan.
		if(noContainer==null && savedPlan!=null && excludedSlot<0 && !Arrays.equals(savedPlan,selectedPlan) && !Arrays.equals(savedPlan,original))
		{
			int attempted=0;
			for(int a=0;a<inventory.length && excludedSlot<0 && attempted<28;a++) if(inventory[a]!=null)
				for(int b=a+1;b<inventory.length && attempted<28;b++) if(inventory[b]!=null)
				{
					attempted++;
					int[] alternative=selected.planExcludingSlots(selectedInput,inventory,a,b);
					if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
					if(Arrays.equals(savedPlan,alternative)) { selectedPlan=alternative;excludedSlot=a;secondExcludedSlot=b;break; }
				}
		}
		if(noContainer==null && original!=null && !Arrays.equals(original,selectedPlan))
		{
			boolean chooseOriginal=selected==recipe && progress>0 && Arrays.equals(plan,original);
			if(pending!=null && Arrays.equals(pending.getIntArray("plan"),original))
				chooseOriginal=matchesPending(selected,selectedInput,original,snapshotItems(inventory,original));
			if(progress==0 && pending==null)
			{
				ItemStack[][] preferredRemainders=MixerRemainderResolver.resolve(inventory,selectedPlan);
				if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
				ItemStack[] preferredResult=preferredRemainders==null ? null : MixerRemainderPlan.plan(inventory,selectedPlan,preferredRemainders);
				if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
				checkedInitialRemainders=true; initialRemaindersFit=preferredResult!=null;
				if(preferredResult==null)
				{
					ItemStack[][] fallbackRemainders=MixerRemainderResolver.resolve(inventory,original);
					if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
					ItemStack[] fallbackResult=fallbackRemainders==null ? null : MixerRemainderPlan.plan(inventory,original,fallbackRemainders);
					if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
					chooseOriginal=fallbackResult!=null; initialRemaindersFit=chooseOriginal;
				}
			}
			if(chooseOriginal) selectedPlan=original;
		}
		if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		// Do not pay for a new operation which cannot currently store its remainders.
		// An already paid or restored operation keeps its existing reservation instead.
		if(noContainer==null && progress==0 && pending==null)
		{
			if(!checkedInitialRemainders)
			{
				ItemStack[][] leftovers=MixerRemainderResolver.resolve(inventory,selectedPlan);
				if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
				ItemStack[] result=leftovers==null ? null : MixerRemainderPlan.plan(inventory,selectedPlan,leftovers);
				if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
				initialRemaindersFit=result!=null;
			}
			if(!initialRemaindersFit)
			{
				for(int slot=0;slot<inventory.length;slot++) if(inventory[slot]!=null)
				{
					int[] alternative=selected.planExcludingSlot(selectedInput,inventory,slot);
					if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
					if(alternative==null || Arrays.equals(alternative,selectedPlan)) continue;
					ItemStack[][] remains=MixerRemainderResolver.resolve(inventory,alternative);
					if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
					ItemStack[] result=remains==null ? null : MixerRemainderPlan.plan(inventory,alternative,remains);
					if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
					if(result!=null) { selectedPlan=alternative;excludedSlot=slot;initialRemaindersFit=true;break; }
				}
			}
			if(!initialRemaindersFit)
			{
				// Eight input slots have at most 28 pairs; remain bounded per tick.
				int attempted=0;
				for(int a=0;a<inventory.length && !initialRemaindersFit && attempted<28;a++) if(inventory[a]!=null)
					for(int b=a+1;b<inventory.length && attempted<28;b++) if(inventory[b]!=null)
					{
						attempted++;
						int[] alternative=selected.planExcludingSlots(selectedInput,inventory,a,b);
						if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
						if(alternative==null || Arrays.equals(alternative,selectedPlan))continue;
						ItemStack[][] remains=MixerRemainderResolver.resolve(inventory,alternative);
						if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
						ItemStack[] result=remains==null?null:MixerRemainderPlan.plan(inventory,alternative,remains);
						if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
						if(result!=null) { selectedPlan=alternative;excludedSlot=a;secondExcludedSlot=b;initialRemaindersFit=true;break; }
					}
			}
			if(!initialRemaindersFit) { clear(); return Result.PAUSED; }
		}
		boolean usedAlternate=!Arrays.equals(selectedPlan,selected.planPreferred(selectedInput,inventory));
		if (!context.valid(inventory) || !MixerRecipe.isRegistered(selected) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		ItemStack[] selectedItems=snapshotItems(inventory,selectedPlan);
		if (selectedItems==null || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		boolean lostProgress = false;
		if (selected != recipe || input == null || !input.isFluidEqual(selectedInput) || !Arrays.equals(plan, selectedPlan)
				|| !sameItems(reservedItems,selectedItems))
		{
			int restoredProgress = matchesPending(selected, selectedInput, selectedPlan, selectedItems) ? pending.getInteger("progress") : 0;
			lostProgress = hasPaidProgress() && restoredProgress == 0;
			recipe = selected; input = selectedInput; plan = selectedPlan; reservedItems = selectedItems; progress = restoredProgress; pending = null;
		}
		int duration = recipe.getProcessTime();
		int totalEnergy = recipe.getEnergy();
		int cost = (int)(((long)totalEnergy*(progress+1))/duration - ((long)totalEnergy*progress)/duration);
		boolean canPay=cost<=0 || energy.extractEnergy(cost, true)==cost;
		if (!context.valid(inventory) || !MixerRecipe.isRegistered(recipe) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		if (!canPay) return lostProgress ? Result.RESET : Result.PAUSED;
		ItemStack[] completed=null;
		int[] completionPlan=plan;
		if (progress+1 == duration)
		{
			ItemStack[][] remainders=MixerRemainderResolver.resolve(inventory,plan);
			if (remainders!=null) completed=MixerRemainderPlan.plan(inventory,plan,remainders);
			if (!context.valid(inventory) || !MixerRecipe.isRegistered(recipe) || !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
			if (completed==null) return lostProgress ? Result.RESET : Result.PAUSED;
		}
		// Recipe matching can depend on a mutable Ore Dictionary. Container and energy
		// callbacks may change it without modifying the guarded inventory itself.
		int[] verified=excludedSlot>=0 ? recipe.planExcludingSlots(input,inventory,excludedSlot,secondExcludedSlot) : usedAlternate ? recipe.planWithRemainders(input,inventory) : recipe.planPreferred(input,inventory);
		if (!Arrays.equals(completionPlan,verified) || !context.valid(inventory) || !MixerRecipe.isRegistered(recipe)
				|| !guard.unchanged(tank,energy,inventory)) { clear(); return Result.RESET; }
		// If actual extraction lies or invokes a callback, do not grant unpaid output.
		if (cost > 0 && energy.extractEnergy(cost, false) != cost) { clear(); return Result.RESET; }
		verified=excludedSlot>=0 ? recipe.planExcludingSlots(input,inventory,excludedSlot,secondExcludedSlot) : usedAlternate ? recipe.planWithRemainders(input,inventory) : recipe.planPreferred(input,inventory);
		if (!Arrays.equals(completionPlan,verified) || !context.valid(inventory) || !MixerRecipe.isRegistered(recipe)
				|| !guard.unchangedWithEnergy(tank,energy,inventory,initialEnergy-cost)) { clear(); return Result.RESET; }
		progress++;
		if (progress < duration) return Result.PROGRESSED;

		// All callbacks and validation precede the changes to the tank and inventory.
		tank.drain(input, true);
		for (int slot=0;slot<inventory.length;slot++) inventory[slot]=completed[slot];
		tank.fill(recipe.getFluidOutput(), true);
		clear();
		return Result.COMPLETED;
	}
}
