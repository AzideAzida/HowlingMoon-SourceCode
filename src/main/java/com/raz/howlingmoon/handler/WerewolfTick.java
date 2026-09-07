package com.raz.howlingmoon.handler;

import com.google.common.collect.Sets;
import com.raz.howlingmoon.HMPotions;
import com.raz.howlingmoon.HMSounds;
import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.WereList;
import com.raz.howlingmoon.dimension.HMTeleporter;
import com.raz.howlingmoon.entities.EntityCarry;
import com.raz.howlingmoon.entities.EntityStun;
import com.raz.howlingmoon.packets.ClientClimbMessage;
import com.raz.howlingmoon.packets.DismountEntity;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.ResetFallMessage;
import com.raz.howlingmoon.packets.StunEntity;
import com.raz.howlingmoon.packets.SyncInfectedMessage;
import com.raz.howlingmoon.packets.SyncSprintKeyMessage;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;

public class WerewolfTick {
   private static Set climbableBlocks;
   private static Set climbableBlocks2;
   private static Set climbableBlocks3;
   private static Set climbableBlocks4;
   private static Set climbableBlocks5;

   @SubscribeEvent
   public void playerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.START) {
         EntityPlayer player = event.player;
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed() && wolf.getModel() != 1 && wolf.getAbilityTreeAbility(WereList.CLIMB.getKey()) && wolf.getClimb()) {
            if (this.climbingHold(player) && !player.onGround) {
               if (player.motionY < -0.6) {
                  if (player.getTotalArmorValue() < 1) {
                     player.motionY *= 0.85;
                  } else {
                     player.motionY *= 0.7;
                  }
               } else if (player.motionY < (double)0.0F) {
                  player.motionY = (double)0.0F;
               }

               player.fallDistance = 0.0F;
            } else if (player.world.isRemote && !this.climbingHold(player) && this.climbAllowed(player)) {
               if ((wolf.getSprintClimb() == 4 || wolf.getSprintClimb() == 5 && !player.onGround) && wolf.isSprintKey()) {
                  if (player.motionY < -0.6) {
                     if (player.getTotalArmorValue() < 1) {
                        player.motionY *= 0.85;
                     } else {
                        player.motionY *= 0.7;
                     }
                  }

                  player.setPosition(player.prevPosX, player.posY, player.prevPosZ);
                  if (player.moveForward != 0.0F) {
                     if (player.moveForward > 0.0F) {
                        if (player.getTotalArmorValue() < 1) {
                           player.motionY = this.getClimbSpeed(wolf);
                        } else {
                           player.motionY = this.getClimbSpeed(wolf) / (double)2.0F;
                        }
                     } else {
                        player.moveForward = 0.0F;
                        if (player.getTotalArmorValue() < 1) {
                           player.motionY = -this.getClimbSpeed(wolf);
                        } else {
                           player.motionY = -this.getClimbSpeed(wolf) / (double)2.0F;
                        }
                     }
                  } else if (player.motionY < (double)0.0F) {
                     player.motionY = (double)0.0F;
                  }

                  player.fallDistance = 0.0F;
                  PacketDispatcher.sendToServer(new ResetFallMessage(player));
               } else if (player.collidedHorizontally && wolf.getSprintClimb() != 4) {
                  if (player.motionY < -0.6) {
                     if (player.getTotalArmorValue() < 1) {
                        player.motionY *= 0.85;
                     } else {
                        player.motionY *= 0.7;
                     }
                  } else if (player.getTotalArmorValue() < 1) {
                     player.motionY = this.getClimbSpeed(wolf);
                  } else {
                     player.motionY = this.getClimbSpeed(wolf) / (double)2.0F;
                  }

                  player.fallDistance = 0.0F;
                  PacketDispatcher.sendToServer(new ResetFallMessage(player));
               }
            }
         }

         if (!event.player.world.isRemote) {
            if (event.player.dimension == ConfigHandler.dimID && (event.player.posY < (double)55.0F || !wolf.isWerewolf())) {
               HMTeleporter.returnFromDimension((EntityPlayerMP)event.player);
            }

            if (wolf.isTransformed() && wolf.getModel() != 1 && wolf.getAbilityTreeAbility(WereList.CLIMB.getKey()) && this.canClimb(player, (int)Math.floor((double)(wolf.getLevel() / 5))) != wolf.getClimb()) {
               wolf.setClimb(!wolf.getClimb());
               PacketDispatcher.sendTo(new ClientClimbMessage(player), (EntityPlayerMP)player);
            }

            if (!player.world.isDaytime()) {
               if (player.world.getCurrentMoonPhaseFactor() == 1.0F) {
                  if (wolf.isWerewolf()) {
                     if (!wolf.isTransformed()) {
                        wolf.setTransformed(true, true, event.side, player);
                        player.sendMessage(new TextComponentTranslation("werewolf.message.fullmoon", new Object[0]));
                        if (event.player.dimension == ConfigHandler.dimID) {
                           player.sendMessage(new TextComponentTranslation("guide.message.welcome" + wolf.getQuestsDone(), new Object[0]));
                        }
                     }
                  } else if (wolf.getInfected() == 2) {
                     wolf.setWerewolf(true, player);
                     wolf.setTransformed(true, true, event.side, player);
                     player.sendMessage(new TextComponentTranslation("werewolf.message.fullmoon", new Object[0]));
                  }
               } else if (wolf.isWerewolf() && !wolf.isTransformed() && wolf.getQuestsDone() > 7 && wolf.getInclinationType() == -1) {
                  wolf.setTransformed(true, true, event.side, player);
                  player.sendMessage(new TextComponentTranslation("werewolf.message.night", new Object[0]));
               }
            } else if (wolf.getMoonTransformation()) {
               if (wolf.isTransformed()) {
                  wolf.setTransformed(false, true, event.side, player);
               }
            } else if (wolf.getInfected() == 1) {
               wolf.setInfected(2);
               PacketDispatcher.sendTo(new SyncInfectedMessage(player), (EntityPlayerMP)player);
            }

            if (wolf.isTransformed()) {
               if (!wolf.getAbilityTreeAbility(WereList.PAW.getKey()) && !this.emptyPaws(player)) {
                  player.dropItem(true);
                  if (player.getHeldItemOffhand() != null) {
                     ForgeHooks.onPlayerTossEvent(player, player.inventory.decrStackSize(player.inventory.getSizeInventory() - 1, player.getHeldItemOffhand().getCount()), true);
                  }
               }

               if (!player.isCreative() && (!wolf.getAbilityTreeAbility(WereList.ARMOR.getKey()) || wolf.getModel() > 0 || wolf.getInclinationType() < 0 && wolf.getQuestsDone() > 7)) {
                  if (!player.getItemStackFromSlot(EntityEquipmentSlot.HEAD).isEmpty()) {
                     ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
                     int slot = this.getFirstNonPawEmptyStack(player, wolf);
                     if (wolf.getAbilityTreeAbility(WereList.ARMOR.getKey()) && slot != -1) {
                        player.inventory.setInventorySlotContents(slot, player.inventory.removeStackFromSlot(player.inventory.getSizeInventory() - 2));
                     } else if (stack.getItem().onDroppedByPlayer(stack, player)) {
                        ForgeHooks.onPlayerTossEvent(player, player.inventory.decrStackSize(player.inventory.getSizeInventory() - 2, 1), true);
                     }
                  }

                  if (!player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty()) {
                     ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
                     int slot = this.getFirstNonPawEmptyStack(player, wolf);
                     if (wolf.getAbilityTreeAbility(WereList.ARMOR.getKey()) && slot != -1) {
                        player.inventory.setInventorySlotContents(slot, player.inventory.removeStackFromSlot(player.inventory.getSizeInventory() - 3));
                     } else if (stack.getItem().onDroppedByPlayer(stack, player)) {
                        ForgeHooks.onPlayerTossEvent(player, player.inventory.decrStackSize(player.inventory.getSizeInventory() - 3, 1), true);
                     }
                  }

                  if (!player.getItemStackFromSlot(EntityEquipmentSlot.LEGS).isEmpty()) {
                     ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.LEGS);
                     int slot = this.getFirstNonPawEmptyStack(player, wolf);
                     if (wolf.getAbilityTreeAbility(WereList.ARMOR.getKey()) && slot != -1) {
                        player.inventory.setInventorySlotContents(slot, player.inventory.removeStackFromSlot(player.inventory.getSizeInventory() - 4));
                     } else if (stack.getItem().onDroppedByPlayer(stack, player)) {
                        ForgeHooks.onPlayerTossEvent(player, player.inventory.decrStackSize(player.inventory.getSizeInventory() - 4, 1), true);
                     }
                  }

                  if (!player.getItemStackFromSlot(EntityEquipmentSlot.FEET).isEmpty()) {
                     ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.FEET);
                     int slot = this.getFirstNonPawEmptyStack(player, wolf);
                     if (wolf.getAbilityTreeAbility(WereList.ARMOR.getKey()) && slot != -1) {
                        player.inventory.setInventorySlotContents(slot, player.inventory.removeStackFromSlot(player.inventory.getSizeInventory() - 5));
                     } else if (stack.getItem().onDroppedByPlayer(stack, player)) {
                        ForgeHooks.onPlayerTossEvent(player, player.inventory.decrStackSize(player.inventory.getSizeInventory() - 5, 1), true);
                     }
                  }
               }

               int resist = wolf.getAttributeTreeAbility(WereList.RESISTANCE.getKey());
               if (resist > 0) {
                  switch (resist) {
                     case 5:
                        if (player.isPotionActive(MobEffects.WITHER)) {
                           player.removePotionEffect(MobEffects.WITHER);
                        }
                     case 4:
                        if (player.isPotionActive(MobEffects.MINING_FATIGUE)) {
                           player.removePotionEffect(MobEffects.MINING_FATIGUE);
                        }
                     case 3:
                        if (player.isPotionActive(MobEffects.SLOWNESS)) {
                           player.removePotionEffect(MobEffects.SLOWNESS);
                        }
                     case 2:
                        if (player.isPotionActive(MobEffects.POISON)) {
                           player.removePotionEffect(MobEffects.POISON);
                        }
                     case 1:
                        if (player.isPotionActive(MobEffects.WEAKNESS)) {
                           player.removePotionEffect(MobEffects.WEAKNESS);
                        }
                  }
               }
            }

            if (wolf.isWerewolf()) {
               wolf.incTick();
               if (wolf.getTick() % 20 == 0) {
                  wolf.deincCDExhil();
                  wolf.deincCDBerserk();
                  if (wolf.isTransformed()) {
                     if (player.dimension == ConfigHandler.dimID) {
                        player.getFoodStats().addStats(1, 4.0F);
                     } else {
                        float hunger = (6.0F - (float)wolf.getAttributeTreeAbility(WereList.HUNGER.getKey())) / 60.0F;
                        hunger *= Math.min((float)wolf.getLevel(), 25.0F);
                        if (wolf.getModel() == 2) {
                           hunger *= 2.0F;
                        }

                        player.addExhaustion(hunger);
                     }

                     if (!player.isPotionActive(HMPotions.SILVERPOISON)) {
                        int regen = wolf.getAttributeTreeAbility(WereList.REGENERATION.getKey());
                        if ((double)wolf.getTick() > (double)299.0F * Math.pow((double)0.5F, (double)regen)) {
                           wolf.resetTick();
                           player.heal(1.0F);
                        }
                     } else {
                        wolf.resetTick();
                     }
                  } else {
                     wolf.resetTick();
                  }
               }

               if (wolf.isTransformed() && player.isSprinting() && wolf.getAbilityTreeAbility(WereList.RAM.getKey()) && (wolf.getSprintRam() == 2 || wolf.getSprintRam() == 1 && wolf.isSprintKey())) {
                  int range = 1;
                  List<EntityLivingBase> entities = player.world.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(player.posX - (double)range, player.posY - (double)range, player.posZ - (double)range, player.posX + (double)range, player.posY + (double)range, player.posZ + (double)range));

                  for(int i = 0; i < entities.size(); ++i) {
                     EntityLivingBase entity = (EntityLivingBase)entities.get(i);
                     if (!entity.isRiding()) {
                        if (!(entity instanceof EntityPlayer)) {
                           double d1 = player.posX - entity.posX;

                           double d0;
                           for(d0 = player.posZ - entity.posZ; d1 * d1 + d0 * d0 < 1.0E-4; d0 = (Math.random() - Math.random()) * 0.01) {
                              d1 = (Math.random() - Math.random()) * 0.01;
                           }

                           EntityStun stun = new EntityStun(player.world);
                           stun.changeSize(entity.width, entity.height);
                           stun.setLocationAndAngles(entity.posX, entity.posY + (double)0.5F, entity.posZ, 0.0F, 0.0F);
                           player.world.spawnEntity(stun);
                           PacketDispatcher.sendTo(new StunEntity(player, entity, stun), (EntityPlayerMP)player);
                           if (entity.startRiding(stun)) {
                              stun.knockBack(stun, 1.0F, d1, d0);
                           }
                        } else if (entity instanceof EntityPlayer && FMLCommonHandler.instance().getMinecraftServerInstance() != null && FMLCommonHandler.instance().getMinecraftServerInstance().isPVPEnabled() && !((EntityPlayer)entity).equals(player)) {
                           double d1 = player.posX - entity.posX;

                           double d0;
                           for(d0 = player.posZ - entity.posZ; d1 * d1 + d0 * d0 < 1.0E-4; d0 = (Math.random() - Math.random()) * 0.01) {
                              d1 = (Math.random() - Math.random()) * 0.01;
                           }

                           EntityStun stun = new EntityStun(player.world);
                           stun.changeSize(entity.width, entity.height);
                           stun.setLocationAndAngles(entity.posX, entity.posY + (double)0.5F, entity.posZ, 0.0F, 0.0F);
                           player.world.spawnEntity(stun);
                           PacketDispatcher.sendTo(new StunEntity(player, entity, stun), (EntityPlayerMP)player);
                           if (entity.startRiding(stun)) {
                              stun.knockBack(stun, 1.0F, d1, d0);
                           }
                        }
                     }
                  }
               }
            }

            if (!player.getPassengers().isEmpty() && (!this.emptyPaws(player) || !wolf.getAbilityTreeAbility(WereList.LIFT.getKey()) || !wolf.isWerewolf())) {
               for(Entity e : player.getPassengers()) {
                  if (e instanceof EntityCarry) {
                     player.removePassengers();
                     PacketDispatcher.sendTo(new DismountEntity(player), (EntityPlayerMP)player);
                     break;
                  }
               }
            }
         } else {
            if (wolf.isTransformed()) {
               wolf.incTick();
               if (wolf.getTick() > 19) {
                  wolf.deincCDHowl();
                  if (wolf.getAbilityTreeAbility(WereList.SCENTRACKING.getKey()) && wolf.getScentTracking() && !player.isInsideOfMaterial(Material.WATER)) {
                     int range = Math.min(40, wolf.getLevel() * 2);

                     for(Entity e : player.world.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(player.posX - (double)range, player.posY - (double)range, player.posZ - (double)range, player.posX + (double)range, player.posY + (double)range, player.posZ + (double)range))) {
                        int color = wolf.getScentColor(e.getClass());
                        if (e instanceof EntityMob) {
                           int colorParent = wolf.getScentColor(EntityMob.class);
                           if (colorParent != 1) {
                              if (color == 0) {
                                 HowlingMoon.proxy.generateScentParticles(e, colorParent);
                              } else if (color != 1) {
                                 HowlingMoon.proxy.generateScentParticles(e, color);
                              }
                           }
                        } else if (e instanceof EntityAnimal) {
                           int colorParent = wolf.getScentColor(EntityAnimal.class);
                           if (colorParent != 1) {
                              if (color == 0) {
                                 HowlingMoon.proxy.generateScentParticles(e, colorParent);
                              } else if (color != 1) {
                                 HowlingMoon.proxy.generateScentParticles(e, color);
                              }
                           }
                        } else if (e instanceof EntityCreature) {
                           int colorParent = wolf.getScentColor(EntityCreature.class);
                           if (colorParent != 1) {
                              if (color == 0) {
                                 HowlingMoon.proxy.generateScentParticles(e, colorParent);
                              } else if (color != 1) {
                                 HowlingMoon.proxy.generateScentParticles(e, color);
                              }
                           }
                        } else {
                           int colorParent = wolf.getScentColor(EntityLiving.class);
                           if (colorParent != 1) {
                              if (color == 0) {
                                 HowlingMoon.proxy.generateScentParticles(e, colorParent);
                              } else if (color != 1) {
                                 HowlingMoon.proxy.generateScentParticles(e, color);
                              }
                           }
                        }
                     }
                  }

                  wolf.resetTick();
               }
            }

            if (!wolf.isWerewolf() && wolf.getInfected() == 2 && player.world.getCurrentMoonPhaseFactor() == 1.0F) {
               wolf.incTick();
               if (wolf.getTick() > 2400 && !wolf.getDisplayRage()) {
                  wolf.setDisplayRage(true);
                  player.world.playSound(player, player.posX, player.posY, player.posZ, HMSounds.heartbeat_delay, SoundCategory.NEUTRAL, 1.0F, 1.0F);
               }

               if (wolf.getTick() > 2500) {
                  wolf.resetTick();
                  if (wolf.getDisplayRage()) {
                     wolf.setDisplayRage(false);
                  }
               }
            }

            if (Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown()) {
               if (!wolf.isSprintKey()) {
                  wolf.setSprintKey(true);
                  PacketDispatcher.sendToServer(new SyncSprintKeyMessage(player));
               }
            } else if (wolf.isSprintKey()) {
               wolf.setSprintKey(false);
               PacketDispatcher.sendToServer(new SyncSprintKeyMessage(player));
            }
         }
      } else {
         EntityPlayer player = event.player;
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed()) {
            if (wolf.getModel() == 1) {
               this.updateSize(player, 0.6F, wolf.getModelHeight());
            }

            if (wolf.getModel() == 2) {
               if (!player.isSneaking() && !player.isSprinting()) {
                  this.updateSize(player, 0.8F, wolf.getModelHeight());
               } else {
                  this.updateSize(player, 1.2F, 1.8F);
               }
            }
         }
      }

   }

   @SubscribeEvent
   public void werewolfItemPickup(PlayerEvent.ItemPickupEvent event) {
      IWerewolfCapability wolf = (IWerewolfCapability)event.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (wolf.getPawSlot() > -1 && wolf.getPawSlot() < 9 && wolf.isTransformed()) {
         EntityPlayer player = event.player;
         if (player.inventory.getStackInSlot(wolf.getPawSlot()) != null) {
            int slot = this.getFirstNonPawEmptyStack(player, wolf);
            if (slot != -1) {
               player.inventory.setInventorySlotContents(slot, player.inventory.removeStackFromSlot(wolf.getPawSlot()));
            }
         }
      }

   }

   public int getFirstNonPawEmptyStack(EntityPlayer player, IWerewolfCapability wolf) {
      for(int i = 0; i < player.inventory.mainInventory.size(); ++i) {
         if (((ItemStack)player.inventory.mainInventory.get(i)).isEmpty() && wolf.getPawSlot() != i) {
            return i;
         }
      }

      return -1;
   }

   public boolean canClimb(EntityPlayer player, int tier) {
      for(int i = -1; i <= 1; ++i) {
         for(int k = -1; k <= 1; ++k) {
            for(int y = 0; y < 2; ++y) {
               if (Math.abs(i) != Math.abs(k)) {
                  BlockPos blockPos = new BlockPos((int)Math.floor(player.posX) + i, (int)player.posY + y, (int)Math.floor(player.posZ) + k);
                  Block block = player.world.getBlockState(blockPos).getBlock();
                  switch (tier) {
                     case 0:
                        if (climbableBlocks.contains(block)) {
                           return true;
                        }
                        break;
                     case 1:
                        if (climbableBlocks2.contains(block)) {
                           return true;
                        }
                        break;
                     case 2:
                        if (climbableBlocks3.contains(block)) {
                           return true;
                        }
                        break;
                     case 3:
                        if (climbableBlocks4.contains(block)) {
                           return true;
                        }
                        break;
                     case 4:
                        if (climbableBlocks5.contains(block)) {
                           return true;
                        }
                        break;
                     default:
                        if (climbableBlocks5.contains(block)) {
                           return true;
                        }
                  }

                  if ((block.getDefaultState() == Material.WOOD && tier > 0 || block.getDefaultState() == Material.LEAVES) && block.getDefaultState().getBoundingBox(player.world, blockPos) != null) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public double getClimbSpeed(IWerewolfCapability wolf) {
      int speed = wolf.getAttributeTreeAbility(WereList.MOVEMENT.getKey());
      return 0.0588 + (double)speed * 0.02352;
   }

   private boolean emptyPaws(EntityPlayer player) {
      return player.getHeldItemMainhand().isEmpty() && player.getHeldItemOffhand().isEmpty();
   }

   private boolean climbingHold(EntityPlayer player) {
      if (player.isSneaking()) {
         return true;
      } else {
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         return wolf.isSprintKey() && wolf.getSprintClimb() == 3;
      }
   }

   private boolean climbAllowed(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      switch (wolf.getSprintClimb()) {
         case 0:
            return true;
         case 1:
            if (wolf.isSprintKey()) {
               return true;
            }

            return false;
         case 2:
            if (wolf.isSprintKey()) {
               return false;
            }

            return true;
         case 3:
            if (wolf.isSprintKey()) {
               return false;
            }

            return true;
         case 4:
            return true;
         case 5:
            return true;
         default:
            return true;
      }
   }

   protected void updateSize(EntityLivingBase target, float width, float height) {
      if (target instanceof EntityPlayer) {
         ((EntityPlayer)target).eyeHeight = height * 0.9F;
      }

      if (width != target.width || height != target.height) {
         AxisAlignedBB aabb = target.getEntityBoundingBox();
         target.width = width;
         target.height = height;
         target.setEntityBoundingBox(new AxisAlignedBB(target.posX - (double)(width / 2.0F), aabb.minY, target.posZ - (double)(width / 2.0F), target.posX + (double)(width / 2.0F), aabb.minY + (double)height, target.posZ + (double)(width / 2.0F)));
      }

   }

   static {
      climbableBlocks = Sets.newHashSet(new Block[]{Blocks.GRASS, Blocks.DIRT, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM});
      climbableBlocks2 = Sets.newHashSet(new Block[]{Blocks.GRASS, Blocks.DIRT, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM, Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.LOG2, Blocks.WOOL, Blocks.SPONGE});
      climbableBlocks3 = Sets.newHashSet(new Block[]{Blocks.GRASS, Blocks.DIRT, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM, Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.LOG2, Blocks.WOOL, Blocks.SPONGE, Blocks.SLIME_BLOCK, Blocks.SAND, Blocks.GRAVEL, Blocks.HAY_BLOCK, Blocks.LIT_PUMPKIN, Blocks.PUMPKIN, Blocks.MELON_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.RED_MUSHROOM_BLOCK});
      climbableBlocks4 = Sets.newHashSet(new Block[]{Blocks.GRASS, Blocks.DIRT, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM, Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.LOG2, Blocks.WOOL, Blocks.SPONGE, Blocks.SLIME_BLOCK, Blocks.SAND, Blocks.GRAVEL, Blocks.HAY_BLOCK, Blocks.LIT_PUMPKIN, Blocks.PUMPKIN, Blocks.MELON_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.RED_MUSHROOM_BLOCK, Blocks.COBBLESTONE, Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE, Blocks.PRISMARINE});
      climbableBlocks5 = Sets.newHashSet(new Block[]{Blocks.GRASS, Blocks.DIRT, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM, Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.LOG2, Blocks.WOOL, Blocks.SPONGE, Blocks.SLIME_BLOCK, Blocks.SAND, Blocks.GRAVEL, Blocks.HAY_BLOCK, Blocks.LIT_PUMPKIN, Blocks.PUMPKIN, Blocks.MELON_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.RED_MUSHROOM_BLOCK, Blocks.COBBLESTONE, Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE, Blocks.PRISMARINE, Blocks.OBSIDIAN, Blocks.IRON_BARS, Blocks.NETHER_BRICK_FENCE, Blocks.STONEBRICK, Blocks.STONE_SLAB, Blocks.STONE_SLAB2});
   }
}
