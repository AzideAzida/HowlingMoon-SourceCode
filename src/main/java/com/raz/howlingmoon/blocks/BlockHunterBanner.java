package com.raz.howlingmoon.blocks;

import com.raz.howlingmoon.HMCreativeTab;
import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IModelRegister;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.entities.TileEntityHunterBanner;
import com.raz.howlingmoon.items.HMItems;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockHunterBanner extends Block implements IModelRegister, ITileEntityProvider {
   private final String name = "hunter_banner";

   protected BlockHunterBanner() {
      super(Material.WOOD);
      this.setRegistryName("hunter_banner");
      this.setUnlocalizedName("howlingmoon.hunter_banner");
      this.setHardness(2.0F);
      HMBlocks.BLOCKS.add(this);
      HMItems.ITEMS.add((new ItemBlock(this)).setRegistryName(this.getRegistryName()));
      this.setCreativeTab(HMCreativeTab.INSTANCE);
   }

   public void registerModels() {
      HowlingMoon.proxy.registerItemRenderer(Item.getItemFromBlock(this), 0, "inventory");
   }

   @Nullable
   public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos) {
      return NULL_AABB;
   }

   public boolean isFullCube(IBlockState state) {
      return false;
   }

   public boolean isPassable(IBlockAccess worldIn, BlockPos pos) {
      return true;
   }

   public boolean isOpaqueCube(IBlockState state) {
      return false;
   }

   public boolean canSpawnInBlock() {
      return true;
   }

   public boolean hasTileEntity(IBlockState state) {
      return true;
   }

   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityHunterBanner();
   }

   public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
      super.onBlockPlacedBy(worldIn, pos, state, placer, stack);
      if (placer instanceof EntityPlayer) {
         IWerewolfCapability wolf = (IWerewolfCapability)((EntityPlayer)placer).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (wolf.isWerewolf()) {
            TileEntity tileentity = worldIn.getTileEntity(pos);
            if (tileentity instanceof TileEntityHunterBanner) {
               TileEntityHunterBanner tileEntityData = (TileEntityHunterBanner)tileentity;
               tileEntityData.setIsGuild(false);
            }
         }
      }

   }

   @SideOnly(Side.CLIENT)
   public BlockRenderLayer getRenderLayer() {
      return BlockRenderLayer.CUTOUT;
   }

   public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face) {
      return BlockFaceShape.UNDEFINED;
   }
}
