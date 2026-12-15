package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Basic extension point for 1.7.10 cloche crops. Register on both client and server during mod initialization. */
public final class GardenClocheRecipe
{
	/** Visual approximations only; they do not change crop processing. */
	public enum RenderStyle { CROSS, STACKED, BUSH, HANGING, THIN_STACK }
	private static final List<GardenClocheRecipe> RECIPES = new ArrayList<GardenClocheRecipe>();
	private static final List<BuiltinExclusion> BUILTIN_EXCLUSIONS = new ArrayList<BuiltinExclusion>();
	/** Opaque identity token: removing one script's exclusion cannot undo another's. */
	public static final class BuiltinExclusion
	{
		private final ItemStack seed, soil;
		private BuiltinExclusion(ItemStack seed,ItemStack soil) { this.seed=seed.copy(); this.soil=soil==null?null:soil.copy(); }
	}
	private static boolean concrete(ItemStack stack)
	{ return stack!=null && stack.getItem()!=null && stack.stackSize>0 && stack.getItemDamage()>=0 && stack.getItemDamage()!=OreDictionary.WILDCARD_VALUE; }
	/** Disable built-in matching for an exact seed and optional exact soil; NBT is ignored as in built-ins. */
	public static synchronized BuiltinExclusion excludeBuiltin(ItemStack seed,ItemStack soil)
	{
		if(!concrete(seed) || (soil!=null && !concrete(soil)) || BUILTIN_EXCLUSIONS.size()>=4096) return null;
		BuiltinExclusion exclusion=new BuiltinExclusion(seed,soil); BUILTIN_EXCLUSIONS.add(exclusion); return exclusion;
	}
	public static synchronized boolean removeBuiltinExclusion(BuiltinExclusion exclusion)
	{ return exclusion!=null && BUILTIN_EXCLUSIONS.remove(exclusion); }
	public static synchronized boolean isBuiltinExcluded(ItemStack seed,ItemStack soil)
	{
		if(!concrete(seed) || !concrete(soil)) return false;
		for(BuiltinExclusion exclusion:BUILTIN_EXCLUSIONS)
			if(exclusion.seed.getItem()==seed.getItem() && exclusion.seed.getItemDamage()==seed.getItemDamage()
					&& (exclusion.soil==null || (exclusion.soil.getItem()==soil.getItem() && exclusion.soil.getItemDamage()==soil.getItemDamage()))) return true;
		return false;
	}

