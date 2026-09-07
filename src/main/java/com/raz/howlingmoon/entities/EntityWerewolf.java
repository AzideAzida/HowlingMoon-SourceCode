package com.raz.howlingmoon.entities;

import com.raz.howlingmoon.ai.EntityAINearestNonWereTarget;
import com.raz.howlingmoon.ai.EntityAIWereBreakDoor;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityWerewolf extends EntityTameWere {
   private float headRotationCourse;
   private float headRotationCourseOld;

   public EntityWerewolf(World world) {
      super(world);
      this.setupAI();
      this.setTamed(false);
   }

   public void entityInit() {
      super.entityInit();
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue((double)40.0F);
      if (this.hasAgile()) {
         this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.6);
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4);
      }

      if (this.hasKnockbackResistance()) {
         this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue((double)1.0F);
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue((double)0.0F);
      }

      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue((double)40.0F);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue((double)5.0F + (double)this.getSavageryLevel());
   }

   protected void setupAI() {
      if (this.getAvoidWater()) {
         this.setPathPriority(PathNodeType.WATER, -1.0F);
      }

      this.tasks.addTask(0, new EntityAISwimming(this));
      if (this.getBreakDoors()) {
         ((PathNavigateGround)this.getNavigator()).setBreakDoors(true);
      }

      this.tasks.addTask(1, new EntityAIWereBreakDoor(this));
      this.tasks.addTask(4, new EntityAIAttackMelee(this, (double)1.0F, true));
      this.tasks.addTask(10, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(11, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityHunter.class, false));
      this.targetTasks.addTask(4, new EntityAINearestNonWereTarget(this, EntityPlayer.class, false));
      this.targetTasks.addTask(5, new EntityAINearestNonWereTarget(this, EntityVillager.class, false));
      this.targetTasks.addTask(6, new EntityAINearestNonWereTarget(this, EntityAnimal.class, false));
      this.targetTasks.addTask(7, new EntityAINearestNonWereTarget(this, EntitySkeleton.class, false));
   }

   protected void clearAITasks() {
      this.tasks.taskEntries.clear();
      this.targetTasks.taskEntries.clear();
   }

   public void setAttackTarget(@Nullable EntityLivingBase entitylivingbaseIn) {
      super.setAttackTarget(entitylivingbaseIn);
      if (entitylivingbaseIn == null) {
         this.setAngry(false);
      } else if (!this.isTamed()) {
         this.setAngry(true);
      }

   }

   public float getInterestedAngle(float p_70917_1_) {
      return (this.headRotationCourseOld + (this.headRotationCourse - this.headRotationCourseOld) * p_70917_1_) * 0.15F * (float)Math.PI;
   }

   public boolean getCanSpawnHere() {
      BlockPos blockpos = new BlockPos(this.posX, (double)Math.round(this.posY), this.posZ);
      return (this.posY > (double)60.0F || this.world.canSeeSky(blockpos)) && this.world.getCurrentMoonPhaseFactor() == 1.0F && !this.world.isDaytime() && super.getCanSpawnHere();
   }

   protected boolean canDespawn() {
      return !this.isTamed() && (this.ticksExisted > 5000 || this.world.getCurrentMoonPhaseFactor() != 1.0F);
   }

   protected SoundEvent getAmbientSound() {
      return this.isAngry() ? SoundEvents.ENTITY_WOLF_GROWL : null;
   }

   public double getYOffset() {
      return super.getYOffset() - (double)0.5F;
   }
}
