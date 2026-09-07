package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SyncIsWerewolfMessage extends AbstractMessage<SyncIsWerewolfMessage> {
   private boolean data;

   public SyncIsWerewolfMessage() {
   }

   public SyncIsWerewolfMessage(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.data = wolf.isWerewolf();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readBoolean();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeBoolean(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      wolf.setWerewolf(this.data);
   }
}
