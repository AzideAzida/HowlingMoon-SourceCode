package com.raz.howlingmoon.entities;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityWolfGuide extends EntityWerewolfGuide {
   public EntityWolfGuide(World worldIn) {
      super(worldIn);
   }

   public EntityWolfGuide(World worldIn, int color, int level, int inclination, boolean promote, BlockPos spawn) {
      super(worldIn, color, level, inclination, 1, promote, spawn);
   }
}
