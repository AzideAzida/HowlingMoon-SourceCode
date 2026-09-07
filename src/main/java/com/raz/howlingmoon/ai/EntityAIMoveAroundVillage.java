package com.raz.howlingmoon.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Village;

public class EntityAIMoveAroundVillage extends EntityAIBase {
   private final EntityCreature entity;
   private final double movementSpeed;
   private double movePosX;
   private double movePosY;
   private double movePosZ;
   private final boolean isNocturnal;
   protected int executionChance;

   public EntityAIMoveAroundVillage(EntityCreature entityIn, double movementSpeedIn, boolean isNocturnalIn) {
      this(entityIn, movementSpeedIn, isNocturnalIn, 120);
   }

   public EntityAIMoveAroundVillage(EntityCreature entityIn, double movementSpeedIn, boolean isNocturnalIn, int executionChanceIn) {
      this.entity = entityIn;
      this.movementSpeed = movementSpeedIn;
      this.isNocturnal = isNocturnalIn;
      this.executionChance = executionChanceIn;
      this.setMutexBits(1);
      if (!(entityIn.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob for MoveAroundVillageGoal");
      }
   }

   public boolean shouldExecute() {
      if (this.entity.getRNG().nextInt(this.executionChance) != 0) {
         return false;
      } else if (this.isNocturnal && this.entity.world.isDaytime()) {
         return false;
      } else {
         Village village = this.entity.world.getVillageCollection().getNearestVillage(new BlockPos(this.entity), 2);
         if (village == null) {
            return false;
         } else {
            Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(this.entity, village.getVillageRadius(), 8, new Vec3d((double)village.getCenter().getX() + (double)0.5F, (double)village.getCenter().getY(), (double)village.getCenter().getZ() + (double)0.5F));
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

   public boolean shouldContinueExecuting() {
      return !this.entity.getNavigator().noPath();
   }

   public void startExecuting() {
      this.entity.getNavigator().tryMoveToXYZ(this.movePosX, this.movePosY, this.movePosZ, this.movementSpeed);
   }
}
