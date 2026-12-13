package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchLayout;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.util.Utils;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/** 1.7.10 workbench controller, with a single sequential recipe process. */
public final class TileEntityAutoWorkbench extends TileEntityMultiblockPart implements ISidedInventory, IEnergyHandler
{
	public static final int MASTER = 13, INPUT_PORT = 9, OUTPUT_PORT = 14, ENERGY_PORT = 9, REDSTONE_PORT = 1;
	private static final int[] INPUTS = {1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16};
	private static final int[] OUTPUT = {17}, NONE = {};
	public int facing = 2;
	private int selectedRecipe = -1;
	private int clientProgress;
	private ItemStack[] inventory = new ItemStack[18];
	private final EnergyStorage energy = new EnergyStorage(32000, 256, 256);
	private final AutoWorkbenchProcess process = new AutoWorkbenchProcess();
	private final AutoWorkbenchVisualState visual = new AutoWorkbenchVisualState();
	private ItemStack visualItem,visualProduct;
	private ItemStack[] visualExtra=new ItemStack[0];
	private final Protection.TileOwner owner = new Protection.TileOwner(this);
	private boolean transferringOutput, updating, selectingRecipe, redstoneInverted, checkingGuiInventory, checkingGuiAccess, energyExport, autoOutputDisabled;
	private final GuardedManualCharge manualCharge = new GuardedManualCharge();
	/** Called only after formation has captured and checked all components. */
	public void setOwner(EntityPlayer player) { if(player==null || owner.hasOwner() || updating || selectingRecipe || transferringOutput || process.isTicking()
			|| manualCharge.isActive() || checkingGuiInventory || checkingGuiAccess) return; owner.setRealPlayer(player); markDirty(); }
	public boolean hasOwner() { TileEntityAutoWorkbench m=controller(); return m!=null && m.owner.hasOwner(); }
	private NBTTagCompound originalTileData;
	/** Saved component state is copied on input and output to prevent aliasing. */
	public void setOriginalTileData(NBTTagCompound data) { originalTileData=data==null ? null : (NBTTagCompound)data.copy(); }
	public NBTTagCompound getOriginalTileData() { return originalTileData==null ? null : (NBTTagCompound)originalTileData.copy(); }

