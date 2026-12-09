/* Original mixer GUI texture by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.gui.ContainerMixer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.StatCollector;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

public final class GuiMixer extends GuiContainer
{
	private final TileEntityMixer tile;
	private GuiButton energyMode, fluidMode, redstoneMode;
	public GuiMixer(InventoryPlayer inventory, TileEntityMixer tile)
	{
		super(new ContainerMixer(inventory, tile)); this.tile = tile; ySize = 167;
	}
	@Override public void initGui()
	{
		super.initGui();
		energyMode = new GuiButton(0, guiLeft+134, guiTop+62, 23, 18, "RF");
		buttonList.add(energyMode);
		fluidMode = new GuiButton(1, guiLeft+134, guiTop+40, 23, 18, "1");
		buttonList.add(fluidMode);
		buttonList.add(new GuiButton(2, guiLeft+53, guiTop+62, 23, 18, "+RF"));
		buttonList.add(new GuiButton(3, guiLeft+79, guiTop+62, 23, 18, "+F"));
		buttonList.add(new GuiButton(4, guiLeft+105, guiTop+62, 23, 18, "-F"));
		redstoneMode=new GuiButton(5,guiLeft+134,guiTop+20,23,18,"RS"); buttonList.add(redstoneMode);
	}
	@Override protected void actionPerformed(GuiButton button)
	{
		if (button.id >= 0 && button.id <= 5) mc.playerController.sendEnchantPacket(inventorySlots.windowId, button.id);
	}
	@Override protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY)
	{
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/gui/mixer.png");
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		List<FluidStack> layers = tile.getFluidLayers();
		int sum = 0, previous = 0;
		for (int i = 0; i < layers.size(); i++)
		{
			FluidStack fluid = layers.get(i); sum += fluid.amount;
			int height = Math.min(47, 47*sum/8000);
			if (height > previous) ClientUtils.drawRepeatedFluidStackIcon(fluid, guiLeft+76, guiTop+58-height, 58, height-previous);
			previous = height;
		}
		int energy = 46*tile.getStoredEnergy()/16000;
		ClientUtils.drawGradientRect(guiLeft+158, guiTop+68-energy, guiLeft+165, guiTop+68, 0xffb51500, 0xff600b00);
	}
	@Override public void drawScreen(int x, int y, float partial)
	{
		if (redstoneMode != null) redstoneMode.displayString = tile.isRedstoneInverted() ? "RS+" : "RS-";
		if (energyMode != null) energyMode.displayString = tile.isEnergyExport() ? "RF>" : "RF<";
		if (fluidMode != null) fluidMode.displayString = tile.isOutputAllFluids() ? "*" : "1";
		super.drawScreen(x, y, partial);
		ArrayList<String> tooltip = new ArrayList<String>();
		if(x>=guiLeft+134 && x<guiLeft+157 && y>=guiTop+20 && y<guiTop+38)
			tooltip.add(StatCollector.translateToLocal(tile.isRedstoneInverted() ? "desc.ImmersiveEngineering.machineRedstoneOn" : "desc.ImmersiveEngineering.machineRedstoneOff"));
		if (x >= guiLeft+53 && x < guiLeft+76 && y >= guiTop+62 && y < guiTop+80)
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.mixerChargeHeld"));
		if (x >= guiLeft+79 && x < guiLeft+102 && y >= guiTop+62 && y < guiTop+80)
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.mixerEmptyPotion"));
		if (x >= guiLeft+105 && x < guiLeft+128 && y >= guiTop+62 && y < guiTop+80)
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.mixerFillPotion"));
		if (x >= guiLeft+134 && x < guiLeft+157 && y >= guiTop+62 && y < guiTop+80)
			tooltip.add(StatCollector.translateToLocal(tile.isEnergyExport() ? "desc.ImmersiveEngineering.mixerEnergyOutput" : "desc.ImmersiveEngineering.mixerEnergyInput"));
		if (x >= guiLeft+134 && x < guiLeft+157 && y >= guiTop+40 && y < guiTop+58)
			tooltip.add(StatCollector.translateToLocal(tile.isOutputAllFluids() ? "desc.ImmersiveEngineering.mixerFluidAll" : "desc.ImmersiveEngineering.mixerFluidTop"));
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
