package com.raz.howlingmoon.client;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHandSide;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ModelWerewolf extends ModelBiped {
   public ModelRenderer bipedLeftArmwear;
   public ModelRenderer bipedRightArmwear;
   public ModelRenderer bipedLeftLegwear;
   public ModelRenderer bipedRightLegwear;
   public ModelRenderer bipedBodyWear;
   private ModelRenderer bipedCape;
   private ModelRenderer bipedDeadmau5Head;
   private boolean smallArms;
   ModelRenderer leftEar;
   ModelRenderer rightEar;
   ModelRenderer tail;
   ModelRenderer nose;

   public ModelWerewolf() {
      this(0.0F);
   }

   public ModelWerewolf(float modelSize) {
      this(modelSize, false);
   }

   public ModelWerewolf(float modelSize, boolean smallArmsIn) {
      super(modelSize, 0.0F, 128, 128);
      this.smallArms = smallArmsIn;
      this.bipedDeadmau5Head = new ModelRenderer(this, 24, 0);
      this.bipedDeadmau5Head.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, modelSize);
      this.bipedCape = new ModelRenderer(this, 0, 0);
      this.bipedCape.setTextureSize(64, 32);
      this.bipedCape.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, modelSize);
      if (smallArmsIn) {
         this.bipedLeftArm = new ModelRenderer(this, 32, 48);
         this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, modelSize);
         this.bipedLeftArm.setRotationPoint(5.0F, 2.5F, 0.0F);
         this.bipedRightArm = new ModelRenderer(this, 40, 16);
         this.bipedRightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, modelSize);
         this.bipedRightArm.setRotationPoint(-5.0F, 2.5F, 0.0F);
         this.bipedLeftArmwear = new ModelRenderer(this, 48, 48);
         this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, modelSize + 0.25F);
         this.bipedLeftArmwear.setRotationPoint(5.0F, 2.5F, 0.0F);
         this.bipedRightArmwear = new ModelRenderer(this, 40, 32);
         this.bipedRightArmwear.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, modelSize + 0.25F);
         this.bipedRightArmwear.setRotationPoint(-5.0F, 2.5F, 10.0F);
      } else {
         this.bipedLeftArm = new ModelRenderer(this, 32, 48);
         this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, modelSize);
         this.bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
         this.bipedLeftArmwear = new ModelRenderer(this, 48, 48);
         this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, modelSize + 0.25F);
         this.bipedLeftArmwear.setRotationPoint(5.0F, 2.0F, 0.0F);
         this.bipedRightArmwear = new ModelRenderer(this, 40, 32);
         this.bipedRightArmwear.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, modelSize + 0.25F);
         this.bipedRightArmwear.setRotationPoint(-5.0F, 2.0F, 10.0F);
      }

      this.bipedLeftLeg = new ModelRenderer(this, 16, 48);
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, modelSize);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
      this.bipedLeftLegwear = new ModelRenderer(this, 0, 48);
      this.bipedLeftLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, modelSize + 0.25F);
      this.bipedLeftLegwear.setRotationPoint(1.9F, 12.0F, 0.0F);
      this.bipedRightLegwear = new ModelRenderer(this, 0, 32);
      this.bipedRightLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, modelSize + 0.25F);
      this.bipedRightLegwear.setRotationPoint(-1.9F, 12.0F, 0.0F);
      this.bipedBodyWear = new ModelRenderer(this, 16, 32);
      this.bipedBodyWear.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, modelSize + 0.25F);
      this.bipedBodyWear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.leftEar = new ModelRenderer(this, 0, 0);
      this.leftEar.addBox(2.0F, -10.0F, 0.0F, 2, 2, 1);
      this.leftEar.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.leftEar.setTextureSize(64, 64);
      this.leftEar.mirror = true;
      this.setRotation(this.leftEar, 0.0F, 0.0F, 0.0F);
      this.rightEar = new ModelRenderer(this, 0, 0);
      this.rightEar.addBox(-4.0F, -10.0F, 0.0F, 2, 2, 1);
      this.rightEar.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.rightEar.setTextureSize(64, 64);
      this.rightEar.mirror = true;
      this.setRotation(this.rightEar, 0.0F, 0.0F, 0.0F);
      this.rightEar.mirror = false;
      this.tail = new ModelRenderer(this, 56, 16);
      this.tail.addBox(0.0F, 0.0F, 0.0F, 2, 10, 2);
      this.tail.setRotationPoint(-1.0F, 10.0F, 0.0F);
      this.tail.setTextureSize(64, 64);
      this.tail.mirror = true;
      this.setRotation(this.tail, 0.8F, 0.0F, 0.0F);
      this.nose = new ModelRenderer(this, 25, 0);
      this.nose.addBox(-2.0F, -4.0F, -7.0F, 4, 3, 3);
      this.nose.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.nose.setTextureSize(64, 64);
      this.nose.mirror = true;
      this.setRotation(this.nose, 0.0F, 0.0F, 0.0F);
   }

   public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
      this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
      this.setRotationAnglesExtras(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
      if (entityIn instanceof EntityPlayer) {
         if (((IWerewolfCapability)((EntityPlayer)entityIn).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).isTransformed()) {
            this.leftEar.render(scale);
            this.rightEar.render(scale);
            this.tail.render(scale);
            this.nose.render(scale);
         }

         if (((EntityPlayer)entityIn).isBeingRidden()) {
            this.bipedRightArm.rotateAngleX = -3.0F;
            this.bipedLeftArm.rotateAngleX = -3.0F;
            this.bipedRightArmwear.rotateAngleX = -3.0F;
            this.bipedLeftArmwear.rotateAngleX = -3.0F;
         }
      } else {
         this.leftEar.render(scale);
         this.rightEar.render(scale);
         this.tail.render(scale);
         this.nose.render(scale);
      }

      GlStateManager.pushMatrix();
      if (this.isChild) {
         float f = 2.0F;
         GlStateManager.scale(0.75F, 0.75F, 0.75F);
         GlStateManager.translate(0.0F, 16.0F * scale, 0.0F);
         this.bipedHead.render(scale);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(0.5F, 0.5F, 0.5F);
         GlStateManager.translate(0.0F, 24.0F * scale, 0.0F);
         this.bipedBody.render(scale);
         this.bipedRightArm.render(scale);
         this.bipedLeftArm.render(scale);
         this.bipedRightLeg.render(scale);
         this.bipedLeftLeg.render(scale);
         this.bipedHeadwear.render(scale);
      } else {
         if (entityIn.isSneaking()) {
            GlStateManager.translate(0.0F, 0.2F, 0.0F);
         }

         this.bipedHead.render(scale);
         this.bipedBody.render(scale);
         this.bipedRightArm.render(scale);
         this.bipedLeftArm.render(scale);
         this.bipedRightLeg.render(scale);
         this.bipedLeftLeg.render(scale);
         this.bipedHeadwear.render(scale);
      }

      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      if (this.isChild) {
         float f = 2.0F;
         GlStateManager.scale(0.5F, 0.5F, 0.5F);
         GlStateManager.translate(0.0F, 24.0F * scale, 0.0F);
         this.bipedLeftLegwear.render(scale);
         this.bipedRightLegwear.render(scale);
         this.bipedLeftArmwear.render(scale);
         this.bipedRightArmwear.render(scale);
         this.bipedBodyWear.render(scale);
      } else {
         if (entityIn.isSneaking()) {
            GlStateManager.translate(0.0F, 0.2F, 0.0F);
         }

         this.bipedLeftLegwear.render(scale);
         this.bipedRightLegwear.render(scale);
         this.bipedLeftArmwear.render(scale);
         this.bipedRightArmwear.render(scale);
         this.bipedBodyWear.render(scale);
      }

      GlStateManager.popMatrix();
   }

   private void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }

   public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
      super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);
      copyModelAngles(this.bipedLeftLeg, this.bipedLeftLegwear);
      copyModelAngles(this.bipedRightLeg, this.bipedRightLegwear);
      copyModelAngles(this.bipedLeftArm, this.bipedLeftArmwear);
      copyModelAngles(this.bipedRightArm, this.bipedRightArmwear);
      copyModelAngles(this.bipedBody, this.bipedBodyWear);
      if (entityIn.isSneaking()) {
         this.bipedCape.rotationPointY = 2.0F;
      } else {
         this.bipedCape.rotationPointY = 0.0F;
      }

   }

   public void setRotationAnglesExtras(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
      this.nose.rotateAngleY = this.bipedHead.rotateAngleY;
      this.nose.rotateAngleX = this.bipedHead.rotateAngleX;
      this.nose.rotationPointY = this.bipedHead.rotationPointY;
      this.leftEar.rotateAngleY = this.bipedHead.rotateAngleY;
      this.leftEar.rotateAngleX = this.bipedHead.rotateAngleX;
      this.leftEar.rotationPointY = this.bipedHead.rotationPointY;
      this.rightEar.rotateAngleY = this.bipedHead.rotateAngleY;
      this.rightEar.rotateAngleX = this.bipedHead.rotateAngleX;
      this.rightEar.rotationPointY = this.bipedHead.rotationPointY;
      if (this.isSneak) {
         this.nose.rotationPointY = this.bipedHead.rotationPointY + 3.0F;
         this.leftEar.rotationPointY = this.bipedHead.rotationPointY + 3.0F;
         this.rightEar.rotationPointY = this.bipedHead.rotationPointY + 3.0F;
         this.tail.rotationPointY = 13.0F;
         this.tail.rotationPointZ = 5.5F;
         this.tail.rotateAngleX = 1.2F;
      } else {
         this.tail.rotationPointY = 10.0F;
         this.tail.rotationPointZ = 0.0F;
         this.tail.rotateAngleX = 0.8F;
      }

   }

   public void renderDeadmau5Head(float scale) {
      copyModelAngles(this.bipedHead, this.bipedDeadmau5Head);
      this.bipedDeadmau5Head.rotationPointX = 0.0F;
      this.bipedDeadmau5Head.rotationPointY = 0.0F;
      this.bipedDeadmau5Head.render(scale);
   }

   public void renderCape(float scale) {
      this.bipedCape.render(scale);
   }

   public void setVisible(boolean visible) {
      super.setVisible(visible);
      this.bipedLeftArmwear.showModel = visible;
      this.bipedRightArmwear.showModel = visible;
      this.bipedLeftLegwear.showModel = visible;
      this.bipedRightLegwear.showModel = visible;
      this.bipedBodyWear.showModel = visible;
      this.bipedCape.showModel = visible;
      this.bipedDeadmau5Head.showModel = visible;
   }

   public void postRenderArm(float scale, EnumHandSide side) {
      ModelRenderer modelrenderer = this.getArmForSide(side);
      if (this.smallArms) {
         float f = 0.5F * (float)(side == EnumHandSide.RIGHT ? 1 : -1);
         modelrenderer.rotationPointX += f;
         modelrenderer.postRender(scale);
         modelrenderer.rotationPointX -= f;
      } else {
         modelrenderer.postRender(scale);
      }

   }
}
