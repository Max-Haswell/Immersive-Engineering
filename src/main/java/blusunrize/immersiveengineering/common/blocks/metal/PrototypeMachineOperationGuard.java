package blusunrize.immersiveengineering.common.blocks.metal;

/** Prevent nested placement/player removal/explosion of either prototype from callbacks on this thread. */
final class PrototypeMachineOperationGuard
{
    private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<Boolean>();
    private PrototypeMachineOperationGuard() {}
    static boolean enter()
    {
        if(Boolean.TRUE.equals(ACTIVE.get()))return false;
        ACTIVE.set(Boolean.TRUE);
        return true;
    }
    static void exit(){ACTIVE.remove();}
}
