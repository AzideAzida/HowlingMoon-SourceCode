package com.raz.howlingmoon.entities;

import com.raz.howlingmoon.HMPotions;
import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncInfectedMessage;
import com.raz.howlingmoon.packets.SyncWerewolfTextureMessage;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class EntityWere extends EntityCreature implements IMob {
   private static final DataParameter<Integer> AI;
   private static final DataParameter<Integer> AI2;
   private static final DataParameter<Integer> FUR_COLOR;
   private static final DataParameter<Integer> HUNGER;
   public int rally = 0;
   private int regenTick = 0;

   public EntityWere(World worldIn) {
      super(worldIn);
   }

   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(AI, 0);
      this.dataManager.register(AI2, 0);
      this.dataManager.register(FUR_COLOR, 0);
      this.dataManager.register(HUNGER, 0);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
      Random rnd = new Random();
      int temp = 0;
      if (rnd.nextInt(5) > 0) {
         ++temp;
      }

      if (rnd.nextInt(5) > 1) {
         temp += 2;
      }

      if (rnd.nextInt(5) > 2) {
         temp += 4;
      }

      if (rnd.nextInt(5) > 3) {
         temp += 8;
      }

      if (rnd.nextInt(5) > 2) {
         temp += 16;
      }

      if (rnd.nextInt(10) > 6) {
         temp += 32;
      }

      if (rnd.nextInt(10) == 0) {
         temp += 64;
      }

      if (rnd.nextInt(25) == 0) {
         temp += 128;
      } else if (rnd.nextInt(20) == 0) {
         temp += 256;
      }

      this.dataManager.set(AI, temp);
      temp = 0;
      if (rnd.nextInt(20) == 0) {
         ++temp;
      }

      if (rnd.nextInt(20) == 0) {
         temp += 2;
      }

      if (rnd.nextInt(50) == 0) {
         temp += 4;
      }

      if (rnd.nextInt(30) == 0) {
         temp += 8;
      } else if (rnd.nextInt(20) == 0) {
         temp += 16;
      }

      if (rnd.nextInt(3) > 1) {
         temp += 32;
      }

      if (rnd.nextInt(5) > 2) {
         temp += 64;
      } else if (rnd.nextInt(100) == 0) {
         temp += 128;
      }

      this.dataManager.set(AI2, temp);
      this.setFurColor(rnd.nextInt(4));
   }

   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("AI", (Integer)this.getDataManager().get(AI));
      tagCompound.setInteger("AI2", (Integer)this.getDataManager().get(AI2));
      tagCompound.setInteger("FurColor", this.getFurColor());
   }

   public void readEntityFromNBT(NBTTagCompound tagCompound) {
      super.readEntityFromNBT(tagCompound);
      this.dataManager.set(AI, tagCompound.getInteger("AI"));
      this.dataManager.set(AI2, tagCompound.getInteger("AI2"));
      this.setFurColor(tagCompound.getInteger("FurColor"));
   }

   public boolean attackEntityAsMob(Entity entityIn) {
      float f = (float)this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
      int i = 0;
      if (this.rally > 0) {
         f += 2.0F;
      }

      if (entityIn instanceof EntityLivingBase) {
         f += EnchantmentHelper.getModifierForCreature(this.getHeldItemMainhand(), ((EntityLivingBase)entityIn).getCreatureAttribute());
         i += EnchantmentHelper.getKnockbackModifier(this);
         if (this.hasKnockback()) {
            i += 2;
         }
      }

      boolean flag = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), f);
      if (flag) {
         if (i > 0 && entityIn instanceof EntityLivingBase) {
            ((EntityLivingBase)entityIn).knockBack(this, (float)i * 0.5F, (double)MathHelper.sin(this.rotationYaw * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(this.rotationYaw * ((float)Math.PI / 180F))));
            this.motionX *= 0.6;
            this.motionZ *= 0.6;
         }

         int j = EnchantmentHelper.getFireAspectModifier(this);
         if (j > 0) {
            entityIn.setFire(j * 4);
         }

         if (entityIn instanceof EntityPlayer) {
            EntityPlayer entityplayer = (EntityPlayer)entityIn;
            ItemStack itemstack = this.getHeldItemMainhand();
            ItemStack itemstack1 = entityplayer.isHandActive() ? entityplayer.getActiveItemStack() : ItemStack.EMPTY;
            if (!itemstack.isEmpty() && !itemstack1.isEmpty() && itemstack.getItem() instanceof ItemAxe && itemstack1.getItem() == Items.SHIELD) {
               float f1 = 0.25F + (float)EnchantmentHelper.getEfficiencyModifier(this) * 0.05F;
               if (this.rand.nextFloat() < f1) {
                  entityplayer.getCooldownTracker().setCooldown(Items.SHIELD, 100);
                  this.world.setEntityState(entityplayer, (byte)30);
               }
            }

            IWerewolfCapability wolf = (IWerewolfCapability)entityplayer.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
            if (!wolf.isWerewolf() && wolf.getInfected() == 0) {
               wolf.setInfected(1);
               PacketDispatcher.sendTo(new SyncInfectedMessage(entityplayer), (EntityPlayerMP)entityplayer);
               entityplayer.sendMessage(new TextComponentTranslation("werewolf.message.infected", new Object[0]));
               wolf.setTexture(this.getFurColor());
               PacketDispatcher.sendTo(new SyncWerewolfTextureMessage(entityplayer), (EntityPlayerMP)entityplayer);
            }
         }

         this.applyEnchantments(this, entityIn);
      }

      return flag;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      return this.isEntityInvulnerable(source) ? false : super.attackEntityFrom(source, amount);
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.world.isRemote) {
         if (!this.isPotionActive(HMPotions.SILVERPOISON)) {
            ++this.regenTick;
            if (this.regenTick > 24) {
               if (this.getHealth() < this.getMaxHealth()) {
                  this.heal(1.0F);
               }

               this.regenTick = 0;
            }
         }

         if (this.rally > 0) {
            --this.rally;
         }
      }

   }

   public int numberOfSetBits(int i) {
      i -= i >>> 1 & 1431655765;
      i = (i & 858993459) + (i >>> 2 & 858993459);
      return (i + (i >>> 4) & 252645135) * 16843009 >>> 24;
   }

   public int getStaticBehaviors() {
      return (Integer)this.dataManager.get(AI);
   }

   public int getDynamicBehaviors() {
      return (Integer)this.dataManager.get(AI2);
   }

   public boolean getAvoidWater() {
      return ((Integer)this.dataManager.get(AI2) >> 5 & 1) == 1;
   }

   public void setAvoidWater(boolean set) {
      int temp = (Integer)this.dataManager.get(AI2);
      int to = set ? 1 : 0;
      if ((temp >> 5 & 1) != to) {
         if (set) {
            temp += 32;
         } else {
            temp -= 32;
         }

         this.dataManager.set(AI2, temp);
      }

   }

   public boolean getBreakDoors() {
      return ((Integer)this.dataManager.get(AI2) >> 6 & 1) == 1;
   }

   public void setBreakDoors(boolean set) {
      int temp = (Integer)this.dataManager.get(AI2);
      int to = set ? 1 : 0;
      if ((temp >> 6 & 1) != to) {
         if (set) {
            temp += 64;
         } else {
            temp -= 64;
         }

         this.dataManager.set(AI2, temp);
      }

   }

   public boolean getOpenDoors() {
      return ((Integer)this.dataManager.get(AI2) >> 7 & 1) == 1;
   }

   public void setOpenDoors(boolean set) {
      int temp = (Integer)this.dataManager.get(AI2);
      int to = set ? 1 : 0;
      if ((temp >> 7 & 1) != to) {
         if (set) {
            temp += 128;
         } else {
            temp -= 128;
         }

         this.dataManager.set(AI2, temp);
      }

   }

   public boolean getAvoidFire() {
      return ((Integer)this.dataManager.get(AI) >> 5 & 1) == 1;
   }

   public boolean doesAttackPlayers() {
      return ((Integer)this.dataManager.get(AI) & 1) == 1;
   }

   public boolean doesAttackAnimals() {
      return ((Integer)this.dataManager.get(AI) >> 1 & 1) == 1;
   }

   public boolean doesAttackVillagers() {
      return ((Integer)this.dataManager.get(AI) >> 2 & 1) == 1;
   }

   public boolean doesAttackBones() {
      return ((Integer)this.dataManager.get(AI) >> 3 & 1) == 1;
   }

   public boolean doesLeap() {
      return ((Integer)this.dataManager.get(AI) >> 4 & 1) == 1;
   }

   public boolean getHatesFire() {
      return ((Integer)this.dataManager.get(AI) >> 5 & 1) == 1;
   }

   public boolean getLikesMusic() {
      return ((Integer)this.dataManager.get(AI) >> 6 & 1) == 1;
   }

   public boolean getLovesCake() {
      return ((Integer)this.dataManager.get(AI) >> 7 & 1) == 1;
   }

   public boolean getLikesCake() {
      return ((Integer)this.dataManager.get(AI) >> 8 & 1) == 1;
   }

   public boolean hasKnockback() {
      return ((Integer)this.dataManager.get(AI2) & 1) == 1;
   }

   public boolean hasKnockbackResistance() {
      return ((Integer)this.dataManager.get(AI2) >> 1 & 1) == 1;
   }

   public boolean hasAgile() {
      return ((Integer)this.dataManager.get(AI2) >> 2 & 1) == 1;
   }

   public boolean isSubmissve() {
      return ((Integer)this.dataManager.get(AI2) >> 3 & 1) == 1;
   }

   public boolean isWild() {
      return ((Integer)this.dataManager.get(AI2) >> 4 & 1) == 1;
   }

   public int getSavageryLevel() {
      int temp = 1;
      if (this.doesAttackPlayers()) {
         ++temp;
      }

      if (this.doesAttackAnimals()) {
         ++temp;
      }

      if (this.doesAttackVillagers()) {
         temp += 2;
      }

      return temp;
   }

   public int getHunger() {
      return (Integer)this.dataManager.get(HUNGER);
   }

   public boolean needsToFeed() {
      return this.getHunger() < 1;
   }

   public void addFood(int amount) {
      int temp = this.getHunger() + amount;
      if (temp > 20) {
         temp = 20;
      }

      this.dataManager.set(HUNGER, temp);
   }

   public void setHunger(int amount) {
      if (amount > 20) {
         amount = 20;
      }

      this.dataManager.set(HUNGER, amount);
   }

   public void setFurColor(int color) {
      this.dataManager.set(FUR_COLOR, color);
   }

   public int getFurColor() {
      return (Integer)this.dataManager.get(FUR_COLOR);
   }

   static {
      AI = EntityDataManager.createKey(EntityWere.class, DataSerializers.VARINT);
      AI2 = EntityDataManager.createKey(EntityWere.class, DataSerializers.VARINT);
      FUR_COLOR = EntityDataManager.createKey(EntityWere.class, DataSerializers.VARINT);
      HUNGER = EntityDataManager.createKey(EntityWere.class, DataSerializers.VARINT);
   }
}
