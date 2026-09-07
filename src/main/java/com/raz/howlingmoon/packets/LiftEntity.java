package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.entities.EntityCarry;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class LiftEntity extends AbstractMessage.AbstractServerMessage<LiftEntity> {
   private int data;

   public LiftEntity() {
   }

   public LiftEntity(EntityPlayer player, Entity entity) {
      this.data = entity.getEntityId();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      Entity e = player.world.getEntityByID(this.data);
      if (e != null) {
         if (!player.getPassengers().isEmpty()) {
            player.removePassengers();
         } else {
            EntityCarry wolf = new EntityCarry(player.world);
            wolf.setLocationAndAngles(player.posX, player.posY, player.posZ, 0.0F, 0.0F);
            player.world.spawnEntity(wolf);
            wolf.startRiding(player);
            e.startRiding(wolf);
            PacketDispatcher.sendTo(new LiftEntity2(player, e, wolf), (EntityPlayerMP)player);
         }
      }

   }
}
