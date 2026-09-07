package com.raz.howlingmoon.handler;

import com.raz.howlingmoon.HMPotions;
import com.raz.howlingmoon.HMSounds;
import com.raz.howlingmoon.IModelRegister;
import com.raz.howlingmoon.blocks.HMBlocks;
import com.raz.howlingmoon.items.HMItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;

import com.azide.howlingmoon.*;

@EventBusSubscriber
public class RegistryHandler {
   @SubscribeEvent
   public static void onItemRegister(RegistryEvent.Register<Item> event) {
      Utilities.registerAll(event.getRegistry(), (IForgeRegistryEntry[])HMItems.ITEMS.toArray(new Item[0]));
   }

   @SubscribeEvent
   public static void onBlockRegister(RegistryEvent.Register<Block> event) {
      Utilities.registerAll(event.getRegistry(), (IForgeRegistryEntry[])HMBlocks.BLOCKS.toArray(new Block[0]));
   }

   @SubscribeEvent
   public static void onSoundRegister(RegistryEvent.Register<SoundEvent> event) {
      event.getRegistry().register(HMSounds.howl);
      event.getRegistry().register(HMSounds.heartbeat_delay);
   }

   @SubscribeEvent
   public static void onModelRegister(ModelRegistryEvent event) {
      for(Item item : HMItems.ITEMS) {
         if (item instanceof IModelRegister) {
            ((IModelRegister)item).registerModels();
         }
      }

      for(Block block : HMBlocks.BLOCKS) {
         if (block instanceof IModelRegister) {
            ((IModelRegister)block).registerModels();
         }
      }

   }

   @SubscribeEvent
   public static void registerPotions(RegistryEvent.Register<Potion> event) {
      HMPotions.register(event.getRegistry());
   }
}
