package blusunrize.immersiveengineering.common.blocks.feedthrough;

import blusunrize.immersiveengineering.api.energy.ImmersiveNetHandler;
import blusunrize.immersiveengineering.api.energy.ImmersiveNetHandler.Connection;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDevices;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConnectorHV;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConnectorLV;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConnectorMV;
import com.gamerforea.immersiveengineering.Protection;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Strict read-only preflight for unconnected, empty IE 1.7.10 RF connectors. */
public final class FeedthroughWorldCheck
{
    private FeedthroughWorldCheck() {}
    private static boolean emptyConnections(World world,int x,int y,int z)
    {
        Set<Connection> connections=ImmersiveNetHandler.INSTANCE.getConnections(world,new ChunkCoordinates(x,y,z));
        return connections==null || connections.isEmpty();
    }
    private static int connectorMetadata(TileEntity tile)
    {
        if (tile==null) return -1;
        Class<?> type=tile.getClass();
        if (type==TileEntityConnectorLV.class) return BlockMetalDevices.META_connectorLV;
        if (type==TileEntityConnectorMV.class) return BlockMetalDevices.META_connectorMV;
        if (type==TileEntityConnectorHV.class) return BlockMetalDevices.META_connectorHV;
        return -1; // Reject relays, structural connectors and foreign subclasses.
    }
    private static boolean unchanged(World world,EntityPlayer player,int x,int y,int z,
            int[] xs,int[] ys,int[] zs,Block[] blocks,int[] metadata,TileEntity[] tiles,ItemStack tool,ItemStack snapshot,int side)
    {
        if (world.isRemote || player.worldObj!=world || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64)
                || player.getHeldItem()!=tool || !ItemStack.areItemStacksEqual(tool,snapshot)) return false;
        for (int i=0;i<3;i++) if (!world.blockExists(xs[i],ys[i],zs[i])) return false;
        for (int i=0;i<3;i++)
            if (world.getBlock(xs[i],ys[i],zs[i])!=blocks[i] || world.getBlockMetadata(xs[i],ys[i],zs[i])!=metadata[i]
                    || world.getTileEntity(xs[i],ys[i],zs[i])!=tiles[i]) return false;
        return validStructure(world,xs,ys,zs,side);
    }
    public static boolean canForm(World world,int x,int y,int z,int side,EntityPlayer player)
    {
        try { return canFormChecked(world,x,y,z,side,player); }
        catch (RuntimeException failure) { return false; }
    }
    private static boolean canFormChecked(World world,int x,int y,int z,int side,EntityPlayer player)
    {
        if (world==null || world.isRemote || player==null || player.worldObj!=world || side<0 || side>=6
                || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64)) return false;
        ForgeDirection direction=ForgeDirection.getOrientation(side);
        int[] xs=new int[3], ys=new int[3], zs=new int[3];
        for (int i=0;i<3;i++)
        {
            long xx=(long)x+direction.offsetX*i, yy=(long)y+direction.offsetY*i, zz=(long)z+direction.offsetZ*i;
            if (xx<Integer.MIN_VALUE || xx>Integer.MAX_VALUE || zz<Integer.MIN_VALUE || zz>Integer.MAX_VALUE
                    || yy<0 || yy>=world.getActualHeight()) return false;
            xs[i]=(int)xx; ys[i]=(int)yy; zs[i]=(int)zz;
            if (!world.blockExists(xs[i],ys[i],zs[i])) return false;
        }
        // Capture the positions before invoking protection hooks. A hook may replace a
        // valid block with another valid block, so checking only the final shape is not enough.
        Block[] blocks=new Block[3]; int[] metadata=new int[3]; TileEntity[] tiles=new TileEntity[3];
        for (int i=0;i<3;i++)
        {
            blocks[i]=world.getBlock(xs[i],ys[i],zs[i]);
            metadata[i]=world.getBlockMetadata(xs[i],ys[i],zs[i]);
            tiles[i]=world.getTileEntity(xs[i],ys[i],zs[i]);
        }
        if (!validStructure(world,xs,ys,zs,side)) return false;
        ItemStack tool=player.getHeldItem(), snapshot=tool==null ? null : tool.copy();
        for (int i=0;i<3;i++)
        {
            if (!unchanged(world,player,x,y,z,xs,ys,zs,blocks,metadata,tiles,tool,snapshot,side)) return false;
            if (!player.canPlayerEdit(xs[i],ys[i],zs[i],side,tool)) return false;
            if (!unchanged(world,player,x,y,z,xs,ys,zs,blocks,metadata,tiles,tool,snapshot,side)) return false;
            if (Protection.cantBreak(player,xs[i],ys[i],zs[i])) return false;
            if (!unchanged(world,player,x,y,z,xs,ys,zs,blocks,metadata,tiles,tool,snapshot,side)) return false;
            if (Protection.cantInteract(player,tool,xs[i],ys[i],zs[i],side)) return false;
        }
        if (!unchanged(world,player,x,y,z,xs,ys,zs,blocks,metadata,tiles,tool,snapshot,side)) return false;
        return validStructure(world,xs,ys,zs,side);
    }
    private static boolean validStructure(World world,int[] xs,int[] ys,int[] zs,int side)
    {
        TileEntity a=world.getTileEntity(xs[0],ys[0],zs[0]), b=world.getTileEntity(xs[2],ys[2],zs[2]);
        int type=connectorMetadata(a);
        if (type<0 || type!=connectorMetadata(b) || world.getBlock(xs[0],ys[0],zs[0])!=IEContent.blockMetalDevice
                || world.getBlock(xs[2],ys[2],zs[2])!=IEContent.blockMetalDevice
                || world.getBlockMetadata(xs[0],ys[0],zs[0])!=type || world.getBlockMetadata(xs[2],ys[2],zs[2])!=type) return false;
        TileEntityConnectorLV first=(TileEntityConnectorLV)a, second=(TileEntityConnectorLV)b;
        if (first.facing!=side || second.facing!=FeedthroughPreflight.opposite(side)
                || first.energyStored!=0 || second.energyStored!=0 || first.currentTickAccepted!=0 || second.currentTickAccepted!=0
                || first.getCableLimiter(null)!=null || second.getCableLimiter(null)!=null
                || !emptyConnections(world,xs[0],ys[0],zs[0]) || !emptyConnections(world,xs[2],ys[2],zs[2])) return false;
        Block middle=world.getBlock(xs[1],ys[1],zs[1]);
        return middle!=null && middle.isOpaqueCube() && middle.renderAsNormalBlock()
                && !middle.hasTileEntity(world.getBlockMetadata(xs[1],ys[1],zs[1]))
                && world.getTileEntity(xs[1],ys[1],zs[1])==null;
    }
}
