package blusunrize.immersiveengineering.common.blocks.metal;

/** Shared guard for low-level world writes; it is not the player authorization guard. */
final class TwoBlockWorldWriteGuard
{
    private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<Boolean>();
    private TwoBlockWorldWriteGuard() {}
    static boolean enter(){if(Boolean.TRUE.equals(ACTIVE.get()))return false;ACTIVE.set(Boolean.TRUE);return true;}
    static void exit(){ACTIVE.remove();}
}
