import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.Result;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

public class MixerProcessTest {
    static class Energy implements IEnergyStorage {
        int value;
        Energy(int value) { this.value = value; }
        public int extractEnergy(int amount, boolean simulate) { int n = Math.min(amount, value); if (!simulate) value -= n; return n; }
        public int receiveEnergy(int amount, boolean simulate) { if (!simulate) value += amount; return amount; }
        public int getEnergyStored() { return value; }
        public int getMaxEnergyStored() { return 1000; }
    }
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    static FluidStack f(String name, int amount) { return new FluidStack(name, amount, ""); }
    public static void main(String[] args) {
        Item clay = new Item();
        MixerRecipe.addRecipe(f("output", 4), f("water", 4), new Object[]{new ItemStack(clay, 2)}, 5);
        MultiFluidTank tank = new MultiFluidTank(8);
        tank.fill(f("water", 4), true); tank.fill(f("other", 4), true);
        ItemStack[] items = {new ItemStack(clay, 1), new ItemStack(clay, 2)};
        Energy energy = new Energy(3); MixerProcess process = new MixerProcess();
        check(process.tick(tank, energy, items, true) == Result.PROGRESSED);
        check(process.tick(tank, energy, items, false) == Result.PAUSED && process.getProgress() == 1);
        check(process.tick(tank, energy, items, true) == Result.PROGRESSED);
        check(process.tick(tank, energy, items, true) == Result.PROGRESSED);
        check(process.tick(tank, energy, items, true) == Result.PAUSED && process.getProgress() == 3);
        check(tank.getFluidAmount() == 8 && items[0].stackSize == 1 && items[1].stackSize == 2);
        energy.receiveEnergy(2, false);
        check(process.tick(tank, energy, items, true) == Result.COMPLETED && energy.value == 0);
        check(tank.getFluidAmount() == 8 && tank.getFluid().isFluidEqual(f("output", 1)));
        check(items[0] == null && items[1].stackSize == 1 && process.getProgress() == 0);
        tank.drain(f("output", 4), true); tank.fill(f("water", 4), true);
        items[0] = new ItemStack(clay, 1); energy.value = 10;
        check(process.tick(tank, energy, items, true) == Result.PROGRESSED);
        items[0] = null; // insufficient ingredients invalidates the pending process
        check(process.tick(tank, energy, items, true) == Result.RESET && process.getProgress() == 0);
        check(tank.getFluidAmount() == 8 && items[1].stackSize == 1);
        // Invalid unused or used stacks must not spend RF while the final plan cannot fit.
        MultiFluidTank invalidTank=new MultiFluidTank(8);invalidTank.fill(f("water",4),true);
        ItemStack[] invalidItems={new ItemStack(clay,2),new ItemStack(clay,65)};Energy invalidEnergy=new Energy(10);MixerProcess invalidProcess=new MixerProcess();
        check(invalidProcess.tick(invalidTank,invalidEnergy,invalidItems,true)==Result.IDLE && invalidEnergy.value==10);
        invalidItems[1]=null;check(invalidProcess.tick(invalidTank,invalidEnergy,invalidItems,true)==Result.PROGRESSED && invalidEnergy.value==9);
        invalidItems[1]=new ItemStack(clay,65);check(invalidProcess.tick(invalidTank,invalidEnergy,invalidItems,true)==Result.RESET && invalidEnergy.value==9);
        check(invalidTank.getFluidAmount()==4 && invalidItems[0].stackSize==2);
        // Insufficient space for a recipe producing more than it consumes.
        MixerRecipe.addRecipe(f("large", 5), f("other", 4), new Object[]{}, 1);
        check(process.tick(tank, energy, items, true) == Result.IDLE);
        // A too-large earlier recipe must not hide a later matching recipe that fits.
        MixerRecipe fitting = MixerRecipe.addRecipe(f("small", 2), f("other", 4), new Object[]{}, 1);
        check(MixerRecipe.findRecipeThatFits(f("other", 4), items, 8, 8) == fitting);
        check(MixerRecipe.findRecipeThatFits(f("other", 4), items, 9, 8) == null);
        check(MixerRecipe.findRecipeThatFits(f("other", 4), items, 3, 8) == null);
        check(MixerRecipe.findRecipeWithRemaindersThatFits(f("other", 4), items, 3, 8) == null);
        check(MixerRecipe.findRecipeThatFits(null, items, 8, 8) == null);

        check(process.tick(tank, energy, items, true) == Result.PROGRESSED);
        check(process.tick(tank, energy, items, true) == Result.COMPLETED);
        check(tank.getFluidAmount() == 6 && tank.getFluid().isFluidEqual(f("small", 1)));

        // Failed actual extraction cannot produce unpaid progress, even if simulation succeeded.
        IEnergyStorage broken = new Energy(5) {
            public int extractEnergy(int amount, boolean simulate) { return simulate ? amount : 0; }
        };
        MultiFluidTank safeTank = new MultiFluidTank(8); safeTank.fill(f("water",4),true);
        ItemStack[] safeItems = {new ItemStack(clay,2)}; MixerProcess safe = new MixerProcess();
        check(safe.tick(safeTank,broken,safeItems,true)==Result.RESET && safe.getProgress()==0);
        check(safeTank.getFluidAmount()==4 && safeItems[0].stackSize==2);
        Energy paid = new Energy(5);
        check(safe.tick(safeTank,paid,safeItems,true)==Result.PROGRESSED);
        safeItems[0]=null;
        check(safe.tick(safeTank,paid,safeItems,true)==Result.RESET && safe.getProgress()==0);
        check(safe.writeToNBT().getInteger("progress")==0);

        // Ore-dictionary alternatives with container remainders are never silently consumed.
        Item withContainer = new Item() { public boolean hasContainerItem(ItemStack stack) { return true; } };
        Item withoutContainer = new Item();
        net.minecraftforge.oredict.OreDictionary.getOres("mixerTestIngredient").add(new ItemStack(withContainer));
        net.minecraftforge.oredict.OreDictionary.getOres("mixerTestIngredient").add(new ItemStack(withoutContainer));
        MixerRecipe containerRecipe = MixerRecipe.addRecipe(f("containerOutput", 1), f("containerInput", 1), new Object[]{"mixerTestIngredient"}, 1);
        ItemStack[] alternatives = {new ItemStack(withContainer), new ItemStack(withoutContainer)};
        int[] safePlan = containerRecipe.plan(f("containerInput",1), alternatives);
        check(safePlan != null && safePlan[0] == 0 && safePlan[1] == 1);
        alternatives[1] = null;
        check(containerRecipe.plan(f("containerInput",1), alternatives) == null);
        MultiFluidTank containerTank = new MultiFluidTank(2); containerTank.fill(f("containerInput",1),true);
        check(new MixerProcess().tick(containerTank,new Energy(5),alternatives,true)==Result.PAUSED);
        check(alternatives[0].stackSize==1 && containerTank.getFluidAmount()==1);

        // A new allocation must clear the persisted progress even when RF is insufficient.
        MultiFluidTank switchTank = new MultiFluidTank(8); switchTank.fill(f("water",4),true);
        ItemStack[] switchItems = {new ItemStack(clay,2), null}; Energy switchEnergy = new Energy(1);
        MixerProcess switching = new MixerProcess();
        check(switching.tick(switchTank,switchEnergy,switchItems,true)==Result.PROGRESSED);
        switchItems[0]=null; switchItems[1]=new ItemStack(clay,2);
        check(switching.tick(switchTank,switchEnergy,switchItems,true)==Result.RESET);
        check(switching.writeToNBT().getInteger("progress")==0);

        MultiFluidTank reloadTank = new MultiFluidTank(8); reloadTank.fill(f("water",4),true);
        ItemStack[] reloadItems = {new ItemStack(clay,2)}; Energy reloadEnergy = new Energy(5);
        MixerProcess before = new MixerProcess();
        check(before.tick(reloadTank,reloadEnergy,reloadItems,true)==Result.PROGRESSED && reloadEnergy.value==4);
        NBTTagCompound saved=before.writeToNBT(); MixerProcess after = new MixerProcess(); after.readFromNBT(saved);
        check(after.tick(reloadTank,reloadEnergy,reloadItems,false)==Result.PAUSED);
        NBTTagCompound paused=after.writeToNBT(); after=new MixerProcess(); after.readFromNBT(paused);
        check(after.tick(reloadTank,reloadEnergy,reloadItems,true)==Result.PROGRESSED && after.getProgress()==2);
        check(after.tick(reloadTank,reloadEnergy,reloadItems,true)==Result.PROGRESSED);
        check(after.tick(reloadTank,reloadEnergy,reloadItems,true)==Result.COMPLETED && reloadEnergy.value==0);
        check(reloadItems[0]==null && reloadTank.getFluid().isFluidEqual(f("output",1)));

        // Replacement by another valid Ore Dictionary alternative in the same slot
        // must not inherit earlier paid progress, either live or across a reload.
        Item oreA=new Item(),oreB=new Item();
        net.minecraftforge.oredict.OreDictionary.getOres("fingerprintTest").add(new ItemStack(oreA));
        net.minecraftforge.oredict.OreDictionary.getOres("fingerprintTest").add(new ItemStack(oreB));
        MixerRecipe.addRecipe(f("fingerprintOut",4),f("fingerprintIn",4),new Object[]{"fingerprintTest"},8);
        MultiFluidTank ft=new MultiFluidTank(8);ft.fill(f("fingerprintIn",4),true);
        ItemStack[] fi={new ItemStack(oreA)};Energy fe=new Energy(100);MixerProcess fp=new MixerProcess();
        check(fp.tick(ft,fe,fi,true)==Result.PROGRESSED && fp.tick(ft,fe,fi,true)==Result.PROGRESSED && fp.getProgress()==2);
        NBTTagCompound fingerprintSaved=fp.writeToNBT();
        fi[0]=new ItemStack(oreB);
        check(fp.tick(ft,fe,fi,true)==Result.PROGRESSED && fp.getProgress()==1);
        MixerProcess mismatch=new MixerProcess();mismatch.readFromNBT(fingerprintSaved);
        check(mismatch.tick(ft,fe,fi,true)==Result.PROGRESSED && mismatch.getProgress()==1);
        fi[0]=new ItemStack(oreA);MixerProcess match=new MixerProcess();match.readFromNBT(fingerprintSaved);
        check(match.tick(ft,fe,fi,true)==Result.PROGRESSED && match.getProgress()==3);
        fi[0].energy=7;
        check(match.tick(ft,fe,fi,true)==Result.PROGRESSED && match.getProgress()==1);
        fi[0].stackSize=2;
        check(match.tick(ft,fe,fi,true)==Result.PROGRESSED && match.getProgress()==1);
        fi[0].stackTagCompound=new NBTTagCompound();fi[0].stackTagCompound.setString("variant","A");
        check(match.tick(ft,fe,fi,true)==Result.PROGRESSED && match.getProgress()==1);
        check(match.tick(ft,fe,fi,true)==Result.PROGRESSED && match.getProgress()==2);
        NBTTagCompound tagged=match.writeToNBT(); MixerProcess taggedReload=new MixerProcess();taggedReload.readFromNBT(tagged);
        check(taggedReload.tick(ft,fe,fi,true)==Result.PROGRESSED && taggedReload.getProgress()==3);
        fi[0].stackTagCompound.setString("variant","B"); MixerProcess changedTag=new MixerProcess();changedTag.readFromNBT(tagged);
        check(changedTag.tick(ft,fe,fi,true)==Result.PROGRESSED && changedTag.getProgress()==1);
        // Legacy NBT had no item fingerprint; reset it rather than guessing.
        NBTTagCompound legacy=fingerprintSaved.copy();legacy.setInteger("itemFingerprintVersion",0);
        fi[0]=new ItemStack(oreA);MixerProcess legacyProcess=new MixerProcess();legacyProcess.readFromNBT(legacy);
        check(legacyProcess.tick(ft,fe,fi,true)==Result.PROGRESSED && legacyProcess.getProgress()==1);
        NBTTagCompound corruptItems=fingerprintSaved.copy();corruptItems.setTag("reservedItems",new net.minecraft.nbt.NBTTagList());
        MixerProcess brokenItems=new MixerProcess();brokenItems.readFromNBT(corruptItems);
        check(brokenItems.tick(ft,fe,fi,true)==Result.PROGRESSED && brokenItems.getProgress()==1);
        check(ft.getFluidAmount()==4 && fi[0].stackSize==1);

        // Callbacks cannot reset or replace process state in the middle of a tick,
        // even if they catch the rejection and the tick continues.
        final MixerProcess guarded=new MixerProcess();
        final NBTTagCompound injected=fingerprintSaved.copy();
        final int[] rejected={0};
        MixerProcess.Context attack=new MixerProcess.Context() {
            public boolean valid(ItemStack[] inventory) {
                try { guarded.reset(); } catch (IllegalStateException expected) { rejected[0]++; }
                try { guarded.readFromNBT(injected); } catch (IllegalStateException expected) { rejected[0]++; }
                return true;
            }
        };
        check(guarded.tick(ft,fe,fi,true,attack)==Result.PROGRESSED && guarded.getProgress()==1 && rejected[0]>=2);
        check(guarded.tick(ft,fe,fi,true,attack)==Result.PROGRESSED && guarded.getProgress()==2);
        guarded.reset(); check(guarded.getProgress()==0);
        guarded.readFromNBT(fingerprintSaved);
        check(guarded.tick(ft,fe,fi,true)==Result.PROGRESSED && guarded.getProgress()==3);
        // An uncaught callback exception aborts the tick without consuming inputs.
        MixerProcess.Context uncaught=new MixerProcess.Context() {
            public boolean valid(ItemStack[] inventory) { guarded.reset(); return true; }
        };
        int energyBefore=fe.value;
        check(guarded.tick(ft,fe,fi,true,uncaught)==Result.RESET && guarded.getProgress()==0);
        check(fe.value==energyBefore && ft.getFluidAmount()==4 && fi[0].stackSize==1);

        MultiFluidTank changed = new MultiFluidTank(8); changed.fill(f("water",4),true);
        ItemStack[] changedItems={new ItemStack(clay,1),new ItemStack(clay,1)};
        MixerProcess invalid = new MixerProcess(); invalid.readFromNBT(saved); Energy fresh=new Energy(5);
        check(invalid.tick(changed,fresh,changedItems,true)==Result.PROGRESSED && invalid.getProgress()==1 && fresh.value==4);
        NBTTagCompound corrupt=saved.copy(); corrupt.setInteger("progress",100);
        MixerProcess bad=new MixerProcess(); bad.readFromNBT(corrupt); fresh.value=5;
        check(bad.tick(changed,fresh,changedItems,true)==Result.PROGRESSED && bad.getProgress()==1);
    }
}
