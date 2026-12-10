package blusunrize.immersiveengineering.common.util.compat.minetweaker;

import java.util.List;
import java.util.ArrayList;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.IELogger;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IIngredient;
import minetweaker.api.item.IItemStack;
import minetweaker.api.item.IngredientStack;
import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.item.ItemStack;
import minetweaker.api.liquid.ILiquidStack;
import minetweaker.api.oredict.IOreDictEntry;
import net.minecraftforge.fluids.FluidStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/** MineTweaker 3 integration; registry changes are reversible on script reload. */
@ZenClass("mods.immersiveengineering.Mixer")
public final class Mixer
{
    private Mixer() {}
    @ZenMethod public static void addRecipe(ILiquidStack output, ILiquidStack input, IIngredient[] items, int energy)
    {
        if (output==null || input==null || items==null || items.length>64) { IELogger.error("[Mixer] Invalid recipe arguments"); return; }
        List<Object> converted=new ArrayList<Object>();
        for (IIngredient item : items)
        {
            int amount=1;
            IIngredient base=item;
            if (item != null && item.getClass()==IngredientStack.class)
            {
                amount=item.getAmount();
                try { base=ReflectionHelper.getPrivateValue(IngredientStack.class,(IngredientStack)item,"ingredient"); }
                catch (RuntimeException failure) { IELogger.error("[Mixer] Cannot read ingredient stack"); return; }
                if (amount<=0) { IELogger.error("[Mixer] Ingredient amount must be positive"); return; }
            }
            if (!(base instanceof IItemStack) && !(base instanceof IOreDictEntry))
            { IELogger.error("[Mixer] Use item stacks or ore dictionary entries without conditions or transformations"); return; }
            Object value=MTHelper.toObject(base);
            if (value instanceof ItemStack && item != base)
            {
                ItemStack stack=((ItemStack)value).copy(); stack.stackSize=amount; converted.add(stack);
            }
            else if (value instanceof String && item != base)
            {
                // Repeating names preserves live Ore Dictionary matching without losing the count.
                if (amount>64-converted.size()) { IELogger.error("[Mixer] At most 64 ingredient entries are supported"); return; }
                for (int n=0;n<amount;n++) converted.add(value);
            }
            else converted.add(value);
            if (converted.size()>64) { IELogger.error("[Mixer] At most 64 ingredient entries are supported"); return; }
        }
        try
        {
            FluidStack out=MTHelper.toFluidStack(output), in=MTHelper.toFluidStack(input);
            MixerRecipe recipe=MixerRecipe.createRecipe(out,in,converted.toArray(new Object[converted.size()]),energy);
            MineTweakerAPI.apply(new Add(recipe));
        }
        catch (IllegalArgumentException failure) { IELogger.error("[Mixer] Invalid recipe: "+failure.getMessage()); }
    }
    @ZenMethod public static void removeRecipe(ILiquidStack output)
    {
        if(output==null) return;
        FluidStack fluid=MTHelper.toFluidStack(output);
        if(fluid!=null && fluid.getFluid()!=null) MineTweakerAPI.apply(new Remove(fluid.copy()));
    }
    /** Select recipes by input fluid or by the combination of input and output. */
    @ZenMethod public static void removeByInput(ILiquidStack input) { removeFluids(input,null,false); }
    @ZenMethod public static void removeByInputAndOutput(ILiquidStack input,ILiquidStack output) { removeFluids(input,output,true); }
    private static void removeFluids(ILiquidStack input,ILiquidStack output,boolean requireOutput)
    {
        if(input==null || (requireOutput && output==null)) { IELogger.error("[Mixer] Missing fluid selector"); return; }
        FluidStack in=MTHelper.toFluidStack(input),out=output==null?null:MTHelper.toFluidStack(output);
        if(in==null || in.getFluid()==null || in.amount<=0 || (requireOutput && (out==null || out.getFluid()==null || out.amount<=0)))
        { IELogger.error("[Mixer] Invalid fluid selector"); return; }
        MineTweakerAPI.apply(new RemoveFluids(in.copy(),out==null?null:out.copy()));
    }
    private static final class RemoveFluids implements IUndoableAction
    {
        private final FluidStack input,output; private List<MixerRecipe.RemovedRecipe> removed;
        RemoveFluids(FluidStack input,FluidStack output){this.input=input;this.output=output;}
        public void apply(){if(removed==null)removed=MixerRecipe.removeByFluids(input,output);}
        public void undo(){if(removed!=null){MixerRecipe.restoreRemoved(removed);removed=null;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Removing Mixer recipes by input and output fluids";}
        public String describeUndo(){return "Restoring Mixer recipes removed by fluids";}
        public Object getOverrideKey(){return null;}
    }
    /** Removes built-in and scripted recipes; MineTweaker restores them on reload. */
    @ZenMethod public static void removeAll() { MineTweakerAPI.apply(new RemoveAll()); }
    private static final class RemoveAll implements IUndoableAction
    {
        private List<MixerRecipe.RemovedRecipe> removed;
        public void apply(){if(removed==null) removed=MixerRecipe.removeAll();}
        public void undo(){if(removed!=null){MixerRecipe.restoreRemoved(removed);removed=null;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Removing all Mixer recipes";}
        public String describeUndo(){return "Restoring all Mixer recipes";}
        public Object getOverrideKey(){return null;}
    }
    private static final class Add implements IUndoableAction
    {
        private final MixerRecipe recipe; private boolean applied;
        Add(MixerRecipe recipe){this.recipe=recipe;}
        public void apply(){if(!applied) applied=MixerRecipe.registerRecipe(recipe);}
        public void undo(){if(applied){MixerRecipe.removeRecipe(recipe);applied=false;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Adding Mixer recipe for "+recipe.getFluidOutput().getLocalizedName();}
        public String describeUndo(){return "Removing Mixer recipe for "+recipe.getFluidOutput().getLocalizedName();}
        public Object getOverrideKey(){return null;}
    }
    private static final class Remove implements IUndoableAction
    {
        private final FluidStack output; private List<MixerRecipe.RemovedRecipe> removed;
        Remove(FluidStack output){this.output=output;}
        public void apply(){if(removed==null) removed=MixerRecipe.removeByOutput(output);}
        public void undo(){if(removed!=null){MixerRecipe.restoreRemoved(removed);removed=null;}}
        public boolean canUndo(){return true;}
        public String describe(){return "Removing Mixer recipes for "+output.getLocalizedName();}
        public String describeUndo(){return "Restoring Mixer recipes for "+output.getLocalizedName();}
        public Object getOverrideKey(){return null;}
    }
}
