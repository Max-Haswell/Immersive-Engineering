package blusunrize.immersiveengineering.common.util.compat;

/** Optional Growthcraft Bamboo module. */
public final class GrowthcraftBambooHelper extends IECompatModule {
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheGrowthcraft.bamboo(); }
}
