package com.raz.howlingmoon;

import com.google.common.collect.Multimap;
import java.util.HashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;

public interface IWerewolfCapability {
   boolean isWerewolf();

   boolean isTransformed();

   boolean isSprintKey();

   void setWerewolf(boolean var1);

   void setWerewolf(boolean var1, EntityPlayer var2);

   void setTransformed(boolean var1);

   void setSprintKey(boolean var1);

   void copy(IWerewolfCapability var1);

   int getLevel();

   int getLevelCap();

   int getExp();

   int getQuestsDone();

   void setLevel(int var1);

   void setExp(int var1);

   void setQuestsDone(int var1);

   void addExp(int var1);

   int getInfected();

   void setInfected(int var1);

   boolean getDisplayRage();

   void setDisplayRage(boolean var1);

   int getTick();

   void incTick();

   void resetTick();

   int getCDExhil();

   void deincCDExhil();

   void resetCDExhil();

   void tryTransform(EntityPlayer var1);

   void setTransformed(boolean var1, boolean var2, Side var3, EntityPlayer var4);

   void setTransformedServer(boolean var1, EntityPlayer var2);

   int getModel();

   int getTexture();

   String getModelName();

   String getTextureName();

   void setModel(int var1);

   void setModel(int var1, Side var2, EntityPlayer var3);

   void setTexture(int var1);

   void setTexture(int var1, Side var2, EntityPlayer var3);

   Multimap<String, AttributeModifier> getAttributeMod();

   boolean getKnockbackResist();

   void setKnockbackResist(boolean var1);

   boolean getClimb();

   void setClimb(boolean var1);

   int getSprintClimb();

   void setSprintClimb(int var1);

   int getSneakJump();

   void setSneakJump(int var1);

   int getSprintJump();

   void setSprintJump(int var1);

   WereAbility getAbilitySlot1();

   WereAbility getAbilitySlot2();

   void setAbilitySlot1(WereAbility var1);

   void setAbilitySlot2(WereAbility var1);

   float getModelHeight();

   int getLeapState();

   void setLeapState(int var1);

   boolean getNightVision();

   void setNightVision(boolean var1);

   boolean getLeap();

   void setLeap(boolean var1);

   int getPawSlot();

   void setPawSlot(int var1);

   int expNeededLevel();

   int getUsedAttributePoints();

   void setUsedAttributePoints(int var1);

   int getUsuableAttributePoints();

   void resetAttributePoints();

   HashMap<String, Boolean> getBasicTree();

   void setBasicTree(HashMap var1);

   boolean getBasicTreeAbility(String var1);

   void setBasicTreeAbility(String var1, boolean var2);

   HashMap<String, Integer> getAttributeTree();

   void setAttributeTree(HashMap var1);

   int getAttributeTreeAbility(String var1);

   void setAttributeTreeAbility(String var1, int var2);

   void addAttributeTreeAbility(WereAttribute var1);

   boolean isAttributeCapped(String var1);

   void resetAttributeTree();

   HashMap<String, Boolean> getAbilityTree();

   void seAbilityTree(HashMap var1);

   boolean getAbilityTreeAbility(String var1);

   void setAbilityTreeAbility(String var1, boolean var2);

   void resetAbilityTree();

   int getUsedAbilityPoints();

   void setUsedAbilityPoints(int var1);

   int getUsuableAbilityPoints();

   void resetAbilityPoints();

   Multimap<String, AttributeModifier> getAttributeKBResist();

   void addAbilityTreeAbility(WereAbility var1);

   int getAbilityPoints();

   int getAttributePoints();

   boolean getScentTracking();

   void setScentTracking(boolean var1);

   HashMap<Class<? extends Entity>, Integer> getScentTree();

   int getScentColor(Class<? extends Entity> var1);

   void setScentColor(Class<? extends Entity> var1, int var2);

   int getSprintRam();

   void setSprintRam(int var1);

   int getInclinationType();

   void setInclinationType(int var1);

   String getInclinationTitle();

   void addAbilityTreeAbilityWithoutAP(WereAbility var1);

   int getCDHowl();

   void deincCDHowl();

   void resetCDHowl();

   boolean getMoonTransformation();

   void setMoonTransformation(boolean var1);

   int getBerserkLevel();

   void setBerserkLevel(int var1);

   void deincCDBerserk();

   void resetCDBerserk();
}
