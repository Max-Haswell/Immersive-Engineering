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
    private int lastEnergy=-1,lastFlags=-1,lastCharge=-1,lastCooldown=-1,lastRange=-1;
    private String[] lastNames=null;
    private final StringBuilder input=new StringBuilder();
    private boolean unicodeInput;
    private int pendingNibble,pendingCount;
    private final char[][] displayNames=new char[16][32];
    private final int[] displayLengths=new int[16];
    public ContainerGunTurretPrototype(InventoryPlayer player,final TileEntityGunTurretPrototype tile)
    {
        this.tile=tile;
        addSlotToContainer(new Slot(tile,0,44,35) { @Override public boolean isItemValid(ItemStack stack){return tile.isItemValidForSlot(0,stack);} });
        addSlotToContainer(new IESlot.Output(this,tile,1,80,35));
        for(int row=0;row<3;row++) for(int col=0;col<9;col++) addSlotToContainer(new Slot(player,col+row*9+9,8+col*18,142+row*18));
        for(int col=0;col<9;col++) addSlotToContainer(new Slot(player,col,8+col*18,200));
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
        switch(button){case 0:return tile.toggleEnabled(player,this);case 1:return tile.toggleExport(player,this);
            case 2:return tile.toggleRange(player,this);case 3:return tile.toggleRedstoneInverted(player,this);
            case 4:return tile.toggleWhitelist(player,this);case 7:return tile.toggleAutoOutput(player,this);case 9:return tile.toggleAttackAnimals(player,this);case 10:return tile.toggleAttackNeutrals(player,this);default:break;}
        // Button values are bytes on the wire. Unicode uses four bounded nibbles per UTF-16 unit.
        if(!canChange(player)){input.setLength(0);pendingCount=0;return false;}
        if(button==20 || button==23){input.setLength(0);pendingCount=0;pendingNibble=0;unicodeInput=button==23;return true;}
        if(button==21 || button==22)
        {
            if(pendingCount!=0){input.setLength(0);pendingCount=0;return false;}
            String name=input.toString();input.setLength(0);return tile.editTargetName(player,name,button==21,this);
        }
        if(unicodeInput && button>=32 && button<=47)
        {
            if(input.length()>=32)return false;
            pendingNibble=(pendingNibble<<4)|(button-32);
            if(++pendingCount==4){input.append((char)pendingNibble);pendingCount=0;pendingNibble=0;}
            return true;
        }
        if(!unicodeInput && button>=32 && button<=126)
        {if(input.length()>=32)return false;input.append((char)button);return true;}
        input.setLength(0);pendingCount=0;return false;
    }
    private void sendNames(ICrafting crafter,String[] names)
    {
        for(int slot=0;slot<16;slot++)
        {
            String name=slot<names.length ? names[slot] : "";
            crafter.sendProgressBarUpdate(this,20+slot*33,name.length());
            for(int i=0;i<name.length();i++)crafter.sendProgressBarUpdate(this,21+slot*33+i,name.charAt(i));
        }
    }
    public String getDisplayTargetName(int slot)
    {return slot<0 || slot>=16 ? "" : new String(displayNames[slot],0,displayLengths[slot]);}
    @Override public void addCraftingToCrafters(ICrafting crafter)
    {super.addCraftingToCrafters(crafter);crafter.sendProgressBarUpdate(this,0,tile.getGuiEnergy());crafter.sendProgressBarUpdate(this,1,tile.getGuiFlags());crafter.sendProgressBarUpdate(this,2,tile.getGuiCharge());crafter.sendProgressBarUpdate(this,3,tile.getGuiCooldown());crafter.sendProgressBarUpdate(this,4,tile.getGuiRange());sendNames(crafter,tile.getTargetNames());}
    @Override public void detectAndSendChanges()
    {
        super.detectAndSendChanges();int energy=tile.getGuiEnergy(),flags=tile.getGuiFlags(),charge=tile.getGuiCharge(),cooldown=tile.getGuiCooldown(),range=tile.getGuiRange();
        String[] names=tile.getTargetNames();
        for(Object o:crafters){ICrafting c=(ICrafting)o;if(energy!=lastEnergy)c.sendProgressBarUpdate(this,0,energy);if(flags!=lastFlags)c.sendProgressBarUpdate(this,1,flags);if(charge!=lastCharge)c.sendProgressBarUpdate(this,2,charge);if(cooldown!=lastCooldown)c.sendProgressBarUpdate(this,3,cooldown);if(range!=lastRange)c.sendProgressBarUpdate(this,4,range);if(!java.util.Arrays.equals(names,lastNames))sendNames(c,names);}
        lastEnergy=energy;lastFlags=flags;lastCharge=charge;lastCooldown=cooldown;lastRange=range;lastNames=names;
    }
    @Override public void updateProgressBar(int id,int value)
    {
        if(id==0)tile.setClientGuiEnergy(value);else if(id==1)tile.setClientGuiFlags(value);
        else if(id==2)tile.setClientGuiCharge(value);else if(id==3)tile.setClientGuiCooldown(value);
        else if(id==4)tile.setClientGuiRange(value);
        else if(id>=20 && id<20+16*33)
        {
            int slot=(id-20)/33,field=(id-20)%33;
            if(field==0)displayLengths[slot]=Math.max(0,Math.min(32,value));
            else displayNames[slot][field-1]=(char)(value&65535);
        }
    }
}
