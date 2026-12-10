/* Search policy based on the IE 1.12.2 fluid placer by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.fluidplacer;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

/** A bounded, incremental search only: this class never loads chunks or changes blocks. */
public final class FluidPlacerSearch
{
    public static final class Pos
    {
        public final int x,y,z;
        public Pos(int x,int y,int z) { this.x=x; this.y=y; this.z=z; }
        @Override public boolean equals(Object o) { if (!(o instanceof Pos)) return false; Pos p=(Pos)o; return x==p.x && y==p.y && z==p.z; }
        @Override public int hashCode() { return (x*31+y)*31+z; }
    }
    public enum Cell { BLOCKED, SPACE, SAME_FLUID }
    /** Must return BLOCKED for unloaded or forbidden positions, without loading chunks. */
    public interface Probe { Cell inspect(Pos pos); }
    private static final int[][] DIRECTIONS={{0,-1,0},{0,1,0},{0,0,-1},{0,0,1},{-1,0,0},{1,0,0}};
    private final Pos origin;
    private final int height, radius, maxVisited;
    private final Set<Pos> visited=new HashSet<Pos>();
    private final TreeMap<Integer,Queue<Pos>> layers=new TreeMap<Integer,Queue<Pos>>();
    private Pos pending;
    private boolean inspecting;

    /** Sides use Forge order; UP is never traversed, even if enabled. */
    public FluidPlacerSearch(Pos origin,int height,int radius,int maxVisited,boolean[] sides)
    {
        if (origin==null || height<=0 || origin.y<0 || origin.y>=height || radius<1 || radius>64
                || maxVisited<1 || maxVisited>65536 || sides==null || sides.length!=6)
            throw new IllegalArgumentException("Invalid fluid placer search configuration");
        this.origin=origin; this.height=height; this.radius=radius; this.maxVisited=maxVisited;
        visited.add(origin);
        for (int i=0; i<6; i++) if (i!=1 && sides[i]) enqueueOffset(origin,DIRECTIONS[i]);
    }
    private void enqueueOffset(Pos base,int[] d)
    {
        long x=(long)base.x+d[0], y=(long)base.y+d[1], z=(long)base.z+d[2];
        if (x<Integer.MIN_VALUE || x>Integer.MAX_VALUE || z<Integer.MIN_VALUE || z>Integer.MAX_VALUE || y<0 || y>=height) return;
        long dx=x-origin.x, dy=y-origin.y, dz=z-origin.z;
        if (Math.abs(dx)>=radius || Math.abs(dy)>=radius || Math.abs(dz)>=radius || dx*dx+dy*dy+dz*dz>=(long)radius*radius) return;
        Pos p=new Pos((int)x,(int)y,(int)z);
        if (visited.size()>=maxVisited || !visited.add(p)) return;
        Queue<Pos> queue=layers.get(p.y);
        if (queue==null) { queue=new ArrayDeque<Pos>(); layers.put(p.y,queue); }
        queue.add(p);
    }
    private void expand(Pos p) { for (int i=0; i<6; i++) if (i!=1) enqueueOffset(p,DIRECTIONS[i]); }
    /** Returns one candidate, after inspecting at most budget cells; call finish before asking again. */
    public Pos next(Probe probe,int budget)
    {
        if (probe==null || budget<=0 || pending!=null || inspecting) return null;
        inspecting=true;
        try
        {
            while (budget-->0 && !layers.isEmpty())
            {
                Map.Entry<Integer,Queue<Pos>> layer=layers.firstEntry();
                Pos pos=layer.getValue().remove();
                if (layer.getValue().isEmpty()) layers.pollFirstEntry();
                Cell cell=probe.inspect(pos);
                if (cell==Cell.SAME_FLUID) expand(pos);
                else if (cell==Cell.SPACE) { pending=pos; return pos; }
            }
            return null;
        }
        finally { inspecting=false; }
    }

    /** Expand only after a successful placement; caller must revalidate permissions and world state. */
    public void finish(boolean placed)
    {
        if (inspecting || pending==null) throw new IllegalStateException("No pending placement");
        Pos pos=pending; pending=null;
        if (placed) expand(pos);
    }
    public int visitedCount() { return visited.size(); }
    public boolean hasPending() { return pending!=null; }
    public boolean isExhausted() { return !inspecting && pending==null && layers.isEmpty(); }
}
