package blusunrize.immersiveengineering.common.util.compat;

/** No hard dependency on Magical Crops classes. */
public class MagicalCropsHelper extends IECompatModule
{
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheMagicalCrops.register(); }
}
