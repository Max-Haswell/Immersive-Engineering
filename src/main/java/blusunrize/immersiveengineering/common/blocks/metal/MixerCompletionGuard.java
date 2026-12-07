package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Snapshot used to reject a mixer completion if callbacks changed its inputs. */
public final class MixerCompletionGuard
{
    private final ItemStack[] identity;
    private final ItemStack[] items;
    private final List<FluidStack> fluids;
    private final MultiFluidTank tank;
    private final IEnergyStorage energy;
    private final int storedEnergy;

    private MixerCompletionGuard(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory)
    {
        this.tank=tank; this.energy=energy; this.identity=inventory;
        this.items=new ItemStack[inventory.length];
        for (int i=0;i<inventory.length;i++) items[i]=inventory[i]==null ? null : inventory[i].copy();
        this.fluids=tank.getFluids();
        this.storedEnergy=energy.getEnergyStored();
    }

    /** Reject malformed inputs and callback failures rather than completing speculatively. */
    public static MixerCompletionGuard capture(MultiFluidTank tank, IEnergyStorage energy, ItemStack[] inventory)
    {
        if (tank==null || energy==null || inventory==null || inventory.length>8) return null;
        try { return new MixerCompletionGuard(tank,energy,inventory); }
        catch (RuntimeException failed) { return null; }
    }

    /**
     * Checks identity and contents, including all fluid layer ordering and tags. Callers
     * must additionally validate tile ownership, structure, process and recipe identity,
     * prevent reentrant execution, and avoid callbacks between this check and commit.
     * Equality of snapshots cannot detect transient changes later reversed by a callback.
     */
    public boolean unchanged(MultiFluidTank currentTank, IEnergyStorage currentEnergy, ItemStack[] inventory)
    { return unchangedWithEnergy(currentTank,currentEnergy,inventory,storedEnergy); }

    public boolean unchangedWithEnergy(MultiFluidTank currentTank, IEnergyStorage currentEnergy, ItemStack[] inventory, int expectedEnergy)
    {
        if (currentTank!=tank || currentEnergy!=energy || inventory!=identity || inventory.length!=items.length) return false;
        try
        {
            if (energy.getEnergyStored()!=expectedEnergy) return false;
            for (int i=0;i<items.length;i++) if (!ItemStack.areItemStacksEqual(items[i],inventory[i])) return false;
            List<FluidStack> current=tank.getFluids();
            if (current.size()!=fluids.size()) return false;
            for (int i=0;i<fluids.size();i++)
                if (current.get(i).amount!=fluids.get(i).amount || !current.get(i).isFluidEqual(fluids.get(i))) return false;
            return true;
        }
        catch (RuntimeException failed) { return false; }
    }
}
