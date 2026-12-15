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
	/** Add only if the same exact stack is not already registered; ore and wildcard entries keep their priority. */
	public static synchronized boolean registerExactIfAbsent(ItemStack ingredient,float multiplier)
	{
		GardenClocheFertilizer entry=createEntry(ingredient,multiplier);
		for(GardenClocheFertilizer existing:ENTRIES)
			if(existing.ingredient!=null && existing.ingredient.getItem()==entry.ingredient.getItem()
					&& existing.ingredient.getItemDamage()==entry.ingredient.getItemDamage()
					&& ItemStack.areItemStackTagsEqual(existing.ingredient,entry.ingredient)) return false;
		return registerEntry(entry);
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

	/** Snapshot and priority-preserving restoration for reversible integrations. */
	public static synchronized List<GardenClocheFertilizer> getEntries() { return new ArrayList<GardenClocheFertilizer>(ENTRIES); }
	public static synchronized boolean restoreEntryAt(GardenClocheFertilizer entry,int index)
	{
		if(entry==null || index<0 || ENTRIES.contains(entry)) return false;
		ENTRIES.add(Math.min(index,ENTRIES.size()),entry); return true;
	}
	public boolean matches(ItemStack stack)
	{
		if(stack==null || stack.getItem()==null || stack.stackSize<=0) return false;
		if(oreName!=null)
		{
			for(int id:OreDictionary.getOreIDs(stack)) if(oreName.equals(OreDictionary.getOreName(id))) return true;
			return false;
		}
		return ingredient.getItem()==stack.getItem()
				&& (ingredient.getItemDamage()==OreDictionary.WILDCARD_VALUE || ingredient.getItemDamage()==stack.getItemDamage())
				&& ItemStack.areItemStackTagsEqual(ingredient,stack);
	}
	/** Returns zero when no registered fertilizer matches. */
	public static synchronized float findMultiplier(ItemStack stack)
	{
		for(GardenClocheFertilizer entry:ENTRIES) if(entry.matches(stack)) return entry.multiplier;
		return 0f;
	}
}
