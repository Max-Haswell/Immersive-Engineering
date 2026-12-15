import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheThermalFertilizers;
import net.minecraft.item.ItemStack;

public final class GardenClocheThermalFertilizersTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Object material = new Object(), other = new Object();
        check(!GardenClocheThermalFertilizers.register(null));
        check(!GardenClocheThermalFertilizers.register(new ItemStack(material,0,0,null)));
        ItemStack input = new ItemStack(material,3,0,null);
        check(GardenClocheThermalFertilizers.register(input));
        check(input.stackSize==3 && input.getItemDamage()==0);
        int count=GardenClocheFertilizer.getEntries().size();
        check(GardenClocheThermalFertilizers.register(input) && GardenClocheFertilizer.getEntries().size()==count);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(material,1,516,null))==1.5f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(material,1,517,null))==1.75f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(material,1,515,null))==0f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(material,1,518,null))==0f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(other,1,516,null))==0f);
        check(GardenClocheFertilizer.findMultiplier(new ItemStack(material,1,516,"nbt"))==0f);
        Object existing=new Object();ItemStack prior=new ItemStack(existing,1,516,null);
        GardenClocheFertilizer.register(prior,2.5f);int before=GardenClocheFertilizer.getEntries().size();
        check(GardenClocheThermalFertilizers.register(new ItemStack(existing,1,0,null)));
        check(GardenClocheFertilizer.getEntries().size()==before+1 && GardenClocheFertilizer.findMultiplier(prior)==2.5f);

    }
}
