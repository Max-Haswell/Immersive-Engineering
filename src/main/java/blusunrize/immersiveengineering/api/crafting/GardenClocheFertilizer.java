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
	private final String oreName;
	private final float multiplier;
	private GardenClocheFertilizer(ItemStack ingredient, String oreName, float multiplier)
	{
		this.ingredient = ingredient==null ? null : ingredient.copy();
		this.oreName=oreName;
		this.multiplier = multiplier;
	}
	/** Matches item, metadata (wildcard supported), and exact NBT. First registration wins. */
	public static synchronized void register(ItemStack ingredient, float multiplier)
	{
		registerEntry(createEntry(ingredient,multiplier));
	}
	/** Create an immutable entry without registering it, for reversible integrations. */
	public static GardenClocheFertilizer createEntry(ItemStack ingredient, float multiplier)
	{
		if (ingredient == null || ingredient.getItem() == null || ingredient.stackSize <= 0 || !validMultiplier(multiplier))
			throw new IllegalArgumentException("Invalid cloche fertilizer");
		return new GardenClocheFertilizer(ingredient,null,multiplier);
	}
	/** Ore entries are looked up dynamically and follow Forge's NBT-insensitive membership. */
	public static GardenClocheFertilizer createOreEntry(String oreName,float multiplier)
	{
		if(oreName==null || oreName.trim().length()==0 || !oreName.equals(oreName.trim()) || !validMultiplier(multiplier))
			throw new IllegalArgumentException("Invalid cloche ore fertilizer");
		return new GardenClocheFertilizer(null,oreName,multiplier);
	}
	public static synchronized void registerOre(String oreName,float multiplier)
	{ registerEntry(createOreEntry(oreName,multiplier)); }
	private static boolean validMultiplier(float value)
	{ return !Float.isNaN(value) && !Float.isInfinite(value) && value>=1f && value<=4f; }
	public static synchronized boolean registerEntry(GardenClocheFertilizer entry)
	{
		if (entry == null || ENTRIES.contains(entry)) return false;
		ENTRIES.add(entry); return true;
	}
	/** Removes only this entry, leaving matching registrations from other mods intact. */
	public static synchronized boolean removeEntry(GardenClocheFertilizer entry) { return ENTRIES.remove(entry); }

	/** Returns zero when no registered fertilizer matches. */
	public static synchronized float findMultiplier(ItemStack stack)
	{
		if (stack == null || stack.stackSize <= 0) return 0f;
		for (GardenClocheFertilizer entry : ENTRIES)
		{
			if(entry.oreName!=null)
			{
				for(int id:OreDictionary.getOreIDs(stack)) if(entry.oreName.equals(OreDictionary.getOreName(id))) return entry.multiplier;
			}
			else if (entry.ingredient.getItem() == stack.getItem()
					&& (entry.ingredient.getItemDamage() == OreDictionary.WILDCARD_VALUE || entry.ingredient.getItemDamage() == stack.getItemDamage())
					&& ItemStack.areItemStackTagsEqual(entry.ingredient, stack)) return entry.multiplier;
		}
		return 0f;
	}
}
