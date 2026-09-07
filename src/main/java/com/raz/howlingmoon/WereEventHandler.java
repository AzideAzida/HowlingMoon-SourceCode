package com.raz.howlingmoon;

import com.raz.howlingmoon.ai.EntityAIAvoidWerewolf;
import com.raz.howlingmoon.dimension.HMTeleporter;
import com.raz.howlingmoon.entities.EntityWere;
import com.raz.howlingmoon.entities.EntityWerewolf;
import com.raz.howlingmoon.handler.ConfigHandler;
import com.raz.howlingmoon.items.HMItems;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncExpLevelClient;
import com.raz.howlingmoon.packets.SyncWereCapsMessage;
import com.raz.howlingmoon.packets.TrackingMessage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer.SleepResult;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.CombatRules;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class WereEventHandler {
   public static List<String> transformedPlayers = new ArrayList();
   @CapabilityInject(IWerewolfCapability.class)
   public static final Capability<IWerewolfCapability> WERE_CAP = null;

   @SubscribeEvent
   public void onEntityConstruct(AttachCapabilitiesEvent<Entity> evt) {
      if (evt.getObject() instanceof EntityPlayer) {
         evt.addCapability(new ResourceLocation("howlingmoon", "IWerewolfCapability"), new ICapabilitySerializable<NBTBase>() {
            IWerewolfCapability inst;

            {
               this.inst = (IWerewolfCapability)WereEventHandler.WERE_CAP.getDefaultInstance();
            }

            public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
               return capability == WereEventHandler.WERE_CAP;
            }

            public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
               return (T)(capability == WereEventHandler.WERE_CAP ? WereEventHandler.WERE_CAP.cast(this.inst) : null);
            }

            public NBTBase serializeNBT() {
               return WereEventHandler.WERE_CAP.getStorage().writeNBT(WereEventHandler.WERE_CAP, this.inst, (EnumFacing)null);
            }

            public void deserializeNBT(NBTBase nbt) {
               WereEventHandler.WERE_CAP.getStorage().readNBT(WereEventHandler.WERE_CAP, this.inst, (EnumFacing)null, nbt);
            }
         });
      }

   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.getEntity() instanceof EntityPlayer && !event.getEntity().world.isRemote) {
         PacketDispatcher.sendTo(new SyncWereCapsMessage((EntityPlayer)event.getEntity()), (EntityPlayerMP)event.getEntity());
      } else if (event.getEntity() instanceof EntityAnimal) {
         if (!(event.getEntity() instanceof EntityWolf)) {
            ((EntityAnimal)event.getEntity()).tasks.addTask(3, new EntityAIAvoidWerewolf((EntityCreature)event.getEntity(), EntityWere.class, 6.0F, 1.3, (double)1.5F));
         }
      } else if (event.getEntity() instanceof EntityVillager) {
         ((EntityVillager)event.getEntity()).tasks.addTask(1, new EntityAIAvoidWerewolf((EntityCreature)event.getEntity(), EntityWere.class, 8.0F, 0.6, 0.6));
      }

   }

   @SubscribeEvent
   public void onClonePlayer(PlayerEvent.Clone event) {
      ((IWerewolfCapability)event.getEntityPlayer().getCapability(WERE_CAP, (EnumFacing)null)).copy((IWerewolfCapability)event.getOriginal().getCapability(WERE_CAP, (EnumFacing)null));
   }

   @SubscribeEvent
   public void TrackHandler(PlayerEvent.StartTracking event) {
      if (event.getTarget() instanceof EntityPlayer && !event.getEntityPlayer().world.isRemote && ((IWerewolfCapability)((EntityPlayer)event.getTarget()).getCapability(WERE_CAP, (EnumFacing)null)).isWerewolf()) {
         PacketDispatcher.sendTo(new TrackingMessage((EntityPlayer)event.getTarget()), (EntityPlayerMP)event.getEntityPlayer());
      }

   }

   @SubscribeEvent
   public void jumpHeight(LivingEvent.LivingJumpEvent event) {
      if (event.getEntityLiving() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getEntityLiving();
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed()) {
            double i = (double)wolf.getAttributeTreeAbility(WereList.JUMP.getKey()) / (double)10.0F;
            i += 0.2;
            if (wolf.getModel() == 2) {
               i *= (double)1.5F;
            }

            if (this.wearingArmor(player) && !this.getCalmInclination((EntityPlayer)event.getEntityLiving(), 3)) {
               i *= (double)0.5F;
            }

            EntityLivingBase var10000 = event.getEntityLiving();
            var10000.motionY += i;
            if (player.world.isRemote) {
               if (this.canLeap(player)) {
                  float speed = 1.5F + 0.1F * (float)wolf.getLevel() + 0.1F * (float)wolf.getAttributeTreeAbility(WereList.MOVEMENT.getKey());
                  if (!player.onGround) {
                     speed -= 0.3F;
                  }

                  if (this.wearingArmor(player) && !this.getCalmInclination((EntityPlayer)event.getEntityLiving(), 3)) {
                     speed *= 0.5F;
                  }

                  if (wolf.getLeapState() == 0) {
                     player.motionX = (double)(-MathHelper.sin(player.rotationYaw / 180.0F * (float)Math.PI) * speed);
                     player.motionZ = (double)(MathHelper.cos(player.rotationYaw / 180.0F * (float)Math.PI) * speed);
                  } else {
                     if (player.prevRotationPitch < 0.0F) {
                        player.motionY += (double)(-MathHelper.sin(player.rotationPitch / 180.0F * (float)Math.PI) * speed / 5.0F);
                     }

                     player.motionX = (double)(-MathHelper.sin(player.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(player.rotationPitch / 180.0F * (float)Math.PI) * speed);
                     player.motionZ = (double)(MathHelper.cos(player.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(player.rotationPitch / 180.0F * (float)Math.PI) * speed);
                  }
               }

               wolf.setLeap(false);
            }
         }
      }

   }

   @SubscribeEvent
   public void onLivingFallEvent(LivingFallEvent event) {
      if (event.getEntityLiving() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getEntityLiving();
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed()) {
            float reduceby = 2.0F * (float)Math.pow((double)2.0F, (double)wolf.getAttributeTreeAbility(WereList.FALL.getKey()));
            if (wolf.getModel() == 2) {
               reduceby *= 2.0F;
            }

            event.setDistance(event.getDistance() - reduceby);
         }
      }

   }

   @SubscribeEvent
   public void updateStep(LivingEvent.LivingUpdateEvent event) {
      float wolfsbaneMod = 1.0F;
      if (event.getEntityLiving().isPotionActive(HMPotions.BLEEDING) && event.getEntityLiving().getActivePotionEffect(HMPotions.BLEEDING).getDuration() % 40 == 0) {
         event.getEntityLiving().attackEntityFrom(DamageSource.MAGIC.setDamageIsAbsolute(), 1.0F);
      }

      if (event.getEntityLiving().isPotionActive(HMPotions.WOLFSBANE)) {
         if (event.getEntityLiving() instanceof EntityPlayer) {
            IWerewolfCapability wolfP = (IWerewolfCapability)((EntityPlayer)event.getEntityLiving()).getCapability(WERE_CAP, (EnumFacing)null);
            if (wolfP.isWerewolf()) {
               if (this.getCalmInclination((EntityPlayer)event.getEntityLiving(), 2)) {
                  wolfsbaneMod = 0.8F;
                  if (event.getEntityLiving().getActivePotionEffect(HMPotions.WOLFSBANE).getDuration() % 40 == 0) {
                     event.getEntityLiving().attackEntityFrom(DamageSource.MAGIC.setDamageIsAbsolute(), 1.0F);
                  }
               } else if (this.getSavageInclination((EntityPlayer)event.getEntityLiving(), 3)) {
                  wolfsbaneMod = 0.4F;
                  if (event.getEntityLiving().getActivePotionEffect(HMPotions.WOLFSBANE).getDuration() % 15 == 0) {
                     event.getEntityLiving().attackEntityFrom(DamageSource.MAGIC.setDamageIsAbsolute(), 1.0F);
                  }
               } else {
                  wolfsbaneMod = 0.6F;
                  if (event.getEntityLiving().getActivePotionEffect(HMPotions.WOLFSBANE).getDuration() % 20 == 0) {
                     event.getEntityLiving().attackEntityFrom(DamageSource.MAGIC.setDamageIsAbsolute(), 1.0F);
                  }
               }
            } else {
               event.getEntityLiving().removeActivePotionEffect(HMPotions.WOLFSBANE);
            }
         } else if (event.getEntityLiving() instanceof EntityWerewolf) {
            if (event.getEntityLiving().getActivePotionEffect(HMPotions.WOLFSBANE).getDuration() % 20 == 0) {
               event.getEntityLiving().attackEntityFrom(DamageSource.MAGIC.setDamageIsAbsolute(), 1.0F);
            }
         } else {
            event.getEntityLiving().removeActivePotionEffect(HMPotions.WOLFSBANE);
         }
      }

      if (event.getEntityLiving() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getEntityLiving();
         String s = player.getGameProfile().getName() + ":" + player.world.isRemote;
         IWerewolfCapability wolf = (IWerewolfCapability)((EntityPlayer)event.getEntityLiving()).getCapability(WERE_CAP, (EnumFacing)null);
         if (transformedPlayers.contains(s)) {
            if (wolf.isTransformed()) {
               if ((player.onGround || player.capabilities.isFlying) && (player.moveForward != 0.0F || player.moveStrafing != 0.0F) && !player.isInsideOfMaterial(Material.WATER)) {
                  float additional = 0.004F * (float)wolf.getLevel();
                  additional += 0.01F * (float)wolf.getAttributeTreeAbility(WereList.MOVEMENT.getKey());
                  if (player.isSprinting()) {
                     if (wolf.getModel() == 0) {
                        additional *= 1.5F;
                     } else {
                        additional *= 2.0F;
                     }
                  }

                  if (wolf.getModel() == 1) {
                     additional *= 1.5F;
                  }

                  if (this.wearingArmor(player) && !this.getCalmInclination(player, 3)) {
                     additional *= 0.25F;
                  }

                  additional *= wolfsbaneMod;
                  if (player.moveForward < 0.0F) {
                     player.moveRelative(player.moveStrafing * 0.75F, 0.0F, player.moveForward * 0.5F, additional);
                  } else {
                     player.moveRelative(player.moveStrafing * 0.5F, 0.0F, player.moveForward, additional);
                  }
               }

               if (player.isSneaking()) {
                  player.stepHeight = 0.60001F;
               } else {
                  player.stepHeight = 1.1F;
               }

               if (wolf.getAttributeTreeAbility(WereList.KNOCKRESIST.getKey()) == 0) {
                  if (wolf.getKnockbackResist()) {
                     player.getAttributeMap().removeAttributeModifiers(wolf.getAttributeKBResist());
                     wolf.setKnockbackResist(false);
                  }
               } else if (!wolf.getKnockbackResist()) {
                  player.getAttributeMap().applyAttributeModifiers(wolf.getAttributeKBResist());
                  wolf.setKnockbackResist(true);
               }

               if (wolf.getAbilityTreeAbility(WereList.NIGHTVISION.getKey())) {
                  if (wolf.getNightVision()) {
                     player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 310, 0, false, false));
                  } else if (player.isPotionActive(MobEffects.NIGHT_VISION) && player.getActivePotionEffect(MobEffects.NIGHT_VISION).getDuration() < 311) {
                     player.removePotionEffect(MobEffects.NIGHT_VISION);
                  }
               }
            } else {
               player.stepHeight = 0.6F;
               transformedPlayers.remove(s);
               player.getAttributeMap().removeAttributeModifiers(wolf.getAttributeKBResist());
               wolf.setKnockbackResist(false);
            }
         } else if (wolf.isTransformed()) {
            transformedPlayers.add(s);
            player.stepHeight = 1.1F;
            if (wolf.getAttributeTreeAbility(WereList.KNOCKRESIST.getKey()) > 0) {
               player.getAttributeMap().applyAttributeModifiers(wolf.getAttributeKBResist());
               wolf.setKnockbackResist(true);
            }
         } else if (wolf.isWerewolf() && wolf.getInclinationType() == -1 && wolf.getQuestsDone() > 7 && (player.onGround || player.capabilities.isFlying) && (player.moveForward != 0.0F || player.moveStrafing != 0.0F) && !player.isInsideOfMaterial(Material.WATER)) {
            float additional = 0.004F * (float)wolf.getLevel();
            additional += 0.01F * (float)wolf.getAttributeTreeAbility(WereList.MOVEMENT.getKey());
            if (player.isSprinting()) {
               additional *= 1.5F;
            }

            if (this.wearingArmor(player)) {
               additional *= 0.25F;
            }

            additional *= wolfsbaneMod;
            additional *= 0.25F;
            if (player.moveForward < 0.0F) {
               player.moveRelative(player.moveStrafing * 0.75F, 0.0F, player.moveForward * 0.5F, additional);
            } else {
               player.moveRelative(player.moveStrafing * 0.5F, 0.0F, player.moveForward, additional);
            }
         }
      }

   }

   @SubscribeEvent
   public void mercilessAttack(AttackEntityEvent event) {
      IWerewolfCapability wolf = (IWerewolfCapability)event.getEntityPlayer().getCapability(WERE_CAP, (EnumFacing)null);
      if (wolf.isTransformed() && wolf.getInclinationType() < 0 && wolf.getQuestsDone() > 7) {
         float damage = 4.0F + (float)Math.floor((double)wolf.getLevel() / (double)5.0F);
         damage *= 1.0F + 0.15F * (float)wolf.getAttributeTreeAbility(WereList.STRENGTH.getKey());
         double range = (double)1.5F;
         if (wolf.getModel() == 2) {
            damage *= 1.25F;
            range = (double)3.0F;
         }

         for(EntityLivingBase entitylivingbase : event.getEntityPlayer().world.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(event.getEntityPlayer().posX - range, event.getEntityPlayer().posY - range, event.getEntityPlayer().posZ - range, event.getEntityPlayer().posX + range, event.getEntityPlayer().posY + range, event.getEntityPlayer().posZ + range))) {
            if ((!(entitylivingbase instanceof EntityTameable) || !((EntityTameable)entitylivingbase).isOwner(event.getEntityPlayer())) && entitylivingbase != event.getEntityPlayer() && entitylivingbase != event.getTarget() && !event.getEntityPlayer().isOnSameTeam(entitylivingbase) && event.getEntityPlayer().getDistanceSq(entitylivingbase) < (double)9.0F) {
               entitylivingbase.knockBack(event.getEntityPlayer(), 0.4F, (double)MathHelper.sin(event.getEntityPlayer().rotationYaw * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(event.getEntityPlayer().rotationYaw * ((float)Math.PI / 180F))));
               entitylivingbase.attackEntityFrom(DamageSource.causePlayerDamage(event.getEntityPlayer()), damage);
               if (wolf.getAbilityTreeAbility(WereList.SHRED.getKey())) {
                  entitylivingbase.addPotionEffect(new PotionEffect(HMPotions.BLEEDING, 300, 0, false, true));
               }
            }
         }

         event.getEntityPlayer().world.playSound((EntityPlayer)null, event.getEntityPlayer().posX, event.getEntityPlayer().posY, event.getEntityPlayer().posZ, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, event.getEntityPlayer().getSoundCategory(), 1.0F, 1.0F);
         event.getEntityPlayer().spawnSweepParticles();
      }

   }

   @SubscribeEvent
   public void clawAttack(LivingHurtEvent event) {
      if (event.getEntityLiving() != null) {
         boolean isSilver = false;
         if (event.getSource().getTrueSource() instanceof EntityLivingBase && !((EntityLivingBase)event.getSource().getTrueSource()).getHeldItemMainhand().isEmpty() && HowlingMoon.silverTools.contains(((EntityLivingBase)event.getSource().getTrueSource()).getHeldItemMainhand().getItem())) {
            isSilver = true;
            if (event.getEntityLiving() instanceof EntityPlayer) {
               EntityPlayer player = (EntityPlayer)event.getEntityLiving();
               IWerewolfCapability wolf1 = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
               if (wolf1.isWerewolf()) {
                  if (this.getCalmInclination(player, 2)) {
                     event.setAmount(event.getAmount() * 1.2F);
                     player.addPotionEffect(new PotionEffect(HMPotions.SILVERPOISON, 150, 0, false, true));
                  } else if (this.getSavageInclination(player, 3)) {
                     event.setAmount(event.getAmount() * 2.5F);
                     player.addPotionEffect(new PotionEffect(HMPotions.SILVERPOISON, 400, 0, false, true));
                  } else {
                     event.setAmount(event.getAmount() * 1.75F);
                     player.addPotionEffect(new PotionEffect(HMPotions.SILVERPOISON, 300, 0, false, true));
                  }
               }
            } else if (event.getEntityLiving() instanceof EntityWerewolf) {
               event.setAmount(event.getAmount() * 2.5F);
               event.getEntityLiving().addPotionEffect(new PotionEffect(HMPotions.SILVERPOISON, 300, 0, false, true));
            } else if (event.getEntityLiving().isEntityUndead()) {
               event.setAmount(event.getAmount() * 2.0F);
            }
         }

         if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)event.getSource().getTrueSource();
            IWerewolfCapability wolf2 = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
            if (wolf2.isTransformed()) {
               boolean feral = wolf2.getInclinationType() < 0 && wolf2.getQuestsDone() > 7;
               if (!player.getHeldItemMainhand().isEmpty()) {
                  if (!this.getCalmInclination(player, 3)) {
                     if (feral) {
                        event.setAmount(event.getAmount() * 0.25F);
                     } else {
                        event.setAmount(event.getAmount() * 0.6F);
                     }
                  }
               } else {
                  if (wolf2.getAbilityTreeAbility(WereList.SHRED.getKey())) {
                     event.getEntityLiving().addPotionEffect(new PotionEffect(HMPotions.BLEEDING, 300, 0, false, true));
                  }

                  float damage = 4.0F + (float)Math.floor((double)wolf2.getLevel() / (double)5.0F);
                  damage *= 1.0F + 0.15F * (float)wolf2.getAttributeTreeAbility(WereList.STRENGTH.getKey());
                  if (wolf2.getModel() == 2) {
                     damage *= 1.25F;
                  }

                  if (feral) {
                     damage *= 1.25F;
                  }

                  if (wolf2.getInclinationType() < 0 && wolf2.getQuestsDone() > 5) {
                     damage += (float)(wolf2.getBerserkLevel() / 3);
                  }

                  int armorIgnore = wolf2.getAttributeTreeAbility(WereList.REND.getKey()) * 2;
                  int armor = event.getEntityLiving().getTotalArmorValue();
                  if (armor > 0 && (armorIgnore > 0 || feral)) {
                     if (feral && wolf2.getAbilityTreeAbility(WereList.ARMOR.getKey())) {
                        armor /= 2;
                     }

                     armor -= armorIgnore;
                     if (armor < 0) {
                        armor = 0;
                     }

                     event.getSource().setDamageBypassesArmor();
                     damage = CombatRules.getDamageAfterAbsorb(damage, (float)armor, (float)event.getEntityLiving().getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).getAttributeValue());
                  }

                  event.setAmount(damage);
                  int kbAmount = wolf2.getAttributeTreeAbility(WereList.KNOCKBACK.getKey());
                  if (kbAmount > 0) {
                     event.getEntityLiving().knockBack(event.getEntityLiving(), 2.0F * (float)kbAmount, event.getSource().getImmediateSource().posX - event.getEntityLiving().posX, event.getSource().getImmediateSource().posZ - event.getEntityLiving().posZ);
                  }
               }
            }
         }

         if (event.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)event.getEntity();
            IWerewolfCapability wolf3 = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
            if (wolf3.isTransformed()) {
               if (this.wearingArmor(player)) {
                  if (!this.getCalmInclination(player, 3)) {
                     Iterator<ItemStack> armor = player.getArmorInventoryList().iterator();

                     for(int slot = 0; armor.hasNext(); ++slot) {
                        ItemStack piece = (ItemStack)armor.next();
                        if (piece != null) {
                           if (piece.getItem() instanceof ISpecialArmor) {
                              ((ISpecialArmor)piece.getItem()).damageArmor(player, piece, event.getSource(), 2, slot);
                           } else {
                              piece.damageItem(2, player);
                           }
                        }
                     }
                  }
               } else if (!event.getSource().isFireDamage() && !event.getSource().isDamageAbsolute()) {
                  float damage;
                  if (isSilver) {
                     damage = 1.0F - ((float)wolf3.getLevel() * 0.01F + (float)wolf3.getAttributeTreeAbility(WereList.PROTECTION.getKey()) * 0.04F);
                  } else {
                     damage = 1.0F - ((float)wolf3.getLevel() * 0.02F + (float)wolf3.getAttributeTreeAbility(WereList.PROTECTION.getKey()) * 0.08F);
                  }

                  if (damage < 0.1F) {
                     damage = 0.1F;
                  }

                  event.setAmount(event.getAmount() * damage);
               }
            } else if (wolf3.isWerewolf() && wolf3.getInclinationType() < 0 && wolf3.getQuestsDone() > 7 && !event.getSource().isDamageAbsolute() && !event.getSource().isMagicDamage() && !event.getSource().isFireDamage()) {
               float damage;
               if (isSilver) {
                  damage = 1.0F - ((float)wolf3.getLevel() * 0.01F + (float)wolf3.getAttributeTreeAbility(WereList.PROTECTION.getKey()) * 0.04F) / 2.0F;
               } else {
                  damage = 1.0F - ((float)wolf3.getLevel() * 0.02F + (float)wolf3.getAttributeTreeAbility(WereList.PROTECTION.getKey()) * 0.08F) / 2.0F;
               }

               if (damage < 0.2F) {
                  damage = 0.2F;
               }

               event.setAmount(event.getAmount() * damage);
               if (this.wearingArmor(player)) {
                  int armor = event.getEntityLiving().getTotalArmorValue();
                  armor /= 2;
                  event.getSource().setDamageBypassesArmor();
                  event.setAmount(CombatRules.getDamageAfterAbsorb(event.getAmount(), (float)armor, (float)event.getEntityLiving().getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).getAttributeValue()));
               }
            }
         } else if (event.getEntity() instanceof EntityWere) {
            EntityWere wolf = (EntityWere)event.getEntity();
            if (!event.getSource().isFireDamage() && !event.getSource().isDamageAbsolute()) {
               float damage;
               if (isSilver) {
                  damage = 1.0F - (float)wolf.getSavageryLevel() * 0.08F;
               } else {
                  damage = 1.0F - (float)wolf.getSavageryLevel() * 0.16F;
               }

               if (damage < 0.2F) {
                  damage = 0.2F;
               }

               event.setAmount(event.getAmount() * damage);
            }
         }
      }

   }

   @SubscribeEvent
   public void onWerewolfKill(LivingDeathEvent event) {
      if (event.getSource().getImmediateSource() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getSource().getImmediateSource();
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isWerewolf() && wolf.isTransformed()) {
            player.getFoodStats().addStats(1, 2.0F);
            if (event.getEntityLiving().getMaxHealth() > 2.0F) {
               wolf.addExp(Math.max(1, (int)event.getEntityLiving().getMaxHealth() / 10));
               PacketDispatcher.sendTo(new SyncExpLevelClient(player), (EntityPlayerMP)player);
            }

            if (wolf.getInclinationType() < 0 && wolf.getQuestsDone() > 5) {
               wolf.resetCDBerserk();
               wolf.setBerserkLevel(wolf.getBerserkLevel() + 1);
            }
         }
      }

   }

   @SubscribeEvent
   public void onWerewolfLoot(LootingLevelEvent event) {
      if (event.getDamageSource().getImmediateSource() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getDamageSource().getImmediateSource();
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isWerewolf() && wolf.isTransformed() && player.getHeldItemMainhand().isEmpty()) {
            int wereLoot = (int)Math.ceil((double)wolf.getAttributeTreeAbility(WereList.DEXTERITY.getKey()) / (double)2.0F);
            if (event.getLootingLevel() < wereLoot) {
               event.setLootingLevel(wereLoot);
            }
         }
      }

   }

   @SubscribeEvent
   public void onWerewolfStartEat(LivingEntityUseItemEvent.Start event) {
      if (event.getEntityLiving() instanceof EntityPlayer && event.getItem().getItem() instanceof ItemFood) {
         IWerewolfCapability wolf = (IWerewolfCapability)((EntityPlayer)event.getEntityLiving()).getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.getAttributeTreeAbility(WereList.HUNGER.getKey()) < 4) {
            ItemFood itemfood = (ItemFood)event.getItem().getItem();
            if (wolf.isWerewolf() && wolf.isTransformed() && !itemfood.isWolfsFavoriteMeat()) {
               event.setCanceled(true);
            }
         }
      }

   }

   @SubscribeEvent
   public void werewolfBreakBlock(PlayerEvent.BreakSpeed event) {
      if (event.getEntityPlayer().dimension == ConfigHandler.dimID && !event.getEntityPlayer().isCreative()) {
         event.setCanceled(true);
      } else {
         IWerewolfCapability wolf = (IWerewolfCapability)event.getEntityPlayer().getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed()) {
            if (!event.getEntityPlayer().getHeldItemMainhand().isEmpty()) {
               if (!this.getCalmInclination(event.getEntityPlayer(), 3)) {
                  event.setNewSpeed(event.getNewSpeed() * 0.4F);
               }
            } else if (event.getEntityPlayer().getHeldItemMainhand().isEmpty()) {
               event.setNewSpeed(event.getNewSpeed() + event.getNewSpeed() * ((float)wolf.getAttributeTreeAbility(WereList.DEXTERITY.getKey()) / 2.0F));
            }
         }
      }

   }

   @SubscribeEvent
   public void fearTargetEvent(LivingSetAttackTargetEvent event) {
      if (event.getTarget() != null && event.getTarget() instanceof EntityPlayer) {
         IWerewolfCapability wolf = (IWerewolfCapability)((EntityPlayer)event.getTarget()).getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed() && wolf.getInclinationType() < 0 && event.getEntityLiving().getLastAttackedEntity() != event.getTarget()) {
            if (event.getEntityLiving().getLastAttackedEntity() == null && event.getTarget().getLastAttackedEntity() == event.getEntity()) {
               event.getEntityLiving().setLastAttackedEntity(event.getTarget());
            } else if (event.getEntityLiving() instanceof AbstractSkeleton) {
               ((AbstractSkeleton)event.getEntityLiving()).setAttackTarget((EntityLivingBase)null);
            } else if (event.getEntityLiving() instanceof EntityCreeper && wolf.getQuestsDone() > 5) {
               ((EntityCreeper)event.getEntityLiving()).setAttackTarget((EntityLivingBase)null);
            } else if ((event.getEntityLiving() instanceof EntityZombie || event.getEntityLiving() instanceof EntitySpider) && wolf.getQuestsDone() > 7) {
               ((EntityMob)event.getEntityLiving()).setAttackTarget((EntityLivingBase)null);
            }
         }
      }

   }

   @SubscribeEvent
   public void onWereXPPickup(PlayerPickupXpEvent event) {
      IWerewolfCapability wolf = (IWerewolfCapability)event.getEntityPlayer().getCapability(WERE_CAP, (EnumFacing)null);
      if (wolf.isWerewolf() && wolf.getInclinationType() == 0 && wolf.getQuestsDone() > 3) {
         event.getEntityPlayer().addExperience(event.getOrb().getXpValue() / 3);
      }

   }

   @SubscribeEvent
   public void werewolfSleepEvent(PlayerSleepInBedEvent event) {
      if (!event.getEntityPlayer().world.isRemote) {
         IWerewolfCapability wolf = (IWerewolfCapability)event.getEntityPlayer().getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isTransformed() && !ConfigHandler.wolfSleep) {
            event.setResult(SleepResult.OTHER_PROBLEM);
            event.getEntityPlayer().sendMessage(new TextComponentTranslation("werewolf.message.sleep", new Object[0]));
         }
      }

   }

   @SubscribeEvent
   public void werewolfWakeup(PlayerWakeUpEvent event) {
      if (!event.getEntityPlayer().world.isRemote) {
         IWerewolfCapability wolf = (IWerewolfCapability)event.getEntityPlayer().getCapability(WERE_CAP, (EnumFacing)null);
         if (wolf.isWerewolf() && event.getEntityPlayer().inventory.hasItemStack(new ItemStack(HMItems.moonstone)) && event.getEntityPlayer().isPlayerFullyAsleep()) {
            if (wolf.getQuestsDone() < wolf.getLevel() / 5 * 2) {
               event.getEntityPlayer().setSpawnPoint(event.getEntityPlayer().bedLocation, false);
               if (event.getEntityPlayer() instanceof EntityPlayerMP) {
                  EntityPlayerMP player1 = (EntityPlayerMP)event.getEntityPlayer();
                  HMTeleporter.teleportToHMDimension(event.getEntityPlayer(), wolf.getQuestsDone() / 2);
               }
            } else {
               Random rand = new Random();
               if (rand.nextBoolean()) {
                  event.getEntityPlayer().sendMessage(new TextComponentTranslation("werewolf.message.wake", new Object[0]));
               } else {
                  event.getEntityPlayer().sendMessage(new TextComponentTranslation("werewolf.message.wake2", new Object[0]));
               }
            }
         }
      }

   }

   @SubscribeEvent
   public void playerInteractBlock(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntityPlayer().dimension == ConfigHandler.dimID && !event.getEntityPlayer().isCreative()) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public void playerInteractItem(PlayerInteractEvent.RightClickItem event) {
      if (event.getEntityPlayer().dimension == ConfigHandler.dimID && !event.getEntityPlayer().isCreative()) {
         event.setCanceled(true);
      }

   }

   private boolean canLeap(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
      if (wolf.getAbilityTreeAbility(WereList.LEAP.getKey())) {
         if (Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown() && wolf.getSprintJump() > 1) {
            return true;
         } else {
            return player.isSneaking() && wolf.getSneakJump() > 1 ? true : wolf.getLeap();
         }
      } else {
         return false;
      }
   }

   private boolean wearingArmor(EntityPlayer player) {
      Iterator<ItemStack> armor = player.getArmorInventoryList().iterator();

      while(armor.hasNext()) {
         if (!((ItemStack)armor.next()).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private boolean getCalmInclination(EntityPlayer player, int stage) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
      if (wolf.getInclinationType() == 1) {
         if (stage == 1) {
            if (wolf.getQuestsDone() > 3) {
               return true;
            }
         } else if (stage == 2) {
            if (wolf.getQuestsDone() > 5) {
               return true;
            }
         } else if (stage == 3 && wolf.getQuestsDone() > 7) {
            return true;
         }
      }

      return false;
   }

   private boolean getSavageInclination(EntityPlayer player, int stage) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WERE_CAP, (EnumFacing)null);
      if (wolf.getInclinationType() == -1) {
         if (stage == 1) {
            if (wolf.getQuestsDone() > 3) {
               return true;
            }
         } else if (stage == 2) {
            if (wolf.getQuestsDone() > 5) {
               return true;
            }
         } else if (stage == 3 && wolf.getQuestsDone() > 7) {
            return true;
         }
      }

      return false;
   }
}
