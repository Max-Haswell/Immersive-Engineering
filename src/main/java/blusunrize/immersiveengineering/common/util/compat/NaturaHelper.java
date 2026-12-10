package blusunrize.immersiveengineering.common.util.compat;

/** Optional Natura integration, enabled by the standard compatibility setting. */
public class NaturaHelper extends IECompatModule
{
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheNatura.register(); }
}
