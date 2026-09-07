package com.raz.howlingmoon.dimension;

import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.gen.IChunkGenerator;

public class HMWorldProvider extends WorldProvider {
   public IChunkGenerator createChunkGenerator() {
      return new HMChunkGenerator(this.world);
   }

   public boolean canRespawnHere() {
      return false;
   }

   public boolean isSurfaceWorld() {
      return true;
   }

   public float calculateCelestialAngle(long worldTime, float partialTicks) {
      return 0.5F;
   }

   public int getMoonPhase(long worldTime) {
      return 0;
   }

   public String getSaveFolder() {
      return "DIM-HM-FOREST";
   }

   public DimensionType getDimensionType() {
      return HMDimension.testDimensionType;
   }
}
