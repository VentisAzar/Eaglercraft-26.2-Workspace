package dev.imb11.sounds.api.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.imb11.mru.LoaderUtils;
import dev.imb11.mru.RegistryUtils;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.util.MixinStatics;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.DropdownStringControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;

public class ConfiguredSound {
   public static final Codec<ConfiguredSound> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(ConfiguredSound::getId),
            Identifier.CODEC.fieldOf("soundEvent").forGetter(sound -> sound.soundEvent),
            Codec.BOOL.fieldOf("shouldPlay").forGetter(ConfiguredSound::shouldPlay),
            Codec.FLOAT.fieldOf("pitch").forGetter(ConfiguredSound::getPitch),
            Codec.FLOAT.fieldOf("volume").forGetter(ConfiguredSound::getVolume)
         )
         .apply(instance, ConfiguredSound::new)
   );
   public final String id;
   public boolean enabled;
   public Identifier soundEvent;
   public float pitch = 1.0F;
   public float volume = 1.0F;
   private float _pendingPitch = 1.0F;
   private float _pendingVolume = 1.0F;
   private Identifier _pendingSoundEvent;
   protected static long lastShownToast = -1L;

   public ConfiguredSound(String id, Identifier soundEvent, boolean enabled, float pitch, float volume) {
      this.enabled = enabled;
      this.soundEvent = soundEvent;
      this.pitch = pitch;
      this.volume = volume;
      this._pendingPitch = pitch;
      this._pendingVolume = volume;
      this._pendingSoundEvent = this.soundEvent;
      this.id = id;
   }

   public ConfiguredSound(String id, Reference<SoundEvent> soundEvent, boolean enabled, float pitch, float volume) {
      this(id, soundEvent.key().identifier(), enabled, pitch, volume);
   }

   public ConfiguredSound(String id, SoundEvent soundEvent, boolean enabled, float pitch, float volume) {
      this(id, soundEvent.location(), enabled, pitch, volume);
   }

   public ConfiguredSound(String id, Holder<SoundEvent> soundEvent, boolean enabled, float pitch, float volume) {
      this(id, (SoundEvent)soundEvent.value(), enabled, pitch, volume);
   }

   private <T extends ConfiguredSound> ArrayList<Option<?>> createDefaultOptions(T defaults) {
      Option<Float> volumeOpt = Option.createBuilder()
         .name(Component.translatable("sounds.config.volume.name"))
         .description(OptionDescription.createBuilder().text(new Component[]{Component.translatable("sounds.config.volume.description")}).build())
         .binding(defaults.volume, () -> this.volume, val -> this.volume = val)
         .listener((opt, val) -> this._pendingVolume = val)
         .controller(opt -> ((FloatSliderControllerBuilder)FloatSliderControllerBuilder.create(opt).step(0.1F)).range(0.0F, 2.0F))
         .build();
      Option<Float> pitchOpt = Option.createBuilder()
         .name(Component.translatable("sounds.config.pitch.name"))
         .description(OptionDescription.createBuilder().text(new Component[]{Component.translatable("sounds.config.pitch.description")}).build())
         .binding(defaults.pitch, () -> this.pitch, val -> this.pitch = val)
         .listener((opt, val) -> this._pendingPitch = val)
         .controller(opt -> ((FloatSliderControllerBuilder)FloatSliderControllerBuilder.create(opt).step(0.1F)).range(0.0F, 2.0F))
         .build();
      Option<String> soundEventOpt = Option.createBuilder()
         .name(Component.translatable("sounds.config.event.name"))
         .description(OptionDescription.createBuilder().text(new Component[]{Component.translatable("sounds.config.event.description")}).build())
         .binding(defaults.soundEvent.toString(), () -> this.soundEvent.toString(), val -> this.soundEvent = Identifier.parse(val))
         .listener((opt, val) -> this._pendingSoundEvent = Identifier.parse(val))
         .controller(
            opt -> DropdownStringControllerBuilder.create(opt)
               .allowAnyValue(false)
               .allowEmptyValue(false)
               .values(MixinStatics.FOUND_SOUND_EVENTS.stream().map(Identifier::toString).toList())
         )
         .build();
      return new ArrayList<>(List.of(volumeOpt, pitchOpt, soundEventOpt));
   }

   public <T extends ConfiguredSound> ArrayList<Option<?>> addExtraOptions(T defaults) {
      return new ArrayList<>();
   }

   public ButtonOption getPreviewButton() {
      return ButtonOption.createBuilder()
         .name(Component.translatable("sounds.config.preview.name", new Object[]{""}))
         .description(OptionDescription.of(new Component[]{Component.translatable("sounds.config.preview.option.description")}))
         .action((a, b) -> this.playPreviewSound())
         .build();
   }

   public OptionGroup getOptionGroup(ConfiguredSound defaults) {
      ArrayList<Option<?>> defaultOptions = this.createDefaultOptions(defaults);
      ArrayList<Option<?>> extraOptions = this.addExtraOptions(defaults);
      ArrayList<Option<?>> allOptions = new ArrayList<>(defaultOptions);
      allOptions.addAll(extraOptions);
      Option<Boolean> shouldPlay = Option.createBuilder()
         .name(Component.translatable("sounds.config.shouldPlay.option"))
         .description(OptionDescription.createBuilder().text(new Component[]{Component.translatable("sounds.config.shouldPlay.option.description")}).build())
         .binding(defaults.enabled, () -> this.enabled, val -> this.enabled = val)
         .listener((opt, val) -> allOptions.forEach(option -> option.setAvailable(val)))
         .controller(opt -> BooleanControllerBuilder.create(opt).coloured(true).yesNoFormatter())
         .build();
      return OptionGroup.createBuilder()
         .name(Component.translatable("sounds.config." + this.id + ".option").withStyle(ChatFormatting.UNDERLINE))
         .description(
            OptionDescription.createBuilder().text(new Component[]{Component.translatable("sounds.config." + this.id + ".option.description")}).build()
         )
         .option(this.getPreviewButton())
         .option(shouldPlay)
         .options(allOptions)
         .collapsed(true)
         .build();
   }

   public final SoundEvent fetchSoundEvent(Identifier location) {
      return (SoundEvent)RegistryUtils.getSoundEventRegistry(Minecraft.getInstance().level).apply(location);
   }

   public void playSound() {
      this.playSound(false);
   }

   public void playSound(boolean subtitle) {
      if (this.enabled) {
         try {
            this.playSound(this.soundEvent, this.pitch, this.volume, subtitle);
         } catch (Exception ignored) {
            ignored.printStackTrace();
            if (System.currentTimeMillis() > lastShownToast + 5000L) {
               lastShownToast = System.currentTimeMillis();
               Minecraft client = Minecraft.getInstance();
               ToastManager toastManager = client.gui.toastManager();
               toastManager.addToast(
                  new SystemToast(
                     SystemToastId.WORLD_ACCESS_FAILURE,
                     Component.translatable("sounds.config.play.error.title"),
                     Component.translatable("sounds.config.play.error.description", new Object[]{this.getId()})
                  )
               );
            }
         }
      }
   }

   private void playPreviewSound() {
      try {
         this.playSound(this._pendingSoundEvent, this._pendingPitch, this._pendingVolume, false);
      } catch (Exception ignored) {
         if (System.currentTimeMillis() > lastShownToast + 5000L) {
            lastShownToast = System.currentTimeMillis();
            Minecraft client = Minecraft.getInstance();
            ToastManager toastManager = client.gui.toastManager();
            toastManager.addToast(
               new SystemToast(
                  SystemToastId.WORLD_ACCESS_FAILURE,
                  Component.translatable("sounds.config.preview.error.title"),
                  Component.translatable("sounds.config.preview.error.description")
               )
            );
         }
      }
   }

   private void playSound(Identifier soundEvent, float pitch, float volume, boolean subtitle) {
      this.playSound(soundEvent, pitch, volume, BlockPos.ZERO, subtitle);
   }

   private void playSound(Identifier soundEvent, float pitch, float volume, BlockPos pos, boolean subtitle) {
      Attenuation attenuation = Attenuation.LINEAR;
      if (LoaderUtils.isModInstalled("sound_physics_perfected") && Minecraft.getInstance().player != null) {
         attenuation = Attenuation.NONE;
      }

      this.playSound(
         new ConfiguredSimpleSoundInstance(
            soundEvent, SoundSource.UI, volume, pitch, SoundsClient.RANDOM, false, 0, attenuation, pos.getX(), pos.getY(), pos.getZ(), true, subtitle
         )
      );
   }

   @Nullable
   public ConfiguredSimpleSoundInstance getSoundInstance() {
      if (this.enabled) {
         try {
            SoundEvent event = (SoundEvent)RegistryUtils.getSoundEventRegistry(Minecraft.getInstance().level).apply(this.soundEvent);
            return ConfiguredSimpleSoundInstance.forUI(event, this.pitch, this.volume);
         } catch (Exception ignored) {
            return null;
         }
      } else {
         return null;
      }
   }

   public void playSound(ConfiguredSimpleSoundInstance soundInstance) {
      if (this.enabled) {
         Minecraft.getInstance().getSoundManager().play(soundInstance);
      }
   }

   public void stopSound(ConfiguredSimpleSoundInstance soundInstance) {
      if (this.enabled) {
         Minecraft.getInstance().getSoundManager().stop(soundInstance);
      }
   }

   public boolean shouldPlay() {
      return this.enabled;
   }

   public Identifier getSoundEvent() {
      return this.soundEvent;
   }

   public float getPitch() {
      return this.pitch;
   }

   public float getVolume() {
      return this.volume;
   }

   public String getId() {
      return this.id;
   }
}
