package com.raz.howlingmoon;

import com.google.common.base.Predicates;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.raz.howlingmoon.handler.ConfigHandler;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncTransformMessage;
import com.raz.howlingmoon.packets.SyncWereCapsMessage;
import com.raz.howlingmoon.packets.TrackingMessage;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;

public class WerewolfCapability implements IWerewolfCapability {
   private boolean isWerewolf = false;
   private boolean isTransformed = false;
   private boolean isSprintKey = false;
   private int infected = 0;
   private boolean displayRage = false;
   private boolean moonTransformation = false;
   private int tick = 0;
   private int cdExhil = 150;
   private int cdHowl = 30;
   private int cdBerserk = 0;
   private int berserkLevel = 0;
   private int level = 0;
   private int exp = 0;
   private int questsDone = 0;
   private int inclinationType = 0;
   private int usedAttributePoints;
   private int usedAbilityPoints;
   private HashMap<String, Boolean> basicTree = new HashMap<String, Boolean>() {
      {
         for(WereBasic basic : WereList.BASIC) {
            this.put(basic.getKey(), false);
         }

      }
   };
   private HashMap<String, Integer> attributeTree = new HashMap<String, Integer>() {
      {
         for(WereAttribute attribute : WereList.ATTRIBUTES) {
            this.put(attribute.getKey(), 0);
         }

      }
   };
   private HashMap<String, Boolean> abilityTree = new HashMap<String, Boolean>() {
      {
         for(WereAbility ability : WereList.ABILITIES) {
            this.put(ability.getKey(), false);
         }

      }
   };
   private HashMap<Class<? extends Entity>, Integer> scentColors = new HashMap<Class<? extends Entity>, Integer>() {
      {
         Set<ResourceLocation> loc = EntityList.getEntityNameList();
         Set<Class<? extends Entity>> set = Sets.newHashSet();

         for(ResourceLocation l : loc) {
            if (EntityList.getClass(l) != null) {
               set.add(EntityList.getClass(l));
            }
         }

         for(Class entity : Sets.filter(set, Predicates.assignableFrom(EntityLiving.class))) {
            this.put(entity, 0);
         }

         this.put(EntityAnimal.class, -16711936);
         this.put(EntityCreature.class, -256);
         this.put(EntityMob.class, -65536);
         this.put(EntityLiving.class, -16776961);
      }
   };
   private AttributeModifier t2Modifier = new AttributeModifier(UUID.fromString("fc1af77f-2c52-4ba6-b722-7d3097162cf9"), "Tenacity", (double)1.0F, 0);
   private Multimap<String, AttributeModifier> attributes = HashMultimap.create();
   private boolean t2Knockback;
   private boolean climb;
   private boolean nightVision;
   private boolean leap;
   private boolean scentTracking;
   private int sprintClimb;
   private int sneakJump;
   private int sprintJump;
   private int sprintRam;
   private int leapState;
   private int pawSlot;
   private WereAbility abilitySlot1;
   private WereAbility abilitySlot2;
   private int texture;
   private int model;

   public WerewolfCapability() {
      this.attributes.put(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(), this.t2Modifier);
      this.sprintClimb = 0;
      this.sneakJump = 2;
      this.sprintJump = 2;
      this.sprintRam = 1;
      this.leapState = 0;
      this.pawSlot = -1;
      this.texture = 0;
      this.model = 0;
   }

   public void copy(IWerewolfCapability cap) {
      this.isWerewolf = cap.isWerewolf();
      this.isTransformed = false;
      this.infected = cap.getInfected();
      this.level = cap.getLevel();
      this.exp = cap.getExp();
      this.questsDone = cap.getQuestsDone();
      this.inclinationType = cap.getInclinationType();
      this.texture = cap.getTexture();
      this.model = cap.getModel();
      this.abilitySlot1 = cap.getAbilitySlot1();
      this.abilitySlot2 = cap.getAbilitySlot2();
      this.t2Knockback = cap.getKnockbackResist();
      this.basicTree = cap.getBasicTree();
      this.attributeTree = cap.getAttributeTree();
      this.abilityTree = cap.getAbilityTree();
      this.scentColors = cap.getScentTree();
      this.usedAttributePoints = cap.getUsedAttributePoints();
      this.usedAbilityPoints = cap.getUsedAbilityPoints();
      this.pawSlot = cap.getPawSlot();
      this.nightVision = cap.getNightVision();
      this.scentTracking = cap.getScentTracking();
      this.leapState = cap.getLeapState();
      this.sprintClimb = cap.getSprintClimb();
      this.sneakJump = cap.getSneakJump();
      this.sprintJump = cap.getSprintJump();
      this.sprintRam = cap.getSprintRam();
   }