	/** Position relative to the master, rather than the upper-front structure origin. */
	public static int[] partOffset(int position, int facing, boolean mirrored)
	{
		return AutoWorkbenchLayout.partOffset(position, facing, mirrored);
	}
	private TileEntityAutoWorkbench controller()
	{
		if (!formed || worldObj == null || facing < 2 || facing > 5 || pos < 0 || pos >= 18
				|| offset == null || !Arrays.equals(offset, partOffset(pos, facing, mirrored))) return null;
		long xx=(long)xCoord-offset[0],yy=(long)yCoord-offset[1],zz=(long)zCoord-offset[2];
		if(xx<Integer.MIN_VALUE || xx>Integer.MAX_VALUE || yy<Integer.MIN_VALUE || yy>Integer.MAX_VALUE || zz<Integer.MIN_VALUE || zz>Integer.MAX_VALUE) return null;
		int x=(int)xx,y=(int)yy,z=(int)zz;
		if (!worldObj.blockExists(x,y,z)) return null;
		TileEntity te = worldObj.getTileEntity(x,y,z);
		if (!(te instanceof TileEntityAutoWorkbench)) return null;
		TileEntityAutoWorkbench m = (TileEntityAutoWorkbench)te;
		return m.formed && m.pos == MASTER && m.facing == facing && m.mirrored == mirrored
				&& Arrays.equals(m.offset, new int[]{0,0,0}) ? m : null;
	}
	@Override public TileEntityAutoWorkbench master() { TileEntityAutoWorkbench m=controller(); return m==this ? null : m; }
	@Override public float[] getBlockBounds() { return new float[]{0,0,0,1,1,1}; }
	@Override public net.minecraft.util.AxisAlignedBB getRenderBoundingBox()
	{
		return net.minecraft.util.AxisAlignedBB.getBoundingBox(xCoord-2,yCoord-1,zCoord-2,xCoord+3,yCoord+2,zCoord+3);
	}
	// Restoration is handled by the all-parts dismantling transaction.
	@Override public ItemStack getOriginalBlock() { return null; }
	public boolean hasIntactStructure()
	{
		if (controller() != this) return false;
		for (int i=0; i<18; i++)
		{
			int[] d=partOffset(i,facing,mirrored);
			long xx=(long)xCoord+d[0],yy=(long)yCoord+d[1],zz=(long)zCoord+d[2];
			if(xx<Integer.MIN_VALUE || xx>Integer.MAX_VALUE || yy<Integer.MIN_VALUE || yy>Integer.MAX_VALUE || zz<Integer.MIN_VALUE || zz>Integer.MAX_VALUE) return false;
			int x=(int)xx,y=(int)yy,z=(int)zz;
			if (!worldObj.blockExists(x,y,z) || worldObj.getBlock(x,y,z)!=getBlockType()
					|| worldObj.getBlockMetadata(x,y,z)!=getBlockMetadata()) return false;
			TileEntity te=worldObj.getTileEntity(x,y,z);
			if (!(te instanceof TileEntityAutoWorkbench)) return false;
			TileEntityAutoWorkbench part=(TileEntityAutoWorkbench)te;
			if (!part.formed || part.pos!=i || part.facing!=facing || part.mirrored!=mirrored || !Arrays.equals(part.offset,d)) return false;
		}
		return true;
	}
	/** Only visual timing is synchronized; it is not stored with paid progress. */
	private void updateVisual(boolean active)
	{
		ItemStack[] items=process.getVisualItems();
		ItemStack next=items.length==0 ? null : items[0];
		ItemStack nextProduct=process.getVisualProduct();
		ItemStack[] extra=items.length<=1 ? new ItemStack[0] : Arrays.copyOfRange(items,1,items.length);
		boolean itemChanged=!ItemStack.areItemStacksEqual(visualItem,next) || !sameVisualItems(visualExtra,extra)
				|| !ItemStack.areItemStacksEqual(visualProduct,nextProduct);
		visualItem=next; visualExtra=extra; visualProduct=nextProduct;
		if (visual.updateServer(active,process.getProgress()) || itemChanged) worldObj.markBlockForUpdate(xCoord,yCoord,zCoord);
	}
	private static boolean sameVisualItems(ItemStack[] a,ItemStack[] b)
	{
		if(a.length!=b.length) return false;
		for(int i=0;i<a.length;i++) if(!ItemStack.areItemStacksEqual(a[i],b[i])) return false;
		return true;
	}
	/** At most one detached display item per used input slot. */
	public ItemStack[] getVisualItems()
	{
		try {
			if(visualItem==null) return new ItemStack[0];
			ItemStack[] result=new ItemStack[1+visualExtra.length]; result[0]=visualItem.copy();
			for(int i=0;i<visualExtra.length;i++) result[i+1]=visualExtra[i].copy(); return result;
		} catch(RuntimeException invalid) { return new ItemStack[0]; }
	}
	/** A detached, unsaved visual preview; it is not the output inventory. */
	public ItemStack getVisualProduct() { try { return visualProduct==null ? null : visualProduct.copy(); } catch(RuntimeException invalid) { return null; } }
	public float getVisualFrame(float partialTicks) { return visual.frame(partialTicks); }
	/** Render-only copy: changing it cannot mutate the inventory or process. */
	public ItemStack getVisualItem() { try { return visualItem==null ? null : visualItem.copy(); } catch (RuntimeException failed) { return null; } }
	@Override public void updateEntity()
	{
		if (worldObj == null) return;
		if (worldObj.isRemote) { if (formed && pos==MASTER) visual.tickClient(); return; }
		if (updating || selectingRecipe || transferringOutput || manualCharge.isActive() || process.isTicking() || controller()!=this) return;
		updating=true;
		try
		{
		if (!hasIntactStructure() || energyExport) { updateVisual(false); return; }
		// A target may write and then throw. Keep any reservation; never refund it.
		try { pushOutput(); } catch (RuntimeException failedTransfer) { updateVisual(false); return; }
		if (controller()!=this || !hasIntactStructure()) { updateVisual(false); return; }
		final int[] redstone=partOffset(REDSTONE_PORT,facing,mirrored);
		ItemStack[] inputs=Arrays.copyOfRange(inventory,1,17), out={inventory[17]};
		AutoWorkbenchProcess.Result result=AutoWorkbenchRecipeSelection.tick(process,inventory[0],selectedRecipe,inputs,out,energy,
				redstoneAllowsWork(xCoord+redstone[0],yCoord+redstone[1],zCoord+redstone[2]), new AutoWorkbenchProcess.Context() {
			public AutoWorkbenchCompletionGuard capture(ItemStack product,ItemStack[] in,ItemStack[] out,cofh.api.energy.IEnergyStorage power,int index)
			{ return AutoWorkbenchCompletionGuard.capture(inventory,in,out,product,power,index); }
			public boolean valid(AutoWorkbenchCompletionGuard guard,ItemStack product,ItemStack[] in,ItemStack[] out,cofh.api.energy.IEnergyStorage power,int index,int expectedEnergy)
			{
				int rx=xCoord+redstone[0], ry=yCoord+redstone[1], rz=zCoord+redstone[2];
				return worldObj!=null && !worldObj.isRemote && controller()==TileEntityAutoWorkbench.this
						&& worldObj.blockExists(xCoord,yCoord,zCoord) && worldObj.getTileEntity(xCoord,yCoord,zCoord)==TileEntityAutoWorkbench.this
						&& hasIntactStructure() && !transferringOutput && !manualCharge.isActive()
						&& redstoneAllowsWork(rx,ry,rz)
						&& guard!=null && guard.unchangedWithEnergy(inventory,in,out,product,power,selectedRecipe,expectedEnergy);
			}
		});
		if (result==AutoWorkbenchProcess.Result.COMPLETED)
		{
			System.arraycopy(inputs,0,inventory,1,16); inventory[17]=out[0];
		}
		updateVisual(result==AutoWorkbenchProcess.Result.PROGRESSED);
		if (result==AutoWorkbenchProcess.Result.COMPLETED) worldObj.markBlockForUpdate(xCoord,yCoord,zCoord);
		if (result==AutoWorkbenchProcess.Result.RESET || result==AutoWorkbenchProcess.Result.PROGRESSED || result==AutoWorkbenchProcess.Result.COMPLETED) markDirty();
		}
		finally { updating=false; }
	}
	/** Push one bounded stack towards the outside of the output port; never spawn leftovers. */
	private void pushOutput()
	{
		if(transferringOutput || autoOutputDisabled || process.isTicking() || !owner.hasOwner() || inventory[17]==null) return;
		int[] port=partOffset(OUTPUT_PORT,facing,mirrored);
		final int px=xCoord+port[0], py=yCoord+port[1], pz=zCoord+port[2];
		int direction=port[0]>0 ? 5 : port[0]<0 ? 4 : port[2]>0 ? 3 : 2;
		final ForgeDirection outward=ForgeDirection.getOrientation(direction);
		long targetX=(long)px+outward.offsetX,targetY=(long)py+outward.offsetY,targetZ=(long)pz+outward.offsetZ;
		if(targetX<Integer.MIN_VALUE || targetX>Integer.MAX_VALUE || targetY<Integer.MIN_VALUE || targetY>Integer.MAX_VALUE
				|| targetZ<Integer.MIN_VALUE || targetZ>Integer.MAX_VALUE) return;
		final int tx=(int)targetX,ty=(int)targetY,tz=(int)targetZ;
		if(!worldObj.blockExists(tx,ty,tz)) return;
		final TileEntity target=worldObj.getTileEntity(tx,ty,tz);
		if(!(target instanceof IInventory) || target instanceof TileEntityAutoWorkbench) return;
		final net.minecraft.world.World outputWorld=worldObj; final int cx=xCoord,cy=yCoord,cz=zCoord,initialFacing=facing; final boolean initialMirrored=mirrored;
		transferringOutput=true;
		try
		{
			AutoWorkbenchItemOutput.transfer(new AutoWorkbenchItemOutput.Source()
			{
				public ItemStack peek() { return inventory[17]; }
				public boolean allowed(ItemStack stack)
				{
					if(!validOutputTarget(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz)) return false;
					if(!owner.canInteract(stack.copy(),px,py,pz,outward.ordinal())
							|| !validOutputTarget(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz)) return false;
					return owner.canInteract(stack.copy(),tx,ty,tz,outward.getOpposite().ordinal())
							&& validOutputTarget(outputWorld,target,cx,cy,cz,initialFacing,initialMirrored,tx,ty,tz);
				}
				public boolean reserve(ItemStack expected,int count)
				{
					if (!allowed(expected)) return false;
					ItemStack actual=inventory[17];
					if(count<=0 || actual==null || actual.stackSize!=expected.stackSize || count>actual.stackSize
							|| !actual.isItemEqual(expected) || !ItemStack.areItemStackTagsEqual(actual,expected)) return false;
					actual.stackSize-=count; if(actual.stackSize==0) inventory[17]=null;
					markDirty(); return true;
				}
			},(IInventory)target,outward.getOpposite().ordinal(),16);
		}
		finally { transferringOutput=false; }
	}
	private boolean validOutputTarget(net.minecraft.world.World world,TileEntity target,int x,int y,int z,int expectedFacing,boolean expectedMirrored,int tx,int ty,int tz)
	{
		return worldObj==world && !world.isRemote && xCoord==x && yCoord==y && zCoord==z
				&& facing==expectedFacing && mirrored==expectedMirrored && owner.hasOwner() && hasIntactStructure()
				&& world.blockExists(tx,ty,tz) && world.getTileEntity(tx,ty,tz)==target;
	}
	public int getSelectedRecipe() { TileEntityAutoWorkbench m=controller(); return m==null ? -1 : m.selectedRecipe; }
	public int getProgress() { TileEntityAutoWorkbench m=controller(); return m==null ? 0 : m.worldObj.isRemote ? m.clientProgress : m.process.getProgress(); }
	public int getStoredEnergy() { TileEntityAutoWorkbench m=controller(); return m==null ? 0 : m.energy.getEnergyStored(); }
	/** Do not discard inventory, output, blueprint or stored RF during dismantling. */
	public boolean isEmptyForDismantling()
	{
		TileEntityAutoWorkbench m=controller();
		if(m==null || m.updating || m.selectingRecipe || m.transferringOutput || m.manualCharge.isActive() || m.process.isTicking() || m.energy.getEnergyStored()!=0) return false;
		for(ItemStack stack:m.inventory) if(stack!=null) return false;
		return true;
	}
	public void setClientProgress(int value) { TileEntityAutoWorkbench m=controller(); if(m!=null && m.worldObj.isRemote) m.clientProgress=Math.max(0,Math.min(AutoWorkbenchProcess.DURATION,value)); }
	public void setClientEnergy(int value) { TileEntityAutoWorkbench m=controller(); if(m!=null && m.worldObj.isRemote) m.energy.setEnergyStored(Math.max(0,Math.min(32000,value))); }
	public void setClientRecipe(int value) { TileEntityAutoWorkbench m=controller(); if(m!=null && m.worldObj.isRemote) m.selectedRecipe=Math.max(-1,value); }
	private BlueprintCraftingRecipe[] recipes()
	{
		TileEntityAutoWorkbench m=controller(); ItemStack blueprint=m==null ? null : m.inventory[0];
		if (blueprint==null || blueprint.stackSize!=1 || blueprint.getItem()!=IEContent.itemBlueprint || !(blueprint.getItem() instanceof ItemEngineersBlueprint)) return new BlueprintCraftingRecipe[0];
		String[] names=((ItemEngineersBlueprint)blueprint.getItem()).getSubNames(); int meta=blueprint.getItemDamage();
		return names==null || meta<0 || meta>=names.length || names[meta]==null ? new BlueprintCraftingRecipe[0] : BlueprintCraftingRecipe.findRecipes(names[meta]);
	}
	public int getRecipeCount() { return Math.min(32766,recipes().length); }
	public ItemStack getSelectedOutput()
	{
		BlueprintCraftingRecipe[] recipes=recipes(); int index=getSelectedRecipe();
		return index<0 || index>=recipes.length || recipes[index]==null || recipes[index].output==null ? null : recipes[index].output.copy();
	}
	public boolean cycleRecipe(EntityPlayer player, int direction)
	{
		return (direction==1 || direction==-1) && changeRecipe(player,0,direction,null);
	}
	public boolean cycleRecipe(EntityPlayer player,int direction,Object container)
	{ return container!=null && player!=null && player.openContainer==container && (direction==1 || direction==-1) && changeRecipe(player,0,direction,container); }
	/** Manual recovery into the selected hotbar item; never modifies neighbouring machines. */
	private boolean canChargeHeldItem(EntityPlayer player)
	{
		TileEntityAutoWorkbench m=controller();
		if (m==null || m.worldObj.isRemote || m.updating || m.selectingRecipe || m.transferringOutput || m.process.isTicking() || player==null || !isUseableByPlayer(player) || !m.hasIntactStructure()) return false;
		int[] port=partOffset(ENERGY_PORT,m.facing,m.mirrored);
		int x=m.xCoord+port[0], y=m.yCoord+port[1], z=m.zCoord+port[2];
		return player.canPlayerEdit(m.xCoord,m.yCoord,m.zCoord,m.facing,player.getHeldItem())
				&& player.canPlayerEdit(x,y,z,m.facing,player.getHeldItem())
				&& !Protection.cantInteract(player,player.getHeldItem(),m.xCoord,m.yCoord,m.zCoord,m.facing)
				&& !Protection.cantInteract(player,player.getHeldItem(),x,y,z,m.facing);
	}
	public boolean chargeHeldItem(final EntityPlayer player)
	{
		if (!canModifyInventory() || !canChargeHeldItem(player)) return false;
		final TileEntityAutoWorkbench m=controller();
		if (m==null) return false;
		return m.manualCharge.charge(m.energy,new GuardedManualCharge.Context()
		{
			public boolean allowed() { return controller()==m && canChargeHeldItem(player); }
			public int selectedSlot() { return player.inventory.currentItem; }
			public ItemStack held() { return player.getHeldItem(); }
			public void replace(int slot,ItemStack stack) { player.inventory.setInventorySlotContents(slot,stack); player.inventory.markDirty(); }
			public void changed() { m.markDirty(); }
		});
	}

