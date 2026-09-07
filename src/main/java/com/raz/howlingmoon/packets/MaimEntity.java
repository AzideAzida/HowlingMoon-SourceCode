package com.raz.howlingmoon.packets;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.network.PacketBuffer;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class MaimEntity extends AbstractMessage.AbstractServerMessage<MaimEntity> {
   private int data;

   public MaimEntity() {
   }

   public MaimEntity(EntityPlayer player, EntityLiving target) {
      this.data = target.getEntityId();
   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.data = buffer.readInt();
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeInt(this.data);
   }

   public void process(EntityPlayer player, Side side) {
      Entity target = player.world.getEntityByID(this.data);
      if (target != null && target instanceof EntityLiving && (!(target instanceof EntityPlayer) || FMLCommonHandler.instance().getMinecraftServerInstance().isPVPEnabled())) {
         ((EntityLiving)target).addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 300, 0, false, true));
         ((EntityLiving)target).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 300, 1, false, true));
         player.attackTargetEntityWithCurrentItem(target);
      }

   }
}