   public boolean isWerewolf() {
      return this.isWerewolf;
   }

   public boolean isTransformed() {
      return this.isTransformed;
   }

   public boolean isSprintKey() {
      return this.isSprintKey;
   }

   public void setSprintKey(boolean isSprintKey) {
      this.isSprintKey = isSprintKey;
   }

   public void setTransformed(boolean isTransformed) {
      this.isTransformed = isTransformed;
   }

   public void setWerewolf(boolean state) {
      this.isWerewolf = state;
      this.basicTree.put("WEREWOLF", state);
      this.basicTree.put("EMPTYPAW", state);
      if (this.level < 1) {
         this.setLevel(1);
      }

   }

   public void setWerewolf(boolean state, EntityPlayer player) {
      if (!player.world.isRemote && this.isWerewolf != state) {
         this.isWerewolf = state;
         this.basicTree.put("WEREWOLF", state);
         this.basicTree.put("EMPTYPAW", state);
         if (state) {
            if (this.level < 1) {
               this.setLevel(1);
            }

            this.infected = 2;
         } else {
            this.setQuestsDone(0);
            this.setInclinationType(0);
            this.resetAttributePoints();
            this.resetAbilityPoints();
            this.setTransformedServer(false, player);
            this.infected = 0;
            this.exp = 0;
            this.level /= 2;
         }

         PacketDispatcher.sendTo(new SyncWereCapsMessage(player), (EntityPlayerMP)player);
      }

   }

