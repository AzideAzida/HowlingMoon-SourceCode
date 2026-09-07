package com.raz.howlingmoon.client.gui;

import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.WereScent;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncWereCapsMessage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.config.GuiSlider;
import org.lwjgl.input.Mouse;

public class GuiScentColors extends GuiScreen {
   public static final ResourceLocation background = new ResourceLocation("howlingmoon:textures/particles/scent.png");
   private static final ResourceLocation CREATIVE_INVENTORY_TABS = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
   private int currentPage;
   private float currentScroll;
   private boolean isScrolling;
   private boolean wasClicking;
   protected int guiLeft;
   protected int guiRight;
   protected int guiTop;
   protected int guiBottom;
   private int listSize;
   private int currentIndex;
   private int newColor;
   private boolean scentPopup;
   private GuiButton buttonMobs;
   private GuiButton buttonAnimals;
   private GuiButton buttonCreatures;
   private GuiButton buttonOthers;
   private GuiButton buttonEdit;
   private GuiButton buttonClear;
   private GuiButton buttonIgnore;
   private GuiButton buttonCancel;
   private GuiSlider sliderRedColor;
   private GuiSlider sliderGreenColor;
   private GuiSlider sliderBlueColor;
   private WereScent selected;
   private ArrayList<WereScent> mobs = new ArrayList();
   private ArrayList<WereScent> animals = new ArrayList();
   private ArrayList<WereScent> creatures = new ArrayList();
   private ArrayList<WereScent> others = new ArrayList();

   public void initGui() {
      this.buttonList.clear();
      this.mobs.clear();
      this.animals.clear();
      this.creatures.clear();
      this.others.clear();
      this.currentPage = 0;
      this.currentIndex = 0;
      this.guiLeft = 20;
      this.guiRight = this.width - 20;
      this.guiTop = 40;
      this.guiBottom = this.height - 40;
      this.listSize = (this.height - 110) / 20;
      this.newColor = -16777216;
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);

