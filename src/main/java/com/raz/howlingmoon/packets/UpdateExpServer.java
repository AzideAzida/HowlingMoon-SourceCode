package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class UpdateExpServer extends AbstractMessage.AbstractServerMessage<UpdateExpServer> {
   private int data;

   public UpdateExpServer() {
   }

   public UpdateExpServer(EntityPlayer player) {
      this.data = player.experienceLevel;
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      player.experienceLevel = this.data;
   }
}
