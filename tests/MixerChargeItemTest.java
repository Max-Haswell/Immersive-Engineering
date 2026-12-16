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
        check(MixerChargeItem.charge(source,invalid,100)==null && source.energy==100 && invalid.stackSize==1);
        ItemStack dishonest=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { return n+1; }
        });
        check(MixerChargeItem.charge(source,dishonest,100)==null && source.energy==100);
        ItemStack overfill=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { return sim ? n : n+1; }
        });
        check(MixerChargeItem.charge(source,overfill,100)==null && source.energy==0);

        source.energy=100;
        ItemStack partial=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { if (!sim) { stack.energy+=40; return 40; } return n; }
        });
        r=MixerChargeItem.charge(source,partial,100);
        check(r!=null && r.transferred==40 && r.stack.energy==40 && source.energy==0);
        source.energy=100;
        ItemStack tooMuch=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { if(!sim) stack.energy+=n+1; return n; }
        });
        check(MixerChargeItem.charge(source,tooMuch,100)==null && source.energy==0 && tooMuch.energy==0);
        source.energy=100;
        ItemStack noEnergy=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { return n; }
        });
        check(MixerChargeItem.charge(source,noEnergy,100)==null && source.energy==0 && noEnergy.energy==0);
        source.energy=100;
        final Storage sourceForCheck=source;
        final int[] calls={0};
        MixerChargeItem.Check revoked=new MixerChargeItem.Check() { public boolean valid() { calls[0]++; return false; } };
        check(MixerChargeItem.charge(sourceForCheck,new ItemStack(new Battery()),100,revoked)==null && source.energy==100 && calls[0]==1);
        calls[0]=0;
        MixerChargeItem.Check revokedAfterDebit=new MixerChargeItem.Check() { public boolean valid() { return ++calls[0]==1; } };
        check(MixerChargeItem.charge(sourceForCheck,new ItemStack(new Battery()),100,revokedAfterDebit)==null && source.energy==0 && calls[0]==2);
        // Simulations and item callbacks must not silently change the RF source.
        Storage lying=new Storage(){public int extractEnergy(int n,boolean sim){return Math.min(n,energy);}};
        check(MixerChargeItem.charge(lying,new ItemStack(new Battery()),100)==null && lying.energy==500);
        Storage overreporting=new Storage(){public int extractEnergy(int n,boolean sim){return sim ? n+1 : super.extractEnergy(n,false);}};
        check(MixerChargeItem.charge(overreporting,new ItemStack(new Battery()),100)==null && overreporting.energy==500);
        Storage phantom=new Storage(){public int extractEnergy(int n,boolean sim){return sim ? n : super.extractEnergy(n,false);}};
        phantom.energy=20;check(MixerChargeItem.charge(phantom,new ItemStack(new Battery()),100)==null && phantom.energy==20);
        Storage mutatingSimulation=new Storage(){public int extractEnergy(int n,boolean sim){if(sim)energy--;return Math.min(n,energy);}};
        check(MixerChargeItem.charge(mutatingSimulation,new ItemStack(new Battery()),100)==null && mutatingSimulation.energy==499);
        final Storage changed=new Storage();
        ItemStack sideEffect=new ItemStack(new Battery(){public int receiveEnergy(ItemStack s,int n,boolean sim){if(sim)changed.energy--;return super.receiveEnergy(s,n,sim);}});
        check(MixerChargeItem.charge(changed,sideEffect,100)==null && changed.energy==499);
        final Storage commitChanged=new Storage();
        ItemStack commitSideEffect=new ItemStack(new Battery(){public int receiveEnergy(ItemStack s,int n,boolean sim){int r=super.receiveEnergy(s,n,sim);if(!sim)commitChanged.energy++;return r;}});
        check(MixerChargeItem.charge(commitChanged,commitSideEffect,100)==null && commitChanged.energy==401);
        source.energy=100;
        ItemStack throwing=new ItemStack(new Battery() {
            public int receiveEnergy(ItemStack stack,int n,boolean sim) { if(!sim) throw new RuntimeException(); return n; }
        });
        try { MixerChargeItem.charge(source,throwing,100); throw new AssertionError(); }
        catch(RuntimeException expected) { check(source.energy==0); }
    }
}
