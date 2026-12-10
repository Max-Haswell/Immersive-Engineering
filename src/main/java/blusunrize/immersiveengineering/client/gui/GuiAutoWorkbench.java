package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchProcess;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerAutoWorkbench;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

/** 1.7.10 GUI; in-game testing is still pending. */
public final class GuiAutoWorkbench extends GuiContainer
{
	private final TileEntityAutoWorkbench tile;
	private GuiButton redstoneMode, energyMode, outputMode;
	public GuiAutoWorkbench(InventoryPlayer inventory, TileEntityAutoWorkbench tile)
	{
		super(new ContainerAutoWorkbench(inventory,tile)); this.tile=tile; ySize=184;
	}
	@Override public void initGui()
	{
		super.initGui();
		buttonList.add(new GuiButton(0,guiLeft+101,guiTop+8,20,18,"<"));
		buttonList.add(new GuiButton(1,guiLeft+145,guiTop+8,20,18,">"));
		buttonList.add(new GuiButton(2,guiLeft+123,guiTop+8,20,18,"X"));
		buttonList.add(new GuiButton(3,guiLeft+124,guiTop+48,26,18,"+RF"));
		energyMode=new GuiButton(5,guiLeft+96,guiTop+48,26,18,"RF-"); buttonList.add(energyMode);
		outputMode=new GuiButton(6,guiLeft+151,guiTop+48,22,18,"O+"); buttonList.add(outputMode);
		redstoneMode=new GuiButton(4,guiLeft+124,guiTop+69,24,18,"RS"); buttonList.add(redstoneMode);
	}
	@Override protected void actionPerformed(GuiButton button)
	{
		if(button.id>=0 && button.id<=6) mc.playerController.sendEnchantPacket(inventorySlots.windowId,button.id);
	}
	@Override protected void drawGuiContainerBackgroundLayer(float partial,int mx,int my)
	{
		GL11.glColor4f(1,1,1,1); ClientUtils.bindTexture("immersiveengineering:textures/gui/auto_workbench.png");
		drawTexturedModalRect(guiLeft,guiTop,0,0,xSize,ySize);
		int energy=46*tile.getStoredEnergy()/32000;
		ClientUtils.drawGradientRect(guiLeft+80,guiTop+82-energy,guiLeft+87,guiTop+82,0xffb51500,0xff600b00);
		int progress=40*tile.getProgress()/AutoWorkbenchProcess.DURATION;
		ClientUtils.drawGradientRect(guiLeft+103,guiTop+39,guiLeft+103+progress,guiTop+43,0xffe7ac34,0xff9b4c00);
		int index=tile.getSelectedRecipe(), count=tile.getRecipeCount();
		String label=index>=0 && index<count ? (index+1)+" / "+count : "- / "+count;
		fontRendererObj.drawString(label,guiLeft+106,guiTop+29,0x404040);
	}
	@Override public void drawScreen(int x,int y,float partial)
	{
		if(outputMode!=null) outputMode.displayString=tile.isAutoOutputEnabled() ? "O+" : "O-";
		if(energyMode!=null) energyMode.displayString=tile.isEnergyExport() ? "RF+" : "RF-";
		if(redstoneMode!=null) redstoneMode.displayString=tile.isRedstoneInverted() ? "RS+" : "RS-";
		super.drawScreen(x,y,partial); ArrayList<String> tooltip=new ArrayList<String>();
		if(x>=guiLeft+124 && x<guiLeft+148 && y>=guiTop+69 && y<guiTop+87)
			tooltip.add(StatCollector.translateToLocal(tile.isRedstoneInverted() ? "desc.ImmersiveEngineering.machineRedstoneOn" : "desc.ImmersiveEngineering.machineRedstoneOff"));
		if(x>=guiLeft+80 && x<guiLeft+87 && y>=guiTop+36 && y<guiTop+82) tooltip.add(tile.getStoredEnergy()+" / 32000 RF");
		if(x>=guiLeft+96 && x<guiLeft+122 && y>=guiTop+48 && y<guiTop+66)
			tooltip.add(StatCollector.translateToLocal(tile.isEnergyExport() ? "desc.ImmersiveEngineering.autoWorkbench.energyExportOn" : "desc.ImmersiveEngineering.autoWorkbench.energyExportOff"));
		if(x>=guiLeft+151 && x<guiLeft+173 && y>=guiTop+48 && y<guiTop+66)
			tooltip.add(StatCollector.translateToLocal(tile.isAutoOutputEnabled() ? "desc.ImmersiveEngineering.autoWorkbench.outputOn" : "desc.ImmersiveEngineering.autoWorkbench.outputOff"));
		if(x>=guiLeft+124 && x<guiLeft+150 && y>=guiTop+48 && y<guiTop+66)
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.autoWorkbench.charge"));
		if(x>=guiLeft+101 && x<guiLeft+165 && y>=guiTop+8 && y<guiTop+26)
		{
			tooltip.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.autoWorkbench.select"));
			ItemStack product=tile.getSelectedOutput(); if(product!=null) tooltip.add(product.getDisplayName());
		}
		if(!tooltip.isEmpty()) { ClientUtils.drawHoveringText(tooltip,x,y,fontRendererObj,guiLeft+xSize,-1); RenderHelper.enableGUIStandardItemLighting(); }
	}
}
