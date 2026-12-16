/* Adapted from Immersive Engineering 1.12.2, BluSunrize (2017).
 * Licensed under Blu's License of Common Sense; see LICENSE. */
package blusunrize.immersiveengineering.client.models;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelBase;
import org.lwjgl.opengl.GL11;

public class ModelEarmuffs extends ModelBiped
{
	public ModelRenderer[] modelParts;
	public ModelRenderer[] colouredParts;

	public ModelEarmuffs(float modelSize, float p_i1149_2_, int textureWidthIn, int textureHeightIn)
	{
		this(modelSize,p_i1149_2_,textureWidthIn,textureHeightIn,0xffffff);
	}
	public ModelEarmuffs(float modelSize, float p_i1149_2_, int textureWidthIn, int textureHeightIn, int colour)
	{
		super(modelSize, p_i1149_2_, textureWidthIn, textureHeightIn);
		modelParts = new ModelRenderer[8];
		colouredParts = new ModelRenderer[4];
		this.modelParts[0] = new ModelRenderer(this, 0, 16);
		this.modelParts[0].addBox(-4.5f, -8.5f, 0f, 9, 1, 1, modelSize);
		this.bipedHead.addChild(modelParts[0]);
		this.modelParts[1] = new ModelRenderer(this, 0, 18);
		this.modelParts[1].addBox(-4.5f, -7.5f, 0f, 1, 4, 1, modelSize);
		this.modelParts[0].addChild(modelParts[1]);
		this.modelParts[2] = new ModelRenderer(this, 0, 18);
		this.modelParts[2].addBox(3.5f, -7.5f, 0f, 1, 4, 1, modelSize);
		this.modelParts[0].addChild(modelParts[2]);

		this.modelParts[3] = new ModelRenderer(this, 0, 16);
		this.modelParts[3].addBox(-4.5f, -8.5f, -1.5f, 9, 1, 1, modelSize);
		this.bipedHead.addChild(modelParts[3]);
		this.modelParts[4] = new ModelRenderer(this, 0, 18);
		this.modelParts[4].addBox(-4.5f, -7.5f, -1.5f, 1, 4, 1, modelSize);
		this.modelParts[3].addChild(modelParts[4]);
		this.modelParts[5] = new ModelRenderer(this, 0, 18);
		this.modelParts[5].addBox(3.5f, -7.5f, -1.5f, 1, 4, 1, modelSize);
		this.modelParts[3].addChild(modelParts[5]);

		this.modelParts[6] = new ModelRenderer(this, 20, 24);
		this.modelParts[6].addBox(-4.375f, -5.5f, -1.75f, 1, 4, 3, modelSize+.125f);
		this.bipedHead.addChild(modelParts[6]);
		this.colouredParts[0] = new TintedPart(this, colour, 20, 16);
		this.colouredParts[0].addBox(-4.875f, -6.5f, -1.75f, 1, 5, 3, modelSize);
		this.bipedHead.addChild(colouredParts[0]);
		this.colouredParts[1] = new TintedPart(this, colour, 28, 16);
		this.colouredParts[1].addBox(-5.25f, -5f, -1.25f, 1, 3, 2, modelSize+.125f);
		this.colouredParts[0].addChild(colouredParts[1]);

		this.modelParts[7] = new ModelRenderer(this, 20, 24);
		this.modelParts[7].addBox(3.375f, -5.5f, -1.75f, 1, 4, 3, modelSize+.125f);
		this.bipedHead.addChild(modelParts[7]);
		this.colouredParts[2] = new TintedPart(this, colour, 20, 16);
		this.colouredParts[2].addBox(3.875f, -6.5f, -1.75f, 1, 5, 3, modelSize);
		this.bipedHead.addChild(colouredParts[2]);
		this.colouredParts[3] = new TintedPart(this, colour, 28, 16);
		this.colouredParts[3].addBox(4.25f, -5f, -1.25f, 1, 3, 2, modelSize+.125f);
		this.colouredParts[2].addChild(colouredParts[3]);

		this.bipedHead.cubeList.clear();
		this.bipedHeadwear.isHidden = true;
		this.bipedLeftArm.isHidden = true;
		this.bipedRightArm.isHidden = true;
		this.bipedBody.isHidden = true;
		this.bipedLeftLeg.isHidden = true;
		this.bipedRightLeg.isHidden = true;
	}

	/** Limit tint to ear pads and restore the caller's OpenGL colour afterwards. */
	private static final class TintedPart extends ModelRenderer
	{
		private final int colour;
		TintedPart(ModelBase model,int colour,int u,int v) { super(model,u,v);this.colour=colour; }
		@Override public void render(float scale)
		{
			GL11.glPushAttrib(GL11.GL_CURRENT_BIT);
			try {
				GL11.glColor4f(((colour>>16)&255)/255f,((colour>>8)&255)/255f,(colour&255)/255f,1f);
				super.render(scale);
			} finally { GL11.glPopAttrib(); }
		}
	}

}
