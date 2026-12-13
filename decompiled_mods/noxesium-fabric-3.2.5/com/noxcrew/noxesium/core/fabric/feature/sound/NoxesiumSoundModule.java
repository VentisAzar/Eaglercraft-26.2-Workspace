package com.noxcrew.noxesium.core.fabric.feature.sound;

import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import org.jetbrains.annotations.Nullable;

public class NoxesiumSoundModule extends NoxesiumFeature {
   private final Map<Integer, NoxesiumSoundInstance> sounds = new HashMap<>();

   public void play(int id, NoxesiumSoundInstance instance, boolean ignoreIfPlaying) {
      SoundManager soundManager = Minecraft.getInstance().getSoundManager();
      NoxesiumSoundInstance currentSound = this.getSound(id);
      if (currentSound == null || !ignoreIfPlaying) {
         if (currentSound != null) {
            soundManager.stop(currentSound);
            this.sounds.remove(id);
         }

         this.removeFinishedSounds();
         this.sounds.put(id, instance);
         soundManager.play(instance);
      }
   }

   public void onTransfer() {
      super.onTransfer();
      SoundManager soundManager = Minecraft.getInstance().getSoundManager();
      this.sounds.values().forEach(soundManager::stop);
      this.sounds.clear();
   }

   @Nullable
   public NoxesiumSoundInstance getSound(int id) {
      NoxesiumSoundInstance soundInstance = this.sounds.get(id);
      if (soundInstance == null) {
         return null;
      } else if (hasFinished(soundInstance)) {
         this.sounds.remove(id);
         return null;
      } else {
         return soundInstance;
      }
   }

   public void stopSound(int id) {
      NoxesiumSoundInstance sound = this.getSound(id);
      if (sound != null) {
         SoundManager soundManager = Minecraft.getInstance().getSoundManager();
         soundManager.stop(sound);
         this.sounds.remove(id);
      }
   }

   private void removeFinishedSounds() {
      this.sounds.values().removeIf(NoxesiumSoundModule::hasFinished);
   }

   private static boolean hasFinished(NoxesiumSoundInstance instance) {
      return instance.isStopped() ? true : !Minecraft.getInstance().getSoundManager().isActive(instance);
   }
}
