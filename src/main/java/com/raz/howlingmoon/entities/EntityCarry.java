package com.raz.howlingmoon.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityCarry extends Entity {
   public EntityCarry(World world) {
      super(world);
      this.setSize(0.0F, 0.0F);
   }

   protected void entityInit() {
   }

   public boolean writeToNBTOptional(NBTTagCompound compound) {
      String s = this.getEntityString();
      if (!this.isDead && s != null) {
         compound.setString("id", s);
         this.writeToNBT(compound);
         return true;
      } else {
         return false;
      }
   }

   protected void readEntityFromNBT(NBTTagCompound compound) {
   }

   protected void writeEntityToNBT(NBTTagCompound compound) {
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.isBeingRidden() && this.isRiding()) {
         for(Entity entity : this.getPassengers()) {
            if (entity instanceof EntityCreeper && ((EntityCreeper)entity).getCreeperState() != -1) {
               ((EntityCreeper)entity).setCreeperState(-1);
            }
         }
      } else if (!this.world.isRemote && this.ticksExisted > 6) {
         this.setDead();
      }

   }

   public double getMountedYOffset() {
      return 0.6;
   }

   public void setDead() {
      super.setDead();
   }
}
