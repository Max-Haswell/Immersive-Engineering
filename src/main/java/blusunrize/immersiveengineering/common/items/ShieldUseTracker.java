package blusunrize.immersiveengineering.common.items;

import java.util.WeakHashMap;
import java.lang.ref.WeakReference;

/** Server-thread snapshots from the shield's onUsingTick, with no client-only player accessors. */
public final class ShieldUseTracker<P, S>
{
    private static final class Snapshot<S>
    {
        final S stack;
        final WeakReference<Object> world;
        final long tick;
        final int remaining;
        Snapshot(S stack,Object world,long tick,int remaining) { this.stack=stack; this.world=new WeakReference<Object>(world); this.tick=tick; this.remaining=remaining; }
    }
    private final WeakHashMap<P,Snapshot<S>> snapshots=new WeakHashMap<P,Snapshot<S>>();
    public void clear(P player) { if(player!=null) snapshots.remove(player); }
    public void record(P player,S stack,Object world,long tick,int remaining)
    {
        if(player!=null && stack!=null && world!=null && remaining>0) snapshots.put(player,new Snapshot<S>(stack,world,tick,remaining));
        else clear(player);
    }
    public boolean ready(P player,S held,Object world,long tick,int duration,int minimum)
    {
        Snapshot<S> snapshot=snapshots.get(player);
        return held!=null && world!=null && snapshot!=null && snapshot.stack==held && snapshot.world.get()==world && snapshot.tick==tick
                && snapshot.remaining>0 && snapshot.remaining<=duration && duration-snapshot.remaining>=minimum;
    }
}
