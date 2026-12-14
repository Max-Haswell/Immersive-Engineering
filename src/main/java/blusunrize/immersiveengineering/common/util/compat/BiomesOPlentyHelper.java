package blusunrize.immersiveengineering.common.util.compat;

/** Optional Biomes O' Plenty integration. */
public class BiomesOPlentyHelper extends IECompatModule
{
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { GardenClocheBiomesOPlenty.register(); GardenClocheBiomesOPlenty.registerMushrooms(); GardenClocheBiomesOPlenty.registerExtras(); }
}
