import blusunrize.immersiveengineering.common.items.FluorescentTubeColor;
public final class FluorescentTubeColorTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        check(FluorescentTubeColor.adjust(0xffffff, 100) == 0xfeffff);
        check(FluorescentTubeColor.adjust(0xffffff, 101) == 0xffffff);
        check(FluorescentTubeColor.adjust(0x000000, 102) == 0);
        check(FluorescentTubeColor.adjust(0x000000, 103) == 0x000100);
        check(FluorescentTubeColor.adjust(0x123456, 110) == 0x123446);
        check(FluorescentTubeColor.adjust(0x123456, 111) == 0x123466);
        check(FluorescentTubeColor.adjust(0, 99) == -1);
        check(FluorescentTubeColor.adjust(0, 112) == -1);
    }
}
