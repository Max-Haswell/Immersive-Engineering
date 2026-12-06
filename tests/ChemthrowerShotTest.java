import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidRegistry;
public class ChemthrowerShotTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  World world=new World();EntityChemthrowerShot shot=new EntityChemthrowerShot(world,new EntityLivingBase(),0,0,0,FluidRegistry.water);
  NBTTagCompound saved=new NBTTagCompound();shot.writeEntityToNBT(saved);check("water".equals(saved.getString("ieFluid")));
  EntityChemthrowerShot restored=new EntityChemthrowerShot(world);restored.readEntityFromNBT(saved);check(restored.getFluid()==FluidRegistry.water && restored.getFluidSynced()==FluidRegistry.water);
  ChemthrowerHandler.ChemthrowerEffect_Extinguish effect=new ChemthrowerHandler.ChemthrowerEffect_Extinguish();ChemthrowerHandler.effect=effect;
  MovingObjectPosition hit=new MovingObjectPosition();hit.typeOfHit=MovingObjectPosition.MovingObjectType.ENTITY;hit.entityHit=new EntityLivingBase();
  shot.onImpact(hit);check(effect.entities==1 && effect.shooter==null);
  Protection.Owner.denyDamage=true;shot.onImpact(hit);check(effect.entities==1);Protection.Owner.denyDamage=false;
  hit.entityHit=new Entity();shot.onImpact(hit);check(effect.entities==1);
  hit.typeOfHit=MovingObjectPosition.MovingObjectType.BLOCK;hit.entityHit=null;hit.blockX=10;hit.blockY=50;hit.blockZ=10;hit.sideHit=5;
  Protection.Owner.blockedX=11;Protection.Owner.blockedY=50;Protection.Owner.blockedZ=10;
  shot.onImpact(hit);check(effect.blocks==0);Protection.Owner.blockedX=999;
  shot.onImpact(hit);check(effect.blocks==1);world.isRemote=true;shot.onImpact(hit);check(effect.blocks==1);
 }
}
