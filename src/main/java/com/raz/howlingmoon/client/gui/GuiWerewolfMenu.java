package com.raz.howlingmoon.client.gui;

import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereAbility;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.WereList;
import com.raz.howlingmoon.client.KeyBindings;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.PawSlot;
import com.raz.howlingmoon.packets.RestoreEyeHeight;
import com.raz.howlingmoon.packets.SetEquippedAbilities;
import com.raz.howlingmoon.packets.SneakJumpToggle;
import com.raz.howlingmoon.packets.SprintClimbToggle;
import com.raz.howlingmoon.packets.SprintJumpToggle;
import com.raz.howlingmoon.packets.SyncLeapMessage;
import com.raz.howlingmoon.packets.SyncNightVisionMessage;
import com.raz.howlingmoon.packets.SyncRamStateMessage;
import com.raz.howlingmoon.packets.SyncScentTrackingMessage;
import com.raz.howlingmoon.packets.SyncWerewolfModelMessage;
import com.raz.howlingmoon.packets.SyncWerewolfTextureMessage;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

public class GuiWerewolfMenu extends GuiScreen {
   public static final ResourceLocation background = new ResourceLocation("howlingmoon", "textures/gui/werewolf_menu.png");
   public static final ResourceLocation background2 = new ResourceLocation("howlingmoon", "textures/gui/werewolf_menu2.png");
   public static final ResourceLocation bars = new ResourceLocation("howlingmoon", "textures/gui/bars.png");
   private float oldMouseX;
   private float oldMouseY;
   protected int xSize = 176;
   protected int ySize = 166;
   private int guiLeft;
   private int guiTop;
   private GuiButton buttonTexture;
   private GuiButton buttonTexture2;
   private GuiButton buttonModel;
   private GuiButton buttonModelWolf;
   private GuiButton buttonModelBeast;
   private GuiButton buttonSkillTree;
   private GuiButton buttonPawConfirm;
   private GuiButton buttonPawCancel;
   private GuiTextField text;
   private GuiButtonAbility buttonPaw;
   private GuiButtonAbility buttonLeap;
   private GuiButtonAbility buttonNV;
   private GuiButtonAbility buttonST;
   private GuiButtonAbility buttonSTC;
   private GuiButtonAbility sprintRam;
   private GuiButtonTab buttonGeneral;
   private GuiButtonTab buttonTextureMenu;
   private GuiButtonTab buttonAbility;
   private GuiButtonSetAbilities buttonToggle;
   private GuiButtonSetAbilities buttonToggle2;
   private GuiButtonSetAbilities setHowl;
   private GuiButtonSetAbilities setLeap;
   private GuiButtonSetAbilities setNV;
   private GuiButtonSetAbilities setST;
   private GuiButtonSetAbilities setLT;
   private GuiButtonSetAbilities setBite;
   private GuiButtonSetAbilities setMaim;
   private GuiButtonSetAbilities clearAbility;
   private GuiButtonToggleKeys sneakLeap;
   private GuiButtonToggleKeys sprintLeap;
   private GuiButtonToggleKeys sprintClimb;
   private int state;
   private int abilityState;
   private int textState;

   public GuiWerewolfMenu(int screen) {
      if (screen == 1) {
         this.state = 1;
      } else {
         this.state = 0;
      }

   }