	/** Export is opt-in and is cleared on loading; no neighbouring machine is actively modified. */
	public boolean isEnergyExport() { TileEntityAutoWorkbench m=controller(); return m!=null && m.energyExport; }
	public void setClientEnergyExport(boolean value)
	{ TileEntityAutoWorkbench m=controller(); if(m!=null && m.worldObj!=null && m.worldObj.isRemote) m.energyExport=value; }
	public boolean toggleEnergyExport(EntityPlayer player)
	{
		TileEntityAutoWorkbench m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || player==null || !canModifyInventory()) return false;
		final net.minecraft.world.World world=m.worldObj; final int mx=m.xCoord,my=m.yCoord,mz=m.zCoord;
		final int facing=m.facing; final boolean mirrored=m.mirrored, previous=m.energyExport;
		int[] port=partOffset(ENERGY_PORT,facing,mirrored);
		int x=mx+port[0],y=my+port[1],z=mz+port[2];
		m.selectingRecipe=true;
		try
		{
			if(!redstoneChangeAllowed(player,m,x,y,z) || !redstoneChangeAllowed(player,m,x,y,z)
					|| m.worldObj!=world || m.xCoord!=mx || m.yCoord!=my || m.zCoord!=mz
					|| m.facing!=facing || m.mirrored!=mirrored || m.energyExport!=previous) return false;
			m.energyExport=!previous; m.markDirty(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { m.selectingRecipe=false; }
	}

	/** Old saves enable output by default; stopping it does not stop crafting or manual extraction. */
	public boolean isAutoOutputEnabled() { TileEntityAutoWorkbench m=controller(); return m!=null && !m.autoOutputDisabled; }
	public void setClientAutoOutputEnabled(boolean value)
	{ TileEntityAutoWorkbench m=controller(); if(m!=null && m.worldObj.isRemote && m.canModifyInventory()) m.autoOutputDisabled=!value; }
	private boolean outputControlValid(TileEntityAutoWorkbench m,EntityPlayer player,net.minecraft.world.World world,
			Object container,ItemStack held,ItemStack snapshot,int slot,int x,int y,int z,int direction,boolean mirror,boolean previous)
	{
		return m.worldObj==world && !world.isRemote && player.worldObj==world && player.openContainer==container
				&& player.inventory.currentItem==slot && player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot)
				&& m.xCoord==x && m.yCoord==y && m.zCoord==z && m.facing==direction && m.mirrored==mirror
				&& m.autoOutputDisabled==previous && controller()==m && isUseableByPlayer(player) && m.hasIntactStructure();
	}
	/** Require the open GUI and interaction rights at the controller and output port. */
	public boolean toggleAutoOutput(EntityPlayer player)
	{
		final TileEntityAutoWorkbench m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || player==null || player.openContainer==null || player.inventory.currentItem<0 || player.inventory.currentItem>=9 || !canModifyInventory()) return false;
		final net.minecraft.world.World world=m.worldObj; final int x=m.xCoord,y=m.yCoord,z=m.zCoord, direction=m.facing,slot=player.inventory.currentItem;
		final boolean mirror=m.mirrored, previous=m.autoOutputDisabled; final Object container=player.openContainer;
		final ItemStack held=player.getHeldItem(), snapshot=held==null?null:held.copy();
		int[] port=partOffset(OUTPUT_PORT,direction,mirror); int px=x+port[0],py=y+port[1],pz=z+port[2];
		m.selectingRecipe=true;
		try
		{
			if(!outputControlValid(m,player,world,container,held,snapshot,slot,x,y,z,direction,mirror,previous)
					|| !player.canPlayerEdit(x,y,z,direction,held)
					|| !outputControlValid(m,player,world,container,held,snapshot,slot,x,y,z,direction,mirror,previous)
					|| !player.canPlayerEdit(px,py,pz,direction,held)
					|| !outputControlValid(m,player,world,container,held,snapshot,slot,x,y,z,direction,mirror,previous)
					|| Protection.cantInteract(player,held,x,y,z,direction)
					|| !outputControlValid(m,player,world,container,held,snapshot,slot,x,y,z,direction,mirror,previous)
					|| Protection.cantInteract(player,held,px,py,pz,direction)
					|| !outputControlValid(m,player,world,container,held,snapshot,slot,x,y,z,direction,mirror,previous)) return false;
			m.autoOutputDisabled=!previous; m.markDirty(); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { m.selectingRecipe=false; }
	}

