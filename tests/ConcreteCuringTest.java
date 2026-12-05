import blusunrize.immersiveengineering.common.blocks.concrete.ConcreteCuring;
import blusunrize.immersiveengineering.common.blocks.concrete.ConcreteCuring.Shape;

public class ConcreteCuringTest {
    static void check(boolean value) { if(!value) throw new AssertionError(); }
    public static void main(String[] args) {
        for(int level=0;level<16;level++) {
            int threshold=Math.min(14,16-level);
            for(int age=0;age<16;age++) {
                check(ConcreteCuring.isReady(level,age)==(age>=threshold));
                check(ConcreteCuring.nextAge(level,age)==Math.min(15,age+1));
            }
            Shape expected=level>=14 ? Shape.SHEET : level>=10 ? Shape.QUARTER : level>=6 ? Shape.HALF : level>=2 ? Shape.THREE_QUARTER : Shape.FULL;
            check(ConcreteCuring.shape(level)==expected);
        }
        try { ConcreteCuring.isReady(-1,0); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
        try { ConcreteCuring.nextAge(0,16); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
        try { ConcreteCuring.shape(16); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
    }
}
