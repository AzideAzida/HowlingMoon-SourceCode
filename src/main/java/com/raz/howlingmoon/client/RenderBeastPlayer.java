package com.raz.howlingmoon.client;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class RenderBeastPlayer extends RenderLivingBase {
   private static final ResourceLocation texture = new ResourceLocation("howlingmoon:textures/mob/werewolf_white.png");
   private static final ResourceLocation textureBlack = new ResourceLocation("howlingmoon:textures/mob/werewolf_black.png");
   private static final ResourceLocation textureTimber = new ResourceLocation("howlingmoon:textures/mob/werewolf_timber.png");
   private static final ResourceLocation textureKillerwolf = new ResourceLocation("howlingmoon:textures/mob/werewolf_killerwolf.png");
   private static Minecraft mc = Minecraft.getMinecraft();

   public RenderBeastPlayer(RenderManager renderManagerIn) {
      super(renderManagerIn, new ModelBeast(), 0.5F);
      this.addLayer(new LayerBeastHeldItem(this));
   }

   protected ResourceLocation getEntityTexture(Entity par1Entity) {
      int temp = ((IWerewolfCapability)((EntityPlayer)par1Entity).getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null)).getTexture();
      switch (temp) {
         case 0:
            return texture;
         case 1:
            return textureBlack;
         case 2:
            return textureTimber;
         case 3:
            return textureKillerwolf;
         default:
            return texture;
      }
   }

   public ModelBeast getPlayerModel() {
      return (ModelBeast)super.getMainModel();
   }

   public void doRender(AbstractClientPlayer entity, double x, double y, double z, float entityYaw, float partialTicks) {
      if (!entity.isUser() || this.renderManager.renderViewEntity == entity) {
         double d0 = y + (double)1.0F;
         this.setModelVisibilities(entity);
         super.doRender(entity, x, d0, z, entityYaw, partialTicks);
      }

   }

   private void setModelVisibilities(AbstractClientPlayer clientPlayer) {
      ModelBeast modelplayer = this.getPlayerModel();
      if (!clientPlayer.isSpectator()) {
         ItemStack itemstack = clientPlayer.inventory.getCurrentItem();
         modelplayer.heldItemLeft = 0;
         modelplayer.isSneak = clientPlayer.isSneaking();
         modelplayer.isSprinting = clientPlayer.isSprinting();
         if (!itemstack.isEmpty()) {
            modelplayer.heldItemRight = 0;
         } else {
            modelplayer.heldItemRight = 1;
            if (clientPlayer.getItemInUseCount() > 0) {
               EnumAction enumaction = itemstack.getItemUseAction();
               if (enumaction == EnumAction.BLOCK) {
                  modelplayer.heldItemRight = 3;
               }
            }
         }
      }

   }

   protected void renderEntityName(AbstractClientPlayer entityIn, double x, double y, double z, String name, double distanceSq) {
      if (distanceSq < (double)100.0F) {
         Scoreboard scoreboard = entityIn.getWorldScoreboard();
         ScoreObjective scoreobjective = scoreboard.getObjectiveInDisplaySlot(2);
         if (scoreobjective != null) {
            Score score = scoreboard.getOrCreateScore(entityIn.getName(), scoreobjective);
            this.renderLivingLabel(entityIn, score.getScorePoints() + " " + scoreobjective.getDisplayName(), x, y, z, 64);
            y += (double)((float)this.getFontRendererFromRenderManager().FONT_HEIGHT * 1.15F * 0.025F);
         }
      }

      super.renderEntityName(entityIn, x, y, z, name, distanceSq);
   }

   protected void preRenderCallback(EntityLivingBase entitylivingbaseIn, float partialTickTime) {
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
   }

   protected void renderLivingAt(EntityLivingBase entityLivingBaseIn, double x, double y, double z) {
      this.renderLivingAt((AbstractClientPlayer)entityLivingBaseIn, x, y, z);
   }

   public void doRender(EntityLivingBase entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((AbstractClientPlayer)entity, x, y, z, entityYaw, partialTicks);
   }

   public ModelBase getMainModel() {
      return this.getPlayerModel();
   }

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((AbstractClientPlayer)entity, x, y, z, entityYaw, partialTicks);
   }

   protected void renderLivingAt(AbstractClientPlayer entityLivingBaseIn, double x, double y, double z) {
      if (entityLivingBaseIn.isEntityAlive() && entityLivingBaseIn.isPlayerSleeping()) {
         super.renderLivingAt(entityLivingBaseIn, x + (double)entityLivingBaseIn.renderOffsetX, y + (double)entityLivingBaseIn.renderOffsetY, z + (double)entityLivingBaseIn.renderOffsetZ);
      } else {
         super.renderLivingAt(entityLivingBaseIn, x, y, z);
      }

   }

   protected void applyRotations(AbstractClientPlayer entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      if (entityLiving.isEntityAlive() && entityLiving.isPlayerSleeping()) {
         GlStateManager.rotate(entityLiving.getBedOrientationInDegrees(), 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(this.getDeathMaxRotation(entityLiving), 0.0F, 0.0F, 1.0F);
         GlStateManager.rotate(270.0F, 0.0F, 1.0F, 0.0F);
      } else if (entityLiving.isElytraFlying()) {
         super.applyRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
         float f = (float)entityLiving.getTicksElytraFlying() + partialTicks;
         float f1 = MathHelper.clamp(f * f / 100.0F, 0.0F, 1.0F);
         GlStateManager.rotate(f1 * (-90.0F - entityLiving.rotationPitch), 1.0F, 0.0F, 0.0F);
         Vec3d vec3d = entityLiving.getLook(partialTicks);
         double d0 = entityLiving.motionX * entityLiving.motionX + entityLiving.motionZ * entityLiving.motionZ;
         double d1 = vec3d.x * vec3d.x + vec3d.z * vec3d.z;
         if (d0 > (double)0.0F && d1 > (double)0.0F) {
            double d2 = (entityLiving.motionX * vec3d.x + entityLiving.motionZ * vec3d.z) / (Math.sqrt(d0) * Math.sqrt(d1));
            double d3 = entityLiving.motionX * vec3d.z - entityLiving.motionZ * vec3d.x;
            GlStateManager.rotate((float)(Math.signum(d3) * Math.acos(d2)) * 180.0F / (float)Math.PI, 0.0F, 1.0F, 0.0F);
         }
      } else {
         super.applyRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
      }

   }
}
