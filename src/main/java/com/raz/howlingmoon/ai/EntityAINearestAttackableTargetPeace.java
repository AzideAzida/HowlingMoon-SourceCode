package com.raz.howlingmoon.ai;

import com.google.common.base.Predicate;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.world.EnumDifficulty;

public class EntityAINearestAttackableTargetPeace<T extends EntityLivingBase> extends EntityAINearestAttackableTarget {
   public EntityAINearestAttackableTargetPeace(EntityCreature creature, Class<T> classTarget, boolean checkSight) {
      super(creature, classTarget, checkSight, false);
   }

   public EntityAINearestAttackableTargetPeace(EntityCreature creature, Class<T> classTarget, boolean checkSight, boolean onlyNearby) {
      super(creature, classTarget, 10, checkSight, onlyNearby, (Predicate)null);
   }

   public EntityAINearestAttackableTargetPeace(EntityCreature creature, Class classTarget, int chance, boolean checkSight, boolean onlyNearby, Predicate targetSelector) {
      super(creature, classTarget, chance, checkSight, onlyNearby, targetSelector);
   }

   public boolean shouldExecute() {
      return this.taskOwner.world.getDifficulty() == EnumDifficulty.PEACEFUL ? false : super.shouldExecute();
   }

   public boolean shouldContinueExecuting() {
      return this.taskOwner.world.getDifficulty() == EnumDifficulty.PEACEFUL ? false : super.shouldContinueExecuting();
   }
}
