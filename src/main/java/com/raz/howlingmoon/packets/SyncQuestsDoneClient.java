package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SyncQuestsDoneClient extends AbstractMessage.AbstractClientMessage<SyncQuestsDoneClient> {
   private int quest;

   public SyncQuestsDoneClient() {
   }

   public SyncQuestsDoneClient(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.quest = wolf.getQuestsDone();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.quest = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.quest);
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      wolf.setQuestsDone(this.quest);
   }
}
