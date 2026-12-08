package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** GUI for the creative prototype, not the original 1.12 turret. */
public final class ContainerGunTurretPrototype extends Container
{
    private final TileEntityGunTurretPrototype tile;
    private int lastEnergy=-1,lastFlags=-1;
    public ContainerGunTurretPrototype(InventoryPlayer player,final TileEntityGunTurretPrototype tile)
    {
        this.tile=tile;
        addSlotToContainer(new Slot(tile,0,44,35) { @Override public boolean isItemValid(ItemStack stack){return tile.isItemValidForSlot(0,stack);} });
        addSlotToContainer(new IESlot.Output(this,tile,1,80,35));
        for(int row=0;row<3;row++) for(int col=0;col<9;col++) addSlotToContainer(new Slot(player,col+row*9+9,8+col*18,84+row*18));
        for(int col=0;col<9;col++) addSlotToContainer(new Slot(player,col,8+col*18,142));
    }
    @Override public boolean canInteractWith(EntityPlayer player){return tile.canAccessGui(player);}
    private boolean canChange(EntityPlayer player){return player!=null && player.openContainer==this && tile.canAccessGui(player) && player.openContainer==this;}
    @Override public ItemStack slotClick(int slot,int button,int mode,EntityPlayer player)
    { return canChange(player) ? super.slotClick(slot,button,mode,player) : null; }
    @Override public ItemStack transferStackInSlot(EntityPlayer player,int index)
    {
        if(!canChange(player) || index<0 || index>=inventorySlots.size())return null;
        Slot slot=(Slot)inventorySlots.get(index); if(slot==null || !slot.getHasStack())return null;
        ItemStack stack=slot.getStack(), original=stack.copy();
        if(index<2){if(!mergeItemStack(stack,2,38,true))return null;}
        else {if(!tile.isItemValidForSlot(0,stack) || !mergeItemStack(stack,0,1,false))return null;}
        if(stack.stackSize==0)slot.putStack(null);else slot.onSlotChanged();
        if(stack.stackSize==original.stackSize)return null;
        slot.onPickupFromSlot(player,stack);return original;
    }
    @Override public boolean enchantItem(EntityPlayer player,int button)
    {
        if(player==null || player.openContainer!=this)return false;
        switch(button){case 0:return tile.toggleEnabled(player);case 1:return tile.toggleExport(player);
            case 2:return tile.toggleRange(player);case 3:return tile.toggleRedstoneInverted(player);default:return false;}
    }
    @Override public void addCraftingToCrafters(ICrafting crafter)
    {super.addCraftingToCrafters(crafter);crafter.sendProgressBarUpdate(this,0,tile.getGuiEnergy());crafter.sendProgressBarUpdate(this,1,tile.getGuiFlags());}
    @Override public void detectAndSendChanges()
    {
        super.detectAndSendChanges();int energy=tile.getGuiEnergy(),flags=tile.getGuiFlags();
        for(Object o:crafters){ICrafting c=(ICrafting)o;if(energy!=lastEnergy)c.sendProgressBarUpdate(this,0,energy);if(flags!=lastFlags)c.sendProgressBarUpdate(this,1,flags);}
        lastEnergy=energy;lastFlags=flags;
    }
    @Override public void updateProgressBar(int id,int value)
    {if(id==0)tile.setClientGuiEnergy(value);else if(id==1)tile.setClientGuiFlags(value);}
}
