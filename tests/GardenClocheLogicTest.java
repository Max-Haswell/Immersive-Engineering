import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheLogic;
public class GardenClocheLogicTest {
    private static void check(boolean b) { if (!b) throw new AssertionError(); }
    public static void main(String[] args) {
        check(GardenClocheLogic.partOffset(0) == 0);
        check(GardenClocheLogic.partOffset(1) == 1);
        check(GardenClocheLogic.partOffset(2) == 2);
        check(GardenClocheLogic.partOffset(3) == 0);
        check(GardenClocheLogic.partOffset(15) == 0);
        check(GardenClocheLogic.grow(0, false, false, 2560) == 8);
        check(GardenClocheLogic.grow(0, false, true, 2560) == 10);
        check(GardenClocheLogic.grow(0, true, true, 2560) == 20);
        check(GardenClocheLogic.grow(0, false, 1.5f, 2560) == 12);
        check(GardenClocheLogic.grow(0,false,1f,25,2560)==2);
        check(GardenClocheLogic.grow(0,false,1f,200,2560)==16);
        check(GardenClocheLogic.grow(1280,true,1f,25,2560)==1281);
        check(GardenClocheLogic.grow(0,false,4f,400,2560)==128);
        check(GardenClocheLogic.growthPercent(Integer.MIN_VALUE)==25 && GardenClocheLogic.growthPercent(Integer.MAX_VALUE)==400);
        check(GardenClocheLogic.combinedGrowthPercent(100,200)==200 && GardenClocheLogic.combinedGrowthPercent(400,400)==400 && GardenClocheLogic.combinedGrowthPercent(25,25)==25);
        check(GardenClocheLogic.doseMultiplier(1f,0f,50,400)==.5f);
        check(GardenClocheLogic.doseMultiplier(1f,1.25f,100,200)==2.5f);
        check(GardenClocheLogic.doseMultiplier(4f,4f,400,400)==4f);
        check(GardenClocheLogic.doseMultiplier(1f,0f,25,100)==.25f);
        check(GardenClocheLogic.doseMultiplier(Float.NaN,1f,100,100)==0f);
        check(GardenClocheLogic.grow(0,false,.5f,100,2560)==4);
        check(GardenClocheLogic.grow(1280, true, 1.5f, 2560) == 1286);
        check(GardenClocheLogic.grow(0, false, Float.NaN, 2560) == 8);
        check(GardenClocheLogic.grow(Integer.MAX_VALUE, false, 4f, Integer.MAX_VALUE) == Integer.MAX_VALUE);
        check(GardenClocheLogic.grow(1280, true, true, 2560) == 1285);
        check(GardenClocheLogic.grow(2559, false, true, 2560) == 2560);
        int normal = 0, boosted = 0;
        for (int i=0; i<320; i++) normal = GardenClocheLogic.grow(normal, false, false, 2560);
        for (int i=0; i<256; i++) boosted = GardenClocheLogic.grow(boosted, false, true, 2560);
        check(normal == 2560 && boosted == 2560);
        int stem = 0;
        for (int i=0; i<400; i++) stem = GardenClocheLogic.grow(stem, true, false, 2560);
        check(stem == 2560);
        check(GardenClocheLogic.advance(0, false, 200) == 1);
        check(GardenClocheLogic.advance(0, true, 200) == 2);
        check(GardenClocheLogic.advance(199, true, 200) == 200);
        check(GardenClocheLogic.advance(-1, false, 200) == 1);
        check(GardenClocheLogic.advance(10, false, 0) == 0);
        check(GardenClocheLogic.advance(Integer.MAX_VALUE, true, Integer.MAX_VALUE) == Integer.MAX_VALUE);
        check(GardenClocheLogic.energyCost(8) == 8 && GardenClocheLogic.fluidCost(250) == 250);
        check(GardenClocheLogic.energyCost(Integer.MIN_VALUE) == 1 && GardenClocheLogic.energyCost(Integer.MAX_VALUE) == 256);
        check(GardenClocheLogic.fluidCost(Integer.MIN_VALUE) == 1 && GardenClocheLogic.fluidCost(Integer.MAX_VALUE) == 4000);
        check(GardenClocheLogic.doseDuration(6000)==6000 && GardenClocheLogic.doseDuration(Integer.MIN_VALUE)==1 && GardenClocheLogic.doseDuration(Integer.MAX_VALUE)==32767);
        check(GardenClocheLogic.canFit(63, 1, 64));
        check(!GardenClocheLogic.canFit(63, 2, 64));
        check(!GardenClocheLogic.canFit(64, 1, 64));
        check(!GardenClocheLogic.canFit(-1, 1, 64));
    }
}
