package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import net.minecraft.item.ItemStack;

/** Standard IE recipes only. Replaces records in place, never reorders or adds recipes. */
public final class NexusMachineSync {
    private NexusMachineSync() {}
    private static Object input(NexusStackMapping mapping,Object original) {
        // IE machines consume one for ore-list ingredients, so multi-count stacks
        // must remain exact or a conversion would reduce the ingredient cost.
        if(!(original instanceof ItemStack))return NexusInputAlternatives.extend(mapping,original);
        ItemStack old=(ItemStack)original;
        if(old.stackSize!=1 || !mapping.isSource(old))return original;
        ItemStack converted=mapping.replacement(old);
        if(converted==null)return original;
        ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>();alternatives.add(old.copy());alternatives.add(converted);
        return alternatives;
    }
    private static ItemStack output(NexusStackMapping mapping,ItemStack original) {
        return mapping.isSource(original)?mapping.replacement(original):original;
    }
    private static boolean unsafe(NexusStackMapping mapping,ItemStack old,ItemStack result) {
        return mapping.isSource(old) && result==null;
    }
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int n=0;
        for(int i=0;i<CrusherRecipe.recipeList.size();i++) {
            CrusherRecipe r=CrusherRecipe.recipeList.get(i);
            if(r==null || r.input==null || r.getClass()!=CrusherRecipe.class)continue;
            Object in=r.oreInputString!=null?r.oreInputString:input(mapping,r.input);
            boolean changedInput=r.oreInputString==null && in!=r.input;
            ItemStack out=output(mapping,r.output);if(unsafe(mapping,r.output,out))continue;
            ItemStack[] second=r.secondaryOutput==null?null:r.secondaryOutput.clone();
            boolean changedSecond=false,bad=false;
            if(second!=null)for(int j=0;j<second.length;j++) {
                ItemStack updated=output(mapping,second[j]);
                if(unsafe(mapping,second[j],updated)){bad=true;break;}
                if(updated!=second[j]){second[j]=updated;changedSecond=true;}
            }
            if(bad || (out==r.output && !changedInput && !changedSecond))continue;
            CrusherRecipe next=new CrusherRecipe(out,in,r.energy);
            if(next.input==null)continue;
            next.secondaryOutput=second;next.secondaryChance=r.secondaryChance==null?null:r.secondaryChance.clone();
            CrusherRecipe.recipeList.set(i,next);n++;
        }
        for(int i=0;i<CokeOvenRecipe.recipeList.size();i++) {
            CokeOvenRecipe r=CokeOvenRecipe.recipeList.get(i);
            if(r==null || r.input==null || r.getClass()!=CokeOvenRecipe.class)continue;
            Object in=input(mapping,r.input);ItemStack out=output(mapping,r.output);
            if(unsafe(mapping,r.output,out) || (out==r.output && in==r.input))continue;
            CokeOvenRecipe next=new CokeOvenRecipe(out,in,r.time,r.creosoteOutput);
            if(next.input!=null){CokeOvenRecipe.recipeList.set(i,next);n++;}
        }
        for(int i=0;i<BlastFurnaceRecipe.recipeList.size();i++) {
            BlastFurnaceRecipe r=BlastFurnaceRecipe.recipeList.get(i);
            if(r==null || r.input==null || r.getClass()!=BlastFurnaceRecipe.class)continue;
            Object in=input(mapping,r.input);ItemStack out=output(mapping,r.output),slag=output(mapping,r.slag);
            if(unsafe(mapping,r.output,out) || unsafe(mapping,r.slag,slag) || (out==r.output && slag==r.slag && in==r.input))continue;
            BlastFurnaceRecipe next=new BlastFurnaceRecipe(out,in,r.time,slag);
            if(next.input!=null){BlastFurnaceRecipe.recipeList.set(i,next);n++;}
        }
        for(int i=0;i<BottlingMachineRecipe.recipeList.size();i++) {
            BottlingMachineRecipe r=BottlingMachineRecipe.recipeList.get(i);
            if(r==null || r.input==null || r.getClass()!=BottlingMachineRecipe.class)continue;
            Object in=input(mapping,r.input);ItemStack out=output(mapping,r.output);
            if(unsafe(mapping,r.output,out) || (out==r.output && in==r.input))continue;
            BottlingMachineRecipe next=new BottlingMachineRecipe(out,in,r.fluidInput);
            if(next.input!=null){BottlingMachineRecipe.recipeList.set(i,next);n++;}
        }
        n+=syncSqueezer(mapping);n+=syncFermenter(mapping);
        return n;
    }
    private static int syncSqueezer(NexusStackMapping mapping) {
        int n=0;List<DieselHandler.SqueezerRecipe> list=DieselHandler.squeezerList;
        for(int i=0;i<list.size();i++) {
            DieselHandler.SqueezerRecipe r=list.get(i);
            if(r==null || r.input==null || r.getClass()!=DieselHandler.SqueezerRecipe.class)continue;
            Object in=input(mapping,r.input);ItemStack out=output(mapping,r.output);
            if(unsafe(mapping,r.output,out) || (out==r.output && in==r.input))continue;
            DieselHandler.SqueezerRecipe next=new DieselHandler.SqueezerRecipe(in,r.time,r.fluid,out);
            if(next.input!=null){list.set(i,next);n++;}
        }
        return n;
    }
    private static int syncFermenter(NexusStackMapping mapping) {
        int n=0;List<DieselHandler.FermenterRecipe> list=DieselHandler.fermenterList;
        for(int i=0;i<list.size();i++) {
            DieselHandler.FermenterRecipe r=list.get(i);
            if(r==null || r.input==null || r.getClass()!=DieselHandler.FermenterRecipe.class)continue;
            Object in=input(mapping,r.input);ItemStack out=output(mapping,r.output);
            if(unsafe(mapping,r.output,out) || (out==r.output && in==r.input))continue;
            DieselHandler.FermenterRecipe next=new DieselHandler.FermenterRecipe(in,r.time,r.fluid,out);
            if(next.input!=null){list.set(i,next);n++;}
        }
        return n;
    }
}
