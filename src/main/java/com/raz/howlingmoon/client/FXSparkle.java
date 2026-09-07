package com.raz.howlingmoon.client;

import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class FXSparkle extends Particle {
   private static final ResourceLocation texture = new ResourceLocation("howlingmoon:textures/particles/scent.png");
   private static final Queue<FXSparkle> queuedRenders = new ArrayDeque();
   private float f;
   private float f1;
   private float f2;
   private float f3;
   private float f4;
   private float f5;

   public FXSparkle(World world, double d, double d1, double d2, float size, float red, float green, float blue, int maxAge) {
      super(world, d, d1, d2, (double)0.0F, (double)0.0F, (double)0.0F);
      this.particleRed = red;
      this.particleGreen = green;
      this.particleBlue = blue;
      this.particleAlpha = 0.5F;
      this.particleGravity = 0.0F;
      this.motionX = this.motionY = this.motionZ = (double)0.0F;
      this.particleScale *= size;
      this.particleMaxAge = maxAge;
      this.setSize(0.01F, 0.01F);
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
   }

   public static void dispatchQueuedRenders(Tessellator tessellator) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.75F);
      Minecraft.getMinecraft().renderEngine.bindTexture(texture);
      if (!queuedRenders.isEmpty()) {
         tessellator.getBuffer().begin(7, DefaultVertexFormats.POSITION_TEX_LMAP_COLOR);

         for(FXSparkle sparkle : queuedRenders) {
            sparkle.renderQueued(tessellator);
         }

         tessellator.draw();
      }

      queuedRenders.clear();
   }

   private void renderQueued(Tessellator tessellator) {
      float f10 = 0.5F * this.particleScale;
      float f11 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)this.f - interpPosX);
      float f12 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)this.f - interpPosY);
      float f13 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)this.f - interpPosZ);
      int combined = 15728880;
      int k3 = combined >> 16 & '\uffff';
      int l3 = combined & '\uffff';
      tessellator.getBuffer().pos((double)(f11 - this.f1 * f10 - this.f4 * f10), (double)(f12 - this.f2 * f10), (double)(f13 - this.f3 * f10 - this.f5 * f10)).tex((double)0.0F, (double)1.0F).lightmap(k3, l3).color(this.particleRed, this.particleGreen, this.particleBlue, 0.5F).endVertex();
      tessellator.getBuffer().pos((double)(f11 - this.f1 * f10 + this.f4 * f10), (double)(f12 + this.f2 * f10), (double)(f13 - this.f3 * f10 + this.f5 * f10)).tex((double)1.0F, (double)1.0F).lightmap(k3, l3).color(this.particleRed, this.particleGreen, this.particleBlue, 0.5F).endVertex();
      tessellator.getBuffer().pos((double)(f11 + this.f1 * f10 + this.f4 * f10), (double)(f12 + this.f2 * f10), (double)(f13 + this.f3 * f10 + this.f5 * f10)).tex((double)1.0F, (double)0.0F).lightmap(k3, l3).color(this.particleRed, this.particleGreen, this.particleBlue, 0.5F).endVertex();
      tessellator.getBuffer().pos((double)(f11 + this.f1 * f10 - this.f4 * f10), (double)(f12 - this.f2 * f10), (double)(f13 + this.f3 * f10 - this.f5 * f10)).tex((double)0.0F, (double)0.0F).lightmap(k3, l3).color(this.particleRed, this.particleGreen, this.particleBlue, 0.5F).endVertex();
   }

   public void renderParticle(BufferBuilder wr, Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      this.f = f;
      this.f1 = f1;
      this.f2 = f2;
      this.f3 = f3;
      this.f4 = f4;
      this.f5 = f5;
      queuedRenders.add(this);
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setExpired();
      }

      this.posX += this.motionX;
      this.posY += this.motionY;
      this.posZ += this.motionZ;
      this.motionX *= (double)0.98F;
      this.motionY *= (double)0.98F;
      this.motionZ *= (double)0.98F;
   }

   public void setGravity(float value) {
      this.particleGravity = value;
   }

   public void setSpeed(float mx, float my, float mz) {
      this.motionX = (double)mx;
      this.motionY = (double)my;
      this.motionZ = (double)mz;
   }
}
