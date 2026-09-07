package com.raz.howlingmoon.items;

import com.raz.howlingmoon.HMCreativeTab;
import com.raz.howlingmoon.HowlingMoon;
import com.raz.howlingmoon.IModelRegister;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncInfectedMessage;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ItemWolfsbanePotion extends Item implements IModelRegister {
   public ItemWolfsbanePotion(String name) {
      this.setRegistryName(name);
      this.setUnlocalizedName("howlingmoon." + name);
      this.setMaxStackSize(1);
      this.setCreativeTab(HMCreativeTab.INSTANCE);
      HMItems.ITEMS.add(this);
   }

   @Nullable
   public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityLivingBase entityLiving) {
      EntityPlayer entityplayer = entityLiving instanceof EntityPlayer ? (EntityPlayer)entityLiving : null;
      if (entityplayer == null || !entityplayer.capabilities.isCreativeMode) {
         stack.shrink(1);
      }

      if (!worldIn.isRemote && entityLiving instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entityLiving;
         IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         if (wolf.isWerewolf()) {
            wolf.setWerewolf(false, player);
            player.sendMessage(new TextComponentTranslation("werewolf.message.cure", new Object[0]));
         } else {
            if (wolf.getInfected() == -1) {
               wolf.setInfected(0);
               player.sendMessage(new TextComponentTranslation("werewolf.message.antiimmune", new Object[0]));
            } else if (wolf.getInfected() == 0) {
               wolf.setInfected(-1);
               player.sendMessage(new TextComponentTranslation("werewolf.message.immune", new Object[0]));
            } else {
               wolf.setInfected(0);
               player.sendMessage(new TextComponentTranslation("werewolf.message.cure.infection", new Object[0]));
            }

            PacketDispatcher.sendTo(new SyncInfectedMessage(player), (EntityPlayerMP)player);
         }

         player.addPotionEffect(new PotionEffect(MobEffects.POISON, 600, 0, true, true));
         player.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 600, 0, true, false));
      }

      if (entityplayer != null) {
         entityplayer.addStat(StatList.getObjectUseStats(this));
      }

      if (entityplayer == null || !entityplayer.capabilities.isCreativeMode) {
         if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
         }

         if (entityplayer != null) {
            entityplayer.inventory.addItemStackToInventory(new ItemStack(Items.GLASS_BOTTLE));
         }
      }

      return stack;
   }

   public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
      playerIn.setActiveHand(handIn);
      return new ActionResult(EnumActionResult.SUCCESS, playerIn.getHeldItem(handIn));
   }

   public int getMaxItemUseDuration(ItemStack item) {
      return 32;
   }

   public EnumAction getItemUseAction(ItemStack item) {
      return EnumAction.DRINK;
   }

   public boolean hasEffect(ItemStack item) {
      return true;
   }

   public void registerModels() {
      HowlingMoon.proxy.registerItemRenderer(this, 0, "inventory");
   }
}
