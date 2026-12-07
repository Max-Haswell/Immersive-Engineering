import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public final class GardenClocheFertilizerTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Object item = new Object(), other = new Object();
        ItemStack registered = new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE, "tag");
        GardenClocheFertilizer.register(registered, 1.5f);
        registered.stackSize = 0;
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(item, 1, 3, "tag")) == 1.5f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(item, 1, 3, null)) == 0f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(other, 1, 3, "tag")) == 0f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(item, 0, 3, "tag")) == 0f);
        Object oreItem=new Object(); ItemStack oreStack=new ItemStack(oreItem,1,12,"custom");
        GardenClocheFertilizer ore=GardenClocheFertilizer.createOreEntry("fertilizerTest",2f);
        GardenClocheFertilizer.registerEntry(ore);check(GardenClocheFertilizer.findMultiplier(oreStack)==0f);
        OreDictionary.registerOre("fertilizerTest",new ItemStack(oreItem,1,OreDictionary.WILDCARD_VALUE,null));
        check(GardenClocheFertilizer.findMultiplier(oreStack)==2f);
        GardenClocheFertilizer later=GardenClocheFertilizer.createEntry(oreStack,3f);GardenClocheFertilizer.registerEntry(later);
        check(GardenClocheFertilizer.findMultiplier(oreStack)==2f);
        GardenClocheFertilizer.removeEntry(ore);check(GardenClocheFertilizer.findMultiplier(oreStack)==3f);
        GardenClocheFertilizer.removeEntry(later);check(GardenClocheFertilizer.findMultiplier(oreStack)==0f);
        try { GardenClocheFertilizer.createOreEntry(" ",2f);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheFertilizer.createOreEntry("fertilizerTest",Float.NaN);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        for (float bad : new float[]{Float.NaN, Float.POSITIVE_INFINITY, 0.9f, 4.1f}) {
            try { GardenClocheFertilizer.register(new ItemStack(other,1,0,null), bad); throw new AssertionError(); }
            catch (IllegalArgumentException expected) { }
        }
    }
}
