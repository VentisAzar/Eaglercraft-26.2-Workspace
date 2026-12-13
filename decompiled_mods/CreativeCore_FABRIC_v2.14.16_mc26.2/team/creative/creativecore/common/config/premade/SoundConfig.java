package team.creative.creativecore.common.config.premade;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class SoundConfig {
   public Identifier event;
   public float volume;
   public float pitch;

   public SoundConfig(Identifier location, float volume, float pitch) {
      this.event = location;
      this.volume = volume;
      this.pitch = pitch;
   }

   public SoundConfig(Identifier location) {
      this(location, 1.0F, 1.0F);
   }

   public SoundEvent getEvent() {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(this.event);
   }

   public void play(Entity entity, SoundSource category) {
      SoundEvent event = this.getEvent();
      if (event != null) {
         entity.level().playSound(null, entity, event, category, this.volume, this.pitch);
      }
   }

   public void play(Level level, double x, double y, double z, SoundSource category) {
      SoundEvent event = this.getEvent();
      if (event != null) {
         level.playSound(null, x, y, z, event, category, this.volume, this.pitch);
      }
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof SoundConfig sound)
         ? super.equals(obj)
         : sound.event.equals(this.event) && sound.volume == this.volume && sound.pitch == this.pitch;
   }
}
