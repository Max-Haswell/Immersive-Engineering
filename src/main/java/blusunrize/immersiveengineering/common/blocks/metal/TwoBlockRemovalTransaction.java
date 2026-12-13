package blusunrize.immersiveengineering.common.blocks.metal;

/**
 * Fail-closed policy for a future player-operated removal of an EMPTY linked pair.
 * It does not access the world, check permissions, move resources or spawn an item.
 * Callers must not retry an uncertain removal or issue a separate drop. An adapter
 * must additionally share a guard with placement and other mutating operations.
 */
public final class TwoBlockRemovalTransaction
{
    public enum Result { REJECTED, REMOVED, UNCERTAIN }
    public interface Operations
    {
        /**
         * Side-effect-free snapshot check: actor, held item, both loaded cells and
         * original pair identity must match the mask (base=1, dummy=2). Remaining
         * parts must still be empty and removed cells must be known to be ours and
         * unchanged; never treat a foreign replacement as a removed part.
         */
        boolean valid(int remainingMask);
        /** Foreign permission callback for the specified original coordinate. */
        boolean permitted(int part);
        /**
         * Remove only the exact expected part without drops. False or an exception
         * may still have changed the world. Never overwrite a replacement.
         */
        boolean remove(int part);
        /**
         * Issue at most one machine item after both parts are removed. A false return
         * or exception may still mean it was spawned; the caller must never retry.
         */
        boolean drop();
    }
    private static boolean check(Operations ops,int mask)
    {
        if(!ops.valid(mask))return false;
        for(int part=0;part<2;part++)
            if(!ops.permitted(part) || !ops.valid(mask))return false;
        return true;
    }
    /**
     * REJECTED means no removal or drop was attempted by this policy, not that
     * arbitrary callbacks had no side effects. UNCERTAIN means a removal or drop
     * was attempted and may have partially succeeded; no rollback is attempted.
     * This conservatively risks loss rather than duplication. REMOVED means both
     * removals and, when requested, the one drop callback reported success.
     */
    public Result remove(Operations ops,boolean shouldDrop)
    {
        if(ops==null || !TwoBlockTransactionGuard.enter())return Result.REJECTED;
        boolean attempted=false;
        try
        {
            if(!check(ops,3))return Result.REJECTED;
            attempted=true;
            if(!ops.remove(1) || !check(ops,1))return Result.UNCERTAIN;
            if(!ops.remove(0) || !check(ops,0))return Result.UNCERTAIN;
            if(shouldDrop && (!ops.drop() || !ops.valid(0)))return Result.UNCERTAIN;
            return Result.REMOVED;
        }
        catch(RuntimeException failure) { return attempted?Result.UNCERTAIN:Result.REJECTED; }
        finally { TwoBlockTransactionGuard.exit(); }
    }
}
