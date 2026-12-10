package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Server-validated GUI container for the auto-workbench. */
public final class ContainerAutoWorkbench extends Container
{
	private final TileEntityAutoWorkbench tile;
	private int lastEnergy=-1, lastProgress=-1, lastRecipe=-2, lastRedstone=-1, lastEnergyExport=-1, lastAutoOutput=-1;
	public ContainerAutoWorkbench(InventoryPlayer player, final TileEntityAutoWorkbench tile)
	{
		this.tile=tile;
		addSlotToContainer(new Slot(tile,0,102,69) {
			@Override public boolean isItemValid(ItemStack stack) { return tile.isItemValidForSlot(0,stack); }
			@Override public int getSlotStackLimit() { return 1; }
		});
		for(int i=0;i<16;i++) addSlotToContainer(new Slot(tile,1+i,7+i%4*18,24+i/4*18));
		addSlotToContainer(new IESlot.Output(this,tile,17,151,69));
		for(int row=0;row<3;row++) for(int col=0;col<9;col++) addSlotToContainer(new Slot(player,col+row*9+9,8+col*18,103+row*18));
		for(int col=0;col<9;col++) addSlotToContainer(new Slot(player,col,8+col*18,161));
	}
	@Override public boolean canInteractWith(EntityPlayer player) { return tile.canAccessContainer(player); }
	@Override public boolean enchantItem(EntityPlayer player,int button)
	{
		if(player==null || player.openContainer!=this) return false;
		if(button==4) return tile.toggleRedstoneInverted(player);
		if(button==5) return tile.toggleEnergyExport(player);
		if(button==6) return tile.toggleAutoOutput(player);
		if(!canInteractWith(player)) return false;
		if(button==0) return tile.cycleRecipe(player,-1,this);
		if(button==1) return tile.cycleRecipe(player,1,this);
		if(button==2) return tile.selectRecipe(player,-1,this);
		return button==3 && tile.chargeHeldItem(player);
	}
	private boolean canChangeInventory(EntityPlayer player)
	{ return player!=null && player.openContainer==this && tile.canModifyInventoryForPlayer(player) && player.openContainer==this; }
	@Override public ItemStack slotClick(int slot,int button,int mode,EntityPlayer player)
	{
		if(!canChangeInventory(player)) return null;
		return super.slotClick(slot,button,mode,player);
	}
	@Override public ItemStack transferStackInSlot(EntityPlayer player,int index)
	{
		if(!canChangeInventory(player) || index<0 || index>=inventorySlots.size()) return null;
		Slot slot=(Slot)inventorySlots.get(index); if(slot==null || !slot.getHasStack()) return null;
		ItemStack stack=slot.getStack(), original=stack.copy();
		if(index<18) { if(!mergeItemStack(stack,18,54,true)) return null; }
		else if(tile.isItemValidForSlot(0,stack))
		{
			// Legacy mergeItemStack may ignore Slot.getSlotStackLimit().
			Slot blueprint=(Slot)inventorySlots.get(0);
			if(blueprint.getHasStack() || stack.stackSize<=0) return null;
			ItemStack single=stack.copy(); single.stackSize=1;
			blueprint.putStack(single); stack.stackSize--;
		}
		else if(!mergeItemStack(stack,1,17,false)) return null;
		if(stack.stackSize==0) slot.putStack(null); else slot.onSlotChanged();
		if(stack.stackSize==original.stackSize) return null;
		slot.onPickupFromSlot(player,stack); return original;
	}
	@Override public void addCraftingToCrafters(ICrafting crafter)
	{
		super.addCraftingToCrafters(crafter);
		crafter.sendProgressBarUpdate(this,0,tile.getStoredEnergy());
		crafter.sendProgressBarUpdate(this,1,tile.getProgress());
		crafter.sendProgressBarUpdate(this,2,tile.getSelectedRecipe()+1);
		crafter.sendProgressBarUpdate(this,3,tile.isRedstoneInverted() ? 1 : 0);
		crafter.sendProgressBarUpdate(this,4,tile.isEnergyExport() ? 1 : 0);
		crafter.sendProgressBarUpdate(this,5,tile.isAutoOutputEnabled() ? 1 : 0);
	}
	@Override public void detectAndSendChanges()
	{
		super.detectAndSendChanges(); int energy=tile.getStoredEnergy(), progress=tile.getProgress(), recipe=tile.getSelectedRecipe();
		int redstone=tile.isRedstoneInverted() ? 1 : 0, energyExport=tile.isEnergyExport() ? 1 : 0, autoOutput=tile.isAutoOutputEnabled() ? 1 : 0;
		for(Object value:crafters)
		{
			ICrafting crafter=(ICrafting)value;
			if(redstone!=lastRedstone) crafter.sendProgressBarUpdate(this,3,redstone);
			if(energyExport!=lastEnergyExport) crafter.sendProgressBarUpdate(this,4,energyExport);
			if(autoOutput!=lastAutoOutput) crafter.sendProgressBarUpdate(this,5,autoOutput);
			if(energy!=lastEnergy) crafter.sendProgressBarUpdate(this,0,energy);
			if(progress!=lastProgress) crafter.sendProgressBarUpdate(this,1,progress);
			if(recipe!=lastRecipe) crafter.sendProgressBarUpdate(this,2,recipe+1);
		}
		lastEnergy=energy; lastProgress=progress; lastRecipe=recipe; lastRedstone=redstone; lastEnergyExport=energyExport; lastAutoOutput=autoOutput;
	}
	@Override public void updateProgressBar(int id,int value)
	{
		if(id==0) tile.setClientEnergy(value);
		else if(id==1) tile.setClientProgress(value);
		else if(id==2) tile.setClientRecipe(value-1);
		else if(id==3) tile.setClientRedstoneInverted(value==1);
		else if(id==4) tile.setClientEnergyExport(value==1);
		else if(id==5) tile.setClientAutoOutputEnabled(value==1);
	}
}
