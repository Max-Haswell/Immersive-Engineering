package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.IELogger;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Optional audit followed by conservative, partial recipe synchronization. */
public final class NexusRegistryAudit {
    private NexusRegistryAudit() {}
    private static Item blockItem(Block block){return block==null?null:Item.getItemFromBlock(block);}
    private static boolean registered(String name,Item item,int metadata) {
        if(item==null)return false;
        for(ItemStack s:OreDictionary.getOres(name))
            if(s!=null && s.getItem()==item && s.getItemDamage()==metadata && !s.hasTagCompound())return true;
        return false;
    }
    public static void run() {
        NexusRecyclingSync.configure(null);
        if(!Loader.isModLoaded("haswellnexus"))return;
        Item copper=blockItem(GameRegistry.findBlock("haswellnexus","ore_copper"));
        Item lead=blockItem(GameRegistry.findBlock("haswellnexus","ore_lead"));
        Item ingot=GameRegistry.findItem("haswellnexus","ingot");
        if(!registered("oreCopper",copper,0) || !registered("oreLead",lead,0)
                || !registered("ingotCopper",ingot,0) || !registered("ingotLead",ingot,2)) {
            IELogger.warn("Haswell Nexus integration is inactive: required Ore Dictionary entries are missing. No recipes or NEI entries changed.");return;
        }
        NexusStackMapping mapping;
        try {mapping=new NexusStackMapping(blockItem(IEContent.blockOres),IEContent.itemMetal,copper,lead,ingot);}
        catch(IllegalArgumentException invalid) {
            IELogger.warn("Haswell Nexus integration is inactive: missing or overlapping registry entries. No recipes or NEI entries changed.");return;
        }
        NexusAuditCounts count=new NexusAuditCounts(mapping);
        int errors=0;
        for(Object entry:CraftingManager.getInstance().getRecipeList()) {
            if(!(entry instanceof IRecipe)){errors++;continue;}
            try {count.inspect(((IRecipe)entry).getRecipeOutput());}catch(RuntimeException failure){errors++;}
        }
        for(Object value:FurnaceRecipes.smelting().getSmeltingList().values()) {
            if(value instanceof ItemStack)count.inspect((ItemStack)value);else errors++;
        }
        for(ExcavatorHandler.MineralMix mix:ExcavatorHandler.mineralList.keySet())
            if(mix!=null && mix.oreOutput!=null)for(ItemStack ore:mix.oreOutput)count.inspect(ore);
        for(ArcFurnaceRecipe r:ArcFurnaceRecipe.recipeList)if(r!=null){count.inspect(r.output);count.inspect(r.slag);}
        for(CrusherRecipe r:CrusherRecipe.recipeList)if(r!=null){count.inspect(r.output);if(r.secondaryOutput!=null)for(net.minecraft.item.ItemStack s:r.secondaryOutput)count.inspect(s);}
        for(MetalPressRecipe r:MetalPressRecipe.recipeList.values())if(r!=null)count.inspect(r.output);
        for(CokeOvenRecipe r:CokeOvenRecipe.recipeList)if(r!=null)count.inspect(r.output);
        for(BlastFurnaceRecipe r:BlastFurnaceRecipe.recipeList)if(r!=null){count.inspect(r.output);count.inspect(r.slag);}
        for(BottlingMachineRecipe r:BottlingMachineRecipe.recipeList)if(r!=null)count.inspect(r.output);
        for(BlueprintCraftingRecipe r:BlueprintCraftingRecipe.recipeList.values())if(r!=null)count.inspect(r.output);
        for(DieselHandler.SqueezerRecipe r:DieselHandler.squeezerList)if(r!=null)count.inspect(r.output);
        for(DieselHandler.FermenterRecipe r:DieselHandler.fermenterList)if(r!=null)count.inspect(r.output);
        for(GardenClocheRecipe r:GardenClocheRecipe.getRecipes())if(r!=null)for(net.minecraft.item.ItemStack s:r.getOutputs())count.inspect(s);
        IELogger.info("Haswell Nexus preliminary read-only audit: "+count.matches()+" legacy output(s), "+count.unsafe()+" unsafe stack(s), "+errors+" unreadable crafting recipe(s). Dynamically generated recycling, worldgen and other dynamic outputs are not covered.");
        int copperDone=NexusFurnaceSync.syncMetal(mapping,copper,0);
        int leadDone=NexusFurnaceSync.syncMetal(mapping,lead,2);
        NexusStackMapping enabled=mapping.restrict(copperDone==1,leadDone==1);
        NexusRecyclingSync.configure(enabled);
        int preferences=NexusPreferenceSync.synchronize(enabled);
        int arcs=NexusArcSync.synchronize(enabled);
        int presses=NexusPressSync.synchronize(enabled);
        int crafts=NexusCraftingSync.synchronize(enabled);
        int vanilla=NexusVanillaCraftingSync.synchronize(enabled);
        int machines=NexusMachineSync.synchronize(enabled);
        int blueprints=NexusBlueprintSync.synchronize(enabled);
        int mixers=NexusMixerSync.synchronize(enabled);
        int cloche=NexusClocheSync.synchronize(enabled);
        IELogger.info("Haswell Nexus preferred legacy ore/ingot stacks updated: "+preferences+"; standard arc recipes synchronized: "+arcs+", fixed press recipes synchronized: "+presses+", Forge crafting recipes synchronized: "+crafts+", vanilla crafting recipes synchronized: "+vanilla+", other standard machine recipes synchronized: "+machines+", blueprints: "+blueprints+", mixers: "+mixers+", cloche outputs: "+cloche+". Most dynamic and custom recipes remain unchanged.");
        IELogger.info("Haswell Nexus furnace synchronization: copper="+(copperDone==1?"done":"skipped")+", lead="+(leadDone==1?"done":"skipped")+"; other managers are only partially synchronized.");
        IELogger.warn("Haswell Nexus integration is incomplete: crafting, other machines, custom dynamic recipes and NEI are not fully synchronized.");
    }
}
