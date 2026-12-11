/* Original 1.12.2 belljar geometry by BluSunrize; adapted for Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.client.renderer.Tessellator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheCropSelection;
import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheSoil;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

public final class TileRenderGardenCloche extends TileEntitySpecialRenderer
{
	private static final WavefrontObject MODEL = ClientUtils.getModel("immersiveengineering:models/belljar_legacy.obj");
	@Override public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityGardenCloche cloche = (TileEntityGardenCloche)tile;
		if (!cloche.isFullCloche()) return;
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		try
		{
		GL11.glTranslated(x+.5, y, z+.5);
		int facing = cloche.getFacing();
		GL11.glRotatef(facing == 3 ? 180 : facing == 4 ? 90 : facing == 5 ? -90 : 0, 0, 1, 0);
		GL11.glTranslated(-.5, 0, -.5);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 0, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/models/belljar.png");
		MODEL.renderOnly("base_a", "base_b");
		ClientUtils.bindTexture("immersiveengineering:textures/models/belljar_wood.png");
		MODEL.renderOnly("farmland");
		renderSoil(cloche);
		renderPlant(cloche, partialTicks);
		ClientUtils.bindTexture("immersiveengineering:textures/models/belljar.png");
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		MODEL.renderOnly("glass");
		}
		finally
		{
			GL11.glPopAttrib();
			GL11.glPopMatrix();
		}
	}
	/** Soil remains visible even when no seed has been inserted. */
	private void renderSoil(TileEntityGardenCloche tile)
	{
		ItemStack soil=tile.getStackInSlot(0);
		if (soil==null || soil.stackSize<=0 || soil.getItem()==null) return;
		Block block=Block.getBlockFromItem(soil.getItem());
		IIcon ground=GardenClocheSoil.dirt(soil) ? Blocks.farmland.getIcon(1,7)
                : soil.getItem()==Items.water_bucket && soil.getItemDamage()==0 ? Blocks.water.getIcon(1,0)
				: block==null ? null : block.getIcon(1,soil.getItemDamage());
		if (ground==null) return;
		ClientUtils.bindAtlas(0);
		GL11.glDisable(GL11.GL_LIGHTING); GL11.glDisable(GL11.GL_CULL_FACE);
		Tessellator tess=Tessellator.instance;
		tess.startDrawingQuads();
		tess.setBrightness(tile.getWorldObj().getLightBrightnessForSkyBlocks(tile.xCoord,tile.yCoord+1,tile.zCoord,0));
		tess.setColorOpaque_F(1,1,1);
		double lo=.125, hi=.875, y=1.065;
		tess.addVertexWithUV(lo,y,hi,ground.getMinU(),ground.getMaxV());
		tess.addVertexWithUV(hi,y,hi,ground.getMaxU(),ground.getMaxV());
		tess.addVertexWithUV(hi,y,lo,ground.getMaxU(),ground.getMinV());
		tess.addVertexWithUV(lo,y,lo,ground.getMinU(),ground.getMinV());
		tess.draw();
	}
	private void renderPlant(TileEntityGardenCloche tile, float partialTicks)
	{
		if (!tile.hasValidPlant()) return;
		ItemStack seed = tile.getStackInSlot(1), soil = tile.getStackInSlot(0);
		if (seed == null || soil == null) return;
		Item item = seed.getItem();
		float growth = tile.getVisualProgress(partialTicks) / (float)TileEntityGardenCloche.MAX_PROGRESS;
		Block plant = null;
		boolean builtin = TileEntityGardenCloche.builtinHarvest(seed, soil) != null;
		GardenClocheRecipe customRecipe = GardenClocheCropSelection.additional(seed, soil, builtin);
		int stage = Math.min(7, Math.round(growth * 7));
		if (customRecipe != null) { plant = customRecipe.getRenderBlock(); stage = customRecipe.getRenderStage(growth); }
		else if (!builtin) return;
		else if (item == Items.wheat_seeds) plant = Blocks.wheat;
		else if (item == Items.carrot) plant = Blocks.carrots;
		else if (item == Items.potato) plant = Blocks.potatoes;
		else if (item == Items.nether_wart) { plant = Blocks.nether_wart; stage = Math.min(3, Math.round(growth * 3)); }
		else if (item == Items.pumpkin_seeds) { plant = Blocks.pumpkin_stem; stage = Math.min(7, Math.round(growth * 14)); }
		else if (item == Items.melon_seeds) { plant = Blocks.melon_stem; stage = Math.min(7, Math.round(growth * 14)); }
		else if (item == Items.reeds) { plant = Blocks.reeds; stage = 0; }
		else if (item == IEContent.itemSeeds) { plant = IEContent.blockCrop; stage = Math.min(4, Math.round(growth * 4)); }
		else if (item == Item.getItemFromBlock(Blocks.cactus)) { plant = Blocks.cactus; stage = 0; }
		else if (item == Item.getItemFromBlock(Blocks.red_mushroom)) { plant = Blocks.red_mushroom; stage = 0; }
		else if (item == Item.getItemFromBlock(Blocks.brown_mushroom)) { plant = Blocks.brown_mushroom; stage = 0; }
		if (plant == null) return;
		ClientUtils.bindAtlas(0);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		tess.setBrightness(tile.getWorldObj().getLightBrightnessForSkyBlocks(tile.xCoord, tile.yCoord+1, tile.zCoord, 0));
		tess.setColorOpaque_F(1, 1, 1);
		boolean cocoa = plant == Blocks.cocoa;
		IIcon icon = plant.getIcon(0, cocoa ? Math.min(2, stage)*4 : stage);
		boolean cactus = builtin && item == Item.getItemFromBlock(Blocks.cactus);
		boolean stacked = cactus || (builtin && item == Items.reeds);
		GardenClocheRecipe.RenderStyle style=customRecipe==null ? GardenClocheRecipe.RenderStyle.CROSS : customRecipe.getRenderStyle();
		if (customRecipe != null && customRecipe.getRenderTop() != null)
		{
			// A compact three-section approximation for chorus and registered stacked plants.
			double section=.46, bottom=1.065+(growth-1)*section;
			IIcon flower = customRecipe.getRenderTop().getIcon(2, 0);
			double[] span=style==GardenClocheRecipe.RenderStyle.THIN_STACK ? GardenClocheRenderGeometry.thinSpan() : new double[]{.30,.70};
			for (int i=0; i<3; i++)
			{
				double low=Math.max(1.065,bottom+i*section), high=bottom+(i+1)*section;
				if (high>low) drawBox(tess, i==2 ? flower : icon, i==2 ? flower : icon,
						span[0],low,span[0],span[1],high,span[1]);
			}
		}
		else if (style==GardenClocheRecipe.RenderStyle.BUSH && icon!=null)
		{
			double[] box=GardenClocheRenderGeometry.bush(growth);
			drawBox(tess,icon,icon,box[0],box[1],box[2],box[3],box[4],box[5]);
		}
		else if (style==GardenClocheRecipe.RenderStyle.HANGING && icon!=null)
		{
			double[] hanging=GardenClocheRenderGeometry.hanging(growth);
			drawCross(tess,icon,hanging[0],hanging[1]);
		}
		else if (stacked)
		{
			// As in the 1.12 handler, two scaled sections slide upwards as growth advances.
			double section = .6875;
			double bottom = 1.065 + (growth-1)*section;
			for (int i = 0; i < 2; i++)
			{
				double low = Math.max(1.065, bottom + i*section);
				double high = bottom + (i+1)*section;
				if (high <= low) continue;
				if (cactus) drawBox(tess, plant.getIcon(2, 0), plant.getIcon(1, 0), .15625, low, .15625, .84375, high, .84375);
				else if (icon != null) drawCross(tess, icon, low, high-low);
			}
		}
		else if (cocoa && icon != null)
		{
			// Cocoa pods grow against a small jungle-log support; stage is encoded in bits 2-3.
			IIcon log = Blocks.log.getIcon(2, 3);
			drawBox(tess, log, Blocks.log.getIcon(1, 3), .42, 1.065, .42, .58, 2.05, .58);
			double size=.18 + .10*Math.min(2,stage);
			drawBox(tess, icon, icon, .5-size/2, 1.4, .42-size, .5+size/2, 1.4+size, .42);
		}
		else if (icon != null) drawCross(tess, icon, 1.065, .875);
		if (builtin && item == IEContent.itemSeeds && stage == 4)
		{
			IIcon top = plant.getIcon(0, 5);
			if (top != null) drawCross(tess, top, 1.94, .6875);
		}
		if (GardenClocheCropSelection.builtinStem(seed, builtin) && growth > .5f)
		{
			Block fruit = item == Items.pumpkin_seeds ? Blocks.pumpkin : Blocks.melon_block;
			double size = (growth - .5) * .5;
			double centerX = .26, centerZ = .5, bottom = 1.065;
			drawBox(tess, fruit.getIcon(2, 0), fruit.getIcon(1, 0), centerX-size/2, bottom, centerZ-size/2,
					centerX+size/2, bottom+size, centerZ+size/2);
		}
		tess.draw();
	}
	/** A textured cuboid, used for cactus and the developing stem fruit. */
	private static void drawBox(Tessellator t, IIcon side, IIcon top, double x0, double y0, double z0, double x1, double y1, double z1)
	{
		if (side == null || top == null) return;
		double u0=side.getMinU(), u1=side.getMaxU(), v0=side.getMinV(), v1=side.getMaxV();
		t.addVertexWithUV(x0,y0,z0,u0,v1); t.addVertexWithUV(x0,y1,z0,u0,v0); t.addVertexWithUV(x1,y1,z0,u1,v0); t.addVertexWithUV(x1,y0,z0,u1,v1);
		t.addVertexWithUV(x1,y0,z1,u0,v1); t.addVertexWithUV(x1,y1,z1,u0,v0); t.addVertexWithUV(x0,y1,z1,u1,v0); t.addVertexWithUV(x0,y0,z1,u1,v1);
		t.addVertexWithUV(x0,y0,z1,u0,v1); t.addVertexWithUV(x0,y1,z1,u0,v0); t.addVertexWithUV(x0,y1,z0,u1,v0); t.addVertexWithUV(x0,y0,z0,u1,v1);
		t.addVertexWithUV(x1,y0,z0,u0,v1); t.addVertexWithUV(x1,y1,z0,u0,v0); t.addVertexWithUV(x1,y1,z1,u1,v0); t.addVertexWithUV(x1,y0,z1,u1,v1);
		u0=top.getMinU(); u1=top.getMaxU(); v0=top.getMinV(); v1=top.getMaxV();
		t.addVertexWithUV(x0,y1,z1,u0,v1); t.addVertexWithUV(x1,y1,z1,u1,v1); t.addVertexWithUV(x1,y1,z0,u1,v0); t.addVertexWithUV(x0,y1,z0,u0,v0);
	}
	private static void drawCross(Tessellator tess, IIcon icon, double y, double height)
	{
		double lo=.125, hi=.875, u0=icon.getMinU(), u1=icon.getMaxU(), v0=icon.getMinV(), v1=icon.getMaxV();
		tess.addVertexWithUV(lo,y,lo,u0,v1); tess.addVertexWithUV(lo,y+height,lo,u0,v0);
		tess.addVertexWithUV(hi,y+height,hi,u1,v0); tess.addVertexWithUV(hi,y,hi,u1,v1);
		tess.addVertexWithUV(lo,y,hi,u0,v1); tess.addVertexWithUV(lo,y+height,hi,u0,v0);
		tess.addVertexWithUV(hi,y+height,lo,u1,v0); tess.addVertexWithUV(hi,y,lo,u1,v1);
	}

}
