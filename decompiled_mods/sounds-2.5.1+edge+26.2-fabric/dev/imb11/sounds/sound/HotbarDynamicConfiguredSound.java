package dev.imb11.sounds.sound;

import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class HotbarDynamicConfiguredSound extends DynamicConfiguredSound<ItemStack, ItemStackSoundContext> {
   public HotbarDynamicConfiguredSound(String id, Identifier soundEvent, boolean enabled, float pitch, float volume, boolean enableDynamicSounds) {
      super(id, soundEvent, enabled, pitch, volume, enableDynamicSounds);
   }

   public HotbarDynamicConfiguredSound(String id, SoundEvent soundEvent, boolean enabled, float pitch, float volume, boolean enableDynamicSounds) {
      super(id, soundEvent, enabled, pitch, volume, enableDynamicSounds);
   }

   public HotbarDynamicConfiguredSound(String id, Reference<SoundEvent> soundEvent, boolean enabled, float pitch, float volume, boolean enableDynamicSounds) {
      super(id, soundEvent, enabled, pitch, volume, enableDynamicSounds);
   }

   public void playDynamicSound(ItemStack context, ItemStackSoundContext contextHandler) {
      if (!context.isEmpty() || !SoundsConfig.get(UISoundsConfig.class).ignoreEmptyHotbarSlots) {
         super.playDynamicSound(context, contextHandler);
      }
   }
}
