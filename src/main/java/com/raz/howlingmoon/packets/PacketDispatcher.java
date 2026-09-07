package com.raz.howlingmoon.packets;

import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketDispatcher {
   private static byte packetId = 0;
   private static final SimpleNetworkWrapper dispatcher;

   public static final void registerPackets() {
      registerMessage(SyncWereCapsMessage.class);
      registerMessage(TrackingMessage.class);
      registerMessage(SyncExpLevelClient.class);
      registerMessage(SyncQuestsDoneClient.class);
      registerMessage(ClientClimbMessage.class);
      registerMessage(ForceMovement.class);
      registerMessage(LiftEntity2.class);
      registerMessage(SpawnParticle.class);
      registerMessage(StunEntity.class);
      registerMessage(UpdateExpServer.class);
      registerMessage(TryTransformServerMessage.class);
      registerMessage(PlaySoundPacket.class);
      registerMessage(SyncLeapMessage.class);
      registerMessage(ResetFallMessage.class);
      registerMessage(LaunchEntity.class);
      registerMessage(SetEquippedAbilities.class);
      registerMessage(LiftEntity.class);
      registerMessage(SneakJumpToggle.class);
      registerMessage(SprintJumpToggle.class);
      registerMessage(SprintClimbToggle.class);
      registerMessage(BiteEntity.class);
      registerMessage(MaimEntity.class);
      registerMessage(PawSlot.class);
      registerMessage(SyncRamStateMessage.class);
      registerMessage(SummonWolves.class);
      registerMessage(SyncIsWerewolfMessage.class);
      registerMessage(SyncTransformMessage.class);
      registerMessage(SyncNightVisionMessage.class);
      registerMessage(SyncScentTrackingMessage.class);
      registerMessage(SyncWerewolfTextureMessage.class);
      registerMessage(SyncWerewolfModelMessage.class);
      registerMessage(SyncInfectedMessage.class);
      registerMessage(SyncSprintKeyMessage.class);
      registerMessage(DismountEntity.class);
      registerMessage(RestoreEyeHeight.class);
   }

   private static final <T extends AbstractMessage<T> & IMessageHandler<T, IMessage>> void registerMessage(Class<T> clazz) {
      if (AbstractMessage.AbstractClientMessage.class.isAssignableFrom(clazz)) {
         SimpleNetworkWrapper var10000 = dispatcher;
         byte var10003 = packetId;
         packetId = (byte)(var10003 + 1);
         var10000.registerMessage(clazz, clazz, var10003, Side.CLIENT);
      } else if (AbstractMessage.AbstractServerMessage.class.isAssignableFrom(clazz)) {
         SimpleNetworkWrapper var1 = dispatcher;
         byte var3 = packetId;
         packetId = (byte)(var3 + 1);
         var1.registerMessage(clazz, clazz, var3, Side.SERVER);
      } else {
         dispatcher.registerMessage(clazz, clazz, packetId, Side.CLIENT);
         SimpleNetworkWrapper var2 = dispatcher;
         byte var4 = packetId;
         packetId = (byte)(var4 + 1);
         var2.registerMessage(clazz, clazz, var4, Side.SERVER);
      }

   }

   public static final void sendTo(IMessage message, EntityPlayerMP player) {
      dispatcher.sendTo(message, player);
   }

   public static void sendToAll(IMessage message) {
      dispatcher.sendToAll(message);
   }

   public static final void sendToAllAround(IMessage message, NetworkRegistry.TargetPoint point) {
      dispatcher.sendToAllAround(message, point);
   }

   public static final void sendToAllAround(IMessage message, int dimension, double x, double y, double z, double range) {
      sendToAllAround(message, new NetworkRegistry.TargetPoint(dimension, x, y, z, range));
   }

   public static final void sendToAllAround(IMessage message, EntityPlayer player, double range) {
      sendToAllAround(message, player.world.provider.getDimension(), player.posX, player.posY, player.posZ, range);
   }

   public static final void sendToDimension(IMessage message, int dimensionId) {
      dispatcher.sendToDimension(message, dimensionId);
   }

   public static final void sendToServer(IMessage message) {
      dispatcher.sendToServer(message);
   }

   public static final void sendToPlayers(IMessage message, Set<? extends EntityPlayer> players) {
      for(EntityPlayer player : players) {
         dispatcher.sendTo(message, (EntityPlayerMP)player);
      }

   }

   static {
      dispatcher = NetworkRegistry.INSTANCE.newSimpleChannel("howlingmoon");
   }
}
