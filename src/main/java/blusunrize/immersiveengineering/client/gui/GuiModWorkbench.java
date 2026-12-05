package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import blusunrize.immersiveengineering.common.items.FluorescentTubeColor;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.oredict.OreDictionary;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerModWorkbench;
import blusunrize.immersiveengineering.common.gui.IESlot;

public class GuiModWorkbench extends GuiContainer
{
	//	TileEntityModWorkbench workbench;
	public GuiModWorkbench(InventoryPlayer inventoryPlayer, TileEntityModWorkbench tile )
	{
		this(new ContainerModWorkbench(inventoryPlayer, tile));
		//		workbench = tile;
	}

	public GuiModWorkbench(ContainerModWorkbench container)
	{
		super(container);
		this.ySize=168;
	}

	@Override
	public void initGui()
	{
		super.initGui();
		for (int i = 0; i < 6; i++)
			buttonList.add(new GuiButton(FluorescentTubeColor.FIRST_BUTTON + i, guiLeft + 119 + (i % 2) * 20, guiTop + 14 + (i / 2) * 20, 18, 18, i % 2 == 0 ? "-" : "+"));
	}
	private boolean hasTube()
	{
		Slot slot = inventorySlots.getSlot(0);
		return slot != null && slot.getHasStack() && slot.getStack().getItem() instanceof ItemFluorescentTube;
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		if (button.id >= FluorescentTubeColor.FIRST_BUTTON && button.id < FluorescentTubeColor.FIRST_BUTTON + 6 && hasTube())
			mc.playerController.sendEnchantPacket(inventorySlots.windowId, button.id + (isShiftKeyDown() ? 6 : 0));
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mx, int my)
	{
		if (!hasTube()) return;
		int color = ItemFluorescentTube.getColor(inventorySlots.getSlot(0).getStack());
		String[] keys = {"red", "green", "blue"};
		for (int i = 0; i < 3; i++)
			fontRendererObj.drawString(StatCollector.translateToLocal("desc.ImmersiveEngineering.tube."+keys[i])+": "+((color >> (16-i*8)) & 255), 46, 19+i*20, 0x404040);
	}

	@Override
	public void drawScreen(int mx, int my, float partial)
	{
		boolean visible = hasTube();
		for (Object object : buttonList) if (object instanceof GuiButton) ((GuiButton)object).visible = visible;
		super.drawScreen(mx, my, partial);
		for(int i=0; i<((ContainerModWorkbench)inventorySlots).slotCount; i++)
		{
			Slot s = inventorySlots.getSlot(i);
			if(s instanceof IESlot.BlueprintOutput && !s.getHasStack())
			{
				BlueprintCraftingRecipe recipe = ((IESlot.BlueprintOutput)s).recipe;
				if(recipe!=null && recipe.output!=null)
					if(func_146978_c(s.xDisplayPosition,s.yDisplayPosition, 16,16, mx,my))
					{
						ArrayList<String> tooltip = new ArrayList<String>();
						tooltip.add(recipe.output.getRarity().rarityColor+recipe.output.getDisplayName());
						ArrayList<ItemStack> inputs = new ArrayList<ItemStack>();  
						for(Object o : recipe.inputs)
						{
							ItemStack toAdd = (o instanceof ItemStack)?(ItemStack)o :(o instanceof ArrayList)?((ArrayList<ItemStack>)o).get(ClientUtils.mc().thePlayer.ticksExisted/10 %((ArrayList)o).size()): null;
							if(toAdd==null)
								continue;
							boolean isNew = true;
							for(ItemStack ss : inputs)
								if(OreDictionary.itemMatches(ss, toAdd, true))
								{
									ss.stackSize += toAdd.stackSize;
									isNew = false;
									break;
								}
							if(isNew)
								inputs.add(toAdd.copy());
						}
						for(ItemStack ss : inputs)
							tooltip.add(EnumChatFormatting.GRAY.toString()+ss.stackSize+"x "+ ss.getDisplayName());

						ClientUtils.drawHoveringText(tooltip, mx, my, fontRendererObj);
						RenderHelper.enableGUIStandardItemLighting();
					}
			}
		}
	}


	@Override
	protected void drawGuiContainerBackgroundLayer(float f, int mx, int my)
	{
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		ClientUtils.bindTexture("immersiveengineering:textures/gui/workbench.png");
		this.drawTexturedModalRect(guiLeft,guiTop, 0, 0, xSize, ySize);


		for(int i=0; i<((ContainerModWorkbench)inventorySlots).slotCount; i++)
		{
			Slot s = inventorySlots.getSlot(i);

			ClientUtils.drawColouredRect(guiLeft+ s.xDisplayPosition-1, guiTop+ s.yDisplayPosition-1, 17,1, 0x77222222);
			ClientUtils.drawColouredRect(guiLeft+ s.xDisplayPosition-1, guiTop+ s.yDisplayPosition+0, 1,16, 0x77222222);
			ClientUtils.drawColouredRect(guiLeft+ s.xDisplayPosition+16, guiTop+ s.yDisplayPosition+0, 1,17, 0x77999999);
			ClientUtils.drawColouredRect(guiLeft+ s.xDisplayPosition+0, guiTop+ s.yDisplayPosition+16, 16,1, 0x77999999);
			if( !(s instanceof IESlot.BlueprintOutput) || s.getHasStack() || ((IESlot.BlueprintOutput)s).recipe.output==null)
				ClientUtils.drawColouredRect(guiLeft+ s.xDisplayPosition+0, guiTop+ s.yDisplayPosition+0, 16,16, 0x77444444);
		}

		for(int i=0; i<((ContainerModWorkbench)inventorySlots).slotCount; i++)
		{
			Slot s = inventorySlots.getSlot(i);
			if(s instanceof IESlot.BlueprintOutput && !s.getHasStack())
			{
				ItemStack ghostStack = ((IESlot.BlueprintOutput)s).recipe.output;
				if(ghostStack!=null)
				{
					this.zLevel = 200.0F;
					itemRender.zLevel = 200.0F;
					FontRenderer font = ghostStack.getItem().getFontRenderer(ghostStack);
					if(font==null)
						font = fontRendererObj;
					itemRender.renderItemAndEffectIntoGUI(font, this.mc.getTextureManager(), ghostStack, guiLeft+s.xDisplayPosition, guiTop+s.yDisplayPosition);
					this.zLevel = 0.0F;
					itemRender.zLevel = 0.0F;

					GL11.glDisable(GL11.GL_LIGHTING);
					GL11.glDisable(GL11.GL_DEPTH_TEST);
					ClientUtils.drawColouredRect(guiLeft+ s.xDisplayPosition+0, guiTop+ s.yDisplayPosition+0, 16,16, 0x77444444);
					GL11.glEnable(GL11.GL_LIGHTING);
					GL11.glEnable(GL11.GL_DEPTH_TEST);
				}
			}
		}
	}
}