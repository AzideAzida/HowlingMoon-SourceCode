package com.raz.howlingmoon.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiButtonToggleKeys extends GuiButton {
   public ResourceLocation buttonTexture = new ResourceLocation("howlingmoon:textures/gui/werewolf_menu2.png");
   public int number;
   public int active;

   public GuiButtonToggleKeys(int id, int xPos, int yPos, int number) {
      super(id, xPos, yPos, 10, 10, "");
      this.number = number;
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         mc.getTextureManager().bindTexture(this.buttonTexture);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         this.drawTexturedModalRect(this.x, this.y, this.active * 10, 246, this.width, this.height);
         this.mouseDragged(mc, mouseX, mouseY);
      } else if (this.hovered) {
         this.hovered = false;
      }

   }

   public String[] text() {
      switch (this.number) {
         case 0:
            if (this.active == 1) {
               return new String[]{I18n.format("werewolf.menu.sneakJump", new Object[0]), I18n.format("werewolf.menu.leap.climb", new Object[0])};
            } else {
               if (this.active == 2) {
                  return new String[]{I18n.format("werewolf.menu.sneakJump", new Object[0]), I18n.format("werewolf.menu.on", new Object[0])};
               }

               return new String[]{I18n.format("werewolf.menu.sneakJump", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
            }
         case 1:
            if (this.active == 1) {
               return new String[]{I18n.format("werewolf.menu.sprintJump", new Object[0]), I18n.format("werewolf.menu.leap.climb", new Object[0])};
            } else if (this.active == 2) {
               return new String[]{I18n.format("werewolf.menu.sprintJump", new Object[0]), I18n.format("werewolf.menu.leap.leap", new Object[0])};
            } else {
               if (this.active == 3) {
                  return new String[]{I18n.format("werewolf.menu.sprintJump", new Object[0]), I18n.format("werewolf.menu.on", new Object[0])};
               }

               return new String[]{I18n.format("werewolf.menu.sprintJump", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
            }
         case 2:
            if (this.active == 1) {
               return new String[]{I18n.format("werewolf.menu.sprintClimb", new Object[0]), I18n.format("werewolf.menu.sprintClimb.climb", new Object[0])};
            } else if (this.active == 2) {
               return new String[]{I18n.format("werewolf.menu.sprintClimb", new Object[0]), I18n.format("werewolf.menu.sprintClimb.no", new Object[0])};
            } else if (this.active == 3) {
               return new String[]{I18n.format("werewolf.menu.sprintClimb", new Object[0]), I18n.format("werewolf.menu.sprintClimb.stop", new Object[0])};
            } else if (this.active == 4) {
               return new String[]{I18n.format("werewolf.menu.sprintClimb", new Object[0]), I18n.format("werewolf.menu.sprintClimb.clamp", new Object[0]), I18n.format("werewolf.menu.sprintClimb.clamp2", new Object[0])};
            } else {
               if (this.active == 5) {
                  return new String[]{I18n.format("werewolf.menu.sprintClimb", new Object[0]), I18n.format("werewolf.menu.sprintClimb.clampClimb", new Object[0]), I18n.format("werewolf.menu.sprintClimb.clamp2", new Object[0])};
               }

               return new String[]{I18n.format("werewolf.menu.sprintClimb", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
            }
         default:
            return new String[]{"", ""};
      }
   }
}
