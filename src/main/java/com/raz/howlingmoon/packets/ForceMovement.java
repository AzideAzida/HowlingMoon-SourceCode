package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class ForceMovement extends AbstractMessage.AbstractClientMessage<ForceMovement> {
   double motionX;
   double motionY;
   double motionZ;

   public ForceMovement() {
   }

   public ForceMovement(EntityPlayer player, double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.motionX = buffer.readDouble();
      this.motionY = buffer.readDouble();
      this.motionZ = buffer.readDouble();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeDouble(this.motionX);
      buffer.writeDouble(this.motionY);
      buffer.writeDouble(this.motionZ);
   }

   public void process(EntityPlayer player, Side side) {
      player.addVelocity(this.motionX, this.motionY, this.motionZ);
   }
}
