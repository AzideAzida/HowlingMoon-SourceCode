package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SyncScentTrackingMessage extends AbstractMessage<SyncScentTrackingMessage> {
   private boolean data;

   public SyncScentTrackingMessage() {
   }

   public SyncScentTrackingMessage(EntityPlayer player) {
      this.data = ((IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).getScentTracking();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readBoolean();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeBoolean(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      ((IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).setScentTracking(this.data);
   }
}
