package com.raz.howlingmoon.ai;

import com.raz.howlingmoon.entities.EntityWerewolfGuide;
import net.minecraft.entity.ai.EntityAIBase;

public class EntityAIMoveToSpawn extends EntityAIBase {
   private final EntityWerewolfGuide creature;
   private final double movementSpeed;
   private final int homeRadius;
   private final int searchLength;

   public EntityAIMoveToSpawn(EntityWerewolfGuide creature, int radius, double speedIn, int length) {
      this.creature = creature;
      this.homeRadius = radius;
      this.movementSpeed = speedIn;
      this.searchLength = length;
      this.setMutexBits(5);
   }

   public boolean shouldExecute() {
      if (this.creature.getDistanceSq(this.creature.getSpawn()) < (double)(this.homeRadius * this.homeRadius)) {
         return false;
      } else {
         return this.creature.getDistanceSq(this.creature.getSpawn()) < (double)this.searchLength;
      }
   }

   public boolean shouldContinueExecuting() {
      return !this.creature.getNavigator().noPath();
   }

   public void startExecuting() {
      this.creature.getNavigator().tryMoveToXYZ((double)((float)this.creature.getSpawn().getX()), (double)(this.creature.getSpawn().getY() + 1), (double)((float)this.creature.getSpawn().getZ()), this.movementSpeed);
   }
}
