import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.ShapedOreRecipe;
import blusunrize.immersiveengineering.common.crafting.ArcRecyclingThreadHandler;

public class ArcRecyclingEmptyOreTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        ItemStack output=new ItemStack(new ItemTool(),1);
        ItemStack metal=new ItemStack(new Item(),1);
        ArrayList<ItemStack> empty=new ArrayList<ItemStack>();
        ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>(); alternatives.add(metal);
        IRecipe invalid=new ShapedOreRecipe(output,new Object[]{metal,empty});
        IRecipe valid=new ShapedOreRecipe(output,new Object[]{null,alternatives,metal});
        check(ArcRecyclingThreadHandler.getRecycleCalculation(output,invalid)==null);
        check(ArcRecyclingThreadHandler.getRecycleCalculation(output,valid)!=null);
        for (int i=0;i<100;i++) {
            ArcRecyclingThreadHandler.RegistryIterationThread worker=new ArcRecyclingThreadHandler.RegistryIterationThread(Arrays.asList(invalid,valid),0,2);
            worker.join();
            // A worker that dies at the empty list would never evaluate the second recipe.
            java.lang.reflect.Field field=worker.getClass().getDeclaredField("calculatedOutputs"); field.setAccessible(true);
            check(((java.util.List<?>)field.get(worker)).size()==1);
        }
    }
}
