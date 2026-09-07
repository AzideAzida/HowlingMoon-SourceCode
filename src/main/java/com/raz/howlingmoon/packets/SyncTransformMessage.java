package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SyncTransformMessage extends AbstractMessage<SyncTransformMessage> {
   private boolean data;

   public SyncTransformMessage() {
   }

   public SyncTransformMessage(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.data = wolf.isTransformed();
      if (!this.data) {
         player.eyeHeight = player.getDefaultEyeHeight();
      }

   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readBoolean();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeBoolean(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      wolf.setTransformed(this.data, false, side, player);
      if (!this.data) {
         player.eyeHeight = player.getDefaultEyeHeight();
      }

   }
}
