package com.raz.howlingmoon.client;

import com.raz.howlingmoon.entities.EntityHunter;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderHunter extends RenderLiving {
   protected ResourceLocation texture;

   public RenderHunter(RenderManager renderManager) {
      super(renderManager, new ModelHunter(), 0.5F);
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerBipedArmor(this) {
         protected void initArmor() {
            this.modelLeggings = new ModelHunter(0.5F);
            this.modelArmor = new ModelHunter(1.0F);
         }
      });
      this.setEntityTexture();
   }

   protected void preRenderCallback(EntityLivingBase entity, float f) {
      this.preRenderCallbackHunter((EntityHunter)entity, f);
   }

   protected void preRenderCallbackHunter(EntityHunter entity, float f) {
   }

   protected void setEntityTexture() {
      this.texture = new ResourceLocation("howlingmoon:textures/mob/hunter.png");
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.texture;
   }
}
