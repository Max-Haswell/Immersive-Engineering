package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Versioned identity for a future pair of machine parts. No world access or authority:
 * callers must separately verify both loaded blocks, tiles, permissions and resources.
 * A missing tag means legacy, never an inferred link to a neighbouring old machine.
 */
public final class TwoBlockMachineLink
{
    private static final String KEY="IETwoBlockLink";
    private static final int VERSION=1;
    public enum State { LEGACY, INVALID, LINKED }
    public static final class ReadResult
    {
        public final State state;
        public final TwoBlockMachineLink link;
        private ReadResult(State state,TwoBlockMachineLink link){this.state=state;this.link=link;}
    }
    private final UUID id;
    private final boolean turret,dummy;
    private final int facing;
    private final TwoBlockMachineLayout layout;
    private TwoBlockMachineLink(UUID id,boolean turret,boolean dummy,int facing,TwoBlockMachineLayout layout)
    {this.id=id;this.turret=turret;this.dummy=dummy;this.facing=facing;this.layout=layout;}

    /** Use a fresh unpredictable ID for each installation; never reuse one across machines. */
    public static TwoBlockMachineLink create(UUID id,boolean turret,boolean dummy,int facing,int x,int y,int z,int height)
    {
        if(id==null || (id.getMostSignificantBits()==0 && id.getLeastSignificantBits()==0))return null;
        TwoBlockMachineLayout layout=turret?TwoBlockMachineLayout.turret(x,y,z,facing,height):TwoBlockMachineLayout.tesla(x,y,z,facing,height);
        return layout==null?null:new TwoBlockMachineLink(id,turret,dummy,facing,layout);
    }
    public boolean isDummy(){return dummy;}
    public boolean isTurret(){return turret;}
    public int facing(){return facing;}
    /** Local original bounds of the auxiliary part, independent of its world position. */
    public float[] dummyBounds(){return layout.dummyBounds();}
    public TwoBlockMachineLayout.Position position(){return dummy?layout.dummy():layout.base();}
    public TwoBlockMachineLayout.Position partnerPosition(){return dummy?layout.base():layout.dummy();}
    public boolean matchesPartner(TwoBlockMachineLink other)
    {
        if(other==null || dummy==other.dummy || turret!=other.turret || facing!=other.facing || !id.equals(other.id))return false;
        TwoBlockMachineLayout.Position a=layout.base(), b=other.layout.base();
        return a.x==b.x && a.y==b.y && a.z==b.z;
    }
    /** Same identity and role, even if reconstructed from NBT. */
    public boolean samePart(TwoBlockMachineLink other)
    {
        if(other==null || dummy!=other.dummy || turret!=other.turret || facing!=other.facing || !id.equals(other.id))return false;
        TwoBlockMachineLayout.Position a=layout.base(),b=other.layout.base();
        return a.x==b.x && a.y==b.y && a.z==b.z;
    }
    /** Writes only the reserved subcompound; does not touch existing machine data. */
    public void write(NBTTagCompound parent)
    {
        if(parent==null)throw new IllegalArgumentException("parent");
        NBTTagCompound tag=new NBTTagCompound();
        tag.setInteger("version",VERSION);tag.setInteger("kind",turret?1:0);tag.setInteger("part",dummy?1:0);tag.setInteger("facing",facing);
        TwoBlockMachineLayout.Position p=layout.base();
        tag.setInteger("x",p.x);tag.setInteger("y",p.y);tag.setInteger("z",p.z);
        tag.setLong("idMost",id.getMostSignificantBits());tag.setLong("idLeast",id.getLeastSignificantBits());
        parent.setTag(KEY,tag);
    }
    /** Strict types/version and actual tile position prevent corrupt tags becoming links. */
    public static ReadResult read(NBTTagCompound parent,int tileX,int tileY,int tileZ,int height)
    {
        if(parent==null)return new ReadResult(State.INVALID,null);
        if(!parent.hasKey(KEY))return new ReadResult(State.LEGACY,null);
        if(!parent.hasKey(KEY,10))return new ReadResult(State.INVALID,null);
        NBTTagCompound tag=parent.getCompoundTag(KEY);
        String[] ints={"version","kind","part","facing","x","y","z"};
        for(String key:ints)if(!tag.hasKey(key,3))return new ReadResult(State.INVALID,null);
        if(!tag.hasKey("idMost",4) || !tag.hasKey("idLeast",4) || tag.getInteger("version")!=VERSION)return new ReadResult(State.INVALID,null);
        int kind=tag.getInteger("kind"),part=tag.getInteger("part");
        if((kind!=0 && kind!=1) || (part!=0 && part!=1))return new ReadResult(State.INVALID,null);
        TwoBlockMachineLink link=create(new UUID(tag.getLong("idMost"),tag.getLong("idLeast")),kind==1,part==1,
                tag.getInteger("facing"),tag.getInteger("x"),tag.getInteger("y"),tag.getInteger("z"),height);
        if(link==null)return new ReadResult(State.INVALID,null);
        TwoBlockMachineLayout.Position p=link.position();
        if(p.x!=tileX || p.y!=tileY || p.z!=tileZ)return new ReadResult(State.INVALID,null);
        return new ReadResult(State.LINKED,link);
    }
}
