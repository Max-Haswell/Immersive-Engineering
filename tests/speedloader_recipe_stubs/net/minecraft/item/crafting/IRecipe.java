package net.minecraft.item.crafting;
import net.minecraft.inventory.InventoryCrafting;import net.minecraft.item.ItemStack;import net.minecraft.world.World;
public interface IRecipe {boolean matches(InventoryCrafting i,World w);ItemStack getCraftingResult(InventoryCrafting i);int getRecipeSize();ItemStack getRecipeOutput();}
