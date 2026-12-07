package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;

/** Snapshot for detecting changes before committing one auto-workbench operation. */
public final class AutoWorkbenchCompletionGuard
{
    private final ItemStack[] live, inputs, output, snapshot;
    private final ItemStack product, productSnapshot;
    private final IEnergyStorage energy;
    private final int selectedRecipe, storedEnergy;

    private AutoWorkbenchCompletionGuard(ItemStack[] live, ItemStack[] inputs, ItemStack[] output,
            ItemStack product, IEnergyStorage energy, int selectedRecipe)
    {
        this.live=live; this.inputs=inputs; this.output=output; this.product=product;
        this.energy=energy; this.selectedRecipe=selectedRecipe;
        this.snapshot=new ItemStack[live.length];
        for (int i=0;i<live.length;i++) snapshot[i]=live[i]==null ? null : live[i].copy();
        this.productSnapshot=product.copy();
        this.storedEnergy=energy.getEnergyStored();
    }

    /** Capture only an already consistent view of the 18-slot controller. */
    public static AutoWorkbenchCompletionGuard capture(ItemStack[] live, ItemStack[] inputs, ItemStack[] output,
            ItemStack product, IEnergyStorage energy, int selectedRecipe)
    {
        if (live==null || live.length!=18 || inputs==null || inputs.length!=16 || output==null || output.length!=1
                || product==null || product.getItem()==null || product.stackSize<=0 || energy==null || selectedRecipe<0) return null;
        try
        {
            AutoWorkbenchCompletionGuard guard=new AutoWorkbenchCompletionGuard(live,inputs,output,product,energy,selectedRecipe);
            return guard.storedEnergy>=0 && guard.unchanged(live,inputs,output,product,energy,selectedRecipe) ? guard : null;
        }
        catch (RuntimeException failed) { return null; }
    }

    public int getStoredEnergy() { return storedEnergy; }

    public boolean unchanged(ItemStack[] live, ItemStack[] inputs, ItemStack[] output,
            ItemStack product, IEnergyStorage energy, int selectedRecipe)
    { return unchangedWithEnergy(live,inputs,output,product,energy,selectedRecipe,storedEnergy); }

    /**
     * Checks the live controller, detached slot arrays, product, selection and RF.
     * The caller must also validate the active tile, recipe registry, ownership,
     * loaded structure and redstone; prevent reentrant processing; and revalidate
     * after callbacks before committing. Transient changes reversed by a callback
     * cannot be detected by snapshots.
     */
    public boolean unchangedWithEnergy(ItemStack[] live, ItemStack[] inputs, ItemStack[] output,
            ItemStack product, IEnergyStorage energy, int selectedRecipe, int expectedEnergy)
    {
        if (live!=this.live || inputs!=this.inputs || output!=this.output || product!=this.product
                || energy!=this.energy || selectedRecipe!=this.selectedRecipe) return false;
        try
        {
            if (energy.getEnergyStored()!=expectedEnergy || !ItemStack.areItemStacksEqual(productSnapshot,product)) return false;
            for (int i=0;i<snapshot.length;i++) if (!ItemStack.areItemStacksEqual(snapshot[i],live[i])) return false;
            for (int i=0;i<inputs.length;i++) if (!ItemStack.areItemStacksEqual(snapshot[i+1],inputs[i])) return false;
            return ItemStack.areItemStacksEqual(snapshot[17],output[0]);
        }
        catch (RuntimeException failed) { return false; }
    }
}
