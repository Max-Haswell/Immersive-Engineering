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
        Item a=new Item(), out=new Item(); ItemStack[] inputs={new ItemStack(a,2)}, output={null};
        Object[] recipe={new ItemStack(a,2)}; ItemStack product=new ItemStack(out,3); Energy e=new Energy(23040);
        AutoWorkbenchProcess p=new AutoWorkbenchProcess();
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED && p.getProgress()==1 && e.value==22912);
        check(p.tick("bullet",0,recipe,product,inputs,output,e,false)==Result.PAUSED && p.getProgress()==1);
        NBTTagCompound saved=p.writeToNBT(); p=new AutoWorkbenchProcess(); p.readFromNBT(saved);
        for(int i=1;i<179;i++) check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED);
        output[0]=new ItemStack(out,62);
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PAUSED && p.getProgress()==179);
        output[0]=null;
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.COMPLETED && e.value==0);
        check(inputs[0]==null && output[0].stackSize==3 && p.getProgress()==0);
        inputs[0]=new ItemStack(a,2); output[0]=null; e.value=500;
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED);
        NBTTagCompound first=p.writeToNBT(); p=new AutoWorkbenchProcess(); p.readFromNBT(first);
        inputs[0].energy=1; e.value=0;
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.RESET && p.getProgress()==0);
        e.value=500; check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.PROGRESSED);
        check(p.tick("bullet",1,recipe,product,inputs,output,e,true)==Result.PROGRESSED && p.getProgress()==1);
        check(p.tick("bullet",1,new Object[]{null},product,inputs,output,e,true)==Result.RESET);
        Item container = new Item() { public boolean hasContainerItem(ItemStack stack) { return true; } };
        inputs[0]=new ItemStack(container); recipe=new Object[]{new ItemStack(container)};
        check(p.tick("bullet",0,recipe,product,inputs,output,e,true)==Result.IDLE);
        check(inputs[0]!=null && output[0]==null);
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
        NBTTagCompound invalid=new NBTTagCompound(); invalid.setInteger("progress",180); invalid.setTag("fingerprint",new NBTTagCompound());
        p.readFromNBT(invalid); check(p.getProgress()==0);
    }
}
