package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTwoBlockMachineDummy;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLayout;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLink;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachinePart;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineResolver;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Client snapshot, not a reservation or authorization. Never loads a missing partner. */
public final class TeslaPairView
{
    private TeslaPairView() {}
    public static TwoBlockMachineLayout layout(TileEntity tile)
    {
        if(!(tile instanceof TwoBlockMachinePart) || tile.getWorldObj()==null)return null;
        try
        {
            World world=tile.getWorldObj();TwoBlockMachineLink link=((TwoBlockMachinePart)tile).getTwoBlockMachineLink();
            if(link==null || link.isTurret())return null;
            Block source=link.isDummy()?IEContent.blockTwoBlockMachineDummy:IEContent.blockTeslaCoilPrototype;
            Block other=link.isDummy()?IEContent.blockTeslaCoilPrototype:IEContent.blockTwoBlockMachineDummy;
            if(source==null || other==null)return null;
            TileEntity partner=TwoBlockMachineResolver.partner(world,source,other,tile);
            if(link.isDummy() ? !(tile instanceof TileEntityTwoBlockMachineDummy) || !(partner instanceof TileEntityTeslaCoil)
                    : !(tile instanceof TileEntityTeslaCoil) || !(partner instanceof TileEntityTwoBlockMachineDummy))return null;
            TwoBlockMachineLink current=((TwoBlockMachinePart)tile).getTwoBlockMachineLink();
            if(!link.samePart(current))return null;
            TwoBlockMachineLayout.Position base=link.isDummy()?link.partnerPosition():link.position();
            return TwoBlockMachineLayout.tesla(base.x,base.y,base.z,link.facing(),world.getActualHeight());
        }
        catch(RuntimeException failure){return null;}
    }
}
