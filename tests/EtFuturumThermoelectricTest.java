import cpw.mods.fml.common.registry.GameRegistry;import net.minecraft.block.Block;
import blusunrize.immersiveengineering.api.energy.ThermoelectricHandler;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumThermoelectric;
public class EtFuturumThermoelectricTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]a){
  check(!EtFuturumThermoelectric.register());
  Block absent=new Block("etfuturum:disabled");absent.hasItem=false;GameRegistry.magma=absent;check(!EtFuturumThermoelectric.register());
  Block unnamed=new Block("");GameRegistry.magma=unnamed;check(!EtFuturumThermoelectric.register());
  Block magma=new Block("etfuturum:magma");GameRegistry.magma=magma;check(EtFuturumThermoelectric.register());
  check(ThermoelectricHandler.getTemperature(magma,0)==1300 && ThermoelectricHandler.getTemperature(magma,1)==-1 && !EtFuturumThermoelectric.register());
  Block custom=new Block("custom:magma");GameRegistry.magma=custom;ThermoelectricHandler.registerSourceInKelvin("custom:magma::0",1000);
  check(!EtFuturumThermoelectric.register() && ThermoelectricHandler.getTemperature(custom,0)==1000);
 }
}
