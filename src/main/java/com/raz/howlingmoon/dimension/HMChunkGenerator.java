package com.raz.howlingmoon.dimension;

import com.google.common.collect.ImmutableList;
import com.raz.howlingmoon.entities.EntityWerewolfGuide;
import com.raz.howlingmoon.entities.EntityWolfGuide;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class HMChunkGenerator implements IChunkGenerator {
   private final World worldObj;
   private Random random;
   private Biome[] biomesForGeneration;
   private NormalTerrainGenerator terraingen = new NormalTerrainGenerator();

   public HMChunkGenerator(World worldObj) {
      this.worldObj = worldObj;
      long seed = worldObj.getSeed();
      this.random = new Random((seed + 516L) * 314L);
      this.terraingen.setup(worldObj, this.random);
   }

   public void populate(int x, int z) {
      int i = x * 16;
      int j = z * 16;
      if (x > -1 && x < 2 && z > -1 && z < 2) {
         i = 0;
         j = 0;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "spawn");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > -1 && x < 2 && z > 1 && z < 4) {
         i = 0;
         j = 32;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "wolf1");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > -1 && x < 2 && z > 3 && z < 6) {
         i = 0;
         j = 64;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "end");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 49 && x < 52 && z > -1 && z < 2) {
         i = 800;
         j = 0;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "spawn");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 49 && x < 52 && z > 1 && z < 4) {
         i = 800;
         j = 32;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "forest_dark");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 49 && x < 52 && z > 3 && z < 6) {
         i = 800;
         j = 64;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "labyrinth");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 49 && x < 52 && z > 5 && z < 8) {
         i = 800;
         j = 96;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "end2");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 99 && x < 102 && z > -1 && z < 2) {
         i = 1600;
         j = 0;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "spawn");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 99 && x < 102 && z > 1 && z < 4) {
         i = 1600;
         j = 32;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "dash1");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 99 && x < 102 && z > 3 && z < 6) {
         i = 1600;
         j = 64;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "dash2");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 99 && x < 102 && z > 5 && z < 8) {
         i = 1600;
         j = 96;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "end3");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 197 && x < 200 && z > 1 && z < 4) {
         i = 3168;
         j = 32;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "start_speed_trial");
         if (x != 198 || z != 2) {
            this.spawnStructure(i, j, loc, x, z);
         }
      } else if (x > 197 && x < 200 && z > 3 && z < 6) {
         i = 3168;
         j = 64;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "wolf_dash1");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 197 && x < 200 && z > 5 && z < 8) {
         i = 3168;
         j = 96;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "wolf_dash2");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 197 && x < 200 && z > 7 && z < 10) {
         i = 3168;
         j = 128;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "wolf_dash_end");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 199 && x < 202 && z > -1 && z < 2) {
         i = 3200;
         j = 0;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "spawn");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 199 && x < 202 && z > 1 && z < 4) {
         i = 3200;
         j = 32;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "start_lava_trial");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 199 && x < 202 && z > 3 && z < 6) {
         i = 3200;
         j = 64;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "lava_pit");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 199 && x < 202 && z > 5 && z < 8) {
         i = 3200;
         j = 96;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "lava_pit_end");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 199 && x < 202 && z > 7 && z < 10) {
         i = 3200;
         j = 128;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "trial_end");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 199 && x < 202 && z > 9 && z < 12) {
         i = 3200;
         j = 160;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "end4");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 201 && x < 204 && z > 1 && z < 4) {
         i = 3232;
         j = 32;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "start_height_trial");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 201 && x < 204 && z > 3 && z < 6) {
         i = 3232;
         j = 64;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "climb_trial");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 201 && x < 204 && z > 5 && z < 8) {
         i = 3232;
         j = 96;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "climb_trial2");
         this.spawnStructure(i, j, loc, x, z);
      } else if (x > 201 && x < 204 && z > 7 && z < 10) {
         i = 3232;
         j = 128;
         ResourceLocation loc = new ResourceLocation("howlingmoon", "climb_end");
         this.spawnStructure(i, j, loc, x, z);
      }

   }

   private void spawnStructure(int i, int j, ResourceLocation loc, int x, int z) {
      WorldServer worldserver = (WorldServer)this.worldObj;
      MinecraftServer minecraftserver = this.worldObj.getMinecraftServer();
      TemplateManager templatemanager = worldserver.getStructureTemplateManager();
      Template template = templatemanager.getTemplate(minecraftserver, loc);
      ChunkPos chunkPos = null;
      if (this.worldObj.getChunkFromBlockCoords(new BlockPos(x, 0, z)) != null) {
         chunkPos = this.worldObj.getChunkFromBlockCoords(new BlockPos(x, 0, z)).getPos();
      }

      if (template != null) {
         BlockPos pos = new BlockPos(i, 61, j);
         IBlockState iblockstate = this.worldObj.getBlockState(pos);
         this.worldObj.notifyBlockUpdate(pos, iblockstate, iblockstate, 3);
         PlacementSettings placementsettings = (new PlacementSettings()).setMirror(Mirror.NONE).setRotation(Rotation.NONE).setIgnoreEntities(false).setChunk(chunkPos).setReplacedBlock((Block)null).setIgnoreStructureBlock(false);
         if (chunkPos != null) {
            template.addBlocksToWorldChunk(this.worldObj, pos, placementsettings);
            if (x == 1 && z == 1) {
               BlockPos guideSpawn = new BlockPos((double)16.0F, (double)64.0F, (double)25.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 1, 0, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 1 && z == 5) {
               BlockPos guideSpawn = new BlockPos((double)16.0F, (double)64.0F, (double)80.0F);
               EntityWolfGuide wolf = new EntityWolfGuide(this.worldObj, 2, 2, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 51 && z == 1) {
               BlockPos guideSpawn = new BlockPos((double)816.0F, (double)64.0F, (double)25.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 3, 0, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 51 && z == 6) {
               BlockPos guideSpawn = new BlockPos((double)816.0F, (double)64.0F, (double)108.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 4, 0, 0, true, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 51 && z == 7) {
               BlockPos guideSpawn = new BlockPos((double)821.0F, (double)64.0F, (double)113.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 0, 4, 1, 0, true, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 50 && z == 7) {
               BlockPos guideSpawn = new BlockPos((double)811.0F, (double)64.0F, (double)113.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 1, 4, -1, 0, true, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 101 && z == 1) {
               BlockPos guideSpawn = new BlockPos((double)1616.0F, (double)64.0F, (double)25.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 5, 0, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 101 && z == 6) {
               BlockPos guideSpawn = new BlockPos((double)1616.0F, (double)64.0F, (double)112.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 6, 0, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 201 && z == 1) {
               BlockPos guideSpawn = new BlockPos((double)3216.0F, (double)64.0F, (double)25.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 7, 0, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            } else if (x == 201 && z == 11) {
               BlockPos guideSpawn = new BlockPos((double)3216.0F, (double)64.0F, (double)176.0F);
               EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 8, 0, 0, false, guideSpawn);
               wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
               wolf.rotationYawHead = wolf.rotationYaw;
               wolf.renderYawOffset = wolf.rotationYaw;
               this.worldObj.spawnEntity(wolf);
            }
         } else {
            System.err.println("Error, could not find Chunk Position. Did not generate structure!");
         }
      }

   }

   public boolean generateStructures(Chunk chunkIn, int x, int z) {
      if (x == 1 && z == 1) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)22.0F, (double)(x * 16 + 3), (double)65.0F, (double)28.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)16.0F, (double)64.0F, (double)25.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 1, 0, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 1 && z == 5) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)(z * 16 - 3), (double)(x * 16 + 3), (double)65.0F, (double)(z * 16 + 3)));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)16.0F, (double)64.0F, (double)80.0F);
            EntityWolfGuide wolf = new EntityWolfGuide(this.worldObj, 2, 2, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 51 && z == 1) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)22.0F, (double)(x * 16 + 3), (double)65.0F, (double)28.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)816.0F, (double)64.0F, (double)25.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 3, 0, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 51 && z == 6) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)105.0F, (double)(x * 16 + 3), (double)65.0F, (double)111.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)816.0F, (double)64.0F, (double)108.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 4, 0, 0, true, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 51 && z == 7) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)818.0F, (double)63.0F, (double)110.0F, (double)824.0F, (double)65.0F, (double)116.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)821.0F, (double)64.0F, (double)113.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 0, 4, 1, 0, true, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 50 && z == 7) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)808.0F, (double)63.0F, (double)110.0F, (double)814.0F, (double)65.0F, (double)116.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)811.0F, (double)64.0F, (double)113.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 1, 4, -1, 0, true, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 101 && z == 1) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)22.0F, (double)(x * 16 + 3), (double)65.0F, (double)28.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)1616.0F, (double)64.0F, (double)25.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 5, 0, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 101 && z == 6) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)109.0F, (double)(x * 16 + 3), (double)65.0F, (double)115.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)1616.0F, (double)64.0F, (double)112.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 6, 0, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 201 && z == 1) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)22.0F, (double)(x * 16 + 3), (double)65.0F, (double)28.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)3216.0F, (double)64.0F, (double)25.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 7, 0, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      } else if (x == 201 && z == 11) {
         List<EntityWerewolfGuide> entities = this.worldObj.getEntitiesWithinAABB(EntityWerewolfGuide.class, new AxisAlignedBB((double)(x * 16 - 3), (double)63.0F, (double)173.0F, (double)(x * 16 + 3), (double)65.0F, (double)179.0F));
         if (entities.isEmpty()) {
            BlockPos guideSpawn = new BlockPos((double)3216.0F, (double)64.0F, (double)176.0F);
            EntityWerewolfGuide wolf = new EntityWerewolfGuide(this.worldObj, 2, 8, 0, 0, false, guideSpawn);
            wolf.setLocationAndAngles((double)guideSpawn.getX(), (double)guideSpawn.getY() + 0.1, (double)guideSpawn.getZ(), 180.0F, 0.0F);
            wolf.rotationYawHead = wolf.rotationYaw;
            wolf.renderYawOffset = wolf.rotationYaw;
            this.worldObj.spawnEntity(wolf);
            return true;
         }
      }

      return false;
   }

   public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {
      return ImmutableList.of();
   }

   public void recreateStructures(Chunk chunkIn, int x, int z) {
   }

   public Chunk generateChunk(int x, int z) {
      ChunkPrimer chunkprimer = new ChunkPrimer();
      Chunk chunk = new Chunk(this.worldObj, chunkprimer, x, z);
      chunk.generateSkylightMap();
      return chunk;
   }

   public BlockPos getNearestStructurePos(World worldIn, String structureName, BlockPos position, boolean findUnexplored) {
      return null;
   }

   public boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {
      return false;
   }
}
