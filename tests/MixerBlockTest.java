import blusunrize.immersiveengineering.common.blocks.metal.BlockMixer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerDisassembly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class MixerBlockTest {
 static void check(boolean b){if(!b) throw new AssertionError();}
 public static void main(String[] args){
    BlockMixer block=new BlockMixer(); World world=new World(); EntityPlayer player=new EntityPlayer(); player.worldObj=world;
    TileEntityMixer master=new TileEntityMixer();master.formed=true;master.pos=13;world.putTile(0,20,0,block,master);
    TileEntityMixer part=new TileEntityMixer();part.formed=true;part.pos=1;part.offset=new int[]{1,0,0};world.putTile(1,20,0,block,part);
    check(block.getMobilityFlag()==2 && block.getDrops(world,0,20,0,0,0).isEmpty());
    check(!block.removedByPlayer(world,player,1,20,0,true) && world.getTileEntity(1,20,0)==part);
    block.onBlockExploded(world,0,20,0,new Explosion()); check(world.getTileEntity(0,20,0)==master);
    check(block.onBlockActivated(world,1,20,0,player,0,0,0,0) && player.guiOpens==1);
    player.edit=false; check(!block.onBlockActivated(world,1,20,0,player,0,0,0,0) && player.guiOpens==1); player.edit=true;
    player.sneaking=true; check(!block.onBlockActivated(world,1,20,0,player,0,0,0,0) && MixerDisassembly.calls==0);
    player.held=new ItemStack(TileEntityMixer.SHEET,0);
    check(block.onBlockActivated(world,1,20,0,player,0,0,0,0) && MixerDisassembly.calls==1);
    world.isRemote=true; check(block.onBlockActivated(world,1,20,0,player,0,0,0,0) && MixerDisassembly.calls==1);
    world.isRemote=false; TileEntityMixer stray=new TileEntityMixer(); world.putTile(2,20,0,block,stray);
    check(block.removedByPlayer(world,player,2,20,0,true) && world.getTileEntity(2,20,0)==null);
 }
}
