package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Limited dynamic fallback for homogeneous packing recipes. Never caches modpack recipes. */
public final class DynamicPressPacking {
    private DynamicPressPacking() {}
    private static final class DummyContainer extends Container {
        @Override public boolean canInteractWith(EntityPlayer player) { return false; }
    }
    private static boolean valid(ItemStack stack) {
        return stack!=null && stack.getItem()!=null && stack.stackSize>0 && stack.stackSize<=stack.getMaxStackSize();
    }
    private static boolean plainIngredient(ItemStack stack) {
        if(!valid(stack))return false;
        ItemStack probe=stack.copy();probe.stackSize=1;
        return !probe.getItem().hasContainerItem(probe);
    }
    private static boolean supported(IRecipe recipe) {
        Class<?> type=recipe.getClass();
        return type==ShapedRecipes.class || type==ShapelessRecipes.class || type==ShapedOreRecipe.class || type==ShapelessOreRecipe.class;
    }
    private static ItemStack craft(World world,ItemStack stack,int size) {
        if(world==null)return null;
        try {
            if(!plainIngredient(stack))return null;
            InventoryCrafting inventory=new InventoryCrafting(new DummyContainer(),size,size);
            for(int i=0;i<size*size;i++) { ItemStack one=stack.copy();one.stackSize=1;inventory.setInventorySlotContents(i,one); }
            for(Object entry:CraftingManager.getInstance().getRecipeList()) {
                if(!(entry instanceof IRecipe))return null;
                IRecipe recipe=(IRecipe)entry;
                if(recipe.matches(inventory,world)) {
                    if(!supported(recipe))return null;
                    ItemStack output=recipe.getCraftingResult(inventory);
                    return valid(output)?output.copy():null;
                }
            }
        } catch(RuntimeException error) { return null; }
        return null;
    }
    public static MetalPressRecipe find(World world,ItemStack mold,ItemStack input,boolean checkSize) {
        if(world==null || mold==null || mold.getItem()!=IEContent.itemMold || mold.hasTagCompound() || !valid(input))return null;
        int meta=mold.getItemDamage();
        if(meta<PortedPressPackingRecipes.PACK_FOUR || meta>PortedPressPackingRecipes.UNPACK)return null;
        int needed=meta==PortedPressPackingRecipes.PACK_FOUR?4:meta==PortedPressPackingRecipes.PACK_NINE?9:1;
        if(input.getMaxStackSize()<needed || (checkSize && input.stackSize<needed))return null;
        ItemStack result=craft(world,input,needed==4?2:needed==9?3:1);
        if(result==null)return null;
        if(meta==PortedPressPackingRecipes.UNPACK) {
            if(result.stackSize!=4 && result.stackSize!=9)return null;
            ItemStack reverse=craft(world,result,result.stackSize==4?2:3);
            if(reverse==null || reverse.stackSize!=1 || reverse.getItem()!=input.getItem()
                    || reverse.getItemDamage()!=input.getItemDamage() || !ItemStack.areItemStackTagsEqual(reverse,input))return null;
        }
        ItemStack sample=input.copy();sample.stackSize=needed;
        return new MetalPressRecipe(result,sample,mold.copy(),3200).setInputSize(needed);
    }
    /** Fixed and mod-registered press recipes retain priority. */
    public static MetalPressRecipe findAfterRegistered(World world,ItemStack mold,ItemStack input,boolean checkSize) {
        MetalPressRecipe fixed=MetalPressRecipe.findRecipe(mold,input,checkSize);
        if(fixed!=null)return fixed;
        // An undersized registered recipe must not be bypassed by the fallback.
        if(checkSize && MetalPressRecipe.findRecipe(mold,input,false)!=null)return null;
        return find(world,mold,input,checkSize);
    }
}
