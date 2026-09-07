package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class TrackingMessage extends AbstractMessage.AbstractClientMessage<TrackingMessage> {
   private boolean data;
   private int playerID;
   private int texture;
   private int model;

   public TrackingMessage() {
   }

   public TrackingMessage(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.data = wolf.isTransformed();
      this.playerID = player.getEntityId();
      this.texture = wolf.getTexture();
      this.model = wolf.getModel();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readBoolean();
      this.playerID = buffer.readInt();
      this.texture = buffer.readInt();
      this.model = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeBoolean(this.data);
      buffer.writeInt(this.playerID);
      buffer.writeInt(this.texture);
      buffer.writeInt(this.model);
   }

   public void process(EntityPlayer player, Side side) {
      if (Minecraft.getMinecraft().world != null) {
         EntityPlayer playerC = (EntityPlayer)Minecraft.getMinecraft().world.getEntityByID(this.playerID);
         if (playerC != null) {
            IWerewolfCapability wolf = (IWerewolfCapability)playerC.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
            wolf.setTexture(this.texture);
            wolf.setModel(this.model);
            wolf.setTransformed(this.data, false, side, playerC);
         }
      }

   }
}
