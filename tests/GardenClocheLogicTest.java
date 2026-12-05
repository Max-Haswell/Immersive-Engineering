import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheLogic;
public class GardenClocheLogicTest {
    private static void check(boolean b) { if (!b) throw new AssertionError(); }
    public static void main(String[] args) {
        check(GardenClocheLogic.partOffset(0) == 0);
        check(GardenClocheLogic.partOffset(1) == 1);
        check(GardenClocheLogic.partOffset(2) == 2);
        check(GardenClocheLogic.partOffset(3) == 0);
        check(GardenClocheLogic.partOffset(15) == 0);
        check(GardenClocheLogic.advance(0, false, 200) == 1);
        check(GardenClocheLogic.advance(0, true, 200) == 2);
        check(GardenClocheLogic.advance(199, true, 200) == 200);
        check(GardenClocheLogic.advance(-1, false, 200) == 1);
        check(GardenClocheLogic.advance(10, false, 0) == 0);
        check(GardenClocheLogic.canFit(63, 1, 64));
        check(!GardenClocheLogic.canFit(63, 2, 64));
        check(!GardenClocheLogic.canFit(64, 1, 64));
        check(!GardenClocheLogic.canFit(-1, 1, 64));
    }
}