   public void initGui() {
      this.buttonList.clear();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.text = new GuiTextField(0, this.fontRenderer, this.guiLeft + 73, this.guiTop + 90, 30, 20);
      this.text.setMaxStringLength(2);
      this.text.setFocused(false);
      this.text.setVisible(false);
      this.textState = 0;
      this.buttonGeneral = new GuiButtonTab(0, this.guiLeft, this.guiTop - 28, 0);
      this.buttonList.add(this.buttonGeneral);
      this.buttonAbility = new GuiButtonTab(1, this.guiLeft + 28, this.guiTop - 28, 1);
      this.buttonList.add(this.buttonAbility);
      this.buttonTextureMenu = new GuiButtonTab(2, this.guiLeft + 56, this.guiTop - 28, 2);
      this.buttonList.add(this.buttonTextureMenu);
      this.buttonTexture = new GuiButton(5, this.guiLeft + 140, this.guiTop + 89, 20, 20, ">");
      this.buttonList.add(this.buttonTexture);
      this.buttonTexture2 = new GuiButton(6, this.guiLeft + 60, this.guiTop + 89, 20, 20, "<");
      this.buttonList.add(this.buttonTexture2);
      this.buttonModel = new GuiButton(7, this.guiLeft + 65, this.guiTop + 114, 50, 20, I18n.format("werewolf.menu.werewolf", new Object[0]));
      this.buttonList.add(this.buttonModel);
      this.buttonModelWolf = new GuiButton(8, this.guiLeft + 10, this.guiTop + 114, 50, 20, I18n.format("werewolf.menu.model.wolf", new Object[0]));
      this.buttonList.add(this.buttonModelWolf);
      this.buttonModelBeast = new GuiButton(9, this.guiLeft + 120, this.guiTop + 114, 50, 20, I18n.format("werewolf.menu.model.beast", new Object[0]));
      this.buttonList.add(this.buttonModelBeast);
      this.buttonSkillTree = new GuiButton(10, this.guiLeft + 48, this.guiTop + 20, 80, 20, I18n.format("werewolf.menu.skills", new Object[0]));
      this.buttonList.add(this.buttonSkillTree);
      this.buttonToggle = new GuiButtonSetAbilities(11, this.guiLeft + 32, this.guiTop + 122, (WereAbility)null, 1);
      this.buttonList.add(this.buttonToggle);
      this.buttonToggle2 = new GuiButtonSetAbilities(12, this.guiLeft + 118, this.guiTop + 122, (WereAbility)null, 2);
      this.buttonList.add(this.buttonToggle2);
      this.buttonPaw = new GuiButtonAbility(13, this.guiLeft + 53, this.guiTop + 50, 0, 0, true);
      this.buttonList.add(this.buttonPaw);
      this.buttonLeap = new GuiButtonAbility(14, this.guiLeft + 53, this.guiTop + 75, 2, 2, true);
      this.buttonList.add(this.buttonLeap);
      this.buttonNV = new GuiButtonAbility(15, this.guiLeft + 103, this.guiTop + 50, 4, 4, true);
      this.buttonList.add(this.buttonNV);
      this.buttonST = new GuiButtonAbility(16, this.guiLeft + 103, this.guiTop + 100, 5, 5, true);
      this.buttonList.add(this.buttonST);
      this.buttonSTC = new GuiButtonAbility(17, this.guiLeft + 133, this.guiTop + 100, 6, 5, true);
      this.buttonList.add(this.buttonSTC);
      this.sprintRam = new GuiButtonAbility(18, this.guiLeft + 53, this.guiTop + 100, 7, 6, true);
      this.buttonList.add(this.sprintRam);
      this.sneakLeap = new GuiButtonToggleKeys(19, this.guiLeft + 38, this.guiTop + 80, 0);
      this.buttonList.add(this.sneakLeap);
      this.sprintLeap = new GuiButtonToggleKeys(20, this.guiLeft + 23, this.guiTop + 80, 1);
      this.buttonList.add(this.sprintLeap);
      this.sprintClimb = new GuiButtonToggleKeys(21, this.guiLeft + 133, this.guiTop + 80, 2);
      this.buttonList.add(this.sprintClimb);
      this.clearAbility = new GuiButtonSetAbilities(22, this.guiLeft + 76, this.guiTop + 131, (WereAbility)null, 0);
      this.buttonList.add(this.clearAbility);
      this.setHowl = new GuiButtonSetAbilities(23, this.guiLeft + 31, this.guiTop + 11, WereList.HOWL);
      this.buttonList.add(this.setHowl);
      this.setLeap = new GuiButtonSetAbilities(24, this.guiLeft + 61, this.guiTop + 11, WereList.LEAP);
      this.buttonList.add(this.setLeap);
      this.setNV = new GuiButtonSetAbilities(25, this.guiLeft + 91, this.guiTop + 11, WereList.NIGHTVISION);
      this.buttonList.add(this.setNV);
      this.setST = new GuiButtonSetAbilities(26, this.guiLeft + 121, this.guiTop + 11, WereList.SCENTRACKING);
      this.buttonList.add(this.setST);
      this.setLT = new GuiButtonSetAbilities(27, this.guiLeft + 31, this.guiTop + 41, WereList.LIFT);
      this.buttonList.add(this.setLT);
      this.setBite = new GuiButtonSetAbilities(28, this.guiLeft + 61, this.guiTop + 41, WereList.BITE);
      this.buttonList.add(this.setBite);
      this.setMaim = new GuiButtonSetAbilities(29, this.guiLeft + 91, this.guiTop + 41, WereList.MAIM);
      this.buttonList.add(this.setMaim);
      this.buttonPawConfirm = new GuiButton(30, this.guiLeft + 20, this.guiTop + 126, 50, 20, I18n.format("skills.confirm", new Object[0]));
      this.buttonList.add(this.buttonPawConfirm);
      this.buttonPawCancel = new GuiButton(31, this.guiLeft + 106, this.guiTop + 126, 50, 20, I18n.format("skills.close", new Object[0]));
      this.buttonList.add(this.buttonPawCancel);
      if (this.state == 1) {
         this.buttonAbility.active = 1;
      } else {
         this.buttonGeneral.active = 1;
      }

      this.buttonSkillTree.visible = false;
      this.buttonToggle.visible = false;
      this.buttonToggle2.visible = false;
      this.buttonPaw.visible = false;
      this.buttonLeap.visible = false;
      this.buttonNV.visible = false;
      this.buttonST.visible = false;
      this.buttonSTC.visible = false;
      this.buttonSTC.active = 2;
      this.sprintRam.visible = false;
      this.buttonPawConfirm.visible = false;
      this.buttonPawCancel.visible = false;
      this.sneakLeap.visible = false;
      this.sprintLeap.visible = false;
      this.sprintClimb.visible = false;
      this.clearAbility.visible = false;
      this.setHowl.visible = false;
      this.setLeap.visible = false;
      this.setNV.visible = false;
      this.setST.visible = false;
      this.setLT.visible = false;
      this.setBite.visible = false;
      this.setMaim.visible = false;
      this.abilityState = 0;
      this.buttonTexture.visible = false;
      this.buttonTexture2.visible = false;
      this.buttonModel.visible = false;
      this.buttonModelWolf.visible = false;
      this.buttonModelBeast.visible = false;
      if (!wolf.isWerewolf()) {
         this.buttonAbility.visible = false;
         this.buttonTextureMenu.visible = false;
      }

      this.checkAbilitySlots(wolf);
   }

