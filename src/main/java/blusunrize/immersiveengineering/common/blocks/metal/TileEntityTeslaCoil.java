package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.DamageSource;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

/** Creative-only prototype with guarded tube pulses and opt-in hostile strikes. */
public class TileEntityTeslaCoil extends TileEntityIEBase implements IEnergyHandler, TwoBlockMachinePart
{
    private final TwoBlockMachineLinkStorage linkStorage=new TwoBlockMachineLinkStorage();
    /** Includes invalid and future tags: they must never be mistaken for legacy data. */
    public boolean hasTwoBlockMachineData(){return linkStorage.hasData();}
    @Override public AxisAlignedBB getRenderBoundingBox()
    {
        double minX=(double)xCoord-1,minY=(double)yCoord-1,minZ=(double)zCoord-1;
        double maxX=(double)xCoord+2,maxY=(double)yCoord+2,maxZ=(double)zCoord+2;
        if(clientArcTicks>0)
        {
            double x=xCoord+.5+getClientArcX(),y=yCoord+.5+getClientArcY(),z=zCoord+.5+getClientArcZ();
            minX=Math.min(minX,x-.25);minY=Math.min(minY,y-.25);minZ=Math.min(minZ,z-.25);
            maxX=Math.max(maxX,x+.25);maxY=Math.max(maxY,y+.25);maxZ=Math.max(maxZ,z+.25);
        }
        return AxisAlignedBB.getBoundingBox(minX,minY,minZ,maxX,maxY,maxZ);
    }
    /** Optional future link; absence retains legacy single-block behaviour. */
    @Override public TwoBlockMachineLink getTwoBlockMachineLink()
    {return linkStorage.get(xCoord,yCoord,zCoord,worldObj==null?256:worldObj.getActualHeight(),false,0);}
    private void refreshBeforeRemoval()
    {if(worldObj!=null && worldObj.isRemote)refreshPartner(getTwoBlockMachineLink());}
    @Override public void invalidate(){refreshBeforeRemoval();super.invalidate();}
    @Override public void onChunkUnload(){refreshBeforeRemoval();super.onChunkUnload();}

