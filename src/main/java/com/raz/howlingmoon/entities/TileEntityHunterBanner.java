package com.raz.howlingmoon.entities;

import java.util.List;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class TileEntityHunterBanner extends TileEntity implements ITickable {
   private int lodgeRadius = 36;
   private int tickCounter = 0;
   private int numHunters = 0;
   private boolean isGuild = true;

   public TileEntityHunterBanner() {
   }

   public TileEntityHunterBanner(BlockPos pos) {
   }

   public void update() {
      if (!this.getWorld().isRemote && this.isGuild) {
         ++this.tickCounter;
         if (this.tickCounter % 30 == 0) {
            this.updateNumHunters();
         }

         if (this.world.isDaytime() && this.numHunters < 3 && this.world.rand.nextInt(7000) == 0) {
            Vec3d vec3d = this.findRandomSpawnPos(this.getPos(), 2, 4, 2);
            if (vec3d != null) {
               EntityHunter hunter = new EntityHunter(this.world, true, this.getPos());
               hunter.setPosition(vec3d.x, vec3d.y, vec3d.z);
               hunter.onInitialSpawn(this.world.getDifficultyForLocation(new BlockPos(hunter)), (IEntityLivingData)null);
               this.world.spawnEntity(hunter);
               ++this.numHunters;
            }
         }
      }

   }

   private void updateNumHunters() {
      List<EntityHunter> list = this.world.getEntitiesWithinAABB(EntityHunter.class, new AxisAlignedBB((double)(this.getPos().getX() - this.lodgeRadius), (double)(this.getPos().getY() - 2), (double)(this.getPos().getZ() - this.lodgeRadius), (double)(this.getPos().getX() + this.lodgeRadius), (double)(this.getPos().getY() + 8), (double)(this.getPos().getZ() + this.lodgeRadius)));
      this.numHunters = list.size();
   }

   private Vec3d findRandomSpawnPos(BlockPos pos, int x, int y, int z) {
      for(int i = 0; i < 10; ++i) {
         BlockPos blockpos = pos.add(this.world.rand.nextInt(10) - 5, this.world.rand.nextInt(6) - 3, this.world.rand.nextInt(10) - 5);
         if (this.isBlockPosWithinSqLodgeRadius(blockpos) && this.isAreaClearAround(new BlockPos(x, y, z), blockpos)) {
            return new Vec3d((double)blockpos.getX(), (double)blockpos.getY(), (double)blockpos.getZ());
         }
      }

      return null;
   }

   public boolean isBlockPosWithinSqLodgeRadius(BlockPos pos) {
      return this.getPos().distanceSq(pos) < (double)(this.lodgeRadius * this.lodgeRadius);
   }

   private boolean isAreaClearAround(BlockPos blockSize, BlockPos blockLocation) {
      if (!this.world.getBlockState(blockLocation.down()).isTopSolid()) {
         return false;
      } else {
         int i = blockLocation.getX() - blockSize.getX() / 2;
         int j = blockLocation.getZ() - blockSize.getZ() / 2;

         for(int k = i; k < i + blockSize.getX(); ++k) {
            for(int l = blockLocation.getY(); l < blockLocation.getY() + blockSize.getY(); ++l) {
               for(int i1 = j; i1 < j + blockSize.getZ(); ++i1) {
                  if (this.world.getBlockState(new BlockPos(k, l, i1)).isNormalCube()) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      compound.setBoolean("Guild", this.isGuild);
      compound.setInteger("Radius", this.lodgeRadius);
      compound.setInteger("Hunters", this.numHunters);
      return compound;
   }

   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.isGuild = compound.getBoolean("Guild");
      this.lodgeRadius = compound.getInteger("Radius");
      this.numHunters = compound.getInteger("Hunters");
   }

   public int getLodgeRadius() {
      return this.lodgeRadius;
   }

   public int getNumHunters() {
      return this.numHunters;
   }

   public boolean isGuild() {
      return this.isGuild;
   }

   public void setIsGuild(boolean guild) {
      this.isGuild = guild;
   }
}
