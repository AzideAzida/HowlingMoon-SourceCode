package com.raz.howlingmoon.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos.PooledMutableBlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityStun extends Entity {
   public float riderHeight;
   public float renderYawOffset;
   public float prevRenderYawOffset;
   public float rotationYawHead;
   public float prevRotationYawHead;
   protected float prevOnGroundSpeedFactor;
   protected float onGroundSpeedFactor;
   protected float movedDistance;
   protected float prevMovedDistance;
   public float moveStrafing;
   public float moveVertical;
   public float moveForward;
   public float randomYawVelocity;
   protected int newPosRotationIncrements;
   protected double interpTargetX;
   protected double interpTargetY;
   protected double interpTargetZ;
   protected double interpTargetYaw;
   protected double interpTargetPitch;
   private boolean potionsNeedUpdate = true;
   private float landMovementFactor;

   public EntityStun(World world) {
      super(world);
      this.setSize(0.6F, 0.1F);
   }

   protected void entityInit() {
   }

   public void changeSize(float width, float height) {
      this.riderHeight = height;
      this.setSize(width, 0.1F);
   }

   public void onUpdate() {
      super.onUpdate();
      this.onLivingUpdate();
      if (!this.isBeingRidden()) {
         if (!this.world.isRemote && this.ticksExisted > 6) {
            this.setDead();
         }
      } else if (this.ticksExisted > 60) {
         this.setDead();
      } else {
         for(Entity entity : this.getPassengers()) {
            if (entity instanceof EntityCreeper && ((EntityCreeper)entity).getCreeperState() != -1) {
               ((EntityCreeper)entity).setCreeperState(-1);
            }

            if (entity instanceof EntityLiving && ((EntityLiving)entity).getAttackTarget() != null) {
               ((EntityLiving)entity).setAttackTarget((EntityLivingBase)null);
            }
         }
      }

      double d0 = this.posX - this.prevPosX;
      double d1 = this.posZ - this.prevPosZ;
      float f1 = (float)(d0 * d0 + d1 * d1);
      float f2 = this.renderYawOffset;
      float f3 = 0.0F;
      this.prevOnGroundSpeedFactor = this.onGroundSpeedFactor;
      float f = 0.0F;
      if (f1 > 0.0025000002F) {
         f = 1.0F;
         f3 = (float)Math.sqrt((double)f1) * 3.0F;
         f2 = (float)MathHelper.atan2(d1, d0) * (180F / (float)Math.PI) - 90.0F;
      }

      if (!this.onGround) {
         f = 0.0F;
      }

      this.onGroundSpeedFactor += (f - this.onGroundSpeedFactor) * 0.3F;
      this.world.profiler.startSection("headTurn");
      f3 = this.updateDistance(f2, f3);
      this.world.profiler.endSection();
      this.world.profiler.startSection("rangeChecks");

      while(this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while(this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      while(this.renderYawOffset - this.prevRenderYawOffset < -180.0F) {
         this.prevRenderYawOffset -= 360.0F;
      }

      while(this.renderYawOffset - this.prevRenderYawOffset >= 180.0F) {
         this.prevRenderYawOffset += 360.0F;
      }

      while(this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while(this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while(this.rotationYawHead - this.prevRotationYawHead < -180.0F) {
         this.prevRotationYawHead -= 360.0F;
      }

      while(this.rotationYawHead - this.prevRotationYawHead >= 180.0F) {
         this.prevRotationYawHead += 360.0F;
      }

      this.world.profiler.endSection();
      this.movedDistance += f3;
   }

   protected float updateDistance(float p_110146_1_, float p_110146_2_) {
      float f = MathHelper.wrapDegrees(p_110146_1_ - this.renderYawOffset);
      this.renderYawOffset += f * 0.3F;
      float f1 = MathHelper.wrapDegrees(this.rotationYaw - this.renderYawOffset);
      boolean flag = f1 < -90.0F || f1 >= 90.0F;
      if (f1 < -75.0F) {
         f1 = -75.0F;
      }

      if (f1 >= 75.0F) {
         f1 = 75.0F;
      }

      this.renderYawOffset = this.rotationYaw - f1;
      if (f1 * f1 > 2500.0F) {
         this.renderYawOffset += f1 * 0.2F;
      }

      if (flag) {
         p_110146_2_ *= -1.0F;
      }

      return p_110146_2_;
   }

   public void onLivingUpdate() {
      if (this.newPosRotationIncrements > 0 && !this.canPassengerSteer()) {
         double d0 = this.posX + (this.interpTargetX - this.posX) / (double)this.newPosRotationIncrements;
         double d1 = this.posY + (this.interpTargetY - this.posY) / (double)this.newPosRotationIncrements;
         double d2 = this.posZ + (this.interpTargetZ - this.posZ) / (double)this.newPosRotationIncrements;
         double d3 = MathHelper.wrapDegrees(this.interpTargetYaw - (double)this.rotationYaw);
         this.rotationYaw = (float)((double)this.rotationYaw + d3 / (double)this.newPosRotationIncrements);
         this.rotationPitch = (float)((double)this.rotationPitch + (this.interpTargetPitch - (double)this.rotationPitch) / (double)this.newPosRotationIncrements);
         --this.newPosRotationIncrements;
         this.setPosition(d0, d1, d2);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      } else if (!this.isServerWorld()) {
         this.motionX *= 0.98;
         this.motionY *= 0.98;
         this.motionZ *= 0.98;
      }

      if (Math.abs(this.motionX) < 0.003) {
         this.motionX = (double)0.0F;
      }

      if (Math.abs(this.motionY) < 0.003) {
         this.motionY = (double)0.0F;
      }

      if (Math.abs(this.motionZ) < 0.003) {
         this.motionZ = (double)0.0F;
      }

      this.world.profiler.startSection("travel");
      this.moveStrafing *= 0.98F;
      this.moveForward *= 0.98F;
      this.randomYawVelocity *= 0.9F;
      this.travel(this.moveStrafing, this.moveVertical, this.moveForward);
      this.world.profiler.endSection();
      this.world.profiler.startSection("push");
      this.world.profiler.endSection();
   }

   public void knockBack(Entity entityIn, float strenght, double xRatio, double zRatio) {
      this.isAirBorne = true;
      float f = MathHelper.sqrt(xRatio * xRatio + zRatio * zRatio);
      this.motionX /= (double)2.0F;
      this.motionZ /= (double)2.0F;
      this.motionX -= xRatio / (double)f * (double)strenght;
      this.motionZ -= zRatio / (double)f * (double)strenght;
      this.motionY /= (double)2.0F;
      this.motionY += (double)strenght;
      if (this.motionY > (double)0.4F) {
         this.motionY = (double)0.4F;
      }

   }

   public double getMountedYOffset() {
      return -0.3;
   }

   public void setDead() {
      super.setDead();
   }

   protected void readEntityFromNBT(NBTTagCompound compound) {
   }

   protected void writeEntityToNBT(NBTTagCompound compound) {
   }

   public boolean isServerWorld() {
      return !this.world.isRemote;
   }

   public void updateRidden() {
      super.updateRidden();
      this.prevOnGroundSpeedFactor = this.onGroundSpeedFactor;
      this.onGroundSpeedFactor = 0.0F;
      this.fallDistance = 0.0F;
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
      this.interpTargetX = x;
      this.interpTargetY = y;
      this.interpTargetZ = z;
      this.interpTargetYaw = (double)yaw;
      this.interpTargetPitch = (double)pitch;
      this.newPosRotationIncrements = posRotationIncrements;
   }

   public void travel(float strafe, float vertical, float forward) {
      if (this.isServerWorld() || this.canPassengerSteer()) {
         if (!this.isInWater()) {
            if (!this.isInLava()) {
               float f6 = 0.91F;
               BlockPos.PooledMutableBlockPos blockpos$pooledmutableblockpos = PooledMutableBlockPos.retain(this.posX, this.getEntityBoundingBox().minY - (double)1.0F, this.posZ);
               if (this.onGround) {
                  f6 = this.world.getBlockState(blockpos$pooledmutableblockpos).getBlock().slipperiness * 0.91F;
               }

               float f7 = 0.16277136F / (f6 * f6 * f6);
               float f8 = this.getAIMoveSpeed() * f7;
               this.moveRelative(strafe, vertical, forward, f8);
               f6 = 0.91F;
               if (this.onGround) {
                  f6 = this.world.getBlockState(blockpos$pooledmutableblockpos.setPos(this.posX, this.getEntityBoundingBox().minY - (double)1.0F, this.posZ)).getBlock().slipperiness * 0.91F;
               }

               this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
               blockpos$pooledmutableblockpos.setPos(this.posX, (double)0.0F, this.posZ);
               if (!this.world.isRemote || this.world.isBlockLoaded(blockpos$pooledmutableblockpos) && this.world.getChunkFromBlockCoords(blockpos$pooledmutableblockpos).isLoaded()) {
                  if (!this.hasNoGravity()) {
                     this.motionY -= 0.08;
                  }
               } else if (this.posY > (double)0.0F) {
                  this.motionY = -0.1;
               } else {
                  this.motionY = (double)0.0F;
               }

               this.motionY *= (double)0.98F;
               this.motionX *= (double)f6;
               this.motionZ *= (double)f6;
               blockpos$pooledmutableblockpos.release();
            } else {
               double d4 = this.posY;
               this.moveRelative(strafe, vertical, forward, 0.02F);
               this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
               this.motionX *= (double)0.5F;
               this.motionY *= (double)0.5F;
               this.motionZ *= (double)0.5F;
               if (!this.hasNoGravity()) {
                  this.motionY -= 0.02;
               }

               if (this.collidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + (double)0.6F - this.posY + d4, this.motionZ)) {
                  this.motionY = (double)0.3F;
               }
            }
         } else {
            double d0 = this.posY;
            float f1 = this.getWaterSlowDown();
            float f2 = 0.02F;
            float f3 = 0.0F;
            if (f3 > 3.0F) {
               f3 = 3.0F;
            }

            if (!this.onGround) {
               f3 *= 0.5F;
            }

            if (f3 > 0.0F) {
               f1 += (0.54600006F - f1) * f3 / 3.0F;
               f2 += (this.getAIMoveSpeed() - f2) * f3 / 3.0F;
            }

            this.moveRelative(strafe, vertical, forward, f2);
            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            this.motionX *= (double)f1;
            this.motionY *= (double)0.8F;
            this.motionZ *= (double)f1;
            if (!this.hasNoGravity()) {
               this.motionY -= 0.02;
            }

            if (this.collidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + (double)0.6F - this.posY + d0, this.motionZ)) {
               this.motionY = (double)0.3F;
            }
         }
      }

   }

   public float getAIMoveSpeed() {
      return this.landMovementFactor;
   }

   protected float getWaterSlowDown() {
      return 0.8F;
   }
}
