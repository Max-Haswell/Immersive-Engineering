import blusunrize.immersiveengineering.common.blocks.metal.MixerEnergyAccess;
import cofh.api.energy.IEnergyStorage;

public class MixerEnergyAccessTest {
    static class Storage implements IEnergyStorage {
        int value=500;
        public int receiveEnergy(int amount, boolean simulate) { int n=Math.min(amount,1000-value); if (!simulate) value+=n; return n; }
        public int extractEnergy(int amount, boolean simulate) { int n=Math.min(amount,value); if (!simulate) value-=n; return n; }
        public int getEnergyStored() { return value; }
        public int getMaxEnergyStored() { return 1000; }
    }
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Storage s=new Storage();
        check(MixerEnergyAccess.extract(s,false,true,200,false)==0 && s.value==500);
        check(MixerEnergyAccess.extract(s,true,false,200,false)==0 && s.value==500);
        check(MixerEnergyAccess.receive(s,true,true,100,false)==0 && s.value==500);
        check(MixerEnergyAccess.receive(s,false,false,100,false)==0 && s.value==500);
        check(MixerEnergyAccess.receive(s,false,true,-1,false)==0 && s.value==500);
        check(MixerEnergyAccess.extract(s,true,true,-1,false)==0 && s.value==500);
        check(MixerEnergyAccess.extract(s,true,true,1000,true)==256 && s.value==500);
        check(MixerEnergyAccess.extract(s,true,true,1000,false)==256 && s.value==244);
        check(MixerEnergyAccess.extract(s,true,true,1000,false)==244 && s.value==0);
        check(MixerEnergyAccess.receive(s,false,true,100,true)==100 && s.value==0);
        check(MixerEnergyAccess.receive(s,false,true,100,false)==100 && s.value==100);
    }
}
