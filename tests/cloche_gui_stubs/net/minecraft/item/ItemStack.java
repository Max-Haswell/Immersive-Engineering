package net.minecraft.item; public class ItemStack { public int stackSize=1; public ItemStack copy(){ ItemStack s=new ItemStack();s.stackSize=stackSize;return s;} }
