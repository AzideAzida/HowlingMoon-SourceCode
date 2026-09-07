package com.raz.howlingmoon.client;

import com.raz.howlingmoon.entities.EntityStun;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class RenderStun extends Render<EntityStun> {
   private static final ResourceLocation stunTexture = new ResourceLocation("howlingmoon:textures/mob/stun.png");

   public RenderStun(RenderManager renderManager) {
      super(renderManager);
   }

   public void doRender(EntityStun entity, double x, double y, double z, float entityYaw, float partialTicks) {
      GlStateManager.pushMatrix();
      this.bindTexture(stunTexture);
      GlStateManager.translate((float)x, (float)y, (float)z);
      GlStateManager.enableRescaleNormal();
      if (entity.riderHeight > 0.0F) {
         GlStateManager.scale(0.5F + entity.width, entity.height + entity.riderHeight, 0.5F + entity.width);
      } else {
         GlStateManager.scale(0.5F + entity.width, 1.0F, 0.5F + entity.width);
      }

      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder vertexbuffer = tessellator.getBuffer();
      float f4 = 1.0F;
      float f5 = 0.5F;
      float f6 = 0.25F;
      if (this.renderOutlines) {
         GlStateManager.enableColorMaterial();
         GlStateManager.enableOutlineMode(this.getTeamColor(entity));
      }

      vertexbuffer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)-0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)-0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)-0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)-0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)-0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)-0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)-0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)-0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)-0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)-0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)-0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)-0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)0.0F, (double)-0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)-0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)0.5F, (double)1.0F, (double)0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)0.5F).tex((double)0.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)0.0F, (double)-0.5F).tex((double)1.0F, (double)1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)-0.5F).tex((double)1.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      vertexbuffer.pos((double)-0.5F, (double)1.0F, (double)0.5F).tex((double)0.0F, (double)0.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
      tessellator.draw();
      if (this.renderOutlines) {
         GlStateManager.disableOutlineMode();
         GlStateManager.disableColorMaterial();
      }

      GlStateManager.disableRescaleNormal();
      GlStateManager.popMatrix();
      super.doRender(entity, x, y, z, entityYaw, partialTicks);
   }

   protected ResourceLocation getEntityTexture(EntityStun entity) {
      return null;
   }
}
