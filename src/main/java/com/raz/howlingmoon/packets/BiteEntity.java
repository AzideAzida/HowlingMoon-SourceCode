package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class BiteEntity extends AbstractMessage.AbstractServerMessage<BiteEntity> {
   private UUID data;

   public BiteEntity() {
   }

   public BiteEntity(EntityPlayer target) {
      this.data = target.getPersistentID();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readUniqueId();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeUniqueId(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      EntityPlayer target = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUUID(this.data);
      if (target != null) {
         IWerewolfCapability wolf = (IWerewolfCapability)target.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (!wolf.isWerewolf() && wolf.getInfected() == 0) {
            wolf.setInfected(1);
            PacketDispatcher.sendTo(new SyncInfectedMessage(target), (EntityPlayerMP)target);
            target.sendMessage(new TextComponentTranslation("werewolf.message.infected", new Object[0]));
            wolf.setTexture(2);
            PacketDispatcher.sendTo(new SyncWerewolfTextureMessage(target), (EntityPlayerMP)target);
         }
      }

   }
}
