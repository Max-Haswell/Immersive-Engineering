package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IERecipes;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Later engineering, building and ammunition-supply recipes adapted to 1.7.10 metadata. */
public final class PortedEngineeringRecipes {
    private PortedEngineeringRecipes() {}
    private static ItemStack stack(ItemStack base,int amount,int meta) {
        ItemStack result=base.copy();result.stackSize=amount;result.setItemDamage(meta);return result;
    }
    /** Add 1.12 names without removing legacy names or changing existing stacks. */
    public static void registerMaterialOres(ItemStack material) {
        OreDictionary.registerOre("stickTreatedWood",stack(material,1,0));
        OreDictionary.registerOre("fiberHemp",stack(material,1,3));
        OreDictionary.registerOre("woodenGrip",stack(material,1,9));
        OreDictionary.registerOre("componentIron",stack(material,1,11));
        OreDictionary.registerOre("componentSteel",stack(material,1,12));
    }
    /** Add 1.12 ingredient alternatives; the original 1.7 recipes remain available. */
    public static void registerMaterialAlternatives(ItemStack material) {
        IERecipes.addShapelessOredictRecipe(new ItemStack(Items.string),"fiberHemp","fiberHemp","fiberHemp");
        IERecipes.addOredictRecipe(stack(material,1,4),"HHH","HSH","HHH",'H',"fiberHemp",'S',"stickWood");
        IERecipes.addOredictRecipe(stack(material,1,1)," S ","SBS","BSB",'B',"plankTreatedWood",'S',"stickTreatedWood");
        IERecipes.addOredictRecipe(stack(material,1,2),"BB ","SSB","SS ",'B',"plankTreatedWood",'S',"stickTreatedWood");
        IERecipes.addOredictRecipe(stack(material,1,9),"SS","IS","SS",'I',"ingotCopper",'S',"stickTreatedWood");
        IERecipes.addOredictRecipe(stack(material,1,7),"II",'I',"stickSteel");
        IERecipes.addOredictRecipe(stack(material,1,8)," I ","ICI"," I ",'I',"ingotSteel",'C',"componentIron");
    }
    /** Register the 1.7 fence under the 1.12 Ore Dictionary name. */
    public static void registerTreatedFenceOre(ItemStack decoration) {
        OreDictionary.registerOre("fenceTreatedWood",stack(decoration,1,1));
    }
    /** 1.12 wooden recipes mapped to their existing 1.7 blocks and material variants.
     * These are additive: existing 1.7 recipes and their costs remain unchanged. */
    public static void registerWoodenAlternatives(ItemStack material,ItemStack decoration,ItemStack device) {
        IERecipes.addOredictRecipe(stack(decoration,3,1),"WSW","WSW",'W',"plankTreatedWood",'S',"stickTreatedWood");
        IERecipes.addOredictRecipe(stack(decoration,6,5),"WWW"," S ","S S",'W',"plankTreatedWood",'S',"stickTreatedWood");
        IERecipes.addOredictRecipe(stack(decoration,4,6),"WW","WS",'W',"plankTreatedWood",'S',"stickTreatedWood");
        IERecipes.addOredictRecipe(stack(device,1,0),"F","F","S",'F',"fenceTreatedWood",'S',"bricksStone");
        IERecipes.addOredictRecipe(stack(device,1,5),"WWW","B F",'W',"plankTreatedWood",'B',"craftingTableWood",'F',"fenceTreatedWood");
        IERecipes.addOredictRecipe(stack(device,1,1)," P ","PIP"," P ",'P',stack(material,1,1),'I',"ingotSteel");
        IERecipes.addOredictRecipe(stack(device,1,2),"PPP","PIP","PPP",'P',stack(material,1,2),'I',"ingotIron");
    }
    /** Later Ore Dictionary names for existing 1.7 components. */
    public static void registerMachineOres(ItemStack material,ItemStack decoration) {
        OreDictionary.registerOre("elecTube",stack(material,1,17));
        OreDictionary.registerOre("blockSheetmetalIron",stack(decoration,1,10));
    }
    /** 1.12 machine recipes adapted to the 1.7 block metadata; legacy recipes remain. */
    public static void registerMachineAlternatives(ItemStack device,ItemStack device2,ItemStack decoration,ItemStack insulator) {
        IERecipes.addOredictRecipe(stack(device,4,0)," I ","BIB","BIB",'I',"ingotCopper",'B',Blocks.hardened_clay);
        IERecipes.addOredictRecipe(stack(device,4,2)," I ","BIB","BIB",'I',"ingotIron",'B',Blocks.hardened_clay);
        IERecipes.addOredictRecipe(stack(device,4,6)," I ","BIB","BIB",'I',"ingotAluminum",'B',Blocks.hardened_clay);
        IERecipes.addOredictRecipe(stack(device,8,5)," I ","BIB","BIB",'I',"ingotAluminum",'B',insulator.copy());
        IERecipes.addOredictRecipe(stack(decoration,8,8),"ISI","I I",'I',"ingotSteel",'S',"stickSteel");
        IERecipes.addOredictRecipe(stack(device2,8,5),"PPP","   ","PPP",'P',"plateIron");
        IERecipes.addOredictRecipe(stack(device2,1,6)," I ","ICI","PPP",'I',"plateIron",'C',"componentIron",'P',stack(device2,1,5));
        IERecipes.addOredictRecipe(stack(device2,1,11),"SSS","S S","SHS",'S',"blockSheetmetalIron",'H',stack(device,1,12));
        IERecipes.addOredictRecipe(stack(device2,3,3)," I ","PTP","IRI",'P',"paneGlass",'I',"plateIron",'T',"elecTube",'R',"dustRedstone");
        IERecipes.addOredictRecipe(stack(device,1,14),"SFS","SFS","BFB",'F',"fenceSteel",'S',"scaffoldingSteel",'B',stack(decoration,1,7));
    }
    /** Machine blocks and skyhook use equivalent 1.7 metadata, not the 1.12 block ids. */
    public static void registerComponentAlternatives(ItemStack decoration,ItemStack skyhook) {
        IERecipes.addOredictRecipe(stack(decoration,2,7),"IGI","CCC","IGI",'I',"ingotIron",'C',"ingotCopper",'G',"componentIron");
        IERecipes.addOredictRecipe(stack(decoration,2,5),"IGI","PEP","IGI",'I',"ingotSteel",'E',"ingotElectrum",'G',"componentSteel",'P',Blocks.piston);
        IERecipes.addOredictRecipe(stack(decoration,3,2)," I ","PGP"," I ",'G',"glowstone",'I',"plateIron",'P',"paneGlass");
        IERecipes.addOredictRecipe(stack(skyhook,1,0),"II ","IC "," GG",'C',"componentIron",'I',"ingotSteel",'G',"woodenGrip");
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
