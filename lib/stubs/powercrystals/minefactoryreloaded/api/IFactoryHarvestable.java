package powercrystals.minefactoryreloaded.api;

import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Compile-time stub of MFR's IFactoryHarvestable interface.
 * At runtime the real MFR provides this class.
 */
public interface IFactoryHarvestable
{
    Block getPlant();

    boolean canBeHarvested(World world, Map<String, Boolean> harvestInfo, int x, int y, int z);

    List<ItemStack> getDrops(World world, Random rand, Map<String, Boolean> harvestInfo, int x, int y, int z);

    HarvestType getHarvestType();

    boolean breakBlock();

    void postHarvest(World world, int x, int y, int z);

    void preHarvest(World world, int x, int y, int z);
}
