/* Based on Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import blusunrize.immersiveengineering.api.tool.ITeslaEntity;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.common.util.Utils;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class EntityFluorescentTube extends Entity implements ITeslaEntity
{
	private static final int COLOR = 20, ANGLE = 21, ACTIVE = 22;
	private final FluorescentTubeCharge charge = new FluorescentTubeCharge();
	public EntityFluorescentTube(World world) { super(world); setSize(.75f, 1.75f); }
	@Override protected void entityInit() { dataWatcher.addObject(COLOR, Integer.valueOf(0xffffff)); dataWatcher.addObject(ANGLE, Float.valueOf(0)); dataWatcher.addObject(ACTIVE, Byte.valueOf((byte)0)); }
	public int getColor() { return dataWatcher.getWatchableObjectInt(COLOR); }
	public void setColor(int color) { dataWatcher.updateObject(COLOR, Integer.valueOf(color & 0xffffff)); }
	public boolean isTubeActive() { return dataWatcher.getWatchableObjectByte(ACTIVE) != 0; }
	public float getTubeAngle() { return dataWatcher.getWatchableObjectFloat(ANGLE); }
	@Override public boolean canBeCollidedWith() { return !isDead; }
	@Override public void onUpdate()
	{
		super.onUpdate();
		if (!worldObj.isRemote && charge.isActive())
		{
			charge.tick();
			if (!charge.isActive()) dataWatcher.updateObject(ACTIVE, Byte.valueOf((byte)0));
		}
		motionY -= .04;
		moveEntity(motionX, motionY, motionZ);
		motionX *= .98; motionY *= .98; motionZ *= .98;
		if (onGround) { motionX *= .7; motionZ *= .7; motionY *= -.5; }
	}
	@Override protected void readEntityFromNBT(NBTTagCompound nbt)
	{
		charge.clear(); dataWatcher.updateObject(ACTIVE, Byte.valueOf((byte)0));
		setColor(nbt.hasKey("color") ? nbt.getInteger("color") : 0xffffff);
		float angle = nbt.getFloat("tubeAngle");
		dataWatcher.updateObject(ANGLE, Float.valueOf(Float.isNaN(angle) || Float.isInfinite(angle) ? 0 : angle % 360));
	}
	@Override protected void writeEntityToNBT(NBTTagCompound nbt) { nbt.setInteger("color", getColor()); nbt.setFloat("tubeAngle", getTubeAngle()); }
	/** Tesla field sources must validate their own owner and permissions before calling. */
	@Override public void onHit(TileEntity source, boolean lowPower)
	{
		if (worldObj==null || worldObj.isRemote || isDead || !(source instanceof TileEntityTeslaCoil)
				|| source.getWorldObj()!=worldObj || !worldObj.blockExists(source.xCoord,source.yCoord,source.zCoord)
				|| worldObj.getTileEntity(source.xCoord,source.yCoord,source.zCoord)!=source) return;
		TileEntityTeslaCoil coil=(TileEntityTeslaCoil)source;
		if (coil.canActivate(this,lowPower) && charge.pulse(coil.energyStorage,posX-(source.xCoord+.5),posY-(source.yCoord+.5),posZ-(source.zCoord+.5),lowPower))
		{
			coil.markEnergyChanged(); dataWatcher.updateObject(ACTIVE, Byte.valueOf((byte)1));
		}
	}
	@Override public boolean interactFirst(EntityPlayer player)
	{
		if (!Utils.isHammer(player.getHeldItem())) return false;
		if (!worldObj.isRemote)
		{
			int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
			if (Protection.cantInteract(player, player.getHeldItem(), x, y, z, 1) || Protection.cantDamage(player, this)) return false;
			dataWatcher.updateObject(ANGLE, Float.valueOf((getTubeAngle() + (player.isSneaking() ? 10f : 1f)) % 360f));
		}
		return true;
	}
	@Override public boolean attackEntityFrom(DamageSource source, float damage)
	{
		if (isDead || damage <= 0 || !(source.getEntity() instanceof EntityPlayer)) return false;
		EntityPlayer player = (EntityPlayer)source.getEntity();
		if (worldObj.isRemote) return true;
		if (Protection.cantDamage(player, this)) return false;
		if (!player.capabilities.isCreativeMode)
		{
			ItemStack stack = new ItemStack(ItemFluorescentTube.instance);
			ItemFluorescentTube.setColor(stack, getColor());
			worldObj.spawnEntityInWorld(new EntityItem(worldObj, posX, posY, posZ, stack));
		}
		setDead();
		return true;
	}
}
