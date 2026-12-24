package net.silentchaos512.scalinghealth.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.Mth;

/**
 * 1.12 ParticleSH: the firework spark sprites (1.12 particle sheet row 10, column 7 down to 0 over its life) tinted, 10 ticks, no
 * collision, gravity 0.1 / 20 per tick. Its render scale is 1.5 * (age + partialTicks) / maxAge * 32 clamped to 1.
 */
public class ParticleSH extends TextureSheetParticle {
   public static final int MAX_AGE = 10;
   public static final int MAX_SCALE = 1;
   private final SpriteSet sprites;
   private final float particleGravity = 0.1F;

   public ParticleSH(ClientLevel world, double posX, double posY, double posZ, double motionX, double motionY, double motionZ, float scale, int maxAge,
      float red, float green, float blue, SpriteSet sprites) {
      super(world, posX, posY, posZ, 0.0, 0.0, 0.0);
      this.sprites = sprites;
      this.xd = motionX;
      this.yd = motionY;
      this.zd = motionZ;
      this.rCol = red;
      this.gCol = green;
      this.bCol = blue;
      this.quadSize = 0.1F * scale;
      this.lifetime = maxAge;
      this.hasPhysics = false;
      this.setSprite(sprites.get(7, 7));
   }

   @Override
   public void tick() {
      if (this.age++ >= this.lifetime) {
         this.remove();
      }
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.move(this.xd, this.yd, this.zd);
      this.yd = this.yd - (double)(this.particleGravity / 20.0F);
      this.setSprite(this.sprites.get(Mth.clamp(7 - 7 * this.age / this.lifetime, 0, 7), 7));
   }

   @Override
   public float getQuadSize(float partialTicks) {
      float f = 1.5F * ((float)this.age + partialTicks) / (float)this.lifetime * 32.0F;
      return 0.1F * Mth.clamp(f, 0.0F, 1.0F);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<ColorParticleOption> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(ColorParticleOption type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         return new ParticleSH(level, x, y, z, dx, dy, dz, 1.0F, MAX_AGE, type.getRed(), type.getGreen(), type.getBlue(), this.sprites);
      }
   }
}
