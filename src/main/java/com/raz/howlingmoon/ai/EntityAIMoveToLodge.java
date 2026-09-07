package com.raz.howlingmoon.ai;

import com.raz.howlingmoon.entities.EntityHunter;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Village;

public class EntityAIMoveToLodge extends EntityAIBase {
   private final EntityHunter hunter;
   private double movePosX;
   private double movePosY;
   private double movePosZ;
   private final double movementSpeed;
   protected int executionChance;
   protected BlockPos destinationBlock;
   private int timeoutCounter;
   private int maxStayTicks;
   private boolean vec;

   public EntityAIMoveToLodge(EntityHunter creatureIn, double speedIn) {
      this(creatureIn, speedIn, 30);
   }

   public EntityAIMoveToLodge(EntityHunter creatureIn, double speedIn, int chance) {
      this.destinationBlock = BlockPos.ORIGIN;
      this.hunter = creatureIn;
      this.movementSpeed = speedIn;
      this.executionChance = chance;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      if (this.hunter.getRNG().nextInt(this.executionChance) != 0) {
         return false;
      } else {
         Village village = this.hunter.world.getVillageCollection().getNearestVillage(new BlockPos(this.hunter), 1);
         if (!this.hunter.world.isDaytime() && village != null) {
            return false;
         } else {
            boolean atLodge = this.getIsNearRadius(3);
            if (!atLodge) {
               return false;
            } else {
               boolean lodge = this.getIsNearRadius(71);
               if (!lodge) {
                  return false;
               } else {
                  this.destinationBlock = new BlockPos((double)this.hunter.getSpawn().getX() + (double)0.5F, (double)this.hunter.getSpawn().getY() + (double)1.0F, (double)this.hunter.getSpawn().getZ() + (double)0.5F);
                  Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(this.hunter, 10, 8, new Vec3d((double)this.hunter.getSpawn().getX() + (double)0.5F, (double)this.hunter.getSpawn().getY() + (double)1.0F, (double)this.hunter.getSpawn().getZ() + (double)0.5F));
                  if (vec3d == null) {
                     this.vec = false;
                  } else {
                     this.movePosX = vec3d.x;
                     this.movePosY = vec3d.y;
                     this.movePosZ = vec3d.z;
                     this.vec = true;
                  }

                  return true;
               }
            }
         }
      }
   }

   public boolean shouldContinueExecuting() {
      return !this.hunter.getNavigator().noPath() && this.timeoutCounter >= -this.maxStayTicks && this.timeoutCounter <= 1200;
   }

   public void startExecuting() {
      if (!this.hunter.getNavigator().tryMoveToXYZ((double)((float)this.destinationBlock.getX()) + (double)0.5F, (double)(this.destinationBlock.getY() + 1), (double)((float)this.destinationBlock.getZ()) + (double)0.5F, this.movementSpeed) && this.vec) {
         this.hunter.getNavigator().tryMoveToXYZ(this.movePosX, this.movePosY, this.movePosZ, this.movementSpeed);
      }

      this.timeoutCounter = 0;
      this.maxStayTicks = this.hunter.getRNG().nextInt(this.hunter.getRNG().nextInt(1200) + 1200) + 1200;
   }

   public void updateTask() {
      if (this.hunter.getDistanceSqToCenter(this.destinationBlock.up()) > (double)1.0F) {
         ++this.timeoutCounter;
         if (this.timeoutCounter % 40 == 0) {
            this.hunter.getNavigator().tryMoveToXYZ((double)((float)this.destinationBlock.getX()) + (double)0.5F, (double)(this.destinationBlock.getY() + 1), (double)((float)this.destinationBlock.getZ()) + (double)0.5F, this.movementSpeed);
         }
      } else {
         --this.timeoutCounter;
      }

   }

   public boolean getIsNearRadius(int radius) {
      double d1 = this.hunter.distanceFromSpawn();
      float f = (float)(radius + 9);
      return d1 <= (double)(f * f);
   }
}
