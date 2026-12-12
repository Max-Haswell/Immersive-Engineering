import cofh.api.energy.EnergyStorage;
import net.minecraft.nbt.NBTTagCompound;

public class EnergyStorageBoundaryTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        EnergyStorage storage=new EnergyStorage(100,20,30);
        check(storage.receiveEnergy(40,true)==20 && storage.getEnergyStored()==0);
        check(storage.receiveEnergy(40,false)==20 && storage.getEnergyStored()==20);
        check(storage.extractEnergy(40,true)==20 && storage.getEnergyStored()==20);
        check(storage.receiveEnergy(-10,false)==0 && storage.extractEnergy(-10,false)==0 && storage.getEnergyStored()==20);
        check(storage.extractEnergy(Integer.MIN_VALUE,true)==0 && storage.receiveEnergy(Integer.MIN_VALUE,true)==0);
        NBTTagCompound nbt=new NBTTagCompound();
        nbt.setInteger("Energy",-1); storage.readFromNBT(nbt); check(storage.getEnergyStored()==0);
        nbt.setInteger("Energy",Integer.MAX_VALUE); storage.readFromNBT(nbt); check(storage.getEnergyStored()==100);
        storage.setMaxReceive(-1); storage.setMaxExtract(-1);
        check(storage.receiveEnergy(10,false)==0 && storage.extractEnergy(10,false)==0);
        storage.setMaxTransfer(15);
        check(storage.extractEnergy(20,false)==15 && storage.getEnergyStored()==85);
        check(storage.receiveEnergy(50,false)==15 && storage.getEnergyStored()==100);
        storage.setCapacity(50); check(storage.getEnergyStored()==50);
        storage.setCapacity(-1); check(storage.getMaxEnergyStored()==0 && storage.getEnergyStored()==0);
        storage=new EnergyStorage(-1,-2,-3); check(storage.getMaxEnergyStored()==0 && storage.receiveEnergy(1,false)==0);
        storage=new EnergyStorage(Integer.MAX_VALUE); storage.setEnergyStored(Integer.MAX_VALUE-1);
        storage.modifyEnergyStored(Integer.MAX_VALUE); check(storage.getEnergyStored()==Integer.MAX_VALUE);
        storage.modifyEnergyStored(Integer.MIN_VALUE); check(storage.getEnergyStored()==0);
        storage.modifyEnergyStored(Integer.MIN_VALUE); check(storage.getEnergyStored()==0);
        storage.setEnergyStored(42); storage.writeToNBT(nbt); check(nbt.getInteger("Energy")==42);
    }
}
