package blusunrize.immersiveengineering.common.util.compat.minetweaker;

import java.util.List;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.IELogger;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IIngredient;
import minetweaker.api.item.IItemStack;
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
        Object[] converted=new Object[items.length];
        for (int i=0;i<items.length;i++)
        {
            // IngredientStack may wrap a quantity that MTHelper.toObject would discard.
            if (!(items[i] instanceof IItemStack) && !(items[i] instanceof IOreDictEntry))
            { IELogger.error("[Mixer] Use item stacks or individual ore dictionary entries"); return; }
            converted[i]=MTHelper.toObject(items[i]);
        }
        try
        {
            FluidStack out=MTHelper.toFluidStack(output), in=MTHelper.toFluidStack(input);
            MixerRecipe recipe=MixerRecipe.createRecipe(out,in,converted,energy);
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
