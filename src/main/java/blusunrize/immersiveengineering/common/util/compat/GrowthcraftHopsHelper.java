package blusunrize.immersiveengineering.common.util.compat;

/** Optional Growthcraft Hops module. */
public final class GrowthcraftHopsHelper extends IECompatModule {
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheGrowthcraft.hops(); }
}
