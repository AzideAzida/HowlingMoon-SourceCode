package com.raz.howlingmoon.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class GuiButtonSkillTab extends GuiButton {
   public ResourceLocation buttonTexture = new ResourceLocation("howlingmoon:textures/gui/skill_box.png");
   public int number;
   public int active;

   public GuiButtonSkillTab(int id, int xPos, int yPos, int number) {
      super(id, xPos, yPos, 29, 28, "");
      this.number = number;
   }

   public void drawButton(Minecraft p_146112_1_, int p_146112_2_, int p_146112_3_, float partialTicks) {
      if (this.visible) {
         p_146112_1_.getTextureManager().bindTexture(this.buttonTexture);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.blendFunc(770, 771);
         this.drawTexturedModalRect(this.x, this.y, 16, 16 + this.active * 28, this.width, this.height);
         this.drawTexturedModalRect(this.x + 4, this.y + 5, 16 + this.number * 18, 72, 18, 18);
         this.mouseDragged(p_146112_1_, p_146112_2_, p_146112_3_);
      }

   }

   public void hoverState(boolean state) {
      if (state) {
      }

   }
}
