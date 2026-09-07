package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.HowlingMoon;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class SpawnParticle extends AbstractMessage.AbstractClientMessage<SpawnParticle> {
   private float height;
   private double x;
   private double y;
   private double z;

   public SpawnParticle() {
   }

   public SpawnParticle(EntityPlayer player, Entity entity) {
      this.height = entity.height;
      this.x = entity.posX;
      this.y = entity.posY;
      this.z = entity.posZ;
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.height = buffer.readFloat();
      this.x = buffer.readDouble();
      this.y = buffer.readDouble();
      this.z = buffer.readDouble();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeFloat(this.height);
      buffer.writeDouble(this.x);
      buffer.writeDouble(this.y);
      buffer.writeDouble(this.z);
   }

   public void process(EntityPlayer player, Side side) {
      HowlingMoon.proxy.generateMoonPearlParticles(this.x, this.y + (double)this.height + (double)0.5F, this.z, 0.0F, 0.6F + 0.4F * (float)Math.random(), 0.6F + 0.4F * (float)Math.random(), 0.4F);
   }
}
