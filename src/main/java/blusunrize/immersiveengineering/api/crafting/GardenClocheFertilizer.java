package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Optional solid fertilizers for the 1.7.10 cloche. Register identically on both sides. */
public final class GardenClocheFertilizer
{
	private static final List<GardenClocheFertilizer> ENTRIES = new ArrayList<GardenClocheFertilizer>();
	private final ItemStack ingredient;
	private final float multiplier;
	private GardenClocheFertilizer(ItemStack ingredient, float multiplier)
	{
		this.ingredient = ingredient.copy();
		this.multiplier = multiplier;
	}
	/** Matches item, metadata (wildcard supported), and exact NBT. First registration wins. */
	public static synchronized void register(ItemStack ingredient, float multiplier)
	{
		if (ingredient == null || ingredient.getItem() == null || ingredient.stackSize <= 0
				|| Float.isNaN(multiplier) || Float.isInfinite(multiplier) || multiplier < 1f || multiplier > 4f)
			throw new IllegalArgumentException("Invalid cloche fertilizer");
		ENTRIES.add(new GardenClocheFertilizer(ingredient, multiplier));
	}
	/** Returns zero when no registered fertilizer matches. */
	public static synchronized float findMultiplier(ItemStack stack)
	{
		if (stack == null || stack.stackSize <= 0) return 0f;
		for (GardenClocheFertilizer entry : ENTRIES)
			if (entry.ingredient.getItem() == stack.getItem()
					&& (entry.ingredient.getItemDamage() == OreDictionary.WILDCARD_VALUE || entry.ingredient.getItemDamage() == stack.getItemDamage())
					&& ItemStack.areItemStackTagsEqual(entry.ingredient, stack)) return entry.multiplier;
		return 0f;
	}
}
