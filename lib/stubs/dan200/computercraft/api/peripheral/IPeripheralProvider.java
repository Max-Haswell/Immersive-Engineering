package dan200.computercraft.api.peripheral;

import net.minecraft.world.World;

/**
 * Compile-time stub of ComputerCraft's IPeripheralProvider.
 */
public interface IPeripheralProvider
{
    IPeripheral getPeripheral(World world, int x, int y, int z, int side);
}
