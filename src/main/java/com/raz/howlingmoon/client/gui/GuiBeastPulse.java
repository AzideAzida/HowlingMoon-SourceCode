package com.raz.howlingmoon.client.gui;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GuiBeastPulse extends Gui {
   private Minecraft mc;
   private static final ResourceLocation texture = new ResourceLocation("howlingmoon:textures/gui/werewolf_rage.png");

   public GuiBeastPulse(Minecraft mc) {
      this.mc = mc;
   }

   @SubscribeEvent
   public void onRenderExperienceBar(RenderGameOverlayEvent event) {
      if (!event.isCancelable() && event.getType() == ElementType.EXPERIENCE) {
         IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (wolf.getDisplayRage()) {
            float alpha;
            if (wolf.getTick() - 2400 < 51) {
               alpha = (float)(wolf.getTick() - 2400) / 50.0F;
            } else {
               alpha = 1.0F - (float)(wolf.getTick() - 2450) / 50.0F;
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
            this.mc.getTextureManager().bindTexture(texture);
            this.drawTexturedModalRect(0, 0, 0, 0, this.mc.displayWidth, this.mc.displayHeight);
         }

      }
   }
}
