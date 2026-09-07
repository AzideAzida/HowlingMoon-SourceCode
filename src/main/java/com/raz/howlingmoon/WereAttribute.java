package com.raz.howlingmoon;

public class WereAttribute extends WereBase {
   private final String key;
   private final int cap;

   public WereAttribute(String key, String unlocalizedName, int cap) {
      super(unlocalizedName);
      this.key = key;
      this.cap = cap;
   }

   public WereAttribute registerStat() {
      WereList.ATTRIBUTES.add(this);
      return this;
   }

   public String getKey() {
      return this.key;
   }

   public int getCap() {
      return this.cap;
   }

   public boolean havePointsFor(IWerewolfCapability wolf) {
      return wolf.getUsuableAttributePoints() > 0;
   }

   public boolean canUnlock(IWerewolfCapability wolf) {
      return this.havePointsFor(wolf) && wolf.getAttributeTreeAbility(this.getKey()) < this.getCap();
   }
}
