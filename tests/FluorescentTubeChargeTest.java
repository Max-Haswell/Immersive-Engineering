import blusunrize.immersiveengineering.common.entities.FluorescentTubeCharge;
import cofh.api.energy.EnergyStorage;
public class FluorescentTubeChargeTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  EnergyStorage storage=new EnergyStorage(48000); FluorescentTubeCharge charge=new FluorescentTubeCharge();
  check(!charge.isActive() && !charge.pulse(storage,0,0,0,false));
  storage.receiveEnergy(5,false); check(!charge.pulse(storage,9.1,0,0,false) && storage.getEnergyStored()==5);
  check(!charge.pulse(storage,0,4.51,0,true) && storage.getEnergyStored()==5);
  check(!charge.pulse(storage,Double.NaN,0,0,false) && !charge.pulse(storage,0,Double.POSITIVE_INFINITY,0,false));
  check(charge.pulse(storage,9,-9,9,false) && storage.getEnergyStored()==4 && charge.isActive());
  for(int i=0;i<34;i++)charge.tick(); check(charge.isActive());
  charge.tick(); check(!charge.isActive());
  check(charge.pulse(storage,4.5,0,0,true)); for(int i=0;i<20;i++)charge.tick();
  check(charge.pulse(storage,0,0,0,false)); for(int i=0;i<34;i++)charge.tick(); check(charge.isActive());
  charge.clear(); check(!charge.isActive() && storage.getEnergyStored()==2);
 }
}
