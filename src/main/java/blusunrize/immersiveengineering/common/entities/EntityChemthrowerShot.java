package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect;
import com.gamerforea.immersiveengineering.Protection;
import com.gamerforea.immersiveengineering.ModUtils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class EntityChemthrowerShot extends EntityIEProjectile
{
	private Fluid fluid;
	private FluidStack fluidStack;
	private boolean impacting;
	static final int dataMarker_fluid = 13;

	// TODO gamerforEA code start
	public final Protection.Owner fake = new Protection.Owner(ModUtils.profile, this);

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt)
	{
		super.writeEntityToNBT(nbt);
		this.fake.writeToNBT(nbt);
		if (this.fluid != null) nbt.setString("ieFluid", this.fluid.getName());
		if (this.fluidStack != null) nbt.setTag("ieFluidStack", this.fluidStack.writeToNBT(new NBTTagCompound()));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt)
	{
		if (impacting) throw new IllegalStateException("Chemthrower impact in progress");
		super.readEntityFromNBT(nbt);
		this.fake.readFromNBT(nbt);
		this.fluid = FluidRegistry.getFluid(nbt.getString("ieFluid"));
		this.fluidStack = nbt.hasKey("ieFluidStack",10) ? FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("ieFluidStack")) : null;
		if(this.fluidStack!=null && (this.fluidStack.getFluid()!=this.fluid || this.fluidStack.amount<=0)) this.fluidStack=null;
		this.setFluidSynced();
	}
	// TODO gamerforEA code end

	public EntityChemthrowerShot(World world)
	{
		super(world);
	}

	public EntityChemthrowerShot(World world, double x, double y, double z, double ax, double ay, double az, Fluid fluid)
	{
		super(world, x, y, z, ax, ay, az);
		this.fluid = fluid;
		this.setFluidSynced();
	}

	public EntityChemthrowerShot(World world, EntityLivingBase living, double ax, double ay, double az, Fluid fluid)
	{
		super(world, living, ax, ay, az);
		this.fluid = fluid;
		this.setFluidSynced();

		// TODO gamerforEA code start
		if (living instanceof EntityPlayer)
			this.fake.setRealPlayer((EntityPlayer) living);
		// TODO gamerforEA code end
	}

	/** Preserve stack NBT without exposing the held tank to effect callbacks. */
	public EntityChemthrowerShot(World world, EntityLivingBase living, double ax, double ay, double az, FluidStack stack)
	{
		this(world,living,ax,ay,az,stack==null ? (Fluid)null : stack.getFluid());
		if(stack!=null && stack.getFluid()!=null && stack.amount>0) this.fluidStack=stack.copy();
	}
	public FluidStack getFluidStack()
	{
		return fluidStack!=null ? fluidStack.copy() : fluid!=null ? new FluidStack(fluid,1000) : null;
	}

	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataWatcher.addObject(dataMarker_fluid, 0);
	}

	public void setFluidSynced()
	{
		if (this.getFluid() != null)
			this.dataWatcher.updateObject(dataMarker_fluid, FluidRegistry.getFluidID(this.getFluid()));
	}

	public Fluid getFluidSynced()
	{
		return FluidRegistry.getFluid(this.dataWatcher.getWatchableObjectInt(dataMarker_fluid));
	}

	public Fluid getFluid()
	{
		return this.fluid;
	}

	@Override
	public double getGravity()
	{
		if (this.getFluid() != null)
		{
			boolean isGas = this.getFluid().isGaseous() || ChemthrowerHandler.isGas(this.getFluid());
			return (isGas ? .025f : .05F) * (this.getFluid().getDensity() < 0 ? -1 : 1);
		}
		return super.getGravity();
	}

	@Override
	public boolean canIgnite()
	{
		return ChemthrowerHandler.isFlammable(this.getFluid());
	}

	@Override
	public void onEntityUpdate()
	{
		if (this.getFluid() == null && this.worldObj.isRemote)
			this.fluid = this.getFluidSynced();
		Block b = this.worldObj.getBlock((int) this.posX, (int) this.posY, (int) this.posZ);
		if (b != null && this.canIgnite() && (b.getMaterial() == Material.fire || b.getMaterial() == Material.lava))
			this.setFire(6);
		super.onEntityUpdate();
	}

	@Override
	public void onImpact(MovingObjectPosition mop)
	{
		if (impacting || this.isDead || this.worldObj==null || this.worldObj.isRemote || this.getFluid()==null || mop==null) return;
		final World impactWorld=this.worldObj;
		impacting=true;
		try
		{
			ChemthrowerEffect effect = ChemthrowerHandler.getEffect(this.getFluid());
			boolean fire = this.getFluid().getTemperature() > 1000;
			if (effect != null)
			{
				ItemStack thrower = null;
				EntityPlayer shooter = this.getShooter() instanceof EntityPlayer ? (EntityPlayer) this.getShooter() : null;
				if (shooter != null)
					thrower = shooter.getCurrentEquippedItem();

				if (mop.typeOfHit == MovingObjectType.ENTITY)
				{
					// TODO gamerforEA code start
					if (!(mop.entityHit instanceof EntityLivingBase) || (!ChemthrowerImpactGuard.canAffectEntity(impactWorld,mop,this.fake) || (this.worldObj!=impactWorld || this.isDead)))
						return;
					// TODO gamerforEA code end

					effect.applyToEntityStack((EntityLivingBase) mop.entityHit, shooter, thrower, this.getFluidStack());
				}
				else if (mop.typeOfHit == MovingObjectType.BLOCK)
				{
					// TODO gamerforEA code start
					if (!ChemthrowerImpactGuard.canImpactBlock(impactWorld,mop,this.fake,
							effect instanceof ChemthrowerHandler.ChemthrowerEffect_Extinguish) || this.worldObj!=impactWorld || this.isDead)
						return;
					// TODO gamerforEA code end

					effect.applyToBlockStack(this.worldObj, mop, shooter, thrower, this.getFluidStack());
				}
			}
			else if (mop.entityHit != null && this.getFluid().getTemperature() > 500)
			{
				// TODO gamerforEA code start
				if ((!ChemthrowerImpactGuard.canAffectEntity(impactWorld,mop,this.fake) || (this.worldObj!=impactWorld || this.isDead)))
					return;
				// TODO gamerforEA code end

				int tempDiff = this.getFluid().getTemperature() - 300;
				int damage = Math.abs(tempDiff) / 500;
				Entity target=mop.entityHit;
				if (target.attackEntityFrom(DamageSource.lava, damage))
					target.hurtResistantTime = (int) (target.hurtResistantTime * .75);
			}
			if (mop.entityHit != null)
			{
				int f = this.isBurning() ? this.fire : fire ? 3 : 0;
				if (f > 0)
				{
					// TODO gamerforEA code start
					if ((!ChemthrowerImpactGuard.canAffectEntity(impactWorld,mop,this.fake) || (this.worldObj!=impactWorld || this.isDead)))
						return;
					// TODO gamerforEA code end

					Entity target=mop.entityHit;
					target.setFire(f);
					if (mop.entityHit!=target || this.worldObj!=impactWorld || this.isDead || !ChemthrowerImpactGuard.canAffectEntity(impactWorld,mop,this.fake) || this.worldObj!=impactWorld || this.isDead) return;
					if (target.attackEntityFrom(DamageSource.inFire, 2))
						target.hurtResistantTime = (int) (target.hurtResistantTime * .75);
				}
			}
		}
		finally { impacting=false; }
	}

	//	@Override
	//	protected void writeEntityToNBT(NBTTagCompound nbt)
	//	{
	//		super.writeEntityToNBT(nbt);
	//		if(this.fluid!=null)
	//			nbt.setString("fluid", this.fluid.getName());
	//	}
	//
	//	@Override
	//	protected void readEntityFromNBT(NBTTagCompound nbt)
	//	{
	//		super.readEntityFromNBT(nbt);
	//		this.fluid = FluidRegistry.getFluid(nbt.getString("fluid"));
	//	}
}