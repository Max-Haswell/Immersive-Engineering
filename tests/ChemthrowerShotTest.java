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
  final World world=new World();EntityChemthrowerShot shot=new EntityChemthrowerShot(world,new EntityLivingBase(),0,0,0,FluidRegistry.water);
  NBTTagCompound saved=new NBTTagCompound();shot.writeEntityToNBT(saved);check("water".equals(saved.getString("ieFluid")));
  EntityChemthrowerShot restored=new EntityChemthrowerShot(world);restored.readEntityFromNBT(saved);check(restored.getFluid()==FluidRegistry.water && restored.getFluidSynced()==FluidRegistry.water);
  net.minecraftforge.fluids.FluidStack tagged=new net.minecraftforge.fluids.FluidStack(FluidRegistry.water,250);tagged.tag=new NBTTagCompound();tagged.tag.setInteger("test",42);tagged.tag.setInteger("IEPotionMeta",42);
  EntityChemthrowerShot taggedShot=new EntityChemthrowerShot(world,new EntityLivingBase(),0,0,0,tagged);tagged.tag.setInteger("test",99);
  check(taggedShot.getFluidStack().tag.getInteger("test")==42);taggedShot.getFluidStack().tag.setInteger("test",88);check(taggedShot.getFluidStack().tag.getInteger("test")==42);
  NBTTagCompound taggedSave=new NBTTagCompound();taggedShot.writeEntityToNBT(taggedSave);EntityChemthrowerShot taggedRestored=new EntityChemthrowerShot(world);taggedRestored.readEntityFromNBT(taggedSave);
  check(taggedRestored.getFluidStack().amount==250 && taggedRestored.getFluidStack().tag.getInteger("test")==42);
  final int[] seen={0};ChemthrowerHandler.effect=new ChemthrowerHandler.ChemthrowerEffect_Extinguish(){public void applyToEntityStack(EntityLivingBase t,net.minecraft.entity.player.EntityPlayer p,net.minecraft.item.ItemStack item,net.minecraftforge.fluids.FluidStack f){seen[0]=f.tag.getInteger("test");f.tag.setInteger("test",7);}};
  MovingObjectPosition tagHit=new MovingObjectPosition();tagHit.typeOfHit=MovingObjectPosition.MovingObjectType.ENTITY;tagHit.entityHit=new EntityLivingBase();tagHit.entityHit.worldObj=world;taggedRestored.onImpact(tagHit);check(seen[0]==42 && taggedRestored.getFluidStack().tag.getInteger("test")==42);
  ChemthrowerHandler.effect=new blusunrize.immersiveengineering.common.blocks.metal.MixerPotionSpray(FluidRegistry.water);
  EntityLivingBase potionTarget=(EntityLivingBase)tagHit.entityHit;taggedRestored.onImpact(tagHit);
  check(potionTarget.effect!=null && potionTarget.effect.getDuration()==6 && potionTarget.effect.getAmplifier()==1);
  potionTarget.effect=null;Protection.Owner.denyDamage=true;taggedRestored.onImpact(tagHit);check(potionTarget.effect==null);Protection.Owner.denyDamage=false;
  net.minecraftforge.fluids.FluidStack wrong=new net.minecraftforge.fluids.FluidStack(new net.minecraftforge.fluids.Fluid("other"),250);wrong.tag=new NBTTagCompound();wrong.tag.setInteger("IEPotionMeta",42);
  ((blusunrize.immersiveengineering.common.blocks.metal.MixerPotionSpray)ChemthrowerHandler.effect).applyToEntityStack(potionTarget,null,null,wrong);check(potionTarget.effect==null);
  net.minecraftforge.fluids.FluidStack invalid=new net.minecraftforge.fluids.FluidStack(FluidRegistry.water,250);invalid.tag=new NBTTagCompound();invalid.tag.setInteger("IEPotionMeta",32768);
  ((blusunrize.immersiveengineering.common.blocks.metal.MixerPotionSpray)ChemthrowerHandler.effect).applyToEntityStack(potionTarget,null,null,invalid);check(potionTarget.effect==null);
  EntityChemthrowerShot legacy=new EntityChemthrowerShot(world,new EntityLivingBase(),0,0,0,FluidRegistry.water);legacy.onImpact(tagHit);check(potionTarget.effect==null);
  ChemthrowerHandler.ChemthrowerEffect_Extinguish effect=new ChemthrowerHandler.ChemthrowerEffect_Extinguish();ChemthrowerHandler.effect=effect;
  MovingObjectPosition hit=new MovingObjectPosition();hit.typeOfHit=MovingObjectPosition.MovingObjectType.ENTITY;hit.entityHit=new EntityLivingBase();hit.entityHit.worldObj=world;
  shot.onImpact(hit);check(effect.entities==1 && effect.shooter==null);
  Protection.Owner.denyDamage=true;shot.onImpact(hit);check(effect.entities==1);Protection.Owner.denyDamage=false;
  hit.entityHit=new Entity();hit.entityHit.worldObj=world;shot.onImpact(hit);check(effect.entities==1);
  final MovingObjectPosition entityHit=new MovingObjectPosition();entityHit.typeOfHit=MovingObjectPosition.MovingObjectType.ENTITY;
  final EntityLivingBase moving=new EntityLivingBase();moving.worldObj=world;entityHit.entityHit=moving;
  final EntityChemthrowerShot guarded=shot;
  Protection.Owner.callback=new Runnable(){public void run(){moving.posX=5;}};
  guarded.onImpact(entityHit);check(effect.entities==1);Protection.Owner.callback=null;moving.posX=0;
  Protection.Owner.callback=new Runnable(){public void run(){entityHit.entityHit=new EntityLivingBase();}};
  guarded.onImpact(entityHit);check(effect.entities==1);Protection.Owner.callback=null;entityHit.entityHit=moving;
  Protection.Owner.callback=new Runnable(){public void run(){world.loaded=false;}};
  guarded.onImpact(entityHit);check(effect.entities==1);Protection.Owner.callback=null;world.loaded=true;
  Protection.Owner.callback=new Runnable(){public void run(){guarded.worldObj=new World();}};
  guarded.onImpact(entityHit);check(effect.entities==1);Protection.Owner.callback=null;guarded.worldObj=world;
  Protection.Owner.callback=new Runnable(){public void run(){guarded.isDead=true;}};
  guarded.onImpact(entityHit);check(effect.entities==1);Protection.Owner.callback=null;guarded.isDead=false;
  final boolean[] loadBlocked={false};
  Protection.Owner.callback=new Runnable(){public void run(){guarded.onImpact(entityHit);try{guarded.readEntityFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){loadBlocked[0]=true;}}};
  guarded.onImpact(entityHit);check(effect.entities==2 && loadBlocked[0] && guarded.getFluid()==FluidRegistry.water);Protection.Owner.callback=null;
  hit.typeOfHit=MovingObjectPosition.MovingObjectType.BLOCK;hit.entityHit=null;hit.blockX=10;hit.blockY=50;hit.blockZ=10;hit.sideHit=5;
  Protection.Owner.blockedX=11;Protection.Owner.blockedY=50;Protection.Owner.blockedZ=10;
  shot.onImpact(hit);check(effect.blocks==0);Protection.Owner.blockedX=999;
  shot.onImpact(hit);check(effect.blocks==1);world.isRemote=true;shot.onImpact(hit);check(effect.blocks==1);
 }
}
