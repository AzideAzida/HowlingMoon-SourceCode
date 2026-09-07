package com.raz.howlingmoon;

import com.google.common.collect.Sets;
import com.raz.howlingmoon.blocks.HMBlocks;
import com.raz.howlingmoon.client.FXScent;
import com.raz.howlingmoon.client.FXSparkle;
import com.raz.howlingmoon.client.KeyBindings;
import com.raz.howlingmoon.client.KeyHandler;
import com.raz.howlingmoon.client.ParticleHandler;
import com.raz.howlingmoon.client.RenderHunter;
import com.raz.howlingmoon.client.RenderStun;
import com.raz.howlingmoon.client.RenderWerewolf;
import com.raz.howlingmoon.client.RenderWerewolfGuide;
import com.raz.howlingmoon.client.RenderWolfGuide;
import com.raz.howlingmoon.client.RenderWolfSpirit;
import com.raz.howlingmoon.client.gui.GuiBeastPulse;
import com.raz.howlingmoon.dimension.HMDimension;
import com.raz.howlingmoon.entities.EntityCarry;
import com.raz.howlingmoon.entities.EntityHunter;
import com.raz.howlingmoon.entities.EntityStun;
import com.raz.howlingmoon.entities.EntityWerewolf;
import com.raz.howlingmoon.entities.EntityWerewolfGuide;
import com.raz.howlingmoon.entities.EntityWolfGuide;
import com.raz.howlingmoon.entities.EntityWolfSpirit;
import com.raz.howlingmoon.entities.TileEntityHunterBanner;
import com.raz.howlingmoon.handler.ConfigHandler;
import com.raz.howlingmoon.handler.GuiHandler;
import com.raz.howlingmoon.handler.WerewolfTick;
import com.raz.howlingmoon.items.HMItems;
import com.raz.howlingmoon.packets.PacketDispatcher;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

@Mod(
   modid = "howlingmoon",
   name = "Howling Moon",
   version = "0.9",
   acceptedMinecraftVersions = "[1.12.2]"
)
public class HowlingMoon {
   @Instance("howlingmoon")
   public static HowlingMoon instance;
   @SidedProxy
   public static CommonProxy proxy;
   public static final int GUI = 0;
   public static final int GUISKILL = 1;
   public static final int GUISCENT = 2;
   public static final int GUIBOOK = 3;
   public static final int GUITAME = 4;
   public static final int GUIWMERCHANT = 5;
   public static Set<Item> silverTools = Sets.newHashSet(new Item[0]);

