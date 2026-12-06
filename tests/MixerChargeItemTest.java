import blusunrize.immersiveengineering.common.blocks.metal.MixerChargeItem;
import cofh.api.energy.IEnergyContainerItem;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class MixerChargeItemTest {
    static class Storage implements IEnergyStorage {
        int energy = 500;
        public int receiveEnergy(int n, boolean sim) { return 0; }
        public int extractEnergy(int n, boolean sim) { int v=Math.min(energy,n); if(!sim) energy-=v; return v; }
        public int getEnergyStored() { return energy; }
        public int getMaxEnergyStored() { return 500; }
    }
    static class Battery extends Item implements IEnergyContainerItem {
        public int receiveEnergy(ItemStack s,int n,boolean sim) { int v=Math.min(n,300-s.energy); if (!sim) s.energy+=v; return v; }
        public int extractEnergy(ItemStack s,int n,boolean sim) { return 0; }
        public int getEnergyStored(ItemStack s) { return s.energy; }
        public int getMaxEnergyStored(ItemStack s) { return 300; }
    }
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    public static void main(String[] args) {
        Storage source=new Storage(); ItemStack held=new ItemStack(new Battery());
        check(MixerChargeItem.charge(source,null,256)==null);
        check(MixerChargeItem.charge(source,new ItemStack(new Battery(),2),256)==null);
        check(MixerChargeItem.charge(source,new ItemStack(new Item()),256)==null);
        check(source.energy==500);
        MixerChargeItem.Result r=MixerChargeItem.charge(source,held,1000);
        check(r.transferred==256 && r.stack.energy==256 && held.energy==0 && source.energy==244);
        r=MixerChargeItem.charge(source,r.stack,256);
        check(r.transferred==44 && r.stack.energy==300 && source.energy==200);
        check(MixerChargeItem.charge(source,r.stack,256)==null && source.energy==200);
        ItemStack invalid=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { if(!sim) stack.stackSize=64; return n; }
        });
        check(MixerChargeItem.charge(source,invalid,100)==null && source.energy==200 && invalid.stackSize==1);
        ItemStack dishonest=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { return n+1; }
        });
        check(MixerChargeItem.charge(source,dishonest,100)==null && source.energy==200);
        ItemStack overfill=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { return sim ? n : n+1; }
        });
        check(MixerChargeItem.charge(source,overfill,100)==null && source.energy==200);

    }
}
