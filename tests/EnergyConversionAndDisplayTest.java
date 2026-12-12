import blusunrize.immersiveengineering.common.util.compat.EnergyConversionMath;
import blusunrize.immersiveengineering.common.blocks.metal.EnergyChargeDisplay;

public class EnergyConversionAndDisplayTest {
    private static void check(boolean value) { if(!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(EnergyConversionMath.euToRf(.25,4)==1);
        check(EnergyConversionMath.euToRf(.75,4)==3);
        check(EnergyConversionMath.euToRf(Math.nextDown(.25),4)==0);
        check(EnergyConversionMath.euToRf(-1,4)==0);
        check(EnergyConversionMath.euToRf(Double.NaN,4)==0);
        check(EnergyConversionMath.euToRf(Double.POSITIVE_INFINITY,4)==0);
        check(EnergyConversionMath.euToRf(Double.MAX_VALUE,4)==Integer.MAX_VALUE);
        check(EnergyConversionMath.euToRf(1,0)==0);
        check(EnergyConversionMath.rfToEu(1,4)==.25);
        check(EnergyConversionMath.rfToEu(-1,4)==0);
        check(EnergyConversionMath.rfToEu(10,0)==0);
        check(EnergyChargeDisplay.fraction(0,0)==0);
        check(EnergyChargeDisplay.fraction(Double.NaN,10)==0);
        check(EnergyChargeDisplay.fraction(10,Double.POSITIVE_INFINITY)==0);
        check(EnergyChargeDisplay.fraction(-1,10)==0);
        check(EnergyChargeDisplay.fraction(100,10)==1);
        check(EnergyChargeDisplay.decile(Integer.MAX_VALUE,Integer.MAX_VALUE)==10);
        check(EnergyChargeDisplay.decile(1,2)==5);
        check(EnergyChargeDisplay.comparator(1,2)==7);
        check(EnergyChargeDisplay.comparator(100,10)==15);
    }
}
