/* Based on Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.ApiUtils;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Recipe registry and input planner for the 1.7.10 mixer port. Does not create a machine. */
public final class MixerRecipe
{
	private static final List<MixerRecipe> RECIPES = new ArrayList<MixerRecipe>();
	private final FluidStack input, output;
	private final Object[] ingredients;
	private final int[] amounts;
	private final int energy;

	private MixerRecipe(FluidStack output, FluidStack input, Object[] items, int energy)
	{
		if (input == null || output == null || input.getFluid() == null || output.getFluid() == null
				|| input.amount <= 0 || output.amount <= 0 || energy <= 0 || items == null || items.length > 64)
			throw new IllegalArgumentException("Invalid mixer recipe");
		this.input = input.copy(); this.output = output.copy(); this.energy = energy;
		ingredients = new Object[items.length]; amounts = new int[items.length];
		for (int i = 0; i < items.length; i++)
		{
			Object item = items[i];
			if (item instanceof Item) item = new ItemStack((Item)item);
			if (item instanceof Block) item = new ItemStack((Block)item);
			if (item instanceof ItemStack)
			{
				ItemStack stack = (ItemStack)item;
				if (stack.getItem() == null || stack.stackSize <= 0) throw new IllegalArgumentException("Invalid mixer ingredient");
				amounts[i] = stack.stackSize; ingredients[i] = stack.copy();
			}
			else if (item instanceof String && !((String)item).isEmpty())
			{
				amounts[i] = 1; ingredients[i] = item;
			}
			else throw new IllegalArgumentException("Mixer ingredient must be an item, block, stack or ore dictionary name");
		}
	}
	/** ItemStack ingredients carry their required count; ore dictionary names require one item each. */
	public static synchronized MixerRecipe addRecipe(FluidStack output, FluidStack input, Object[] items, int energy)
	{
		MixerRecipe recipe = createRecipe(output, input, items, energy);
		registerRecipe(recipe); return recipe;
	}
	/** Construct without registering, for transactional integrations such as MineTweaker. */
	public static MixerRecipe createRecipe(FluidStack output, FluidStack input, Object[] items, int energy)
	{
		return new MixerRecipe(output, input, items, energy);
	}
	public static synchronized boolean registerRecipe(MixerRecipe recipe)
	{
		if (recipe == null || RECIPES.contains(recipe)) return false;
		RECIPES.add(recipe); return true;
	}
	public static synchronized boolean removeRecipe(MixerRecipe recipe) { return RECIPES.remove(recipe); }
	/** Positions preserve priority when the scripting system undoes removal in reverse order. */
	public static final class RemovedRecipe
	{
		private final MixerRecipe recipe; private final int index;
		private RemovedRecipe(MixerRecipe recipe, int index) { this.recipe=recipe; this.index=index; }
	}
	public static synchronized List<RemovedRecipe> removeByOutput(FluidStack output)
	{
		if (output == null || output.getFluid() == null) throw new IllegalArgumentException("Missing output fluid");
		List<RemovedRecipe> removed = new ArrayList<RemovedRecipe>();
		for (int i=RECIPES.size()-1; i>=0; i--)
			if (RECIPES.get(i).output.isFluidEqual(output)) removed.add(0, new RemovedRecipe(RECIPES.remove(i), i));
		return removed;
	}
	/** Select registered recipes by exact fluid type and NBT; amounts are intentionally ignored. */
	public static synchronized List<RemovedRecipe> removeByFluids(FluidStack input,FluidStack output)
	{
		if ((input==null && output==null) || (input!=null && input.getFluid()==null) || (output!=null && output.getFluid()==null))
			throw new IllegalArgumentException("Missing mixer fluid selector");
		List<RemovedRecipe> removed=new ArrayList<RemovedRecipe>();
		for(int i=RECIPES.size()-1;i>=0;i--)
		{
			MixerRecipe recipe=RECIPES.get(i);
			if((input==null || recipe.input.isFluidEqual(input)) && (output==null || recipe.output.isFluidEqual(output)))
				removed.add(0,new RemovedRecipe(RECIPES.remove(i),i));
		}
		return removed;
	}
	/** Remove all recipes while preserving their original priority for undo. */
	public static synchronized List<RemovedRecipe> removeAll()
	{
		List<RemovedRecipe> removed = new ArrayList<RemovedRecipe>();
		for (int i=0; i<RECIPES.size(); i++) removed.add(new RemovedRecipe(RECIPES.get(i),i));
		RECIPES.clear();
		return removed;
	}
	public static synchronized void restoreRemoved(List<RemovedRecipe> removed)
	{
		if (removed == null) return;
		for (RemovedRecipe entry : removed)
			if (entry != null && !RECIPES.contains(entry.recipe)) RECIPES.add(Math.min(entry.index,RECIPES.size()),entry.recipe);
	}
	public static synchronized MixerRecipe findRecipe(FluidStack fluid, ItemStack[] slots)
	{
		for (MixerRecipe recipe : RECIPES) if (recipe.plan(fluid, slots) != null) return recipe;
		return null;
	}
	/** Finds the first matching recipe whose result fits the shared tank after input is consumed. */
	public static synchronized MixerRecipe findRecipeThatFits(FluidStack fluid, ItemStack[] slots, int totalFluid, int capacity)
	{
		if (fluid==null || fluid.getFluid()==null || fluid.amount<=0 || totalFluid < fluid.amount || capacity < 0 || totalFluid > capacity) return null;
		for (MixerRecipe recipe : RECIPES)
			if ((long)totalFluid - recipe.input.amount + recipe.output.amount <= capacity && recipe.plan(fluid, slots) != null)
				return recipe;
		return null;
	}
	/** Internal processing lookup permitting containers; completion must return all remainders safely. */
	public static synchronized MixerRecipe findRecipeWithRemaindersThatFits(FluidStack fluid, ItemStack[] slots, int totalFluid, int capacity)
	{
		if (fluid==null || fluid.getFluid()==null || fluid.amount<=0 || totalFluid < fluid.amount || capacity < 0 || totalFluid > capacity) return null;
		for (MixerRecipe recipe : RECIPES)
			if ((long)totalFluid-recipe.input.amount+recipe.output.amount<=capacity && recipe.planPreferred(fluid,slots)!=null) return recipe;
		return null;
	}
	public static synchronized boolean isRegistered(MixerRecipe recipe) { return RECIPES.contains(recipe); }
	public int[] planWithRemainders(FluidStack fluid, ItemStack[] slots) { return plan(fluid,slots,true); }
	/** Bounded alternative: omit one input slot while retaining compact allocation. */
	public int[] planExcludingSlot(FluidStack fluid, ItemStack[] slots, int excluded)
	{ return planExcludingSlots(fluid,slots,excluded,-1); }
	/** As above, optionally exclude a second slot; does not modify the inventory. */
	public int[] planExcludingSlots(FluidStack fluid, ItemStack[] slots, int first, int second)
	{
		if(slots==null || first<0 || first>=slots.length || second < -1 || second>=slots.length || second==first) return null;
		ItemStack[] copy=slots.clone(); copy[first]=null;
		if(second>=0)copy[second]=null;
		return plan(fluid,copy,true,true);
	}
	/** Prefer an allocation without containers; retain the same recipe priority. */
	public int[] planPreferred(FluidStack fluid, ItemStack[] slots)
	{
		int[] withoutContainers=plan(fluid,slots,false);
		return withoutContainers!=null ? withoutContainers : plan(fluid,slots,true,true);
	}
	private static boolean hasContainer(ItemStack stack)
	{
		ItemStack probe=stack.copy(); probe.stackSize=1;
		return probe.getItem().hasContainerItem(probe);
	}
	/** Returns per-slot consumption without changing the input; container items are excluded to avoid losing their remainder. */
	public int[] plan(FluidStack fluid, ItemStack[] slots)
	{ return plan(fluid,slots,false); }
	private int[] plan(FluidStack fluid, ItemStack[] slots, boolean includeContainers)
	{ return plan(fluid,slots,includeContainers,false); }
	/** When containers are unavoidable, prefer smaller stacks to make room for remainders. */
	private int[] plan(FluidStack fluid, ItemStack[] slots, boolean includeContainers, boolean compact)
	{
		if (fluid == null || !fluid.containsFluid(input) || slots == null || slots.length > 64) return null;
		int[] available = new int[slots.length];
		boolean[][] matches = new boolean[ingredients.length][slots.length];
		for (int j = 0; j < slots.length; j++)
		{
			ItemStack stack=slots[j];
			if (stack != null && stack.getItem() != null && stack.stackSize > 0
					&& (includeContainers || !hasContainer(stack)))
			{
				available[j] = stack.stackSize;
				for (int i = 0; i < ingredients.length; i++)
				{
					Object ingredient = ingredients[i];
					if (ingredient instanceof String) ingredient = OreDictionary.getOres((String)ingredient);
					matches[i][j] = ApiUtils.stackMatchesObject(stack, ingredient);
				}
			}
		}
		return compact ? MixerIngredientAllocation.allocateCompact(amounts,available,matches)
				: MixerIngredientAllocation.allocate(amounts,available,matches);
	}
	/** Add an exact alternative without changing the recipe identity or ingredient cost.
	 * Intended for startup integrations; ore dictionary ingredients are never modified. */
	public synchronized boolean addExactIngredientAlternative(int index,ItemStack expected,ItemStack alternative)
	{
		if(index<0 || index>=ingredients.length || expected==null || alternative==null
				|| expected.getItem()==null || alternative.getItem()==null || expected.hasTagCompound()
				|| alternative.hasTagCompound() || alternative.stackSize<=0 || !(ingredients[index] instanceof ItemStack)) return false;
		ItemStack existing=(ItemStack)ingredients[index];
		if(existing.stackSize!=expected.stackSize || !ItemStack.areItemStacksEqual(existing,expected)
				|| existing.isItemEqual(alternative))return false;
		ItemStack target=alternative.copy();target.stackSize=amounts[index];
		ArrayList<ItemStack> choices=new ArrayList<ItemStack>();choices.add(existing.copy());choices.add(target);
		ingredients[index]=choices;return true;
	}
	/** A snapshot for recipe viewers; mutable stacks are copied. */
	public static synchronized List<MixerRecipe> getRecipes() { return new ArrayList<MixerRecipe>(RECIPES); }
	public Object[] getIngredients()
	{
		Object[] copy = new Object[ingredients.length];
		for (int i=0; i<copy.length; i++) {
			if(ingredients[i] instanceof ItemStack) copy[i]=((ItemStack)ingredients[i]).copy();
			else if(ingredients[i] instanceof ArrayList) {
				ArrayList<ItemStack> choices=new ArrayList<ItemStack>();
				for(Object choice:(ArrayList<?>)ingredients[i])choices.add(((ItemStack)choice).copy());
				copy[i]=choices;
			} else copy[i]=ingredients[i];
		}
		return copy;
	}
	/** Same item rules as planning, independent of the required stack size. */
	public boolean acceptsIngredient(ItemStack stack)
	{
		if (stack == null || stack.getItem() == null || stack.stackSize <= 0) return false;
		for (Object ingredient : ingredients)
		{
			Object match = ingredient instanceof String ? OreDictionary.getOres((String)ingredient) : ingredient;
			if (ApiUtils.stackMatchesObject(stack, match)) return true;
		}
		return false;
	}
	public FluidStack getFluidInput() { return input.copy(); }
	public FluidStack getFluidOutput() { return output.copy(); }
	public int getEnergy() { return energy; }
	/** As in 1.12.2, the base processing time is the output volume in ticks. */
	public int getProcessTime() { return output.amount; }
}
