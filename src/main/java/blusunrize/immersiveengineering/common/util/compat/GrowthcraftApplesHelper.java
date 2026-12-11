package blusunrize.immersiveengineering.common.util.compat;

/** Optional Growthcraft Apples module. */
public final class GrowthcraftApplesHelper extends IECompatModule {
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheGrowthcraft.apples(); }
}
