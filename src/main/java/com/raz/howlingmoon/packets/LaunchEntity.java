package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.entities.EntityCarry;
import java.io.IOException;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;

public class LaunchEntity extends AbstractMessage.AbstractServerMessage<LaunchEntity> {
   public LaunchEntity() {
   }

   public LaunchEntity(EntityPlayer player) {
   }

   protected void read(PacketBuffer buffer) throws IOException {
   }

   protected void write(PacketBuffer buffer) throws IOException {
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (!player.getPassengers().isEmpty()) {
         for(Entity carry : player.getPassengers()) {
            if (carry instanceof EntityCarry) {
               if (carry.getPassengers().get(0) != null && ((Entity)carry.getPassengers().get(0)).isEntityAlive()) {
                  Entity rider = (Entity)carry.getPassengers().get(0);
                  rider.dismountRidingEntity();
                  carry.dismountRidingEntity();
                  int i = 2;
                  float f = 0.4F;
                  double motionX = (double)(-MathHelper.sin(player.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(player.rotationPitch / 180.0F * (float)Math.PI) * f);
                  double motionZ = (double)(MathHelper.cos(player.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(player.rotationPitch / 180.0F * (float)Math.PI) * f);
                  double motionY = (double)(-MathHelper.sin(player.rotationPitch / 180.0F * (float)Math.PI) * f);
                  float f2 = MathHelper.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
                  Random rand = new Random();
                  motionX /= (double)f2;
                  motionY /= (double)f2;
                  motionZ /= (double)f2;
                  motionX += rand.nextGaussian() * (double)0.0075F;
                  motionY += rand.nextGaussian() * (double)0.0075F;
                  motionZ += rand.nextGaussian() * (double)0.0075F;
                  motionX *= (double)i;
                  motionY *= (double)i;
                  motionZ *= (double)i;
                  if (rider instanceof EntityPlayer) {
                     PacketDispatcher.sendTo(new ForceMovement((EntityPlayer)rider, motionX, motionY, motionZ), (EntityPlayerMP)rider);
                  } else {
                     rider.addVelocity(motionX, motionY, motionZ);
                  }
               }
            } else {
               carry.dismountRidingEntity();
            }
         }
      }

   }
}
