package blusunrize.immersiveengineering.common.util.compat;

/** Optional Growthcraft Rice module. */
public final class GrowthcraftRiceHelper extends IECompatModule {
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheGrowthcraft.rice(); }
}
