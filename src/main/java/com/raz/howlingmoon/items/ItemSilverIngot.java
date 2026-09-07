package com.raz.howlingmoon.items;

import com.raz.howlingmoon.HMCreativeTab;
import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IModelRegister;
import net.minecraft.item.Item;

public class ItemSilverIngot extends Item implements IModelRegister {
   public ItemSilverIngot(String name) {
      this.setRegistryName(name);
      this.setUnlocalizedName("howlingmoon." + name);
      this.setCreativeTab(HMCreativeTab.INSTANCE);
      HMItems.ITEMS.add(this);
   }

   public void registerModels() {
      HowlingMoon.proxy.registerItemRenderer(this, 0, "inventory");
   }
}