	public boolean isRedstoneInverted() { TileEntityAutoWorkbench m=controller(); return m!=null && m.redstoneInverted; }
	public void setClientRedstoneInverted(boolean value)
	{ TileEntityAutoWorkbench m=controller(); if(m!=null && m.worldObj.isRemote && m.canModifyInventory()) m.redstoneInverted=value; }
	private boolean redstoneAllowsWork(int x,int y,int z)
	{ return worldObj.blockExists(x,y,z) && worldObj.isBlockIndirectlyGettingPowered(x,y,z)==redstoneInverted; }
	private boolean redstoneChangeAllowed(EntityPlayer player,TileEntityAutoWorkbench m,int x,int y,int z)
	{
		return controller()==m && player!=null && m.worldObj!=null && !m.worldObj.isRemote && isUseableByPlayer(player)
				&& m.hasIntactStructure() && m.worldObj.blockExists(x,y,z)
				&& player.canPlayerEdit(m.xCoord,m.yCoord,m.zCoord,m.facing,player.getHeldItem())
				&& player.canPlayerEdit(x,y,z,m.facing,player.getHeldItem())
				&& !Protection.cantInteract(player,player.getHeldItem(),m.xCoord,m.yCoord,m.zCoord,m.facing)
				&& !Protection.cantInteract(player,player.getHeldItem(),x,y,z,m.facing)
				&& controller()==m && isUseableByPlayer(player) && m.hasIntactStructure() && m.worldObj.blockExists(x,y,z);
	}
	/** Change polarity only through a checked server-side action; lock before callbacks. */
	public boolean toggleRedstoneInverted(EntityPlayer player)
	{
		TileEntityAutoWorkbench m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || !canModifyInventory() || player==null) return false;
		final net.minecraft.world.World world=m.worldObj; final int mx=m.xCoord,my=m.yCoord,mz=m.zCoord;
		final int facing=m.facing; final boolean mirrored=m.mirrored;
		int[] port=partOffset(REDSTONE_PORT,facing,mirrored);
		int x=mx+port[0],y=my+port[1],z=mz+port[2];
		m.selectingRecipe=true;
		try
		{
			if(!redstoneChangeAllowed(player,m,x,y,z) || !redstoneChangeAllowed(player,m,x,y,z)
					|| m.worldObj!=world || m.xCoord!=mx || m.yCoord!=my || m.zCoord!=mz || m.facing!=facing || m.mirrored!=mirrored) return false;
			m.redstoneInverted=!m.redstoneInverted; m.markDirty(); world.markBlockForUpdate(mx,my,mz); return true;
		}
		catch(RuntimeException failure) { return false; }
		finally { m.selectingRecipe=false; }
	}

	/** Resolve the category without trusting a client-provided value. */
	private static String category(ItemStack blueprint)
	{
		if (blueprint==null || blueprint.stackSize!=1 || blueprint.getItem()!=IEContent.itemBlueprint
				|| !(blueprint.getItem() instanceof ItemEngineersBlueprint)) return null;
		String[] names=((ItemEngineersBlueprint)blueprint.getItem()).getSubNames(); int meta=blueprint.getItemDamage();
		return names==null || meta<0 || meta>=names.length || names[meta]==null || names[meta].isEmpty() ? null : names[meta];
	}
	private boolean selectionStateValid(EntityPlayer player,TileEntityAutoWorkbench m,net.minecraft.world.World world,
			int x,int y,int z,int facing,boolean mirrored,int slot,ItemStack held,ItemStack snapshot,Object container)
	{
		return player!=null && player.worldObj==world && m.worldObj==world && !world.isRemote
				&& m.xCoord==x && m.yCoord==y && m.zCoord==z && m.facing==facing && m.mirrored==mirrored
				&& (container==null || player.openContainer==container) && player.inventory.currentItem==slot
				&& player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot)
				&& controller()==m && isUseableByPlayer(player) && m.hasIntactStructure();
	}
	private boolean selectionAllowed(EntityPlayer player,TileEntityAutoWorkbench m,net.minecraft.world.World world,
			int x,int y,int z,int facing,boolean mirrored,int slot,ItemStack held,ItemStack snapshot,Object container)
	{
		return selectionStateValid(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container)
				&& player.canPlayerEdit(x,y,z,facing,held)
				&& selectionStateValid(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container)
				&& !Protection.cantInteract(player,held,x,y,z,facing)
				&& selectionStateValid(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container)
				&& player.canPlayerEdit(x,y,z,facing,held)
				&& selectionStateValid(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container);
	}
	/** Select or cycle while locking the controller before invoking permission or recipe callbacks. */
	private boolean changeRecipe(EntityPlayer player, int requested, int direction,Object container)
	{
		TileEntityAutoWorkbench m=controller();
		if (m==null || player==null || !canModifyInventory() || requested < -1 || (container!=null && player.openContainer!=container)) return false;
		final net.minecraft.world.World world=m.worldObj;final int x=m.xCoord,y=m.yCoord,z=m.zCoord,facing=m.facing,slot=player.inventory.currentItem;
		final boolean mirrored=m.mirrored;final ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();
		m.selectingRecipe=true;
		try
		{
			if (!selectionAllowed(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container)) return false;
			int previous=m.selectedRecipe, next=requested;
			ItemStack blueprint=m.inventory[0], blueprintSnapshot=blueprint==null ? null : blueprint.copy();
			String name=null; BlueprintCraftingRecipe selected=null; ItemStack outputSnapshot=null;
			if (direction!=0 || next>=0)
			{
				name=category(blueprint); if (name==null) return false;
				BlueprintCraftingRecipe[] available=BlueprintCraftingRecipe.findRecipes(name);
				int count=available==null ? 0 : Math.min(32766,available.length);
				if (direction!=0)
				{
					if (count==0) return false;
					next=previous<0 || previous>=count ? (direction>0 ? 0 : count-1) : (previous+direction+count)%count;
				}
				if (next<0 || next>=count || available[next]==null || available[next].output==null) return false;
				selected=available[next]; outputSnapshot=selected.output.copy();
			}
			if (!selectionAllowed(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container) || m.selectedRecipe!=previous
					|| !ItemStack.areItemStacksEqual(blueprintSnapshot,m.inventory[0])) return false;
			if (selected!=null)
			{
				String current=category(m.inventory[0]);
				BlueprintCraftingRecipe[] now=BlueprintCraftingRecipe.findRecipes(name);
				if (!name.equals(current) || now==null || next>=now.length || now[next]!=selected
						|| !ItemStack.areItemStacksEqual(outputSnapshot,selected.output)
						|| !selectionAllowed(player,m,world,x,y,z,facing,mirrored,slot,held,snapshot,container) || !ItemStack.areItemStacksEqual(blueprintSnapshot,m.inventory[0])) return false;
				current=category(m.inventory[0]); now=BlueprintCraftingRecipe.findRecipes(name);
				if (!name.equals(current) || now==null || next>=now.length || now[next]!=selected
						|| !ItemStack.areItemStacksEqual(outputSnapshot,selected.output)
						|| !ItemStack.areItemStacksEqual(blueprintSnapshot,m.inventory[0])) return false;
			}
			if (m.selectedRecipe!=next) { m.selectedRecipe=next; m.markDirty(); m.worldObj.markBlockForUpdate(m.xCoord,m.yCoord,m.zCoord); }
			return true;
		}
		catch (RuntimeException failedCallback) { return false; }
		finally { m.selectingRecipe=false; }
	}
	/** GUI selection must be made by a nearby player with interaction rights, not an arbitrary packet. */
	public boolean selectRecipe(EntityPlayer player, int index) { return changeRecipe(player,index,0,null); }
	public boolean selectRecipe(EntityPlayer player,int index,Object container)
	{ return container!=null && player!=null && player.openContainer==container && changeRecipe(player,index,0,container); }
	private void checkNbtLoadAllowed()
	{
		TileEntityAutoWorkbench m=controller();
		if (updating || selectingRecipe || process.isTicking() || transferringOutput || manualCharge.isActive()
				|| (m!=null && (m.updating || m.selectingRecipe || m.process.isTicking() || m.transferringOutput || m.manualCharge.isActive())))
			throw new IllegalStateException("Auto-workbench is busy");
	}
	@Override public void readFromNBT(NBTTagCompound nbt)
	{
		// TileEntity's base loader changes coordinates before readCustomNBT.
		checkNbtLoadAllowed();
		super.readFromNBT(nbt);
	}
	@Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		// Reject before super or any local field changes. Parts share the controller's guard.
		checkNbtLoadAllowed();
		super.readCustomNBT(nbt,descPacket); setOriginalTileData(nbt.hasKey("workbenchOriginalTile",10) ? nbt.getCompoundTag("workbenchOriginalTile") : null); facing=nbt.getInteger("facing"); if(facing<2 || facing>5) facing=2;
		if (descPacket)
		{
			visual.receive(nbt.getBoolean("workbenchVisualActive"),nbt.getInteger("workbenchVisualProgress"));
			try
			{
				visualItem=nbt.hasKey("workbenchVisualItem",10) ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("workbenchVisualItem")) : null;
				if (visualItem!=null) { if (visualItem.getItem()==null || visualItem.stackSize<=0) visualItem=null; else visualItem.stackSize=1; }
			}
			catch (RuntimeException malformedVisual) { visualItem=null; }
			visualProduct=null;
			try {
				if(visualItem!=null && nbt.hasKey("workbenchVisualProduct",10)) visualProduct=ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("workbenchVisualProduct"));
				if(visualProduct!=null) { if(visualProduct.getItem()==null || visualProduct.stackSize<=0) visualProduct=null; else visualProduct.stackSize=1; }
			} catch(RuntimeException malformedVisual) { visualProduct=null; }
			visualExtra=new ItemStack[0];
			if(visualItem!=null && nbt.hasKey("workbenchVisualExtra",9)) try
			{
				NBTTagList list=nbt.getTagList("workbenchVisualExtra",10);
				java.util.ArrayList<ItemStack> extra=new java.util.ArrayList<ItemStack>();
				for(int i=0;i<Math.min(15,list.tagCount());i++)
				{
					ItemStack item=ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
					if(item!=null && item.getItem()!=null && item.stackSize>0) { item.stackSize=1; extra.add(item); }
				}
				visualExtra=extra.toArray(new ItemStack[extra.size()]);
			} catch(RuntimeException malformedVisual) { visualExtra=new ItemStack[0]; }
		}
		else { visual.receive(false,0); visualItem=null; visualProduct=null; visualExtra=new ItemStack[0]; }
		redstoneInverted=nbt.getBoolean("workbenchRedstoneInverted");
		autoOutputDisabled=nbt.getBoolean("workbenchAutoOutputDisabled");
		selectedRecipe=nbt.hasKey("selectedRecipe") ? nbt.getInteger("selectedRecipe") : -1;
		if (selectedRecipe < -1 || selectedRecipe >= 32766) selectedRecipe=-1;
		energy.readFromNBT(nbt); energy.setEnergyStored(energy.getEnergyStored());
		inventory=Utils.readInventory(nbt.getTagList("inventory",10),18);
		if (!descPacket)
		{
			energyExport=false;
			owner.readFromNBT(nbt.getCompoundTag("workbenchOwner"));
			process.readFromNBT(nbt.getCompoundTag("workbenchProcess"));
		}
	}
	@Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt,descPacket); nbt.setBoolean("workbenchRedstoneInverted",redstoneInverted); nbt.setBoolean("workbenchAutoOutputDisabled",autoOutputDisabled); nbt.setInteger("facing",facing); nbt.setInteger("selectedRecipe",selectedRecipe);
		if (descPacket)
		{
			nbt.setBoolean("workbenchVisualActive",visual.isActive()); nbt.setInteger("workbenchVisualProgress",visual.getProgress());
			if (visualItem!=null) nbt.setTag("workbenchVisualItem",visualItem.writeToNBT(new NBTTagCompound()));
			else nbt.removeTag("workbenchVisualItem");
			if(visualItem!=null && visualProduct!=null) nbt.setTag("workbenchVisualProduct",visualProduct.writeToNBT(new NBTTagCompound()));
			else nbt.removeTag("workbenchVisualProduct");
			if(visualItem!=null && visualExtra.length>0)
			{
				NBTTagList list=new NBTTagList();
				for(ItemStack item:visualExtra) list.appendTag(item.writeToNBT(new NBTTagCompound()));
				nbt.setTag("workbenchVisualExtra",list);
			}
			else nbt.removeTag("workbenchVisualExtra");
		}
		else { nbt.removeTag("workbenchVisualActive"); nbt.removeTag("workbenchVisualProgress"); nbt.removeTag("workbenchVisualItem"); nbt.removeTag("workbenchVisualProduct"); nbt.removeTag("workbenchVisualExtra"); }
		if (originalTileData!=null) nbt.setTag("workbenchOriginalTile",originalTileData.copy());
		energy.writeToNBT(nbt); nbt.setTag("inventory",Utils.writeInventory(inventory));
		if (!descPacket)
		{
			nbt.setTag("workbenchProcess",process.writeToNBT());
			NBTTagCompound ownerTag=new NBTTagCompound(); owner.writeToNBT(ownerTag); nbt.setTag("workbenchOwner",ownerTag);
		}
	}
	/** GUI mutations must not re-enter an active operation through live Slot references. */
	public boolean canModifyInventory()
	{
		TileEntityAutoWorkbench m=controller();
		return m!=null && !m.updating && !m.selectingRecipe && !m.process.isTicking() && !m.transferringOutput && !m.manualCharge.isActive();
	}
	private void inventoryChanged(int slot)
	{
		markDirty();
		if (slot==0 && worldObj!=null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord,yCoord,zCoord);
	}
	@Override public int getSizeInventory() { return controller()==null ? 0 : 18; }
	@Override public ItemStack getStackInSlot(int slot) { TileEntityAutoWorkbench m=controller(); return m!=null && slot>=0 && slot<18 ? m.inventory[slot] : null; }
	@Override public ItemStack decrStackSize(int slot, int count)
	{
		TileEntityAutoWorkbench m=controller(); ItemStack stack=getStackInSlot(slot); if(m==null || !canModifyInventory() || stack==null || count<=0) return null;
		ItemStack result; if(count>=stack.stackSize) { result=stack; m.inventory[slot]=null; } else result=stack.splitStack(count);
		m.inventoryChanged(slot); return result;
	}
	@Override public ItemStack getStackInSlotOnClosing(int slot)
	{
		TileEntityAutoWorkbench m=controller(); ItemStack stack=getStackInSlot(slot); if(m==null || !canModifyInventory()) return null; if(stack!=null) { m.inventory[slot]=null; m.inventoryChanged(slot); } return stack;
	}
	@Override public void setInventorySlotContents(int slot, ItemStack stack)
	{
		TileEntityAutoWorkbench m=controller(); if(m==null || !canModifyInventory() || slot<0 || slot>=18) return;
		m.inventory[slot]=stack; if(stack!=null && stack.stackSize>64) stack.stackSize=64; m.inventoryChanged(slot);
	}
	@Override public String getInventoryName() { return "container.ImmersiveEngineering.autoWorkbench"; }
	@Override public boolean hasCustomInventoryName() { return false; }
	@Override public int getInventoryStackLimit() { return 64; }
	@Override public boolean isUseableByPlayer(EntityPlayer player)
	{
		TileEntityAutoWorkbench m=controller(); return m!=null && player!=null && player.worldObj==worldObj
				&& worldObj.blockExists(xCoord,yCoord,zCoord) && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this
				&& player.getDistanceSq(m.xCoord+.5,m.yCoord+.5,m.zCoord+.5)<=64;
	}
	/** Containers must re-check protection while open, including after a region changes. */
	private boolean guiAccessStateValid(EntityPlayer player,TileEntityAutoWorkbench m,net.minecraft.world.World world,int x,int y,int z,int face,boolean mirror,int slot,ItemStack held,ItemStack snapshot)
	{
		return m.worldObj==world && !world.isRemote && m.xCoord==x && m.yCoord==y && m.zCoord==z && m.facing==face && m.mirrored==mirror
				&& player.worldObj==world && player.inventory.currentItem==slot && player.getHeldItem()==held
				&& ItemStack.areItemStacksEqual(held,snapshot) && controller()==m && isUseableByPlayer(player) && m.hasIntactStructure();
	}
	public boolean canAccessContainer(EntityPlayer player)
	{
		TileEntityAutoWorkbench m=controller();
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
	/** Guard permission callbacks before exposing live inventory slots to a GUI. */
	public boolean canModifyInventoryForPlayer(EntityPlayer player)
	{
		TileEntityAutoWorkbench m=controller();
		if (m==null || m.checkingGuiInventory || !canModifyInventory()) return false;
		m.checkingGuiInventory=true;
		try
		{
			return canAccessContainer(player) && controller()==m && isUseableByPlayer(player)
					&& canModifyInventory() && (m.worldObj.isRemote || m.hasIntactStructure());
		}
		catch (RuntimeException ex) { return false; }
		finally { m.checkingGuiInventory=false; }
	}
	@Override public void openInventory() {}
	@Override public void closeInventory() {}
	@Override public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		TileEntityAutoWorkbench m=controller();
		return m!=null && canModifyInventory() && stack!=null && stack.getItem()!=null && stack.stackSize>0 && (slot==0 ? stack.getItem()==IEContent.itemBlueprint : slot>=1 && slot<=16);
	}
	@Override public int[] getAccessibleSlotsFromSide(int side)
	{
		if(side<0 || side>=6 || controller()==null) return NONE.clone();
		return pos==INPUT_PORT ? INPUTS.clone() : pos==OUTPUT_PORT ? OUTPUT.clone() : NONE.clone();
	}
	@Override public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		TileEntityAutoWorkbench m=controller();
		return side>=0 && side<6 && pos==INPUT_PORT && slot>=1 && slot<=16 && m!=null && m.worldObj!=null && !m.worldObj.isRemote
				&& stack!=null && stack.getItem()!=null && isItemValidForSlot(slot,stack) && m.hasIntactStructure();
	}
	/** Input port permits external extraction of any input, not only container remainders. */
	@Override public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		TileEntityAutoWorkbench m=controller();
		return side>=0 && side<6 && m!=null && m.worldObj!=null && !m.worldObj.isRemote && canModifyInventory()
				&& m.hasIntactStructure() && ((pos==INPUT_PORT && slot>=1 && slot<=16) || (pos==OUTPUT_PORT && slot==17));
	}
	@Override public boolean canConnectEnergy(ForgeDirection side) { return side!=null && side!=ForgeDirection.UNKNOWN && pos==ENERGY_PORT && controller()!=null; }
	@Override public int receiveEnergy(ForgeDirection side, int amount, boolean simulate)
	{
		TileEntityAutoWorkbench m=controller(); if (m==null || m.worldObj.isRemote || !canModifyInventory() || !canConnectEnergy(side) || m.energyExport || amount<=0 || !m.hasIntactStructure()) return 0;
		int accepted=m.energy.receiveEnergy(amount,simulate); if(!simulate && accepted>0) m.markDirty(); return accepted;
	}
	@Override public int extractEnergy(ForgeDirection side,int amount,boolean simulate)
	{
		TileEntityAutoWorkbench m=controller();
		if(m==null || m.worldObj==null || m.worldObj.isRemote || !canModifyInventory() || !canConnectEnergy(side)
				|| !m.energyExport || amount<=0 || !m.hasIntactStructure()) return 0;
		int extracted=m.energy.extractEnergy(Math.min(256,amount),simulate);
		if(!simulate && extracted>0) m.markDirty(); return extracted;
	}
	@Override public int getEnergyStored(ForgeDirection side) { return getStoredEnergy(); }
	@Override public int getMaxEnergyStored(ForgeDirection side) { return controller()==null ? 0 : 32000; }
}
