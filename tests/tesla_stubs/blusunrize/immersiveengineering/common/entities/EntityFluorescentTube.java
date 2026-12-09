package blusunrize.immersiveengineering.common.entities;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
public class EntityFluorescentTube extends net.minecraft.entity.Entity {
 public int pulses; public boolean recursive; public Runnable hitHook; public void onHit(TileEntityTeslaCoil coil,boolean low){
  if(coil.canActivate(this,low) && coil.energyStorage.extractEnergy(1,false)==1){pulses++;coil.markDirty();if(hitHook!=null)hitHook.run();if(recursive)coil.updateEntity();}
 }
}
