import forestry.api.fuels.*;import net.minecraftforge.fluids.Fluid;import blusunrize.immersiveengineering.common.util.compat.ForestryBiodieselFuel;
public class ForestryBiodieselFuelTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]args){Fluid f=new Fluid();check(!ForestryBiodieselFuel.register(null,1));check(!ForestryBiodieselFuel.register(f,Float.NaN));check(!ForestryBiodieselFuel.register(f,Float.POSITIVE_INFINITY));check(!ForestryBiodieselFuel.register(f,0));check(!ForestryBiodieselFuel.register(f,Float.MAX_VALUE));check(!ForestryBiodieselFuel.register(f,.00001f));check(ForestryBiodieselFuel.register(f,1.5f));EngineBronzeFuel fuel=FuelManager.bronzeEngineFuel.get(f);check(fuel.duration==3750 && fuel.power==50 && fuel.heat==1);check(!ForestryBiodieselFuel.register(f,2) && FuelManager.bronzeEngineFuel.get(f)==fuel);FuelManager.bronzeEngineFuel=null;check(!ForestryBiodieselFuel.register(new Fluid(),1));}
}
