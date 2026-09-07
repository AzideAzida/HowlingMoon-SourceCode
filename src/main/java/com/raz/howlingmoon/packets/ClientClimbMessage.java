package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class ClientClimbMessage extends AbstractMessage.AbstractClientMessage<ClientClimbMessage> {
   private boolean climb;

   public ClientClimbMessage() {
   }

   public ClientClimbMessage(EntityPlayer player) {
      this.climb = ((IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).getClimb();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.climb = buffer.readBoolean();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeBoolean(this.climb);
   }

   public void process(EntityPlayer player, Side side) {
      ((IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).setClimb(this.climb);
   }
}