      for(Map.Entry<Class<? extends Entity>, Integer> entry : wolf.getScentTree().entrySet()) {
         if (EntityMob.class.isAssignableFrom((Class)entry.getKey())) {
            if (((Class)entry.getKey()).equals(EntityMob.class)) {
               this.mobs.add(0, new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
            } else {
               this.mobs.add(new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
            }
         } else if (EntityAnimal.class.isAssignableFrom((Class)entry.getKey())) {
            if (((Class)entry.getKey()).equals(EntityAnimal.class)) {
               this.animals.add(0, new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
            } else {
               this.animals.add(new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
            }
         } else if (EntityCreature.class.isAssignableFrom((Class)entry.getKey())) {
            if (((Class)entry.getKey()).equals(EntityCreature.class)) {
               this.creatures.add(0, new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
            } else {
               this.creatures.add(new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
            }
         } else if (((Class)entry.getKey()).equals(EntityLiving.class)) {
            this.others.add(0, new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
         } else {
            this.others.add(new WereScent((Class)entry.getKey(), (Integer)entry.getValue()));
         }
      }

      this.buttonMobs = new GuiButton(0, this.width / 5 - 30, 15, 60, 20, I18n.format("werewolf.scent.mobs", new Object[0]));
      this.buttonList.add(this.buttonMobs);
      this.buttonAnimals = new GuiButton(1, 2 * (this.width / 5) - 30, 15, 60, 20, I18n.format("werewolf.scent.animals", new Object[0]));
      this.buttonList.add(this.buttonAnimals);
      this.buttonCreatures = new GuiButton(2, 3 * (this.width / 5) - 30, 15, 60, 20, I18n.format("werewolf.scent.creatures", new Object[0]));
      this.buttonList.add(this.buttonCreatures);
      this.buttonOthers = new GuiButton(3, this.width - this.width / 5 - 30, 15, 60, 20, I18n.format("werewolf.scent.others", new Object[0]));
      this.buttonList.add(this.buttonOthers);
      this.buttonEdit = new GuiButton(4, this.width / 4 - 25, 20, 50, 20, I18n.format("werewolf.scent.edit", new Object[0]));
      this.buttonList.add(this.buttonEdit);
      this.buttonClear = new GuiButton(5, this.width / 2 - 25, 20, 50, 20, I18n.format("werewolf.scent.clear", new Object[0]));
      this.buttonList.add(this.buttonClear);
      this.buttonIgnore = new GuiButton(6, this.width - this.width / 4 - 25, 20, 50, 20, I18n.format("werewolf.scent.ignore", new Object[0]));
      this.buttonList.add(this.buttonIgnore);
      this.buttonCancel = new GuiButton(7, this.width / 2 - 25, this.guiBottom, 50, 20, I18n.format("werewolf.scent.cancel", new Object[0]));
      this.buttonList.add(this.buttonCancel);
      this.sliderRedColor = new GuiSlider(8, this.width / 2 - 128, this.height / 2 - 30, 256, 20, "Red: ", "", (double)0.0F, (double)255.0F, (double)0.0F, false, true);
      this.buttonList.add(this.sliderRedColor);
      this.sliderGreenColor = new GuiSlider(9, this.width / 2 - 128, this.height / 2, 256, 20, "Green: ", "", (double)0.0F, (double)255.0F, (double)0.0F, false, true);
      this.buttonList.add(this.sliderGreenColor);
      this.sliderBlueColor = new GuiSlider(10, this.width / 2 - 128, this.height / 2 + 30, 256, 20, "Blue: ", "", (double)0.0F, (double)255.0F, (double)0.0F, false, true);
      this.buttonList.add(this.sliderBlueColor);
      this.buttonEdit.visible = false;
      this.buttonClear.visible = false;
      this.buttonIgnore.visible = false;
      this.buttonCancel.visible = false;
      this.sliderRedColor.visible = false;
      this.sliderGreenColor.visible = false;
      this.sliderBlueColor.visible = false;
   }

   public void updateScreen() {
      this.buttonMobs.visible = !this.scentPopup;
      this.buttonAnimals.visible = !this.scentPopup;
      this.buttonCreatures.visible = !this.scentPopup;
      this.buttonOthers.visible = !this.scentPopup;
      this.buttonEdit.visible = this.scentPopup;
      this.buttonClear.visible = this.scentPopup;
      this.buttonIgnore.visible = this.scentPopup;
      this.buttonCancel.visible = this.scentPopup;
      this.sliderRedColor.visible = this.scentPopup;
      this.sliderGreenColor.visible = this.scentPopup;
      this.sliderBlueColor.visible = this.scentPopup;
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
            wolf.setScentColor(this.selected.entity, this.newColor);
            PacketDispatcher.sendToServer(new SyncWereCapsMessage(this.mc.player));
            this.selected.color = this.newColor;
            if (this.currentPage == 0) {
               this.mobs.set(this.currentIndex, this.selected);
            } else if (this.currentPage == 1) {
               this.animals.set(this.currentIndex, this.selected);
            } else if (this.currentPage == 2) {
               this.creatures.set(this.currentIndex, this.selected);
            } else {
               this.others.set(this.currentIndex, this.selected);
            }

            this.selected = null;
            this.scentPopup = false;
            break;
         case 5:
            wolf.setScentColor(this.selected.entity, 0);
            PacketDispatcher.sendToServer(new SyncWereCapsMessage(this.mc.player));
            this.selected.color = 0;
            if (this.currentPage == 0) {
               this.mobs.set(this.currentIndex, this.selected);
            } else if (this.currentPage == 1) {
               this.animals.set(this.currentIndex, this.selected);
            } else if (this.currentPage == 2) {
               this.creatures.set(this.currentIndex, this.selected);
            } else {
               this.others.set(this.currentIndex, this.selected);
            }

            this.selected = null;
            this.scentPopup = false;
            break;
         case 6:
            wolf.setScentColor(this.selected.entity, 1);
            PacketDispatcher.sendToServer(new SyncWereCapsMessage(this.mc.player));
            this.selected.color = 1;
            if (this.currentPage == 0) {
               this.mobs.set(this.currentIndex, this.selected);
            } else if (this.currentPage == 1) {
               this.animals.set(this.currentIndex, this.selected);
            } else if (this.currentPage == 2) {
               this.creatures.set(this.currentIndex, this.selected);
            } else {
               this.others.set(this.currentIndex, this.selected);
            }

            this.selected = null;
            this.scentPopup = false;
            break;
         case 7:
            this.selected = null;
            this.scentPopup = false;
      }

   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int i = Mouse.getEventDWheel();
      if (i != 0 && this.needsScrollBars()) {
         int j = 5;
         if (i > 0) {
            i = 1;
         }

         if (i < 0) {
            i = -1;
         }

         this.currentScroll = (float)((double)this.currentScroll - (double)i / (double)j);
         this.currentScroll = MathHelper.clamp(this.currentScroll, 0.0F, 1.0F);
      }

   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      if (!this.scentPopup) {
         this.drawScrollBar(mouseX, mouseY, partialTicks);
         boolean flag = Mouse.isButtonDown(0);
         int i = this.guiRight;
         int j = this.guiTop;
         int l = j + 18;
         int i1 = i + 14;
         int j1 = this.guiBottom;
         if (!this.wasClicking && flag && mouseX >= i && mouseY >= l && mouseX < i1 && mouseY < j1) {
            this.isScrolling = this.needsScrollBars();
         }

         if (!flag) {
            this.isScrolling = false;
         }

         this.wasClicking = flag;
         if (this.isScrolling) {
            this.currentScroll = ((float)(mouseY - l) - 7.5F) / ((float)(j1 - l) - 15.0F);
            this.currentScroll = MathHelper.clamp(this.currentScroll, 0.0F, 1.0F);
         }

         switch (this.currentPage) {
            case 0:
               this.drawMobLayer(mouseX, mouseY, partialTicks);
               break;
            case 1:
               this.drawAnimalLayer(mouseX, mouseY, partialTicks);
               break;
            case 2:
               this.drawCreatureLayer(mouseX, mouseY, partialTicks);
               break;
            case 3:
               this.drawOtherLayer(mouseX, mouseY, partialTicks);
         }
      } else {
         drawRect(this.width / 2 - 10, this.guiTop + 10, this.width / 2 + 10, this.guiTop + 20, this.selected.color);
         this.newColor = 255;
         this.newColor = (this.newColor << 8) + this.sliderRedColor.getValueInt();
         this.newColor = (this.newColor << 8) + this.sliderGreenColor.getValueInt();
         this.newColor = (this.newColor << 8) + this.sliderBlueColor.getValueInt();
         drawRect(this.width / 2 - 10, this.guiTop + 30, this.width / 2 + 10, this.guiTop + 40, this.newColor);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   private void drawMobLayer(int mouseX, int mouseY, float partialTicks) {
      this.drawScrollList(mouseX, mouseY, partialTicks, this.mobs);
   }

   private void drawAnimalLayer(int mouseX, int mouseY, float partialTicks) {
      this.drawScrollList(mouseX, mouseY, partialTicks, this.animals);
   }

   private void drawCreatureLayer(int mouseX, int mouseY, float partialTicks) {
      this.drawScrollList(mouseX, mouseY, partialTicks, this.creatures);
   }

   private void drawOtherLayer(int mouseX, int mouseY, float partialTicks) {
      this.drawScrollList(mouseX, mouseY, partialTicks, this.others);
   }

   private void drawScrollList(int mouseX, int mouseY, float partialTicks, ArrayList<WereScent> list) {
      int y = this.guiTop + 30;
      int start = 1;
      int end = list.size();
      WereScent highlight = null;
      WereScent current = (WereScent)list.get(0);
      if (((WereScent)list.get(0)).color == 0) {
         this.fontRenderer.drawString(I18n.format("werewolf.scent.specific", new Object[0]), this.width / 2 - this.fontRenderer.getStringWidth(I18n.format("werewolf.scent.specific", new Object[0])) / 2, this.guiTop + 10, 16777215);
      } else if (((WereScent)list.get(0)).color == 1) {
         this.fontRenderer.drawString(I18n.format("werewolf.scent.disabled", new Object[0]), this.width / 2 - this.fontRenderer.getStringWidth(I18n.format("werewolf.scent.disabled", new Object[0])) / 2, this.guiTop + 10, 16777215);
      } else {
         drawRect(this.width / 2 - 10, this.guiTop + 10, this.width / 2 + 10, this.guiTop + 20, ((WereScent)list.get(0)).color);
      }

      if ((float)mouseX >= (float)this.width / 2.0F - 50.0F && (float)mouseX <= (float)(this.width / 2 + 50) && (float)mouseY >= (float)this.guiTop + 7.0F && (float)mouseY <= (float)(this.guiTop + 23)) {
         this.currentIndex = 0;
         highlight = current;
         this.drawHorizontalLine(this.width / 2 - 50, this.width / 2 + 50, this.guiTop + 7, -256);
         this.drawHorizontalLine(this.width / 2 - 50, this.width / 2 + 50, this.guiTop + 22, -256);
         this.drawVerticalLine(this.width / 2 - 50, this.guiTop + 7, this.guiTop + 22, -256);
         this.drawVerticalLine(this.width / 2 + 50, this.guiTop + 7, this.guiTop + 22, -256);
      }

      if (end > this.listSize) {
         start = (int)((float)(list.size() - 1 - this.listSize) * this.currentScroll) + 1;
         if (end - start > this.listSize) {
            end = Math.min(start + this.listSize, list.size());
         }
      }

      for(int i = start; i < end; ++i) {
         current = (WereScent)list.get(i);
         String temp = EntityList.getTranslationName(EntityList.getKey(((WereScent)list.get(i)).entity));
         this.fontRenderer.drawString(temp, this.width / 4, y, 16777215);
         if (((WereScent)list.get(i)).color != 1) {
            drawRect(this.width / 4 + this.fontRenderer.getStringWidth(temp) + 5, y, this.width / 4 + this.fontRenderer.getStringWidth(temp) + 25, y + 10, ((WereScent)list.get(i)).color);
         } else {
            this.fontRenderer.drawString(I18n.format("werewolf.scent.disabled", new Object[0]), this.width / 4 + this.fontRenderer.getStringWidth(temp) + 5, y, 16777215);
         }

         int x2 = this.width / 4;
         int y2 = y;
         y += 20;
         if ((float)mouseX >= (float)x2 && (float)mouseX <= (float)(x2 + 100) && (float)mouseY >= (float)y2 - 2.0F && (float)mouseY <= (float)(y2 + 12)) {
            this.currentIndex = i;
            highlight = current;
            this.drawHorizontalLine(x2 - 3, x2 + 202, y2 - 3, -256);
            this.drawHorizontalLine(x2 - 3, x2 + 202, y2 + 12, -256);
            this.drawVerticalLine(x2 - 3, y2 - 3, y2 + 12, -256);
            this.drawVerticalLine(x2 + 202, y2 - 3, y2 + 12, -256);
         }
      }

      if (!this.scentPopup) {
         this.selected = highlight;
      }

   }

   private void drawScrollBar(int mouseX, int mouseY, float partialTicks) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      int i = this.guiRight;
      int j = this.guiTop + 18;
      int k = this.guiBottom;
      this.mc.getTextureManager().bindTexture(CREATIVE_INVENTORY_TABS);
      this.drawTexturedModalRect(i, j + (int)((float)(k - j - 17) * this.currentScroll), 232 + (this.needsScrollBars() ? 0 : 12), 0, 12, 15);
   }

   protected void keyTyped(char typedChar, int keyCode) throws IOException {
      if (this.mc.gameSettings.keyBindInventory.isActiveAndMatches(keyCode)) {
         this.mc.player.openGui(HowlingMoon.instance, 0, this.mc.player.world, 1, 0, 0);
      } else {
         super.keyTyped(typedChar, keyCode);
      }

   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (!this.scentPopup && this.selected != null) {
         this.scentPopup = true;
      }

   }

   private boolean needsScrollBars() {
      return this.canScroll(this.mapFromPage());
   }

   public boolean canScroll(ArrayList map) {
      return map.size() - 1 > this.listSize;
   }

   private ArrayList mapFromPage() {
      switch (this.currentPage) {
         case 0:
            return this.mobs;
         case 1:
            return this.animals;
         case 2:
            return this.creatures;
         case 3:
            return this.others;
         default:
            return this.others;
      }
   }
}
