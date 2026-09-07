package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class DismountEntity extends AbstractMessage<DismountEntity> {
   public DismountEntity() {
   }

   public DismountEntity(EntityPlayer player) {
   }

   protected void read(PacketBuffer buffer) throws IOException {
   }

   protected void write(PacketBuffer buffer) throws IOException {
   }

   public void process(EntityPlayer player, Side side) {
      if (!player.getPassengers().isEmpty()) {
         player.removePassengers();
      }

   }
}
