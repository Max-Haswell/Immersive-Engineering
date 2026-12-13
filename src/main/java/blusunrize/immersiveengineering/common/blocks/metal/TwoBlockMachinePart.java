package blusunrize.immersiveengineering.common.blocks.metal;

/** A side-effect-free view of a versioned machine link, or null if unavailable. */
public interface TwoBlockMachinePart
{
    TwoBlockMachineLink getTwoBlockMachineLink();
}
