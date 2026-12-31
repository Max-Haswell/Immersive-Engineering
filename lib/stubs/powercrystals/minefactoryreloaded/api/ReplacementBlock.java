package powercrystals.minefactoryreloaded.api;

import net.minecraft.block.Block;

/**
 * Compile-time stub of MFR's ReplacementBlock.
 * At runtime the real MFR provides this class.
 */
public class ReplacementBlock
{
    private final Block block;
    private int meta;

    public ReplacementBlock(Block block)
    {
        this.block = block;
    }

    public ReplacementBlock setMeta(int meta)
    {
        this.meta = meta;
        return this;
    }
}
