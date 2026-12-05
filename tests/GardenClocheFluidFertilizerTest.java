import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public class GardenClocheFluidFertilizerTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Fluid nutrient = new Fluid("nutrient"), unrelated = new Fluid("other");
        check(GardenClocheFluidFertilizer.findMultiplier(FluidRegistry.WATER)==1f);
        check(GardenClocheFluidFertilizer.findMultiplier(null)==0f);
        check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==0f);
        GardenClocheFluidFertilizer.register(nutrient, 1.5f);
        GardenClocheFluidFertilizer.register(nutrient, 2f);
        check(GardenClocheFluidFertilizer.findMultiplier(nutrient)==1.5f);
        check(GardenClocheFluidFertilizer.findMultiplier(unrelated)==0f);
        for(float bad : new float[]{Float.NaN, Float.POSITIVE_INFINITY, .9f, 4.1f}) {
            try { GardenClocheFluidFertilizer.register(unrelated,bad); throw new AssertionError(); }
            catch(IllegalArgumentException expected) { }
        }
        try { GardenClocheFluidFertilizer.register(FluidRegistry.WATER,2f); throw new AssertionError(); }
        catch(IllegalArgumentException expected) { }
        try { GardenClocheFluidFertilizer.register(null,1f); throw new AssertionError(); }
        catch(IllegalArgumentException expected) { }
    }
}
