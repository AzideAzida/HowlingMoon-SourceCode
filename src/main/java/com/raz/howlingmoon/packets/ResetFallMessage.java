package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class ResetFallMessage extends AbstractMessage.AbstractServerMessage<ResetFallMessage> {
   private double data;

   public ResetFallMessage() {
   }

   public ResetFallMessage(EntityPlayer player) {
      this.data = player.motionY;
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readDouble();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeDouble(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      player.motionY = this.data;
      player.fallDistance = 0.0F;
   }
}
