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
	private final Block renderBlock;
	private final int maxStage;
	private GardenClocheRecipe(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block renderBlock, int maxStage)
	{
		this.seed = seed.copy(); this.soil = soil.copy();
		this.outputs = copyOutputs(outputs);
		this.renderBlock = renderBlock; this.maxStage = maxStage;
	}
	/** Stack metadata may be OreDictionary.WILDCARD_VALUE; NBT is matched exactly. */
	public static synchronized void register(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block renderBlock, int maxStage)
	{
		if (seed == null || soil == null || seed.getItem() == null || soil.getItem() == null || seed.stackSize <= 0 || soil.stackSize <= 0
				|| outputs == null || outputs.length == 0 || outputs.length > 4 || maxStage < 0 || maxStage > 15)
			throw new IllegalArgumentException("Invalid garden cloche recipe");
		for (ItemStack output : outputs)
			if (output == null || output.getItem() == null || output.stackSize <= 0 || output.stackSize > output.getMaxStackSize())
				throw new IllegalArgumentException("Invalid garden cloche output");
		RECIPES.add(new GardenClocheRecipe(seed, soil, outputs, renderBlock, maxStage));
	}
	private static ItemStack[] copyOutputs(ItemStack[] values)
	{
		ItemStack[] copy = new ItemStack[values.length];
		for (int i = 0; i < values.length; i++) copy[i] = values[i].copy();
		return copy;
	}
	private static boolean matches(ItemStack expected, ItemStack actual)
	{
		return actual != null && expected.getItem() == actual.getItem()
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
	public ItemStack[] getOutputs() { return copyOutputs(outputs); }
	public Block getRenderBlock() { return renderBlock; }
	public int getMaxStage() { return maxStage; }
}
