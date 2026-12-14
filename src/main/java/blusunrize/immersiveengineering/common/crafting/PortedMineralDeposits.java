package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;

/** Additional original mineral mixes adapted to the 1.7.10 ore dictionary. */
public final class PortedMineralDeposits {
    private PortedMineralDeposits() {}
    public static String sulfur() {
        return ApiUtils.isExistingOreName("oreSulfur") ? "oreSulfur" : "dustSulfur";
    }
    public static void register() {
        String sulfur=sulfur();
        ExcavatorHandler.addMineral("Cinnabar",15,.1f,
            new String[]{"oreRedstone","denseoreRedstone","oreRuby","oreCinnabar",sulfur},
            new float[]{.75f,.05f,.05f,.1f,.05f});
        ExcavatorHandler.addMineral("Silt",25,.05f,
            new String[]{"blockClay","sand","gravel"},new float[]{.5f,.3f,.2f});
    }
}
