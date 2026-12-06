package blusunrize.immersiveengineering.common.blocks.fluidplacer;

/** Server-side transaction policy for one source block; does not itself access the world. */
public final class FluidPlacementTransaction
{
    public static final int BUCKET=1000;
    public enum Result { REJECTED, PLACED, UNCERTAIN }
    public interface Source
    {
        /** Validate fluid identity, amount, tank identity and authorization without changing state. */
        boolean canReserve(int amount);
        /** Debit exactly amount after repeating validation. False must mean nothing was debited. */
        boolean reserve(int amount);
    }
    public interface Target
    {
        /** Check loaded state, block identity, permissions, liquid compatibility and flow safety. */
        boolean allowed();
        /** Revalidate and attempt placement. False or an exception may still mean a change occurred. */
        boolean place();
    }
    private boolean active;
    /** Any uncertainty after reserve deliberately loses the reserved fluid rather than duplicating it. */
    public Result place(Source source,Target target)
    {
        if (active || source==null || target==null) return Result.REJECTED;
        active=true;
        try
        {
            if (!target.allowed() || !source.canReserve(BUCKET) || !target.allowed()) return Result.REJECTED;
            // A throwing reserve has unknown effects, so never claim it was safely rejected.
            if (!source.reserve(BUCKET)) return Result.REJECTED;
            if (!target.allowed()) return Result.UNCERTAIN;
            return target.place() ? Result.PLACED : Result.UNCERTAIN;
        }
        catch (RuntimeException e) { return Result.UNCERTAIN; }
        finally { active=false; }
    }
}
