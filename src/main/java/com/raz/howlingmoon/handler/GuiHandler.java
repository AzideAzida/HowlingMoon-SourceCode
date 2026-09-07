package com.raz.howlingmoon.handler;

import com.raz.howlingmoon.client.gui.GuiScentColors;
import com.raz.howlingmoon.client.gui.GuiSkills;
import com.raz.howlingmoon.client.gui.GuiWerewolfMenu;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
   public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
      switch (ID) {
         case 0:
            return new GuiWerewolfMenu(x);
         case 1:
            return new GuiSkills();
         case 2:
            return new GuiScentColors();
         default:
            return null;
      }
   }
}
