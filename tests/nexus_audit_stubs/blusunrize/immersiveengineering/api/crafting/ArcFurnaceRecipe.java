package blusunrize.immersiveengineering.api.crafting;
import java.util.*;import net.minecraft.item.ItemStack;
public class ArcFurnaceRecipe {
 public ItemStack output,slag;public Object input;public String oreInputString,specialRecipeType;public Object[] additives;public int time,energyPerTick;
 public static List<ArcFurnaceRecipe> recipeList=new ArrayList<ArcFurnaceRecipe>();
 public ArcFurnaceRecipe(ItemStack out,Object in,ItemStack slag,int time,int energy,Object... adds){output=out;input=in;oreInputString=in instanceof String?(String)in:null;this.slag=slag;this.time=time;energyPerTick=energy;additives=adds;}
 public ArcFurnaceRecipe(){}
}
