package com.raz.howlingmoon.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.util.ResourceLocation;

public class GuiButtonSpecial extends GuiButton {
   protected static final ResourceLocation BUTTON_TEXTURES = new ResourceLocation("howlingmoon:textures/gui/skill_box.png");

   public GuiButtonSpecial(int buttonId, int x, int y, int widthIn, int heightIn) {
      super(buttonId, x, y, widthIn, heightIn, "");
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
         int i = this.getHoverState(this.hovered);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         if (this.hovered) {
            this.drawTexturedModalRect(this.x, this.y, 200, 31, this.width, this.height);
         } else {
            this.drawTexturedModalRect(this.x, this.y, 200, 17, this.width, this.height);
         }

         this.mouseDragged(mc, mouseX, mouseY);
      } else if (this.hovered) {
         this.hovered = false;
      }

   }
}
