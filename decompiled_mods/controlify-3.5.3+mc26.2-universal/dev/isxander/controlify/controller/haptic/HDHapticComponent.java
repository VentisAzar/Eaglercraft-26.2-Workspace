package dev.isxander.controlify.controller.haptic;

import com.mojang.blaze3d.audio.SoundBuffer;
import dev.isxander.controlify.config.settings.profile.HDHapticSettings;
import dev.isxander.controlify.controller.impl.ECSComponentImpl;
import dev.isxander.controlify.mixins.feature.hdhaptics.SoundBufferAccessor;
import dev.isxander.controlify.mixins.feature.hdhaptics.SoundEngineAccessor;
import dev.isxander.controlify.mixins.feature.hdhaptics.SoundManagerAccessor;
import dev.isxander.controlify.utils.CUtil;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

public class HDHapticComponent extends ECSComponentImpl {
   public static final Identifier ID = CUtil.rl("hd_haptics");
   private Consumer<CompleteSoundData> playHapticConsumer;
   private final RandomSource randomSource = RandomSource.create();
   private static final SoundBufferLibrary hapticBufferLibrary = new SoundBufferLibrary(Minecraft.getInstance().getResourceManager());
   private static final Map<Identifier, CompleteSoundData> hapticData = new HashMap<>();

   public void playHaptic(Identifier haptic) {
      if (this.settings().enabled && this.playHapticConsumer != null) {
         this.getSoundData(haptic, hapticBufferLibrary.getCompleteBuffer(haptic)).thenAccept(this.playHapticConsumer).exceptionally(throwable -> {
            throwable.printStackTrace();
            return null;
         });
      }
   }

   public void playHaptic(SoundEvent sound) {
      Identifier location = Minecraft.getInstance().getSoundManager().getSoundEvent(sound.location()).getSound(this.randomSource).getLocation();
      SoundManager soundManager = Minecraft.getInstance().getSoundManager();
      SoundEngine soundEngine = ((SoundManagerAccessor)soundManager).controlify$getSoundEngine();
      SoundBufferLibrary bufferLibrary = ((SoundEngineAccessor)soundEngine).controlify$getSoundBuffers();
      Identifier soundId = location.withPrefix("sounds/").withSuffix(".ogg");
      this.getSoundData(soundId, bufferLibrary.getCompleteBuffer(soundId)).thenAccept(this.playHapticConsumer).exceptionally(throwable -> {
         throwable.printStackTrace();
         return null;
      });
   }

   public void acceptPlayHaptic(Consumer<CompleteSoundData> consumer) {
      this.playHapticConsumer = consumer;
   }

   private CompletableFuture<CompleteSoundData> getSoundData(Identifier id, CompletableFuture<SoundBuffer> sound) {
      return sound.thenApply(soundBuffer -> hapticData.computeIfAbsent(id, key -> {
         SoundBufferAccessor accessor = (SoundBufferAccessor)soundBuffer;
         ByteBuffer bytes = accessor.controlify$getData();
         AudioFormat format = accessor.controlify$getFormat();
         if (bytes == null) {
            return null;
         }

         bytes.rewind();
         byte[] audio = new byte[bytes.remaining()];
         bytes.get(audio);
         return new CompleteSoundData(audio, format);
      }));
   }

   public HDHapticSettings settings() {
      return this.controller().settings().hdHaptic;
   }

   public HDHapticSettings defaultSettings() {
      return this.controller().defaultSettings().hdHaptic;
   }

   @Override
   public Identifier id() {
      return ID;
   }
}
