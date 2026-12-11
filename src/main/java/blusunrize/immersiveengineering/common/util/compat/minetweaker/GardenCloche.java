package blusunrize.immersiveengineering.common.util.compat.minetweaker;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import blusunrize.immersiveengineering.common.util.IELogger;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IItemStack;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/** A 1.7.10 port extension. Built-in recipes keep priority unless explicitly excluded. */
@ZenClass("mods.immersiveengineering.GardenCloche")
public final class GardenCloche
{
    private GardenCloche() {}
    /** No custom plant rendering; seed and soil remain in the machine. */
    @ZenMethod public static void addRecipe(IItemStack[] outputs, IItemStack seed, IItemStack soil)
    { add(outputs, seed, soil, null, 0); }
    /** Cross-plane crop rendering with metadata stages 0 through maxStage. */
    @ZenMethod public static void addRenderedRecipe(IItemStack[] outputs, IItemStack seed, IItemStack soil, IItemStack renderBlock, int maxStage)
    {
        ItemStack blockStack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=blockStack==null || blockStack.getItem()==null ? null : Block.getBlockFromItem(blockStack.getItem());
        if (block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        add(outputs,seed,soil,block,maxStage);
    }
    /** A reusable crop may retain some growth after harvest. Speed is relative to the server setting. */
    @ZenMethod public static void addGrowthRecipe(IItemStack[] outputs, IItemStack seed, IItemStack soil, int speedPercent, int resetPercent)
    { add(outputs,seed,soil,null,0,speedPercent,resetPercent); }
    @ZenMethod public static void addRenderedGrowthRecipe(IItemStack[] outputs, IItemStack seed, IItemStack soil, IItemStack renderBlock, int maxStage, int speedPercent, int resetPercent)
    {
        ItemStack blockStack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=blockStack==null || blockStack.getItem()==null ? null : Block.getBlockFromItem(blockStack.getItem());
        if (block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        add(outputs,seed,soil,block,maxStage,speedPercent,resetPercent);
    }
    /** Render metadata in an explicit arithmetic sequence, for example 4,5,6,7,8. */
    @ZenMethod public static void addStagedGrowthRecipe(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack renderBlock,
            int firstStage,int lastStage,int stageStep,int speedPercent,int resetPercent)
    { addStaged(outputs,seed,soil,null,renderBlock,firstStage,lastStage,stageStep,speedPercent,resetPercent); }
    /** Same renderer with a dynamically matched Ore Dictionary soil. */
    @ZenMethod public static void addStagedOreSoilGrowthRecipe(IItemStack[] outputs,IItemStack seed,String soilOre,IItemStack renderBlock,
            int firstStage,int lastStage,int stageStep,int speedPercent,int resetPercent)
    { addStaged(outputs,seed,null,soilOre,renderBlock,firstStage,lastStage,stageStep,speedPercent,resetPercent); }
    /** Styles: cross, bush, hanging. Does not alter processing or existing registrations. */
    @ZenMethod public static void addStyledStagedGrowthRecipe(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack renderBlock,
            int first,int last,int step,int speed,int reset,String style)
    { addStaged(outputs,seed,soil,null,renderBlock,first,last,step,speed,reset,style); }
    @ZenMethod public static void addStyledStagedOreSoilGrowthRecipe(IItemStack[] outputs,IItemStack seed,String soilOre,IItemStack renderBlock,
            int first,int last,int step,int speed,int reset,String style)
    { addStaged(outputs,seed,null,soilOre,renderBlock,first,last,step,speed,reset,style); }
    private static void addStaged(IItemStack[] outputs,IItemStack seed,IItemStack soil,String soilOre,IItemStack renderBlock,
            int first,int last,int step,int speed,int reset)
    { addStaged(outputs,seed,soil,soilOre,renderBlock,first,last,step,speed,reset,"cross"); }
    private static void addStaged(IItemStack[] outputs,IItemStack seed,IItemStack soil,String soilOre,IItemStack renderBlock,
            int first,int last,int step,int speed,int reset,String style)
    {
        GardenClocheRecipe.RenderStyle visual;
        if("cross".equals(style)) visual=GardenClocheRecipe.RenderStyle.CROSS;
        else if("bush".equals(style)) visual=GardenClocheRecipe.RenderStyle.BUSH;
        else if("hanging".equals(style)) visual=GardenClocheRecipe.RenderStyle.HANGING;
        else { IELogger.error("[GardenCloche] Unknown crop visual style"); return; }
        if(outputs==null || outputs.length==0 || outputs.length>4 || seed==null || (soil==null && soilOre==null))
        { IELogger.error("[GardenCloche] Invalid staged recipe arguments"); return; }
        ItemStack s=MTHelper.toStack(seed),ground=soil==null?null:MTHelper.toStack(soil);
        ItemStack render=renderBlock==null?null:MTHelper.toStack(renderBlock);
        Block block=render==null || render.getItem()==null?null:Block.getBlockFromItem(render.getItem());
        if(s==null || s.stackSize!=1 || (soil!=null && (ground==null || ground.stackSize!=1)) || block==null || block==Blocks.air)
        { IELogger.error("[GardenCloche] Invalid staged recipe inputs"); return; }
        ItemStack[] result=new ItemStack[outputs.length];
        for(int i=0;i<outputs.length;i++) result[i]=outputs[i]==null?null:MTHelper.toStack(outputs[i]);
        try
        {
            GardenClocheRecipe recipe=soilOre==null ? GardenClocheRecipe.createGrowthRecipe(s,ground,result,block,last,speed,reset)
                    : GardenClocheRecipe.createOreSoilGrowthRecipe(s,soilOre,result,block,last,speed,reset);
            MineTweakerAPI.apply(new Add(GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.withRenderStages(recipe,first,last,step),visual)));
        }
        catch(IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid staged recipe: "+failure.getMessage()); }
    }
    /** Stacked three-section crop; block metadata variants are not modelled. */
    @ZenMethod public static void addStackedGrowthRecipe(IItemStack[] outputs, IItemStack seed, IItemStack soil, IItemStack stemBlock, IItemStack topBlock, int speedPercent, int resetPercent)
    {
        ItemStack stemStack=stemBlock==null ? null : MTHelper.toStack(stemBlock), topStack=topBlock==null ? null : MTHelper.toStack(topBlock);
        Block stem=stemStack==null || stemStack.getItem()==null ? null : Block.getBlockFromItem(stemStack.getItem());
        Block top=topStack==null || topStack.getItem()==null ? null : Block.getBlockFromItem(topStack.getItem());
        if (stem==null || top==null || stem==Blocks.air || top==Blocks.air)
        { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent);
    }
    /** A narrower stacked visual, useful for bamboo-like stems. */
    @ZenMethod public static void addThinStackedGrowthRecipe(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack stemBlock,IItemStack topBlock,int speedPercent,int resetPercent)
    {
        ItemStack stemStack=stemBlock==null?null:MTHelper.toStack(stemBlock), topStack=topBlock==null?null:MTHelper.toStack(topBlock);
        Block stem=stemStack==null || stemStack.getItem()==null?null:Block.getBlockFromItem(stemStack.getItem());
        Block top=topStack==null || topStack.getItem()==null?null:Block.getBlockFromItem(topStack.getItem());
        if(stem==null || top==null || stem==Blocks.air || top==Blocks.air) { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent,1,true,GardenClocheRecipe.RenderStyle.THIN_STACK);
    }
    private static void addStacked(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block stem, Block top, int speedPercent, int resetPercent)
    { addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent,1); }
    private static void addStacked(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block stem, Block top, int speedPercent, int resetPercent,int divisor)
    { addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent,divisor,true); }
    private static void addStacked(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block stem, Block top, int speedPercent, int resetPercent,int divisor,boolean fertilizerEffective)
    { addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent,divisor,fertilizerEffective,GardenClocheRecipe.RenderStyle.STACKED); }
    private static void addStacked(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block stem, Block top, int speedPercent, int resetPercent,int divisor,boolean fertilizerEffective,GardenClocheRecipe.RenderStyle visual)
    {
        if (outputs==null || outputs.length==0 || outputs.length>4 || seed==null || soil==null)
        { IELogger.error("[GardenCloche] Invalid recipe arguments"); return; }
        ItemStack s=MTHelper.toStack(seed), ground=MTHelper.toStack(soil);
        if (s==null || ground==null || s.stackSize!=1 || ground.stackSize!=1)
        { IELogger.error("[GardenCloche] Seed and soil must have size one"); return; }
        ItemStack[] result=new ItemStack[outputs.length];
        for(int i=0;i<outputs.length;i++) result[i]=outputs[i]==null ? null : MTHelper.toStack(outputs[i]);
        try { MineTweakerAPI.apply(new Add(GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.withFertilizerEffect(GardenClocheRecipe.withGrowthDivisor(GardenClocheRecipe.createStackedGrowthRecipe(s,ground,result,stem,top,speedPercent,resetPercent),divisor),fertilizerEffective),visual))); }
        catch (IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid stacked recipe: "+failure.getMessage()); }
    }
    private static void add(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block block, int stage)
    { add(outputs,seed,soil,block,stage,100,0); }
    private static void add(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block block, int stage, int speedPercent, int resetPercent)
    { add(outputs,seed,soil,block,stage,speedPercent,resetPercent,1); }
    private static void add(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block block, int stage, int speedPercent, int resetPercent,int divisor)
    { add(outputs,seed,soil,block,stage,speedPercent,resetPercent,divisor,true); }
    private static void add(IItemStack[] outputs, IItemStack seed, IItemStack soil, Block block, int stage, int speedPercent, int resetPercent,int divisor,boolean fertilizerEffective)
    {
        if (outputs==null || outputs.length==0 || outputs.length>4 || seed==null || soil==null)
        { IELogger.error("[GardenCloche] Invalid recipe arguments"); return; }
        ItemStack s=MTHelper.toStack(seed), ground=MTHelper.toStack(soil);
        if (s==null || ground==null || s.stackSize!=1 || ground.stackSize!=1)
        { IELogger.error("[GardenCloche] Seed and soil must have size one"); return; }
        ItemStack[] result=new ItemStack[outputs.length];
        for (int i=0;i<outputs.length;i++) result[i]=outputs[i]==null ? null : MTHelper.toStack(outputs[i]);
        try { MineTweakerAPI.apply(new Add(GardenClocheRecipe.withFertilizerEffect(GardenClocheRecipe.withGrowthDivisor(GardenClocheRecipe.createGrowthRecipe(s,ground,result,block,stage,speedPercent,resetPercent),divisor),fertilizerEffective))); }
        catch (IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid recipe: "+failure.getMessage()); }
    }
    /** Ore Dictionary soils remain dynamic; seed and output are still concrete stacks. */
    @ZenMethod public static void addOreSoilRecipe(IItemStack[] outputs, IItemStack seed, String soilOre)
    { addOreSoil(outputs,seed,soilOre,null,0,null,100,0); }
    @ZenMethod public static void addRenderedOreSoilGrowthRecipe(IItemStack[] outputs, IItemStack seed, String soilOre, IItemStack renderBlock, int maxStage, int speedPercent, int resetPercent)
    {
        ItemStack stack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=stack==null || stack.getItem()==null ? null : Block.getBlockFromItem(stack.getItem());
        if(block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        addOreSoil(outputs,seed,soilOre,block,maxStage,null,speedPercent,resetPercent);
    }
    @ZenMethod public static void addStackedOreSoilGrowthRecipe(IItemStack[] outputs, IItemStack seed, String soilOre, IItemStack stemBlock, IItemStack topBlock, int speedPercent, int resetPercent)
    {
        ItemStack stemStack=stemBlock==null ? null : MTHelper.toStack(stemBlock), topStack=topBlock==null ? null : MTHelper.toStack(topBlock);
        Block stem=stemStack==null || stemStack.getItem()==null ? null : Block.getBlockFromItem(stemStack.getItem());
        Block top=topStack==null || topStack.getItem()==null ? null : Block.getBlockFromItem(topStack.getItem());
        if(stem==null || top==null || stem==Blocks.air || top==Blocks.air) { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addOreSoil(outputs,seed,soilOre,stem,0,top,speedPercent,resetPercent);
    }
    private static void addOreSoil(IItemStack[] outputs,IItemStack seed,String soilOre,Block block,int stage,Block top,int speed,int reset)
    { addOreSoil(outputs,seed,soilOre,block,stage,top,speed,reset,1); }
    private static void addOreSoil(IItemStack[] outputs,IItemStack seed,String soilOre,Block block,int stage,Block top,int speed,int reset,int divisor)
    { addOreSoil(outputs,seed,soilOre,block,stage,top,speed,reset,divisor,true); }
    private static void addOreSoil(IItemStack[] outputs,IItemStack seed,String soilOre,Block block,int stage,Block top,int speed,int reset,int divisor,boolean fertilizerEffective)
    {
        if(outputs==null || outputs.length==0 || outputs.length>4 || seed==null)
        { IELogger.error("[GardenCloche] Invalid ore soil recipe arguments"); return; }
        ItemStack s=MTHelper.toStack(seed);
        if(s==null || s.stackSize!=1) { IELogger.error("[GardenCloche] Seed must have size one"); return; }
        ItemStack[] result=new ItemStack[outputs.length];
        for(int i=0;i<outputs.length;i++) result[i]=outputs[i]==null ? null : MTHelper.toStack(outputs[i]);
        try {
            GardenClocheRecipe recipe=top==null ? GardenClocheRecipe.createOreSoilGrowthRecipe(s,soilOre,result,block,stage,speed,reset)
                : GardenClocheRecipe.createOreSoilStackedGrowthRecipe(s,soilOre,result,block,top,speed,reset);
            MineTweakerAPI.apply(new Add(GardenClocheRecipe.withFertilizerEffect(GardenClocheRecipe.withGrowthDivisor(recipe,divisor),fertilizerEffective)));
        } catch(IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid ore soil recipe: "+failure.getMessage()); }
    }
    /** Fractional growth divisor, in addition to the standard crop and server multipliers. */
    @ZenMethod public static void addSlowGrowthRecipe(IItemStack[] outputs,IItemStack seed,IItemStack soil,int speedPercent,int resetPercent,int divisor)
    { add(outputs,seed,soil,null,0,speedPercent,resetPercent,divisor); }
    @ZenMethod public static void addRenderedSlowGrowthRecipe(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack renderBlock,int maxStage,int speedPercent,int resetPercent,int divisor)
    {
        ItemStack stack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=stack==null || stack.getItem()==null ? null : Block.getBlockFromItem(stack.getItem());
        if(block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        add(outputs,seed,soil,block,maxStage,speedPercent,resetPercent,divisor);
    }
    @ZenMethod public static void addStackedSlowGrowthRecipe(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack stemBlock,IItemStack topBlock,int speedPercent,int resetPercent,int divisor)
    {
        ItemStack s=stemBlock==null ? null : MTHelper.toStack(stemBlock), t=topBlock==null ? null : MTHelper.toStack(topBlock);
        Block stem=s==null || s.getItem()==null ? null : Block.getBlockFromItem(s.getItem());
        Block top=t==null || t.getItem()==null ? null : Block.getBlockFromItem(t.getItem());
        if(stem==null || top==null || stem==Blocks.air || top==Blocks.air) { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent,divisor);
    }
    @ZenMethod public static void addSlowOreSoilGrowthRecipe(IItemStack[] outputs,IItemStack seed,String soilOre,int speedPercent,int resetPercent,int divisor)
    { addOreSoil(outputs,seed,soilOre,null,0,null,speedPercent,resetPercent,divisor); }
    @ZenMethod public static void addRenderedSlowOreSoilGrowthRecipe(IItemStack[] outputs,IItemStack seed,String soilOre,IItemStack renderBlock,int maxStage,int speedPercent,int resetPercent,int divisor)
    {
        ItemStack stack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=stack==null || stack.getItem()==null ? null : Block.getBlockFromItem(stack.getItem());
        if(block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        addOreSoil(outputs,seed,soilOre,block,maxStage,null,speedPercent,resetPercent,divisor);
    }
    @ZenMethod public static void addStackedSlowOreSoilGrowthRecipe(IItemStack[] outputs,IItemStack seed,String soilOre,IItemStack stemBlock,IItemStack topBlock,int speedPercent,int resetPercent,int divisor)
    {
        ItemStack s=stemBlock==null ? null : MTHelper.toStack(stemBlock), t=topBlock==null ? null : MTHelper.toStack(topBlock);
        Block stem=s==null || s.getItem()==null ? null : Block.getBlockFromItem(s.getItem());
        Block top=t==null || t.getItem()==null ? null : Block.getBlockFromItem(t.getItem());
        if(stem==null || top==null || stem==Blocks.air || top==Blocks.air) { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addOreSoil(outputs,seed,soilOre,stem,0,top,speedPercent,resetPercent,divisor);
    }
    /** Variants with an explicit fertilizer speed policy; fluid and fertilizer are still consumed. */
    @ZenMethod public static void addSlowGrowthRecipeWithFertilizer(IItemStack[] outputs,IItemStack seed,IItemStack soil,int speedPercent,int resetPercent,int divisor,boolean fertilizerEffective)
    { add(outputs,seed,soil,null,0,speedPercent,resetPercent,divisor,fertilizerEffective); }
    @ZenMethod public static void addRenderedSlowGrowthRecipeWithFertilizer(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack renderBlock,int maxStage,int speedPercent,int resetPercent,int divisor,boolean fertilizerEffective)
    {
        ItemStack stack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=stack==null || stack.getItem()==null ? null : Block.getBlockFromItem(stack.getItem());
        if(block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        add(outputs,seed,soil,block,maxStage,speedPercent,resetPercent,divisor,fertilizerEffective);
    }
    @ZenMethod public static void addStackedSlowGrowthRecipeWithFertilizer(IItemStack[] outputs,IItemStack seed,IItemStack soil,IItemStack stemBlock,IItemStack topBlock,int speedPercent,int resetPercent,int divisor,boolean fertilizerEffective)
    {
        ItemStack s=stemBlock==null ? null : MTHelper.toStack(stemBlock), t=topBlock==null ? null : MTHelper.toStack(topBlock);
        Block stem=s==null || s.getItem()==null ? null : Block.getBlockFromItem(s.getItem());
        Block top=t==null || t.getItem()==null ? null : Block.getBlockFromItem(t.getItem());
        if(stem==null || top==null || stem==Blocks.air || top==Blocks.air) { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addStacked(outputs,seed,soil,stem,top,speedPercent,resetPercent,divisor,fertilizerEffective);
    }
    @ZenMethod public static void addSlowOreSoilGrowthRecipeWithFertilizer(IItemStack[] outputs,IItemStack seed,String soilOre,int speedPercent,int resetPercent,int divisor,boolean fertilizerEffective)
    { addOreSoil(outputs,seed,soilOre,null,0,null,speedPercent,resetPercent,divisor,fertilizerEffective); }
    @ZenMethod public static void addRenderedSlowOreSoilGrowthRecipeWithFertilizer(IItemStack[] outputs,IItemStack seed,String soilOre,IItemStack renderBlock,int maxStage,int speedPercent,int resetPercent,int divisor,boolean fertilizerEffective)
    {
        ItemStack stack=renderBlock==null ? null : MTHelper.toStack(renderBlock);
        Block block=stack==null || stack.getItem()==null ? null : Block.getBlockFromItem(stack.getItem());
        if(block==null || block==Blocks.air) { IELogger.error("[GardenCloche] Missing render block"); return; }
        addOreSoil(outputs,seed,soilOre,block,maxStage,null,speedPercent,resetPercent,divisor,fertilizerEffective);
    }
    @ZenMethod public static void addStackedSlowOreSoilGrowthRecipeWithFertilizer(IItemStack[] outputs,IItemStack seed,String soilOre,IItemStack stemBlock,IItemStack topBlock,int speedPercent,int resetPercent,int divisor,boolean fertilizerEffective)
    {
        ItemStack s=stemBlock==null ? null : MTHelper.toStack(stemBlock), t=topBlock==null ? null : MTHelper.toStack(topBlock);
        Block stem=s==null || s.getItem()==null ? null : Block.getBlockFromItem(s.getItem());
        Block top=t==null || t.getItem()==null ? null : Block.getBlockFromItem(t.getItem());
        if(stem==null || top==null || stem==Blocks.air || top==Blocks.air) { IELogger.error("[GardenCloche] Missing stacked render blocks"); return; }
        addOreSoil(outputs,seed,soilOre,stem,0,top,speedPercent,resetPercent,divisor,fertilizerEffective);
    }
    /** Remove matching registered recipes; built-in crops are not registered here. */
    @ZenMethod public static void removeRecipes(IItemStack seed,IItemStack soil)
    {
        ItemStack s=seed==null ? null : MTHelper.toStack(seed), ground=soil==null ? null : MTHelper.toStack(soil);
        if(s==null || ground==null || s.getItem()==null || ground.getItem()==null || s.stackSize<=0 || ground.stackSize<=0
                || s.getItemDamage()==net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE
                || ground.getItemDamage()==net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE)
        { IELogger.error("[GardenCloche] Removal requires a concrete seed and soil"); return; }
        MineTweakerAPI.apply(new RemoveRecipes(s.copy(),ground.copy()));
    }
    private static final class RemoveRecipes implements IUndoableAction
    {
        private final ItemStack seed,soil;
        private final java.util.List<GardenClocheRecipe> removed=new java.util.ArrayList<GardenClocheRecipe>();
        private final java.util.List<Integer> indices=new java.util.ArrayList<Integer>();
        private boolean applied;
        RemoveRecipes(ItemStack seed,ItemStack soil) { this.seed=seed; this.soil=soil; }
        public void apply()
        {
            if(applied) return;
            removed.clear(); indices.clear();
            java.util.List<GardenClocheRecipe> snapshot=GardenClocheRecipe.getRecipes();
            for(int i=0;i<snapshot.size();i++)
            {
                GardenClocheRecipe recipe=snapshot.get(i);
                if(recipe.matchesInputs(seed,soil) && GardenClocheRecipe.removeRecipe(recipe))
                { removed.add(recipe); indices.add(i); }
            }
            applied=true;
        }
        public void undo()
        {
            if(!applied) return;
            for(int i=0;i<removed.size();i++) GardenClocheRecipe.restoreRecipeAt(removed.get(i),indices.get(i));
            removed.clear(); indices.clear(); applied=false;
        }
        public boolean canUndo(){return true;}
        public String describe(){return "Removing matching Garden Cloche recipes";}
        public String describeUndo(){return "Restoring matching Garden Cloche recipes";}
        public Object getOverrideKey(){return null;}
    }
    /** Remove optional recipes for any soil by concrete seed, respecting wildcard registrations. */
    @ZenMethod public static void removeBySeed(IItemStack seed) { removeSelected(seed,0); }
    /** Remove optional recipes producing a concrete item, regardless of output count. */
    @ZenMethod public static void removeByOutput(IItemStack output) { removeSelected(output,1); }
    /** Remove optional recipes matching a concrete soil, including Ore Dictionary registrations. */
    @ZenMethod public static void removeBySoil(IItemStack soil) { removeSelected(soil,2); }
    /** Remove all optional recipes, retaining built-in cultures and exclusions. */
    @ZenMethod public static void removeAllRecipes() { MineTweakerAPI.apply(new RemoveSelected(null,3)); }
    private static void removeSelected(IItemStack selector,int mode)
    {
        ItemStack stack=selector==null?null:MTHelper.toStack(selector);
        if(stack==null || stack.getItem()==null || stack.stackSize<=0 || stack.getItemDamage()<0
                || stack.getItemDamage()==net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE)
        { IELogger.error("[GardenCloche] Removal requires a concrete item"); return; }
        MineTweakerAPI.apply(new RemoveSelected(stack.copy(),mode));
    }
    private static final class RemoveSelected implements IUndoableAction
    {
        private final ItemStack selector; private final int mode;
        private final java.util.List<GardenClocheRecipe> removed=new java.util.ArrayList<GardenClocheRecipe>();
        private final java.util.List<Integer> indices=new java.util.ArrayList<Integer>();
        private boolean applied;
        RemoveSelected(ItemStack selector,int mode){this.selector=selector;this.mode=mode;}
        public void apply()
        {
            if(applied)return;
            removed.clear();indices.clear();java.util.List<GardenClocheRecipe> snapshot=GardenClocheRecipe.getRecipes();
            for(int i=0;i<snapshot.size();i++)
            {
                GardenClocheRecipe recipe=snapshot.get(i);
                if((mode==3 || (mode==0?recipe.matchesSeed(selector):mode==1?recipe.produces(selector):recipe.matchesSoil(selector))) && GardenClocheRecipe.removeRecipe(recipe))
                {removed.add(recipe);indices.add(i);}
            }
            applied=true;
        }
        public void undo()
        {
            if(!applied)return;
            for(int i=0;i<removed.size();i++)GardenClocheRecipe.restoreRecipeAt(removed.get(i),indices.get(i));
            removed.clear();indices.clear();applied=false;
        }
        public boolean canUndo(){return true;}
        public String describe(){return "Removing selected Garden Cloche recipes";}
        public String describeUndo(){return "Restoring selected Garden Cloche recipes";}
        public Object getOverrideKey(){return null;}
    }
    /** Exclude one exact built-in seed/soil pair; registered recipes remain available. */
    @ZenMethod public static void disableBuiltinRecipe(IItemStack seed,IItemStack soil)
    { excludeBuiltin(seed,soil,false); }
    /** Exclude a built-in seed for all soils, without removing registered recipes. */
    @ZenMethod public static void disableBuiltinSeed(IItemStack seed)
    { excludeBuiltin(seed,null,true); }
    private static void excludeBuiltin(IItemStack seed,IItemStack soil,boolean allSoils)
    {
        ItemStack s=seed==null ? null : MTHelper.toStack(seed), ground=soil==null ? null : MTHelper.toStack(soil);
        if(!concrete(s) || (!allSoils && !concrete(ground)))
        { IELogger.error("[GardenCloche] Built-in exclusion requires concrete seed and soil"); return; }
        MineTweakerAPI.apply(new ExcludeBuiltin(s.copy(),allSoils?null:ground.copy()));
    }
    private static boolean concrete(ItemStack stack)
    { return stack!=null && stack.getItem()!=null && stack.stackSize==1 && stack.getItemDamage()>=0 && stack.getItemDamage()!=net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE; }
    private static final class ExcludeBuiltin implements IUndoableAction
    {
        private final ItemStack seed,soil;
        private GardenClocheRecipe.BuiltinExclusion exclusion;
        ExcludeBuiltin(ItemStack seed,ItemStack soil) { this.seed=seed; this.soil=soil; }
        public void apply() { if(exclusion==null) { exclusion=GardenClocheRecipe.excludeBuiltin(seed,soil); if(exclusion==null) IELogger.error("[GardenCloche] Built-in exclusion limit reached"); } }
        public void undo() { if(exclusion!=null) { GardenClocheRecipe.removeBuiltinExclusion(exclusion); exclusion=null; } }
        public boolean canUndo() { return true; }
        public String describe() { return "Excluding built-in Garden Cloche recipe"; }
        public String describeUndo() { return "Restoring built-in Garden Cloche recipe"; }
        public Object getOverrideKey() { return null; }
    }
    /** Remove matching optional solid entries; the built-in bone meal is unaffected. */
    @ZenMethod public static void removeFertilizer(IItemStack ingredient)
    {
        ItemStack stack=ingredient==null ? null : MTHelper.toStack(ingredient);
        if(stack==null || stack.getItem()==null || stack.stackSize<=0 || stack.getItemDamage()==net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE)
        { IELogger.error("[GardenCloche] Removal requires a concrete fertilizer"); return; }
        MineTweakerAPI.apply(new RemoveFertilizer(stack.copy()));
    }
    private static final class RemoveFertilizer implements IUndoableAction
    {
        private final ItemStack ingredient;
        private final java.util.List<GardenClocheFertilizer> removed=new java.util.ArrayList<GardenClocheFertilizer>();
        private final java.util.List<Integer> indices=new java.util.ArrayList<Integer>();
        private boolean applied;
        RemoveFertilizer(ItemStack ingredient){this.ingredient=ingredient;}
        public void apply()
        {
            if(applied) return;
            removed.clear(); indices.clear();
            java.util.List<GardenClocheFertilizer> snapshot=GardenClocheFertilizer.getEntries();
            for(int i=0;i<snapshot.size();i++)
            {
                GardenClocheFertilizer entry=snapshot.get(i);
                if(entry.matches(ingredient) && GardenClocheFertilizer.removeEntry(entry))
                { removed.add(entry); indices.add(i); }
            }
            applied=true;
        }
        public void undo()
        {
            if(!applied) return;
            for(int i=0;i<removed.size();i++) GardenClocheFertilizer.restoreEntryAt(removed.get(i),indices.get(i));
            removed.clear(); indices.clear(); applied=false;
        }
        public boolean canUndo(){return true;}
        public String describe(){return "Removing matching Garden Cloche fertilizers";}
        public String describeUndo(){return "Restoring matching Garden Cloche fertilizers";}
        public Object getOverrideKey(){return null;}
    }
    /** Remove one optional fluid registration; water is an immutable baseline. */
    @ZenMethod public static void removeFluidFertilizer(ILiquidStack ingredient)
    {
        FluidStack stack=ingredient==null ? null : MTHelper.toFluidStack(ingredient);
        if(stack==null || stack.getFluid()==null || stack.amount<=0 || stack.tag!=null || stack.getFluid()==net.minecraftforge.fluids.FluidRegistry.WATER)
        { IELogger.error("[GardenCloche] Removal requires an untagged optional fertilizer fluid"); return; }
        MineTweakerAPI.apply(new RemoveFluidFertilizer(stack.getFluid()));
    }
    private static final class RemoveFluidFertilizer implements IUndoableAction
    {
        private final net.minecraftforge.fluids.Fluid fluid;
        private GardenClocheFluidFertilizer.Entry removed;
        private boolean applied;
        RemoveFluidFertilizer(net.minecraftforge.fluids.Fluid fluid){this.fluid=fluid;}
        public void apply()
        {
            if(applied) return;
            removed=GardenClocheFluidFertilizer.getEntry(fluid);
            if(!GardenClocheFluidFertilizer.removeEntry(removed)) removed=null;
            applied=true;
        }
        public void undo()
        {
            if(!applied) return;
            if(removed!=null) GardenClocheFluidFertilizer.registerEntry(removed);
            removed=null; applied=false;
        }
        public boolean canUndo(){return true;}
        public String describe(){return "Removing Garden Cloche fluid fertilizer";}
        public String describeUndo(){return "Restoring Garden Cloche fluid fertilizer";}
        public Object getOverrideKey(){return null;}
    }
    /** One item is consumed for each nutrient batch; existing entries have priority. */
    @ZenMethod public static void addFertilizer(IItemStack ingredient, float multiplier)
    {
        if (ingredient==null) { IELogger.error("[GardenCloche] Missing fertilizer"); return; }
        ItemStack stack=MTHelper.toStack(ingredient);
        if (stack==null || stack.stackSize!=1) { IELogger.error("[GardenCloche] Fertilizer must have size one"); return; }
        try { MineTweakerAPI.apply(new AddFertilizer(GardenClocheFertilizer.createEntry(stack,multiplier))); }
        catch (IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid fertilizer: "+failure.getMessage()); }
    }
    /** Registers a dynamic Ore Dictionary group as a solid fertilizer. */
    @ZenMethod public static void addOreFertilizer(String oreName,float multiplier)
    {
        try { MineTweakerAPI.apply(new AddFertilizer(GardenClocheFertilizer.createOreEntry(oreName,multiplier))); }
        catch(IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid ore fertilizer: "+failure.getMessage()); }
    }
    /** Registers a fluid type, not a tagged variant or a per-recipe amount. */
    @ZenMethod public static void addFluidFertilizer(ILiquidStack ingredient, float multiplier)
    {
        if (ingredient==null) { IELogger.error("[GardenCloche] Missing fluid fertilizer"); return; }
        FluidStack stack=MTHelper.toFluidStack(ingredient);
        if (stack==null || stack.getFluid()==null || stack.amount<=0 || stack.tag!=null)
        { IELogger.error("[GardenCloche] Fluid fertilizer must be untagged and have positive amount"); return; }
        try { MineTweakerAPI.apply(new AddFluidFertilizer(GardenClocheFluidFertilizer.createEntry(stack.getFluid(),multiplier))); }
        catch (IllegalArgumentException failure) { IELogger.error("[GardenCloche] Invalid fluid fertilizer: "+failure.getMessage()); }
    }
    private static final class AddFluidFertilizer implements IUndoableAction
    {
        private final GardenClocheFluidFertilizer.Entry entry; private boolean applied;
        AddFluidFertilizer(GardenClocheFluidFertilizer.Entry entry){this.entry=entry;}
        public void apply(){if(!applied) applied=GardenClocheFluidFertilizer.registerEntry(entry);}
        public void undo(){if(applied){GardenClocheFluidFertilizer.removeEntry(entry);applied=false;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Adding Garden Cloche fluid fertilizer";}
        public String describeUndo(){return "Removing Garden Cloche fluid fertilizer";}
        public Object getOverrideKey(){return null;}
    }
    private static final class AddFertilizer implements IUndoableAction
    {
        private final GardenClocheFertilizer entry; private boolean applied;
        AddFertilizer(GardenClocheFertilizer entry){this.entry=entry;}
        public void apply(){if(!applied) applied=GardenClocheFertilizer.registerEntry(entry);}
        public void undo(){if(applied){GardenClocheFertilizer.removeEntry(entry);applied=false;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Adding Garden Cloche fertilizer";}
        public String describeUndo(){return "Removing Garden Cloche fertilizer";}
        public Object getOverrideKey(){return null;}
    }
    private static final class Add implements IUndoableAction
    {
        private final GardenClocheRecipe recipe; private boolean applied;
        Add(GardenClocheRecipe recipe){this.recipe=recipe;}
        public void apply(){if(!applied) applied=GardenClocheRecipe.registerRecipe(recipe);}
        public void undo(){if(applied){GardenClocheRecipe.removeRecipe(recipe);applied=false;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Adding Garden Cloche recipe";}
        public String describeUndo(){return "Removing Garden Cloche recipe";}
        public Object getOverrideKey(){return null;}
    }
}
