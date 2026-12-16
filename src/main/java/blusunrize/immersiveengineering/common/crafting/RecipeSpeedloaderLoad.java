/* Adapted from Immersive Engineering 1.12.2's speedloader loading recipe. */
package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

/** Eight Casull rounds surrounding an empty speedloader in a 3x3 grid. */
public final class RecipeSpeedloaderLoad implements IRecipe {
    /** Reject all stored entries, including casings and malformed or hidden data. */
    public static boolean emptyLoader(ItemStack loader) {
        if(!(IEContent.itemRevolver instanceof ItemRevolver) || loader==null || loader.getItem()!=IEContent.itemRevolver
                || loader.getItemDamage()!=1 || loader.stackSize!=1)return false;
        if(loader.hasTagCompound() && loader.getTagCompound().hasKey("Inv")) {
            NBTBase stored=loader.getTagCompound().getTag("Inv");
            if(!(stored instanceof NBTTagList) || ((NBTTagList)stored).tagCount()!=0)return false;
        }
        return true;
    }
    private static boolean valid(InventoryCrafting grid) {
        if(grid==null || grid.getSizeInventory()!=9 || IEContent.itemBullet==null || !emptyLoader(grid.getStackInSlot(4)))return false;
        for(int i=0;i<9;i++)if(i!=4) {
            ItemStack round=grid.getStackInSlot(i);
            if(round==null || round.getItem()!=IEContent.itemBullet || round.getItemDamage()!=2
                    || round.stackSize<=0 || round.stackSize>round.getMaxStackSize())return false;
        }
        return true;
    }
    @Override public boolean matches(InventoryCrafting grid,World world) { return valid(grid); }
    @Override public ItemStack getCraftingResult(InventoryCrafting grid) {
        if(!valid(grid))return null;
        ItemStack result=grid.getStackInSlot(4).copy();
        ItemStack[] rounds=new ItemStack[8];
        for(int i=0;i<8;i++) {
            rounds[i]=grid.getStackInSlot(i<4?i:i+1).copy();
            rounds[i].stackSize=1;
        }
        ((ItemRevolver)IEContent.itemRevolver).setBullets(result,rounds);
        return result;
    }
    @Override public int getRecipeSize() { return 9; }
    @Override public ItemStack getRecipeOutput() {
        return IEContent.itemRevolver==null?null:new ItemStack(IEContent.itemRevolver,1,1);
    }
}
