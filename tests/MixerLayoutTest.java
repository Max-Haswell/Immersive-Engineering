import java.util.HashSet;
import java.util.EnumMap;
import java.util.Arrays;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout.Part;
public class MixerLayoutTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        EnumMap<Part,Integer> counts = new EnumMap<Part,Integer>(Part.class);
        for (Part part : Part.values()) counts.put(part, 0);
        for (int h = -1; h <= 1; h++) for (int l = -1; l <= 1; l++) for (int w = -1; w <= 1; w++) {
            Part part = MixerLayout.part(h, l, w); counts.put(part, counts.get(part)+1);
        }
        check(counts.get(Part.EMPTY) == 9 && counts.get(Part.LIGHT_ENGINEERING) == 4);
        check(counts.get(Part.REDSTONE_ENGINEERING) == 1 && counts.get(Part.PIPE) == 3);
        check(counts.get(Part.SCAFFOLDING) == 5 && counts.get(Part.SHEET_METAL) == 4 && counts.get(Part.STEEL_FENCE) == 1);
        for (int facing = 2; facing <= 5; facing++) for (boolean mirror : new boolean[]{false,true}) {
            HashSet<String> offsets = new HashSet<String>();
            for (int h = -1; h <= 1; h++) for (int l = -1; l <= 1; l++) for (int w = -1; w <= 1; w++) {
                int[] p = MixerLayout.offset(h,l,w,facing,mirror);
                check(p[1] == h && Math.abs(p[0]) <= 1 && Math.abs(p[2]) <= 1);
                check(offsets.add(Arrays.toString(p)));
                int[] reflected = MixerLayout.offset(h,l,-w,facing,!mirror);
                check(Arrays.equals(p,reflected));
            }
            check(offsets.size() == 27);
        }
        try { MixerLayout.offset(0,0,0,1,false); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
        try { MixerLayout.part(2,0,0); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
    }
}
