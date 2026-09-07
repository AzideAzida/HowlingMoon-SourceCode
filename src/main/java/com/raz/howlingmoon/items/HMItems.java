package com.raz.howlingmoon.items;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraftforge.common.util.EnumHelper;

public class HMItems {
   public static final List<Item> ITEMS = new ArrayList();
   public static final Item.ToolMaterial SILVER = EnumHelper.addToolMaterial("silver", 0, 32, 6.0F, 1.0F, 32);
   public static final Item moonstone = new ItemMoonstone("moonstone");
   public static final Item silverIngot = new ItemSilverIngot("ingot_silver");
   public static final Item silverSword;
   public static final Item potionWolfsbane;

   static {
      silverSword = new ItemSilverSword(SILVER, "silver_sword");
      potionWolfsbane = new ItemWolfsbanePotion("potion_wolfsbane");
   }
}
