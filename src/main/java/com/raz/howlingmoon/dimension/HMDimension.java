package com.raz.howlingmoon.dimension;

import com.raz.howlingmoon.handler.ConfigHandler;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;

public class HMDimension {
   public static DimensionType testDimensionType;

   public static void init() {
      registerDimensionTypes();
      registerDimensions();
   }

   private static void registerDimensionTypes() {
      testDimensionType = DimensionType.register("howlingmoon", "_howling", ConfigHandler.dimID, HMWorldProvider.class, false);
   }

   private static void registerDimensions() {
      DimensionManager.registerDimension(ConfigHandler.dimID, testDimensionType);
   }
}