   @EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      proxy.preInit(event);
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      GameRegistry.registerWorldGenerator(new WorldGenWolf(), 5);
      NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());
      OreDictionary.registerOre("oreSilver", new ItemStack(HMBlocks.silverOre));
      OreDictionary.registerOre("ingotSilver", new ItemStack(HMItems.silverIngot));
      BrewingRecipeRegistry.addRecipe(PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM, 1), PotionTypes.AWKWARD), new ItemStack(HMBlocks.wolfsbane, 1), new ItemStack(HMItems.potionWolfsbane));
      GameRegistry.addSmelting(HMBlocks.silverOre, new ItemStack(HMItems.silverIngot), 1.0F);
      proxy.init(event);
   }

   @EventHandler
   public void postInit(FMLPostInitializationEvent event) {
      proxy.postInit(event);

      for(IRecipe irecipe : CraftingManager.REGISTRY) {
         if ((irecipe instanceof ShapelessOreRecipe || irecipe instanceof ShapedOreRecipe) && proxy.hasSilver(irecipe)) {
            silverTools.add(irecipe.getRecipeOutput().getItem());
         }
      }

      Collection<Biome> biomes = ForgeRegistries.BIOMES.getValuesCollection();
      List<Biome> forest = new ArrayList();

      for(Biome b : biomes) {
         if (BiomeDictionary.hasType(b, Type.FOREST)) {
            forest.add(b);
         }
      }

      Biome.SpawnListEntry werewolfSpawn = new Biome.SpawnListEntry(EntityWerewolf.class, 25, 1, 2);
      Biome.SpawnListEntry hunterSpawn = new Biome.SpawnListEntry(EntityHunter.class, 10, 1, 2);
      Biome.SpawnListEntry hunterSpawnDay = new Biome.SpawnListEntry(EntityHunter.class, 1, 1, 3);

      for(Biome b : forest) {
         b.getSpawnableList(EnumCreatureType.MONSTER).add(werewolfSpawn);
         b.getSpawnableList(EnumCreatureType.MONSTER).add(hunterSpawn);
         b.getSpawnableList(EnumCreatureType.CREATURE).add(hunterSpawnDay);
      }

   }

   @EventHandler
   public void serverLoad(FMLServerStartingEvent event) {
      event.registerServerCommand(new WerewolfCommand());
      event.registerServerCommand(new WereLevelCommand());
      event.registerServerCommand(new WereProgressCommand());
   }

   public static class CommonProxy {
      public void registerRenderers() {
      }

      public EntityPlayer getPlayerEntity(MessageContext ctx) {
         return ctx.getServerHandler().player;
      }

      public void preInit(FMLPreInitializationEvent event) {
         MinecraftForge.EVENT_BUS.register(new WereEventHandler());
         MinecraftForge.EVENT_BUS.register(new WerewolfTick());
         MinecraftForge.EVENT_BUS.register(new ConfigHandler());
         this.registerEntities();
         HMDimension.init();
         PacketDispatcher.registerPackets();
      }

      public void init(FMLInitializationEvent event) {
         CapabilityManager.INSTANCE.register(IWerewolfCapability.class, new WerewolfStorage(), WerewolfCapability::new);
      }

      public void postInit(FMLPostInitializationEvent event) {
      }

      public void registerItemRenderer(Item item, int meta, String id) {
      }

      public boolean hasSilver(IRecipe irecipe) {
         for(Ingredient stack : irecipe.getIngredients()) {
            if (stack != null) {
               for(ItemStack item : stack.getMatchingStacks()) {
                  if (OreDictionary.getOres("ingotSilver").contains(item)) {
                     return true;
                  }
               }
            }
         }

         return false;
      }

      public void registerEntities() {
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityWerewolf"), EntityWerewolf.class, "Werewolf", 0, HowlingMoon.instance, 80, 3, true, 14869218, 10420283);
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityHunter"), EntityHunter.class, "Hunter", 1, HowlingMoon.instance, 80, 3, true, 14869218, 10420283);
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityCarry"), EntityCarry.class, "carry", 3, HowlingMoon.instance, 80, 3, true);
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityStun"), EntityStun.class, "stun", 4, HowlingMoon.instance, 80, 3, true);
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityWerewolfGuide"), EntityWerewolfGuide.class, "Werewolf Guide", 5, HowlingMoon.instance, 80, 3, true);
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityWolfGuide"), EntityWolfGuide.class, "Wolf Guide", 6, HowlingMoon.instance, 80, 3, true);
         EntityRegistry.registerModEntity(new ResourceLocation("howlingmoon", "EntityWolfSpirit"), EntityWolfSpirit.class, "Wolf Spirit", 7, HowlingMoon.instance, 80, 3, true);
         GameRegistry.registerTileEntity(TileEntityHunterBanner.class, "howlingmoon:hunter_banner");
      }

      public World getClientWorld() {
         return null;
      }

      public void generateScentParticles(Entity theEntity, int color) {
      }

      public void generateScentParticles(Entity theEntity, float red, float green, float blue) {
      }

      public void generateMoonPearlParticles(double x, double y, double z, float r, float g, float b, float size) {
         this.generateMoonPearlParticles(x, y, z, r, g, b, size, 5);
      }

      public void generateMoonPearlParticles(double x, double y, double z, float r, float g, float b, float size, int maxAge) {
         this.generateMoonPearlParticles(x, y, z, r, g, b, size, 0.0F, 0.0F, 0.0F, maxAge);
      }

      public void generateMoonPearlParticles(double x, double y, double z, float r, float g, float b, float size, float motionx, float motiony, float motionz, int maxAge) {
      }
   }

   public static class ClientProxy extends CommonProxy {
      public void preInit(FMLPreInitializationEvent event) {
         super.preInit(event);
         //CustomWerewolfTextures.setCacheFile(new File(Minecraft.getMinecraft().gameDir, "config/HowlingMoonTextures"));
         MinecraftForge.EVENT_BUS.register(new WerewolfClientEventHandler());
         MinecraftForge.EVENT_BUS.register(new GuiBeastPulse(Minecraft.getMinecraft()));
         RenderingRegistry.registerEntityRenderingHandler(EntityWerewolf.class, new IRenderFactory<EntityWerewolf>() {
            public Render<? super EntityWerewolf> createRenderFor(RenderManager manager) {
               return new RenderWerewolf(manager);
            }
         });
         RenderingRegistry.registerEntityRenderingHandler(EntityHunter.class, new IRenderFactory<EntityHunter>() {
            public Render<? super EntityHunter> createRenderFor(RenderManager manager) {
               return new RenderHunter(manager);
            }
         });
         RenderingRegistry.registerEntityRenderingHandler(EntityStun.class, new IRenderFactory<EntityStun>() {
            public Render<? super EntityStun> createRenderFor(RenderManager manager) {
               return new RenderStun(manager);
            }
         });
         RenderingRegistry.registerEntityRenderingHandler(EntityWerewolfGuide.class, new IRenderFactory<EntityWerewolfGuide>() {
            public Render<? super EntityWerewolfGuide> createRenderFor(RenderManager manager) {
               return new RenderWerewolfGuide(manager);
            }
         });
         RenderingRegistry.registerEntityRenderingHandler(EntityWolfGuide.class, new IRenderFactory<EntityWolfGuide>() {
            public Render<? super EntityWolfGuide> createRenderFor(RenderManager manager) {
               return new RenderWolfGuide(manager);
            }
         });
         RenderingRegistry.registerEntityRenderingHandler(EntityWolfSpirit.class, new IRenderFactory<EntityWolfSpirit>() {
            public Render<? super EntityWolfSpirit> createRenderFor(RenderManager manager) {
               return new RenderWolfSpirit(manager);
            }
         });
      }

      public void init(FMLInitializationEvent event) {
         super.init(event);
         //List<IResourcePack> defaultResourcePacks = (List)ObfuscationReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), new String[]{"defaultResourcePacks", "defaultResourcePacks"});
         //defaultResourcePacks.add(new CustomWerewolfResourcePack());
         MinecraftForge.EVENT_BUS.register(new KeyHandler());
         MinecraftForge.EVENT_BUS.register(ParticleHandler.class);
         ClientRegistry.registerKeyBinding(KeyBindings.menu);
         ClientRegistry.registerKeyBinding(KeyBindings.transform);
         ClientRegistry.registerKeyBinding(KeyBindings.ability1);
         ClientRegistry.registerKeyBinding(KeyBindings.ability2);
      }

      public void postInit(FMLPostInitializationEvent event) {
         super.postInit(event);
      }

      public void registerItemRenderer(Item item, int meta, String id) {
         ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(item.getRegistryName(), id));
      }

      public World getClientWorld() {
         return FMLClientHandler.instance().getClient().world;
      }

      public EntityPlayer getPlayerEntity(MessageContext ctx) {
         return (EntityPlayer)(ctx.side.isClient() ? Minecraft.getMinecraft().player : super.getPlayerEntity(ctx));
      }

      public void generateScentParticles(Entity theEntity, int color) {
         float r = (float)(color >> 16 & 255);
         float g = (float)(color >> 8 & 255);
         float b = (float)(color >> 0 & 255);
         this.generateScentParticles(theEntity, r / 255.0F, g / 255.0F, b / 255.0F);
      }

      public void generateScentParticles(Entity theEntity, float red, float green, float blue) {
         double motionX = theEntity.world.rand.nextGaussian() * 0.02;
         double motionY = theEntity.world.rand.nextGaussian() * 0.02;
         double motionZ = theEntity.world.rand.nextGaussian() * 0.02;
         Particle scent = new FXScent(theEntity.world, theEntity.posX + (double)(theEntity.world.rand.nextFloat() * theEntity.width * 2.0F) - (double)theEntity.width, theEntity.posY + (double)(theEntity.world.rand.nextFloat() * theEntity.height), theEntity.posZ + (double)(theEntity.world.rand.nextFloat() * theEntity.width * 2.0F) - (double)theEntity.width, red, green, blue, motionX, motionY, motionZ);
         Minecraft.getMinecraft().effectRenderer.addEffect(scent);
      }

      public void generateMoonPearlParticles(double x, double y, double z, float r, float g, float b, float size, float motionx, float motiony, float motionz, int maxAge) {
         FXSparkle wisp = new FXSparkle(Minecraft.getMinecraft().world, x, y, z, size, r, g, b, maxAge);
         wisp.setSpeed(motionx, motiony, motionz);
         Minecraft.getMinecraft().effectRenderer.addEffect(wisp);
      }
   }

   public static class ServerProxy extends CommonProxy {
   }
}
