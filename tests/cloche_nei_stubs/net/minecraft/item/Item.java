package net.minecraft.item;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
public class Item {
 public int getItemStackLimit(ItemStack stack){return 64;}
 public CreativeTabs getCreativeTab(){return null;}
 public void getSubItems(Item item,CreativeTabs tab,List list){}
}
