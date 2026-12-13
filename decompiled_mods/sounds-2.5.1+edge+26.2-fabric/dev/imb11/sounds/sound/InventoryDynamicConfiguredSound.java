package dev.imb11.sounds.sound;

import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import dev.imb11.sounds.util.MixinStatics;
import java.util.HashMap;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class InventoryDynamicConfiguredSound extends DynamicConfiguredSound<ItemStack, ItemStackSoundContext> {
   private static HashMap<String, Long> itemTypeCooldownMap = new HashMap<>();

   public InventoryDynamicConfiguredSound(String id, Identifier soundEvent, boolean enabled, float pitch, float volume, boolean enableDynamicSounds) {
      super(id, soundEvent, enabled, pitch, volume, enableDynamicSounds);
   }

   public InventoryDynamicConfiguredSound(String id, SoundEvent soundEvent, boolean enabled, float pitch, float volume, boolean enableDynamicSounds) {
      super(id, soundEvent, enabled, pitch, volume, enableDynamicSounds);
   }

   public InventoryDynamicConfiguredSound(String id, Reference<SoundEvent> soundEvent, boolean enabled, float pitch, float volume, boolean enableDynamicSounds) {
      super(id, soundEvent, enabled, pitch, volume, enableDynamicSounds);
   }

   public void playDynamicSound(ItemStack context, ItemStackSoundContext contextHandler) {
      if ((!context.isEmpty() || !SoundsConfig.get(UISoundsConfig.class).ignoreEmptyInventorySlots) && !MixinStatics.temporarilyDisableInventorySounds) {
         if (!context.isEmpty()) {
            String itemId = context.getItem().getDescriptionId();
            float cooldownDuration = SoundsConfig.get(UISoundsConfig.class).itemSoundCooldown * 1000.0F;
            long currentTime = System.currentTimeMillis();
            if (itemTypeCooldownMap.containsKey(itemId)) {
               long lastPlayedTime = itemTypeCooldownMap.get(itemId);
               if ((float)(currentTime - lastPlayedTime) < cooldownDuration) {
                  return;
               }
            }

            itemTypeCooldownMap.put(itemId, currentTime);
         }

         super.playDynamicSound(context, contextHandler);
      }
   }
}
