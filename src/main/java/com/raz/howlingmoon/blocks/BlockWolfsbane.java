package com.raz.howlingmoon.blocks;

import com.raz.howlingmoon.HMCreativeTab;
import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IModelRegister;
import com.raz.howlingmoon.items.HMItems;
import java.util.Random;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockWolfsbane extends BlockBush implements IGrowable, IModelRegister {
   private final String name = "wolfsbane";

   public BlockWolfsbane() {
      super(Material.PLANTS);
      this.setRegistryName("wolfsbane");
      this.setUnlocalizedName("howlingmoon.wolfsbane");
      HMBlocks.BLOCKS.add(this);
      HMItems.ITEMS.add((new ItemBlock(this)).setRegistryName(this.getRegistryName()));
      this.setCreativeTab(HMCreativeTab.INSTANCE);
   }

   public void registerModels() {
      HowlingMoon.proxy.registerItemRenderer(Item.getItemFromBlock(this), 0, "inventory");
   }

   public String getName() {
      return "wolfsbane";
   }

   public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient) {
      return true;
   }

   public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state) {
      return true;
   }

   public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state) {
      BlockPos blockpos1 = pos.up();

      label33:
      for(int i = 0; i < 128; ++i) {
         BlockPos blockpos2 = blockpos1;

         for(int j = 0; j < i / 16; ++j) {
            blockpos2 = blockpos2.add(rand.nextInt(3) - 1, (rand.nextInt(3) - 1) * rand.nextInt(3) / 2, rand.nextInt(3) - 1);
            if (worldIn.getBlockState(blockpos2.down()).getBlock() != Blocks.GRASS || worldIn.getBlockState(blockpos2).getBlock().isNormalCube(worldIn.getBlockState(blockpos2), worldIn, blockpos2)) {
               continue label33;
            }
         }

         if (worldIn.isAirBlock(blockpos2) && rand.nextInt(8) == 0) {
            IBlockState iblockstate2 = HMBlocks.wolfsbane.getDefaultState();
            if (HMBlocks.wolfsbane.canBlockStay(worldIn, blockpos2, iblockstate2)) {
               worldIn.setBlockState(blockpos2, iblockstate2, 3);
            }
         }
      }

   }
}
