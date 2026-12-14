package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IERecipes;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Later engineering, building and ammunition-supply recipes adapted to 1.7.10 metadata. */
public final class PortedEngineeringRecipes {
    private PortedEngineeringRecipes() {}
    private static ItemStack stack(ItemStack base,int amount,int meta) {
        ItemStack result=base.copy();result.stackSize=amount;result.setItemDamage(meta);return result;
    }
    public static void registerScaffoldingOres(ItemStack decoration) {
        OreDictionary.registerOre("scaffoldingSteel",stack(decoration,1,1));
        OreDictionary.registerOre("scaffoldingSteel",stack(decoration,1,11));
        OreDictionary.registerOre("scaffoldingAluminum",stack(decoration,1,13));
        OreDictionary.registerOre("scaffoldingAluminum",stack(decoration,1,14));
    }
    public static void register(ItemStack material,ItemStack decoration,ItemStack upgrade) {
        IERecipes.addOredictRecipe(stack(material,1,11),"I I"," C ","I I",'I',"plateIron",'C',"ingotCopper");
        IERecipes.addOredictRecipe(stack(material,1,12),"I I"," C ","I I",'I',"plateSteel",'C',"ingotCopper");
        for(int i=0;i<2;i++) {
            String metal=i==0?"Steel":"Aluminum";
            int fence=i==0?0:12,scaffold=i==0?1:13,arm=i==0?3:15;
            IERecipes.addOredictRecipe(stack(decoration,3,fence),"IRI","IRI",'I',"ingot"+metal,'R',"stick"+metal);
            IERecipes.addOredictRecipe(stack(decoration,6,scaffold),"III"," R ","R R",'I',"ingot"+metal,'R',"stick"+metal);
            IERecipes.addOredictRecipe(stack(decoration,4,arm),"SSS","SS ","S  ",'S',"scaffolding"+metal);
        }
        IERecipes.addOredictRecipe(stack(upgrade,1,6),"TTT","RWR",'T',"electronTube",'R',"stickSteel",'W',"wireCopper");
        IERecipes.addShapelessOredictRecipe(new ItemStack(Items.gunpowder,4,0),"dustSaltpeter","dustSaltpeter","dustSaltpeter","dustSaltpeter","dustSulfur","charcoal");
        if(OreDictionary.doesOreNameExist("dustCharcoal") && !OreDictionary.getOres("dustCharcoal").isEmpty())
            IERecipes.addShapelessOredictRecipe(new ItemStack(Items.gunpowder,4,0),"dustSaltpeter","dustSaltpeter","dustSaltpeter","dustSaltpeter","dustSulfur","dustCharcoal");
    }
}
