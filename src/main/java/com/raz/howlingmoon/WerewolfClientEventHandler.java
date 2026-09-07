package com.raz.howlingmoon;

import com.raz.howlingmoon.client.ItemRendererWerewolf;
import com.raz.howlingmoon.client.RenderBeastPlayer;
import com.raz.howlingmoon.client.RenderDireWolfPlayer;
import com.raz.howlingmoon.client.RenderWerewolfPlayer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.util.glu.Project;

public class WerewolfClientEventHandler {
   private Render renderCustomModel;
   private static final ResourceLocation guiBar = new ResourceLocation("howlingmoon:textures/gui/bars.png");
   private Minecraft mc = Minecraft.getMinecraft();
   public final ItemRendererWerewolf itemRendererWerewolf;
   private int curModel;
   private EntityRenderer rendererBeast;
   private EntityRenderer rendererDire;
   private EntityRenderer prevRenderer;
   private float ySize;
   private float eyeHeight;
   private boolean createdRender;

   public WerewolfClientEventHandler() {
      this.itemRendererWerewolf = new ItemRendererWerewolf(this.mc);
      this.renderCustomModel = new RenderWerewolfPlayer(Minecraft.getMinecraft().getRenderManager());
      this.createdRender = false;
      this.curModel = 0;
      this.ySize = -1.0F;
   }

   @SubscribeEvent
   public void onRenderPlayerPre(RenderPlayerEvent.Pre pre) {
      EntityPlayer player = pre.getEntityPlayer();
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (wolf.isTransformed()) {
         pre.setCanceled(true);
         if (!this.createdRender || this.curModel != wolf.getModel()) {
            this.curModel = wolf.getModel();
            if (this.curModel == 0) {
               this.renderCustomModel = new RenderWerewolfPlayer(Minecraft.getMinecraft().getRenderManager());
            } else if (this.curModel == 1) {
               this.renderCustomModel = new RenderDireWolfPlayer(Minecraft.getMinecraft().getRenderManager());
            } else if (this.curModel == 2) {
               this.renderCustomModel = new RenderBeastPlayer(Minecraft.getMinecraft().getRenderManager());
            }

            this.createdRender = true;
         }

         this.renderCustomModel.doRender(pre.getEntity(), pre.getX(), pre.getY(), pre.getZ(), 0.0F, pre.getPartialRenderTick());
      } else if (this.createdRender) {
         this.createdRender = false;
      }

   }

   @SubscribeEvent
   public void onRenderWerewolfPaw(RenderHandEvent event) {
      IWerewolfCapability wolf = (IWerewolfCapability)this.mc.player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (wolf.isTransformed()) {
         event.setCanceled(true);
         EntityPlayer player = Minecraft.getMinecraft().player;
         EntityRenderer playerRender = Minecraft.getMinecraft().entityRenderer;
         GlStateManager.clear(256);
         float partialTicks = event.getPartialTicks();
         int pass = event.getRenderPass();
         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         float f = 0.07F;
         if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(-(pass * 2 - 1)) * 0.07F, 0.0F, 0.0F);
         }

         float farPlaneDistance = (float)(this.mc.gameSettings.renderDistanceChunks * 16);
         Project.gluPerspective(this.getFOVModifier(partialTicks, false), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, farPlaneDistance * 2.0F);
         GlStateManager.matrixMode(5888);
         GlStateManager.loadIdentity();
         if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(pass * 2 - 1) * 0.1F, 0.0F, 0.0F);
         }

         GlStateManager.pushMatrix();
         if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(partialTicks);
         }

         boolean flag = this.mc.getRenderViewEntity() instanceof EntityLivingBase && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
         if (this.mc.gameSettings.thirdPersonView == 0 && !flag && !this.mc.gameSettings.hideGUI && !this.mc.playerController.isSpectator()) {
            playerRender.enableLightmap();
            this.itemRendererWerewolf.updateEquippedItem();
            this.itemRendererWerewolf.renderItemInFirstPerson(partialTicks);
            playerRender.disableLightmap();
         }

         GlStateManager.popMatrix();
         if (this.mc.gameSettings.thirdPersonView == 0 && !flag) {
            playerRender.itemRenderer.renderOverlays(partialTicks);
         }

         if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(partialTicks);
         }
      }

   }

   private void setupViewBobbing(float partialTicks) {
      if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         EntityPlayer entityplayer = (EntityPlayer)this.mc.getRenderViewEntity();
         float f = entityplayer.distanceWalkedModified - entityplayer.prevDistanceWalkedModified;
         float f1 = -(entityplayer.distanceWalkedModified + f * partialTicks);
         float f2 = entityplayer.prevCameraYaw + (entityplayer.cameraYaw - entityplayer.prevCameraYaw) * partialTicks;
         float f3 = entityplayer.prevCameraPitch + (entityplayer.cameraPitch - entityplayer.prevCameraPitch) * partialTicks;
         GlStateManager.translate(MathHelper.sin(f1 * (float)Math.PI) * f2 * 0.5F, -Math.abs(MathHelper.cos(f1 * (float)Math.PI) * f2), 0.0F);
         GlStateManager.rotate(MathHelper.sin(f1 * (float)Math.PI) * f2 * 3.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.rotate(Math.abs(MathHelper.cos(f1 * (float)Math.PI - 0.2F) * f2) * 5.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(f3, 1.0F, 0.0F, 0.0F);
      }

   }

   private float getFOVModifier(float partialTicks, boolean useFOVSetting) {
      Entity entity = this.mc.getRenderViewEntity();
      float f = 70.0F;
      if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).getHealth() <= 0.0F) {
         float f1 = (float)((EntityLivingBase)entity).deathTime + partialTicks;
         f /= (1.0F - 500.0F / (f1 + 500.0F)) * 2.0F + 1.0F;
      }

      IBlockState iblockstate = ActiveRenderInfo.getBlockStateAtEntityViewpoint(this.mc.world, entity, partialTicks);
      if (iblockstate.getMaterial() == Material.WATER) {
         f = f * 60.0F / 70.0F;
      }

      return f;
   }
}
