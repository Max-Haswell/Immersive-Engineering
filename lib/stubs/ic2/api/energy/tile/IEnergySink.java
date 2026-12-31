package ic2.api.energy.tile;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Compile-time stub of IC2 1.7.10's IEnergySink interface.
 * At runtime the real IC2 provides this class.
 */
public interface IEnergySink extends IEnergyTile
{
    boolean acceptsEnergyFrom(TileEntity emitter, ForgeDirection side);

    double getDemandedEnergy();

    double injectEnergy(ForgeDirection direction, double amount, double voltage);

    int getSinkTier();
}
