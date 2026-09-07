package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;

public class SetPlayerHitBox extends AbstractMessage<SetPlayerHitBox> {
   private float data;

   public SetPlayerHitBox() {
   }

   public SetPlayerHitBox(EntityPlayer player, float height) {
      this.data = height;
      player.height = height;
      System.out.println("Changed hieght");
      player.setEntityBoundingBox(new AxisAlignedBB(player.getEntityBoundingBox().minX, player.getEntityBoundingBox().minY, player.getEntityBoundingBox().minZ, player.getEntityBoundingBox().minX + (double)player.width, player.getEntityBoundingBox().minY + (double)height, player.getEntityBoundingBox().minZ + (double)player.width));
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readFloat();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeFloat(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      player.height = this.data;
      player.setEntityBoundingBox(new AxisAlignedBB(player.getEntityBoundingBox().minX, player.getEntityBoundingBox().minY, player.getEntityBoundingBox().minZ, player.getEntityBoundingBox().minX + (double)player.width, player.getEntityBoundingBox().minY + (double)this.data, player.getEntityBoundingBox().minZ + (double)player.width));
   }
}
