package com.raz.howlingmoon;

import com.raz.howlingmoon.blocks.HMBlocks;
import com.raz.howlingmoon.items.HMItems;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public class HMCreativeTab extends CreativeTabs {
   public static HMCreativeTab INSTANCE = new HMCreativeTab();
   NonNullList<ItemStack> list;

   public HMCreativeTab() {
      super("howlingmoon");
   }

   public ItemStack getIcon() {
      return new ItemStack(Items.BOOK);
   }

   public ItemStack getTabIconItem() {
      return this.getIcon();
   }

   public void displayAllRelevantItems(NonNullList<ItemStack> p_78018_1_) {
      this.list = p_78018_1_;
      this.addBlock(HMBlocks.silverOre);
      this.addBlock(HMBlocks.wolfsbane);
      this.addBlock(HMBlocks.hunterBanner);
      this.addItem(HMItems.silverIngot);
      this.addItem(HMItems.silverSword);
      this.addItem(HMItems.moonstone);
      this.addItem(HMItems.potionWolfsbane);
   }

   private void addItem(Item item) {
      item.getSubItems(this, this.list);
   }

   private void addBlock(Block block) {
      new ItemStack(block);
      block.getSubBlocks(this, this.list);
   }

   private void addStack(ItemStack stack) {
      this.list.add(stack);
   }
}
