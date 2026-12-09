package blusunrize.immersiveengineering.api.tool;
import net.minecraft.entity.EntityLivingBase; import net.minecraft.entity.player.EntityPlayer; import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition; import net.minecraft.world.World; import net.minecraftforge.fluids.Fluid;
public class ChemthrowerHandler {
 public static ChemthrowerEffect effect; public static ChemthrowerEffect getEffect(Fluid f){return effect;}
 public static boolean isFlammable(Fluid f){return false;} public static boolean isGas(Fluid f){return false;}
 public static abstract class ChemthrowerEffect {public abstract void applyToEntity(EntityLivingBase target,EntityPlayer shooter,ItemStack item,Fluid fluid);public abstract void applyToBlock(World w,MovingObjectPosition hit,EntityPlayer shooter,ItemStack item,Fluid fluid); public void applyToEntityStack(EntityLivingBase t,EntityPlayer s,ItemStack i,net.minecraftforge.fluids.FluidStack f){applyToEntity(t,s,i,f.getFluid());} public void applyToBlockStack(World w,MovingObjectPosition h,EntityPlayer s,ItemStack i,net.minecraftforge.fluids.FluidStack f){applyToBlock(w,h,s,i,f.getFluid());}}
 public static class ChemthrowerEffect_Extinguish extends ChemthrowerEffect {
  public int blocks,entities; public EntityPlayer shooter;
  public void applyToEntity(EntityLivingBase target,EntityPlayer shooter,ItemStack item,Fluid fluid){entities++;this.shooter=shooter;}
  public void applyToBlock(World w,MovingObjectPosition hit,EntityPlayer shooter,ItemStack item,Fluid fluid){blocks++;this.shooter=shooter;}
 }
}
