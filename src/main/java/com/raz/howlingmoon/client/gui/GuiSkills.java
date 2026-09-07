package com.raz.howlingmoon.client.gui;

import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereAbility;
import com.raz.howlingmoon.WereAttribute;
import com.raz.howlingmoon.WereBasic;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.WereInclination;
import com.raz.howlingmoon.WereList;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncWereCapsMessage;
import com.raz.howlingmoon.packets.UpdateExpServer;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

public class GuiSkills extends GuiScreen {
   public static final ResourceLocation background = new ResourceLocation("howlingmoon:textures/gui/skilltree_background.png");
   public static final ResourceLocation backgroundBox = new ResourceLocation("howlingmoon:textures/gui/skill_box.png");
   public static final ResourceLocation BUTTON_TEXTURES = new ResourceLocation("howlingmoon:textures/gui/skills.png");
   private int currentPage;
   private GuiButtonSkillTab buttonGeneral;
   private GuiButtonSkillTab buttonAttribute;
   private GuiButtonSkillTab buttonAbility;
   private GuiButtonSkillTab buttonInclination;
   private GuiButton buttonAssign;
   private GuiButton buttonClose;
   private GuiButton buttonResetConfirm;
   private GuiButtonSpecial buttonReset;
   private WereBasic selectedBasic;
   private WereAbility selectedAbility;
   private WereAttribute selectedAttribute;
   private WereInclination selectedInclination;
   private boolean abilityPopup;
   private boolean resetActive;

   public void initGui() {
      int centerX = this.width / 2 - 14;
      int centerY = this.height / 2 - 14;
      int popX = (this.width - 176) / 2;
      int popY = (this.height - 126) / 2;
      int id = 4;
      this.resetActive = false;
      this.currentPage = 0;
      this.buttonList.clear();
      this.buttonGeneral = new GuiButtonSkillTab(0, 15, 16, 0);
      this.buttonList.add(this.buttonGeneral);
      this.buttonAttribute = new GuiButtonSkillTab(1, 15, 44, 1);
      this.buttonList.add(this.buttonAttribute);
      this.buttonAbility = new GuiButtonSkillTab(2, 15, 72, 2);
      this.buttonList.add(this.buttonAbility);
      this.buttonInclination = new GuiButtonSkillTab(3, 15, 100, 3);
      this.buttonList.add(this.buttonInclination);
      this.buttonAssign = new GuiButton(4, popX + 5, popY + 101, 70, 20, I18n.format("skills.assign", new Object[0]));
      this.buttonList.add(this.buttonAssign);
      this.buttonClose = new GuiButton(5, popX + 101, popY + 101, 70, 20, I18n.format("skills.close", new Object[0]));
      this.buttonList.add(this.buttonClose);
      this.buttonReset = new GuiButtonSpecial(6, this.width - 16, 3, 13, 13);
      this.buttonList.add(this.buttonReset);
      this.buttonResetConfirm = new GuiButton(7, popX + 5, popY + 101, 70, 20, I18n.format("skills.confirm", new Object[0]));
      this.buttonList.add(this.buttonResetConfirm);
      this.buttonGeneral.active = 1;
      this.buttonAssign.visible = false;
      this.buttonClose.visible = false;
      this.buttonReset.visible = false;
      this.buttonResetConfirm.visible = false;
   }

   protected void actionPerformed(GuiButton b) throws IOException {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      switch (b.id) {
         case 0:
            this.currentPage = 0;
            break;
         case 1:
            this.currentPage = 1;
            break;
         case 2:
            this.currentPage = 2;
            break;
         case 3:
            this.currentPage = 3;
            break;
         case 4:
            if (this.abilityPopup) {
               if (this.currentPage == 1 && this.selectedAttribute != null) {
                  if (this.selectedAttribute.havePointsFor(wolf)) {
                     wolf.addAttributeTreeAbility(this.selectedAttribute);
                     PacketDispatcher.sendToServer(new SyncWereCapsMessage(this.mc.player));
                  }
               } else if (this.currentPage == 2 && this.selectedAbility != null && this.selectedAbility.canUnlock(wolf) && this.selectedAbility.havePointsFor(wolf)) {
                  wolf.addAbilityTreeAbility(this.selectedAbility);
                  PacketDispatcher.sendToServer(new SyncWereCapsMessage(this.mc.player));
               }
            }
            break;
         case 5:
            this.selectedAbility = null;
            this.selectedAttribute = null;
            this.selectedBasic = null;
            this.selectedInclination = null;
            this.abilityPopup = false;
            this.resetActive = false;
            break;
         case 6:
            this.resetActive = true;
            break;
         case 7:
            if (this.mc.player.experienceLevel > 9 || this.mc.player.isCreative()) {
               if (!this.mc.player.isCreative()) {
                  this.mc.player.addExperienceLevel(-10);
               }

               PacketDispatcher.sendToServer(new UpdateExpServer(this.mc.player));
               if (this.currentPage == 1) {
                  wolf.resetAttributePoints();
               } else if (this.currentPage == 2) {
                  wolf.resetAbilityPoints();
               } else if (this.currentPage == 3) {
                  wolf.setInclinationType(0);
                  wolf.setQuestsDone(0);
               }

               this.resetActive = false;
               PacketDispatcher.sendToServer(new SyncWereCapsMessage(this.mc.player));
            }
      }

   }

