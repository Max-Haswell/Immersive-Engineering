package blusunrize.immersiveengineering.common.blocks.metal;

/** The original cloche's middle output is on the back of its facing. */
public final class GardenClochePorts
{
    private GardenClochePorts() {}
    public static boolean middleOutput(int metadata,int facing,int side)
    {
        if(metadata!=1) return false;
        switch(facing)
        {
            case 2: return side==3;
            case 3: return side==2;
            case 4: return side==5;
            case 5: return side==4;
            default: return false;
        }
    }
}
