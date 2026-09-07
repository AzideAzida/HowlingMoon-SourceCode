package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class RestoreEyeHeight extends AbstractMessage<RestoreEyeHeight> {
   private float data;

   public RestoreEyeHeight() {
   }

   public RestoreEyeHeight(EntityPlayer player) {
      this.data = player.getDefaultEyeHeight();
      player.eyeHeight = player.getDefaultEyeHeight();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readFloat();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeFloat(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      player.eyeHeight = this.data;
   }
}