	private final ItemStack seed, soil;
	private final String soilOre;
	private final ItemStack[] outputs;
	private final Block renderBlock, renderTop;
	private final RenderStyle renderStyle;
	private final int minStage, maxStage, stageStep, growthPercent, resetPercent, growthDivisor;
	private final boolean fertilizerEffective;
	private GardenClocheRecipe(ItemStack seed, ItemStack soil, String soilOre, ItemStack[] outputs, Block renderBlock, int maxStage, Block renderTop, int growthPercent, int resetPercent)
	{ this(seed,soil,soilOre,outputs,renderBlock,maxStage,renderTop,growthPercent,resetPercent,1,true,0,1,renderTop==null?RenderStyle.CROSS:RenderStyle.STACKED); }
	private GardenClocheRecipe(ItemStack seed, ItemStack soil, String soilOre, ItemStack[] outputs, Block renderBlock, int maxStage, Block renderTop, int growthPercent, int resetPercent, int growthDivisor, boolean fertilizerEffective, int minStage, int stageStep, RenderStyle renderStyle)
	{
		this.renderStyle=renderStyle;
		this.renderTop = renderTop;
		this.seed = seed.copy(); this.soil = soil==null ? null : soil.copy(); this.soilOre=soilOre;
		this.outputs = copyOutputs(outputs);
		this.renderBlock = renderBlock; this.minStage=minStage; this.maxStage = maxStage; this.stageStep=stageStep;
		this.growthPercent=growthPercent; this.resetPercent=resetPercent; this.growthDivisor=growthDivisor; this.fertilizerEffective=fertilizerEffective;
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
		if (soil == null || soil.getItem() == null || soil.stackSize <= 0) throw new IllegalArgumentException("Invalid cloche soil");
		validate(seed,outputs,maxStage,growthPercent,resetPercent);
		return new GardenClocheRecipe(seed, soil, null, outputs, renderBlock, maxStage, null, growthPercent, resetPercent);
	}
	/** Ore soil is resolved dynamically, so entries registered after the crop also work. */
	public static GardenClocheRecipe createOreSoilGrowthRecipe(ItemStack seed, String oreName, ItemStack[] outputs, Block renderBlock, int maxStage, int growthPercent, int resetPercent)
	{
		if (oreName==null || oreName.trim().length()==0 || !oreName.equals(oreName.trim())) throw new IllegalArgumentException("Invalid cloche ore soil name");
		validate(seed,outputs,maxStage,growthPercent,resetPercent);
		return new GardenClocheRecipe(seed,null,oreName,outputs,renderBlock,maxStage,null,growthPercent,resetPercent);
	}
	private static void validate(ItemStack seed,ItemStack[] outputs,int maxStage,int growthPercent,int resetPercent)
	{
		if (seed == null || seed.getItem() == null || seed.stackSize <= 0
				|| outputs == null || outputs.length == 0 || outputs.length > 4 || maxStage < 0 || maxStage > 15
				|| growthPercent<25 || growthPercent>400 || resetPercent<0 || resetPercent>99)
			throw new IllegalArgumentException("Invalid garden cloche recipe");
		for (ItemStack output : outputs)
			if (output == null || output.getItem() == null || output.stackSize <= 0 || output.stackSize > output.getMaxStackSize() || output.getItemDamage() == OreDictionary.WILDCARD_VALUE)
				throw new IllegalArgumentException("Invalid garden cloche output");
	}
	/** Copy a recipe with fractional tick progress; divisor 1 preserves the original rate. */
	public static GardenClocheRecipe withGrowthDivisor(GardenClocheRecipe recipe,int divisor)
	{
		if(recipe==null || divisor<1 || divisor>1000) throw new IllegalArgumentException("Invalid cloche growth divisor");
		return new GardenClocheRecipe(recipe.seed,recipe.soil,recipe.soilOre,recipe.outputs,recipe.renderBlock,recipe.maxStage,recipe.renderTop,recipe.growthPercent,recipe.resetPercent,divisor,recipe.fertilizerEffective,recipe.minStage,recipe.stageStep,recipe.renderStyle);
	}
	/** Copy a recipe with or without fertilizer speed effects; resources are still consumed. */
	public static GardenClocheRecipe withFertilizerEffect(GardenClocheRecipe recipe,boolean effective)
	{
		if(recipe==null) throw new IllegalArgumentException("Missing cloche recipe");
		return new GardenClocheRecipe(recipe.seed,recipe.soil,recipe.soilOre,recipe.outputs,recipe.renderBlock,recipe.maxStage,recipe.renderTop,recipe.growthPercent,recipe.resetPercent,recipe.growthDivisor,effective,recipe.minStage,recipe.stageStep,recipe.renderStyle);
	}
	/** Copy a cross-plane recipe with an explicit, bounded metadata sequence for rendering. */
	public static GardenClocheRecipe withRenderStages(GardenClocheRecipe recipe,int first,int last,int step)
	{
		if(recipe==null || recipe.renderBlock==null || recipe.renderTop!=null || first<0 || last>15
				|| first>last || step<1 || step>15 || (last-first)%step!=0)
			throw new IllegalArgumentException("Invalid cloche render stages");
		return new GardenClocheRecipe(recipe.seed,recipe.soil,recipe.soilOre,recipe.outputs,recipe.renderBlock,last,null,
				recipe.growthPercent,recipe.resetPercent,recipe.growthDivisor,recipe.fertilizerEffective,first,step,recipe.renderStyle);
	}
	/** Return a defensive copy with a supported rendering style; simulation remains unchanged. */
	public static GardenClocheRecipe withRenderStyle(GardenClocheRecipe recipe,RenderStyle style)
	{
		if(recipe==null || style==null || recipe.renderBlock==null
				|| ((style==RenderStyle.STACKED || style==RenderStyle.THIN_STACK) != (recipe.renderTop!=null)))
			throw new IllegalArgumentException("Invalid cloche render style");
		return new GardenClocheRecipe(recipe.seed,recipe.soil,recipe.soilOre,recipe.outputs,recipe.renderBlock,recipe.maxStage,recipe.renderTop,
				recipe.growthPercent,recipe.resetPercent,recipe.growthDivisor,recipe.fertilizerEffective,recipe.minStage,recipe.stageStep,style);
	}
	public RenderStyle getRenderStyle() { return renderStyle; }
	public static synchronized boolean registerRecipe(GardenClocheRecipe recipe)
	{
		if (recipe == null || RECIPES.contains(recipe)) return false;
		RECIPES.add(recipe); return true;
	}
	/** Register a concrete seed/soil pair only when no existing recipe already matches it. */
	public static synchronized boolean registerConcreteIfAbsent(GardenClocheRecipe recipe)
	{
		if(recipe==null || recipe.soilOre!=null || !concrete(recipe.seed) || !concrete(recipe.soil)) return false;
		return find(recipe.seed,recipe.soil)==null && registerRecipe(recipe);
	}
	public static synchronized boolean removeRecipe(GardenClocheRecipe recipe) { return RECIPES.remove(recipe); }
	/** Restores a removed entry at its previous priority, bounded by the current registry size. */
	public static synchronized boolean restoreRecipeAt(GardenClocheRecipe recipe,int index)
	{
		if(recipe==null || RECIPES.contains(recipe) || index<0) return false;
		RECIPES.add(Math.min(index,RECIPES.size()),recipe); return true;
	}
	/** Tests a concrete input pair with the same semantics as the normal lookup. */
	public boolean matchesInputs(ItemStack seed,ItemStack soil) { return matches(this.seed,seed) && matchesSoil(soil); }
	/** Test a concrete seed independently of its soil, using the normal lookup rules. */
	public boolean matchesSeed(ItemStack seed) { return matches(this.seed,seed); }
	/** Test one produced item by identity, metadata and NBT, ignoring output count. */
	public boolean produces(ItemStack stack)
	{
		if(stack==null || stack.getItem()==null || stack.stackSize<=0) return false;
		for(ItemStack output:outputs)
			if(output.getItem()==stack.getItem() && output.getItemDamage()==stack.getItemDamage()
					&& ItemStack.areItemStackTagsEqual(output,stack)) return true;
		return false;
	}



