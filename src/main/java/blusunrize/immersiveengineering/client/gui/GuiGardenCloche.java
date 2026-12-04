package blusunrize.immersiveengineering.client.gui;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.gui.ContainerGardenCloche;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

public final class GuiGardenCloche extends GuiContainer
{
	private final TileEntityGardenCloche tile;
	public GuiGardenCloche(InventoryPlayer inventory, TileEntityGardenCloche tile)
	{
		super(new ContainerGardenCloche(inventory, tile));
		this.tile = tile;
	}
	@Override protected void drawGuiContainerForegroundLayer(int x, int y)
	{
		fontRendererObj.drawString(StatCollector.translateToLocal("container.ImmersiveEngineering.gardenCloche"), 8, 6, 0x404040);
		fontRendererObj.drawString(tile.getEnergy() + " / 16000 RF", 8, 57, 0x404040);
		fontRendererObj.drawString(tile.getWater() + " / 4000 mB", 8, 68, 0x404040);
		fontRendererObj.drawString((tile.getProgress() * 100 / TileEntityGardenCloche.MAX_PROGRESS) + "%", 130, 57, 0x404040);
	}
	@Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
	{
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/gui/workbench.png");
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		for (Object value : inventorySlots.inventorySlots)
		{
			net.minecraft.inventory.Slot slot = (net.minecraft.inventory.Slot)value;
			if (slot.inventory == tile)
				drawRect(guiLeft + slot.xDisplayPosition - 1, guiTop + slot.yDisplayPosition - 1, guiLeft + slot.xDisplayPosition + 17, guiTop + slot.yDisplayPosition + 17, 0xff777777);
		}
	}
}
