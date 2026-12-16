package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

/** One-slot bounded transfer; caller owns locking and rechecks the machine and target in allowed(). */
public final class AutoWorkbenchItemOutput
{
	public interface Source
	{
		ItemStack peek();
		/** Atomically take count only if the current source exactly matches expected. */
		boolean reserve(ItemStack expected,int count);
		boolean allowed(ItemStack stack);
	}
	private AutoWorkbenchItemOutput() {}
	private static boolean same(ItemStack a,ItemStack b)
	{
		return a==null ? b==null : b!=null && a.stackSize==b.stackSize && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a,b);
	}
	public static int transfer(Source source,IInventory target,int side,int limit)
	{
		if(source==null || target==null || side<0 || side>5 || limit<=0) return 0;
		ItemStack current=source.peek();
		if(current==null || current.stackSize<=0) return 0;
		ItemStack snapshot=current.copy();
		if(!source.allowed(snapshot.copy())) return 0;
		ISidedInventory sided=target instanceof ISidedInventory ? (ISidedInventory)target : null;
		int size=target.getSizeInventory(); if(size<0 || size>4096) return 0;
		int[] slots;
		if(sided!=null) slots=sided.getAccessibleSlotsFromSide(side);
		else { slots=new int[size]; for(int i=0;i<size;i++) slots[i]=i; }
		if(slots==null || slots.length>4096) return 0;
		// A sided inventory may retain and mutate its returned array in later callbacks.
		slots=slots.clone();
		for(int pass=0;pass<2;pass++) for(int slot:slots)
		{
			if(slot<0 || slot>=size) continue;
			ItemStack existing=target.getStackInSlot(slot);
			if((pass==0 && existing==null) || (pass==1 && existing!=null)) continue;
			if(existing!=null && (!existing.isItemEqual(snapshot) || !ItemStack.areItemStackTagsEqual(existing,snapshot) || existing.stackSize<=0 || existing.stackSize>existing.getMaxStackSize())) continue;
			ItemStack old=existing==null ? null : existing.copy();
			ItemStack probe=snapshot.copy(); probe.stackSize=Math.min(limit,Math.min(snapshot.stackSize,probe.getMaxStackSize()));
			if(probe.stackSize<=0) continue;
			int max=Math.min(target.getInventoryStackLimit(),snapshot.getMaxStackSize());
			if(old!=null) max=Math.min(max,old.getMaxStackSize());
			int count=Math.min(probe.stackSize,Math.max(0,max-(old==null ? 0 : old.stackSize)));
			if(count<=0) continue;
			// Some items allow a smaller result even if the largest merge is invalid.
			// Find a valid bounded amount before asking the target about that exact amount.
			int attempts=0; ItemStack replacement=null, remaining=null;
			while(count>0 && attempts++<64)
			{
				replacement=old==null ? snapshot.copy() : old.copy(); replacement.stackSize=(old==null ? 0 : old.stackSize)+count;
				remaining=null;
				if(snapshot.stackSize>count) { remaining=snapshot.copy(); remaining.stackSize-=count; }
				if(replacement.stackSize<=replacement.getMaxStackSize() && replacement.stackSize<=target.getInventoryStackLimit()
						&& (remaining==null || remaining.stackSize<=remaining.getMaxStackSize())) break;
				count--;
			}
			if(count<=0 || attempts>64)continue;
			// Test the exact amount that would be inserted, not the larger initial offer.
			probe.stackSize=count;
			boolean accepted=target.isItemValidForSlot(slot,probe.copy());
			// The first callback can revoke access or mutate either inventory. Do not
			// invoke a second external callback with an already stale snapshot.
			if(!source.allowed(snapshot.copy()) || !same(snapshot,source.peek()) || !same(old,target.getStackInSlot(slot))) return 0;
			if(!accepted) continue;
			if(sided!=null)
			{
				accepted=sided.canInsertItem(slot,probe.copy(),side);
				if(!source.allowed(snapshot.copy()) || !same(snapshot,source.peek()) || !same(old,target.getStackInSlot(slot))) return 0;
				if(!accepted) continue;
			}
			// Callbacks may change dynamic limits: check the selected result again.
			if(replacement.stackSize>replacement.getMaxStackSize() || replacement.stackSize>target.getInventoryStackLimit()
					|| (remaining!=null && remaining.stackSize>remaining.getMaxStackSize())) continue;
			if(!source.allowed(snapshot.copy()) || !same(snapshot,source.peek()) || !same(old,target.getStackInSlot(slot))) continue;
			// Debit first. If a target writes and then throws, refunding would duplicate items.
			if(!source.reserve(snapshot,count)) return 0;
			// Reservation invokes permission hooks that may revoke access or replace the target slot.
			// Never overwrite the new state or refund a transfer whose effects are uncertain.
			if(!source.allowed(snapshot.copy()) || !same(remaining,source.peek()) || !same(old,target.getStackInSlot(slot))) return 0;
			target.setInventorySlotContents(slot,replacement);
			target.markDirty(); return count;
		}
		return 0;
	}
}
