package blusunrize.immersiveengineering.client.nei;

import java.awt.Rectangle;
import blusunrize.immersiveengineering.client.gui.GuiAutoWorkbench;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchProcess;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.StatCollector;

/** Discovery of the same blueprint recipes used by the sequential auto-workbench. */
public final class NEIAutoWorkbenchHandler extends NEIBlueprintHandler
{
    @Override public String getOverlayIdentifier() { return "ieAutoWorkbench"; }
    @Override public String getRecipeName() { return StatCollector.translateToLocal("ie.manual.entry.autoWorkbench.name"); }
    @Override public Class<? extends GuiContainer> getGuiClass() { return GuiAutoWorkbench.class; }
    @Override public void drawBackground(int index)
    {
        super.drawBackground(index);
        ClientUtils.font().drawString(AutoWorkbenchProcess.ENERGY+" RF / "+AutoWorkbenchProcess.DURATION+" t",0,55,0xffffff,true);
    }
    @Override public void loadTransferRects() { transferRects.add(new RecipeTransferRect(new Rectangle(103,36,40,9),getOverlayIdentifier())); }
}
