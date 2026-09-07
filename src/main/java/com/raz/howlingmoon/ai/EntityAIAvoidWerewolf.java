package com.raz.howlingmoon.ai;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.Vec3d;

public class EntityAIAvoidWerewolf<T extends Entity> extends EntityAIBase {
   private final Predicate<Entity> canBeSeenSelector;
   protected EntityCreature entity;
   private final double farSpeed;
   private final double nearSpeed;
   protected T closestLivingEntity;
   private final float avoidDistance;
   private Path path;
   private final PathNavigate navigation;
   private final Class<T> classToAvoid;
   private final Predicate<? super T> avoidTargetSelector;

   public EntityAIAvoidWerewolf(EntityCreature theEntityIn, Class<T> classToAvoidIn, float avoidDistanceIn, double farSpeedIn, double nearSpeedIn) {
      this(theEntityIn, classToAvoidIn, Predicates.alwaysTrue(), avoidDistanceIn, farSpeedIn, nearSpeedIn);
   }

   public EntityAIAvoidWerewolf(EntityCreature theEntityIn, Class<T> classToAvoidIn, Predicate<? super T> avoidTargetSelectorIn, float avoidDistanceIn, double farSpeedIn, double nearSpeedIn) {
      this.canBeSeenSelector = new Predicate<Entity>() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            return p_apply_1_.isEntityAlive() && EntityAIAvoidWerewolf.this.entity.getEntitySenses().canSee(p_apply_1_) && !EntityAIAvoidWerewolf.this.entity.isOnSameTeam(p_apply_1_);
         }
      };
      this.entity = theEntityIn;
      this.classToAvoid = classToAvoidIn;
      this.avoidTargetSelector = avoidTargetSelectorIn;
      this.avoidDistance = avoidDistanceIn;
      this.farSpeed = farSpeedIn;
      this.nearSpeed = nearSpeedIn;
      this.navigation = theEntityIn.getNavigator();
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      List<T> list = this.entity.world.getEntitiesWithinAABB(this.classToAvoid, this.entity.getEntityBoundingBox().grow((double)this.avoidDistance, (double)3.0F, (double)this.avoidDistance), Predicates.and(new Predicate[]{EntitySelectors.CAN_AI_TARGET, this.canBeSeenSelector, this.avoidTargetSelector}));
      if (list.isEmpty()) {
         list = this.entity.world.getEntitiesWithinAABB((Class<? extends T>)EntityPlayer.class, this.entity.getEntityBoundingBox().grow((double)this.avoidDistance, (double)3.0F, (double)this.avoidDistance), Predicates.and(this.canBeSeenSelector, this.avoidTargetSelector));
         if (list.isEmpty()) {
            return false;
         }

         IWerewolfCapability wolf = (IWerewolfCapability)((EntityPlayer)list.get(0)).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (!wolf.isTransformed() || wolf.getInclinationType() == 1 && wolf.getQuestsDone() > 3) {
            return false;
         }
      }

      this.closestLivingEntity = (T)(list.get(0));
      Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this.entity, 16, 7, new Vec3d(this.closestLivingEntity.posX, this.closestLivingEntity.posY, this.closestLivingEntity.posZ));
      if (vec3d == null) {
         return false;
      } else if (this.closestLivingEntity.getDistanceSq(vec3d.x, vec3d.y, vec3d.z) < this.closestLivingEntity.getDistanceSq(this.entity)) {
         return false;
      } else {
         this.path = this.navigation.getPathToXYZ(vec3d.x, vec3d.y, vec3d.z);
         return this.path != null;
      }
   }

   public boolean continueExecuting() {
      return !this.navigation.noPath();
   }

   public void startExecuting() {
      this.navigation.setPath(this.path, this.farSpeed);
   }

   public void resetTask() {
      this.closestLivingEntity = null;
   }

   public void updateTask() {
      if (this.entity.getDistanceSq(this.closestLivingEntity) < (double)49.0F) {
         this.entity.getNavigator().setSpeed(this.nearSpeed);
      } else {
         this.entity.getNavigator().setSpeed(this.farSpeed);
      }

   }
}
