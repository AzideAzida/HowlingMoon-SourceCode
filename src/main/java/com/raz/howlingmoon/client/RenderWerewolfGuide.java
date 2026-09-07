package com.raz.howlingmoon.client;

import com.raz.howlingmoon.entities.EntityWerewolfGuide;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderWerewolfGuide extends RenderLiving {
   protected ResourceLocation texture;
   protected ResourceLocation textureBlack;
   protected ResourceLocation textureRed;
   protected ResourceLocation textureTimber;
   protected ResourceLocation textureKillerwolf;

   public RenderWerewolfGuide(RenderManager renderManager) {
      super(renderManager, new ModelWerewolf(), 0.5F);
      this.setEntityTexture();
   }

   protected void preRenderCallback(EntityLivingBase entity, float f) {
      this.preRenderCallbackWerewolf((EntityWerewolfGuide)entity, f);
   }

   protected void preRenderCallbackWerewolf(EntityWerewolfGuide entity, float f) {
   }

   protected void setEntityTexture() {
      this.texture = new ResourceLocation("howlingmoon:textures/mob/werewolf_white.png");
      this.textureBlack = new ResourceLocation("howlingmoon:textures/mob/werewolf_black.png");
      this.textureTimber = new ResourceLocation("howlingmoon:textures/mob/werewolf_timber.png");
      this.textureKillerwolf = new ResourceLocation("howlingmoon:textures/mob/werewolf_killerwolf.png");
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      int temp = ((EntityWerewolfGuide)entity).getFurColor();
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
