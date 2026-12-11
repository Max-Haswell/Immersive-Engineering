/* Mixer tile adapted from Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Mixer storage and server tick for the formed multiblock. */
public final class TileEntityMixer extends TileEntityMultiblockPart implements ISidedInventory, IEnergyHandler, IFluidHandler
{
	public static final int MASTER = 13, ITEM_PORT = 16, FLUID_INPUT = 3, FLUID_OUTPUT = 1, ENERGY_PORT = 22, REDSTONE_PORT = 11;
	private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7};
	private static final int[] NONE = {};
	public int facing = 2;
	private ItemStack[] inventory = new ItemStack[8];
	private final MultiFluidTank tank = new MultiFluidTank(8000);
	private final EnergyStorage energy = new EnergyStorage(16000, 256, 16000);
	private final MixerProcess process = new MixerProcess();
	private final MixerVisualState visual = new MixerVisualState();
	private final Protection.TileOwner owner = new Protection.TileOwner(this);
	private boolean transferringFluid, redstoneInverted, switchingRedstone, checkingGuiInventory, checkingGuiAccess, checkingMode;
	private final MixerManualPotionTransfer potionTransfer = new MixerManualPotionTransfer();
	private final GuardedManualCharge manualCharge = new GuardedManualCharge();
	public void setOwner(EntityPlayer player) { if(player==null || owner.hasOwner() || checkingGuiAccess || inventoryBusy()) return; owner.setRealPlayer(player); markDirty(); }
	private int clientProgress;
	// Recovery is deliberately not persisted: reloading must never enable RF output unexpectedly.
	private boolean energyExport;
	private boolean outputAllFluids;
	public boolean isOutputAllFluids() { TileEntityMixer m = controller(); return m != null && m.outputAllFluids; }
	public void setClientOutputAllFluids(boolean value) { TileEntityMixer m = controller(); if (m != null && m.worldObj.isRemote) m.outputAllFluids = value; }
	public boolean isEnergyExport() { TileEntityMixer m = controller(); return m != null && m.energyExport; }
	public void setClientEnergyExport(boolean value) { TileEntityMixer m = controller(); if (m != null && m.worldObj.isRemote) m.energyExport = value; }
	private boolean canSwitchMode(EntityPlayer player, int h, int l, int w)
	{ return canSwitchMode(player,h,l,w,false); }
	private boolean canSwitchMode(EntityPlayer player, int h, int l, int w, boolean duringRedstoneSwitch)
	{
		TileEntityMixer m=controller();
		if(m==null || m.checkingMode || (m.switchingRedstone && !duringRedstoneSwitch) || m.worldObj==null
				|| m.worldObj.isRemote || player==null || player.worldObj!=m.worldObj) return false;
		final net.minecraft.world.World world=m.worldObj;
		final int x=m.xCoord,y=m.yCoord,z=m.zCoord,side=m.facing; final boolean mirrored=m.mirrored;
		ItemStack held=player.getHeldItem(); ItemStack snapshot=held==null?null:held.copy();
		int[] port=MixerLayout.offset(h,l,w,side,mirrored); int px=x+port[0],py=y+port[1],pz=z+port[2];
		m.checkingMode=true;
		try
		{
			if(!modeSnapshotValid(m,world,player,held,snapshot,x,y,z,side,mirrored)) return false;
			if(!player.canPlayerEdit(x,y,z,side,held) || !modeSnapshotValid(m,world,player,held,snapshot,x,y,z,side,mirrored)) return false;
			if(!player.canPlayerEdit(px,py,pz,side,held) || !modeSnapshotValid(m,world,player,held,snapshot,x,y,z,side,mirrored)) return false;
			if(Protection.cantInteract(player,held,x,y,z,side) || !modeSnapshotValid(m,world,player,held,snapshot,x,y,z,side,mirrored)) return false;
			return !Protection.cantInteract(player,held,px,py,pz,side) && modeSnapshotValid(m,world,player,held,snapshot,x,y,z,side,mirrored);
		}
		catch(RuntimeException failure) { return false; }
		finally { m.checkingMode=false; }
	}
	private boolean modeSnapshotValid(TileEntityMixer m,net.minecraft.world.World world,EntityPlayer player,ItemStack held,ItemStack snapshot,
			int x,int y,int z,int side,boolean mirrored)
	{
		return m.worldObj==world && !world.isRemote && player.worldObj==world && player.getHeldItem()==held
				&& ItemStack.areItemStacksEqual(held,snapshot) && m.xCoord==x && m.yCoord==y && m.zCoord==z
				&& m.facing==side && m.mirrored==mirrored && controller()==m && isUseableByPlayer(player) && m.hasIntactStructure();
	}
	public boolean isRedstoneInverted() { TileEntityMixer m=controller(); return m!=null && m.redstoneInverted; }
	public void setClientRedstoneInverted(boolean value)
	{ TileEntityMixer m=controller(); if(m!=null && m.worldObj.isRemote && !m.switchingRedstone) m.redstoneInverted=value; }
	private boolean redstoneAllowsWork(int x,int y,int z)
	{ return worldObj.blockExists(x,y,z) && worldObj.isBlockIndirectlyGettingPowered(x,y,z)==redstoneInverted; }
	/** Change mode at the server with controller and redstone-port permission checks. */
	public boolean toggleRedstoneInverted(EntityPlayer player)
	{
		final TileEntityMixer m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || player==null || m.switchingRedstone
				|| m.process.isTicking() || m.transferringFluid || m.manualCharge.isActive() || m.potionTransfer.isActive()) return false;
		final net.minecraft.world.World world=m.worldObj; final int x=m.xCoord,y=m.yCoord,z=m.zCoord,facing=m.facing; final boolean mirrored=m.mirrored;
		m.switchingRedstone=true;
		try
		{
			if(!canSwitchMode(player,0,-1,1,true) || !canSwitchMode(player,0,-1,1,true) || controller()!=m
					|| m.worldObj!=world || m.xCoord!=x || m.yCoord!=y || m.zCoord!=z || m.facing!=facing || m.mirrored!=mirrored
					|| !m.isUseableByPlayer(player) || !m.hasIntactStructure()) return false;
			m.redstoneInverted=!m.redstoneInverted; m.syncTank(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { m.switchingRedstone=false; }
	}
	public boolean toggleEnergyExport(EntityPlayer player)
	{
		final TileEntityMixer m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || player==null || m.inventoryBusy()) return false;
		final net.minecraft.world.World world=m.worldObj; final int x=m.xCoord,y=m.yCoord,z=m.zCoord,facing=m.facing;
		final boolean mirrored=m.mirrored, previous=m.energyExport;
		m.switchingRedstone=true;
		try
		{
			if(!canSwitchMode(player,1,0,0,true) || !canSwitchMode(player,1,0,0,true) || controller()!=m
					|| m.worldObj!=world || m.xCoord!=x || m.yCoord!=y || m.zCoord!=z || m.facing!=facing || m.mirrored!=mirrored
					|| m.energyExport!=previous || !m.isUseableByPlayer(player) || !m.hasIntactStructure()) return false;
			m.energyExport=!previous; m.markDirty(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { m.switchingRedstone=false; }
	}
	/** Explicit player action, never an automatic write to an adjacent inventory. */
	public boolean chargeHeldItem(final EntityPlayer player)
	{
		if (!canSwitchMode(player, 1, 0, 0)) return false;
		final TileEntityMixer m = controller();
		if (m == null || !m.energyExport || m.potionTransfer.isActive()) return false;
		return m.manualCharge.charge(m.energy, new GuardedManualCharge.Context()
		{
			public boolean allowed() { return controller()==m && m.energyExport && canSwitchMode(player,1,0,0); }
			public int selectedSlot() { return player.inventory.currentItem; }
			public ItemStack held() { return player.getHeldItem(); }
			public void replace(int slot,ItemStack stack) { player.inventory.setInventorySlotContents(slot,stack); player.inventory.markDirty(); }
			public void changed() { m.markDirty(); }
		});
	}

	/** Transfer only a selected vanilla bottle, after checking the input port and region. */
	public boolean emptyHeldPotion(final EntityPlayer player)
	{
		if (!canSwitchMode(player,-1,0,-1)) return false;
		final TileEntityMixer m=controller();
		if (m==null || m.transferringFluid || m.manualCharge.isActive() || m.process.isTicking()) return false;
		return m.potionTransfer.transfer(m.tank,IEContent.fluidMixerPotion,new MixerManualPotionTransfer.Context() {
			public boolean allowed() { return controller()==m && !m.transferringFluid && !m.manualCharge.isActive()
					&& !m.process.isTicking() && canSwitchMode(player,-1,0,-1); }
			public int selectedSlot() { return player.inventory.currentItem; }
			public ItemStack held() { return player.getHeldItem(); }
			public void replace(int slot,ItemStack stack) { player.inventory.setInventorySlotContents(slot,stack); player.inventory.markDirty(); }
			public void changed() { m.syncTank(); }
		});
	}

	/** Explicit extraction from the upper fluid layer into the selected bottle. */
	public boolean fillHeldPotion(final EntityPlayer player)
	{
		if (!canSwitchMode(player,-1,-1,0)) return false;
		final TileEntityMixer m=controller();
		if (m==null || m.transferringFluid || m.manualCharge.isActive() || m.process.isTicking()) return false;
		return m.potionTransfer.fillBottle(m.tank,IEContent.fluidMixerPotion,new MixerManualPotionTransfer.Context() {
			public boolean allowed() { return controller()==m && !m.transferringFluid && !m.manualCharge.isActive()
					&& !m.process.isTicking() && canSwitchMode(player,-1,-1,0); }
			public int selectedSlot() { return player.inventory.currentItem; }
			public ItemStack held() { return player.getHeldItem(); }
			public void replace(int slot,ItemStack stack) { player.inventory.setInventorySlotContents(slot,stack); player.inventory.markDirty(); }
			public void changed() { m.syncTank(); }
		});
	}

	public boolean toggleOutputAllFluids(EntityPlayer player)
	{
		final TileEntityMixer m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || player==null || m.inventoryBusy()) return false;
		final net.minecraft.world.World world=m.worldObj; final int x=m.xCoord,y=m.yCoord,z=m.zCoord,side=m.facing;
		final boolean mirrored=m.mirrored,previous=m.outputAllFluids;
		m.switchingRedstone=true;
		try
		{
			if(!canSwitchMode(player,-1,-1,0,true) || !canSwitchMode(player,-1,-1,0,true) || controller()!=m
					|| m.worldObj!=world || m.xCoord!=x || m.yCoord!=y || m.zCoord!=z || m.facing!=side || m.mirrored!=mirrored
					|| m.outputAllFluids!=previous || !m.isUseableByPlayer(player) || !m.hasIntactStructure()) return false;
			m.outputAllFluids=!previous; m.syncTank(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { m.switchingRedstone=false; }
	}
	private NBTTagCompound originalTileData;
	/** Preserve component data privately; callers cannot mutate the stored snapshot. */
	public void setOriginalTileData(NBTTagCompound data) { originalTileData = data == null ? null : (NBTTagCompound)data.copy(); }
	public NBTTagCompound getOriginalTileData() { return originalTileData == null ? null : (NBTTagCompound)originalTileData.copy(); }
	public int getStoredEnergy() { TileEntityMixer m = controller(); return m == null ? 0 : m.energy.getEnergyStored(); }
	/** Conservative disassembly guard: nothing stored may be silently discarded. */
	public boolean isEmptyForDismantling()
	{
		TileEntityMixer m = controller();
		if (m == null || m.switchingRedstone || m.checkingMode || m.manualCharge.isActive() || m.potionTransfer.isActive() || m.tank.getFluidAmount() != 0 || m.energy.getEnergyStored() != 0) return false;
		for (ItemStack stack : m.inventory) if (stack != null && stack.stackSize > 0) return false;
		return true;
	}
	public java.util.List<FluidStack> getFluidLayers() { TileEntityMixer m = controller(); return m == null ? java.util.Collections.<FluidStack>emptyList() : m.tank.getFluids(); }
	public int getDisplayProgress()
	{
		if (worldObj != null && worldObj.isRemote) return clientProgress;
		TileEntityMixer m = controller();
		return m == null || m.process.getDuration() == 0 ? 0 : (int)((long)m.process.getProgress()*1000/m.process.getDuration());
	}
	public void setClientProgress(int progress) { clientProgress = Math.max(0, Math.min(1000, progress)); }
	public void setClientEnergy(int value) { TileEntityMixer m = controller(); if (m != null && m.worldObj.isRemote) m.energy.setEnergyStored(Math.max(0, Math.min(16000, value))); }
	private void syncTank()
	{
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	/** Returns this for the master and null for an unloaded, missing or unformed master. */
	private TileEntityMixer controller()
	{
		if (!formed || offset == null || offset.length != 3 || worldObj == null || pos<0 || pos>=27 || facing<2 || facing>5) return null;
		int h=pos/9-1,l=pos%9/3-1,w=pos%3-1;
		if(MixerLayout.part(h,l,w)==MixerLayout.Part.EMPTY || !java.util.Arrays.equals(offset,MixerLayout.offset(h,l,w,facing,mirrored))) return null;
		long xx=(long)xCoord-offset[0], yy=(long)yCoord-offset[1], zz=(long)zCoord-offset[2];
		if(xx<Integer.MIN_VALUE || xx>Integer.MAX_VALUE || yy<Integer.MIN_VALUE || yy>Integer.MAX_VALUE || zz<Integer.MIN_VALUE || zz>Integer.MAX_VALUE) return null;
		int x=(int)xx,y=(int)yy,z=(int)zz;
		if (!worldObj.blockExists(x, y, z)) return null;
		TileEntity tile = worldObj.getTileEntity(x, y, z);
		if (!(tile instanceof TileEntityMixer)) return null;
		TileEntityMixer master = (TileEntityMixer)tile;
		return master.formed && master.pos == MASTER && master.facing == facing && master.mirrored == mirrored
				&& java.util.Arrays.equals(master.offset,new int[]{0,0,0}) ? master : null;
	}
	@Override public TileEntityMixer master() { TileEntityMixer result = controller(); return result == this ? null : result; }
	@Override public float[] getBlockBounds() { return new float[]{0, 0, 0, 1, 1, 1}; }
	@Override public net.minecraft.util.AxisAlignedBB getRenderBoundingBox()
	{
		return net.minecraft.util.AxisAlignedBB.getBoundingBox(xCoord-2, yCoord-1, zCoord-2, xCoord+3, yCoord+2, zCoord+3);
	}
	@Override public ItemStack getOriginalBlock() { return getComponent(pos); }
	public static ItemStack getComponent(int pos)
	{
		if (pos < 0 || pos >= 27) return null;
		MixerLayout.Part part = MixerLayout.part(pos/9-1, pos%9/3-1, pos%3-1);
		switch (part)
		{
			case LIGHT_ENGINEERING: return new ItemStack(IEContent.blockMetalDecoration, 1, BlockMetalDecoration.META_lightEngineering);
			case REDSTONE_ENGINEERING: return new ItemStack(Blocks.redstone_block);
			case PIPE: return new ItemStack(IEContent.blockMetalDevice2, 1, BlockMetalDevices2.META_fluidPipe);
			case SCAFFOLDING: return new ItemStack(IEContent.blockMetalDecoration, 1, BlockMetalDecoration.META_scaffolding);
			case SHEET_METAL: return new ItemStack(IEContent.blockMetalDecoration, 1, BlockMetalDecoration.META_sheetMetal);
			case STEEL_FENCE: return new ItemStack(IEContent.blockMetalDecoration, 1, BlockMetalDecoration.META_fence);
			default: return null;
		}
	}
	/** Never process when any part is missing, belongs to another machine, or is in an unloaded chunk. */
	public boolean hasIntactStructure()
	{
		if (worldObj == null || controller() != this || facing < 2 || facing > 5) return false;
		for (int h = -1; h <= 1; h++) for (int l = -1; l <= 1; l++) for (int w = -1; w <= 1; w++)
		{
			int position = (h+1)*9+(l+1)*3+w+1;
			if (MixerLayout.part(h,l,w) == MixerLayout.Part.EMPTY) continue;
			int[] shift = MixerLayout.offset(h,l,w,facing,mirrored);
			long xx=(long)xCoord+shift[0],yy=(long)yCoord+shift[1],zz=(long)zCoord+shift[2];
			if(xx<Integer.MIN_VALUE || xx>Integer.MAX_VALUE || yy<Integer.MIN_VALUE || yy>Integer.MAX_VALUE || zz<Integer.MIN_VALUE || zz>Integer.MAX_VALUE) return false;
			int x=(int)xx,y=(int)yy,z=(int)zz;
			if (!worldObj.blockExists(x,y,z) || worldObj.getBlock(x,y,z) != getBlockType()
					|| worldObj.getBlockMetadata(x,y,z) != getBlockMetadata()) return false;
			TileEntity current = worldObj.getTileEntity(x,y,z);
			if (!(current instanceof TileEntityMixer)) return false;
			TileEntityMixer part = (TileEntityMixer)current;
			if (!part.formed || part.pos != position || part.facing != facing || part.mirrored != mirrored
					|| !java.util.Arrays.equals(part.offset, shift)) return false;
		}
		return true;
	}
	/** Visual state is sent only on changes and is never saved to disk. */
	private void setVisualActive(boolean active)
	{
		if (visual.setActive(active)) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	public float getAgitatorAngle(float partialTicks) { return visual.angle(partialTicks); }
	@Override public void updateEntity()
	{
		if (worldObj == null) return;
		if (worldObj.isRemote)
		{
			if (formed && pos == MASTER)
			{
				visual.tick();
				if (visual.isActive() && tank.getFluidAmount()>0 && worldObj.rand.nextInt(8)==0)
				{
					FluidStack fluid=tank.getFluid(); // the last inserted fluid is the top layer
					double[] point=MixerParticleLogic.position(true,tank.getFluidAmount(),tank.getCapacity(),visual.angle(1),worldObj.rand.nextFloat());
					if (fluid!=null && point!=null)
						ImmersiveEngineering.proxy.spawnMixerParticle(worldObj,fluid,xCoord+point[0],yCoord+point[1],zCoord+point[2],worldObj.rand.nextBoolean());
				}
			}
			return;
		}
		if (controller() != this || switchingRedstone || checkingMode || transferringFluid) return;
		if (!hasIntactStructure() || energyExport || manualCharge.isActive() || potionTransfer.isActive()) { setVisualActive(false); return; }
		int[] redstone = MixerLayout.offset(0, -1, 1, facing, mirrored);
		int x = xCoord+redstone[0], y = yCoord+redstone[1], z = zCoord+redstone[2];
		if (!worldObj.blockExists(x, y, z)) { setVisualActive(false); return; }
		final int rx=x, ry=y, rz=z;
		MixerProcess.Result result = process.tick(tank, energy, inventory, redstoneAllowsWork(x,y,z), new MixerProcess.Context() {
			public boolean valid(ItemStack[] expectedInventory) {
				return worldObj!=null && !worldObj.isRemote && inventory==expectedInventory && controller()==TileEntityMixer.this
						&& worldObj.blockExists(xCoord,yCoord,zCoord) && worldObj.getTileEntity(xCoord,yCoord,zCoord)==TileEntityMixer.this
						&& hasIntactStructure() && !energyExport && !manualCharge.isActive()
						&& redstoneAllowsWork(rx,ry,rz);
			}
		});
		setVisualActive(MixerVisualState.processing(result));
		if (result == MixerProcess.Result.RESET || result == MixerProcess.Result.PROGRESSED || result == MixerProcess.Result.COMPLETED) markDirty();
		if (result == MixerProcess.Result.COMPLETED) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		if ((outputAllFluids || (Config.getBoolean("mixer_idle_top_output") && result==MixerProcess.Result.IDLE))
				&& redstoneAllowsWork(x,y,z)) pushFluids(outputAllFluids);
	}

	private void pushFluids(final boolean all)
	{
		if (transferringFluid || potionTransfer.isActive() || !owner.hasOwner() || tank.getFluidAmount() <= 0) return;
		int[] redstone=MixerLayout.offset(0,-1,1,facing,mirrored);
		final int rx=xCoord+redstone[0],ry=yCoord+redstone[1],rz=zCoord+redstone[2];
		if(!redstoneAllowsWork(rx,ry,rz)) return;
		int[] output = MixerLayout.offset(-1, -1, 0, facing, mirrored);
		final int px = xCoord+output[0], py = yCoord+output[1], pz = zCoord+output[2];
		final ForgeDirection outward = ForgeDirection.getOrientation(facing).getOpposite();
		long targetX=(long)px+outward.offsetX,targetY=(long)py+outward.offsetY,targetZ=(long)pz+outward.offsetZ;
		if(targetX<Integer.MIN_VALUE || targetX>Integer.MAX_VALUE || targetY<Integer.MIN_VALUE || targetY>Integer.MAX_VALUE
				|| targetZ<Integer.MIN_VALUE || targetZ>Integer.MAX_VALUE) return;
		final int tx=(int)targetX,ty=(int)targetY,tz=(int)targetZ;
		if (!worldObj.blockExists(tx, ty, tz)) return;
		final TileEntity target = worldObj.getTileEntity(tx, ty, tz);
		if (!(target instanceof IFluidHandler) || target instanceof TileEntityMixer) return;
		final IFluidHandler receiver = (IFluidHandler)target;
		final net.minecraft.world.World outputWorld=worldObj; final int cx=xCoord,cy=yCoord,cz=zCoord,initialFacing=facing; final boolean initialMirrored=mirrored;
		NBTTagCompound beforeTransfer = tank.writeToNBT(new NBTTagCompound());
		transferringFluid = true;
		try
		{
			MixerActiveFluidOutput.transfer(tank, new MixerActiveFluidOutput.GuardedReceiver() {
				public boolean valid() {
					if (!validFluidOutput(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz,rx,ry,rz,all)) return false;
					if (!owner.canInteract(null,px,py,pz,outward.ordinal())
							|| !validFluidOutput(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz,rx,ry,rz,all)) return false;
					return owner.canInteract(null,tx,ty,tz,outward.getOpposite().ordinal())
							&& validFluidOutput(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz,rx,ry,rz,all);
				}
				public int fill(FluidStack stack, boolean execute) {
					if (!validFluidOutput(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz,rx,ry,rz,all)) return 0;
					if (!owner.canInteract(null,px,py,pz,outward.ordinal())
							|| !validFluidOutput(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz,rx,ry,rz,all)) return 0;
					if (!owner.canInteract(null,tx,ty,tz,outward.getOpposite().ordinal())
							|| !validFluidOutput(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz,rx,ry,rz,all)) return 0;
					return receiver.fill(outward.getOpposite(), stack, execute);
				}
			}, 80, all);
		}
		catch (RuntimeException receiverFailure)
		{
			// A receiver may have accepted fluid before throwing. Never refund an
			// uncertain commit, but do not let a broken neighbor crash the world tick.
		}
		finally
		{
			transferringFluid = false;
			if (!beforeTransfer.equals(tank.writeToNBT(new NBTTagCompound()))) syncTank();
		}
	}
	private boolean validFluidOutput(net.minecraft.world.World world,TileEntity target,int cx,int cy,int cz,int expectedFacing,boolean expectedMirrored,int tx,int ty,int tz,int rx,int ry,int rz,boolean all)
	{
		return worldObj==world && !world.isRemote && xCoord==cx && yCoord==cy && zCoord==cz
				&& facing==expectedFacing && mirrored==expectedMirrored && owner.hasOwner() && outputAllFluids==all
				&& (all || Config.getBoolean("mixer_idle_top_output"))
				&& hasIntactStructure() && world.blockExists(tx,ty,tz) && world.getTileEntity(tx,ty,tz)==target
				&& redstoneAllowsWork(rx,ry,rz);
	}
	private void checkRedstoneSwitchLoadAllowed()
	{
		TileEntityMixer m=controller();
		if(switchingRedstone || checkingMode || transferringFluid || (m!=null && (m.switchingRedstone || m.checkingMode || m.transferringFluid))) throw new IllegalStateException("Mixer is changing redstone mode");
	}
	@Override public void readFromNBT(NBTTagCompound nbt)
	{ checkRedstoneSwitchLoadAllowed(); super.readFromNBT(nbt); }
	@Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		checkRedstoneSwitchLoadAllowed();
		super.readCustomNBT(nbt, descPacket);
		redstoneInverted=nbt.getBoolean("mixerRedstoneInverted");
		facing = nbt.getInteger("facing"); if (facing < 2 || facing > 5) facing = 2;
		setOriginalTileData(nbt.hasKey("mixerOriginalTile", 10) ? nbt.getCompoundTag("mixerOriginalTile") : null);
		outputAllFluids = nbt.getBoolean("outputAllFluids");
		if (descPacket) visual.setActive(nbt.getBoolean("mixerVisualActive"));
		else visual.setActive(false);
		energy.readFromNBT(nbt); tank.readFromNBT(nbt.getCompoundTag("tank"));
		inventory = Utils.readInventory(nbt.getTagList("inventory", 10), 8);
		if (!descPacket)
		{
			owner.readFromNBT(nbt.getCompoundTag("mixerOwner"));
			process.readFromNBT(nbt.getCompoundTag("mixerProcess"));
			energyExport = false;
		}
	}
	@Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket); nbt.setInteger("facing", facing); nbt.setBoolean("mixerRedstoneInverted",redstoneInverted);
		nbt.setBoolean("outputAllFluids", outputAllFluids);
		if (descPacket) nbt.setBoolean("mixerVisualActive", visual.isActive());
		if (originalTileData != null) nbt.setTag("mixerOriginalTile", originalTileData.copy());
		if (!descPacket)
		{
			nbt.setTag("mixerProcess", process.writeToNBT());
			NBTTagCompound ownerTag = new NBTTagCompound(); owner.writeToNBT(ownerTag); nbt.setTag("mixerOwner", ownerTag);
		}
		energy.writeToNBT(nbt); nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setTag("inventory", Utils.writeInventory(inventory));
	}
	private boolean inventoryBusy()
	{
		return switchingRedstone || checkingGuiInventory || checkingMode || process.isTicking() || transferringFluid
				|| manualCharge.isActive() || potionTransfer.isActive();
	}
	@Override public int getSizeInventory() { return controller() == null ? 0 : 8; }
	@Override public ItemStack getStackInSlot(int slot)
	{
		TileEntityMixer master = controller();
		if (master == null || slot < 0 || slot >= 8) return null;
		ItemStack stack=master.inventory[slot];
		if (stack == null || !master.inventoryBusy()) return stack;
		try { return stack.copy(); } catch (RuntimeException ex) { return null; }
	}
	@Override public ItemStack decrStackSize(int slot, int count)
	{
		TileEntityMixer master = controller(); ItemStack stack = getStackInSlot(slot);
		if (master == null || master.inventoryBusy() || stack == null || count <= 0) return null;
		ItemStack result;
		if (count >= stack.stackSize) { result = stack; master.inventory[slot] = null; }
		else result = stack.splitStack(count);
		master.markDirty(); return result;
	}
	@Override public ItemStack getStackInSlotOnClosing(int slot)
	{
		TileEntityMixer master = controller(); ItemStack stack = getStackInSlot(slot);
		if (master == null || master.inventoryBusy()) return null;
		if (stack != null) { master.inventory[slot] = null; master.markDirty(); }
		return stack;
	}
	@Override public void setInventorySlotContents(int slot, ItemStack stack)
	{
		TileEntityMixer master = controller();
		if (master == null || master.inventoryBusy() || slot < 0 || slot >= 8) return;
		master.inventory[slot] = stack;
		if (stack != null && stack.stackSize > 64) stack.stackSize = 64;
		master.markDirty();
	}
	@Override public String getInventoryName() { return "container.ImmersiveEngineering.mixer"; }
	@Override public boolean hasCustomInventoryName() { return false; }
	@Override public int getInventoryStackLimit() { return 64; }
	@Override public boolean isUseableByPlayer(EntityPlayer player)
	{
		TileEntityMixer master = controller();
		return master != null && player != null && player.worldObj == master.worldObj
				&& worldObj.blockExists(xCoord, yCoord, zCoord) && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
				&& master.worldObj.blockExists(master.xCoord, master.yCoord, master.zCoord)
				&& master.worldObj.getTileEntity(master.xCoord, master.yCoord, master.zCoord) == master
				&& player.getDistanceSq(master.xCoord+.5, master.yCoord+.5, master.zCoord+.5) <= 64;
	}
	/** Recheck access while the GUI is open, including changes to the region or structure. */
	private boolean guiAccessStateValid(EntityPlayer player,TileEntityMixer m,net.minecraft.world.World world,int x,int y,int z,int face,boolean mirror,int slot,ItemStack held,ItemStack snapshot)
	{
		return m.worldObj==world && !world.isRemote && m.xCoord==x && m.yCoord==y && m.zCoord==z && m.facing==face && m.mirrored==mirror
				&& player.worldObj==world && player.inventory.currentItem==slot && player.getHeldItem()==held
				&& ItemStack.areItemStacksEqual(held,snapshot) && controller()==m && isUseableByPlayer(player) && m.hasIntactStructure();
	}
	public boolean canAccessContainer(EntityPlayer player)
	{
		TileEntityMixer m=controller();
		if(m==null || !isUseableByPlayer(player))return false;
		if(m.worldObj.isRemote)return true;
		if(m.checkingGuiAccess)return false;m.checkingGuiAccess=true;
		try
		{
			net.minecraft.world.World world=m.worldObj;int x=m.xCoord,y=m.yCoord,z=m.zCoord,face=m.facing,slot=player.inventory.currentItem;boolean mirror=m.mirrored;
			ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();
			return guiAccessStateValid(player,m,world,x,y,z,face,mirror,slot,held,snapshot)
					&& player.canPlayerEdit(x,y,z,face,held) && guiAccessStateValid(player,m,world,x,y,z,face,mirror,slot,held,snapshot)
					&& !Protection.cantInteract(player,held,x,y,z,face) && guiAccessStateValid(player,m,world,x,y,z,face,mirror,slot,held,snapshot);
		}
		catch(RuntimeException failure){return false;}finally{m.checkingGuiAccess=false;}
	}
	/** Fail closed on reentrant permission checks or active machine operations. */
	public boolean canModifyInventory(EntityPlayer player)
	{
		TileEntityMixer m = controller();
		if (m == null || m.checkingGuiInventory || m.switchingRedstone || m.checkingMode || m.process.isTicking()
				|| m.transferringFluid || m.manualCharge.isActive() || m.potionTransfer.isActive()) return false;
		m.checkingGuiInventory = true;
		try
		{
			return canAccessContainer(player) && controller() == m && isUseableByPlayer(player)
					&& (m.worldObj.isRemote || m.hasIntactStructure()) && !m.switchingRedstone && !m.process.isTicking() && !m.transferringFluid
					&& !m.manualCharge.isActive() && !m.potionTransfer.isActive();
		}
		catch (RuntimeException ex) { return false; }
		finally { m.checkingGuiInventory = false; }
	}
	@Override public void openInventory() {}
	@Override public void closeInventory() {}
	@Override public boolean isItemValidForSlot(int slot, ItemStack stack) { TileEntityMixer m=controller(); return m != null && !m.inventoryBusy() && slot >= 0 && slot < 8 && stack != null && stack.getItem()!=null && stack.stackSize>0; }
	@Override public int[] getAccessibleSlotsFromSide(int side) { TileEntityMixer m=controller(); return side>=0 && side<6 && pos == ITEM_PORT && m != null && !m.inventoryBusy() ? SLOTS.clone() : NONE.clone(); }
	@Override public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		TileEntityMixer m=controller();
		return side>=0 && side<6 && pos==ITEM_PORT && m!=null && m.worldObj!=null && !m.worldObj.isRemote
				&& stack!=null && stack.getItem()!=null && stack.stackSize>0 && isItemValidForSlot(slot,stack) && m.hasIntactStructure();
	}
	/** External automation can extract any input, including container remainders. */
	@Override public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		TileEntityMixer m = controller();
		if (pos != ITEM_PORT || side < 0 || side > 5 || slot < 0 || slot >= 8 || stack == null
				|| m == null || m.worldObj.isRemote || m.inventoryBusy() || !m.hasIntactStructure()) return false;
		return controller() == m && !m.inventoryBusy() && m.inventory[slot] != null;
	}
	@Override public boolean canConnectEnergy(ForgeDirection from) { return from!=null && from!=ForgeDirection.UNKNOWN && pos == ENERGY_PORT && controller() != null; }
	@Override public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		TileEntityMixer master = controller(); if (master==null || master.worldObj==null || master.worldObj.isRemote || !canConnectEnergy(from)
				|| master.inventoryBusy() || amount<=0 || !master.hasIntactStructure()) return 0;
		int result = MixerEnergyAccess.receive(master.energy, master.energyExport, true, amount, simulate);
		if (!simulate && result > 0) master.markDirty(); return result;
	}
	@Override public int extractEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		TileEntityMixer master = controller();
		if (pos != ENERGY_PORT || master == null || master.worldObj.isRemote || from == null || from == ForgeDirection.UNKNOWN
				|| !master.energyExport || master.inventoryBusy() || !master.hasIntactStructure()) return 0;
		int result = MixerEnergyAccess.extract(master.energy, true, true, amount, simulate);
		if (!simulate && result > 0) master.markDirty();
		return result;
	}
	@Override public int getEnergyStored(ForgeDirection from) { TileEntityMixer m = controller(); return m == null ? 0 : m.energy.getEnergyStored(); }
	@Override public int getMaxEnergyStored(ForgeDirection from) { return controller() == null ? 0 : 16000; }
	private boolean fluidInputSide(ForgeDirection from)
	{
		int[] dir = MixerLayout.offset(0, 0, -1, facing, mirrored);
		return from != null && from.offsetX == dir[0] && from.offsetY == 0 && from.offsetZ == dir[2];
	}
	private boolean fluidOutputSide(ForgeDirection from) { return from != null && from == ForgeDirection.getOrientation(facing).getOpposite(); }
	@Override public int fill(ForgeDirection from, FluidStack fluid, boolean execute)
	{
		TileEntityMixer m = controller(); if (m == null || m.switchingRedstone || m.checkingMode || m.transferringFluid || m.potionTransfer.isActive() || pos != FLUID_INPUT || !fluidInputSide(from)) return 0;
		int result = m.tank.fill(fluid, execute); if (execute && result > 0) m.syncTank(); return result;
	}
	@Override public FluidStack drain(ForgeDirection from, FluidStack fluid, boolean execute)
	{
		TileEntityMixer m = controller(); if (m == null || m.switchingRedstone || m.checkingMode || m.transferringFluid || m.potionTransfer.isActive() || pos != FLUID_OUTPUT || !fluidOutputSide(from) || fluid == null) return null;
		FluidStack result = MixerFluidOutput.drain(m.tank, fluid, m.outputAllFluids, execute);
		if (execute && result != null) m.syncTank(); return result;
	}
	@Override public FluidStack drain(ForgeDirection from, int amount, boolean execute)
	{
		TileEntityMixer m = controller(); if (m == null || m.switchingRedstone || m.checkingMode || m.transferringFluid || m.potionTransfer.isActive() || pos != FLUID_OUTPUT || !fluidOutputSide(from)) return null;
		FluidStack result = m.tank.drain(amount, execute); if (execute && result != null) m.syncTank(); return result;
	}
	@Override public boolean canFill(ForgeDirection from, Fluid fluid) { return fluid != null && controller() != null && pos == FLUID_INPUT && fluidInputSide(from); }
	@Override public boolean canDrain(ForgeDirection from, Fluid fluid) { return controller() != null && pos == FLUID_OUTPUT && fluidOutputSide(from); }
	@Override public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		TileEntityMixer m = controller();
		if (m == null || !((pos == FLUID_INPUT && fluidInputSide(from)) || (pos == FLUID_OUTPUT && fluidOutputSide(from)))) return new FluidTankInfo[0];
		if (pos != FLUID_OUTPUT || !m.outputAllFluids) return new FluidTankInfo[]{m.tank.getInfo()};
		java.util.List<FluidStack> layers = m.tank.getFluids();
		if (layers.isEmpty()) return new FluidTankInfo[]{m.tank.getInfo()};
		FluidTankInfo[] result = new FluidTankInfo[layers.size()];
		for (int i = 0; i < result.length; i++)
			result[i] = new FluidTankInfo(layers.get(i), m.tank.getCapacity()-m.tank.getFluidAmount()+layers.get(i).amount);
		return result;
	}
}
