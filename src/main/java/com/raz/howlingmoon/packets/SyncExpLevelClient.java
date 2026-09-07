package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SyncExpLevelClient extends AbstractMessage.AbstractClientMessage<SyncExpLevelClient> {
   private int level;
   private int exp;

   public SyncExpLevelClient() {
   }

   public SyncExpLevelClient(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.level = wolf.getLevel();
      this.exp = wolf.getExp();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.level = buffer.readInt();
      this.exp = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.level);
      buffer.writeInt(this.exp);
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      wolf.setLevel(this.level);
      wolf.setExp(this.exp);
   }
}
