package com.raz.howlingmoon.blocks;

import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IModelRegister;
import com.raz.howlingmoon.items.HMItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

public class BlockSilverOre extends Block implements IModelRegister {
   public BlockSilverOre() {
      super(Material.ROCK);
      this.setUnlocalizedName("howlingmoon.ore_silver");
      this.setHarvestLevel("pickaxe", 2);
      this.setRegistryName("ore_silver");
      HMBlocks.BLOCKS.add(this);
      HMItems.ITEMS.add((new ItemBlock(this)).setRegistryName(this.getRegistryName()));
   }

   public void registerModels() {
      HowlingMoon.proxy.registerItemRenderer(Item.getItemFromBlock(this), 0, "inventory");
   }
}
