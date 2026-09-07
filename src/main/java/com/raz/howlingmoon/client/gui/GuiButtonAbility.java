package com.raz.howlingmoon.client.gui;

import com.raz.howlingmoon.IWerewolfCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

public class GuiButtonAbility extends GuiButton {
   public ResourceLocation buttonTexture = new ResourceLocation("howlingmoon:textures/gui/werewolf_menu2.png");
   public int number;
   public int active;
   public int row;
   public boolean ability;

   public GuiButtonAbility(int id, int xPos, int yPos, int number, int row, boolean ability) {
      super(id, xPos, yPos, 20, 20, "");
      this.number = number;
      this.row = row;
      this.ability = ability;
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         mc.getTextureManager().bindTexture(this.buttonTexture);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         if (this.ability) {
            this.drawTexturedModalRect(this.x, this.y, 176 + this.active * 20, this.row * 20, this.width, this.height);
         } else {
            this.drawTexturedModalRect(this.x, this.y, this.active * 20, 176 + this.row * 20, this.width, this.height);
         }

         this.mouseDragged(mc, mouseX, mouseY);
      } else if (this.hovered) {
         this.hovered = false;
      }

   }

   public String[] text(IWerewolfCapability wolf) {
      switch (this.number) {
         case 0:
            if (this.active == 0) {
               return new String[]{I18n.format("ability.Paw", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
            }

            return new String[]{I18n.format("ability.Paw", new Object[0]), I18n.format("werewolf.menu.slot", new Object[0]) + ": " + wolf.getPawSlot()};
         case 1:
         case 3:
         default:
            return new String[]{"", ""};
         case 2:
            if (this.active == 0) {
               return new String[]{I18n.format("ability.Leap", new Object[0]), I18n.format("werewolf.menu.leap.forward", new Object[0])};
            } else {
               if (this.active == 1) {
                  return new String[]{I18n.format("ability.Leap", new Object[0]), I18n.format("werewolf.menu.leap.aim", new Object[0])};
               }

               return new String[]{I18n.format("ability.Leap", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
            }
         case 4:
            if (this.active == 1) {
               return new String[]{I18n.format("ability.NightVision", new Object[0]), I18n.format("werewolf.menu.on", new Object[0])};
            }

            return new String[]{I18n.format("ability.NightVision", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
         case 5:
            if (this.active == 1) {
               return new String[]{I18n.format("ability.ScentTracking", new Object[0]), I18n.format("werewolf.menu.on", new Object[0])};
            }

            return new String[]{I18n.format("ability.ScentTracking", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
         case 6:
            return new String[]{I18n.format("werewolf.scent.Color", new Object[0]), I18n.format("werewolf.scent.settings", new Object[0])};
         case 7:
            if (this.active == 0) {
               return new String[]{I18n.format("ability.Ram", new Object[0]), I18n.format("werewolf.menu.off", new Object[0])};
            } else {
               return this.active == 1 ? new String[]{I18n.format("ability.Ram", new Object[0]), I18n.format("werewolf.menu.ram.key", new Object[0])} : new String[]{I18n.format("ability.Ram", new Object[0]), I18n.format("werewolf.menu.on", new Object[0])};
            }
      }
   }
}