	/** Construct a stacked plant on copies without modifying the recipe registry. */
	public static GardenClocheRecipe createStackedGrowthRecipe(ItemStack seed, ItemStack soil, ItemStack[] outputs, Block stem, Block top, int growthPercent, int resetPercent)
	{
		if (stem == null || top == null) throw new IllegalArgumentException("Missing stacked cloche plant blocks");
		GardenClocheRecipe validated=createGrowthRecipe(seed,soil,outputs,stem,0,growthPercent,resetPercent);
		return new GardenClocheRecipe(validated.seed,validated.soil,null,validated.outputs,stem,0,top,growthPercent,resetPercent);
	}
	/** Ore-soil variant for three-section plants with an optional growth policy. */
	public static GardenClocheRecipe createOreSoilStackedGrowthRecipe(ItemStack seed, String oreName, ItemStack[] outputs, Block stem, Block top, int growthPercent, int resetPercent)
	{
		if(stem==null || top==null) throw new IllegalArgumentException("Missing stacked cloche plant blocks");
		GardenClocheRecipe validated=createOreSoilGrowthRecipe(seed,oreName,outputs,stem,0,growthPercent,resetPercent);
		return new GardenClocheRecipe(validated.seed,null,oreName,validated.outputs,stem,0,top,growthPercent,resetPercent);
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
	/** Ore Dictionary membership follows Forge metadata matching and ignores NBT. */
	public boolean matchesSoil(ItemStack stack)
	{
		if(soilOre==null) return matches(soil,stack);
		if(stack==null || stack.getItem()==null || stack.stackSize<=0) return false;
		for(int id:OreDictionary.getOreIDs(stack)) if(soilOre.equals(OreDictionary.getOreName(id))) return true;
		return false;
	}
	public static synchronized boolean isSoil(ItemStack stack)
	{
		for (GardenClocheRecipe recipe : RECIPES) if (recipe.matchesSoil(stack)) return true;
		return false;
	}
	public static synchronized GardenClocheRecipe find(ItemStack seed, ItemStack soil)
	{
		for (GardenClocheRecipe recipe : RECIPES)
			if (matches(recipe.seed, seed) && recipe.matchesSoil(soil)) return recipe;
		return null;
	}
	/** Snapshot for recipe viewers. Returned inputs and outputs are defensive copies. */
	/** Change exact registered outputs without changing the seed, soil, growth or priority. */
	public static synchronized int replaceOutputsExact(ItemStack source,ItemStack replacement)
	{
		if(!concrete(source) || !concrete(replacement) || !ItemStack.areItemStackTagsEqual(source,replacement))return 0;
		int count=0;
		for(GardenClocheRecipe recipe:RECIPES)if(recipe!=null)
			for(int i=0;i<recipe.outputs.length;i++)
			{
				ItemStack old=recipe.outputs[i];
				if(old!=null && old.getItem()==source.getItem() && old.getItemDamage()==source.getItemDamage()
						&& ItemStack.areItemStackTagsEqual(old,source) && old.stackSize>0)
				{
					ItemStack copy=replacement.copy();copy.stackSize=old.stackSize;
					if(copy.stackSize>copy.getMaxStackSize())continue;
					recipe.outputs[i]=copy;count++;
				}
			}
		return count;
	}
	public static synchronized List<GardenClocheRecipe> getRecipes() { return new ArrayList<GardenClocheRecipe>(RECIPES); }
	public ItemStack getSeed() { return seed.copy(); }
	/** Null when this recipe uses an ore name instead of a specific stack. */
	public ItemStack getSoil() { return soil==null ? null : soil.copy(); }
	public String getSoilOre() { return soilOre; }
	/** Bounded display examples; actual matching is not limited to this list. */
	public List<ItemStack> getSoilExamples()
	{
		List<ItemStack> result=new ArrayList<ItemStack>();
		if(soilOre==null) { result.add(soil.copy()); return result; }
		int inspected=0;
		for(ItemStack candidate:OreDictionary.getOres(soilOre,false))
		{
			if(inspected++>=32) break;
			if(candidate!=null && candidate.getItem()!=null && candidate.stackSize>0) result.add(candidate.copy());
		}
		return result;
	}
	public ItemStack[] getOutputs() { return copyOutputs(outputs); }
	public Block getRenderBlock() { return renderBlock; }
	public int getMaxStage() { return maxStage; }
	public int getMinStage() { return minStage; }
	public int getStageStep() { return stageStep; }
	/** Clamp malformed visual progress and never request out-of-range block metadata. */
	public int getRenderStage(float progress)
	{
		if(Float.isNaN(progress)) progress=0;
		progress=Math.max(0f,Math.min(1f,progress));
		return minStage+Math.round(progress*((maxStage-minStage)/stageStep))*stageStep;
	}
	public int getGrowthPercent() { return growthPercent; }
	public int getGrowthDivisor() { return growthDivisor; }
	public boolean isFertilizerEffective() { return fertilizerEffective; }
	public int getResetPercent() { return resetPercent; }
	/** Null for the original cross-plane renderer. */
	public Block getRenderTop() { return renderTop; }
}
