package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.HMSounds;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;

public class PlaySoundPacket extends AbstractMessage.AbstractServerMessage<PlaySoundPacket> {
   private float data;

   public PlaySoundPacket() {
   }

   public PlaySoundPacket(EntityPlayer player, float volume) {
      this.data = volume;
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readFloat();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeFloat(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      player.world.playSound((EntityPlayer)null, player.posX, player.posY, player.posZ, HMSounds.howl, SoundCategory.NEUTRAL, this.data, 1.0F);
   }
}
