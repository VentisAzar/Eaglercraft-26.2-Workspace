package glitchcore.event.client;

import glitchcore.event.Event;
import java.util.function.BiConsumer;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

public class RegisterParticleSpritesEvent<T extends ParticleOptions> extends Event {
   private final BiConsumer<ParticleType<T>, RegisterParticleSpritesEvent.SpriteParticleRegistration<T>> registerSpriteSetFunc;

   public RegisterParticleSpritesEvent(BiConsumer<ParticleType<T>, RegisterParticleSpritesEvent.SpriteParticleRegistration<T>> registerSpriteSetFunc) {
      this.registerSpriteSetFunc = registerSpriteSetFunc;
   }

   public void registerSpriteSet(ParticleType<T> type, RegisterParticleSpritesEvent.SpriteParticleRegistration<T> registration) {
      this.registerSpriteSetFunc.accept(type, registration);
   }

   public interface SpriteParticleRegistration<T extends ParticleOptions> {
      ParticleProvider<T> create(SpriteSet var1);
   }
}
