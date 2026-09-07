package com.raz.howlingmoon;

import net.minecraft.client.resources.I18n;

public class WereBase {
   private final String name;
   private final String description;

   public WereBase(String unlocalizedName) {
      this.name = unlocalizedName;
      this.description = unlocalizedName + ".desc";
   }

   public String getName() {
      return I18n.format(this.name, new Object[0]);
   }

   public String getDescription() {
      return I18n.format(this.description, new Object[0]);
   }
}