   public void updateScreen() {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.buttonGeneral.active = this.state == 0 ? 1 : 0;
      this.buttonAbility.active = this.state == 1 ? 1 : 0;
      this.buttonTextureMenu.active = this.state == 2 ? 1 : 0;
      this.buttonSkillTree.visible = this.state == 1 && this.abilityState == 0 && this.textState == 0;
      if (wolf.getAbilitySlot1() != null) {
         this.buttonToggle.ability = wolf.getAbilitySlot1();
      }

      this.buttonToggle.visible = this.state == 1 && this.abilityState == 0 && this.textState == 0;
      if (wolf.getAbilitySlot2() != null) {
         this.buttonToggle2.ability = wolf.getAbilitySlot2();
      }

      this.buttonToggle2.visible = this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.sneakLeap.visible = wolf.getAbilityTreeAbility(WereList.LEAP.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.sneakLeap.active = wolf.getSneakJump();
      this.sprintLeap.visible = wolf.getAbilityTreeAbility(WereList.LEAP.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.sprintLeap.active = wolf.getSprintJump();
      this.sprintClimb.visible = wolf.getAbilityTreeAbility(WereList.CLIMB.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.sprintClimb.active = wolf.getSprintClimb();
      this.buttonPaw.active = wolf.getPawSlot() != -1 ? 1 : 0;
      this.buttonPaw.visible = this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.buttonLeap.active = wolf.getLeapState();
      this.buttonLeap.visible = wolf.getAbilityTreeAbility(WereList.LEAP.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.buttonNV.active = wolf.getNightVision() ? 1 : 0;
      this.buttonNV.visible = wolf.getQuestsDone() > 2 && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.buttonST.active = wolf.getScentTracking() ? 1 : 0;
      this.buttonST.visible = wolf.getAbilityTreeAbility(WereList.SCENTRACKING.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.buttonSTC.visible = wolf.getAbilityTreeAbility(WereList.SCENTRACKING.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.sprintRam.active = wolf.getSprintRam();
      this.sprintRam.visible = wolf.getAbilityTreeAbility(WereList.RAM.getKey()) && this.state == 1 && this.abilityState == 0 && this.textState == 0;
      this.clearAbility.visible = this.state == 1 && this.abilityState != 0;
      this.setHowl.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.HOWL.getKey());
      this.setLeap.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.LEAP.getKey());
      this.setNV.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.NIGHTVISION.getKey());
      this.setST.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.SCENTRACKING.getKey());
      this.setLT.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.LIFT.getKey());
      this.setBite.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.BITE.getKey());
      this.setMaim.visible = this.state == 1 && this.abilityState != 0 && wolf.getAbilityTreeAbility(WereList.MAIM.getKey());
      this.buttonPawConfirm.visible = this.state == 1 && this.abilityState == 0 && this.textState == 1;
      this.buttonPawCancel.visible = this.state == 1 && this.abilityState == 0 && this.textState == 1;
      this.text.setVisible(this.state == 1 && this.textState > 0);
      this.text.updateCursorCounter();
      this.buttonTexture.visible = this.state == 2;
      this.buttonTexture2.visible = this.state == 2;
      this.buttonModel.visible = this.state == 2;
      this.buttonModelBeast.visible = this.state == 2 && wolf.getQuestsDone() > 4;
      this.buttonModelWolf.visible = this.state == 2 && wolf.getQuestsDone() > 0;
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   protected void keyTyped(char c, int keyCode) throws IOException {
      super.keyTyped(c, keyCode);
      if (!this.text.isFocused()) {
         if (keyCode == KeyBindings.menu.getKeyCode()) {
            this.mc.displayGuiScreen((GuiScreen)null);
         }
      } else {
         this.text.textboxKeyTyped(c, keyCode);
      }

   }

   protected void actionPerformed(GuiButton b) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      switch (b.id) {
         case 0:
            this.state = 0;
            this.textState = 0;
            this.abilityState = 0;
            break;
         case 1:
            this.state = 1;
            this.textState = 0;
            this.abilityState = 0;
            break;
         case 2:
            this.state = 2;
            this.textState = 0;
            this.abilityState = 0;
            break;
         case 3:
            this.state = 3;
            this.textState = 0;
            this.abilityState = 0;
            break;
         case 4:
            this.state = 4;
            break;
         case 5:
            int textureTemp = wolf.getTexture();
            if (textureTemp > 2) {
               wolf.setTexture(0);
            } else {
               wolf.setTexture(textureTemp + 1);
            }

            PacketDispatcher.sendToServer(new SyncWerewolfTextureMessage(this.mc.player));
            break;
         case 6:
            int textureTemp2 = wolf.getTexture();
            if (textureTemp2 < 1) {
               wolf.setTexture(3);
            } else {
               wolf.setTexture(textureTemp2 - 1);
            }

            PacketDispatcher.sendToServer(new SyncWerewolfTextureMessage(this.mc.player));
            break;
         case 7:
            if (wolf.getModel() != 0) {
               wolf.setModel(0);
               if (wolf.isTransformed()) {
                  PacketDispatcher.sendToServer(new RestoreEyeHeight(this.mc.player));
               }

               PacketDispatcher.sendToServer(new SyncWerewolfModelMessage(this.mc.player));
            }
            break;
         case 8:
            if (wolf.getModel() != 1 && wolf.getQuestsDone() > 0) {
               wolf.setModel(1);
               PacketDispatcher.sendToServer(new SyncWerewolfModelMessage(this.mc.player));
            }
            break;
         case 9:
            if (wolf.getModel() != 2 && wolf.getQuestsDone() > 4) {
               wolf.setModel(2);
               PacketDispatcher.sendToServer(new SyncWerewolfModelMessage(this.mc.player));
            }
            break;
         case 10:
            this.mc.player.openGui(HowlingMoon.instance, 1, this.mc.player.world, (int)this.mc.player.posX, (int)this.mc.player.posY, (int)this.mc.player.posZ);
            break;
         case 11:
            this.abilityState = 1;
            break;
         case 12:
            this.abilityState = 2;
            break;
         case 13:
            this.textState = 1;
            this.text.setText("");
            break;
         case 14:
            if (wolf.getLeapState() == 0) {
               wolf.setLeapState(1);
            } else {
               wolf.setLeapState(0);
            }

            PacketDispatcher.sendToServer(new SyncLeapMessage(this.mc.player));
            break;
         case 15:
            wolf.setNightVision(!wolf.getNightVision());
            PacketDispatcher.sendToServer(new SyncNightVisionMessage(this.mc.player));
            break;
         case 16:
            wolf.setScentTracking(!wolf.getScentTracking());
            PacketDispatcher.sendToServer(new SyncScentTrackingMessage(this.mc.player));
            break;
         case 17:
            this.mc.player.openGui(HowlingMoon.instance, 2, this.mc.player.world, (int)this.mc.player.posX, (int)this.mc.player.posY, (int)this.mc.player.posZ);
            break;
         case 18:
            if (wolf.getSprintRam() == 0) {
               wolf.setSprintRam(1);
            } else if (wolf.getSprintRam() == 1) {
               wolf.setSprintRam(2);
            } else {
               wolf.setSprintRam(0);
            }

            PacketDispatcher.sendToServer(new SyncRamStateMessage(this.mc.player));
            break;
         case 19:
            if (wolf.getSneakJump() == 0) {
               wolf.setSneakJump(1);
            } else if (wolf.getSneakJump() == 1) {
               wolf.setSneakJump(2);
            } else {
               wolf.setSneakJump(0);
            }

            PacketDispatcher.sendToServer(new SneakJumpToggle(this.mc.player));
            break;
         case 20:
            if (wolf.getSprintJump() == 0) {
               wolf.setSprintJump(1);
            } else if (wolf.getSprintJump() == 1) {
               wolf.setSprintJump(2);
            } else if (wolf.getSprintJump() == 2) {
               wolf.setSprintJump(3);
            } else {
               wolf.setSprintJump(0);
            }

            PacketDispatcher.sendToServer(new SprintJumpToggle(this.mc.player));
            break;
         case 21:
            if (wolf.getSprintClimb() == 0) {
               wolf.setSprintClimb(1);
            } else if (wolf.getSprintClimb() == 1) {
               wolf.setSprintClimb(2);
            } else if (wolf.getSprintClimb() == 2) {
               wolf.setSprintClimb(3);
            } else if (wolf.getSprintClimb() == 3) {
               wolf.setSprintClimb(4);
            } else if (wolf.getSprintClimb() == 4) {
               wolf.setSprintClimb(5);
            } else {
               wolf.setSprintClimb(0);
            }

            PacketDispatcher.sendToServer(new SprintClimbToggle(this.mc.player));
            break;
         case 22:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1((WereAbility)null);
               this.buttonToggle.ability = null;
               this.buttonToggle.slot = 1;
            } else {
               wolf.setAbilitySlot2((WereAbility)null);
               this.buttonToggle2.ability = null;
               this.buttonToggle2.slot = 2;
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 23:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.HOWL);
            } else {
               wolf.setAbilitySlot2(WereList.HOWL);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 24:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.LEAP);
            } else {
               wolf.setAbilitySlot2(WereList.LEAP);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 25:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.NIGHTVISION);
            } else {
               wolf.setAbilitySlot2(WereList.NIGHTVISION);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 26:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.SCENTRACKING);
            } else {
               wolf.setAbilitySlot2(WereList.SCENTRACKING);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 27:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.LIFT);
            } else {
               wolf.setAbilitySlot2(WereList.LIFT);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 28:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.BITE);
            } else {
               wolf.setAbilitySlot2(WereList.BITE);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 29:
            if (this.abilityState == 1) {
               wolf.setAbilitySlot1(WereList.MAIM);
            } else {
               wolf.setAbilitySlot2(WereList.MAIM);
            }

            PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
            this.abilityState = 0;
            break;
         case 30:
            int slot;
            try {
               slot = Integer.parseInt(this.text.getText());
            } catch (NumberFormatException var7) {
               slot = -1;
            }

            if (slot < 0 || slot > 8) {
               slot = -1;
            }

            wolf.setPawSlot(slot);
            PacketDispatcher.sendToServer(new PawSlot(this.mc.player));
            this.textState = 0;
            break;
         case 31:
            this.textState = 0;
      }

   }

   protected void mouseClicked(int x, int y, int btn) throws IOException {
      super.mouseClicked(x, y, btn);
      this.text.mouseClicked(x, y, btn);
   }

   public void drawScreen(int par1, int par2, float par3) {
      this.oldMouseX = (float)par1;
      this.oldMouseY = (float)par2;
      if (this.state == 0) {
         this.drawGuiContainerBackgroundLayer();
      } else if (this.state == 1) {
         this.drawGuiAbilityLayer();
      } else if (this.state == 2) {
         this.drawGuiModelTextureLayer();
      }

      super.drawScreen(par1, par2, par3);
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);

      for(int i = 0; i < this.buttonList.size(); ++i) {
         if (this.buttonList.get(i) instanceof GuiButtonAbility) {
            GuiButtonAbility btn = (GuiButtonAbility)this.buttonList.get(i);
            if (btn.isMouseOver()) {
               List temp = Arrays.asList(btn.text(wolf));
               this.drawHoveringText(temp, par1, par2, this.fontRenderer);
            }
         } else if (this.buttonList.get(i) instanceof GuiButtonSetAbilities) {
            GuiButtonSetAbilities btn = (GuiButtonSetAbilities)this.buttonList.get(i);
            if (btn.isMouseOver()) {
               List temp = Arrays.asList(btn.text());
               this.drawHoveringText(temp, par1, par2, this.fontRenderer);
            }
         } else if (this.buttonList.get(i) instanceof GuiButtonToggleKeys) {
            GuiButtonToggleKeys btn = (GuiButtonToggleKeys)this.buttonList.get(i);
            if (btn.isMouseOver()) {
               List temp = Arrays.asList(btn.text());
               this.drawHoveringText(temp, par1, par2, this.fontRenderer);
            }
         }
      }

   }

   protected void drawGuiContainerBackgroundLayer() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(background);
      int k = this.guiLeft;
      int l = this.guiTop;
      this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      int scale = wolf.isTransformed() && wolf.getModel() == 2 ? 20 : 30;
      drawEntityOnScreen(k + 51, l + 72, scale, (float)(k + 51) - this.oldMouseX, (float)(l + 75 - 50) - this.oldMouseY, this.mc.player);
      this.drawWerewolfInfo(k, l, this.mc.player);
   }

   protected void drawGuiAbilityLayer() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(background2);
      int k = this.guiLeft;
      int l = this.guiTop;
      this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
      this.drawAbilityInfo(k, l, this.mc.player);
   }

   protected void drawGuiModelTextureLayer() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(background);
      int k = this.guiLeft;
      int l = this.guiTop;
      this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      int scale = wolf.isTransformed() && wolf.getModel() == 2 ? 20 : 30;
      drawEntityOnScreen(k + 51, l + 72, scale, (float)(k + 51) - this.oldMouseX, (float)(l + 75 - 50) - this.oldMouseY, this.mc.player);
      this.drawTextureInfo(k, l, this.mc.player);
   }

   protected void drawGuiPackLayer() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(background2);
      int k = this.guiLeft;
      int l = this.guiTop;
      this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
   }

   protected void drawGuiPackAddLayer() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(background2);
      int k = this.guiLeft;
      int l = this.guiTop;
      this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
   }

   public void drawWerewolfInfo(int x, int y, EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (wolf.isWerewolf()) {
         if (wolf.getLevel() != 0) {
            float percent = (float)wolf.getExp() / (float)(wolf.getLevel() * 25);
            percent *= 79.0F;
            int widthP = (int)percent;
            this.mc.getTextureManager().bindTexture(bars);
            this.drawTexturedModalRect(x + 86, y + 60, 0, 42, 81, 9);
            this.drawTexturedModalRect(x + 87, y + 61, 1, 53, widthP, 7);
            String exp = wolf.getExp() + "/" + wolf.expNeededLevel();
            this.fontRenderer.drawString(exp, x + 126 - this.fontRenderer.getStringWidth(exp) / 2, y + 71, 0);
            this.fontRenderer.drawString("" + wolf.getLevel(), x + 126 - this.fontRenderer.getStringWidth("" + wolf.getLevel()) / 2, y + 40, 0);
         }

         this.fontRenderer.drawString(I18n.format("werewolf.menu.werewolf", new Object[0]), x + 126 - this.fontRenderer.getStringWidth(I18n.format("werewolf.menu.werewolf", new Object[0])) / 2, y + 10, 0);
         this.fontRenderer.drawString(I18n.format("werewolf.menu.title", new Object[0]) + ": " + wolf.getInclinationTitle(), x + 80 - this.fontRenderer.getStringWidth(I18n.format("werewolf.menu.title", new Object[0]) + ": " + wolf.getInclinationTitle()) / 2, y + 100, 0);
      } else {
         this.fontRenderer.drawString(I18n.format("werewolf.menu.status", new Object[0]) + ": " + this.getInfectionName(wolf), x + 10, y + 90, 0);
      }

   }

   public void drawAbilityInfo(int x, int y, EntityPlayer player) {
      if (this.abilityState == 0) {
         this.fontRenderer.drawString(I18n.format("werewolf.menu.abilities", new Object[0]), x + (this.xSize - this.fontRenderer.getStringWidth(I18n.format("werewolf.menu.abilities", new Object[0]))) / 2, y + 10, 0);
      }

      if (this.textState > 0) {
         this.text.drawTextBox();
         this.fontRenderer.drawSplitString(I18n.format("werewolf.menu.pawSlot", new Object[0]), x + 13, y + 30, 150, 0);
      }

   }

   public void drawTextureInfo(int x, int y, EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.fontRenderer.drawString(I18n.format("werewolf.menu.texture", new Object[0]), x + 10, y + 95, 0);
      this.fontRenderer.drawString(wolf.getTextureName(), x + 110 - this.fontRenderer.getStringWidth(I18n.format(wolf.getTextureName(), new Object[0])) / 2, y + 95, 0);
   }

   public static void drawEntityOnScreen(int posX, int posY, int scale, float mouseX, float mouseY, EntityLivingBase ent) {
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)posX, (float)posY, 50.0F);
      GlStateManager.scale((float)(-scale), (float)scale, (float)scale);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      float f = ent.renderYawOffset;
      float f1 = ent.rotationYaw;
      float f2 = ent.rotationPitch;
      float f3 = ent.prevRotationYawHead;
      float f4 = ent.rotationYawHead;
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-((float)Math.atan((double)(mouseY / 40.0F))) * 20.0F, 1.0F, 0.0F, 0.0F);
      ent.renderYawOffset = (float)Math.atan((double)(mouseX / 40.0F)) * 20.0F;
      ent.rotationYaw = (float)Math.atan((double)(mouseX / 40.0F)) * 40.0F;
      ent.rotationPitch = -((float)Math.atan((double)(mouseY / 40.0F))) * 20.0F;
      ent.rotationYawHead = ent.rotationYaw;
      ent.prevRotationYawHead = ent.rotationYaw;
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager rendermanager = Minecraft.getMinecraft().getRenderManager();
      rendermanager.setPlayerViewY(180.0F);
      rendermanager.setRenderShadow(false);
      rendermanager.renderEntity(ent, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, 1.0F, false);
      rendermanager.setRenderShadow(true);
      ent.renderYawOffset = f;
      ent.rotationYaw = f1;
      ent.rotationPitch = f2;
      ent.prevRotationYawHead = f3;
      ent.rotationYawHead = f4;
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   private String getInfectionName(IWerewolfCapability wolf) {
      if (wolf.getInfected() == 0) {
         return I18n.format("werewolf.menu.infection0", new Object[0]);
      } else if (!wolf.isWerewolf() && wolf.getInfected() > 0) {
         return I18n.format("werewolf.menu.infection1", new Object[0]);
      } else {
         return wolf.getInfected() == -1 ? I18n.format("werewolf.menu.infectionN", new Object[0]) : I18n.format("werewolf.menu.werewolf", new Object[0]);
      }
   }

   private void checkAbilitySlots(IWerewolfCapability wolf) {
      if (wolf.getAbilitySlot1() != null && !wolf.getAbilityTreeAbility(wolf.getAbilitySlot1().getKey())) {
         wolf.setAbilitySlot1((WereAbility)null);
         this.buttonToggle.ability = null;
         this.buttonToggle.slot = 1;
      }

      if (wolf.getAbilitySlot2() != null && !wolf.getAbilityTreeAbility(wolf.getAbilitySlot2().getKey())) {
         wolf.setAbilitySlot2((WereAbility)null);
         this.buttonToggle2.ability = null;
         this.buttonToggle2.slot = 2;
      }

      PacketDispatcher.sendToServer(new SetEquippedAbilities(this.mc.player));
   }
}
