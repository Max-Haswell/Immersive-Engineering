package ic2.api.energy.event;

import cpw.mods.fml.common.eventhandler.Event;
import ic2.api.energy.tile.IEnergyTile;

/**
 * Compile-time stub of IC2's EnergyTileUnloadEvent.
 * At runtime the real IC2 provides this class.
 */
public class EnergyTileUnloadEvent extends Event
{
    public final IEnergyTile tile;

    public EnergyTileUnloadEvent(IEnergyTile tile)
    {
        this.tile = tile;
    }
}
