import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MultiblockMixer;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MultiblockMixerTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static World build(int facing,boolean mirror){
    World world=new World();
    for(int h=-1;h<=1;h++) for(int l=-1;l<=1;l++) for(int w=-1;w<=1;w++) {
        ItemStack component=TileEntityMixer.getComponent((h+1)*9+(l+1)*3+w+1); if(component==null)continue;
        int[] d=MixerLayout.offset(h,l,w,facing,mirror);
        check(world.setBlock(10+d[0],20+d[1],30+d[2],Block.getBlockFromItem(component.getItem()),component.getItemDamage(),3));
    }
    return world;
 }
 public static void main(String[] args){
    MultiblockMixer mixer=new MultiblockMixer(TileEntityMixer.MACHINE);
    int count=0;for(ItemStack stack:mixer.getTotalMaterials())count+=stack.stackSize;check(count==18);
    for(int facing=2;facing<=5;facing++) for(boolean mirror:new boolean[]{false,true})
      for(int l=0;l<=1;l++) for(int w=0;w<=1;w++) {
        World world=build(facing,mirror); EntityPlayer p=new EntityPlayer();p.worldObj=world;
        int[] target=MixerLayout.offset(0,l,w,facing,mirror);
        int side=ForgeDirection.getOrientation(facing).getOpposite().ordinal();
        check(mixer.createStructure(world,10+target[0],20,30+target[2],side,p));
        check(((TileEntityMixer)world.getTileEntity(10,20,30)).formed);
      }
    World vertical=build(2,false); EntityPlayer p=new EntityPlayer();p.worldObj=vertical;p.rotationYaw=0;
    check(mixer.createStructure(vertical,10,20,30,1,p));
    World denied=build(2,false);p.worldObj=denied;Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
    check(!mixer.createStructure(denied,10,20,30,3,p));
    check(denied.getBlock(10,20,30)==TileEntityMixer.SHEET);
    Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
    check(!mixer.createStructure(denied,10,20,30,6,p));
 }
}
