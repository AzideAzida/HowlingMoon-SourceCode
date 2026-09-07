package com.raz.howlingmoon.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityParticleFXInfrared extends Particle {
   private static final ResourceLocation texture = new ResourceLocation("howlingmoon:particles/scent");

   public EntityParticleFXInfrared(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, float red, float green, float blue) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
      this.particleRed = red;
      this.particleGreen = green;
      this.particleBlue = blue;
      this.particleAlpha = 0.1F;
      this.setSize(0.02F, 0.02F);
      this.motionX *= (double)0.0F;
      this.motionY *= (double)0.0F;
      this.motionZ *= (double)0.0F;
      this.particleMaxAge = 10;
      TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(texture.toString());
      this.setParticleTexture(sprite);
   }

   public boolean shouldDisableDepth() {
      return true;
   }

   public int getFXLayer() {
      return 1;
   }
}
