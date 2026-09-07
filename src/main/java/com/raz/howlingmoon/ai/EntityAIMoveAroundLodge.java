package com.raz.howlingmoon.ai;

import com.raz.howlingmoon.entities.EntityHunter;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Village;

public class EntityAIMoveAroundLodge extends EntityAIBase {
   private final EntityHunter hunter;
   private double movePosX;
   private double movePosY;
   private double movePosZ;
   private final double movementSpeed;
   protected int executionChance;
   private boolean ignoreVillage;

   public EntityAIMoveAroundLodge(EntityHunter creatureIn, double speedIn, boolean ignore) {
      this(creatureIn, speedIn, 120, ignore);
   }

   public EntityAIMoveAroundLodge(EntityHunter creatureIn, double speedIn, int chance, boolean ignore) {
      this.hunter = creatureIn;
      this.movementSpeed = speedIn;
      this.executionChance = chance;
      this.ignoreVillage = ignore;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      if (this.hunter.getRNG().nextInt(this.executionChance) != 0) {
         return false;
      } else {
         Village village = this.hunter.world.getVillageCollection().getNearestVillage(new BlockPos(this.hunter), 0);
         if (!this.ignoreVillage && !this.hunter.world.isDaytime() && village != null) {
            return false;
         } else {
            boolean lodge = this.getIsNearRadius(3);
            if (!lodge) {
               return false;
            } else {
               Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(this.hunter, 10, 8, new Vec3d((double)this.hunter.getSpawn().getX() + (double)0.5F, (double)this.hunter.getSpawn().getY() + (double)1.0F, (double)this.hunter.getSpawn().getZ() + (double)0.5F));
               if (vec3d == null) {
                  return false;
               } else {
                  this.movePosX = vec3d.x;
                  this.movePosY = vec3d.y;
                  this.movePosZ = vec3d.z;
                  return true;
               }
            }
         }
      }
   }

   public boolean shouldContinueExecuting() {
      return !this.hunter.getNavigator().noPath();
   }

   public void startExecuting() {
      this.hunter.getNavigator().tryMoveToXYZ(this.movePosX, this.movePosY, this.movePosZ, this.movementSpeed);
   }

   public boolean getIsNearRadius(int radius) {
      double d1 = this.hunter.distanceFromSpawn();
      float f = (float)(radius + 9);
      return d1 <= (double)(f * f);
   }
}
