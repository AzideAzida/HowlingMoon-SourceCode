package com.raz.howlingmoon.ai;

import com.google.common.base.Function;
import com.google.common.base.Predicate;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.items.HMItems;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;

public class EntityAIAttackWerewolf<T extends EntityLivingBase> extends EntityAITarget {
   protected final Class<T> targetClass;
   private final int targetChance;
   protected final EntityAINearestAttackableTarget.Sorter theNearestAttackableTargetSorter;
   protected final Predicate<? super T> targetEntitySelector;
   protected T targetEntity;

   public EntityAIAttackWerewolf(EntityCreature creature, Class<T> classTarget, boolean checkSight) {
      this(creature, classTarget, checkSight, false);
   }

   public EntityAIAttackWerewolf(EntityCreature creature, Class<T> classTarget, boolean checkSight, boolean onlyNearby) {
      this(creature, classTarget, 10, checkSight, onlyNearby, (Predicate)null);
   }

   public EntityAIAttackWerewolf(EntityCreature creature, Class<T> classTarget, int chance, boolean checkSight, boolean onlyNearby, @Nullable final Predicate<? super T> targetSelector) {
      super(creature, checkSight, onlyNearby);
      this.targetClass = classTarget;
      this.targetChance = chance;
      this.theNearestAttackableTargetSorter = new EntityAINearestAttackableTarget.Sorter(creature);
      this.setMutexBits(1);
      this.targetEntitySelector = new Predicate<T>() {
         public boolean apply(@Nullable T p_apply_1_) {
            if (p_apply_1_ == null) {
               return false;
            } else if (targetSelector != null && !targetSelector.apply(p_apply_1_)) {
               return false;
            } else if (p_apply_1_ instanceof EntityPlayer && !((IWerewolfCapability)((EntityPlayer)p_apply_1_).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).isWerewolf()) {
               return false;
            } else {
               return !EntitySelectors.NOT_SPECTATING.apply(p_apply_1_) ? false : EntityAIAttackWerewolf.this.isSuitableTarget(p_apply_1_, false);
            }
         }
      };
   }

   public boolean shouldExecute() {
      EntityLivingBase entitylivingbase = this.taskOwner.getAttackTarget();
      if (this.taskOwner.world.getDifficulty() == EnumDifficulty.PEACEFUL) {
         return false;
      } else if (this.targetChance > 0 && this.taskOwner.getRNG().nextInt(this.targetChance) != 0) {
         return false;
      } else if (this.targetClass != EntityPlayer.class && this.targetClass != EntityPlayerMP.class) {
         List<T> list = this.taskOwner.world.getEntitiesWithinAABB(this.targetClass, this.getTargetableArea(this.getTargetDistance()), this.targetEntitySelector);
         if (list.isEmpty()) {
            return false;
         } else {
            Collections.sort(list, this.theNearestAttackableTargetSorter);
            this.targetEntity = (T)(list.get(0));
            return true;
         }
      } else {
         this.targetEntity = (T)this.taskOwner.world.getNearestAttackablePlayer(this.taskOwner.posX, this.taskOwner.posY + (double)this.taskOwner.getEyeHeight(), this.taskOwner.posZ, this.getTargetDistance(), this.getTargetDistance(), new Function<EntityPlayer, Double>() {
            @Nullable
            public Double apply(@Nullable EntityPlayer p_apply_1_) {
               ItemStack itemstack = p_apply_1_.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
               return (double)1.0F;
            }
         }, (Predicate<EntityPlayer>)this.targetEntitySelector);
         if (this.targetEntity != null) {
            if (((IWerewolfCapability)((EntityPlayer)this.targetEntity).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).isTransformed()) {
               return true;
            }

            if (!this.taskOwner.getHeldItemOffhand().isEmpty() && this.taskOwner.getHeldItemOffhand().getItem() == HMItems.moonstone) {
               List<T> list = this.taskOwner.world.getEntitiesWithinAABB(this.targetClass, this.getTargetableArea((double)4.0F), this.targetEntitySelector);
               return !list.isEmpty();
            }
         }

         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return this.taskOwner.world.getDifficulty() == EnumDifficulty.PEACEFUL ? false : super.shouldContinueExecuting();
   }

   protected AxisAlignedBB getTargetableArea(double targetDistance) {
      return this.taskOwner.getEntityBoundingBox().grow(targetDistance, (double)4.0F, targetDistance);
   }

   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.targetEntity);
      super.startExecuting();
   }

   public static class Sorter implements Comparator<Entity> {
      private final Entity theEntity;

      public Sorter(Entity theEntityIn) {
         this.theEntity = theEntityIn;
      }

      public int compare(Entity p_compare_1_, Entity p_compare_2_) {
         double d0 = this.theEntity.getDistanceSq(p_compare_1_);
         double d1 = this.theEntity.getDistanceSq(p_compare_2_);
         return d0 < d1 ? -1 : (d0 > d1 ? 1 : 0);
      }
   }
}
