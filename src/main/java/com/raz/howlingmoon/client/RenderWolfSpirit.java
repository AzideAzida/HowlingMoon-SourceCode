package com.raz.howlingmoon.client;

import com.raz.howlingmoon.entities.EntityWolfSpirit;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderWolfSpirit extends RenderLiving {
   protected ResourceLocation texture;
   protected ResourceLocation textureBlack;
   protected ResourceLocation textureRed;
   protected ResourceLocation textureTimber;
   protected ResourceLocation textureKillerwolf;

   public RenderWolfSpirit(RenderManager renderManager) {
      super(renderManager, new ModelDireWolf(), 0.5F);
      this.setEntityTexture();
   }

   public void doRender(EntityLiving entity, double x, double y, double z, float f, float partialTicks) {
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
      super.doRender(entity, x, y, z, f, partialTicks);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   protected void preRenderCallback(EntityLivingBase entity, float f) {
      this.preRenderCallbackWerewolf((EntityWolfSpirit)entity, f);
   }

   protected void preRenderCallbackWerewolf(EntityWolfSpirit entity, float f) {
   }

   protected void setEntityTexture() {
      this.texture = new ResourceLocation("howlingmoon:textures/mob/werewolf_white.png");
      this.textureBlack = new ResourceLocation("howlingmoon:textures/mob/werewolf_black.png");
      this.textureTimber = new ResourceLocation("howlingmoon:textures/mob/werewolf_timber.png");
      this.textureKillerwolf = new ResourceLocation("howlingmoon:textures/mob/werewolf_killerwolf.png");
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      int temp = ((EntityWolfSpirit)entity).getFurColor();
      switch (temp) {
         case 0:
            return this.texture;
         case 1:
            return this.textureBlack;
         case 2:
            return this.textureTimber;
         case 3:
            return this.textureKillerwolf;
         default:
            return this.texture;
      }
   }
}
