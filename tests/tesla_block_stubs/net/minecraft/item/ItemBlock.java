package net.minecraft.item;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
public class ItemBlock extends Item {
 protected final Block field_150939_a;
 public ItemBlock(Block b){super(b);field_150939_a=b;}
 public void addInformation(ItemStack s,EntityPlayer p,java.util.List lines,boolean advanced){}
 public boolean placeBlockAt(ItemStack s,EntityPlayer p,World w,int x,int y,int z,int side,float a,float b,float c,int meta){return w.setBlock(x,y,z,field_150939_a,meta,3);}
}
