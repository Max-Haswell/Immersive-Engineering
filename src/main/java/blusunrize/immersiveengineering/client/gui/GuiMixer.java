/* Original mixer GUI texture by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.gui.ContainerMixer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

public final class GuiMixer extends GuiContainer
{
	private final TileEntityMixer tile;
	public GuiMixer(InventoryPlayer inventory, TileEntityMixer tile)
	{
		super(new ContainerMixer(inventory, tile)); this.tile = tile; ySize = 167;
	}
	@Override protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY)
	{
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/gui/mixer.png");
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		List<FluidStack> layers = tile.getFluidLayers();
		int sum = 0, previous = 0;
		for (int i = layers.size()-1; i >= 0; i--)
		{
			FluidStack fluid = layers.get(i); sum += fluid.amount;
			int height = Math.min(47, 47*sum/8000);
			if (height > previous) ClientUtils.drawRepeatedFluidIcon(fluid.getFluid(), guiLeft+76, guiTop+58-height, 58, height-previous);
			previous = height;
		}
		int energy = 46*tile.getStoredEnergy()/16000;
		ClientUtils.drawGradientRect(guiLeft+158, guiTop+68-energy, guiLeft+165, guiTop+68, 0xffb51500, 0xff600b00);
	}
	@Override public void drawScreen(int x, int y, float partial)
	{
		super.drawScreen(x, y, partial);
		ArrayList<String> tooltip = new ArrayList<String>();
		if (x >= guiLeft+76 && x < guiLeft+134 && y >= guiTop+11 && y < guiTop+58)
		{
			List<FluidStack> layers = tile.getFluidLayers(); int sum = 0;
			for (FluidStack fluid : layers) { tooltip.add(fluid.getLocalizedName()+": "+fluid.amount+" mB"); sum += fluid.amount; }
			tooltip.add(sum+" / 8000 mB");
		}
		if (x >= guiLeft+158 && x < guiLeft+165 && y >= guiTop+22 && y < guiTop+68)
			tooltip.add(tile.getStoredEnergy()+" / 16000 RF");
		if (!tooltip.isEmpty())
		{
			ClientUtils.drawHoveringText(tooltip, x, y, fontRendererObj, guiLeft+xSize, -1);
			RenderHelper.enableGUIStandardItemLighting();
		}
	}
}
