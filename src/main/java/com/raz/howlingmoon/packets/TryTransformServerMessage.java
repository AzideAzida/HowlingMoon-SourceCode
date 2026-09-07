package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class TryTransformServerMessage extends AbstractMessage.AbstractServerMessage<TryTransformServerMessage> {
   public TryTransformServerMessage() {
   }

   public TryTransformServerMessage(EntityPlayer player) {
   }

   protected void read(PacketBuffer buffer) throws IOException {
   }

   protected void write(PacketBuffer buffer) throws IOException {
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      wolf.tryTransform(player);
   }
}
