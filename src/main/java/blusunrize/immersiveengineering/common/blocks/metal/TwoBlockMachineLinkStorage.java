package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

/** Copies link data verbatim, including unknown versions, without changing machine behaviour. */
final class TwoBlockMachineLinkStorage
{
    private static final String KEY="IETwoBlockLink";
    private NBTBase raw;
    boolean hasData(){return raw!=null;}
    void read(NBTTagCompound tag)
    {
        NBTBase value=tag==null?null:tag.getTag(KEY);
        raw=value==null?null:value.copy();
    }
    void write(NBTTagCompound tag)
    {
        if(raw==null)tag.removeTag(KEY);else tag.setTag(KEY,raw.copy());
    }
    /** expectedKind: -1 either, 0 Tesla, 1 turret. */
    TwoBlockMachineLink get(int x,int y,int z,int height,boolean dummy,int expectedKind)
    {
        if(raw==null)return null;
        NBTTagCompound tag=new NBTTagCompound();tag.setTag(KEY,raw.copy());
        TwoBlockMachineLink.ReadResult r=TwoBlockMachineLink.read(tag,x,y,z,height);
        if(r.state!=TwoBlockMachineLink.State.LINKED || r.link.isDummy()!=dummy)return null;
        return expectedKind<0 || r.link.isTurret()==(expectedKind==1)?r.link:null;
    }
}
