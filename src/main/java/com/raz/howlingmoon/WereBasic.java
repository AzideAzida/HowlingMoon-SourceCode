package com.raz.howlingmoon;

import net.minecraft.util.ResourceLocation;

public class WereBasic extends WereBase {
   private final String key;
   private final ResourceLocation texture;

   public WereBasic(String key, String unlocalizedName, ResourceLocation texture) {
      super(unlocalizedName);
      this.key = key;
      this.texture = texture;
   }

   public WereBasic registerStat() {
      WereList.BASIC.add(this);
      return this;
   }

   public String getKey() {
      return this.key;
   }

   public ResourceLocation getTexture() {
      return this.texture;
   }
}
