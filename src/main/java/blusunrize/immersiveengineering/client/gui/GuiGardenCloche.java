package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.gui.ContainerGardenCloche;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

/** The original 1.12.2 belljar GUI texture, adapted to the 1.7.10 machine. */
public final class GuiGardenCloche extends GuiContainer
{
	private static final String TEXTURE = "immersiveengineering:textures/gui/belljar.png";
	private final TileEntityGardenCloche tile;
	public GuiGardenCloche(InventoryPlayer inventory, TileEntityGardenCloche tile)
	{
		super(new ContainerGardenCloche(inventory, tile));
		this.tile = tile;
	}
	private GuiButton redstoneMode;
	@Override public void initGui()
	{
		super.initGui(); redstoneMode=new GuiButton(0,guiLeft+38,guiTop+60,24,18,"RS"); buttonList.add(redstoneMode);
	}
	@Override protected void actionPerformed(GuiButton button)
	{ if(button.id==0) mc.playerController.sendEnchantPacket(inventorySlots.windowId,0); }
	@Override public void drawScreen(int mx, int my, float partial)
	{
		if(redstoneMode!=null) redstoneMode.displayString=tile.isRedstoneInverted() ? "RS+" : "RS-";
		super.drawScreen(mx, my, partial);
		ArrayList<String> tooltip = new ArrayList<String>();
		if(mx>=guiLeft+38 && mx<guiLeft+62 && my>=guiTop+60 && my<guiTop+78)
			tooltip.add(StatCollector.translateToLocal(tile.isRedstoneInverted() ? "desc.ImmersiveEngineering.machineRedstoneOn" : "desc.ImmersiveEngineering.machineRedstoneOff"));
		ClientUtils.handleGuiTank(tile.getWaterTank(), guiLeft+8, guiTop+8, 16, 47, 176, 30, 20, 51, mx, my, TEXTURE, tooltip);
		if(mx>=guiLeft+8 && mx<guiLeft+24 && my>=guiTop+8 && my<guiTop+55)
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.gardenCloche.manualWater"));
		if (mx >= guiLeft+30 && mx < guiLeft+37 && my >= guiTop+22 && my < guiTop+68)
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.gardenCloche.fertilizer") + ": " + tile.getFertilizerTicks()*100/tile.getFertilizerCapacity() + "%");
		if (mx >= guiLeft+158 && mx < guiLeft+165 && my >= guiTop+22 && my < guiTop+68)
			tooltip.add(tile.getEnergy()+" / 16000 RF");
		if (!tooltip.isEmpty())
		{
			ClientUtils.drawHoveringText(tooltip, mx, my, fontRendererObj, guiLeft+xSize, -1);
			RenderHelper.enableGUIStandardItemLighting();
		}
	}
	@Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
	{
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		ClientUtils.handleGuiTank(tile.getWaterTank(), guiLeft+8, guiTop+8, 16, 47, 176, 30, 20, 51, mouseX, mouseY, TEXTURE, null);
		int growth = 46 * tile.getFertilizerTicks() / tile.getFertilizerCapacity();
		int energy = 46 * tile.getEnergy() / 16000;
		ClientUtils.drawGradientRect(guiLeft+30, guiTop+68-growth, guiLeft+37, guiTop+68, 0xff95ed00, 0xff8a5a00);
		ClientUtils.drawGradientRect(guiLeft+158, guiTop+68-energy, guiLeft+165, guiTop+68, 0xffb51500, 0xff600b00);
	}
}
