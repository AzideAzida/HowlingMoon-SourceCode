package com.raz.howlingmoon.entities;

import com.raz.howlingmoon.HMPotions;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.ai.EntityAIAttackWerewolf;
import com.raz.howlingmoon.ai.EntityAIHunterRanged;
import com.raz.howlingmoon.ai.EntityAIHurtByTargetPeace;
import com.raz.howlingmoon.ai.EntityAIMoveAroundLodge;
import com.raz.howlingmoon.ai.EntityAIMoveAroundVillage;
import com.raz.howlingmoon.ai.EntityAIMoveToLodge;
import com.raz.howlingmoon.ai.EntityAINearestAttackableTargetPeace;
import com.raz.howlingmoon.blocks.BlockHunterBanner;
import com.raz.howlingmoon.items.HMItems;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityHunter extends EntityCreature implements IRangedAttackMob, IMob {
   private static final DataParameter<Integer> HUNTER_TYPE;
   private static final DataParameter<Boolean> PERSIST;
   private static final DataParameter<BlockPos> SPAWN;
   private final EntityAIHunterRanged aiArrowAttack = new EntityAIHunterRanged(this, (double)1.0F, 20, 15.0F);
   private final EntityAIAttackMelee aiAttackOnCollide = new EntityAIAttackMelee(this, 1.2, false);
   private final EntityAIMoveAroundLodge aiMoveAroundLodge = new EntityAIMoveAroundLodge(this, (double)0.5F, false);
   private final EntityAIMoveAroundVillage aiMoveAroundVillage = new EntityAIMoveAroundVillage(this, (double)1.0F, true);
   private final EntityAIMoveToLodge aiMoveToLodge = new EntityAIMoveToLodge(this, (double)1.0F);
   private int potionUsedTimer;

   public EntityHunter(World worldIn) {
      super(worldIn);
      this.setCombatTask();
      this.potionUsedTimer = 0;
   }

   public EntityHunter(World worldIn, boolean persist, BlockPos spawn) {
      super(worldIn);
      this.setCombatTask();
      this.setPersist(persist);
      this.setPersistTask();
      this.setSpawn(spawn);
      this.potionUsedTimer = 0;
   }

   public void entityInit() {
      super.entityInit();
      this.dataManager.register(HUNTER_TYPE, 0);
      this.dataManager.register(PERSIST, false);
      this.dataManager.register(SPAWN, BlockPos.ORIGIN);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
      Random rnd = new Random();
      this.dataManager.set(HUNTER_TYPE, rnd.nextInt(2));
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue((double)20.0F);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue((double)0.0F);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue((double)30.0F);
   }

   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("HUNTER_TYPE", (Integer)this.getDataManager().get(HUNTER_TYPE));
      tagCompound.setBoolean("Persist", this.getPersist());
      tagCompound.setInteger("XPos", this.getSpawn().getX());
      tagCompound.setInteger("YPos", this.getSpawn().getY());
      tagCompound.setInteger("ZPos", this.getSpawn().getZ());
   }

   public void readEntityFromNBT(NBTTagCompound tagCompound) {
      super.readEntityFromNBT(tagCompound);
      this.dataManager.set(HUNTER_TYPE, tagCompound.getInteger("HUNTER_TYPE"));
      this.setPersist(tagCompound.getBoolean("Persist"));
      this.setSpawn(new BlockPos(tagCompound.getInteger("XPos"), tagCompound.getInteger("YPos"), tagCompound.getInteger("ZPos")));
      this.setCombatTask();
      this.setPersistTask();
   }

   protected void initEntityAI() {
      ((PathNavigateGround)this.getNavigator()).setBreakDoors(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(5, new EntityAIOpenDoor(this, true));
      this.tasks.addTask(10, new EntityAIWander(this, 0.7));
      this.tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(11, new EntityAILookIdle(this));
      this.targetTasks.addTask(0, new EntityAIHurtByTargetPeace(this, true, new Class[0]));
      this.targetTasks.addTask(1, new EntityAINearestAttackableTargetPeace(this, EntityWerewolf.class, true));
      this.targetTasks.addTask(2, new EntityAIAttackWerewolf(this, EntityPlayer.class, true));
      this.targetTasks.addTask(3, new EntityAINearestAttackableTargetPeace(this, EntityZombie.class, true, true));
   }

   protected void clearAITasks() {
      this.tasks.taskEntries.clear();
      this.targetTasks.taskEntries.clear();
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.world.isRemote) {
         if (this.getPersist()) {
            if (this.getPosition().distanceSq(this.getSpawn()) > (double)6400.0F) {
               this.setPersist(false);
               this.setPersistTask();
            } else if (this.getPosition().distanceSq(this.getSpawn()) < (double)10.0F && !(this.world.getBlockState(this.getSpawn()).getBlock() instanceof BlockHunterBanner)) {
               this.setPersist(false);
               this.setPersistTask();
            }
         } else if (this.world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            this.setDead();
         }
      }

   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.world.isRemote) {
         if (this.potionUsedTimer > 0) {
            --this.potionUsedTimer;
         } else if (this.getHealth() < this.getMaxHealth() && (this.getAttackTarget() == null || this.getAttackTarget().isEntityUndead()) && (this.getRevengeTarget() == null || this.getRevengeTarget().isEntityUndead())) {
            EntityPotion entitypotion = new EntityPotion(this.world, this, PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION), PotionTypes.HEALING));
            entitypotion.rotationPitch -= -20.0F;
            this.world.playSound((EntityPlayer)null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_WITCH_THROW, this.getSoundCategory(), 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
            this.world.spawnEntity(entitypotion);
            this.potionUsedTimer = 600;
         }
      }

   }

   public boolean attackEntityAsMob(Entity entityIn) {
      float f = (float)this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
      int i = 0;
      if (entityIn instanceof EntityLivingBase) {
         f += EnchantmentHelper.getModifierForCreature(this.getHeldItemMainhand(), ((EntityLivingBase)entityIn).getCreatureAttribute());
         i += EnchantmentHelper.getKnockbackModifier(this);
      }

      boolean flag = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), f);
      if (flag) {
         if (i > 0 && entityIn instanceof EntityLivingBase) {
            ((EntityLivingBase)entityIn).knockBack(this, (float)i * 0.5F, (double)MathHelper.sin(this.rotationYaw * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(this.rotationYaw * ((float)Math.PI / 180F))));
            this.motionX *= 0.6;
            this.motionZ *= 0.6;
         }

         int j = EnchantmentHelper.getFireAspectModifier(this);
         if (j > 0) {
            entityIn.setFire(j * 4);
         }

         if (entityIn instanceof EntityPlayer) {
            EntityPlayer entityplayer = (EntityPlayer)entityIn;
            ItemStack itemstack = this.getHeldItemMainhand();
            ItemStack itemstack1 = entityplayer.isHandActive() ? entityplayer.getActiveItemStack() : ItemStack.EMPTY;
            if (!itemstack.isEmpty() && !itemstack1.isEmpty() && itemstack.getItem() instanceof ItemAxe && itemstack1.getItem() == Items.SHIELD) {
               float f1 = 0.25F + (float)EnchantmentHelper.getEfficiencyModifier(this) * 0.05F;
               if (this.rand.nextFloat() < f1) {
                  entityplayer.getCooldownTracker().setCooldown(Items.SHIELD, 100);
                  this.world.setEntityState(entityplayer, (byte)30);
               }
            }

            if (((IWerewolfCapability)((EntityPlayer)entityIn).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).isWerewolf() && this.world.getDifficulty() == EnumDifficulty.HARD) {
               ((EntityPlayer)entityIn).addPotionEffect(new PotionEffect(HMPotions.WOLFSBANE, 200, 0, false, true));
            }
         } else if (entityIn instanceof EntityWere && this.world.getDifficulty() == EnumDifficulty.HARD) {
            ((EntityWere)entityIn).addPotionEffect(new PotionEffect(HMPotions.WOLFSBANE, 200, 0, false, true));
         }

         this.applyEnchantments(this, entityIn);
      }

      return flag;
   }

   public boolean getCanSpawnHere() {
      BlockPos blockpos = new BlockPos(this.posX, (double)Math.round(this.posY), this.posZ);
      return this.world.getDifficulty() != EnumDifficulty.PEACEFUL && (this.posY > (double)60.0F || this.world.canSeeSky(blockpos)) && super.getCanSpawnHere();
   }

   protected boolean canDropLoot() {
      return true;
   }

   protected boolean canDespawn() {
      return this.ticksExisted > 5000 && !this.getPersist();
   }

   protected void setEquipmentBasedOnDifficulty(DifficultyInstance difficulty) {
      super.setEquipmentBasedOnDifficulty(difficulty);
      this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
   }

   @Nullable
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData livingdata) {
      livingdata = super.onInitialSpawn(difficulty, livingdata);
      if ((Integer)this.dataManager.get(HUNTER_TYPE) == 0) {
         this.tasks.addTask(4, this.aiAttackOnCollide);
         this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(HMItems.silverSword));
         Random rand = new Random();
         if (rand.nextBoolean()) {
            this.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, new ItemStack(HMItems.moonstone));
         }
      } else {
         this.tasks.addTask(4, this.aiArrowAttack);
         this.setEquipmentBasedOnDifficulty(difficulty);
         this.setEnchantmentBasedOnDifficulty(difficulty);
      }

      this.setCanPickUpLoot(this.rand.nextFloat() < 0.55F * difficulty.getClampedAdditionalDifficulty());
      return livingdata;
   }

   public void setCombatTask() {
      if (this.world != null && !this.world.isRemote) {
         this.tasks.removeTask(this.aiAttackOnCollide);
         this.tasks.removeTask(this.aiArrowAttack);
         ItemStack itemstack = this.getHeldItemMainhand();
         if (!itemstack.isEmpty() && itemstack.getItem() == Items.BOW) {
            int i = 20;
            if (this.world.getDifficulty() != EnumDifficulty.HARD) {
               i = 40;
            }

            this.aiArrowAttack.setAttackCooldown(i);
            this.tasks.addTask(4, this.aiArrowAttack);
         } else {
            this.tasks.addTask(4, this.aiAttackOnCollide);
         }
      }

   }

   public void setPersistTask() {
      if (this.world != null && !this.world.isRemote) {
         this.tasks.removeTask(this.aiMoveAroundVillage);
         this.tasks.removeTask(this.aiMoveAroundLodge);
         this.tasks.removeTask(this.aiMoveToLodge);
         if (this.getPersist()) {
            this.tasks.addTask(1, this.aiMoveAroundVillage);
            this.tasks.addTask(2, this.aiMoveAroundLodge);
            this.tasks.addTask(3, this.aiMoveToLodge);
         }
      }

   }

   public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
      EntityArrow entityarrow = this.getArrow(distanceFactor);
      if (target instanceof EntityPlayer && ((IWerewolfCapability)((EntityPlayer)target).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).isWerewolf()) {
         entityarrow.setDamage(entityarrow.getDamage() + (double)2.0F);
      }

      double d0 = target.posX - this.posX;
      double d1 = target.getEntityBoundingBox().minY + (double)(target.height / 3.0F) - entityarrow.posY;
      double d2 = target.posZ - this.posZ;
      double d3 = (double)MathHelper.sqrt(d0 * d0 + d2 * d2);
      entityarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.world.getDifficulty().getDifficultyId() * 4));
      this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
      this.world.spawnEntity(entityarrow);
   }

   protected EntityArrow getArrow(float p_190726_1_) {
      EntityTippedArrow entitytippedarrow = new EntityTippedArrow(this.world, this);
      entitytippedarrow.setEnchantmentEffectsFromEntity(this, p_190726_1_);
      if (this.world.getDifficulty() == EnumDifficulty.HARD) {
         entitytippedarrow.addEffect(new PotionEffect(HMPotions.WOLFSBANE, 200));
      }

      return entitytippedarrow;
   }

   protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
      if (!this.getHeldItemOffhand().isEmpty() && this.getHeldItemOffhand().getItem() == HMItems.moonstone) {
         this.dropItem(HMItems.moonstone, 1);
      }

      Random rand = new Random();
      if (rand.nextInt(15) < lootingModifier) {
         this.entityDropItem(PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION), PotionTypes.HEALING), 0.0F);
      }

   }

   public void setSwingingArms(boolean swingingArms) {
   }

   public void setPersist(boolean persist) {
      this.dataManager.set(PERSIST, persist);
   }

   public boolean getPersist() {
      return (Boolean)this.dataManager.get(PERSIST);
   }

   public void setSpawn(BlockPos spawn) {
      this.dataManager.set(SPAWN, spawn);
   }

   public BlockPos getSpawn() {
      return (BlockPos)this.dataManager.get(SPAWN);
   }

   public double distanceFromSpawn() {
      return this.getPosition().distanceSq(this.getSpawn());
   }

   static {
      HUNTER_TYPE = EntityDataManager.createKey(EntityHunter.class, DataSerializers.VARINT);
      PERSIST = EntityDataManager.createKey(EntityHunter.class, DataSerializers.BOOLEAN);
      SPAWN = EntityDataManager.createKey(EntityHunter.class, DataSerializers.BLOCK_POS);
   }
}
