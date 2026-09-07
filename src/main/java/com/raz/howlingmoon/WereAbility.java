package com.raz.howlingmoon;

import java.util.Arrays;
import java.util.List;
import net.minecraft.util.ResourceLocation;

public class WereAbility extends WereBase {
   private final String key;
   private boolean unlockable;
   public final List<WereAbility> parentAbilities;
   private final ResourceLocation texture;

   public WereAbility(String key, String unlocalizedName, ResourceLocation texture, boolean unlockable) {
      this(key, unlocalizedName, (WereAbility)null, texture, unlockable);
   }

   public WereAbility(String key, String unlocalizedName, WereAbility parent, ResourceLocation texture, boolean unlockable) {
      this(key, unlocalizedName, Arrays.asList(parent), texture, unlockable);
   }

   public WereAbility(String key, String unlocalizedName, List<WereAbility> parents, ResourceLocation texture, boolean unlockable) {
      super(unlocalizedName);
      this.key = key;
      this.parentAbilities = parents;
      this.texture = texture;
      this.unlockable = unlockable;
   }

   public WereAbility registerStat() {
      WereList.ABILITIES.add(this);
      if (this.unlockable) {
         WereList.UNLOCKABILITIES.add(this);
      } else {
         WereList.QUESTABILITIES.add(this);
      }

      return this;
   }

   public String getKey() {
      return this.key;
   }

   public boolean canUnlock(IWerewolfCapability wolf) {
      if (this.unlockable && !wolf.getAbilityTreeAbility(this.getKey())) {
         if (this.parentAbilities == null) {
            return true;
         } else {
            for(int i = 0; i < this.parentAbilities.size(); ++i) {
               if (this.parentAbilities.get(i) != null && !wolf.getAbilityTreeAbility(((WereAbility)this.parentAbilities.get(i)).getKey())) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public boolean havePointsFor(IWerewolfCapability wolf) {
      return wolf.getUsuableAbilityPoints() > 0;
   }

   public ResourceLocation getTexture() {
      return this.texture;
   }
}
