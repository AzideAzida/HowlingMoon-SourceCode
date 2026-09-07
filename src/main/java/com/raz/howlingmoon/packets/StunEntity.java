package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.entities.EntityStun;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class StunEntity extends AbstractMessage.AbstractClientMessage<StunEntity> {
   private int data;
   private int data2;

   public StunEntity() {
   }

   public StunEntity(EntityPlayer player, Entity entity, Entity stun) {
      this.data = entity.getEntityId();
      this.data2 = stun.getEntityId();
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
      if (e != null && e2 != null) {
         ((EntityStun)e2).changeSize(e.width, e.height);
      }

   }
}