	public final EnergyStorage energyStorage=new EnergyStorage(48000,256,48000);
	private final Protection.TileOwner owner=new Protection.TileOwner(this);
	private boolean lowPower,redstoneInverted,emitting,charging,energyExport,hostileMode;
	private static int fieldCost(boolean low) { int cost=Math.max(0,Math.min(48000,Config.getInt("tesla_prototype_field_rf"))); return low?cost/2:cost; }
	private static int hostileCost(boolean low) { int cost=Math.max(1,Math.min(48000,Config.getInt("tesla_prototype_shock_rf"))); return low?Math.max(1,cost/2):cost; }
	private static float hostileDamage()
	{
		double damage=Config.getDouble("tesla_prototype_damage");
		if(Double.isNaN(damage) || Double.isInfinite(damage)) damage=6;
		return (float)Math.max(0,Math.min(2048,damage));
	}
	private int arcSequence, arcLifetime, arcX, arcY, arcZ;
	private int hostileScanCursor,tubeScanCursor;
	private int clientArcSequence, clientArcTicks, clientArcX, clientArcY, clientArcZ;
	public int getClientArcTicks() { return clientArcTicks; }
	public int getClientArcSequence() { return clientArcSequence; }
	public double getClientArcX() { return clientArcX/256.0; }
	public double getClientArcY() { return clientArcY/256.0; }
	public double getClientArcZ() { return clientArcZ/256.0; }
	private void recordArc(EntityLivingBase target)
	{
		arcX=(int)Math.round((target.posX-(xCoord+.5))*256);
		arcY=(int)Math.round((target.posY-(yCoord+.5))*256);
		arcZ=(int)Math.round((target.posZ-(zCoord+.5))*256);
		if (++arcSequence==0) arcSequence=1;
		arcLifetime=6;
		worldObj.markBlockForUpdate(xCoord,yCoord,zCoord);
	}
    /** Use the oriented ring for a valid two-block coil; legacy coils sound from their centre. */
    private double[] dischargeSoundPosition()
    {
        TwoBlockMachineLink link=getTwoBlockMachineLink();
        if(link!=null && worldObj!=null && TwoBlockMachineResolver.partner(worldObj,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this) instanceof TileEntityTwoBlockMachineDummy)
        {
            TwoBlockMachineLayout layout=TwoBlockMachineLayout.tesla(xCoord,yCoord,zCoord,link.facing(),worldObj.getActualHeight());
            if(layout!=null)return layout.teslaArcOrigin();
        }
        return new double[]{.5,.5,.5};
    }
	private static final class TeslaDamage extends DamageSource { TeslaDamage() { super("flux"); setDamageBypassesArmor(); } }
	public void setOwner(EntityPlayer player) { if(emitting || charging || player==null || owner.hasOwner()) return; owner.setRealPlayer(player); markDirty(); }
	public boolean hasOwner() { return owner.hasOwner(); }
	public void markEnergyChanged() { markDirty(); if(worldObj!=null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord,yCoord,zCoord); }
	public boolean isLowPower() { return lowPower; }
	public boolean isRedstoneInverted() { return redstoneInverted; }
	public boolean isEnergyExport() { return energyExport; }
	public boolean isHostileMode() { return hostileMode; }
	/** Opt-in on every load: prevent newly installed or unattended machines attacking unexpectedly. */
	public boolean toggleHostileMode(EntityPlayer player)
	{
		if(emitting || charging) return false;
		charging=true;
		try { if(!canManage(player)) return false; hostileMode=!hostileMode; markEnergyChanged(); return true; }
		finally { charging=false; }
	}
    /** Upstream reads redstone at the base; linked coils also require an intact pair. */
    private boolean isPowered()
    {
        if(worldObj==null)return false;
        if(!hasTwoBlockMachineData())return worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord)!=redstoneInverted;
        TwoBlockMachineLink link=getTwoBlockMachineLink();
        if(link==null || IEContent.blockTeslaCoilPrototype==null || IEContent.blockTwoBlockMachineDummy==null)return false;
        net.minecraft.tileentity.TileEntity part=TwoBlockMachineResolver.partner(worldObj,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this);
        if(!(part instanceof TileEntityTwoBlockMachineDummy))return false;
        boolean inverted=redstoneInverted;
        boolean signal=worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord);
        if(inverted!=redstoneInverted || !link.samePart(getTwoBlockMachineLink())
                || TwoBlockMachineResolver.partner(worldObj,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this)!=part)return false;
        return signal!=inverted;
    }
	/** Do not discard energy or remove the tile while a field callback is in progress. */
	public boolean isEmptyForRemoval() { return !emitting && !charging && energyStorage.getEnergyStored()==0; }
    private boolean managementStateValid(net.minecraft.world.World world,EntityPlayer player,int x,int y,int z,
            net.minecraft.item.ItemStack held,net.minecraft.item.ItemStack snapshot,int slot,
            TwoBlockMachineLink link,net.minecraft.tileentity.TileEntity partner,boolean creative)
    {
        if(worldObj!=world || world.isRemote || player.worldObj!=world || player.isDead || player.capabilities.isCreativeMode!=creative || xCoord!=x || yCoord!=y || zCoord!=z
                || slot<0 || slot>=9 || player.inventory.currentItem!=slot || player.getHeldItem()!=held
                || !net.minecraft.item.ItemStack.areItemStacksEqual(held,snapshot)
                || (held!=null && held.stackSize<=0) || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64)
                || !world.blockExists(x,y,z) || world.getTileEntity(x,y,z)!=this)return false;
        if(link==null)return !hasTwoBlockMachineData();
        TwoBlockMachineLink current=getTwoBlockMachineLink();
        TwoBlockMachineLayout.Position p=link.partnerPosition();
        return link.samePart(current) && player.getDistanceSq(p.x+.5,p.y+.5,p.z+.5)<=64
                && IEContent.blockTeslaCoilPrototype!=null && IEContent.blockTwoBlockMachineDummy!=null
                && TwoBlockMachineResolver.partner(world,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this)==partner;
    }
    private boolean canManage(EntityPlayer player)
    {
        if(worldObj==null || worldObj.isRemote || player==null || player.worldObj!=worldObj || player.isDead)return false;
        net.minecraft.world.World world=worldObj;int x=xCoord,y=yCoord,z=zCoord,slot=player.inventory.currentItem;
        net.minecraft.item.ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();
        boolean creative=player.capabilities.isCreativeMode;
        try
        {
            TwoBlockMachineLink link=null;net.minecraft.tileentity.TileEntity partner=null;
            if(hasTwoBlockMachineData())
            {
                link=getTwoBlockMachineLink();
                if(link==null || IEContent.blockTeslaCoilPrototype==null || IEContent.blockTwoBlockMachineDummy==null)return false;
                partner=TwoBlockMachineResolver.partner(world,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this);
                if(!(partner instanceof TileEntityTwoBlockMachineDummy))return false;
            }
            if(!managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
            TwoBlockMachineLayout.Position p=link==null?null:link.partnerPosition();
            int count=link==null?1:2;
            for(int i=0;i<count;i++)
            {
                int px=i==0?x:p.x,py=i==0?y:p.y,pz=i==0?z:p.z;
                if(!player.canPlayerEdit(px,py,pz,1,held) || !managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
                if(Protection.cantInteract(player,held,px,py,pz,1) || !managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
                if(!player.canPlayerEdit(px,py,pz,1,held) || !managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
            }
            return true;
        }
        catch(RuntimeException failure){return false;}
    }

	public boolean toggleEnergyExport(EntityPlayer player)
	{
		if(emitting || charging) return false;
		charging=true;
		try { if(!canManage(player)) return false; energyExport=!energyExport; markEnergyChanged(); return true; }
		finally { charging=false; }
	}
	/** The prototype changes range and halves the configured field and hostile strike costs. */
	public boolean toggleLowPower(EntityPlayer player)
	{
		if(emitting || charging) return false;
		charging=true;
		try { if(!canManage(player)) return false; lowPower=!lowPower; markEnergyChanged(); return true; }
		finally { charging=false; }
	}
	public boolean toggleRedstoneInverted(EntityPlayer player)
	{
		if(emitting || charging) return false;
		charging=true;
		try { if(!canManage(player)) return false; redstoneInverted=!redstoneInverted; markEnergyChanged(); return true; }
		finally { charging=false; }
	}
	/** Explicit player action for recovering RF into the selected item. */
	public boolean chargeHeldItem(final EntityPlayer player)
	{
		if(emitting || charging || !energyExport || player==null || worldObj==null || worldObj.isRemote) return false;
		final int slot=player.inventory.currentItem;
		final net.minecraft.item.ItemStack held=player.getHeldItem();
		final net.minecraft.item.ItemStack snapshot=held==null ? null : held.copy();
		int before=energyStorage.getEnergyStored();
		charging=true;
		try
		{
			MixerChargeItem.Result result=MixerChargeItem.charge(energyStorage,held,256,new MixerChargeItem.Check() {
				public boolean valid() { return energyExport && canManage(player) && player.inventory.currentItem==slot
						&& player.getHeldItem()==held && net.minecraft.item.ItemStack.areItemStacksEqual(held,snapshot); }
			});
			if(result==null) return false;
			// Callbacks from foreign item implementations can change the player or world.
			// Do not overwrite their changes; in this exceptional case the debited RF is lost.
			if(!energyExport || !canManage(player) || player.inventory.currentItem!=slot || player.getHeldItem()!=held
					|| !net.minecraft.item.ItemStack.areItemStacksEqual(held,snapshot)) return false;
			player.inventory.setInventorySlotContents(slot,result.stack); player.inventory.markDirty(); return true;
		}
		catch (RuntimeException failure) { return false; }
		finally { try { if(energyStorage.getEnergyStored()!=before) markEnergyChanged(); } finally { charging=false; } }
	}
    /** Machine-owner authorization of the second cell, with pair identity rechecked after the callback. */
    private boolean ownerMayUseDummy()
    {
        if(!hasTwoBlockMachineData())return true;
        TwoBlockMachineLink link=getTwoBlockMachineLink();
        if(link==null || worldObj==null)return false;
        net.minecraft.world.World world=worldObj;
        net.minecraft.tileentity.TileEntity part=TwoBlockMachineResolver.partner(world,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this);
        if(!(part instanceof TileEntityTwoBlockMachineDummy))return false;
        TwoBlockMachineLayout.Position p=link.partnerPosition();
        return owner.canInteract(null,p.x,p.y,p.z,1) && worldObj==world && link.samePart(getTwoBlockMachineLink())
                && TwoBlockMachineResolver.partner(world,IEContent.blockTeslaCoilPrototype,IEContent.blockTwoBlockMachineDummy,this)==part;
    }
	/** Called by the receiving tube as well as the scanner; never load a chunk. */
	public boolean canActivate(EntityFluorescentTube tube,boolean pulseLowPower)
	{
		if(worldObj==null || worldObj.isRemote || energyExport || !owner.hasOwner() || tube==null || tube.isDead || tube.worldObj!=worldObj
				|| pulseLowPower!=lowPower || !worldObj.blockExists(xCoord,yCoord,zCoord)
				|| worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this || !isPowered()
				|| energyStorage.getEnergyStored()<1) return false;
		double radius=lowPower ? 4.5 : 9.0;
		if(!(Math.abs(tube.posX-(xCoord+.5))<=radius && Math.abs(tube.posY-(yCoord+.5))<=radius
				&& Math.abs(tube.posZ-(zCoord+.5))<=radius)) return false;
		net.minecraft.world.World world=worldObj; int cx=xCoord,cy=yCoord,cz=zCoord;
		double tx=tube.posX,ty=tube.posY,tz=tube.posZ;
		int x=MathHelper.floor_double(tx), y=MathHelper.floor_double(ty), z=MathHelper.floor_double(tz);
		if(!fieldTargetValid(world,tube,cx,cy,cz,tx,ty,tz,pulseLowPower,false,1)) return false;
		if(!owner.canInteract(null,cx,cy,cz,1) || !fieldTargetValid(world,tube,cx,cy,cz,tx,ty,tz,pulseLowPower,false,1)) return false;
		if(!ownerMayUseDummy() || !fieldTargetValid(world,tube,cx,cy,cz,tx,ty,tz,pulseLowPower,false,1)) return false;
		if(!owner.canInteract(null,x,y,z,1) || !fieldTargetValid(world,tube,cx,cy,cz,tx,ty,tz,pulseLowPower,false,1)) return false;
		return owner.canDamage(tube) && fieldTargetValid(world,tube,cx,cy,cz,tx,ty,tz,pulseLowPower,false,1);
	}
	/** Require all chunks touched by the scan to be loaded; do not trigger chunk loading. */
	private boolean scanChunksLoaded(int radius)
	{
		if ((long)xCoord-radius<Integer.MIN_VALUE || (long)xCoord+radius>Integer.MAX_VALUE
				|| (long)zCoord-radius<Integer.MIN_VALUE || (long)zCoord+radius>Integer.MAX_VALUE) return false;
		int minX=(xCoord-radius)>>4,maxX=(xCoord+radius)>>4, minZ=(zCoord-radius)>>4,maxZ=(zCoord+radius)>>4;
		for(int x=minX;x<=maxX;x++) for(int z=minZ;z<=maxZ;z++)
			if(!worldObj.blockExists(x<<4,yCoord,z<<4)) return false;
		return true;
	}
	/** Only hostile mobs, never players or neutral entities; all checks run on the server. */
	private boolean canShock(EntityLivingBase target,int cost)
	{
		if (worldObj==null || worldObj.isRemote || !hostileMode || energyExport || !owner.hasOwner()
				|| !(target instanceof IMob) || target instanceof EntityPlayer || isTamed(target) || target.isDead || target.getHealth()<=0 || target.worldObj!=worldObj
                || worldObj.getEntityByID(target.getEntityId())!=target
				|| !worldObj.blockExists(xCoord,yCoord,zCoord) || worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this
				|| !isPowered() || energyStorage.getEnergyStored()<cost) return false;
		double radius=lowPower ? 3.0 : 6.0;
		if (!(Math.abs(target.posX-(xCoord+.5))<=radius && Math.abs(target.posY-(yCoord+.5))<=radius
				&& Math.abs(target.posZ-(zCoord+.5))<=radius)) return false;
		net.minecraft.world.World world=worldObj; int cx=xCoord,cy=yCoord,cz=zCoord; boolean power=lowPower;
		double tx=target.posX,ty=target.posY,tz=target.posZ;
		int x=MathHelper.floor_double(tx), y=MathHelper.floor_double(ty), z=MathHelper.floor_double(tz);
		if(!fieldTargetValid(world,target,cx,cy,cz,tx,ty,tz,power,true,cost)) return false;
		if(!owner.canInteract(null,cx,cy,cz,1) || !fieldTargetValid(world,target,cx,cy,cz,tx,ty,tz,power,true,cost)) return false;
		if(!ownerMayUseDummy() || !fieldTargetValid(world,target,cx,cy,cz,tx,ty,tz,power,true,cost)) return false;
		if(!owner.canInteract(null,x,y,z,1) || !fieldTargetValid(world,target,cx,cy,cz,tx,ty,tz,power,true,cost)) return false;
		return owner.canDamage(target) && fieldTargetValid(world,target,cx,cy,cz,tx,ty,tz,power,true,cost);
	}
	private static boolean isTamed(net.minecraft.entity.Entity target)
	{ return target instanceof net.minecraft.entity.passive.EntityTameable && ((net.minecraft.entity.passive.EntityTameable)target).isTamed(); }
	private boolean fieldTargetValid(net.minecraft.world.World world,net.minecraft.entity.Entity target,
			int cx,int cy,int cz,double tx,double ty,double tz,boolean power,boolean hostile,int cost)
	{
		return worldObj==world && !world.isRemote && xCoord==cx && yCoord==cy && zCoord==cz
				&& world.blockExists(cx,cy,cz) && world.getTileEntity(cx,cy,cz)==this
				&& target.worldObj==world && !target.isDead && world.getEntityByID(target.getEntityId())==target
                && (!(target instanceof EntityLivingBase) || ((EntityLivingBase)target).getHealth()>0)
                && target.posX==tx && target.posY==ty && target.posZ==tz
				&& world.blockExists(MathHelper.floor_double(tx),MathHelper.floor_double(ty),MathHelper.floor_double(tz))
				&& owner.hasOwner() && (!hostile || (hostileMode && !isTamed(target))) && !energyExport && lowPower==power
				&& isPowered() && energyStorage.getEnergyStored()>=cost;
	}
	private void shockHostile(AxisAlignedBB box)
	{
		if (!hostileMode) return;
		int cost=hostileCost(lowPower); float damage=hostileDamage();
		if (damage<=0 || energyStorage.getEnergyStored()<cost) return;
		List<?> targets=worldObj.getEntitiesWithinAABB(EntityLivingBase.class,box);
		if(targets==null) return;
		int count=targets.size(), scanned=Math.min(count,64), start=count==0 ? 0 : hostileScanCursor%count;
		hostileScanCursor=count==0 ? 0 : (int)(((long)start+scanned)%count);
		for (int i=0;i<scanned;i++)
		{
			Object object=targets.get((int)(((long)start+i)%count));
			if (!(object instanceof EntityLivingBase)) continue;
			EntityLivingBase target=(EntityLivingBase)object;
			if (!canShock(target,cost)) continue;
			// Recheck immediately before spending RF, then once more before applying damage.
			if (!scanChunksLoaded(lowPower ? 5 : 9) || !canShock(target,cost) || hostileCost(lowPower)!=cost
					|| hostileDamage()!=damage || energyStorage.extractEnergy(cost,false)!=cost) return;
			markEnergyChanged();
			if (scanChunksLoaded(lowPower ? 5 : 9) && canShock(target,0) && hostileCost(lowPower)==cost && hostileDamage()==damage)
            {
                net.minecraft.world.World hitWorld=worldObj;int x=xCoord,y=yCoord,z=zCoord;
                recordArc(target);
                // Synchronization can invoke external handlers; do not hit after they revoke access.
                if(worldObj!=hitWorld || xCoord!=x || yCoord!=y || zCoord!=z
                        || !scanChunksLoaded(lowPower ? 5 : 9) || !canShock(target,0)
                        || hostileCost(lowPower)!=cost || hostileDamage()!=damage)
                { arcLifetime=0;return; }
                if(target.attackEntityFrom(new TeslaDamage(),damage))
                {
                    // Sound is cosmetic and must not break the field if another handler fails.
                    try {
                        if(worldObj==hitWorld && !hitWorld.isRemote && xCoord==x && yCoord==y && zCoord==z
                                && hitWorld.blockExists(x,y,z) && hitWorld.getTileEntity(x,y,z)==this)
                        {
                            double[] origin=dischargeSoundPosition();
                            if(worldObj==hitWorld && hitWorld.blockExists(x,y,z) && hitWorld.getTileEntity(x,y,z)==this)
                                hitWorld.playSoundEffect(x+origin[0],y+origin[1],z+origin[2],"immersiveengineering:tesla",2.5f,.75f);
                        }
                    } catch(RuntimeException ignored) { }
                }
            }
			return; // At most one attempted strike per pulse.
		}
	}
    /** Cosmetic idle discharge; no blocks or entities are altered. */
    private void idleArc(net.minecraft.world.World world,int x,int y,int z,boolean power,int radius)
    {
        if(arcLifetime>0 || (world.getTotalWorldTime()&127)!=((x^z)&127) || !pulseStateValid(world,x,y,z,power,radius))return;
        int direction=(int)((world.getTotalWorldTime()>>>7) ^ (x*31L) ^ z)&3;
        int distance=power?2:4, dx=direction==0?distance:direction==1?-distance:0, dz=direction==2?distance:direction==3?-distance:0;
        long px=(long)x+dx,pz=(long)z+dz;
        if(px<Integer.MIN_VALUE || px>Integer.MAX_VALUE || pz<Integer.MIN_VALUE || pz>Integer.MAX_VALUE || y<0 || y>=world.getActualHeight())return;
        if(!world.blockExists((int)px,y,(int)pz) || !owner.canInteract(null,(int)px,y,(int)pz,1)
                || !pulseStateValid(world,x,y,z,power,radius) || !world.blockExists((int)px,y,(int)pz))return;
        arcX=dx*256;arcY=0;arcZ=dz*256;
        if(++arcSequence==0)arcSequence=1;
        arcLifetime=6;world.markBlockForUpdate(x,y,z);
    }
	private boolean pulseStateValid(net.minecraft.world.World world,int x,int y,int z,boolean power,int radius)
	{
		return worldObj==world && !world.isRemote && xCoord==x && yCoord==y && zCoord==z
				&& world.blockExists(x,y,z) && world.getTileEntity(x,y,z)==this
				&& owner.hasOwner() && !energyExport && lowPower==power && energyStorage.getEnergyStored()>=1
				&& isPowered() && scanChunksLoaded(radius);
	}
	@Override public void updateEntity()
	{
		if (worldObj==null) return;
		if (worldObj.isRemote) { if (clientArcTicks>0) clientArcTicks--; return; }
		if (arcLifetime>0) arcLifetime--;
		if(energyExport || emitting || charging || !owner.hasOwner() || energyStorage.getEnergyStored()<1
				|| !worldObj.blockExists(xCoord,yCoord,zCoord) || worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this
				|| !isPowered()
				|| (worldObj.getTotalWorldTime()&31)!=((xCoord^zCoord)&31)) return;
		emitting=true;
		try
		{
		int radius=lowPower ? 5 : 9, x=xCoord, y=yCoord, z=zCoord;
		boolean power=lowPower; net.minecraft.world.World world=worldObj;
		if(!pulseStateValid(world,x,y,z,power,radius) || !owner.canInteract(null,x,y,z,1)
				|| !pulseStateValid(world,x,y,z,power,radius) || !ownerMayUseDummy()
                || !pulseStateValid(world,x,y,z,power,radius)) return;
		int upkeep=fieldCost(power);
		if(energyStorage.getEnergyStored()<upkeep || fieldCost(power)!=upkeep) return;
		if(upkeep>0) { if(energyStorage.extractEnergy(upkeep,false)!=upkeep) return; markEnergyChanged(); }
		if(!pulseStateValid(world,x,y,z,power,radius) || fieldCost(power)!=upkeep) return;
		AxisAlignedBB box=AxisAlignedBB.getBoundingBox(xCoord+.5-radius,yCoord+.5-radius,zCoord+.5-radius,
				xCoord+.5+radius,yCoord+.5+radius,zCoord+.5+radius);
		List<?> targets=world.getEntitiesWithinAABB(EntityFluorescentTube.class,box);
			if(!pulseStateValid(world,x,y,z,power,radius)) return;
			double shockRadius=power ? 3.0 : 6.0;
			AxisAlignedBB shockBox=AxisAlignedBB.getBoundingBox(x+.5-shockRadius,y+.5-shockRadius,z+.5-shockRadius,
					x+.5+shockRadius,y+.5+shockRadius,z+.5+shockRadius);
			shockHostile(shockBox);
			if(targets==null) return;
			int count=targets.size(), scanned=Math.min(count,64), start=count==0 ? 0 : tubeScanCursor%count;
			tubeScanCursor=count==0 ? 0 : (int)(((long)start+scanned)%count);
			for(int i=0;i<scanned;i++)
			{
				if(!pulseStateValid(world,x,y,z,power,radius)) break;
				Object target=targets.get((int)(((long)start+i)%count));
				if(target instanceof EntityFluorescentTube && canActivate((EntityFluorescentTube)target,lowPower))
					((EntityFluorescentTube)target).onHit(this,lowPower);
			}
            if(targets.isEmpty() && !hostileMode && arcLifetime==0 && (world.getTotalWorldTime()&127)==((x^z)&127)
                    && pulseStateValid(world,x,y,z,power,radius))
            {
                List<?> living=world.getEntitiesWithinAABB(EntityLivingBase.class,shockBox);
                if(living!=null && living.isEmpty())idleArc(world,x,y,z,power,radius);
            }
		}
		finally { emitting=false; }
	}
	@Override public boolean canConnectEnergy(ForgeDirection from) { return from!=null && from!=ForgeDirection.UNKNOWN; }
	@Override public int receiveEnergy(ForgeDirection from,int amount,boolean simulate)
	{
		if(worldObj==null || worldObj.isRemote || !canConnectEnergy(from) || energyExport || emitting || charging || amount<=0) return 0;
		int accepted=energyStorage.receiveEnergy(amount,simulate); if(!simulate && accepted>0) markEnergyChanged(); return accepted;
	}
	@Override public int extractEnergy(ForgeDirection from,int amount,boolean simulate)
	{
		if(worldObj==null || worldObj.isRemote || !canConnectEnergy(from) || !energyExport || emitting || charging || amount<=0) return 0;
		int extracted=energyStorage.extractEnergy(Math.min(256,amount),simulate); if(!simulate && extracted>0) markEnergyChanged(); return extracted;
	}
	@Override public int getEnergyStored(ForgeDirection from) { return energyStorage.getEnergyStored(); }
	@Override public int getMaxEnergyStored(ForgeDirection from) { return energyStorage.getMaxEnergyStored(); }
	@Override public void readFromNBT(NBTTagCompound nbt)
	{
		if(emitting || charging) throw new IllegalStateException("Tesla coil is busy");
		super.readFromNBT(nbt);
	}
	@Override public void readCustomNBT(NBTTagCompound nbt,boolean descPacket)
	{
		if(emitting || charging) throw new IllegalStateException("Tesla coil is busy");
        boolean refresh=descPacket && worldObj!=null && worldObj.isRemote;
        TwoBlockMachineLink previous=refresh?getTwoBlockMachineLink():null;
        linkStorage.read(nbt);
        if(refresh)
        {
            TwoBlockMachineLink current=getTwoBlockMachineLink();
            if(previous==null?current!=null:!previous.samePart(current))
            {
                if(worldObj.blockExists(xCoord,yCoord,zCoord))worldObj.markBlockForUpdate(xCoord,yCoord,zCoord);
                refreshPartner(previous);refreshPartner(current);
            }
        }
		energyStorage.readFromNBT(nbt); energyStorage.setEnergyStored(energyStorage.getEnergyStored()); lowPower=nbt.getBoolean("lowPower"); redstoneInverted=nbt.getBoolean("redstoneInverted");
		if(!descPacket) { owner.readFromNBT(nbt.getCompoundTag("teslaOwner")); energyExport=false; hostileMode=false; hostileScanCursor=0; tubeScanCursor=0; arcLifetime=0; clientArcTicks=0; }
		else if (worldObj!=null && worldObj.isRemote && nbt.hasKey("teslaArcSequence"))
		{
			int sequence=nbt.getInteger("teslaArcSequence"), x=nbt.getInteger("teslaArcX"), y=nbt.getInteger("teslaArcY"), z=nbt.getInteger("teslaArcZ");
			if (sequence!=0 && sequence!=clientArcSequence && x>=-2560 && x<=2560 && y>=-2560 && y<=2560 && z>=-2560 && z<=2560)
			{ clientArcSequence=sequence; clientArcX=x; clientArcY=y; clientArcZ=z; clientArcTicks=6; }
		}
	}
    private void refreshPartner(TwoBlockMachineLink link)
    {
        if(link==null)return;TwoBlockMachineLayout.Position p=link.partnerPosition();
        if(worldObj.blockExists(p.x,p.y,p.z))worldObj.markBlockForUpdate(p.x,p.y,p.z);
    }
	@Override public void writeCustomNBT(NBTTagCompound nbt,boolean descPacket)
	{
		linkStorage.write(nbt);
		energyStorage.writeToNBT(nbt); nbt.setBoolean("lowPower",lowPower); nbt.setBoolean("redstoneInverted",redstoneInverted);
		if(!descPacket) { NBTTagCompound tag=new NBTTagCompound(); owner.writeToNBT(tag); nbt.setTag("teslaOwner",tag); }
		else if (arcLifetime>0)
		{
			nbt.setInteger("teslaArcSequence",arcSequence); nbt.setInteger("teslaArcX",arcX);
			nbt.setInteger("teslaArcY",arcY); nbt.setInteger("teslaArcZ",arcZ);
		}
	}
	public static class LightningAnimation {}
}