   public void tryTransform(EntityPlayer player) {
      if (player.world.isDaytime() || player.world.getCurrentMoonPhaseFactor() != 1.0F && (this.getInclinationType() != -1 || this.getQuestsDone() <= 7)) {
         if (this.isTransformed) {
            int duration = 1200;
            duration -= this.getAttributeTreeAbility(WereList.CLARITY.getKey()) * 400;
            if (duration > 0) {
               player.addExhaustion((float)(duration / 200));
               player.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, duration, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, duration, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, duration, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.HUNGER, duration, 0, false, false));
            }

            this.isTransformed = false;
            PacketDispatcher.sendTo(new SyncTransformMessage(player), (EntityPlayerMP)player);
         } else {
            int duration = 0;
            duration += this.getAttributeTreeAbility(WereList.EXHILARATING.getKey());
            if (duration > 0 && this.getCDExhil() < 1) {
               player.getFoodStats().addStats(1, (float)(duration * 3));
               player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, duration * 400, duration - 1, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.HASTE, duration * 400, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.SPEED, duration * 400, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, duration * 400, 0, false, false));
               this.resetCDExhil();
            }

            this.isTransformed = true;
            PacketDispatcher.sendTo(new SyncTransformMessage(player), (EntityPlayerMP)player);
         }

         Set<? extends EntityPlayer> players = ((WorldServer)player.world).getEntityTracker().getTrackingPlayers(player);
         PacketDispatcher.sendToPlayers(new TrackingMessage(player), players);
      } else {
         player.sendMessage(new TextComponentTranslation("werewolf.message.exitmoon", new Object[0]));
      }

   }

   public void setTransformed(boolean state, boolean ignoreNegative, Side side, EntityPlayer player) {
      boolean temp = this.isTransformed;
      this.isTransformed = state;
      if (state && ignoreNegative) {
         this.moonTransformation = true;
      } else {
         this.moonTransformation = false;
      }

      if (side.isServer()) {
         PacketDispatcher.sendTo(new SyncTransformMessage(player), (EntityPlayerMP)player);
         if (!ignoreNegative && !state && temp) {
            int duration = 1200;
            duration -= this.getAttributeTreeAbility(WereList.CLARITY.getKey()) * 400;
            if (duration > 0) {
               player.addExhaustion((float)(duration / 200));
               player.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, duration, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, duration, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, duration, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.HUNGER, duration, 0, false, false));
            }
         } else if (state && !temp) {
            int duration = 0;
            duration += this.getAttributeTreeAbility(WereList.EXHILARATING.getKey());
            if (duration > 0 && this.getCDExhil() < 1) {
               player.getFoodStats().addStats(1, (float)(duration * 3));
               player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, duration * 400, duration - 1, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.HASTE, duration * 400, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.SPEED, duration * 400, 0, false, false));
               player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, duration * 400, 0, false, false));
               this.resetCDExhil();
            }
         }

         Set<? extends EntityPlayer> players = ((WorldServer)player.world).getEntityTracker().getTrackingPlayers(player);
         PacketDispatcher.sendToPlayers(new TrackingMessage(player), players);
      }

   }

   public void setTransformedServer(boolean state, EntityPlayer player) {
      boolean temp = this.isTransformed;
      this.isTransformed = state;
      PacketDispatcher.sendTo(new SyncTransformMessage(player), (EntityPlayerMP)player);
      if (!state && temp) {
         int duration = 1200;
         duration -= this.getAttributeTreeAbility(WereList.CLARITY.getKey()) * 400;
         if (duration > 0) {
            player.addExhaustion((float)(duration / 200));
            player.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, duration, 0, false, false));
            player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, duration, 0, false, false));
            player.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, duration, 0, false, false));
            player.addPotionEffect(new PotionEffect(MobEffects.HUNGER, duration, 0, false, false));
         }
      } else if (state && !temp) {
         int duration = 0;
         duration += this.getAttributeTreeAbility(WereList.EXHILARATING.getKey());
         if (duration > 0 && this.getCDExhil() < 1) {
            player.getFoodStats().addStats(1, (float)(duration * 3));
            player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, duration * 400, duration - 1, false, false));
            player.addPotionEffect(new PotionEffect(MobEffects.HASTE, duration * 400, 0, false, false));
            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, duration * 400, 0, false, false));
            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, duration * 400, 0, false, false));
            this.resetCDExhil();
         }
      }

      Set<? extends EntityPlayer> players = ((WorldServer)player.world).getEntityTracker().getTrackingPlayers(player);
      PacketDispatcher.sendToPlayers(new TrackingMessage(player), players);
   }

   public HashMap<String, Boolean> getBasicTree() {
      return this.basicTree;
   }

   public void setBasicTree(HashMap array) {
      this.basicTree = array;
   }

   public boolean getBasicTreeAbility(String key) {
      return this.basicTree.get(key) != null ? (Boolean)this.basicTree.get(key) : false;
   }

   public void setBasicTreeAbility(String key, boolean value) {
      this.basicTree.put(key, value);
   }

   public HashMap<String, Integer> getAttributeTree() {
      return this.attributeTree;
   }

   public void setAttributeTree(HashMap array) {
      this.attributeTree = array;
   }

   public int getAttributeTreeAbility(String key) {
      return this.attributeTree.get(key) != null ? (Integer)this.attributeTree.get(key) : 0;
   }

   public void setAttributeTreeAbility(String key, int value) {
      if (value < 0) {
         value = 0;
      }

      this.attributeTree.put(key, value);
      if ((Integer)this.attributeTree.get(key) > WereList.getAttributeFromKey(key).getCap()) {
         this.attributeTree.put(key, WereList.getAttributeFromKey(key).getCap());
      }

   }

   public void addAttributeTreeAbility(WereAttribute ability) {
      String key = ability.getKey();
      if (!this.isAttributeCapped(key) && this.getUsuableAttributePoints() > 0) {
         this.attributeTree.put(key, (Integer)this.attributeTree.get(key) + 1);
         this.setUsedAttributePoints(this.getUsedAttributePoints() + 1);
      }

   }

   public boolean isAttributeCapped(String key) {
      return (Integer)this.attributeTree.get(key) >= WereList.getAttributeFromKey(key).getCap();
   }

   public void resetAttributeTree() {
      for(String key : this.attributeTree.keySet()) {
         this.attributeTree.put(key, 0);
      }

   }

   public HashMap<String, Boolean> getAbilityTree() {
      return this.abilityTree;
   }

   public void seAbilityTree(HashMap array) {
      this.abilityTree = array;
   }

   public boolean getAbilityTreeAbility(String key) {
      return this.abilityTree.get(key) != null ? (Boolean)this.abilityTree.get(key) : false;
   }

   public void setAbilityTreeAbility(String key, boolean value) {
      this.abilityTree.put(key, value);
   }

   public void addAbilityTreeAbility(WereAbility ability) {
      String key = ability.getKey();
      if (!this.getAbilityTreeAbility(ability.getKey()) && this.getUsuableAbilityPoints() > 0) {
         this.abilityTree.put(key, true);
         this.setUsedAbilityPoints(this.getUsedAbilityPoints() + 1);
      }

   }

   public void addAbilityTreeAbilityWithoutAP(WereAbility ability) {
      String key = ability.getKey();
      if (!this.getAbilityTreeAbility(ability.getKey())) {
         this.abilityTree.put(key, true);
      }

   }

   public void resetAbilityTree() {
      for(String key : this.abilityTree.keySet()) {
         this.abilityTree.put(key, false);
      }

      this.resetProgressAbilities();
   }

   public HashMap<Class<? extends Entity>, Integer> getScentTree() {
      return this.scentColors;
   }

   public int getScentColor(Class<? extends Entity> entityClass) {
      return this.scentColors.get(entityClass) != null ? (Integer)this.scentColors.get(entityClass) : -1;
   }

   public void setScentColor(Class<? extends Entity> entityClass, int color) {
      if (this.scentColors.get(entityClass) != null) {
         this.scentColors.put(entityClass, color);
      }

   }

   public int getLevelCap() {
      return this.getInclinationType() == -1 && this.getQuestsDone() > 7 ? ConfigHandler.setLevelCap + 5 : ConfigHandler.setLevelCap;
   }

   public int getLevel() {
      return this.level;
   }

   public void setLevel(int level) {
      this.level = level;
      if (this.level > this.getLevelCap()) {
         this.level = this.getLevelCap();
      }

      this.setExp(0);
   }

   public int getExp() {
      return this.exp;
   }

   public void setExp(int exp) {
      this.exp = exp;
      this.expLevel();
   }

   public void addExp(int amount) {
      this.exp += amount;
      this.expLevel();
   }

   private void expLevel() {
      if (!this.levelCapped()) {
         if (this.exp >= this.expNeededLevel()) {
            this.setLevel(this.getLevel() + 1);
         }
      } else if (this.exp > 0) {
         this.exp = 0;
      }

   }

   public int expNeededLevel() {
      return this.getLevel() * 25;
   }

   private boolean levelCapped() {
      return this.level >= this.getLevelCap();
   }

   public int getQuestsDone() {
      return this.questsDone;
   }

   public void setQuestsDone(int questsDone) {
      this.questsDone = questsDone;
      this.resetProgressAbilities();
   }

   private void resetProgressAbilities() {
      if (this.getUsuableAttributePoints() < 0) {
         this.resetAttributePoints();
      }

      if (this.getUsuableAbilityPoints() < 0) {
         this.resetAbilityPoints();
      }

      switch (this.questsDone) {
         case 5:
         case 6:
         case 7:
         case 8:
            this.addAbilityTreeAbilityWithoutAP(WereList.BITE);
         case 3:
         case 4:
            this.addAbilityTreeAbilityWithoutAP(WereList.NIGHTVISION);
         case 2:
            this.addAbilityTreeAbilityWithoutAP(WereList.HOWL);
         default:
            if (this.questsDone < 5) {
               if (this.getAbilityTreeAbility(WereList.BITE.getKey())) {
                  this.abilityTree.put(WereList.BITE.getKey(), false);
               }

               if (this.questsDone < 3) {
                  if (this.getAbilityTreeAbility(WereList.NIGHTVISION.getKey())) {
                     this.abilityTree.put(WereList.NIGHTVISION.getKey(), false);
                  }

                  if (this.questsDone < 2 && this.getAbilityTreeAbility(WereList.HOWL.getKey())) {
                     this.abilityTree.put(WereList.HOWL.getKey(), false);
                  }
               }
            }

      }
   }

   public int getInclinationType() {
      return this.inclinationType;
   }

   public void setInclinationType(int type) {
      if (type < 0) {
         type = -1;
      } else if (type > 0) {
         type = 1;
      }

      this.inclinationType = type;
   }

   public int getAttributePoints() {
      int temp = this.level * 2;
      if (this.getInclinationType() == 0) {
         if (this.getQuestsDone() > 5) {
            temp += 10;
         }

         if (this.getQuestsDone() > 7) {
            temp += 15;
         }
      }

      return temp;
   }

   public int getUsedAttributePoints() {
      return this.usedAttributePoints;
   }

   public void setUsedAttributePoints(int usedAttributePoints) {
      this.usedAttributePoints = usedAttributePoints;
   }

   public int getUsuableAttributePoints() {
      return this.getAttributePoints() - this.usedAttributePoints;
   }

   public void resetAttributePoints() {
      this.setUsedAttributePoints(0);
      this.resetAttributeTree();
   }

   public int getAbilityPoints() {
      int temp = 1 + (int)Math.floor((double)(this.level / 3));
      if (this.getInclinationType() == 0 && this.getQuestsDone() > 7) {
         temp += 2;
      }

      return temp;
   }

   public int getUsedAbilityPoints() {
      return this.usedAbilityPoints;
   }

   public void setUsedAbilityPoints(int usedAbilityPoints) {
      this.usedAbilityPoints = usedAbilityPoints;
   }

   public int getUsuableAbilityPoints() {
      return this.getAbilityPoints() - this.usedAbilityPoints;
   }

   public void resetAbilityPoints() {
      this.setUsedAbilityPoints(0);
      this.resetAbilityTree();
   }

   public int getTexture() {
      return this.texture;
   }

   public String getTextureName() {
      switch (this.texture) {
         case 0:
            return I18n.format("werewolf.menu.texture.white", new Object[0]);
         case 1:
            return I18n.format("werewolf.menu.texture.black", new Object[0]);
         case 2:
            return I18n.format("werewolf.menu.texture.timber", new Object[0]);
         case 3:
            return "Killerwolf";
         default:
            return I18n.format("werewolf.menu.texture.custom", new Object[0]) + (this.texture - 3);
      }
   }

   public void setTexture(int i) {
      this.texture = i;
   }

   public void setTexture(int i, Side side, EntityPlayer player) {
      this.texture = i;
      if (side.isServer() && this.isTransformed) {
         Set<? extends EntityPlayer> players = ((WorldServer)player.world).getEntityTracker().getTrackingPlayers(player);
         PacketDispatcher.sendToPlayers(new TrackingMessage(player), players);
      }

   }

   public int getModel() {
      return this.model;
   }

   public String getModelName() {
      if (this.model == 0) {
         return I18n.format("werewolf.menu.werewolf", new Object[0]);
      } else if (this.model == 1) {
         return I18n.format("werewolf.menu.model.wolf", new Object[0]);
      } else {
         return this.model == 2 ? I18n.format("werewolf.menu.model.beast", new Object[0]) : "Error";
      }
   }

   public void setModel(int i) {
      this.model = i;
   }

   public void setModel(int i, Side side, EntityPlayer player) {
      this.model = i;
      if (side.isServer() && this.isTransformed) {
         Set<? extends EntityPlayer> players = ((WorldServer)player.world).getEntityTracker().getTrackingPlayers(player);
         PacketDispatcher.sendToPlayers(new TrackingMessage(player), players);
      }

   }

   public int getInfected() {
      return this.infected;
   }

   public void setInfected(int i) {
      this.infected = i;
   }

   public int getTick() {
      return this.tick;
   }

   public void incTick() {
      ++this.tick;
   }

   public void resetTick() {
      this.tick = 0;
   }

   public int getCDExhil() {
      return this.cdExhil;
   }

   public void deincCDExhil() {
      if (this.cdExhil > 0) {
         --this.cdExhil;
      }

   }

   public void resetCDExhil() {
      this.cdExhil = 300;
   }

   public int getCDHowl() {
      return this.cdHowl;
   }

   public void deincCDHowl() {
      if (this.cdHowl > 0) {
         --this.cdHowl;
      }

   }

   public void resetCDHowl() {
      this.cdHowl = 60;
   }

   public void deincCDBerserk() {
      if (this.cdBerserk > 0) {
         --this.cdBerserk;
      }

   }

   public void resetCDBerserk() {
      this.cdBerserk = 20;
   }

   public boolean getDisplayRage() {
      return this.displayRage;
   }

   public void setDisplayRage(boolean state) {
      this.displayRage = state;
   }

   public Multimap<String, AttributeModifier> getAttributeKBResist() {
      Multimap<String, AttributeModifier> multimap = HashMultimap.create();
      UUID uuid = UUID.fromString("fc1af77f-2c52-4ba6-b722-7d3097162cf9");
      float amount = (float)this.getAttributeTreeAbility(WereList.KNOCKRESIST.getKey()) / 2.0F;
      multimap.put(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(), new AttributeModifier(uuid, "Tenacity", (double)amount, 0));
      return multimap;
   }

   public Multimap<String, AttributeModifier> getAttributeMod() {
      return this.attributes;
   }

   public boolean getKnockbackResist() {
      return this.t2Knockback;
   }

   public void setKnockbackResist(boolean state) {
      this.t2Knockback = state;
   }

   public boolean getClimb() {
      return this.climb;
   }

   public void setClimb(boolean set) {
      this.climb = set;
   }

   public boolean getLeap() {
      return this.leap;
   }

   public void setLeap(boolean set) {
      this.leap = set;
   }

   public boolean getNightVision() {
      return this.nightVision;
   }

   public void setNightVision(boolean set) {
      this.nightVision = set;
   }

   public boolean getScentTracking() {
      return this.scentTracking;
   }

   public void setScentTracking(boolean set) {
      this.scentTracking = set;
   }

   public int getSprintClimb() {
      return this.sprintClimb;
   }

   public void setSprintClimb(int state) {
      this.sprintClimb = state;
   }

   public int getLeapState() {
      return this.leapState;
   }

   public void setLeapState(int state) {
      this.leapState = state;
   }

   public int getSneakJump() {
      return this.sneakJump;
   }

   public void setSneakJump(int state) {
      this.sneakJump = state;
   }

   public int getSprintJump() {
      return this.sprintJump;
   }

   public void setSprintJump(int state) {
      this.sprintJump = state;
   }

   public int getSprintRam() {
      return this.sprintRam;
   }

   public void setSprintRam(int state) {
      this.sprintRam = state;
   }

   public WereAbility getAbilitySlot1() {
      return this.abilitySlot1;
   }

   public WereAbility getAbilitySlot2() {
      return this.abilitySlot2;
   }

   public void setAbilitySlot1(WereAbility ability) {
      this.abilitySlot1 = ability;
   }

   public void setAbilitySlot2(WereAbility ability) {
      this.abilitySlot2 = ability;
   }

   public int getPawSlot() {
      return this.pawSlot;
   }

   public void setPawSlot(int slot) {
      this.pawSlot = slot;
   }

   public float getModelHeight() {
      if (this.isTransformed) {
         switch (this.model) {
            case 0:
               return 1.8F;
            case 1:
               return 0.85F;
            case 2:
               return 2.8F;
            default:
               return 1.8F;
         }
      } else {
         return 1.8F;
      }
   }

   public String getInclinationTitle() {
      if (this.inclinationType == 1) {
         if (this.getQuestsDone() > 7) {
            return I18n.format("werewolf.menu.title.calm3", new Object[0]);
         }

         if (this.getQuestsDone() > 5) {
            return I18n.format("werewolf.menu.title.calm2", new Object[0]);
         }

         if (this.getQuestsDone() > 3) {
            return I18n.format("werewolf.menu.title.calm1", new Object[0]);
         }
      } else if (this.inclinationType == -1) {
         if (this.getQuestsDone() > 7) {
            return I18n.format("werewolf.menu.title.savage3", new Object[0]);
         }

         if (this.getQuestsDone() > 5) {
            return I18n.format("werewolf.menu.title.savage2", new Object[0]);
         }

         if (this.getQuestsDone() > 3) {
            return I18n.format("werewolf.menu.title.savage1", new Object[0]);
         }
      }

      return I18n.format("werewolf.menu.title.neutral", new Object[0]);
   }

   public boolean getMoonTransformation() {
      return this.moonTransformation;
   }

   public void setMoonTransformation(boolean state) {
      this.moonTransformation = state;
   }

   public int getBerserkLevel() {
      if (this.cdBerserk < 1) {
         this.berserkLevel = 0;
         return 0;
      } else {
         return this.berserkLevel;
      }
   }

   public void setBerserkLevel(int level) {
      this.berserkLevel = level;
   }
}
