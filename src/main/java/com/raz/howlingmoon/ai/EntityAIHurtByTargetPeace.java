package com.raz.howlingmoon.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.world.EnumDifficulty;

public class EntityAIHurtByTargetPeace extends EntityAIHurtByTarget {
   public EntityAIHurtByTargetPeace(EntityCreature creatureIn, boolean entityCallsForHelpIn, Class<?>... excludedReinforcementTypes) {
      super(creatureIn, entityCallsForHelpIn, excludedReinforcementTypes);
   }

   public boolean shouldExecute() {
      return this.taskOwner.world.getDifficulty() == EnumDifficulty.PEACEFUL ? false : super.shouldExecute();
   }

   public boolean shouldContinueExecuting() {
      return this.taskOwner.world.getDifficulty() == EnumDifficulty.PEACEFUL ? false : super.shouldContinueExecuting();
   }
}
