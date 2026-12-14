package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IERecipes;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Later IE wire materials and additive coil recipes for the 1.7.10 registries. */
public final class PortedWireRecipes {
    private PortedWireRecipes() {}
    private static ItemStack stack(ItemStack base,int count,int meta) {
        ItemStack result=base.copy(); result.stackSize=count; result.setItemDamage(meta); return result;
    }
    public static void registerOres(ItemStack material) {
        OreDictionary.registerOre("wireCopper",stack(material,1,19));
        OreDictionary.registerOre("wireElectrum",stack(material,1,20));
        OreDictionary.registerOre("wireAluminum",stack(material,1,21));
        OreDictionary.registerOre("wireSteel",stack(material,1,22));
    }
    /** Plate cutting uses Forge container remainders for registered cutters. */
    public static void registerCutting(ItemStack material) {
        IERecipes.addShapelessOredictRecipe(stack(material,1,19),"plateCopper","listCutters");
        IERecipes.addShapelessOredictRecipe(stack(material,1,20),"plateElectrum","listCutters");
        IERecipes.addShapelessOredictRecipe(stack(material,1,21),"plateAluminum","listCutters");
        IERecipes.addShapelessOredictRecipe(stack(material,1,22),"plateSteel","listCutters");
    }
    public static void registerCoils(ItemStack coil) {
        IERecipes.addOredictRecipe(stack(coil,4,0), " I ","ISI"," I ", 'I',"wireCopper", 'S',"stickWood");
        IERecipes.addOredictRecipe(stack(coil,4,1), " I ","ISI"," I ", 'I',"wireElectrum", 'S',"stickWood");
        IERecipes.addOredictRecipe(stack(coil,4,2), " I ","ASA"," I ", 'I',"wireSteel", 'A',"wireAluminum", 'S',"stickWood");
        IERecipes.addOredictRecipe(stack(coil,4,2), " A ","ISI"," A ", 'I',"wireSteel", 'A',"wireAluminum", 'S',"stickWood");
        IERecipes.addOredictRecipe(stack(coil,4,4), " I ","ISI"," I ", 'I',"wireSteel", 'S',"stickWood");
    }
}
