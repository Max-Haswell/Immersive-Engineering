package blusunrize.immersiveengineering.common;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
public class IERecipes {
 public static final List<ItemStack> outputs=new ArrayList<ItemStack>();
 public static final List<Object[]> inputs=new ArrayList<Object[]>();
 public static void addShapelessOredictRecipe(ItemStack output,Object... input){outputs.add(output);inputs.add(input);}
 public static void addOredictRecipe(ItemStack output,Object... input){outputs.add(output);inputs.add(input);}
}
