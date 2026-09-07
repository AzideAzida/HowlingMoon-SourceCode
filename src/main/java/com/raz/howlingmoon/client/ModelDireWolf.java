package com.raz.howlingmoon.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;

public class ModelDireWolf extends ModelBase {
   public ModelRenderer wolfHeadMain;
   public ModelRenderer wolfBody;
   public ModelRenderer wolfLeg1;
   public ModelRenderer wolfLeg2;
   public ModelRenderer wolfLeg3;
   public ModelRenderer wolfLeg4;
   ModelRenderer wolfTail;
   ModelRenderer wolfMane;
   public int heldItemLeft;
   public int heldItemRight;
   public boolean isSneak;

   public ModelDireWolf() {
      this.textureWidth = 128;
      this.textureHeight = 128;
      float f = 0.0F;
      float f1 = 13.5F;
      this.wolfHeadMain = new ModelRenderer(this, 0, 65);
      this.wolfHeadMain.addBox(-3.0F, -3.0F, -2.0F, 6, 6, 4, f);
      this.wolfHeadMain.setRotationPoint(-1.0F, f1, -7.0F);
      this.wolfBody = new ModelRenderer(this, 18, 79);
      this.wolfBody.addBox(-4.0F, -2.0F, -3.0F, 6, 9, 6, f);
      this.wolfBody.setRotationPoint(0.0F, 14.0F, 2.0F);
      this.wolfMane = new ModelRenderer(this, 21, 65);
      this.wolfMane.addBox(-4.0F, -3.0F, -3.0F, 8, 6, 7, f);
      this.wolfMane.setRotationPoint(-1.0F, 14.0F, -3.0F);
      this.wolfLeg1 = new ModelRenderer(this, 0, 83);
      this.wolfLeg1.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, f);
      this.wolfLeg1.setRotationPoint(-2.5F, 16.0F, 7.0F);
      this.wolfLeg2 = new ModelRenderer(this, 0, 83);
      this.wolfLeg2.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, f);
      this.wolfLeg2.setRotationPoint(0.5F, 16.0F, 7.0F);
      this.wolfLeg3 = new ModelRenderer(this, 0, 83);
      this.wolfLeg3.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, f);
      this.wolfLeg3.setRotationPoint(-2.5F, 16.0F, -4.0F);
      this.wolfLeg4 = new ModelRenderer(this, 0, 83);
      this.wolfLeg4.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, f);
      this.wolfLeg4.setRotationPoint(0.5F, 16.0F, -4.0F);
      this.wolfTail = new ModelRenderer(this, 9, 83);
      this.wolfTail.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, f);
      this.wolfTail.setRotationPoint(-1.0F, 12.0F, 8.0F);
      this.wolfHeadMain.setTextureOffset(16, 79).addBox(-3.0F, -5.0F, 0.0F, 2, 2, 1, f);
      this.wolfHeadMain.setTextureOffset(16, 79).addBox(1.0F, -5.0F, 0.0F, 2, 2, 1, f);
      this.wolfHeadMain.setTextureOffset(0, 75).addBox(-1.5F, 0.0F, -5.0F, 3, 3, 4, f);
   }

   public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
      super.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
      this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
      this.wolfHeadMain.renderWithRotation(scale);
      this.wolfBody.render(scale);
      this.wolfLeg1.render(scale);
      this.wolfLeg2.render(scale);
      this.wolfLeg3.render(scale);
      this.wolfLeg4.render(scale);
      this.wolfTail.render(scale);
      this.wolfMane.render(scale);
   }

   public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
      super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);
      this.wolfHeadMain.rotateAngleX = headPitch / (180F / (float)Math.PI);
      this.wolfHeadMain.rotateAngleY = netHeadYaw / (180F / (float)Math.PI);
      this.wolfBody.rotateAngleX = ((float)Math.PI / 2F);
      this.wolfMane.rotateAngleX = this.wolfBody.rotateAngleX;
      this.wolfTail.rotateAngleX = -5.0F;
      this.wolfLeg1.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      this.wolfLeg2.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
      this.wolfLeg3.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
      this.wolfLeg4.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
   }

   public void setModelAttributes(ModelBase model) {
      super.setModelAttributes(model);
      if (model instanceof ModelDireWolf) {
         ModelDireWolf modelbiped = (ModelDireWolf)model;
         this.heldItemLeft = modelbiped.heldItemLeft;
         this.heldItemRight = modelbiped.heldItemRight;
         this.isSneak = modelbiped.isSneak;
      }

   }

   public void postRenderArm(float scale, EnumHandSide side) {
      this.getArmForSide(side).postRender(scale);
   }

   protected ModelRenderer getArmForSide(EnumHandSide side) {
      return side == EnumHandSide.LEFT ? this.wolfTail : this.wolfHeadMain;
   }

   protected EnumHandSide getMainHand(Entity entityIn) {
      return entityIn instanceof EntityLivingBase ? ((EntityLivingBase)entityIn).getPrimaryHand() : EnumHandSide.RIGHT;
   }
}
