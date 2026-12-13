package biomesoplenty.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SteamParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   SteamParticle(
      ClientLevel p_105856_, double p_105857_, double p_105858_, double p_105859_, double p_105860_, double p_105861_, double p_105862_, SpriteSet sprites
   ) {
      super(p_105856_, p_105857_, p_105858_, p_105859_, sprites.first());
      this.sprites = sprites;
      this.scale(2.0F);
      this.setSize(0.25F, 0.25F);
      this.lifetime = this.random.nextInt(250) + 50;
      this.setSpriteFromAge(sprites);
      this.gravity = 3.0E-6F;
      this.xd = p_105860_;
      this.yd = p_105861_ + this.random.nextFloat() / 500.0F;
      this.zd = p_105862_;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
         this.setSpriteFromAge(this.sprites);
         this.xd = this.xd + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
         this.zd = this.zd + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
         if (this.age >= this.lifetime - 60 && this.alpha > 0.01F) {
            this.alpha -= 0.01F;
         }
      } else {
         this.remove();
      }
   }

   public Layer getLayer() {
      return Layer.TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet sprite) {
         this.sprite = sprite;
      }

      public Particle createParticle(
         SimpleParticleType type, ClientLevel level, double xo, double yo, double zo, double xd, double yd, double zd, RandomSource random
      ) {
         SteamParticle steamparticle = new SteamParticle(level, xo, yo, zo, xd, yd, zd, this.sprite);
         steamparticle.setAlpha(0.5F);
         return steamparticle;
      }
   }
}
