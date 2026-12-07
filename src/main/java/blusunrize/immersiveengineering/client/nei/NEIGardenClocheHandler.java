package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import java.awt.Rectangle;
import java.awt.Point;
import java.util.ArrayList;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import blusunrize.immersiveengineering.client.gui.GuiGardenCloche;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.GuiRecipe;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.IFluidContainerItem;
import org.lwjgl.opengl.GL11;

/** Discovery only: soil and seed remain in the machine and are not crafting ingredients. */
public final class NEIGardenClocheHandler extends TemplateRecipeHandler
{
    private final class CachedCloche extends CachedRecipe
    {
        private final PositionedStack seed,soil,output,fertilizer;
        private final int speed,reset,divisor;
        private final boolean fertilizerEffective;
        private final FluidStack fluid;
        private final float fluidMultiplier;
        private final List<PositionedStack> other=new ArrayList<PositionedStack>();
        CachedCloche(ItemStack seed,ItemStack soil,ItemStack[] outputs,ItemStack fertilizer,FluidStack fluid,int speed,int reset,int divisor,boolean fertilizerEffective)
        {
            this.seed=new PositionedStack(seed,57,26); this.soil=new PositionedStack(soil,57,46);
            this.speed=speed; this.reset=reset; this.divisor=divisor; this.fertilizerEffective=fertilizerEffective; this.fluid=fluid==null ? null : fluid.copy();
            this.fluidMultiplier=fluid==null ? 0f : GardenClocheFluidFertilizer.findMultiplier(fluid.getFluid());
            this.fertilizer=fertilizer==null ? null : new PositionedStack(fertilizer,3,51);
            output=new PositionedStack(outputs[0],111,26);
            for(int i=1;i<outputs.length;i++) other.add(new PositionedStack(outputs[i],111+(i%2)*18,26+(i/2)*18));
        }
        @Override public List<PositionedStack> getIngredients()
        { return getCycledIngredients(cycleticks/20,fertilizer==null ? Arrays.asList(seed,soil) : Arrays.asList(seed,soil,fertilizer)); }
        @Override public PositionedStack getResult(){return output;}
        @Override public List<PositionedStack> getOtherStacks(){return other;}
    }
    private static final class Entry
    {
        final ItemStack seed,soil; final ItemStack[] outputs; final int speed,reset,divisor; final boolean fertilizerEffective;
        Entry(ItemStack seed,ItemStack soil,ItemStack[] outputs,int speed,int reset,int divisor,boolean fertilizerEffective)
        {this.seed=seed;this.soil=soil;this.outputs=outputs;this.speed=speed;this.reset=reset;this.divisor=divisor;this.fertilizerEffective=fertilizerEffective;}
    }
    /** Limits what an Item callback can add; this does not make arbitrary mod code safe. */
    private static final class BoundedSubItems extends AbstractList<ItemStack>
    {
        private final List<ItemStack> values=new ArrayList<ItemStack>();
        @Override public ItemStack get(int index) { return values.get(index); }
        @Override public int size() { return values.size(); }
        @Override public void add(int index,ItemStack value) { if(values.size()<32) values.add(index,value); }
    }
    private static boolean hasMetadata(List<ItemStack> values,int metadata)
    { for(ItemStack value:values) if(value.getItemDamage()==metadata) return true; return false; }
    /** Bounded examples for wildcard metadata, plus real creative variants and the requested item. */
    private static List<ItemStack> candidates(ItemStack expected, ItemStack requested, Map<Item,List<ItemStack>> cache)
    {
        List<ItemStack> values=new ArrayList<ItemStack>();
        if(expected.getItemDamage()!=OreDictionary.WILDCARD_VALUE) { values.add(expected.copy()); return values; }
        if(requested!=null && requested.getItem()==expected.getItem()
                && requested.getItemDamage()!=OreDictionary.WILDCARD_VALUE
                && ItemStack.areItemStackTagsEqual(expected,requested))
        {
            ItemStack copy=expected.copy(); copy.setItemDamage(requested.getItemDamage()); values.add(copy);
        }
        // Some modded variants use metadata above 15. Probe bounded creative examples,
        // retaining exact recipe NBT and never interpreting a wildcard as a concrete item.
        if(expected.getItem() instanceof Item)
        {
            Item item=(Item)expected.getItem(); List<ItemStack> variants=cache.get(item);
            if(variants==null)
            {
                BoundedSubItems collected=new BoundedSubItems();
                try { item.getSubItems(item,item.getCreativeTab(),collected); } catch(RuntimeException ignored) { /* retain examples already returned */ }
                variants=new ArrayList<ItemStack>();
                for(ItemStack stack:collected) variants.add(stack==null ? null : stack.copy());
                cache.put(item,variants);
            }
            for(ItemStack variant:variants)
            {
                if(variant==null || variant.getItem()!=item || variant.stackSize<=0
                        || variant.getItemDamage()==OreDictionary.WILDCARD_VALUE
                        || !ItemStack.areItemStackTagsEqual(expected,variant) || hasMetadata(values,variant.getItemDamage())) continue;
                ItemStack copy=expected.copy();copy.setItemDamage(variant.getItemDamage());values.add(copy);
            }
        }
        for(int metadata=0;metadata<16;metadata++)
        {
            if(hasMetadata(values,metadata)) continue;
            ItemStack copy=expected.copy(); copy.setItemDamage(metadata); values.add(copy);
        }
        return values;
    }
    private static boolean sameInput(ItemStack requested, ItemStack sample)
    {
        return requested!=null && requested.getItem()==sample.getItem()
                && requested.getItemDamage()==sample.getItemDamage()
                && ItemStack.areItemStackTagsEqual(requested,sample);
    }
    /** Respect the same NBT sensitivity as the machine's recipe lookup. */
    private static boolean searchMatch(ItemStack requested, ItemStack sample)
    {
        return requested!=null && sample!=null && requested.stackSize>0 && sample.stackSize>0
                && requested.getItem()==sample.getItem()
                && (requested.getItemDamage()==OreDictionary.WILDCARD_VALUE
                    || sample.getItemDamage()==OreDictionary.WILDCARD_VALUE
                    || requested.getItemDamage()==sample.getItemDamage())
                && ItemStack.areItemStackTagsEqual(requested,sample);
    }
    private static Entry example(GardenClocheRecipe recipe, ItemStack requested, Map<Item,List<ItemStack>> cache)
    {
        List<ItemStack> seeds=candidates(recipe.getSeed(),requested,cache), soils=new ArrayList<ItemStack>();
        if(recipe.getSoilOre()!=null && requested!=null && requested.getItemDamage()!=OreDictionary.WILDCARD_VALUE && recipe.matchesSoil(requested))
            soils.add(requested.copy());
        for(ItemStack sample:recipe.getSoilExamples())
        {
            for(ItemStack candidate:candidates(sample,requested,cache))
            {
                if(soils.size()>=64) break;
                soils.add(candidate);
            }
            if(soils.size()>=64) break;
        }
        for(ItemStack seed:seeds) for(ItemStack soil:soils)
        {
            if(requested!=null && !searchMatch(requested,seed) && !searchMatch(requested,soil)) continue;
            if(TileEntityGardenCloche.builtinHarvest(seed,soil)==null && GardenClocheRecipe.find(seed,soil)==recipe)
                return new Entry(seed,soil,recipe.getOutputs(),recipe.getGrowthPercent(),recipe.getResetPercent(),recipe.getGrowthDivisor(),recipe.isFertilizerEffective());
        }
        return null;
    }
    private static List<Entry> recipes(ItemStack requested, ItemStack result)
    {
        List<Entry> entries=new ArrayList<Entry>();
        Map<Item,List<ItemStack>> variants=new IdentityHashMap<Item,List<ItemStack>>();
        ItemStack[] seeds={new ItemStack(Items.wheat_seeds),new ItemStack(Items.carrot),new ItemStack(Items.potato),
            new ItemStack(IEContent.itemSeeds),new ItemStack(Items.pumpkin_seeds),new ItemStack(Items.melon_seeds),
            new ItemStack(Items.nether_wart),new ItemStack(Items.reeds),new ItemStack(Blocks.cactus),
            new ItemStack(Blocks.red_mushroom),new ItemStack(Blocks.brown_mushroom)};
        ItemStack[] soils={new ItemStack(Blocks.dirt,1,0),new ItemStack(Blocks.dirt,1,1),new ItemStack(Blocks.dirt,1,2),
            new ItemStack(Blocks.sand,1,0),new ItemStack(Blocks.sand,1,1),new ItemStack(Blocks.soul_sand),new ItemStack(Blocks.mycelium)};
        List<ItemStack> builtinSeeds=new ArrayList<ItemStack>(Arrays.asList(seeds));
        List<ItemStack> builtinSoils=new ArrayList<ItemStack>(Arrays.asList(soils));
        if(requested!=null && requested.stackSize>0 && requested.getItemDamage()!=OreDictionary.WILDCARD_VALUE)
        {
            boolean seedPresent=false, soilPresent=false;
            for(ItemStack seed:seeds) if(sameInput(requested,seed)) { seedPresent=true; break; }
            for(ItemStack soil:soils) if(sameInput(requested,soil)) { soilPresent=true; break; }
            if(!seedPresent) builtinSeeds.add(requested.copy());
            if(!soilPresent) builtinSoils.add(requested.copy());
        }
        for(ItemStack seed:builtinSeeds) for(ItemStack soil:builtinSoils)
        {
            if(requested!=null && !searchMatch(requested,seed) && !searchMatch(requested,soil)) continue;
            ItemStack[] outputs=TileEntityGardenCloche.builtinHarvest(seed,soil);
            if(outputs!=null && (result==null || matchesOutput(result,outputs))) entries.add(new Entry(seed,soil,outputs,100,
                    seed.getItem()==Items.pumpkin_seeds || seed.getItem()==Items.melon_seeds ? 50 : 0,1,true));
        }
        for(GardenClocheRecipe recipe:GardenClocheRecipe.getRecipes())
        {
            if(result!=null && !matchesOutput(result,recipe.getOutputs())) continue;
            if(requested!=null && !searchMatch(requested,recipe.getSeed()) && recipe.getSoilOre()==null && !searchMatch(requested,recipe.getSoil())) continue;
            if(requested!=null && !searchMatch(requested,recipe.getSeed()) && recipe.getSoilOre()!=null
                    && requested.getItemDamage()!=OreDictionary.WILDCARD_VALUE && !recipe.matchesSoil(requested)) continue;
            Entry entry=example(recipe,requested,variants);
            if(entry!=null) entries.add(entry);
        }
        return entries;
    }
    private static boolean matchesOutput(ItemStack requested,ItemStack[] outputs)
    {
        for(ItemStack output:outputs) if(searchMatch(requested,output)) return true;
        return false;
    }
    private void add(Entry entry){arecipes.add(new CachedCloche(entry.seed,entry.soil,entry.outputs,null,null,entry.speed,entry.reset,entry.divisor,entry.fertilizerEffective));}
    private void addWithFertilizer(Entry entry,ItemStack fertilizer)
    {
        ItemStack one=fertilizer.copy();one.stackSize=1;
        arecipes.add(new CachedCloche(entry.seed,entry.soil,entry.outputs,one,null,entry.speed,entry.reset,entry.divisor,entry.fertilizerEffective));
    }
    private void addWithFluid(Entry entry,FluidStack fluid)
    { arecipes.add(new CachedCloche(entry.seed,entry.soil,entry.outputs,null,fluid,entry.speed,entry.reset,entry.divisor,entry.fertilizerEffective)); }
    private void addFluidUsage(FluidStack fluid)
    {
        if(fluid==null || fluid.amount<=0 || GardenClocheFluidFertilizer.findMultiplier(fluid.getFluid())<=0f) return;
        for(Entry entry:recipes(null,null)) addWithFluid(entry,fluid);
    }
    @Override public void loadUsageRecipes(String id,Object... values)
    {
        if("liquid".equals(id))
        {
            if(values!=null && values.length>0 && values[0] instanceof FluidStack) addFluidUsage((FluidStack)values[0]);
            return;
        }
        if("item".equals(id))
        {
            if(values!=null && values.length>0 && values[0] instanceof ItemStack) loadUsageRecipes((ItemStack)values[0]);
            return;
        }
        super.loadUsageRecipes(id,values);
    }
    @Override public void loadCraftingRecipes(String id,Object... results)
    {
        if(getOverlayIdentifier().equals(id)){for(Entry entry:recipes(null,null)) add(entry);}
        else super.loadCraftingRecipes(id,results);
    }
    @Override public void loadCraftingRecipes(ItemStack result)
    {
        if(result==null) return;
        for(Entry entry:recipes(null,result)) add(entry);
    }
    @Override public void loadUsageRecipes(ItemStack ingredient)
    {
        if(ingredient==null) return;
        for(Entry entry:recipes(ingredient,null))
            if(searchMatch(ingredient,entry.seed) || searchMatch(ingredient,entry.soil)) add(entry);
        if(TileEntityGardenCloche.fertilizerMultiplier(ingredient)>0f)
            for(Entry entry:recipes(null,null)) addWithFertilizer(entry,ingredient);
        // Registry lookup is discovery only; it does not drain or insert the container.
        if(ingredient.stackSize>0)
        {
            try
            {
                FluidStack fluid=FluidContainerRegistry.getFluidForFilledItem(ingredient);
                if(fluid==null && ingredient.getItem() instanceof IFluidContainerItem)
                    fluid=((IFluidContainerItem)ingredient.getItem()).getFluid(ingredient.copy());
                addFluidUsage(fluid);
            }
            catch(RuntimeException ignored) { /* a broken container must not hide item recipes */ }
        }
    }
    @Override public String getRecipeName(){return StatCollector.translateToLocal("tile.ImmersiveEngineering.gardenCloche.name");}
    @Override public String getGuiTexture(){return "immersiveengineering:textures/gui/belljar.png";}
    @Override public String getOverlayIdentifier(){return "ieGardenCloche";}
    @Override public Class<? extends GuiContainer> getGuiClass(){return GuiGardenCloche.class;}
    @Override public int recipiesPerPage(){return 2;}
    @Override public void loadTransferRects(){transferRects.add(new RecipeTransferRect(new Rectangle(78,24,24,22),getOverlayIdentifier()));}
    @Override public List<String> handleTooltip(GuiRecipe<?> gui,List<String> tooltip,int recipe)
    {
        if(recipe>=0 && recipe<arecipes.size())
        {
            CachedCloche cached=(CachedCloche)arecipes.get(recipe);
            Point mouse=gui.getRecipeMousePosition(recipe);
            if(cached.fluid!=null && mouse.x>=3 && mouse.x<19 && mouse.y>=0 && mouse.y<47)
            {
                tooltip.add(cached.fluid.getLocalizedName());
                tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.gardenCloche.baseFluidMultiplier")+": ×"+cached.fluidMultiplier);
            }
        }
        return super.handleTooltip(gui,tooltip,recipe);
    }
    @Override public void drawBackground(int recipe)
    {
        GL11.glColor4f(1,1,1,1);changeTexture(getGuiTexture());drawTexturedModalRect(-5,0,0,8,176,68);
        CachedCloche cached=(CachedCloche)arecipes.get(recipe);
        if(cached.fluid!=null) ClientUtils.drawRepeatedFluidStackIcon(cached.fluid,3,0,16,47);
        if(!cached.fertilizerEffective) ClientUtils.font().drawString(StatCollector.translateToLocal("desc.ImmersiveEngineering.gardenCloche.noFertilizerEffect"),72,22,0xffffff,true);
        if(cached.speed!=100 || cached.reset!=0 || cached.divisor!=1)
        {
            ClientUtils.font().drawString(StatCollector.translateToLocal("desc.ImmersiveEngineering.gardenCloche.cropSpeed")+" "+cached.speed+"%"+(cached.divisor==1 ? "" : " / "+cached.divisor),72,2,0xffffff,true);
            ClientUtils.font().drawString(StatCollector.translateToLocal("desc.ImmersiveEngineering.gardenCloche.cropReset")+" "+cached.reset+"%",72,12,0xffffff,true);
        }
    }
}
