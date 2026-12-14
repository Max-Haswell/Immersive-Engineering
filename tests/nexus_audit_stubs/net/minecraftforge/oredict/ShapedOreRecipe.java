package net.minecraftforge.oredict;
import net.minecraft.item.ItemStack;import net.minecraft.item.crafting.IRecipe;import java.util.*;
public class ShapedOreRecipe implements IRecipe {
 private ItemStack output;private Object[] input;
 public ShapedOreRecipe(ItemStack o,Object... in){
  output=o;
  if(in.length>0 && in[0] instanceof String[]){String[] rows=(String[])in[0];Map<Character,Object> vals=new HashMap<Character,Object>();for(int i=1;i<in.length;i+=2)vals.put((Character)in[i],in[i+1]);input=new Object[rows.length*rows[0].length()];for(int y=0;y<rows.length;y++)for(int x=0;x<rows[y].length();x++)input[y*rows[y].length()+x]=vals.get(rows[y].charAt(x));}else input=in;
 }
 public ItemStack getRecipeOutput(){return output;}public Object[] getInput(){return input;}
}
