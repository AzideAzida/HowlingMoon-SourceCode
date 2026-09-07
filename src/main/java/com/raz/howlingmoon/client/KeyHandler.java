package com.raz.howlingmoon.client;

import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereAbility;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.WereList;
import com.raz.howlingmoon.packets.BiteEntity;
import com.raz.howlingmoon.packets.DismountEntity;
import com.raz.howlingmoon.packets.LaunchEntity;
import com.raz.howlingmoon.packets.LiftEntity;
import com.raz.howlingmoon.packets.MaimEntity;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.PlaySoundPacket;
import com.raz.howlingmoon.packets.SummonWolves;
import com.raz.howlingmoon.packets.SyncNightVisionMessage;
import com.raz.howlingmoon.packets.SyncScentTrackingMessage;
import com.raz.howlingmoon.packets.TryTransformServerMessage;
import com.raz.howlingmoon.reference.Key;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;

public class KeyHandler {
   private final Minecraft mc = Minecraft.getMinecraft();

   private static Key getPressedKeybinding() {
      if (KeyBindings.menu.isPressed()) {
         return Key.MENU;
      } else if (KeyBindings.transform.isPressed()) {
         return Key.TRANSFORM;
      } else if (KeyBindings.ability1.isPressed()) {
         return Key.ABILITY1;
      } else {
         return KeyBindings.ability2.isPressed() ? Key.ABILITY2 : Key.UNKNOWN;
      }
   }

   @SubscribeEvent
   public void handleKeyInputEvent(InputEvent.KeyInputEvent event) {
      if (this.mc.inGameHasFocus) {
         EntityPlayer player = this.mc.player;
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         Key temp = getPressedKeybinding();
         if (temp == Key.MENU) {
            player.openGui(HowlingMoon.instance, 0, player.world, 0, (int)player.posY, (int)player.posZ);
         }

         if (wolf.isWerewolf()) {
            if (temp == Key.TRANSFORM) {
               PacketDispatcher.sendToServer(new TryTransformServerMessage(player));
            } else if (temp == Key.ABILITY1) {
               this.abilityActivate(wolf.getAbilitySlot1());
            } else if (temp == Key.ABILITY2) {
               this.abilityActivate(wolf.getAbilitySlot2());
            } else if (this.mc.gameSettings.keyBindDrop.isKeyDown() && this.mc.player.getHeldItemMainhand().isEmpty() && !player.getPassengers().isEmpty()) {
               player.removePassengers();
               PacketDispatcher.sendToServer(new DismountEntity(player));
            }

            if (this.mc.gameSettings.keyBindJump.isKeyDown() && !this.mc.player.onGround && wolf.getClimb() && (player.isSneaking() && wolf.getSneakJump() != 0 || this.mc.gameSettings.keyBindSprint.isKeyDown() && (wolf.getSprintJump() & 1) == 1)) {
               wolf.setLeap(true);
               player.jump();
            }
         }
      }

   }

   public void abilityActivate(WereAbility ability) {
      EntityPlayer player = this.mc.player;
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (ability == WereList.HOWL) {
         if (wolf.isTransformed()) {
            if (wolf.getCDHowl() < 1) {
               wolf.resetCDHowl();
               PacketDispatcher.sendToServer(new PlaySoundPacket(player, 1.0F));
               PacketDispatcher.sendToServer(new SummonWolves(player));
            } else {
               PacketDispatcher.sendToServer(new PlaySoundPacket(player, 0.5F));
            }
         }
      } else if (ability == WereList.LEAP) {
         if (wolf.isTransformed() && (this.mc.player.onGround || !this.mc.player.onGround && wolf.getClimb()) && wolf.getAbilityTreeAbility(WereList.LEAP.getKey())) {
            wolf.setLeap(true);
            player.jump();
         }
      } else if (ability == WereList.NIGHTVISION) {
         if (wolf.isTransformed() && wolf.getQuestsDone() > 2) {
            wolf.setNightVision(!wolf.getNightVision());
            PacketDispatcher.sendToServer(new SyncNightVisionMessage(this.mc.player));
         }
      } else if (ability == WereList.SCENTRACKING) {
         if (wolf.isTransformed() && wolf.getAbilityTreeAbility(WereList.SCENTRACKING.getKey())) {
            wolf.setScentTracking(!wolf.getScentTracking());
            PacketDispatcher.sendToServer(new SyncScentTrackingMessage(this.mc.player));
         }
      } else if (ability == WereList.LIFT) {
         if (wolf.isTransformed() && this.emptyPaws(player)) {
            if (!player.getPassengers().isEmpty()) {
               player.removePassengers();
               PacketDispatcher.sendToServer(new LaunchEntity(player));
            } else if (Minecraft.getMinecraft().objectMouseOver != null && Minecraft.getMinecraft().objectMouseOver.typeOfHit == Type.ENTITY && wolf.getAbilityTreeAbility(WereList.LIFT.getKey())) {
               PacketDispatcher.sendToServer(new LiftEntity(this.mc.player, Minecraft.getMinecraft().objectMouseOver.entityHit));
            }
         }
      } else if (ability == WereList.BITE) {
         if (wolf.isTransformed() && Minecraft.getMinecraft().objectMouseOver != null && Minecraft.getMinecraft().objectMouseOver.typeOfHit == Type.ENTITY && Minecraft.getMinecraft().objectMouseOver.entityHit instanceof EntityPlayer && wolf.getQuestsDone() > 5) {
            PacketDispatcher.sendToServer(new BiteEntity((EntityPlayer)Minecraft.getMinecraft().objectMouseOver.entityHit));
         }
      } else if (ability == WereList.MAIM && wolf.isTransformed() && Minecraft.getMinecraft().objectMouseOver != null && Minecraft.getMinecraft().objectMouseOver.typeOfHit == Type.ENTITY && Minecraft.getMinecraft().objectMouseOver.entityHit instanceof EntityLiving && wolf.getAbilityTreeAbility(WereList.MAIM.getKey())) {
         PacketDispatcher.sendToServer(new MaimEntity(this.mc.player, (EntityLiving)Minecraft.getMinecraft().objectMouseOver.entityHit));
      }

   }

   private boolean emptyPaws(EntityPlayer player) {
      return player.getHeldItemMainhand().isEmpty();
   }
}
