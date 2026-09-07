package com.raz.howlingmoon.dimension;

import com.raz.howlingmoon.handler.ConfigHandler;
import javax.annotation.Nonnull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class HMTeleporter extends Teleporter {
   private final WorldServer worldServer;
   private double x;
   private double y;
   private double z;

   public HMTeleporter(WorldServer world, double x, double y, double z) {
      super(world);
      this.worldServer = world;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public void placeInPortal(@Nonnull Entity entity, float rotationYaw) {
      this.worldServer.getBlockState(new BlockPos((int)this.x, (int)this.y, (int)this.z));
      entity.setPosition(this.x, this.y, this.z);
      entity.motionX = (double)0.0F;
      entity.motionY = (double)0.0F;
      entity.motionZ = (double)0.0F;
   }

   public static void teleportToDimension(EntityPlayer player, int dimension, double x, double y, double z) {
      int oldDimension = player.world.provider.getDimension();
      player.fallDistance = 0.0F;
      EntityPlayerMP entityPlayerMP = (EntityPlayerMP)player;
      MinecraftServer server = ((EntityPlayerMP)player).world.getMinecraftServer();
      WorldServer worldServer = server.getWorld(dimension);
      player.addExperienceLevel(0);
      if (worldServer != null && worldServer.getMinecraftServer() != null) {
         worldServer.getMinecraftServer().getPlayerList().transferPlayerToDimension(entityPlayerMP, dimension, new HMTeleporter(worldServer, x, y, z));
         player.setPositionAndUpdate(x, y + (double)0.1F, z);
      } else {
         throw new IllegalArgumentException("Dimension: " + dimension + " doesn't exist!");
      }
   }

   public static void teleportToHMDimension(EntityPlayer player, int state) {
      int oldDimension = player.world.provider.getDimension();
      player.fallDistance = 0.0F;
      EntityPlayerMP entityPlayerMP = (EntityPlayerMP)player;
      MinecraftServer server = ((EntityPlayerMP)player).world.getMinecraftServer();
      WorldServer worldServer = server.getWorld(ConfigHandler.dimID);
      player.addExperienceLevel(0);
      if (worldServer != null && worldServer.getMinecraftServer() != null) {
         BlockPos spawn = new BlockPos(16, 64, 16);
         switch (state) {
            case 1:
               spawn = new BlockPos(816, 64, 16);
               break;
            case 2:
               spawn = new BlockPos(1616, 64, 16);
               break;
            case 3:
               spawn = new BlockPos(3216, 64, 16);
         }

         double x = (double)spawn.getX();
         double y = (double)spawn.getY();
         double z = (double)spawn.getZ();
         worldServer.getMinecraftServer().getPlayerList().transferPlayerToDimension(entityPlayerMP, ConfigHandler.dimID, new HMTeleporter(worldServer, x, y, z));
         player.setPositionAndUpdate(x, y + (double)0.1F, z);
      } else {
         throw new IllegalArgumentException("Dimension: " + ConfigHandler.dimID + " doesn't exist!");
      }
   }

   public static void returnFromDimension(EntityPlayer player) {
      player.fallDistance = 0.0F;
      player.motionY = (double)0.0F;
      EntityPlayerMP entityPlayerMP = (EntityPlayerMP)player;
      MinecraftServer server = ((EntityPlayerMP)player).world.getMinecraftServer();
      WorldServer worldServer = server.getWorld(0);
      BlockPos spawnPosition = entityPlayerMP.getBedLocation(0);
      player.addExperienceLevel(0);
      double x = (double)worldServer.getSpawnPoint().getX();
      double y = (double)worldServer.getSpawnPoint().getY();
      double z = (double)worldServer.getSpawnPoint().getZ();
      if (spawnPosition != null) {
         BlockPos blockpos1 = EntityPlayer.getBedSpawnLocation(worldServer, spawnPosition, false);
         if (blockpos1 != null) {
            x = (double)blockpos1.getX();
            y = (double)blockpos1.getY();
            z = (double)blockpos1.getZ();
         }
      }

      if (worldServer != null && worldServer.getMinecraftServer() != null) {
         worldServer.getMinecraftServer().getPlayerList().transferPlayerToDimension(entityPlayerMP, 0, new HMTeleporter(worldServer, x, y, z));
         player.setPositionAndUpdate(x + (double)0.5F, y + (double)0.1F, z + (double)0.5F);

         while(!worldServer.getCollisionBoxes(entityPlayerMP, entityPlayerMP.getEntityBoundingBox()).isEmpty() && entityPlayerMP.posY < (double)256.0F) {
            entityPlayerMP.setPosition(entityPlayerMP.posX, entityPlayerMP.posY + (double)1.0F, entityPlayerMP.posZ);
         }

         entityPlayerMP.connection.setPlayerLocation(entityPlayerMP.posX, entityPlayerMP.posY, entityPlayerMP.posZ, entityPlayerMP.rotationYaw, entityPlayerMP.rotationPitch);
      } else {
         throw new IllegalArgumentException("Dimension: 0 doesn't exist!");
      }
   }
}
