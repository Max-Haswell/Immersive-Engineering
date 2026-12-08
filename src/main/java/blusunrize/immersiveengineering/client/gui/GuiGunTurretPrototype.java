package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.gui.ContainerGunTurretPrototype;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

/** Minimal 1.7.10 interface for the experimental one-block turret. */
public final class GuiGunTurretPrototype extends GuiContainer
{
    private final TileEntityGunTurretPrototype tile;
    private GuiButton power,energy,range,redstone;
    public GuiGunTurretPrototype(InventoryPlayer player,TileEntityGunTurretPrototype tile)
    {super(new ContainerGunTurretPrototype(player,tile));this.tile=tile;ySize=166;}
    @Override public void initGui()
    {
        super.initGui();
        power=new GuiButton(0,guiLeft+8,guiTop+6,35,18,"");energy=new GuiButton(1,guiLeft+46,guiTop+6,35,18,"");
        range=new GuiButton(2,guiLeft+84,guiTop+6,35,18,"");redstone=new GuiButton(3,guiLeft+122,guiTop+6,35,18,"");
        buttonList.add(power);buttonList.add(energy);buttonList.add(range);buttonList.add(redstone);
    }
    @Override protected void actionPerformed(GuiButton button)
    {if(button.id>=0 && button.id<4)mc.playerController.sendEnchantPacket(inventorySlots.windowId,button.id);}
    @Override protected void drawGuiContainerBackgroundLayer(float partial,int mx,int my)
    {
        GL11.glColor4f(1,1,1,1);ClientUtils.bindTexture("minecraft:textures/gui/container/generic_54.png");
        drawTexturedModalRect(guiLeft,guiTop,0,0,176,71);
        drawTexturedModalRect(guiLeft,guiTop+71,0,126,176,95);
        // Draw two vanilla slot wells at the machine positions.
        drawTexturedModalRect(guiLeft+43,guiTop+34,7,17,18,18);
        drawTexturedModalRect(guiLeft+79,guiTop+34,7,17,18,18);
    }
    @Override protected void drawGuiContainerForegroundLayer(int x,int y)
    {fontRendererObj.drawString(StatCollector.translateToLocal("gui.ImmersiveEngineering.gunTurretPrototype.title"),8,65,0x404040);fontRendererObj.drawString(tile.getGuiEnergy()+" / 16000 RF",100,39,0x404040);}
    @Override public void drawScreen(int x,int y,float partial)
    {
        if(power!=null){power.displayString=tile.isEnabled()?"ON":"OFF";energy.displayString=tile.isExport()?"RF>":"RF<";
            range.displayString=tile.isShortRange()?"8":"16";redstone.displayString=tile.isRedstoneInverted()?"RS-":"RS+";}
        super.drawScreen(x,y,partial);
        ArrayList<String> tip=new ArrayList<String>();
        if(y>=guiTop+6 && y<guiTop+24){int local=x-guiLeft;String key=local>=8&&local<43?"power":local>=46&&local<81?"energy":local>=84&&local<119?"range":local>=122&&local<157?"redstone":null;
            if(key!=null)tip.add(StatCollector.translateToLocal("gui.ImmersiveEngineering.gunTurretPrototype."+key));}
        if(!tip.isEmpty())ClientUtils.drawHoveringText(tip,x,y,fontRendererObj,guiLeft+xSize,-1);
    }
}
