import blusunrize.immersiveengineering.common.blocks.turret.TurretTargetRules;

public class TurretTargetRulesTest {
    private static void expect(boolean expected,double x,double y,double z,double r) {
        if(TurretTargetRules.inRange(0,0,0,x,y,z,r)!=expected) throw new AssertionError(x+","+y+","+z+" range "+r);
    }
    public static void main(String[] args) {
        expect(false,0,0,0,16); expect(false,.5,.5,.5,16); expect(true,1,0,0,16);
        expect(true,16,0,0,16); expect(false,16.001,0,0,16); expect(false,16,16,0,16);
        expect(true,3,4,0,5); expect(false,3,4,.01,5);
        expect(false,Double.NaN,0,0,16); expect(false,Double.POSITIVE_INFINITY,0,0,16);
        expect(false,1,0,0,Double.NaN); expect(false,1,0,0,Double.POSITIVE_INFINITY);
        expect(false,1,0,0,0); expect(false,1,0,0,65); expect(false,Double.MAX_VALUE,0,0,16);
        if(TurretTargetRules.inRange(Double.MAX_VALUE,0,0,-Double.MAX_VALUE,0,0,16)) throw new AssertionError("overflow");
    }
}
