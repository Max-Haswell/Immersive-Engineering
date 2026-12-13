package blusunrize.immersiveengineering.common.blocks.metal;

/** Shared per-thread policy guard. It does not protect adapters or direct world writes. */
final class TwoBlockTransactionGuard
{
    private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<Boolean>();
    private TwoBlockTransactionGuard() {}
    static boolean enter(){if(Boolean.TRUE.equals(ACTIVE.get()))return false;ACTIVE.set(Boolean.TRUE);return true;}
    static void exit(){ACTIVE.remove();}
}
