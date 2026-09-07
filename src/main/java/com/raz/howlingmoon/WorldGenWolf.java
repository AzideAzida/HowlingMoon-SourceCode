package com.raz.howlingmoon;

import com.google.common.collect.Lists;
import com.raz.howlingmoon.blocks.HMBlocks;
import com.raz.howlingmoon.handler.ConfigHandler;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenBush;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraftforge.fml.common.IWorldGenerator;

public class WorldGenWolf implements IWorldGenerator {
   private final WorldGenBush gen_wolfsbane;
   private final WorldGenMinable gen_silverOre;
   protected StructureBoundingBox boundingBox;
   private List<Village> villageLodge;

   public WorldGenWolf() {
      this.gen_wolfsbane = new WorldGenBush(HMBlocks.wolfsbane);
      this.gen_silverOre = new WorldGenMinable(HMBlocks.silverOre.getDefaultState(), 4);
      this.villageLodge = Lists.newArrayList();
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
      switch (world.provider.getDimension()) {
         case 0:
            this.runGenerator(this.gen_wolfsbane, world, random, chunkX, chunkZ, 1, 1, 255);
            if (ConfigHandler.spawnSilverOre) {
               this.runGeneratorOre(this.gen_silverOre, world, random, chunkX, chunkZ, 6, 0, 40);
            }

            this.runGeneratorLodge(world, random, chunkX, chunkZ, 1);
         case -1:
         case 1:
         default:
      }
   }

   private void runGenerator(WorldGenerator generator, World world, Random rand, int chunk_X, int chunk_Z, int chancesToSpawn, int minHeight, int maxHeight) {
      if (minHeight >= 0 && maxHeight <= 256 && minHeight <= maxHeight) {
         int heightDiff = maxHeight - minHeight + 1;

         for(int i = 0; i < chancesToSpawn; ++i) {
            int x = chunk_X * 16 + rand.nextInt(16) + 8;
            int z = chunk_Z * 16 + rand.nextInt(16) + 8;
            int y = minHeight + rand.nextInt(heightDiff);
            BlockPos blockPos = new BlockPos(x, y, z);
            generator.generate(world, rand, blockPos);
         }

      } else {
         throw new IllegalArgumentException("Illegal Height Arguments for WorldGenerator");
      }
   }

   private void runGeneratorOre(WorldGenerator generator, World world, Random rand, int chunk_X, int chunk_Z, int chancesToSpawn, int minHeight, int maxHeight) {
      if (minHeight >= 0 && maxHeight <= 256 && minHeight <= maxHeight) {
         int heightDiff = maxHeight - minHeight + 1;

         for(int i = 0; i < chancesToSpawn; ++i) {
            int x = chunk_X * 16 + rand.nextInt(16);
            int z = chunk_Z * 16 + rand.nextInt(16);
            int y = minHeight + rand.nextInt(heightDiff);
            BlockPos blockPos = new BlockPos(x, y, z);
            generator.generate(world, rand, blockPos);
         }

      } else {
         throw new IllegalArgumentException("Illegal Height Arguments for WorldGenerator");
      }
   }

   private void runGeneratorLodge(World world, Random rand, int chunk_X, int chunk_Z, int chancesToSpawn) {
      int x = chunk_X * 16 + 2;
      int z = chunk_Z * 16 + 2;
      int y = 64;
      BlockPos blockPos = new BlockPos(x, y, z);
      y = world.getTopSolidOrLiquidBlock(blockPos).getY();
      blockPos = new BlockPos(x, y, z);
      if (!world.getBlockState(blockPos).getBlock().equals(Blocks.WATER)) {
         BlockPos blockPos2 = new BlockPos(x, y - 1, z);
         if (world.getBlockState(blockPos2).getBlock().equals(Blocks.GRASS) || world.getBlockState(blockPos2).getBlock().equals(Blocks.SAND)) {
            Village village = world.getVillageCollection().getNearestVillage(blockPos, 20);
            if (village != null && !this.villageLodge.contains(village)) {
               new BlockPos(x + 11, y, z + 8);
               this.boundingBox = new StructureBoundingBox(new int[]{x, y - 5, z, x + 22, y + 5, z + 17});
               y = this.getAverageGroundLevel(world, this.boundingBox);
               if (y > 0) {
                  blockPos = new BlockPos(x, y, z);
                  this.villageLodge.add(village);
                  this.spawnHunterLodge(world, blockPos);
               }
            }
         }
      }

   }

   private void spawnHunterLodge(World world, BlockPos pos) {
      if (!world.isRemote) {
         WorldServer worldserver = (WorldServer)world;
         MinecraftServer minecraftserver = world.getMinecraftServer();
         TemplateManager templatemanager = worldserver.getStructureTemplateManager();
         ResourceLocation loc = new ResourceLocation("howlingmoon", "hunter_lodge");
         Template template = templatemanager.getTemplate(minecraftserver, loc);
         if (template != null) {
            IBlockState iblockstate = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, iblockstate, iblockstate, 3);
            PlacementSettings placementsettings = (new PlacementSettings()).setMirror(Mirror.NONE).setRotation(Rotation.NONE).setIgnoreEntities(false).setChunk((ChunkPos)null).setReplacedBlock((Block)null).setIgnoreStructureBlock(false);
            template.addBlocksToWorld(world, pos, placementsettings);
         }
      }

   }

   protected int getAverageGroundLevel(World world, StructureBoundingBox box) {
      int i = 0;
      int j = 0;

      for(int k = box.minZ; k <= box.maxZ; ++k) {
         for(int l = box.minX; l <= box.maxX; ++l) {
            BlockPos blockpos = new BlockPos(l, 64, k);

            for(blockpos = world.getTopSolidOrLiquidBlock(blockpos); blockpos.getY() > world.provider.getAverageGroundLevel() - 1; blockpos = new BlockPos(blockpos.getX(), blockpos.getY() - 1, blockpos.getZ())) {
               if (!(world.getBlockState(blockpos).getBlock() instanceof BlockAir) && !(world.getBlockState(blockpos).getBlock() instanceof BlockLeaves) && !(world.getBlockState(blockpos).getBlock() instanceof BlockLog) && !(world.getBlockState(blockpos).getBlock() instanceof BlockFlower)) {
                  if (world.getBlockState(blockpos).getBlock() instanceof BlockPlanks || world.getBlockState(blockpos).getBlock() instanceof BlockStairs || world.getBlockState(blockpos).getBlock().equals(Blocks.COBBLESTONE)) {
                     return -1;
                  }
                  break;
               }
            }

            i += Math.max(blockpos.getY() + 1, world.provider.getAverageGroundLevel() - 1);
            ++j;
         }
      }

      if (j == 0) {
         return -1;
      } else {
         return i / j;
      }
   }
}
