package com.raz.howlingmoon;

import net.minecraft.util.ResourceLocation;

public class WereInclination extends WereBase {
   private final String key;
   private final ResourceLocation texture;
   private final WereList.Inclination type;
   private final int number;

   public WereInclination(String key, String unlocalizedName, int number, WereList.Inclination type, ResourceLocation texture) {
      super(unlocalizedName);
      this.key = key;
      this.texture = texture;
      this.number = number;
      this.type = type;
   }

   public WereInclination registerStat() {
      WereList.INCLINATION.add(this);
      return this;
   }

   public String getKey() {
      return this.key;
   }

   public ResourceLocation getTexture() {
      return this.texture;
   }

   public int getNumber() {
      return this.number;
   }

   public WereList.Inclination getInclinationType() {
      return this.type;
   }
}
