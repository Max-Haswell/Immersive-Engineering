package net.minecraft.item;
import net.minecraft.block.Block;import net.minecraft.entity.player.EntityPlayer;import net.minecraft.world.World;
public class ItemBlock {
 public ItemBlock(Block block){}
 public boolean onItemUse(ItemStack s,EntityPlayer p,World w,int x,int y,int z,int side,float a,float b,float c){return true;}
 public boolean placeBlockAt(ItemStack s,EntityPlayer p,World w,int x,int y,int z,int side,float a,float b,float c,int meta){return true;}
}
