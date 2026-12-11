package blusunrize.immersiveengineering.common.util.compat;

/** Optional Growthcraft Grapes module. */
public final class GrowthcraftGrapesHelper extends IECompatModule {
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheGrowthcraft.grapes(); }
}
