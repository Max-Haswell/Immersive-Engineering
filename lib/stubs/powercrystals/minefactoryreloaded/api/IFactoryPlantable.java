package powercrystals.minefactoryreloaded.api;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Compile-time stub of MFR's IFactoryPlantable interface.
 * At runtime the real MFR provides this class.
 */
public interface IFactoryPlantable
{
    boolean canBePlanted(ItemStack stack, boolean dropSeed);

    boolean canBePlantedHere(World world, int x, int y, int z, ItemStack stack);

    ReplacementBlock getPlantedBlock(World world, int x, int y, int z, ItemStack stack);

    Item getSeed();

    void prePlant(World world, int x, int y, int z, ItemStack stack);

    void postPlant(World world, int x, int y, int z, ItemStack stack);
}
