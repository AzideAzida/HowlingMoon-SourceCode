package com.raz.howlingmoon.client.gui;

import com.raz.howlingmoon.WereAbility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

public class GuiButtonSetAbilities extends GuiButton {
   public ResourceLocation buttonTexture;
   public ResourceLocation abilityTexture;
   public WereAbility ability;
   int slot;

   public GuiButtonSetAbilities(int id, int xPos, int yPos, WereAbility ability) {
      this(id, xPos, yPos, ability, 0);
   }

   public GuiButtonSetAbilities(int id, int xPos, int yPos, WereAbility ability, int slot) {
      super(id, xPos, yPos, 24, 24, "");
      this.buttonTexture = new ResourceLocation("howlingmoon:textures/gui/skills.png");
      this.ability = ability;
      if (ability != null) {
         this.abilityTexture = ability.getTexture();
      } else {
         this.abilityTexture = null;
      }

      this.slot = slot;
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         mc.getTextureManager().bindTexture(this.buttonTexture);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
         int active = this.getHoverState(this.hovered);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         if (active == 1) {
            this.drawTexturedModalRect(this.x, this.y, 30, 2, this.width, this.height);
         } else {
            this.drawTexturedModalRect(this.x, this.y, 114, 2, this.width, this.height);
         }

         if (this.ability != null && this.abilityTexture != this.ability.getTexture()) {
            this.abilityTexture = this.ability.getTexture();
         }

         if (this.abilityTexture != null && this.ability != null) {
            mc.getTextureManager().bindTexture(this.abilityTexture);
            drawModalRectWithCustomSizedTexture(this.x + 2, this.y + 2, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
         }

         this.mouseDragged(mc, mouseX, mouseY);
      } else if (this.hovered) {
         this.hovered = false;
      }

   }

   public String[] text() {
      if (this.ability != null) {
         return new String[]{I18n.format("werewolf.menu.ability", new Object[0]), this.ability.getName()};
      } else if (this.slot == 0) {
         return new String[]{I18n.format("werewolf.menu.toggle.none", new Object[0])};
      } else {
         return this.slot == 1 ? new String[]{I18n.format("keys.howlingmoon.ability1", new Object[0]), I18n.format("werewolf.menu.toggle.click", new Object[0])} : new String[]{I18n.format("keys.howlingmoon.ability2", new Object[0]), I18n.format("werewolf.menu.toggle.click", new Object[0])};
      }
   }
}
