package com.raz.howlingmoon.entities;

import com.google.common.base.Optional;
import com.raz.howlingmoon.ai.EntityAIFollowOwnerHM;
import com.raz.howlingmoon.ai.EntityAIOwnerHurtByTargetHM;
import com.raz.howlingmoon.ai.EntityAIOwnerHurtTargetHM;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityWolfSpirit extends EntityCreature implements IEntityOwnable {
   protected static final DataParameter<Optional<UUID>> OWNER_UNIQUE_ID;
   private static final DataParameter<Integer> FUR_COLOR;
   private static final DataParameter<Integer> LEVEL;
   private static final DataParameter<Integer> INCLINATION;

   public EntityWolfSpirit(World worldIn) {
      super(worldIn);
   }

   public EntityWolfSpirit(World worldIn, EntityPlayer player, int color, int level, int inclination) {
      super(worldIn);
      this.setOwner(player);
      this.setFurColor(color);
      this.setLevel(level);
      this.setInclination(inclination);
      this.applyAdditionalAttributes();
   }

   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(OWNER_UNIQUE_ID, Optional.absent());
      this.dataManager.register(FUR_COLOR, 0);
      this.dataManager.register(LEVEL, 0);
      this.dataManager.register(INCLINATION, 0);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue((double)1.0F);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue((double)30.0F);
   }

   protected void applyAdditionalAttributes() {
      if (this.getInclination() == 1) {
         this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue((double)(this.getLevel() / 2 + this.getLevel() / 4));
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue((double)(this.getLevel() / 2));
      }

      this.setHealth(this.getMaxHealth());
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4 + (double)this.getLevel() / (double)100.0F);
      if (this.getInclination() == -1) {
         this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue((double)2.0F + (double)(this.getLevel() / 2));
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue((double)(this.getLevel() / 2));
      }

   }

   protected void initEntityAI() {
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(4, new EntityAILeapAtTarget(this, 0.4F));
      this.tasks.addTask(5, new EntityAIAttackMelee(this, (double)1.0F, true));
      this.tasks.addTask(6, new EntityAIFollowOwnerHM(this, (double)1.0F, 10.0F, 2.0F));
      this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(10, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIOwnerHurtByTargetHM(this));
      this.targetTasks.addTask(2, new EntityAIOwnerHurtTargetHM(this));
      this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, true, new Class[0]));
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.world.isRemote && this.ticksExisted > 60 * this.getLevel()) {
         this.setDead();
      }

   }

   public boolean attackEntityAsMob(Entity entityIn) {
      boolean flag = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), (float)((int)this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue()));
      if (flag) {
         this.applyEnchantments(this, entityIn);
      }

      return flag;
   }

   protected boolean canDespawn() {
      return true;
   }

   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("FurColor", this.getFurColor());
      tagCompound.setInteger("Level", this.getLevel());
      tagCompound.setInteger("Inclination", this.getInclination());
      if (this.getOwnerId() == null) {
         tagCompound.setString("OwnerUUID", "");
      } else {
         tagCompound.setString("OwnerUUID", this.getOwnerId().toString());
      }

   }

   public void readEntityFromNBT(NBTTagCompound tagCompound) {
      super.readEntityFromNBT(tagCompound);
      this.setFurColor(tagCompound.getInteger("FurColor"));
      this.setLevel(tagCompound.getInteger("Level"));
      this.setInclination(tagCompound.getInteger("Inclination"));
      String s;
      if (tagCompound.hasKey("OwnerUUID", 8)) {
         s = tagCompound.getString("OwnerUUID");
      } else {
         String s1 = tagCompound.getString("Owner");
         s = PreYggdrasilConverter.convertMobOwnerIfNeeded(this.getServer(), s1);
      }

      if (!s.isEmpty()) {
         try {
            this.setOwnerId(UUID.fromString(s));
         } catch (Throwable var4) {
         }
      }

   }

   public void setFurColor(int color) {
      this.dataManager.set(FUR_COLOR, color);
   }

   public int getFurColor() {
      return (Integer)this.dataManager.get(FUR_COLOR);
   }

   public void setLevel(int level) {
      this.dataManager.set(LEVEL, level);
   }

   public int getLevel() {
      return (Integer)this.dataManager.get(LEVEL);
   }

   public void setInclination(int inclination) {
      this.dataManager.set(INCLINATION, inclination);
   }

   public int getInclination() {
      return (Integer)this.dataManager.get(INCLINATION);
   }

   public void setOwner(EntityPlayer player) {
      this.setOwnerId(player.getUniqueID());
   }

   public void setOwnerId(@Nullable UUID p_184754_1_) {
      this.dataManager.set(OWNER_UNIQUE_ID, Optional.fromNullable(p_184754_1_));
   }

   @Nullable
   public UUID getOwnerId() {
      return (UUID)((Optional)this.dataManager.get(OWNER_UNIQUE_ID)).orNull();
   }

   @Nullable
   public EntityLivingBase getOwner() {
      try {
         UUID uuid = this.getOwnerId();
         return uuid == null ? null : this.world.getPlayerEntityByUUID(uuid);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   static {
      OWNER_UNIQUE_ID = EntityDataManager.createKey(EntityTameable.class, DataSerializers.OPTIONAL_UNIQUE_ID);
      FUR_COLOR = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
      LEVEL = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
      INCLINATION = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
   }
}
