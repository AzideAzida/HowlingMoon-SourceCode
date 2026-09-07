package com.raz.howlingmoon.ai;

import com.raz.howlingmoon.entities.EntityTameWere;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.entity.ai.EntityAIDoorInteract;
import net.minecraft.world.EnumDifficulty;

public class EntityAIWereBreakDoor extends EntityAIDoorInteract {
   private EntityTameWere theTameable;
   private int breakingTime;
   private int previousBreakProgress = -1;

   public EntityAIWereBreakDoor(EntityTameWere entityIn) {
      super(entityIn);
      this.theTameable = entityIn;
   }

   public boolean shouldExecute() {
      if (!super.shouldExecute()) {
         return false;
      } else if (!this.entity.world.getGameRules().getBoolean("mobGriefing")) {
         return false;
      } else if (!this.theTameable.getBreakDoors()) {
         return false;
      } else {
         BlockDoor blockdoor = this.doorBlock;
         return !BlockDoor.isOpen(this.entity.world, this.doorPosition);
      }
   }

   public void startExecuting() {
      super.startExecuting();
      this.breakingTime = 0;
   }

   public boolean continueExecuting() {
      double d0 = this.entity.getDistanceSq(this.doorPosition);
      if (this.breakingTime <= 240) {
         BlockDoor blockdoor = this.doorBlock;
         if (!BlockDoor.isOpen(this.entity.world, this.doorPosition) && d0 < (double)4.0F) {
            boolean flag = true;
            return flag;
         }
      }

      boolean flag = false;
      return flag;
   }

   public void resetTask() {
      super.resetTask();
      this.entity.world.sendBlockBreakProgress(this.entity.getEntityId(), this.doorPosition, -1);
   }

   public void updateTask() {
      super.updateTask();
      if (this.entity.getRNG().nextInt(20) == 0) {
         this.entity.world.playEvent(1019, this.doorPosition, 0);
      }

      ++this.breakingTime;
      int i = (int)((float)this.breakingTime / 240.0F * 10.0F);
      if (i != this.previousBreakProgress) {
         this.entity.world.sendBlockBreakProgress(this.entity.getEntityId(), this.doorPosition, i);
         this.previousBreakProgress = i;
      }

      if (this.breakingTime == 240 && this.entity.world.getDifficulty() == EnumDifficulty.HARD) {
         this.entity.world.setBlockToAir(this.doorPosition);
         this.entity.world.playEvent(1021, this.doorPosition, 0);
         this.entity.world.playEvent(2001, this.doorPosition, Block.getIdFromBlock(this.doorBlock));
      }

   }
}
