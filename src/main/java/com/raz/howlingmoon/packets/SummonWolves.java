package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.entities.EntityWolfSpirit;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;

public class SummonWolves extends AbstractMessage.AbstractServerMessage<SummonWolves> {
   private int data;

   public SummonWolves() {
   }

   public SummonWolves(EntityPlayer player) {
   }

   protected void read(PacketBuffer buffer) throws IOException {
   }

   protected void write(PacketBuffer buffer) throws IOException {
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);

      for(int i = 0; i < 1 + wolf.getLevel() / 10; ++i) {
         EntityWolfSpirit spirit = new EntityWolfSpirit(player.world, player, 0, wolf.getLevel(), wolf.getInclinationType());
         Vec3d pos = player.getPositionVector().add(player.getLookVec().scale((double)1.5F));
         spirit.setLocationAndAngles(pos.x, player.posY + 0.1, pos.z, player.rotationYaw, 0.0F);
         spirit.rotationYawHead = spirit.rotationYaw;
         spirit.renderYawOffset = spirit.rotationYaw;
         player.world.spawnEntity(spirit);
      }

   }
}
