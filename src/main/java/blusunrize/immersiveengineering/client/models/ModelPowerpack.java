/* Adapted from Immersive Engineering 1.12.2, BluSunrize (2017).
 * Licensed under Blu's License of Common Sense; see LICENSE. */
package blusunrize.immersiveengineering.client.models;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class ModelPowerpack extends ModelBiped
{
	public ModelRenderer[] modelParts;
	public ModelRenderer[] colouredParts;

	public ModelPowerpack(float modelSize, float p_i1149_2_, int textureWidthIn, int textureHeightIn)
	{
		super(modelSize, p_i1149_2_, textureWidthIn, textureHeightIn);
		modelParts = new ModelRenderer[8];
		colouredParts = new ModelRenderer[4];

		this.modelParts[0] = new ModelRenderer(this, 40, 0);
		this.modelParts[0].addBox(-4f, -5f, -2f, 8, 10, 3, 0);
		this.modelParts[0].setRotationPoint(0, 5, 4);
		this.bipedBody.addChild(modelParts[0]);

		this.modelParts[1] = new ModelRenderer(this, 12, 0);
		this.modelParts[1].addBox(-3f, -2f, -2f, 6, 4, 4, 0);
		this.modelParts[1].setRotationPoint(0, 12, 4f);
		this.bipedBody.addChild(modelParts[1]);

		this.modelParts[2] = new ModelRenderer(this, 0, 0);
		this.modelParts[2].addBox(-1f, -4f, -1f, 2, 8, 2, 0);
		this.modelParts[2].setRotationPoint(-5f, 5, 3f);
		this.bipedBody.addChild(modelParts[2]);

		this.modelParts[3] = new ModelRenderer(this, 0, 0);
		this.modelParts[3].addBox(-1f, -4.0f, -1f, 2, 8, 2, 0);
		this.modelParts[3].setRotationPoint(5f, 5, 3f);
		this.modelParts[3].rotateAngleZ = 3.14159f;
		this.bipedBody.addChild(modelParts[3]);


		ModelRenderer gauge = new ModelRenderer(this, 40, 13);
		gauge.addBox(-.5f, -1.5f, -.5f, 1, 3, 1, 0);
		gauge.setRotationPoint(-3f, 5.5f, 5f);
		this.bipedBody.addChild(gauge);

		gauge = new ModelRenderer(this, 40, 13);
		gauge.addBox(-.5f, -1.5f, -.5f, 1, 3, 1, 0);
		gauge.setRotationPoint(1f, 5.5f, 5f);
		this.bipedBody.addChild(gauge);

		gauge = new ModelRenderer(this, 44, 13);
		gauge.addBox(-2f, -.5f, -.5f, 3, 1, 1, 0);
		gauge.setRotationPoint(-.5f, 3.5f, 5f);
		this.bipedBody.addChild(gauge);

		gauge = new ModelRenderer(this, 44, 13);
		gauge.addBox(-2f, -.5f, -.5f, 3, 1, 1, 0);
		gauge.setRotationPoint(-.5f, 7.5f, 5f);
		this.bipedBody.addChild(gauge);

		this.modelParts[7] = new ModelRenderer(this, 52, 14);
		this.modelParts[7].addBox(-.5f, -3.5f, -.5f, 1, 4, 1, -.25f);
		this.modelParts[7].setRotationPoint(-1f, 7.625f, 5f);
		this.modelParts[7].rotateAngleZ = 0.7853975f;
		this.bipedBody.addChild(modelParts[7]);

		ModelRenderer connector = new ModelRenderer(this, 17, 9);
		connector.addBox(-1f, -1.5f, -1.5f, 3, 3, 3, 0);
		connector.setRotationPoint(-4.5f, 0f, 0f);
		this.modelParts[1].addChild(connector);

		connector = new ModelRenderer(this, 17, 9);
		connector.addBox(-1f, -1.5f, -1.5f, 3, 3, 3, -.375f);
		connector.setRotationPoint(-6f, 0f, 0);
		this.modelParts[1].addChild(connector);

		connector = new ModelRenderer(this, 29, 9);
		connector.addBox(-1f, -1.5f, -1.5f, 1, 3, 3, 0);
		connector.setRotationPoint(-6.25f, 0f, 0);
		this.modelParts[1].addChild(connector);

		connector = new ModelRenderer(this, 12, 8);
		connector.addBox(-.5f, -1f, -1f, 2, 2, 2, 0);
		connector.setRotationPoint(-7.5f, 0f, 0f);
		this.modelParts[1].addChild(connector);


		connector = new ModelRenderer(this, 17, 9);
		connector.addBox(-1f, -1.5f, -1.5f, 3, 3, 3, 0);
		connector.setRotationPoint(4.5f, 0f, 0f);
		connector.rotateAngleY = 3.14159f;
		this.modelParts[1].addChild(connector);

		connector = new ModelRenderer(this, 17, 9);
		connector.addBox(-1f, -1.5f, -1.5f, 3, 3, 3, -.375f);
		connector.setRotationPoint(6f, 0f, 0);
		connector.rotateAngleY = 3.14159f;
		this.modelParts[1].addChild(connector);

		connector = new ModelRenderer(this, 29, 9);
		connector.addBox(-1f, -1.5f, -1.5f, 1, 3, 3, 0);
		connector.setRotationPoint(6.25f, 0f, 0);
		connector.rotateAngleY = 3.14159f;
		this.modelParts[1].addChild(connector);

		connector = new ModelRenderer(this, 12, 8);
		connector.addBox(-.5f, -1f, -1f, 2, 2, 2, 0);
		connector.setRotationPoint(7.5f, 0f, 0f);
		connector.rotateAngleY = 3.14159f;
		this.modelParts[1].addChild(connector);

		for(int i = 0; i < 3; i++)
		{
			float pos = 3.125f-i*2.25f;
			ModelRenderer tube = new ModelRenderer(this, 56, 19);
			tube.addBox(-1f, -1f, -1f, 2, 2, 2, -.25f);
			tube.setRotationPoint(pos, 1, 5);
			tube.rotateAngleX = (float)Math.toRadians(-45);
			this.bipedBody.addChild(tube);

			ModelRenderer tube2 = new ModelRenderer(this, 52, 18);
			tube2.addBox(-.5f, -2f, -.5f, 1, 3, 1, 0);
			tube2.setRotationPoint(0, -.5f, 0);
			tube.addChild(tube2);

			tube2 = new ModelRenderer(this, 56, 15);
			tube2.addBox(-1f, -2f, -1f, 2, 2, 2, 0);
			tube2.setRotationPoint(0, -.75f, 0);
			tube.addChild(tube2);

			tube2 = new ModelRenderer(this, 56, 13);
			tube2.addBox(-.5f, -1f, -.5f, 1, 1, 1, 0);
			tube2.setRotationPoint(0, -2.25f, 0);
			tube.addChild(tube2);

			tube2 = new ModelRenderer(this, 56, 13);
			tube2.addBox(-.5f, -1f, -.5f, 1, 1, 1, -.25f);
			tube2.setRotationPoint(0, -3f, 0);
			tube.addChild(tube2);
		}

		this.bipedBody.cubeList.clear();
		this.bipedHead.isHidden = true;
		this.bipedHeadwear.isHidden = true;
		this.bipedLeftArm.isHidden = true;
		this.bipedRightArm.isHidden = true;
		this.bipedLeftLeg.isHidden = true;
		this.bipedRightLeg.isHidden = true;
	}

}
