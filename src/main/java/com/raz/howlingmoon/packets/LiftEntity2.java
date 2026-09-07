package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class LiftEntity2 extends AbstractMessage.AbstractClientMessage<LiftEntity2> {
   private int data;
   private int data2;

   public LiftEntity2() {
   }

   public LiftEntity2(EntityPlayer player, Entity entity, Entity carry) {
      this.data = entity.getEntityId();
      this.data2 = carry.getEntityId();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readInt();
      this.data2 = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.data);
      buffer.writeInt(this.data2);
   }

   public void process(EntityPlayer player, Side side) {
      Entity e = player.world.getEntityByID(this.data);
      Entity e2 = player.world.getEntityByID(this.data2);
      if (!player.getPassengers().isEmpty()) {
         player.removePassengers();
      }

      if (e != null && e2 != null) {
         e2.startRiding(player);
         e.startRiding(e2);
      }

   }
}
