package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SyncWereCapsMessage extends AbstractMessage<SyncWereCapsMessage> {
   private NBTTagCompound data;

   public SyncWereCapsMessage() {
   }

   public SyncWereCapsMessage(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      this.data = (NBTTagCompound)WereEventHandler.WERE_CAP.getStorage().writeNBT(WereEventHandler.WERE_CAP, wolf, (EnumFacing)null);
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readCompoundTag();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeCompoundTag(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      WereEventHandler.WERE_CAP.getStorage().readNBT(WereEventHandler.WERE_CAP, wolf, (EnumFacing)null, this.data);
   }
}
