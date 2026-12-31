package ic2.api.energy.event;

import cpw.mods.fml.common.eventhandler.Event;
import ic2.api.energy.tile.IEnergyTile;

/**
 * Compile-time stub of IC2's EnergyTileLoadEvent.
 * At runtime the real IC2 provides this class.
 */
public class EnergyTileLoadEvent extends Event
{
    public final IEnergyTile tile;

    public EnergyTileLoadEvent(IEnergyTile tile)
    {
        this.tile = tile;
    }
}