   protected void keyTyped(char typedChar, int keyCode) throws IOException {
      if (this.mc.gameSettings.keyBindInventory.isActiveAndMatches(keyCode)) {
         this.mc.player.openGui(HowlingMoon.instance, 0, this.mc.player.world, 1, 0, 0);
      } else {
         super.keyTyped(typedChar, keyCode);
      }

   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.mc.getTextureManager().bindTexture(background);
      this.drawTexturedModalRect(0, 0, 0, 0, this.width, this.height);
      switch (this.currentPage) {
         case 0:
            this.drawBasicLayer(mouseX, mouseY, partialTicks);
            break;
         case 1:
            this.drawAttributeLayer(mouseX, mouseY, partialTicks);
            break;
         case 2:
            this.drawAbilityLayer(mouseX, mouseY, partialTicks);
            break;
         case 3:
            this.drawInclinationLayer(mouseX, mouseY, partialTicks);
      }

      this.drawGuiForgroundLayer();
      this.drawSkillPoints();
      if (this.abilityPopup || this.resetActive) {
         this.drawSkillBoxDesc();
      }

      for(int i = 0; i < 8; ++i) {
         ((GuiButton)this.buttonList.get(i)).drawButton(this.mc, mouseX, mouseY, partialTicks);
      }

   }

   private void drawBasicLayer(int mouseX, int mouseY, float partialTicks) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      GlStateManager.depthFunc(518);
      GlStateManager.pushMatrix();
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      List<WereBasic> basicList = WereList.BASIC;
      WereBasic achievement = null;
      float f3 = (float)mouseX;
      float f4 = (float)mouseY;
      RenderHelper.enableGUIStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();

