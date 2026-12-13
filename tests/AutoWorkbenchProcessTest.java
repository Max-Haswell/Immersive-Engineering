import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchProcess;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchProcess.Result;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class AutoWorkbenchProcessTest {
    static class Energy implements IEnergyStorage {
        int value;
        Energy(int n) { value=n; }
        public int extractEnergy(int n,boolean sim) { int r=Math.min(n,value); if(!sim) value-=r; return r; }
        public int receiveEnergy(int n,boolean sim) { if(!sim) value+=n; return n; }
        public int getEnergyStored() { return value; }
        public int getMaxEnergyStored() { return 32000; }
    }
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    public static void main(String[] args) {
        Item firstItem=new Item(),second=new Item(),third=new Item(); ItemStack[] multiInputs={new ItemStack(firstItem,4),new ItemStack(second,2),new ItemStack(third,1)};
        AutoWorkbenchProcess multi=new AutoWorkbenchProcess();Energy multiEnergy=new Energy(23040);ItemStack[] multiOut={null};
        Object[] multiRecipe={new ItemStack(firstItem,2),new ItemStack(second,1)};
        check(multi.tick("multi",0,multiRecipe,new ItemStack(third),multiInputs,multiOut,multiEnergy,true)==Result.PROGRESSED);
        ItemStack preview=multi.getVisualProduct();check(preview!=null && preview.getItem()==third && preview.stackSize==1);preview.stackSize=9;check(multi.getVisualProduct().stackSize==1);
        ItemStack[] visuals=multi.getVisualItems();check(visuals.length==2 && visuals[0].getItem()==firstItem && visuals[1].getItem()==second && visuals[0].stackSize==1);
        visuals[0].stackSize=99;visuals[1]=null;check(multi.getVisualItems()[0].stackSize==1 && multi.getVisualItems()[1].getItem()==second);
        NBTTagCompound multiSave=multi.writeToNBT();AutoWorkbenchProcess reloadMulti=new AutoWorkbenchProcess();reloadMulti.readFromNBT(multiSave);
        check(reloadMulti.getVisualItems().length==0);check(reloadMulti.tick("multi",0,multiRecipe,new ItemStack(third),multiInputs,multiOut,new Energy(0),true)==Result.PAUSED);
        check(reloadMulti.getVisualItems().length==2 && reloadMulti.getVisualProduct().getItem()==third);multiInputs[1]=null;check(reloadMulti.tick("multi",0,multiRecipe,new ItemStack(third),multiInputs,multiOut,new Energy(0),true)==Result.RESET && reloadMulti.getVisualItems().length==0 && reloadMulti.getVisualProduct()==null);
        Item a=new Item(), out=new Item(); ItemStack[] inputs={new ItemStack(a,2)}, output={null};
        Object[] recipe={new ItemStack(a,2)}; ItemStack product=new ItemStack(out,3); Energy e=new Energy(23040);
        AutoWorkbenchProcess p=new AutoWorkbenchProcess();
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED && p.getProgress()==1 && e.value==22912);
        ItemStack displayed=p.getVisualItem();check(displayed!=null && displayed.getItem()==a && displayed.stackSize==1);
        displayed.energy=22;check(p.getVisualItem().energy==0 && inputs[0].energy==0 && inputs[0].stackSize==2);
        check(p.tick("bullet",0,recipe,product,inputs,output,e,false)==Result.PAUSED && p.getProgress()==1 && p.getVisualItem()!=null);
        NBTTagCompound saved=p.writeToNBT(); p=new AutoWorkbenchProcess(); p.readFromNBT(saved);check(p.getVisualItem()==null);
        // Recover only the render copy from validated inputs, even if RF/output blocks processing.
        AutoWorkbenchProcess emptyRF=new AutoWorkbenchProcess();emptyRF.readFromNBT(saved);Energy noRF=new Energy(0);
        check(emptyRF.tick("bullet",0,recipe,product,inputs,output,noRF,true)==Result.PAUSED && emptyRF.getProgress()==1 && noRF.value==0);
        check(emptyRF.getVisualItem()!=null && emptyRF.getVisualItem().getItem()==a && inputs[0].stackSize==2);
        AutoWorkbenchProcess fullOut=new AutoWorkbenchProcess();fullOut.readFromNBT(saved);ItemStack[] blockedOutput={new ItemStack(out,64)};
        check(fullOut.tick("bullet",0,recipe,product,inputs,blockedOutput,noRF,true)==Result.PAUSED && fullOut.getProgress()==1 && fullOut.getVisualItem()!=null);
        AutoWorkbenchProcess stale=new AutoWorkbenchProcess();stale.readFromNBT(saved);ItemStack[] changedInputs={new ItemStack(a,3)};
        check(stale.tick("bullet",0,recipe,product,changedInputs,output,noRF,true)==Result.RESET && stale.getVisualItem()==null && noRF.value==0);
        AutoWorkbenchProcess poweredOff=new AutoWorkbenchProcess();poweredOff.readFromNBT(saved);
        check(poweredOff.tick("bullet",0,recipe,product,inputs,output,noRF,false)==Result.PAUSED && poweredOff.getVisualItem()==null);
        for(int i=1;i<179;i++) check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED);
        output[0]=new ItemStack(out,62);
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PAUSED && p.getProgress()==179 && p.getVisualItem()!=null);
        output[0]=null;
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.COMPLETED && e.value==0);
        check(inputs[0]==null && output[0].stackSize==3 && p.getProgress()==0 && p.getVisualItem()==null);
        inputs[0]=new ItemStack(a,2); output[0]=null; e.value=500;
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED);
        NBTTagCompound first=p.writeToNBT(); p=new AutoWorkbenchProcess(); p.readFromNBT(first);
        inputs[0].energy=1; e.value=0;
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.RESET && p.getProgress()==0 && p.getVisualItem()==null);
        e.value=500; check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED);
        check(p.tick("bullet",1,recipe,product,inputs,output,e,true)==Result.PROGRESSED && p.getProgress()==1);
        check(p.tick("bullet",1,new Object[]{null},product,inputs,output,e,true)==Result.RESET);
        Item container = new Item() { public boolean hasContainerItem(ItemStack stack) { return true; } };
        inputs[0]=new ItemStack(container); recipe=new Object[]{new ItemStack(container)};
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.IDLE);
        check(inputs[0]!=null && output[0]==null);
        // The inventory has a hard 64-item limit even for unusually stackable items.
        AutoWorkbenchProcess limits=new AutoWorkbenchProcess(); ItemStack[] li={new ItemStack(a,2)}, lo={null};
        Object[] lr={new ItemStack(a,2)}; Energy le=new Energy(256);
        ItemStack oversized=new ItemStack(out,65){public int getMaxStackSize(){return 128;}};
        check(limits.tick("bullet",0,lr,oversized,li,lo,le,true)==Result.PAUSED && le.value==256 && limits.getProgress()==0);
        ItemStack one=new ItemStack(out,1){public int getMaxStackSize(){return 128;}};
        lo[0]=new ItemStack(out,64){public int getMaxStackSize(){return 128;}};
        check(limits.tick("bullet",0,lr,one,li,lo,le,true)==Result.PAUSED && le.value==256 && lo[0].stackSize==64);
        // Overlapping alternatives use a complete container-free allocation, not a greedy partial one.
        Item ret=new Item();Item filledChoice=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(ret);}};
        Item plainChoice=new Item();java.util.ArrayList<ItemStack> either=new java.util.ArrayList<ItemStack>();
        either.add(new ItemStack(filledChoice));either.add(new ItemStack(plainChoice));
        Object[] overlap={either,new ItemStack(plainChoice)};
        ItemStack[] overlapSlots={new ItemStack(filledChoice),new ItemStack(plainChoice),new ItemStack(plainChoice)};
        ItemStack[] overlapOut={null};Energy overlapEnergy=new Energy(23040);AutoWorkbenchProcess overlapProcess=new AutoWorkbenchProcess();
        for(int i=0;i<179;i++)check(overlapProcess.tick("bullet",0,overlap,product,overlapSlots,overlapOut,overlapEnergy,true)==Result.PROGRESSED);
        check(overlapProcess.tick("bullet",0,overlap,product,overlapSlots,overlapOut,overlapEnergy,true)==Result.COMPLETED);
        check(overlapSlots[0]!=null && overlapSlots[1]==null && overlapSlots[2]==null && overlapOut[0].stackSize==3 && overlapEnergy.value==0);
        // Invalid input stacks must not burn RF before the final remainder planner sees them.
        AutoWorkbenchProcess invalidInput=new AutoWorkbenchProcess();Energy ie=new Energy(512);
        ItemStack[] invalidSlots={new ItemStack(a,2),new ItemStack(a,65)};
        check(invalidInput.tick("bullet",0,lr,product,invalidSlots,new ItemStack[]{null},ie,true)==Result.IDLE && ie.value==512);
        invalidSlots[1]=null;check(invalidInput.tick("bullet",0,lr,product,invalidSlots,new ItemStack[]{null},ie,true)==Result.PROGRESSED && ie.value==384);
        invalidSlots[1]=new ItemStack(a,65);check(invalidInput.tick("bullet",0,lr,product,invalidSlots,new ItemStack[]{null},ie,true)==Result.RESET && ie.value==384);
        // Progress must be tied to recipe contents, even when allocation and output remain identical.
        AutoWorkbenchProcess signatures=new AutoWorkbenchProcess();ItemStack[] si={new ItemStack(a,2)}, so={null};
        final ItemStack requirement=new ItemStack(a,2);Object[] sr={requirement};Energy se=new Energy(1000);
        check(signatures.tick("bullet",0,sr,product,si,so,se,true)==Result.PROGRESSED);
        so[0]=new ItemStack(out,64);requirement.energy=1;
        check(signatures.tick("bullet",0,sr,product,si,so,se,true)==Result.RESET && signatures.getProgress()==0 && se.value==872);
        so[0]=null;check(signatures.tick("bullet",0,sr,product,si,so,se,true)==Result.PROGRESSED && se.value==744);
        java.util.ArrayList<ItemStack> choices=new java.util.ArrayList<ItemStack>();choices.add(new ItemStack(a));
        Object[] oreRecipe={choices};AutoWorkbenchProcess ore=new AutoWorkbenchProcess();Energy oe=new Energy(1000);
        check(ore.tick("bullet",0,oreRecipe,product,si,so,oe,true)==Result.PROGRESSED);
        NBTTagCompound oreSaved=ore.writeToNBT();ore=new AutoWorkbenchProcess();ore.readFromNBT(oreSaved);
        choices.add(new ItemStack(new Item()));oe.value=0;
        check(ore.tick("bullet",0,oreRecipe,product,si,so,oe,true)==Result.RESET && ore.getProgress()==0);
        for(int i=0;i<1024;i++)choices.add(new ItemStack(a));
        check(ore.tick("bullet",0,oreRecipe,product,si,so,oe,true)==Result.RESET);
        check(ore.tick("bullet",0,oreRecipe,product,si,so,oe,true)==Result.IDLE);
        final Object[] liveRecipe=new Object[1];
        Item changingRecipe=new Item(){public boolean hasContainerItem(ItemStack stack){((ItemStack)liveRecipe[0]).energy++;return false;}};
        liveRecipe[0]=new ItemStack(changingRecipe);ItemStack[] ci={new ItemStack(changingRecipe)};
        AutoWorkbenchProcess cp=new AutoWorkbenchProcess();Energy ce=new Energy(256);
        check(cp.tick("bullet",0,liveRecipe,product,ci,new ItemStack[]{null},ce,true)==Result.RESET && ce.value==256 && cp.getProgress()==0);
        final AutoWorkbenchProcess guarded=new AutoWorkbenchProcess();
        final ItemStack[] guardedInputs={new ItemStack(a,2)}, guardedOutput={null};
        final Object[] guardedRecipe={new ItemStack(a,2)};final ItemStack guardedProduct=new ItemStack(out,3);
        final NBTTagCompound replacement=new NBTTagCompound();replacement.setInteger("progress",1);
        final boolean[] rejected={false};
        Energy recursive=new Energy(23040) {
            public int extractEnergy(int amount,boolean sim) {
                check(guarded.isTicking());
                check(guarded.tick("bullet",0,guardedRecipe,guardedProduct,guardedInputs,guardedOutput,this,true)==Result.PAUSED);
                try { guarded.readFromNBT(replacement); throw new AssertionError(); }
                catch(IllegalStateException expected) { rejected[0]=true; }
                return super.extractEnergy(amount,sim);
            }
        };
        check(guarded.tick("bullet",0,guardedRecipe,guardedProduct,guardedInputs,guardedOutput,recursive,true)==Result.PROGRESSED);
        check(rejected[0] && !guarded.isTicking() && guarded.getProgress()==1 && recursive.value==22912);
        Energy failing=new Energy(23040) { public int extractEnergy(int n,boolean sim) { throw new IllegalStateException(); } };
        check(guarded.tick("bullet",0,guardedRecipe,guardedProduct,guardedInputs,guardedOutput,failing,true)==Result.RESET);
        check(!guarded.isTicking() && guarded.getProgress()==0 && guardedInputs[0].stackSize==2 && guardedOutput[0]==null);
        guarded.readFromNBT(new NBTTagCompound());
        // Actual extraction callback mutates the live controller: fail closed after RF was paid.
        final ItemStack[] live=new ItemStack[18];live[0]=new ItemStack(new Item());live[1]=new ItemStack(a,2);
        final ItemStack[] view=java.util.Arrays.copyOfRange(live,1,17), outView={live[17]};
        final AutoWorkbenchProcess protectedProcess=new AutoWorkbenchProcess();
        AutoWorkbenchProcess.Context context=new AutoWorkbenchProcess.Context() {
            public blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchCompletionGuard capture(ItemStack product,ItemStack[] in,ItemStack[] output,IEnergyStorage energy,int index) {
                return blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchCompletionGuard.capture(live,in,output,product,energy,index);
            }
            public boolean valid(blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchCompletionGuard guard,ItemStack product,ItemStack[] in,ItemStack[] output,IEnergyStorage energy,int index,int expected) {
                return guard!=null && guard.unchangedWithEnergy(live,in,output,product,energy,index,expected);
            }
        };
        Energy changing=new Energy(23040) { public int extractEnergy(int n,boolean sim) {
            int got=super.extractEnergy(n,sim);if(!sim)live[17]=new ItemStack(out);return got;
        }};
        check(protectedProcess.tick("bullet",0,guardedRecipe,guardedProduct,view,outView,changing,true,context)==Result.RESET);
        check(changing.value==22912 && protectedProcess.getProgress()==0 && live[1].stackSize==2 && outView[0]==null);
        NBTTagCompound invalid=new NBTTagCompound(); invalid.setInteger("progress",180); invalid.setTag("fingerprint",new NBTTagCompound());
        p.readFromNBT(invalid); check(p.getProgress()==0);
    }
}
