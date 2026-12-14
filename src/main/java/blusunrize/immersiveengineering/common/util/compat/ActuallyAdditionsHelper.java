package blusunrize.immersiveengineering.common.util.compat;

/** Optional 1.7.10 integration; loaded only if Actually Additions is enabled. */
public class ActuallyAdditionsHelper extends IECompatModule
{
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheActuallyAdditions.register(); OptionalSqueezerRecipes.registerCanola(); }
}