      for(int i6 = 0; i6 < basicList.size(); ++i6) {
         WereBasic achievement2 = (WereBasic)basicList.get(i6);
         int x = this.width / 2 - 14;
         int y = 48;
         if (i6 == 1) {
            y = 96;
         } else if (i6 == 2) {
            if (wolf.getQuestsDone() < 1) {
               break;
            }

            x = this.width / 2 - 62;
            y = 144;
         } else if (i6 == 3) {
            if (wolf.getQuestsDone() < 5) {
               break;
            }

            x = this.width / 2 + 34;
            y = 144;
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
         GlStateManager.enableBlend();
         int xPosition = x - 2;
         int yPosition = y - 2;
         this.drawTexturedModalRect(xPosition, yPosition, 0, 0, 28, 28);
         this.mc.getTextureManager().bindTexture(achievement2.getTexture());
         drawModalRectWithCustomSizedTexture(xPosition + 4, yPosition + 4, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
         GlStateManager.disableBlend();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (f3 >= (float)x && f3 <= (float)(x + 22) && f4 >= (float)y && f4 <= (float)(y + 22)) {
            achievement = achievement2;
         }
      }

      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.depthFunc(515);
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      if (!this.abilityPopup && !this.resetActive) {
         this.selectedBasic = achievement;
         if (achievement != null) {
            String s = achievement.getName();
            List temp = Arrays.asList(s);
            this.drawHoveringText(temp, mouseX, mouseY, this.fontRenderer);
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
      RenderHelper.disableStandardItemLighting();
   }

   private void drawAttributeLayer(int mouseX, int mouseY, float partialTicks) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      GlStateManager.depthFunc(518);
      GlStateManager.pushMatrix();
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      List<WereAttribute> attList = WereList.ATTRIBUTES;
      WereAttribute achievement = null;
      float f3 = (float)mouseX;
      float f4 = (float)mouseY;
      RenderHelper.enableGUIStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();

      for(int i6 = 0; i6 < attList.size(); ++i6) {
         WereAttribute achievement2 = (WereAttribute)attList.get(i6);
         int x = this.width / 5;
         int y = 24 + i6 * 14;
         int x2 = this.width - x * 2;
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableBlend();
         this.fontRenderer.drawString(achievement2.getName(), x, y + 3, 0);
         this.mc.getTextureManager().bindTexture(backgroundBox);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(x2, y + 3, 160, 20, 3 * achievement2.getCap(), 7);
         this.drawTexturedModalRect(x2, y + 3, 160, 30, 3 * wolf.getAttributeTreeAbility(achievement2.getKey()), 7);
         GlStateManager.disableBlend();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (f3 >= (float)x && f3 <= (float)(x2 + 30) && f4 >= (float)y && f4 <= (float)(y + 12)) {
            achievement = achievement2;
            this.drawHorizontalLine(x - 3, x2 + 30, y, -256);
            this.drawHorizontalLine(x - 3, x2 + 30, y + 12, -256);
            this.drawVerticalLine(x - 3, y, y + 12, -256);
            this.drawVerticalLine(x2 + 30, y, y + 12, -256);
         }
      }

      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.depthFunc(515);
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      if (!this.abilityPopup && !this.resetActive) {
         this.selectedAttribute = achievement;
         if (achievement != null) {
            String s = achievement.getName();
            List temp = Arrays.asList(s);
            this.drawHoveringText(temp, mouseX, mouseY, this.fontRenderer);
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
      RenderHelper.disableStandardItemLighting();
   }

   private void drawAbilityLayer(int mouseX, int mouseY, float partialTicks) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      GlStateManager.depthFunc(518);
      GlStateManager.pushMatrix();
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      List<WereAbility> questList = WereList.QUESTABILITIES;
      List<WereAbility> unlockableList = WereList.UNLOCKABILITIES;
      WereAbility achievement = null;
      float f3 = (float)mouseX;
      float f4 = (float)mouseY;
      RenderHelper.enableGUIStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();

      for(int i6 = 0; i6 < questList.size(); ++i6) {
         WereAbility achievement2 = (WereAbility)questList.get(i6);
         if (i6 < wolf.getQuestsDone() / 2) {
            int x = this.width / 2 - 14 - questList.size() * 14 + i6 * 42;
            int y = 32;
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
            GlStateManager.enableBlend();
            int xPosition = x - 2;
            int yPosition = y - 2;
            this.drawTexturedModalRect(xPosition, yPosition, 0, 0, 28, 28);
            this.mc.getTextureManager().bindTexture(achievement2.getTexture());
            drawModalRectWithCustomSizedTexture(xPosition + 4, yPosition + 4, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (f3 >= (float)x && f3 <= (float)(x + 22) && f4 >= (float)y && f4 <= (float)(y + 22)) {
               achievement = achievement2;
            }
         }
      }

      for(int i6 = 0; i6 < unlockableList.size(); ++i6) {
         WereAbility achievement2 = (WereAbility)unlockableList.get(i6);
         int x = this.width / 2 - 98 + i6 % 5 * 42;
         int y = this.height / 2 - 28 + i6 / 5 * 42;
         if (wolf.getAbilityTreeAbility(achievement2.getKey())) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         } else if (achievement2.canUnlock(wolf)) {
            GlStateManager.color(0.5F, 0.5F, 0.5F, 1.0F);
         } else {
            GlStateManager.color(0.1F, 0.1F, 0.1F, 1.0F);
         }

         this.mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
         GlStateManager.enableBlend();
         int xPosition = x - 2;
         int yPosition = y - 2;
         this.drawTexturedModalRect(xPosition, yPosition, 0, 0, 28, 28);
         this.mc.getTextureManager().bindTexture(achievement2.getTexture());
         drawModalRectWithCustomSizedTexture(xPosition + 4, yPosition + 4, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
         GlStateManager.disableBlend();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (f3 >= (float)x && f3 <= (float)(x + 22) && f4 >= (float)y && f4 <= (float)(y + 22)) {
            achievement = achievement2;
         }
      }

      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.depthFunc(515);
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      if (!this.abilityPopup && !this.resetActive) {
         this.selectedAbility = achievement;
         if (achievement != null) {
            String s = achievement.getName();
            List temp = Arrays.asList(s);
            this.drawHoveringText(temp, mouseX, mouseY, this.fontRenderer);
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
      RenderHelper.disableStandardItemLighting();
   }

   private void drawInclinationLayer(int mouseX, int mouseY, float partialTicks) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      GlStateManager.depthFunc(518);
      GlStateManager.pushMatrix();
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      List<WereInclination> inclinationList = WereList.INCLINATION;
      WereInclination achievement = null;
      float f3 = (float)mouseX;
      float f4 = (float)mouseY;
      RenderHelper.enableGUIStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();

      for(int i6 = 0; i6 < inclinationList.size(); ++i6) {
         WereInclination achievement2 = (WereInclination)inclinationList.get(i6);
         if (wolf.getInclinationType() == 1 && achievement2.getInclinationType() == WereList.Inclination.CALM || wolf.getInclinationType() == 0 && achievement2.getInclinationType() == WereList.Inclination.NEUTRAL || wolf.getInclinationType() == -1 && achievement2.getInclinationType() == WereList.Inclination.SAVAGE) {
            int x = this.width / 2 - 14;
            int y = 48;
            if (achievement2.getNumber() == 1) {
               if (wolf.getQuestsDone() < 4) {
                  break;
               }

               y = 96;
            } else if (achievement2.getNumber() == 2) {
               if (wolf.getQuestsDone() < 6) {
                  break;
               }

               x = this.width / 2 - 62;
               y = 144;
            } else if (achievement2.getNumber() == 3) {
               if (wolf.getQuestsDone() < 8) {
                  break;
               }

               x = this.width / 2 + 34;
               y = 144;
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
            GlStateManager.enableBlend();
            int xPosition = x - 2;
            int yPosition = y - 2;
            this.drawTexturedModalRect(xPosition, yPosition, 0, 0, 28, 28);
            this.mc.getTextureManager().bindTexture(achievement2.getTexture());
            drawModalRectWithCustomSizedTexture(xPosition + 4, yPosition + 4, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (f3 >= (float)x && f3 <= (float)(x + 22) && f4 >= (float)y && f4 <= (float)(y + 22)) {
               achievement = achievement2;
            }
         }
      }

      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.depthFunc(515);
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      if (!this.abilityPopup && !this.resetActive) {
         this.selectedInclination = achievement;
         if (achievement != null) {
            String s = achievement.getName();
            List temp = Arrays.asList(s);
            this.drawHoveringText(temp, mouseX, mouseY, this.fontRenderer);
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
      RenderHelper.disableStandardItemLighting();
   }

   public void updateScreen() {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.buttonGeneral.active = this.currentPage == 0 ? 1 : 0;
      this.buttonAttribute.active = this.currentPage == 1 ? 1 : 0;
      this.buttonAbility.active = this.currentPage == 2 ? 1 : 0;
      this.buttonInclination.active = this.currentPage == 3 ? 1 : 0;
      this.buttonInclination.number = wolf.getInclinationType() == 0 ? 3 : (wolf.getInclinationType() == 1 ? 4 : 5);
      this.buttonGeneral.enabled = !this.resetActive && !this.abilityPopup;
      this.buttonAttribute.enabled = !this.resetActive && !this.abilityPopup;
      this.buttonAbility.enabled = !this.resetActive && !this.abilityPopup;
      this.buttonInclination.enabled = !this.resetActive && !this.abilityPopup;
      this.buttonAssign.visible = this.abilityPopup && (this.selectedAbility != null && this.selectedAbility.canUnlock(wolf) && this.selectedAbility.havePointsFor(wolf) || this.selectedAttribute != null && this.selectedAttribute.canUnlock(wolf));
      this.buttonClose.visible = this.resetActive || this.abilityPopup;
      this.buttonReset.visible = !this.resetActive && !this.abilityPopup && this.currentPage > 0 && (wolf.getQuestsDone() > 3 || this.currentPage != 3);
      this.buttonResetConfirm.visible = this.resetActive;
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (!this.abilityPopup && !this.resetActive && (this.selectedBasic != null || this.selectedAttribute != null || this.selectedAbility != null || this.selectedInclination != null)) {
         this.abilityPopup = true;
      }

   }

   protected void drawGuiForgroundLayer() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      int k = this.width;
      int l = this.height;
      int x = k - 32;
      int y = l - 49;
      this.mc.getTextureManager().bindTexture(backgroundBox);
      this.drawTexturedModalRect(0, 0, 0, 0, 16, 16);
      this.drawTexturedModalRect(k - 16, 0, 240, 0, 16, 16);
      this.drawTexturedModalRect(0, l - 16, 0, 240, 16, 16);
      this.drawTexturedModalRect(k - 16, l - 16, 240, 240, 16, 16);
      k -= 32;
      x = 16;

      while(k > 0) {
         if (k > 224) {
            this.drawTexturedModalRect(x, 0, 16, 0, 224, 16);
            this.drawTexturedModalRect(x, l - 16, 16, 240, 224, 16);
            x += 224;
            k -= 224;
         } else {
            this.drawTexturedModalRect(x, 0, 16, 0, k, 16);
            this.drawTexturedModalRect(x, l - 16, 16, 240, k, 16);
            k = 0;
         }
      }

      k = this.width;
      l -= 32;
      y = 16;

      while(l > 0) {
         if (l > 224) {
            this.drawTexturedModalRect(0, y, 0, 16, 16, 224);
            this.drawTexturedModalRect(k - 16, y, 240, 16, 16, 224);
            y += 224;
            l -= 224;
         } else {
            this.drawTexturedModalRect(0, y, 0, 16, 16, l);
            this.drawTexturedModalRect(k - 16, y, 240, 16, 16, l);
            l = 0;
         }
      }

   }

   protected void drawSkillPoints() {
      this.drawTexturedModalRect(this.width - 41, 16, 214, 17, 25, 37);
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      boolean unicode = this.fontRenderer.getUnicodeFlag();
      this.fontRenderer.setUnicodeFlag(true);
      if (this.currentPage == 0) {
         String temp = wolf.getUsedAttributePoints() + "/" + wolf.getAttributePoints();
         this.fontRenderer.drawString(temp, this.width - 28 - this.fontRenderer.getStringWidth(temp) / 2, 20, 16777215);
         temp = wolf.getUsedAbilityPoints() + "/" + wolf.getAbilityPoints();
         this.fontRenderer.drawString(temp, this.width - 28 - this.fontRenderer.getStringWidth(temp) / 2, 30, -16711936);
      } else if (this.currentPage == 1) {
         String temp = wolf.getUsedAttributePoints() + "/" + wolf.getAttributePoints();
         this.fontRenderer.drawString(temp, this.width - 28 - this.fontRenderer.getStringWidth(temp) / 2, 20, 16777215);
      } else if (this.currentPage == 2) {
         String temp = wolf.getUsedAbilityPoints() + "/" + wolf.getAbilityPoints();
         this.fontRenderer.drawString(temp, this.width - 28 - this.fontRenderer.getStringWidth(temp) / 2, 20, -16711936);
      }

      this.fontRenderer.setUnicodeFlag(unicode);
   }

   protected void drawSkillBoxDesc() {
      int centerX = (this.width - 176) / 2;
      int centerY = (this.height - 126) / 2;
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(backgroundBox);
      this.drawTexturedModalRect(centerX, centerY, 40, 110, 176, 126);
      if (this.currentPage == 0 && this.selectedBasic != null) {
         this.fontRenderer.drawString(this.selectedBasic.getName(), centerX + 5, centerY + 5, 0);
         this.fontRenderer.drawSplitString(this.selectedBasic.getDescription(), centerX + 5, centerY + 20, 166, 0);
      }

      if (this.currentPage == 1 && this.selectedAttribute != null) {
         this.fontRenderer.drawString(this.selectedAttribute.getName(), centerX + 5, centerY + 5, 0);
         this.fontRenderer.drawSplitString(this.selectedAttribute.getDescription(), centerX + 5, centerY + 20, 166, 0);
      }

      if (this.currentPage == 2 && this.selectedAbility != null) {
         this.fontRenderer.drawString(this.selectedAbility.getName(), centerX + 5, centerY + 5, 0);
         this.fontRenderer.drawSplitString(this.selectedAbility.getDescription(), centerX + 5, centerY + 20, 166, 0);
      }

      if (this.currentPage == 3 && this.selectedInclination != null) {
         this.fontRenderer.drawString(this.selectedInclination.getName(), centerX + 5, centerY + 5, 0);
         this.fontRenderer.drawSplitString(this.selectedInclination.getDescription(), centerX + 5, centerY + 20, 166, 0);
      } else if (this.resetActive) {
         if (this.currentPage == 1) {
            this.fontRenderer.drawString(I18n.format("skills.reset.attribute", new Object[0]), centerX + 5, centerY + 5, 0);
         } else if (this.currentPage == 2) {
            this.fontRenderer.drawString(I18n.format("skills.reset.ability", new Object[0]), centerX + 5, centerY + 5, 0);
         } else if (this.currentPage == 3) {
            this.fontRenderer.drawString(I18n.format("skills.reset.inclination", new Object[0]), centerX + 5, centerY + 5, 0);
            this.fontRenderer.drawSplitString(I18n.format("skills.reset.inclination2", new Object[0]), centerX + 5, centerY + 50, 166, 0);
         } else {
            this.fontRenderer.drawString(I18n.format("skills.broke", new Object[0]), centerX + 5, centerY + 5, 0);
         }

         this.fontRenderer.drawSplitString(I18n.format("skills.reset.desc", new Object[0]), centerX + 5, centerY + 20, 166, 0);
      }

   }
}
