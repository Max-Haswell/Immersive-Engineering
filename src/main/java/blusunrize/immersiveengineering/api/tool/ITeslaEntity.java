/* Interface adapted from Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.api.tool;

import net.minecraft.tileentity.TileEntity;

/** Receives a Tesla field pulse. Callers are responsible for authorizing the field. */
public interface ITeslaEntity
{
	void onHit(TileEntity teslaCoil, boolean lowPower);
}
