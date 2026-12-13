package net.minecraft.item;
import net.minecraft.block.Block;import net.minecraft.entity.player.EntityPlayer;import net.minecraft.world.World;
public class ItemBlock {
 protected final Block field_150939_a;public ItemBlock(Block block){field_150939_a=block;}
 public void addInformation(ItemStack stack,EntityPlayer player,java.util.List lines,boolean advanced){}
 public boolean onItemUse(ItemStack s,EntityPlayer p,World w,int x,int y,int z,int side,float a,float b,float c){if(placeBlockAt(s,p,w,x,y,z,side,a,b,c,0))s.stackSize--;return true;}
 public boolean placeBlockAt(ItemStack s,EntityPlayer p,World w,int x,int y,int z,int side,float a,float b,float c,int meta){return true;}
}
