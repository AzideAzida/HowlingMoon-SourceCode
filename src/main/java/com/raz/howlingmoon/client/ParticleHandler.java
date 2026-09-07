package com.raz.howlingmoon.client;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ParticleHandler {
   private ParticleHandler() {
   }

   @SubscribeEvent
   public static void onRenderWorldLast(RenderWorldLastEvent event) {
      Tessellator tessellator = Tessellator.getInstance();
      GlStateManager.pushMatrix();
      GlStateManager.depthMask(false);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      FXScent.dispatchQueuedRenders(tessellator);
      FXSparkle.dispatchQueuedRenders(tessellator);
      GlStateManager.disableBlend();
      GlStateManager.depthMask(true);
      GlStateManager.popMatrix();
   }
}
