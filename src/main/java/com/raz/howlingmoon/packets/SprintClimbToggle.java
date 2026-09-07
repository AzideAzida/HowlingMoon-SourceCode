package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SprintClimbToggle extends AbstractMessage.AbstractServerMessage<SprintClimbToggle> {
   private int data;

   public SprintClimbToggle() {
   }

   public SprintClimbToggle(EntityPlayer player) {
      this.data = ((IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).getSprintClimb();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      ((IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).setSprintClimb(this.data);
   }
}
