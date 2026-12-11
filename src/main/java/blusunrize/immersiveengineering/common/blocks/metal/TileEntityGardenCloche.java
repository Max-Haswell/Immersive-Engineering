package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.util.Utils;
import cofh.api.energy.EnergyStorage;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Basic 1.7.10 garden cloche, using RF and water without modifying the world. */
public final class TileEntityGardenCloche extends TileEntityIEBase implements ISidedInventory, IEnergyReceiver, IFluidHandler
{
	public static final int MAX_PROGRESS = 2560;
	public static final int FERTILIZER_DURATION = 6000;
	private int fertilizerTicks;
	private int fertilizerCapacity=FERTILIZER_DURATION;
	private float fertilizerMultiplier = 1f;
	private final EnergyStorage energy = new EnergyStorage(16000, 256);
	private final FluidTank water = new FluidTank(4000);
	private ItemStack[] inventory = new ItemStack[7];
	private int progress;
	private NBTTagCompound progressKey;
	private int progressRemainder;
	private final GardenClocheVisualState visual = new GardenClocheVisualState();
	private final Protection.TileOwner owner = new Protection.TileOwner(this);
	private int facing = 2;
	private boolean transferringOutput, updating, redstoneInverted, checkingGuiInventory, checkingGuiAccess, autoOutputDisabled;
	boolean dismantling;
	public boolean isDummy() { return getBlockMetadata() == 1 || getBlockMetadata() == 2; }
	public boolean isFullCloche() { return getBlockMetadata() == BlockGardenCloche.BASE; }
	@Override public net.minecraft.util.AxisAlignedBB getRenderBoundingBox()
	{
		return net.minecraft.util.AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord+1, yCoord+(isFullCloche() ? 3 : 1), zCoord+1);
	}
	private static final int[] INPUT = {0, 1, 2};
	private static final int[] OUTPUT = {3, 4, 5, 6};

	public boolean isRedstoneInverted() { return redstoneInverted; }
	public void setClientRedstoneInverted(boolean value)
	{ if(worldObj!=null && worldObj.isRemote && canModifyInventory()) redstoneInverted=value; }
	private boolean redstoneBlocksWork()
	{ return worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord)!=redstoneInverted; }
	/** Server-side GUI action, guarded against recursive permission callbacks. */
	public boolean toggleRedstoneInverted(EntityPlayer player)
	{
		if(worldObj==null || worldObj.isRemote || !canModifyInventory() || player==null || player.openContainer==null || !isFullCloche()) return false;
		final net.minecraft.world.World world=worldObj; final int x=xCoord,y=yCoord,z=zCoord,side=facing;
		final Object container=player.openContainer; final ItemStack held=player.getHeldItem(), snapshot=held==null?null:held.copy();
		final boolean previous=redstoneInverted; updating=true;
		try
		{
			if(!redstoneSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous) || !canAccessContainer(player)
					|| !redstoneSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous) || !canAccessContainer(player)
					|| !redstoneSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous)) return false;
			redstoneInverted=!previous; markDirty(); syncAppearance(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { updating=false; }
	}
	private boolean redstoneSwitchValid(net.minecraft.world.World world,EntityPlayer player,Object container,ItemStack held,ItemStack snapshot,
			int x,int y,int z,int side,boolean previous)
	{
		return worldObj==world && !world.isRemote && player.worldObj==world && player.openContainer==container
				&& player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot)
				&& xCoord==x && yCoord==y && zCoord==z && facing==side && redstoneInverted==previous
				&& isUseableByPlayer(player) && hasIntactStructure() && isFullCloche();
	}
	/** Automatic harvest output is enabled for old saves unless explicitly disabled. */
	public boolean isAutoOutputEnabled() { return !autoOutputDisabled; }
	public void setClientAutoOutputEnabled(boolean enabled)
	{ if(worldObj!=null && worldObj.isRemote && canModifyInventory()) autoOutputDisabled=!enabled; }
	public boolean toggleAutoOutput(EntityPlayer player)
	{
		if(worldObj==null || worldObj.isRemote || player==null || player.openContainer==null || !canModifyInventory() || !isFullCloche()) return false;
		final net.minecraft.world.World world=worldObj; final int x=xCoord,y=yCoord,z=zCoord,side=facing;
		final Object container=player.openContainer; final ItemStack held=player.getHeldItem(), snapshot=held==null?null:held.copy();
		final boolean previous=autoOutputDisabled; updating=true;
		try
		{
			if(!outputSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous) || !canAccessContainer(player)
					|| !outputSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous)) return false;
			if(!player.canPlayerEdit(x,y+1,z,side,held)
					|| !outputSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous)) return false;
			if(Protection.cantInteract(player,held,x,y+1,z,side)
					|| !outputSwitchValid(world,player,container,held,snapshot,x,y,z,side,previous)) return false;
			autoOutputDisabled=!previous; markDirty(); syncAppearance(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { updating=false; }
	}
	private boolean outputSwitchValid(net.minecraft.world.World world,EntityPlayer player,Object container,ItemStack held,ItemStack snapshot,
			int x,int y,int z,int side,boolean previous)
	{
		return worldObj==world && !world.isRemote && player.worldObj==world && player.openContainer==container
				&& player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot)
				&& xCoord==x && yCoord==y && zCoord==z && facing==side && autoOutputDisabled==previous
				&& isUseableByPlayer(player) && hasIntactStructure() && isFullCloche();
	}
	public int getFacing() { return facing; }
	public boolean hasOwner() { return owner.hasOwner(); }
	public void setOwner(EntityPlayer player) { if (player==null || owner.hasOwner() || checkingGuiInventory || checkingGuiAccess || dismantling || !canModifyInventory()) return; owner.setRealPlayer(player); markDirty(); }
	public void setFacing(int side) { if (canModifyInventory() && side >= 2 && side <= 5) { facing = side; markDirty(); } }
	public int getProgress() { return progress; }
	/** Client-side interpolation is visual only and never writes paid progress. */
	public float getVisualProgress(float partialTicks) { return visual.frame(partialTicks); }
	public int getFertilizerTicks() { return fertilizerTicks; }
	public int getFertilizerCapacity() { return fertilizerCapacity; }
	public void setClientFertilizerCapacity(int value)
	{
		if (!canModifyInventory()) return;
		fertilizerCapacity=GardenClocheLogic.doseDuration(value);
		fertilizerTicks=Math.min(fertilizerTicks,fertilizerCapacity);
	}
	public void setClientFertilizerTicks(int value) { if (!canModifyInventory()) return; fertilizerTicks = Math.max(0, Math.min(fertilizerCapacity, value)); }
	public boolean hasValidPlant() { return harvest() != null; }
	public int getWater() { return water.getFluidAmount(); }
	/** Display snapshot: filling is available only through IFluidHandler. */
	public FluidTank getWaterTank()
	{
		FluidTank copy=new FluidTank(4000);
		if (water.getFluid()!=null) copy.setFluid(water.getFluid().copy());
		return copy;
	}
	public int getEnergy() { return energy.getEnergyStored(); }
	public void setClientProgress(int value) { if (!canModifyInventory()) return; progress = Math.max(0, Math.min(MAX_PROGRESS, value)); }
	public void setClientEnergy(int value) { if (canModifyInventory()) energy.setEnergyStored(value); }
	/** Container progress carries only the amount; the TE description carries fluid type and NBT. */
	public void setClientWater(int value)
	{
		if (!canModifyInventory()) return;
		if (value <= 0) water.setFluid(null);
		else if (water.getFluid() != null)
		{
			FluidStack current = water.getFluid().copy(); current.amount = Math.min(4000, value); water.setFluid(current);
		}
	}

	private static boolean isSeed(ItemStack stack, net.minecraft.block.Block block)
	{
		return stack != null && stack.getItem() == Item.getItemFromBlock(block);
	}

	private ItemStack[] harvest() { return harvestFor(inventory[1], inventory[0]); }
	/** Same lookup as the machine, also used by the client recipe viewer. */
	public static ItemStack[] harvestFor(ItemStack seed, ItemStack soil)
	{
		ItemStack[] builtin = builtinHarvest(seed, soil);
		if (builtin != null) return builtin;
		GardenClocheRecipe extra = GardenClocheRecipe.find(seed, soil);
		return extra == null ? null : extra.getOutputs();
	}
	public static ItemStack[] builtinHarvest(ItemStack seed, ItemStack soil)
	{
		if (soil == null || soil.stackSize <= 0 || seed == null || seed.stackSize <= 0 || seed.getItemDamage()!=0
				|| GardenClocheRecipe.isBuiltinExcluded(seed,soil)) return null;
		Item item = seed.getItem();
		if (GardenClocheSoil.dirt(soil))
		{
			if (item == Items.wheat_seeds) return new ItemStack[]{new ItemStack(Items.wheat, 2), new ItemStack(Items.wheat_seeds, 1)};
			if (item == Items.carrot) return new ItemStack[]{new ItemStack(Items.carrot, 2)};
			if (item == Items.potato) return new ItemStack[]{new ItemStack(Items.potato, 2)};
			if (item == IEContent.itemSeeds) return new ItemStack[]{new ItemStack(IEContent.itemMaterial, 4, 3), new ItemStack(IEContent.itemSeeds, 2)};
			if (item == Items.pumpkin_seeds) return new ItemStack[]{new ItemStack(Blocks.pumpkin, 1)};
			if (item == Items.melon_seeds) return new ItemStack[]{new ItemStack(Blocks.melon_block, 1)};
		}
		if (GardenClocheSoil.soulSand(soil) && item == Items.nether_wart) return new ItemStack[]{new ItemStack(Items.nether_wart, 2)};
		if (GardenClocheSoil.sand(soil))
		{
			if (item == Items.reeds) return new ItemStack[]{new ItemStack(Items.reeds, 2)};
			if (isSeed(seed, Blocks.cactus)) return new ItemStack[]{new ItemStack(Blocks.cactus, 2)};
		}
		if (GardenClocheSoil.mushrooms(soil))
		{
			if (isSeed(seed, Blocks.red_mushroom)) return new ItemStack[]{new ItemStack(Blocks.red_mushroom, 2)};
			if (isSeed(seed, Blocks.brown_mushroom)) return new ItemStack[]{new ItemStack(Blocks.brown_mushroom, 2)};
		}
		return null;
	}

	private static final ClocheOutputPlanner.StackOps<ItemStack> STACK_OPS = new ClocheOutputPlanner.StackOps<ItemStack>()
	{
		public ItemStack copy(ItemStack stack) { return stack.copy(); }
		public boolean matches(ItemStack a, ItemStack b) { return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b); }
		public int size(ItemStack stack) { return stack.stackSize; }
		public int limit(ItemStack stack) { return Math.min(64, stack.getMaxStackSize()); }
		public void add(ItemStack stack, int amount) { stack.stackSize += amount; }
		public void setSize(ItemStack stack, int size) { stack.stackSize = size; }
	};
	private List<ItemStack> planOutput(List<ItemStack> results)
	{
		List<ItemStack> slots = new ArrayList<ItemStack>();
		for (int slot = 3; slot < 7; slot++) slots.add(inventory[slot]);
		return ClocheOutputPlanner.plan(slots, results, STACK_OPS);
	}
	private void syncAppearance()
	{
		if (worldObj != null && !worldObj.isRemote && isFullCloche()) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	/** Push towards the back without loading chunks or duplicating on receiver callbacks. */
	private void exportOutput()
	{
		if (transferringOutput || autoOutputDisabled || !isFullCloche() || !owner.hasOwner() || worldObj.getTotalWorldTime() % 8 != 0) return;
		final ForgeDirection back = ForgeDirection.getOrientation(facing).getOpposite();
		final int px=xCoord, py=yCoord+1, pz=zCoord;
		long targetX=(long)px+back.offsetX,targetZ=(long)pz+back.offsetZ;
		if(targetX<Integer.MIN_VALUE || targetX>Integer.MAX_VALUE || targetZ<Integer.MIN_VALUE || targetZ>Integer.MAX_VALUE) return;
		final int x=(int)targetX, y=py, z=(int)targetZ;
		if (!worldObj.blockExists(x, y, z)) return;
		final TileEntity target = worldObj.getTileEntity(x, y, z);
		if (!(target instanceof IInventory) || target == this) return;
		final net.minecraft.world.World outputWorld=worldObj; final int cx=xCoord,cy=yCoord,cz=zCoord,initialFacing=facing;
		transferringOutput = true;
		try
		{
			for (int i=3; i<7; i++)
			{
				final int slot=i;
				AutoWorkbenchItemOutput.transfer(new AutoWorkbenchItemOutput.Source()
				{
					public ItemStack peek() { return inventory[slot]; }
					public boolean allowed(ItemStack stack)
					{
						if(!validOutputTarget(outputWorld,target,cx,cy,cz,initialFacing,x,y,z)) return false;
						if(!owner.canInteract(stack.copy(),px,py,pz,back.ordinal())
								|| !validOutputTarget(outputWorld,target,cx,cy,cz,initialFacing,x,y,z)) return false;
						return owner.canInteract(stack.copy(),x,y,z,back.getOpposite().ordinal())
								&& validOutputTarget(outputWorld,target,cx,cy,cz,initialFacing,x,y,z);
					}
					public boolean reserve(ItemStack expected,int count)
					{
						if (!allowed(expected)) return false;
						ItemStack actual=inventory[slot];
						if (count<=0 || actual==null || actual.stackSize!=expected.stackSize || count>actual.stackSize
								|| !actual.isItemEqual(expected) || !ItemStack.areItemStackTagsEqual(actual,expected)) return false;
						actual.stackSize-=count; if(actual.stackSize==0) inventory[slot]=null;
						markDirty(); return true;
					}
				},(IInventory)target,back.getOpposite().ordinal(),16);
			}
		}
		finally { transferringOutput=false; }
	}
	private boolean validOutputTarget(net.minecraft.world.World world,TileEntity target,int cx,int cy,int cz,int expectedFacing,int x,int y,int z)
	{
		return worldObj==world && !world.isRemote && xCoord==cx && yCoord==cy && zCoord==cz && facing==expectedFacing
				&& !autoOutputDisabled && owner.hasOwner() && hasIntactStructure() && world.blockExists(x,y,z) && world.getTileEntity(x,y,z)==target;
	}
	/** Do not grow or export when a linked part is absent or its chunk is unloaded. */
	public boolean hasIntactStructure()
	{
		if (worldObj == null || !worldObj.blockExists(xCoord, yCoord, zCoord) || worldObj.getTileEntity(xCoord, yCoord, zCoord) != this) return false;
		return GardenClocheIntegrity.isIntact(getBlockMetadata(), yCoord, worldObj.getActualHeight(), new GardenClocheIntegrity.PartProbe()
		{
			public boolean isPart(int offset, int meta)
			{
				int y = yCoord + offset;
				return worldObj.blockExists(xCoord, y, zCoord) && worldObj.getBlock(xCoord, y, zCoord) == IEContent.blockGardenCloche
						&& worldObj.getBlockMetadata(xCoord, y, zCoord) == meta
						&& worldObj.getTileEntity(xCoord, y, zCoord) instanceof TileEntityGardenCloche;
			}
		});
	}
	@Override
	public void updateEntity()
	{
		if (worldObj == null || isDummy()) return;
		if (worldObj.isRemote)
		{
			visual.tickClient();
			if (isFullCloche() && visual.isActive() && worldObj.rand.nextInt(8)==0)
				worldObj.spawnParticle("reddust",xCoord+.5,yCoord+2.6875,zCoord+.5,.55,.1,.1);
			return;
		}
		if (updating || transferringOutput) return;
		updating=true;
		boolean active=false, visualStem=false, completed=false, newDose=false;
		float visualMultiplier=1f;
		int visualSpeed=100, visualDivisor=visual.getDivisor();
		try
		{
		if (!hasIntactStructure()) return;
		// A receiver may write and then throw; the output helper keeps the reservation.
		try { exportOutput(); } catch (RuntimeException failedTransfer) { return; }
		// A receiver may have removed the cloche or unloaded its chunk while accepting items.
		if (!hasIntactStructure()) return;
		if (redstoneBlocksWork()) return;
		GardenClocheInventorySnapshot snapshot=GardenClocheInventorySnapshot.capture(inventory);
		if (snapshot==null) { progress=0; progressRemainder=0; progressKey=null; markDirty(); syncAppearance(); return; }
		int energyBefore=energy.getEnergyStored(), doseBefore=fertilizerTicks, capacityBefore=fertilizerCapacity;
		float doseMultiplierBefore=fertilizerMultiplier;
		FluidStack tankBefore=water.getFluid()==null ? null : water.getFluid().copy();
		ItemStack[] results = harvest();
		if (results == null)
		{
			if (progress != 0 || progressRemainder!=0 || progressKey!=null) { progress = 0; progressRemainder=0; progressKey=null; markDirty(); syncAppearance(); }
			return;
		}
		boolean builtin=builtinHarvest(inventory[1],inventory[0])!=null;
		boolean stem = GardenClocheCropSelection.builtinStem(inventory[1], builtin);
		GardenClocheRecipe crop=GardenClocheCropSelection.additional(inventory[1],inventory[0],builtin);
		int cropSpeed=crop==null ? 100 : crop.getGrowthPercent();
		int cropReset=crop==null ? 0 : crop.getResetPercent();
		int cropDivisor=crop==null ? 1 : crop.getGrowthDivisor();
		boolean fertilizerEffective=crop==null || crop.isFertilizerEffective();
		visualDivisor=cropDivisor;
		NBTTagCompound currentKey=GardenClocheProgressKey.create(inventory[1],inventory[0],results,stem,cropSpeed,cropReset,cropDivisor,fertilizerEffective);
		if (currentKey==null) { if (progress!=0 || progressRemainder!=0 || progressKey!=null) { progress=0; progressRemainder=0; progressKey=null; markDirty(); syncAppearance(); } return; }
		if (!GardenClocheProgressKey.same(progressKey,currentKey))
		{
			boolean hadProgress=progress!=0 || progressRemainder!=0;
			progress=0; progressRemainder=0; progressKey=currentKey;
			if (hadProgress) { markDirty(); syncAppearance(); }
		}
		int energyCost = GardenClocheLogic.energyCost(Config.getInt("cloche_consumption"));
		int fluidCost = GardenClocheLogic.fluidCost(Config.getInt("cloche_fluid"));
		int nextCapacity=GardenClocheLogic.doseDuration(Config.getInt("cloche_duration"));
		int fluidPercent=Config.getInt("cloche_fluid_fertilizer_percent"), solidPercent=Config.getInt("cloche_solid_fertilizer_percent");
		if (energy.extractEnergy(energyCost, true) != energyCost) return;
		FluidStack nutrient = water.getFluid();
		float liquidMultiplier = nutrient == null ? 0f : GardenClocheFluidFertilizer.findMultiplier(nutrient.getFluid());
		if (fertilizerTicks <= 0 && (water.getFluidAmount() < fluidCost || liquidMultiplier <= 0f)) return;
		float solidMultiplier = fertilizerMultiplier(inventory[2]);
		float multiplier = fertilizerTicks > 0 ? fertilizerMultiplier : GardenClocheLogic.doseMultiplier(liquidMultiplier,solidMultiplier,
				fluidPercent,solidPercent);
		int growthSpeed=GardenClocheLogic.combinedGrowthPercent(Config.getInt("cloche_growth_percent"),cropSpeed);
		float effectiveMultiplier=fertilizerEffective ? multiplier : 1f;
		long nextScaled=GardenClocheLogic.growDivided(progress,progressRemainder,stem,effectiveMultiplier,growthSpeed,MAX_PROGRESS,cropDivisor);
		int nextProgress=(int)(nextScaled/cropDivisor), nextRemainder=(int)(nextScaled%cropDivisor);
		visualStem=stem; visualMultiplier=effectiveMultiplier; visualSpeed=growthSpeed;
		List<ItemStack> products=new ArrayList<ItemStack>();
		if (nextProgress >= MAX_PROGRESS) products.addAll(Arrays.asList(results));
		if (fertilizerTicks<=0 && solidMultiplier>0)
		{
			// Resolve on copies; the single container joins the same atomic output plan as the harvest.
			ItemStack[][] remainder=MixerRemainderResolver.resolveBounded(new ItemStack[]{inventory[2]},new int[]{1},1);
			if (remainder==null) return;
			if (remainder[0][0]!=null) products.add(remainder[0][0]);
		}
		List<ItemStack> planned=products.isEmpty() ? null : planOutput(products);
		if (!products.isEmpty() && planned==null) return;
		// Complete all callback-bearing work before the final live-state comparison.
		ItemStack[] verify=harvest();
		boolean verifyBuiltin=builtinHarvest(inventory[1],inventory[0])!=null;
		boolean verifyStem=GardenClocheCropSelection.builtinStem(inventory[1],verifyBuiltin);
		GardenClocheRecipe verifyCrop=GardenClocheCropSelection.additional(inventory[1],inventory[0],verifyBuiltin);
		NBTTagCompound verifyKey=GardenClocheProgressKey.create(inventory[1],inventory[0],verify,verifyStem,
				verifyCrop==null ? 100 : verifyCrop.getGrowthPercent(),verifyCrop==null ? 0 : verifyCrop.getResetPercent(),verifyCrop==null ? 1 : verifyCrop.getGrowthDivisor(),verifyCrop==null || verifyCrop.isFertilizerEffective());
		// Registries and config may be changed reentrantly by the container callback.
		boolean settingsUnchanged=energyCost==GardenClocheLogic.energyCost(Config.getInt("cloche_consumption"))
				&& growthSpeed==GardenClocheLogic.combinedGrowthPercent(Config.getInt("cloche_growth_percent"),cropSpeed);
		if(doseBefore<=0)
		{
			FluidStack currentFluid=water.getFluid();
			float currentLiquid=currentFluid==null ? 0f : GardenClocheFluidFertilizer.findMultiplier(currentFluid.getFluid());
			settingsUnchanged &= fluidCost==GardenClocheLogic.fluidCost(Config.getInt("cloche_fluid"))
					&& nextCapacity==GardenClocheLogic.doseDuration(Config.getInt("cloche_duration"))
					&& Float.compare(liquidMultiplier,currentLiquid)==0
					&& Float.compare(solidMultiplier,fertilizerMultiplier(inventory[2]))==0
					&& Float.compare(multiplier,GardenClocheLogic.doseMultiplier(currentLiquid,solidMultiplier,
							Config.getInt("cloche_fluid_fertilizer_percent"),Config.getInt("cloche_solid_fertilizer_percent")))==0;
		}
		boolean intact=hasIntactStructure() && !redstoneBlocksWork();
		boolean inventoryUnchanged=snapshot.unchanged(inventory);
		FluidStack tankNow=water.getFluid();
		boolean tankUnchanged=tankBefore==null ? tankNow==null : tankNow!=null && tankBefore.amount==tankNow.amount && tankBefore.isFluidEqual(tankNow);
		if (!inventoryUnchanged || energy.getEnergyStored()!=energyBefore || fertilizerTicks!=doseBefore
				|| fertilizerCapacity!=capacityBefore || Float.compare(fertilizerMultiplier,doseMultiplierBefore)!=0 || !tankUnchanged
				|| !GardenClocheProgressKey.same(currentKey,verifyKey) || !settingsUnchanged || !intact)
		{
			progress=0; progressRemainder=0; progressKey=null; markDirty(); syncAppearance(); return;
		}
		if (fertilizerTicks <= 0)
		{
			water.drain(fluidCost, true);
			newDose=true;
			fertilizerCapacity = nextCapacity;
			fertilizerTicks = fertilizerCapacity;
			fertilizerMultiplier = multiplier;
			if (solidMultiplier > 0 && --inventory[2].stackSize <= 0) inventory[2] = null;
		}
		energy.extractEnergy(energyCost, false);
		active=true;
		fertilizerTicks--;
		progress = nextProgress; progressRemainder=nextRemainder;
		if (planned != null)
			for (int i = 0; i < planned.size(); i++) inventory[3+i] = planned.get(i);
		if (nextProgress >= MAX_PROGRESS)
		{
			completed=true;
			progress = stem ? MAX_PROGRESS / 2 : MAX_PROGRESS * cropReset / 100;
			progressRemainder=0;
		}
		markDirty();
		}
		catch (RuntimeException failedCallback)
		{
			// Third-party callbacks cannot be rolled back; never award stale progress.
			progress=0; progressRemainder=0; progressKey=null; active=false; markDirty();
		}
		finally
		{
			try
			{
				boolean changed=visual.updateServer(active,progress,visualStem,visualMultiplier,visualSpeed,visualDivisor,progressRemainder);
				if (changed || completed || newDose || (active && worldObj!=null && worldObj.getTotalWorldTime() % 20 == 0)) syncAppearance();
			}
			finally { updating=false; }
		}
	}

	private void checkNbtLoadAllowed()
	{
		if (!canModifyInventory()) throw new IllegalStateException("Garden cloche is busy");
	}
	@Override public void readFromNBT(NBTTagCompound nbt)
	{
		checkNbtLoadAllowed();
		super.readFromNBT(nbt);
	}
	@Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		checkNbtLoadAllowed();
		energy.readFromNBT(nbt);
		if (!descPacket) owner.readFromNBT(nbt.getCompoundTag("clocheOwner"));
		redstoneInverted=nbt.getBoolean("clocheRedstoneInverted");
		autoOutputDisabled=nbt.getBoolean("clocheAutoOutputDisabled");
		int savedFacing = nbt.getInteger("facing");
		facing = savedFacing >= 2 && savedFacing <= 5 ? savedFacing : 2;
		water.readFromNBT(nbt.getCompoundTag("water"));
		inventory = Utils.readInventory(nbt.getTagList("inventory", 10), 7);
		int savedProgress = nbt.getInteger("progress");
		if (!nbt.hasKey("progressScale")) savedProgress = Math.max(0, Math.min(200, savedProgress)) * MAX_PROGRESS / 200;
		progress = Math.max(0, Math.min(MAX_PROGRESS, savedProgress));
		progressRemainder=nbt.hasKey("clocheProgressRemainder") ? Math.max(0,Math.min(999,nbt.getInteger("clocheProgressRemainder"))) : 0;
		if (!descPacket) progressKey=nbt.hasKey("clocheProgressKey",10) ? (NBTTagCompound)nbt.getCompoundTag("clocheProgressKey").copy() : null;
		fertilizerCapacity=nbt.hasKey("fertilizerCapacity") ? GardenClocheLogic.doseDuration(nbt.getInteger("fertilizerCapacity")) : FERTILIZER_DURATION;
		fertilizerTicks = Math.max(0, Math.min(fertilizerCapacity, nbt.getInteger("fertilizerTicks")));
		float savedMultiplier = nbt.hasKey("fertilizerMultiplier") ? nbt.getFloat("fertilizerMultiplier") : (nbt.getBoolean("fertilizerBoost") ? 1.25f : 1f);
		fertilizerMultiplier = Float.isNaN(savedMultiplier) || Float.isInfinite(savedMultiplier) ? 1f : Math.max(.25f, Math.min(4f, savedMultiplier));
		if (descPacket) visual.read(nbt.getBoolean("clocheVisualActive"),progress,nbt.getBoolean("clocheVisualStem"),nbt.getFloat("clocheVisualMultiplier"),nbt.hasKey("clocheVisualSpeed") ? nbt.getInteger("clocheVisualSpeed") : 100,nbt.hasKey("clocheVisualDivisor") ? nbt.getInteger("clocheVisualDivisor") : 1,progressRemainder);
		else visual.read(false,progress,false,1f);
	}
	@Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		energy.writeToNBT(nbt);
		nbt.setInteger("facing", facing);
		nbt.setBoolean("clocheRedstoneInverted",redstoneInverted);
		nbt.setBoolean("clocheAutoOutputDisabled",autoOutputDisabled);
		if (!descPacket) { NBTTagCompound ownerTag = new NBTTagCompound(); owner.writeToNBT(ownerTag); nbt.setTag("clocheOwner", ownerTag); }
		NBTTagCompound tank = new NBTTagCompound(); water.writeToNBT(tank); nbt.setTag("water", tank);
		nbt.setTag("inventory", Utils.writeInventory(inventory));
		nbt.setInteger("progress", progress);
		nbt.setInteger("progressScale", MAX_PROGRESS);
		if(progressRemainder>0) nbt.setInteger("clocheProgressRemainder",progressRemainder); else nbt.removeTag("clocheProgressRemainder");
		if (!descPacket && (progress>0 || progressRemainder>0) && progressKey!=null) nbt.setTag("clocheProgressKey",progressKey.copy());
		else nbt.removeTag("clocheProgressKey");
		nbt.setInteger("fertilizerCapacity", fertilizerCapacity);
		nbt.setInteger("fertilizerTicks", fertilizerTicks);
		nbt.setFloat("fertilizerMultiplier", fertilizerMultiplier);
		if (descPacket)
		{
			nbt.setBoolean("clocheVisualActive",visual.isActive());
			nbt.setBoolean("clocheVisualStem",visual.isStem());
			nbt.setFloat("clocheVisualMultiplier",visual.getMultiplier());
			nbt.setInteger("clocheVisualSpeed",visual.getSpeedPercent());
			nbt.setInteger("clocheVisualDivisor",visual.getDivisor());
		}
		else
		{
			nbt.removeTag("clocheVisualActive"); nbt.removeTag("clocheVisualStem"); nbt.removeTag("clocheVisualMultiplier"); nbt.removeTag("clocheVisualSpeed"); nbt.removeTag("clocheVisualDivisor");
		}
	}
	@Override public int getSizeInventory() { return isDummy() ? (outputMaster()!=null ? 7 : 0) : inventory.length; }
	public boolean canModifyInventory() { return !updating && !transferringOutput; }
	/** Resolve only a fully loaded middle segment belonging to an intact modern cloche. */
	private TileEntityGardenCloche outputMaster()
	{
		if (worldObj==null || getBlockMetadata()!=1 || yCoord<=0 || !worldObj.blockExists(xCoord,yCoord-1,zCoord)) return null;
		TileEntity candidate=worldObj.getTileEntity(xCoord,yCoord-1,zCoord);
		if (!(candidate instanceof TileEntityGardenCloche)) return null;
		TileEntityGardenCloche base=(TileEntityGardenCloche)candidate;
		return base.isFullCloche() && base.hasIntactStructure() ? base : null;
	}
	@Override public ItemStack getStackInSlot(int slot)
	{
		if (isDummy())
		{
			TileEntityGardenCloche base=outputMaster();
			ItemStack exposed=base!=null && slot>=3 && slot<7 ? base.getStackInSlot(slot) : null;
			try { return exposed==null ? null : exposed.copy(); } catch (RuntimeException failed) { return null; }
		}
		ItemStack stack=slot>=0 && slot<inventory.length ? inventory[slot] : null;
		if (stack==null || canModifyInventory()) return stack;
		try { return stack.copy(); } catch (RuntimeException failed) { return null; }
	}
	@Override public ItemStack decrStackSize(int slot, int amount)
	{
		if (isDummy())
		{
			TileEntityGardenCloche base=outputMaster();
			return base!=null && slot>=3 && slot<7 ? base.decrStackSize(slot,amount) : null;
		}
		if (!canModifyInventory()) return null;
		ItemStack stack = getStackInSlot(slot);
		if (stack == null || amount <= 0) return null;
		ItemStack removed;
		if (stack.stackSize <= amount) { removed = stack; inventory[slot] = null; }
		else { removed = stack.splitStack(amount); }
		if (slot == 0 || slot == 1) { progress = 0; progressRemainder=0; progressKey=null; visual.updateServer(false,0,false,1f); syncAppearance(); }
		markDirty(); return removed;
	}
	@Override public ItemStack getStackInSlotOnClosing(int slot)
	{
		// Breaking a segment must never drop the controller's inventory twice.
		if (isDummy() || !canModifyInventory()) return null;
		ItemStack stack = getStackInSlot(slot);
		if (stack != null)
		{
			inventory[slot] = null;
			if (slot == 0 || slot == 1) { progress = 0; progressRemainder=0; progressKey=null; visual.updateServer(false,0,false,1f); syncAppearance(); }
			markDirty();
		}
		return stack;
	}
	/** Guard callback-bearing copies before writing an extraction-only proxy update. */
	private void reduceOutputFromProxy(int slot,ItemStack requested)
	{
		if (!canModifyInventory() || slot<3 || slot>=7) return;
		updating=true;
		try
		{
			ItemStack actual=inventory[slot];
			if (actual==null || actual.stackSize<=0) return;
			ItemStack before=actual.copy(), replacement=null;
			if (requested!=null && requested.stackSize!=0)
			{
				if (requested.stackSize<0 || requested.stackSize>before.stackSize || !before.isItemEqual(requested)
						|| !ItemStack.areItemStackTagsEqual(before,requested)) return;
				replacement=requested.copy();
				if (!ItemStack.areItemStacksEqual(replacement,requested)) return;
			}
			if (!hasIntactStructure() || !ItemStack.areItemStacksEqual(before,inventory[slot])) return;
			inventory[slot]=replacement; markDirty();
		}
		catch (RuntimeException failedCallback) { /* no unverified proxy update */ }
		finally { updating=false; }
	}
	@Override public void setInventorySlotContents(int slot, ItemStack stack)
	{
		if (isDummy())
		{
			// Legacy pipes may extract by writing a reduced stack instead of decrStackSize.
			// Only reductions of the exact existing output are accepted; insertion is never allowed.
			TileEntityGardenCloche base=outputMaster();
			if (base!=null) base.reduceOutputFromProxy(slot,stack);
			return;
		}
		if (!canModifyInventory() || slot < 0 || slot >= inventory.length) return;
		boolean plantChanged = (slot == 0 || slot == 1) && !ItemStack.areItemStacksEqual(inventory[slot], stack);
		if (plantChanged) { progress = 0; progressRemainder=0; progressKey=null; visual.updateServer(false,0,false,1f); }
		inventory[slot] = stack;
		if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
		markDirty();
		if (plantChanged) syncAppearance();
	}
	@Override public String getInventoryName() { return "container.ImmersiveEngineering.gardenCloche"; }
	@Override public boolean hasCustomInventoryName() { return false; }
	@Override public int getInventoryStackLimit() { return 64; }
	@Override public boolean isUseableByPlayer(EntityPlayer player)
	{
		return player != null && worldObj != null && player.worldObj == worldObj && !isDummy()
				&& worldObj.blockExists(xCoord, yCoord, zCoord) && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
				&& player.getDistanceSq(xCoord+.5, yCoord+.5, zCoord+.5) <= 64;
	}
	/** Only vanilla, untagged, single filled water containers are accepted. */
	public static boolean isManualWaterContainer(ItemStack held)
	{
		return held!=null && held.stackSize==1 && !held.hasTagCompound() && held.getItemDamage()==0
				&& (held.getItem()==Items.water_bucket || held.getItem()==Items.potionitem);
	}
	/** Only one untagged vanilla bucket or bottle can be filled by hand. */
	public static boolean isManualEmptyWaterContainer(ItemStack held)
	{
		return held!=null && held.stackSize==1 && !held.hasTagCompound() && held.getItemDamage()==0
				&& (held.getItem()==Items.bucket || held.getItem()==Items.glass_bottle);
	}
	private boolean sameTank(FluidStack snapshot)
	{
		FluidStack now=water.getFluid();
		return snapshot==null ? now==null : now!=null && now.amount==snapshot.amount && now.isFluidEqual(snapshot);
	}
	private boolean manualAccess(EntityPlayer player,net.minecraft.world.World world,int x,int y,int z,int clickedY,int side)
	{
		return worldObj==world && xCoord==x && yCoord==y && zCoord==z && player!=null && player.worldObj==world
				&& clickedY>=y && (long)clickedY<=((long)y+(isFullCloche()?2:0)) && side>=0 && side<6
				&& canAccessContainer(player) && world.blockExists(x,clickedY,z)
				&& world.getBlock(x,clickedY,z)==IEContent.blockGardenCloche
				&& player.canPlayerEdit(x,clickedY,z,side,player.getHeldItem())
				&& !Protection.cantInteract(player,player.getHeldItem(),x,clickedY,z,side)
				&& worldObj==world && xCoord==x && yCoord==y && zCoord==z && isUseableByPlayer(player) && hasIntactStructure();
	}
	/** Reserve the held container before filling; callback failures may lose water, never duplicate it. */
	public boolean fillHeldWater(EntityPlayer player,int clickedY,int side)
	{
		if(worldObj==null || worldObj.isRemote || player==null || !canModifyInventory())return false;
		final net.minecraft.world.World world=worldObj;final int x=xCoord,y=yCoord,z=zCoord;
		updating=true;
		try
		{
			int slot=player.inventory.currentItem;
			if(slot<0 || slot>=9)return false;
			ItemStack held=player.getHeldItem();
			if(!isManualWaterContainer(held))return false;
			ItemStack snapshot=held.copy();
			FluidStack tankBefore=water.getFluid()==null?null:water.getFluid().copy();
			int amount=held.getItem()==Items.water_bucket?1000:250;
			FluidStack incoming=new FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER,amount);
			if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot)
					|| !sameTank(tankBefore) || water.fill(incoming,false)!=amount)return false;
			ItemStack empty=new ItemStack(held.getItem()==Items.water_bucket?Items.bucket:Items.glass_bottle);
			ItemStack emptySnapshot=empty.copy();
			player.inventory.setInventorySlotContents(slot,empty);player.inventory.markDirty();
			if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=empty || !ItemStack.areItemStacksEqual(empty,emptySnapshot)
					|| !sameTank(tankBefore) || water.fill(incoming,false)!=amount)return false;
			if(water.fill(incoming,true)!=amount)return false;
			markDirty();world.markBlockForUpdate(x,y,z);return true;
		}
		catch(RuntimeException failure){return false;}
		finally{updating=false;}
	}
	/** Reserve only vanilla water before replacing the held empty container. */
	public boolean drainHeldWater(EntityPlayer player,int clickedY,int side)
	{
		if(worldObj==null || worldObj.isRemote || player==null || !canModifyInventory()) return false;
		final net.minecraft.world.World world=worldObj; final int x=xCoord,y=yCoord,z=zCoord;
		boolean reserved=false; updating=true;
		try
		{
			int slot=player.inventory.currentItem; ItemStack held=player.getHeldItem();
			if(slot<0 || slot>=9 || !isManualEmptyWaterContainer(held)) return false;
			ItemStack snapshot=held.copy();
			int amount=held.getItem()==Items.bucket?1000:250;
			FluidStack required=new FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER,amount);
			FluidStack before=water.getFluid()==null?null:water.getFluid().copy();
			if(before==null || !before.isFluidEqual(required) || before.amount<amount
					|| !manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || !sameTank(before)) return false;
			FluidStack available=water.drain(amount,false);
			if(available==null || available.amount!=amount || !available.isFluidEqual(required)) return false;
			FluidStack taken=water.drain(amount,true);
			if(taken==null || taken.amount!=amount || !taken.isFluidEqual(required)) return false;
			reserved=true;
			FluidStack after=water.getFluid()==null?null:water.getFluid().copy();
			if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || !sameTank(after)) return false;
			ItemStack result=new ItemStack(held.getItem()==Items.bucket?Items.water_bucket:Items.potionitem);
			player.inventory.setInventorySlotContents(slot,result); player.inventory.markDirty();
			return true;
		}
		catch(RuntimeException failure) { return false; }
		finally
		{
			try { if(reserved) { markDirty(); world.markBlockForUpdate(x,y,z); } }
			finally { updating=false; }
		}
	}
	/** Explicit dynamic-container transfer; all item callbacks receive detached copies. */
	public boolean transferHeldDynamicFluid(EntityPlayer player,int clickedY,int side,boolean intoCloche)
	{
		if(worldObj==null || worldObj.isRemote || player==null || !canModifyInventory()) return false;
		final net.minecraft.world.World world=worldObj; final int x=xCoord,y=yCoord,z=zCoord;
		boolean reserved=false; updating=true;
		try
		{
			int slot=player.inventory.currentItem;
			if(slot<0 || slot>=9 || !manualAccess(player,world,x,y,z,clickedY,side)) return false;
			ItemStack held=player.getHeldItem(); if(held==null || held.stackSize!=1) return false;
			ItemStack snapshot=held.copy(); FluidStack before=water.getFluid()==null?null:water.getFluid().copy();
			MixerDynamicFluidContainer.Transfer plan;
			if(intoCloche)
				plan=MixerDynamicFluidContainer.drain(snapshot,4000-water.getFluidAmount());
			else
				plan=MixerDynamicFluidContainer.fill(snapshot,before,4000);
			if(plan==null || GardenClocheFluidFertilizer.findMultiplier(plan.fluid.getFluid())<=0
					|| !manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || !sameTank(before)) return false;
			if(intoCloche)
			{
				if(water.fill(plan.fluid,false)!=plan.fluid.amount) return false;
				ItemStack result=plan.result.copy(), expected=result.copy();
				player.inventory.setInventorySlotContents(slot,result); player.inventory.markDirty();
				if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
						|| player.getHeldItem()!=result || !ItemStack.areItemStacksEqual(result,expected)
						|| !sameTank(before) || GardenClocheFluidFertilizer.findMultiplier(plan.fluid.getFluid())<=0
						|| water.fill(plan.fluid,false)!=plan.fluid.amount) return false;
				if(water.fill(plan.fluid,true)!=plan.fluid.amount) return false;
				reserved=true; return true;
			}
			FluidStack available=water.drain(plan.fluid.amount,false);
			if(available==null || available.amount!=plan.fluid.amount || !available.isFluidEqual(plan.fluid)) return false;
			FluidStack taken=water.drain(plan.fluid.amount,true);
			if(taken==null || taken.amount!=plan.fluid.amount || !taken.isFluidEqual(plan.fluid)) return false;
			reserved=true; FluidStack after=water.getFluid()==null?null:water.getFluid().copy();
			if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || !sameTank(after)
					|| GardenClocheFluidFertilizer.findMultiplier(plan.fluid.getFluid())<=0) return false;
			player.inventory.setInventorySlotContents(slot,plan.result.copy()); player.inventory.markDirty(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally
		{
			try { if(reserved) { markDirty(); world.markBlockForUpdate(x,y,z); } }
			finally { updating=false; }
		}
	}
	/** Choose a single extraction path before making any changes. */
	public boolean drainHeldContainer(EntityPlayer player,int clickedY,int side)
	{
		FluidStack current=water.getFluid();
		if(isManualEmptyWaterContainer(player==null?null:player.getHeldItem()) && current!=null
				&& current.isFluidEqual(new FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER,1)))
			return drainHeldWater(player,clickedY,side);
		return drainHeldRegisteredFluid(player,clickedY,side);
	}
	/** Reserve a registered fluid before replacing a single empty container. */
	public boolean drainHeldRegisteredFluid(EntityPlayer player,int clickedY,int side)
	{
		if(worldObj==null || worldObj.isRemote || player==null || !canModifyInventory()) return false;
		final net.minecraft.world.World world=worldObj; final int x=xCoord,y=yCoord,z=zCoord;
		boolean reserved=false; updating=true;
		try
		{
			int slot=player.inventory.currentItem;
			if(slot<0 || slot>=9 || !manualAccess(player,world,x,y,z,clickedY,side)) return false;
			ItemStack held=player.getHeldItem(); if(held==null) return false;
			ItemStack snapshot=held.copy(); FluidStack before=water.getFluid()==null?null:water.getFluid().copy();
			if(before==null) return false;
			GardenClocheManualNutrient.Transfer transfer=GardenClocheManualNutrient.resolveEmpty(snapshot,before);
			if(transfer==null || !manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || !sameTank(before)
					|| !GardenClocheManualNutrient.same(transfer,GardenClocheManualNutrient.resolveEmpty(snapshot,before))) return false;
			FluidStack available=water.drain(transfer.fluid.amount,false);
			if(available==null || available.amount!=transfer.fluid.amount || !available.isFluidEqual(transfer.fluid)) return false;
			FluidStack taken=water.drain(transfer.fluid.amount,true);
			if(taken==null || taken.amount!=transfer.fluid.amount || !taken.isFluidEqual(transfer.fluid)) return false;
			reserved=true; FluidStack after=water.getFluid()==null?null:water.getFluid().copy();
			if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || !sameTank(after)
					|| !GardenClocheManualNutrient.same(transfer,GardenClocheManualNutrient.resolveEmpty(snapshot,before))) return false;
			player.inventory.setInventorySlotContents(slot,transfer.filled.copy()); player.inventory.markDirty(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally
		{
			try { if(reserved) { markDirty(); world.markBlockForUpdate(x,y,z); } }
			finally { updating=false; }
		}
	}
	/** Accept a single statically registered nutrient container, never a dynamic drain callback. */
	public boolean fillHeldNutrient(EntityPlayer player,int clickedY,int side)
	{
		if(worldObj==null || worldObj.isRemote || player==null || !canModifyInventory()) return false;
		final net.minecraft.world.World world=worldObj; final int x=xCoord,y=yCoord,z=zCoord;
		updating=true;
		try
		{
			int slot=player.inventory.currentItem;
			if(slot<0 || slot>=9 || !manualAccess(player,world,x,y,z,clickedY,side)) return false;
			ItemStack held=player.getHeldItem();
			GardenClocheManualNutrient.Transfer transfer=GardenClocheManualNutrient.resolve(held);
			if(transfer==null) return false;
			ItemStack snapshot=held.copy(), empty=transfer.empty.copy(), emptySnapshot=empty.copy();
			FluidStack incoming=transfer.fluid.copy(), tankBefore=water.getFluid()==null?null:water.getFluid().copy();
			if(!manualAccess(player,world,x,y,z,clickedY,side) || player.inventory.currentItem!=slot
					|| player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot)
					|| !sameTank(tankBefore) || water.fill(incoming,false)!=incoming.amount) return false;
			player.inventory.setInventorySlotContents(slot,empty); player.inventory.markDirty();
			if(!manualAccess(player,world,x,y,z,clickedY,side)) return false;
			GardenClocheManualNutrient.Transfer again=GardenClocheManualNutrient.resolve(snapshot);
			if(player.inventory.currentItem!=slot
					|| player.getHeldItem()!=empty || !ItemStack.areItemStacksEqual(empty,emptySnapshot)
					|| again==null || again.fluid.amount!=incoming.amount || !again.fluid.isFluidEqual(incoming)
					|| !ItemStack.areItemStacksEqual(again.empty,emptySnapshot) || !sameTank(tankBefore)
					|| water.fill(incoming,false)!=incoming.amount) return false;
			if(water.fill(incoming,true)!=incoming.amount) return false;
			markDirty(); world.markBlockForUpdate(x,y,z); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { updating=false; }
	}
	/** Revalidate the player, structure and region while the container remains open. */
	private boolean guiAccessStateValid(EntityPlayer player,net.minecraft.world.World world,int x,int y,int z,int face,int slot,ItemStack held,ItemStack snapshot)
	{
		return worldObj==world && !world.isRemote && xCoord==x && yCoord==y && zCoord==z && facing==face
				&& player.worldObj==world && player.inventory.currentItem==slot && player.getHeldItem()==held
				&& ItemStack.areItemStacksEqual(held,snapshot) && isUseableByPlayer(player) && hasIntactStructure();
	}
	public boolean canAccessContainer(EntityPlayer player)
	{
		if (!isUseableByPlayer(player)) return false;
		if (worldObj.isRemote) return true;
		if(checkingGuiAccess)return false;checkingGuiAccess=true;
		try
		{
			net.minecraft.world.World world=worldObj;int x=xCoord,y=yCoord,z=zCoord,face=facing,slot=player.inventory.currentItem;
			ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();
			return guiAccessStateValid(player,world,x,y,z,face,slot,held,snapshot)
					&& player.canPlayerEdit(x,y,z,face,held) && guiAccessStateValid(player,world,x,y,z,face,slot,held,snapshot)
					&& !Protection.cantInteract(player,held,x,y,z,face) && guiAccessStateValid(player,world,x,y,z,face,slot,held,snapshot);
		}
		catch(RuntimeException failure){return false;}finally{checkingGuiAccess=false;}
	}
	/** Guard permission callbacks before exposing live inventory slots to a GUI. */
	public boolean canModifyInventoryForPlayer(EntityPlayer player)
	{
		if (checkingGuiInventory || !canModifyInventory()) return false;
		checkingGuiInventory=true;
		try
		{
			return canAccessContainer(player) && isUseableByPlayer(player) && canModifyInventory()
					&& (worldObj.isRemote || hasIntactStructure());
		}
		catch (RuntimeException ex) { return false; }
		finally { checkingGuiInventory=false; }
	}
	@Override public void openInventory() {}
	@Override public void closeInventory() {}
	/** Shared with NEI; returns zero for unregistered or invalid fertilizer. */
	public static float fertilizerMultiplier(ItemStack stack)
	{
		if (stack == null || stack.stackSize <= 0) return 0f;
		if (stack.getItem() == Items.dye && stack.getItemDamage() == 15) return 1.25f;
		return GardenClocheFertilizer.findMultiplier(stack);
	}
	@Override public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		if (!canModifyInventory() || isDummy() || stack == null || stack.stackSize <= 0 || stack.getItem() == null) return false;
		if (slot == 0) return GardenClocheSoil.builtin(stack) || GardenClocheRecipe.isSoil(stack);
		if (slot == 1) return GardenClocheRecipe.isSeed(stack) || (stack.getItemDamage()==0 && (stack.getItem() == Items.wheat_seeds || stack.getItem() == Items.carrot || stack.getItem() == Items.potato || stack.getItem() == IEContent.itemSeeds
				|| stack.getItem() == Items.pumpkin_seeds || stack.getItem() == Items.melon_seeds || stack.getItem() == Items.nether_wart || stack.getItem() == Items.reeds
				|| isSeed(stack, Blocks.cactus) || isSeed(stack, Blocks.red_mushroom) || isSeed(stack, Blocks.brown_mushroom)));
		if (slot == 2) return fertilizerMultiplier(stack) > 0;
		return false;
	}
	@Override public int[] getAccessibleSlotsFromSide(int side)
	{
		if (side<0 || side>5) return new int[0];
		if (isDummy())
		{
			TileEntityGardenCloche base=outputMaster();
			return base!=null && base.canModifyInventory() && GardenClochePorts.middleOutput(getBlockMetadata(),base.facing,side) ? OUTPUT.clone() : new int[0];
		}
		return !canModifyInventory() ? new int[0] : side == 0 ? OUTPUT.clone() : INPUT.clone();
	}
	@Override public boolean canInsertItem(int slot, ItemStack stack, int side) { return side > 0 && side <= 5 && isItemValidForSlot(slot, stack); }
	@Override public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		if (slot<3 || slot>=7) return false;
		if (!isDummy()) return canModifyInventory() && side==0;
		TileEntityGardenCloche base=outputMaster();
		return base!=null && base.canModifyInventory() && GardenClochePorts.middleOutput(getBlockMetadata(),base.facing,side);
	}
	@Override public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		if (isDummy() || !canModifyInventory()) return 0;
		int received = energy.receiveEnergy(Math.max(0, amount), simulate); if (!simulate && received > 0) markDirty(); return received;
	}
	@Override public int getEnergyStored(ForgeDirection from) { return getEnergy(); }
	@Override public int getMaxEnergyStored(ForgeDirection from) { return 16000; }
	@Override public boolean canConnectEnergy(ForgeDirection from) { return !isDummy(); }
	@Override public int fill(ForgeDirection from, FluidStack fluid, boolean doFill)
	{
		if (isDummy() || !canModifyInventory() || fluid == null || GardenClocheFluidFertilizer.findMultiplier(fluid.getFluid()) <= 0f || fluid.amount <= 0) return 0;
		int received = water.fill(fluid, doFill);
		if (doFill && received > 0)
		{
			markDirty();
			if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
		return received;
	}
	@Override public FluidStack drain(ForgeDirection from, FluidStack fluid, boolean doDrain) { return null; }
	@Override public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) { return null; }
	@Override public boolean canFill(ForgeDirection from, Fluid fluid) { return !isDummy() && canModifyInventory() && GardenClocheFluidFertilizer.findMultiplier(fluid) > 0f; }
	@Override public boolean canDrain(ForgeDirection from, Fluid fluid) { return false; }
	@Override public FluidTankInfo[] getTankInfo(ForgeDirection from) { return isDummy() ? new FluidTankInfo[0] : new FluidTankInfo[]{getWaterTank().getInfo()}; }
}
