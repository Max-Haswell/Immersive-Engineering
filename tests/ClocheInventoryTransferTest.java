import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchItemOutput;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

public final class ClocheInventoryTransferTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static ItemStack stack(int n) { return new ItemStack("wheat",n,64,"same"); }
    static class Source implements AutoWorkbenchItemOutput.Source {
        ItemStack stack=stack(20); boolean allowed=true; int checks;
        public ItemStack peek() { return stack; }
        public boolean allowed(ItemStack s) { checks++; return allowed; }
        public boolean reserve(ItemStack expected,int n) {
            if(!allowed || stack==null || n<=0 || n>stack.stackSize || stack.stackSize!=expected.stackSize || !stack.isItemEqual(expected) || !ItemStack.areItemStackTagsEqual(stack,expected)) return false;
            stack.stackSize-=n; if(stack.stackSize==0) stack=null; return true;
        }
    }
    static class Inventory implements ISidedInventory {
        ItemStack[] slots=new ItemStack[2]; Source source; boolean revoke,fail; int side=-1,dirty;
        public int getSizeInventory() { return slots.length; }
        public ItemStack getStackInSlot(int slot) { return slots[slot]; }
        public int getInventoryStackLimit() { return 64; }
        public boolean isItemValidForSlot(int slot, ItemStack s) { if(revoke) source.allowed=false; return true; }
        public boolean canInsertItem(int slot, ItemStack stack, int side) { this.side=side; return side==3; }
        public int[] getAccessibleSlotsFromSide(int side) { return new int[]{-1,0,1,99}; }
        public void setInventorySlotContents(int slot, ItemStack s) { slots[slot]=s; if(fail) throw new RuntimeException("after write"); }
        public void markDirty() { dirty++; }
    }
    public static void main(String[] args) {
        Source source=new Source();Inventory target=new Inventory();target.source=source;target.slots[0]=stack(60);
        check(AutoWorkbenchItemOutput.transfer(source,target,3,16)==4);
        check(source.stack.stackSize==16 && target.slots[0].stackSize==64 && target.side==3 && target.dirty==1);
        check(AutoWorkbenchItemOutput.transfer(source,target,3,16)==16 && source.stack==null && target.slots[1].stackSize==16);
        source=new Source();target=new Inventory();target.source=source;target.revoke=true;
        check(AutoWorkbenchItemOutput.transfer(source,target,3,16)==0 && source.stack.stackSize==20 && target.slots[0]==null);
        source=new Source();target=new Inventory();target.source=source;target.fail=true;
        try { AutoWorkbenchItemOutput.transfer(source,target,3,16); throw new AssertionError(); } catch(RuntimeException expected) {}
        check(source.stack.stackSize==4 && target.slots[0].stackSize==16);
    }
}
