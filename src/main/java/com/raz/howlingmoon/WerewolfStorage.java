package com.raz.howlingmoon;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

public class WerewolfStorage implements Capability.IStorage<IWerewolfCapability> {
   public NBTTagCompound writeNBT(Capability<IWerewolfCapability> capability, IWerewolfCapability instance, EnumFacing side) {
      NBTTagCompound properties = new NBTTagCompound();
      properties.setBoolean("IsWerewolf", instance.isWerewolf());
      properties.setBoolean("IsTransformed", instance.isTransformed());
      properties.setInteger("Infection", instance.getInfected());
      properties.setInteger("WerewolfTexture", instance.getTexture());
      properties.setInteger("WerewolfModel", instance.getModel());
      properties.setBoolean("MoonTransform", instance.getMoonTransformation());
      properties.setInteger("PawSlot", instance.getPawSlot());
      properties.setBoolean("NightVision", instance.getNightVision());
      properties.setBoolean("ScentTracking", instance.getScentTracking());
      properties.setInteger("LeapState", instance.getLeapState());
      properties.setInteger("SneakJump", instance.getSneakJump());
      properties.setInteger("SprintJump", instance.getSprintJump());
      properties.setInteger("SprintClimb", instance.getSprintClimb());
      properties.setInteger("SprintRam", instance.getSprintRam());
      if (instance.getAbilitySlot1() != null) {
         properties.setString("AbilitySlot1", instance.getAbilitySlot1().getKey());
      }

      if (instance.getAbilitySlot2() != null) {
         properties.setString("AbilitySlot2", instance.getAbilitySlot2().getKey());
      }

      properties.setInteger("Level", instance.getLevel());
      properties.setInteger("Exp", instance.getExp());
      properties.setInteger("UsedAttP", instance.getUsedAttributePoints());
      properties.setInteger("UsedAbilityP", instance.getUsedAbilityPoints());
      properties.setInteger("Inclination", instance.getInclinationType());
      properties.setInteger("Quests", instance.getQuestsDone());

      for(String key : instance.getBasicTree().keySet()) {
         properties.setBoolean(key, instance.getBasicTreeAbility(key));
      }

      for(String key : instance.getAttributeTree().keySet()) {
         properties.setInteger(key, instance.getAttributeTreeAbility(key));
      }

      for(String key : instance.getAbilityTree().keySet()) {
         properties.setBoolean(key, instance.getAbilityTreeAbility(key));
      }

      for(Class<? extends Entity> key : instance.getScentTree().keySet()) {
         properties.setInteger(key.getName(), instance.getScentColor(key));
      }

      return properties;
   }

   public void readNBT(Capability<IWerewolfCapability> capability, IWerewolfCapability instance, EnumFacing side, NBTBase nbt) {
      NBTTagCompound properties = (NBTTagCompound)nbt;
      instance.setWerewolf(properties.getBoolean("IsWerewolf"));
      instance.setTransformed(properties.getBoolean("IsTransformed"));
      instance.setInfected(properties.getInteger("Infection"));
      instance.setTexture(properties.getInteger("WerewolfTexture"));
      instance.setModel(properties.getInteger("WerewolfModel"));
      instance.setMoonTransformation(properties.getBoolean("MoonTransform"));
      instance.setPawSlot(properties.getInteger("PawSlot"));
      instance.setNightVision(properties.getBoolean("NightVision"));
      instance.setScentTracking(properties.getBoolean("ScentTracking"));
      instance.setLeapState(properties.getInteger("LeapState"));
      instance.setSneakJump(properties.getInteger("SneakJump"));
      instance.setSprintJump(properties.getInteger("SprintJump"));
      instance.setSprintClimb(properties.getInteger("SprintClimb"));
      instance.setSprintRam(properties.getInteger("SprintRam"));
      instance.setAbilitySlot1(WereList.getAbilityFromKey(properties.getString("AbilitySlot1")));
      instance.setAbilitySlot2(WereList.getAbilityFromKey(properties.getString("AbilitySlot2")));
      instance.setLevel(properties.getInteger("Level"));
      instance.setExp(properties.getInteger("Exp"));
      instance.setUsedAttributePoints(properties.getInteger("UsedAttP"));
      instance.setUsedAbilityPoints(properties.getInteger("UsedAbilityP"));

      for(String key : instance.getBasicTree().keySet()) {
         instance.setBasicTreeAbility(key, properties.getBoolean(key));
      }

      for(String key : instance.getAttributeTree().keySet()) {
         instance.setAttributeTreeAbility(key, properties.getInteger(key));
      }

      for(String key : instance.getAbilityTree().keySet()) {
         instance.setAbilityTreeAbility(key, properties.getBoolean(key));
      }

      for(Class<? extends Entity> key : instance.getScentTree().keySet()) {
         instance.setScentColor(key, properties.getInteger(key.getName()));
      }

      instance.setInclinationType(properties.getInteger("Inclination"));
      instance.setQuestsDone(properties.getInteger("Quests"));
   }
}
