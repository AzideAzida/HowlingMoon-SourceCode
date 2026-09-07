package com.raz.howlingmoon.items;

import com.raz.howlingmoon.HMCreativeTab;
import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IModelRegister;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SpawnParticle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class ItemMoonstone extends Item implements IModelRegister {
   public ItemMoonstone(String name) {
      this.setRegistryName(name);
      this.setUnlocalizedName("howlingmoon." + name);
      this.setCreativeTab(HMCreativeTab.INSTANCE);
      HMItems.ITEMS.add(this);
   }

   public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      super.onUpdate(stack, worldIn, entityIn, itemSlot, isSelected);
      if (entityIn instanceof EntityPlayer && !worldIn.isRemote) {
         EntityPlayer player = (EntityPlayer)entityIn;
         if (isSelected || player.getHeldItemOffhand() == stack) {
            int range = 4;

            for(EntityPlayer e : entityIn.world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(entityIn.posX - (double)range, entityIn.posY - (double)range, entityIn.posZ - (double)range, entityIn.posX + (double)range, entityIn.posY + (double)range, entityIn.posZ + (double)range))) {
               IWerewolfCapability wolf = (IWerewolfCapability)e.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
               if (wolf.isWerewolf()) {
                  PacketDispatcher.sendTo(new SpawnParticle(player, e), (EntityPlayerMP)player);
               }
            }
         }
      }

   }

   public void registerModels() {
      HowlingMoon.proxy.registerItemRenderer(this, 0, "inventory");
   }
}
