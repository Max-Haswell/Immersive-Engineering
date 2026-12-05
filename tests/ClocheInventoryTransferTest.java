import blusunrize.immersiveengineering.common.blocks.metal.ClocheInventoryTransfer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

public final class ClocheInventoryTransferTest {
    static class Inventory implements ISidedInventory {
        ItemStack[] slots = new ItemStack[4]; int dirty, seenSide = -1; int[] accessible = {-1, 0, 1, 2, 99};
        public int getSizeInventory() { return slots.length; }
        public ItemStack getStackInSlot(int slot) { return slots[slot]; }
        public int getInventoryStackLimit() { return 64; }
        public boolean isItemValidForSlot(int slot, ItemStack stack) { return slot != 2; }
        public boolean canInsertItem(int slot, ItemStack stack, int side) { seenSide=side; return side==3; }
        public int[] getAccessibleSlotsFromSide(int side) { return accessible; }
        public void setInventorySlotContents(int slot, ItemStack stack) { slots[slot]=stack; }
        public void markDirty() { dirty++; }
    }
    static ItemStack stack(String item, int n, String tag) { return new ItemStack(item,n,64,tag); }
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Inventory inv = new Inventory();
        inv.slots[0] = stack("wheat", 60, "same");
        inv.slots[3] = stack("wheat", 1, "same");
        ItemStack source = stack("wheat", 30, "same");
        int moved = ClocheInventoryTransfer.insert(inv, source, 16, 3);
        check(moved == 16 && inv.slots[0].stackSize == 64 && inv.slots[1].stackSize == 12);
        check(inv.slots[2] == null && inv.slots[3].stackSize == 1 && inv.seenSide == 3);
        check(source.stackSize == 30 && inv.dirty == 1);
        check(ClocheInventoryTransfer.insert(inv, source, 16, 2) == 0 && inv.dirty == 1);
        Inventory tags = new Inventory(); tags.slots[0]=stack("wheat",1,"different");
        check(ClocheInventoryTransfer.insert(tags,source,16,3)==16);
        check(tags.slots[0].stackSize == 1 && tags.slots[1].stackSize == 16);
        Inventory blocked = new Inventory(); blocked.accessible = null;
        check(ClocheInventoryTransfer.insert(blocked,source,16,3)==0);
        check(ClocheInventoryTransfer.insert(inv,source,0,3)==0);
    }
}
