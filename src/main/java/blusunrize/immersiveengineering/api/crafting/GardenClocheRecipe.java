package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Basic extension point for 1.7.10 cloche crops. Register on both client and server during mod initialization. */
public final class GardenClocheRecipe
{
	private static final List<GardenClocheRecipe> RECIPES = new ArrayList<GardenClocheRecipe>();
	private final ItemStack seed, soil;
	private final ItemStack[] outputs;
	private final Block renderBlock, renderTop;
	private final int maxStage, growthPercent, resetPercent;
	private GardenClocheRecipe(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block renderBlock, int maxStage, Block renderTop, int growthPercent, int resetPercent)
	{
		this.renderTop = renderTop;
		this.seed = seed.copy(); this.soil = soil.copy();
		this.outputs = copyOutputs(outputs);
		this.renderBlock = renderBlock; this.maxStage = maxStage;
		this.growthPercent=growthPercent; this.resetPercent=resetPercent;
	}
	/** Stack metadata may be OreDictionary.WILDCARD_VALUE; NBT is matched exactly. */
	public static synchronized void register(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block renderBlock, int maxStage)
	{
        registerRecipe(createRecipe(seed, soil, outputs, renderBlock, maxStage));
	}
	/** Construct without registering, for reversible integrations. */
	public static GardenClocheRecipe createRecipe(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block renderBlock, int maxStage)
	{ return createGrowthRecipe(seed,soil,outputs,renderBlock,maxStage,100,0); }
	/** Extra crop-specific speed and post-harvest progress for 1.7.10 integrations. */
	public static GardenClocheRecipe createGrowthRecipe(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block renderBlock, int maxStage, int growthPercent, int resetPercent)
	{
		if (seed == null || soil == null || seed.getItem() == null || soil.getItem() == null || seed.stackSize <= 0 || soil.stackSize <= 0
				|| outputs == null || outputs.length == 0 || outputs.length > 4 || maxStage < 0 || maxStage > 15
				|| growthPercent<25 || growthPercent>400 || resetPercent<0 || resetPercent>99)
			throw new IllegalArgumentException("Invalid garden cloche recipe");
		for (ItemStack output : outputs)
			if (output == null || output.getItem() == null || output.stackSize <= 0 || output.stackSize > output.getMaxStackSize() || output.getItemDamage() == OreDictionary.WILDCARD_VALUE)
				throw new IllegalArgumentException("Invalid garden cloche output");
		return new GardenClocheRecipe(seed, soil, outputs, renderBlock, maxStage, null, growthPercent, resetPercent);
	}
	public static synchronized boolean registerRecipe(GardenClocheRecipe recipe)
	{
		if (recipe == null || RECIPES.contains(recipe)) return false;
		RECIPES.add(recipe); return true;
	}
	public static synchronized boolean removeRecipe(GardenClocheRecipe recipe) { return RECIPES.remove(recipe); }

	/** Construct a stacked plant on copies without modifying the recipe registry. */
	public static GardenClocheRecipe createStackedGrowthRecipe(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block stem, Block top, int growthPercent, int resetPercent)
	{
		if (stem == null || top == null) throw new IllegalArgumentException("Missing stacked cloche plant blocks");
		GardenClocheRecipe validated=createGrowthRecipe(seed,soil,outputs,stem,0,growthPercent,resetPercent);
		return new GardenClocheRecipe(validated.seed,validated.soil,validated.outputs,stem,0,top,growthPercent,resetPercent);
	}
	/** Register a stacked plant with a distinct top block; both render blocks must exist. */
	public static synchronized void registerStacked(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block stem, Block top)
	{ registerRecipe(createStackedGrowthRecipe(seed,soil,outputs,stem,top,100,0)); }
	private static ItemStack[] copyOutputs(ItemStack[] values)
	{
		ItemStack[] copy = new ItemStack[values.length];
		for (int i = 0; i < values.length; i++) copy[i] = values[i].copy();
		return copy;
	}
	private static boolean matches(ItemStack expected, ItemStack actual)
	{
		return actual != null && actual.stackSize > 0 && expected.getItem() == actual.getItem()
				&& (expected.getItemDamage() == OreDictionary.WILDCARD_VALUE || expected.getItemDamage() == actual.getItemDamage())
				&& ItemStack.areItemStackTagsEqual(expected, actual);
	}
	public static synchronized boolean isSeed(ItemStack stack)
	{
		for (GardenClocheRecipe recipe : RECIPES) if (matches(recipe.seed, stack)) return true;
		return false;
	}
	public static synchronized boolean isSoil(ItemStack stack)
	{
		for (GardenClocheRecipe recipe : RECIPES) if (matches(recipe.soil, stack)) return true;
		return false;
	}
	public static synchronized GardenClocheRecipe find(ItemStack seed, ItemStack soil)
	{
		for (GardenClocheRecipe recipe : RECIPES)
			if (matches(recipe.seed, seed) && matches(recipe.soil, soil)) return recipe;
		return null;
	}
	/** Snapshot for recipe viewers. Returned inputs and outputs are defensive copies. */
	public static synchronized List<GardenClocheRecipe> getRecipes() { return new ArrayList<GardenClocheRecipe>(RECIPES); }
	public ItemStack getSeed() { return seed.copy(); }
	public ItemStack getSoil() { return soil.copy(); }
	public ItemStack[] getOutputs() { return copyOutputs(outputs); }
	public Block getRenderBlock() { return renderBlock; }
	public int getMaxStage() { return maxStage; }
	public int getGrowthPercent() { return growthPercent; }
	public int getResetPercent() { return resetPercent; }
	/** Null for the original cross-plane renderer. */
	public Block getRenderTop() { return renderTop; }
}
