package com.raz.howlingmoon.entities;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.ai.EntityAIMoveToSpawn;
import com.raz.howlingmoon.handler.ConfigHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public class EntityWerewolfGuide extends EntityCreature {
   private static final DataParameter<Integer> FUR_COLOR;
   private static final DataParameter<Integer> LEVEL;
   private static final DataParameter<Integer> INCLINATION;
   private static final DataParameter<Integer> MODEL;
   private static final DataParameter<Boolean> PROMOTE;
   private static final DataParameter<BlockPos> SPAWN;
   private long nextKeyTriggerTime = 0L;

   public EntityWerewolfGuide(World worldIn) {
      super(worldIn);
   }

   public EntityWerewolfGuide(World worldIn, int color, int level, int inclination, int model, boolean promote, BlockPos spawn) {
      super(worldIn);
      this.setFurColor(color);
      this.setLevel(level);
      this.setInclination(inclination);
      this.setModel(model);
      this.setPromote(promote);
      this.setSpawn(spawn);
   }

   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(FUR_COLOR, 0);
      this.dataManager.register(LEVEL, 0);
      this.dataManager.register(INCLINATION, 0);
      this.dataManager.register(MODEL, 0);
      this.dataManager.register(PROMOTE, false);
      this.dataManager.register(SPAWN, BlockPos.ORIGIN);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
   }

   protected void initEntityAI() {
      this.tasks.addTask(1, new EntityAIMoveToSpawn(this, 2, (double)0.5F, 81));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(3, new EntityAILookIdle(this));
   }

   public boolean processInteract(EntityPlayer player, EnumHand hand) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (wolf.isWerewolf()) {
         if (wolf.getQuestsDone() == this.getLevel() - 1 && wolf.getQuestsDone() < wolf.getLevel() / 5 * 2) {
            wolf.setQuestsDone(this.getLevel());
            if (!player.world.isRemote) {
               player.sendMessage(new TextComponentTranslation("guide.message.level" + this.getLevel(), new Object[0]));
            }
         }

         if (this.getPromote() && wolf.getInclinationType() != this.getInclination()) {
            wolf.setInclinationType(this.getInclination());
            if (!player.world.isRemote) {
               player.sendMessage(new TextComponentTranslation("guide.message.inclination", new Object[]{wolf.getInclinationTitle()}));
            }
         }

         return true;
      } else {
         return super.processInteract(player, hand);
      }
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      return false;
   }

   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("FurColor", this.getFurColor());
      tagCompound.setInteger("Level", this.getLevel());
      tagCompound.setInteger("Model", this.getModel());
      tagCompound.setInteger("Inclination", this.getInclination());
      tagCompound.setBoolean("Promote", this.getPromote());
      tagCompound.setInteger("XPos", this.getSpawn().getX());
      tagCompound.setInteger("YPos", this.getSpawn().getY());
      tagCompound.setInteger("ZPos", this.getSpawn().getZ());
   }

   public void readEntityFromNBT(NBTTagCompound tagCompound) {
      super.readEntityFromNBT(tagCompound);
      this.setFurColor(tagCompound.getInteger("FurColor"));
      this.setLevel(tagCompound.getInteger("Level"));
      this.setModel(tagCompound.getInteger("Model"));
      this.setInclination(tagCompound.getInteger("Inclination"));
      this.setPromote(tagCompound.getBoolean("Promote"));
      this.setSpawn(new BlockPos(tagCompound.getInteger("XPos"), tagCompound.getInteger("YPos"), tagCompound.getInteger("ZPos")));
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.world.isRemote) {
         if (this.dimension != ConfigHandler.dimID) {
            this.setDead();
         } else if (this.getPosition().distanceSq(this.getSpawn()) > (double)36.0F) {
            this.setLocationAndAngles((double)this.getSpawn().getX(), (double)this.getSpawn().getY() + 0.1, (double)this.getSpawn().getZ(), 180.0F, 0.0F);
         }
      } else if (System.currentTimeMillis() >= this.nextKeyTriggerTime) {
         this.nextKeyTriggerTime = System.currentTimeMillis() + 10000L;
         this.world.checkLightFor(EnumSkyBlock.BLOCK, this.getPosition());
         this.world.checkLightFor(EnumSkyBlock.BLOCK, new BlockPos(this.posX, this.posY, this.posZ - (double)1.0F));
         this.world.checkLightFor(EnumSkyBlock.BLOCK, new BlockPos(this.posX - (double)1.0F, this.posY, this.posZ));
         this.world.checkLightFor(EnumSkyBlock.BLOCK, new BlockPos(this.posX - (double)1.0F, this.posY, this.posZ - (double)1.0F));
      }

   }

   protected boolean canDespawn() {
      return false;
   }

   protected boolean canBeRidden(Entity entityIn) {
      return false;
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

   public void setModel(int model) {
      this.dataManager.set(MODEL, model);
   }

   public int getModel() {
      return (Integer)this.dataManager.get(MODEL);
   }

   public void setInclination(int inclination) {
      this.dataManager.set(INCLINATION, inclination);
   }

   public int getInclination() {
      return (Integer)this.dataManager.get(INCLINATION);
   }

   public void setPromote(boolean promote) {
      this.dataManager.set(PROMOTE, promote);
   }

   public boolean getPromote() {
      return (Boolean)this.dataManager.get(PROMOTE);
   }

   public void setSpawn(BlockPos spawn) {
      this.dataManager.set(SPAWN, spawn);
   }

   public BlockPos getSpawn() {
      return (BlockPos)this.dataManager.get(SPAWN);
   }

   static {
      FUR_COLOR = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
      LEVEL = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
      INCLINATION = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
      MODEL = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.VARINT);
      PROMOTE = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.BOOLEAN);
      SPAWN = EntityDataManager.createKey(EntityWerewolfGuide.class, DataSerializers.BLOCK_POS);
   }
}
