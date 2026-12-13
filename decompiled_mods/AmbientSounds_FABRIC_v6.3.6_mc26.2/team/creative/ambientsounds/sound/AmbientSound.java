package team.creative.ambientsounds.sound;

import com.google.gson.annotations.JsonAdapter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.LoopingAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.client.sounds.LoopingAudioStream.AudioStreamProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import team.creative.ambientsounds.AmbientSounds;
import team.creative.ambientsounds.condition.AmbientCondition;
import team.creative.ambientsounds.condition.AmbientSelection;
import team.creative.ambientsounds.condition.AmbientSelectionMulti;
import team.creative.ambientsounds.condition.AmbientVolume;
import team.creative.ambientsounds.engine.AmbientEngine;
import team.creative.ambientsounds.engine.AmbientEngineLoadException;
import team.creative.ambientsounds.entity.AmbientEntityCondition;
import team.creative.ambientsounds.environment.AmbientEnvironment;
import team.creative.ambientsounds.mixin.SoundBufferLibraryAccessor;
import team.creative.creativecore.client.render.text.DebugTextRenderer;
import team.creative.creativecore.client.sound.SpecialSoundInstance;
import team.creative.creativecore.common.config.api.CreativeConfig.DecimalRange;
import team.creative.creativecore.common.util.mc.ResourceUtils;

public class AmbientSound extends AmbientCondition {
   private static final Random RANDOM = new Random();
   private static final List<Field> COPYFIELDS = new ArrayList<>();
   @DecimalRange(min = 0.0, max = 1.0)
   public transient double volumeSetting;
   public String name;
   public transient String fullName;
   public Identifier[] files;
   public double[] chances;
   @JsonAdapter(AmbientEntityCondition.StringJson.class)
   public String[] category;
   public transient AmbientSound.SoundStream stream1;
   public transient AmbientSound.SoundStream stream2;
   protected transient boolean active;
   protected transient float cachedAimedConditionVolume;
   protected transient float cachedAimedOutputVolume;
   protected transient AmbientVolume aimedVolume;
   protected transient float currentConditionVolume;
   protected transient float currentOutputVolume;
   protected transient float aimedPitch;
   protected transient int transition;
   protected transient int transitionTime;
   protected transient int pauseTimer;
   protected transient AmbientSoundProperties currentPropertries;
   protected transient AmbientEngine engine;
   protected transient List<AmbientSoundCategory> categories;

   public AmbientSound() {
      for (Class clazz = AmbientSound.class; clazz != Object.class; clazz = clazz.getSuperclass()) {
         for (Field field : clazz.getDeclaredFields()) {
            if (!Modifier.isPrivate(field.getModifiers()) && !Modifier.isFinal(field.getModifiers())) {
               COPYFIELDS.add(field);
            }
         }
      }

      this.volumeSetting = 1.0;
      this.pauseTimer = -1;
   }

   public static SoundSource getSoundSource(String name) {
      if (AmbientSounds.CONFIG.useSoundMasterSource) {
         return SoundSource.MASTER;
      }

      if (name == null) {
         return SoundSource.AMBIENT;
      }

      for (int i = 0; i < SoundSource.values().length; i++) {
         if (SoundSource.values()[i].getName().equals(name)) {
            return SoundSource.values()[i];
         }
      }

      return SoundSource.AMBIENT;
   }

   @Override
   public void init(AmbientEngine engine) throws AmbientEngineLoadException {
      if (this.files != null && this.files.length != 0) {
         super.init(engine);
         this.engine = engine;
         if (this.chances == null) {
            this.chances = new double[this.files.length];
            Arrays.fill(this.chances, 1.0 / this.files.length);
         } else if (this.chances.length != this.files.length) {
            double[] newChances = new double[this.files.length];

            for (int i = 0; i < newChances.length; i++) {
               if (this.chances.length > i) {
                  newChances[i] = this.chances[i];
               } else {
                  newChances[i] = 1.0 / this.files.length;
               }
            }

            this.chances = newChances;
         }

         if (this.category != null && this.category.length > 0) {
            this.categories = new ArrayList<>();

            for (int i = 0; i < this.category.length; i++) {
               AmbientSoundCategory cat = engine.getSoundCategory(this.category[i]);
               if (cat != null) {
                  this.categories.add(cat);
               } else {
                  AmbientSounds.LOGGER.error("Could not find sound category {} for {}.", this.category[i], this.fullName);
               }
            }
         }
      } else {
         throw new RuntimeException("Invalid sound " + this.name + " which does not contain any sound file");
      }
   }

   protected int getRandomFile() {
      return this.files.length == 1 ? 0 : RANDOM.nextInt(this.files.length);
   }

   protected int getRandomFileExcept(int i) {
      if (this.files.length == 2) {
         return i == 0 ? 1 : 0;
      }

      int index = RANDOM.nextInt(this.files.length - 1);
      if (index >= i) {
         index++;
      }

      return index;
   }

   public boolean fastTick(AmbientEnvironment env) {
      if (this.currentConditionVolume < this.cachedAimedConditionVolume) {
         this.currentConditionVolume = (float)(
            this.currentConditionVolume
               + Math.min(this.currentPropertries.getFadeInVolume(this.engine), this.cachedAimedConditionVolume - this.currentConditionVolume)
         );
      } else if (this.currentConditionVolume > this.cachedAimedConditionVolume) {
         this.currentConditionVolume = (float)(
            this.currentConditionVolume
               - Math.min(this.currentPropertries.getFadeOutVolume(this.engine), this.currentConditionVolume - this.cachedAimedConditionVolume)
         );
      }

      if (this.currentOutputVolume < this.cachedAimedOutputVolume) {
         this.currentOutputVolume = (float)(
            this.currentOutputVolume + Math.min(this.currentPropertries.getFadeInVolume(this.engine), this.cachedAimedOutputVolume - this.currentOutputVolume)
         );
      } else if (this.currentOutputVolume > this.cachedAimedOutputVolume) {
         this.currentOutputVolume = (float)(
            this.currentOutputVolume - Math.min(this.currentPropertries.getFadeOutVolume(this.engine), this.currentOutputVolume - this.cachedAimedOutputVolume)
         );
      }

      if (this.isPlaying()) {
         if (this.inTransition()) {
            this.stream1.transitionVolume = 1.0 - (double)this.transition / this.transitionTime;
            this.stream2.transitionVolume = (double)this.transition / this.transitionTime;
            if (this.transition >= this.transitionTime) {
               this.engine.soundEngine.stop(this.stream1);
               this.stream1 = this.stream2;
               this.stream2 = null;
            }

            this.transition++;
         } else {
            if (this.stream1.duration == -1 && this.currentPropertries.length != null) {
               this.stream1.duration = (int)this.currentPropertries.length.randomValue();
            } else if (this.stream1.duration > 0 && this.currentPropertries.length == null) {
               this.stream1.duration = -1;
            }

            this.stream1.transitionVolume = 1.0;
            if (this.currentPropertries.length != null) {
               if (this.currentPropertries.pause != null || this.files.length <= 1) {
                  int fadeOutTime = (int)Math.ceil(this.cachedAimedConditionVolume / this.currentPropertries.getFadeOutVolume(this.engine));
                  if (this.stream1.remaining() <= 0) {
                     this.engine.soundEngine.stop(this.stream1);
                     this.stream1 = null;
                     this.pauseTimer = -1;
                  } else if (fadeOutTime > this.stream1.remaining()) {
                     this.stream1.transitionVolume = this.stream1.remaining() / fadeOutTime;
                  }
               } else if (this.stream1.remaining() <= 0) {
                  this.transition = 0;
                  this.stream2 = this.playTransition(this.getRandomFileExcept(this.stream1.index), env);
                  this.transitionTime = this.currentPropertries.transition != null ? this.currentPropertries.transition : 60;
               }
            }
         }

         if (this.stream1 != null) {
            if (this.stream1.pitch < this.aimedPitch) {
               this.stream1.pitch = this.stream1.pitch + Math.min(this.currentPropertries.getFadeInPitch(this.engine), this.aimedPitch - this.stream1.pitch);
            } else if (this.stream1.pitch > this.aimedPitch) {
               this.stream1.pitch = this.stream1.pitch - Math.min(this.currentPropertries.getFadeOutPitch(this.engine), this.stream1.pitch - this.aimedPitch);
            }

            this.stream1.ticksPlayed++;
         }

         if (this.stream2 != null) {
            if (this.stream2.pitch < this.aimedPitch) {
               this.stream2.pitch = this.stream2.pitch + Math.min(this.currentPropertries.getFadeInPitch(this.engine), this.aimedPitch - this.stream2.pitch);
            } else if (this.stream2.pitch > this.aimedPitch) {
               this.stream2.pitch = this.stream2.pitch - Math.min(this.currentPropertries.getFadeOutPitch(this.engine), this.stream2.pitch - this.aimedPitch);
            }

            this.stream2.ticksPlayed++;
         }
      } else {
         if (this.stream2 != null) {
            this.engine.soundEngine.stop(this.stream2);
            this.stream2 = null;
         }

         if (this.pauseTimer == -1 && this.currentPropertries.pause != null) {
            this.pauseTimer = (int)this.currentPropertries.pause.randomValue();
         }

         if (this.pauseTimer <= 0) {
            this.stream1 = this.play(this.getRandomFile(), env);
         } else {
            this.pauseTimer--;
         }
      }

      return this.isAudible();
   }

   @Override
   public AmbientSelection value(AmbientEnvironment env) {
      if (this.volumeSetting == 0.0) {
         return null;
      }

      AmbientSelection value = super.value(env);
      if (value != null && this.categories != null) {
         List<AmbientSelection> collected = new ArrayList<>();

         for (AmbientSoundCategory cat : this.categories) {
            if (cat.selection == null) {
               return null;
            }

            collected.add(cat.selection);
         }

         value = new AmbientSelectionMulti(value, collected);
      }

      return value;
   }

   public boolean isAudible() {
      return this.cachedAimedConditionVolume > 0.0F || this.currentConditionVolume > 0.0F || this.currentOutputVolume > 0.0F;
   }

   public boolean tick(AmbientEnvironment env, AmbientSelection selection) {
      if (selection != null) {
         AmbientSelection soundSelection = this.value(env);
         if (soundSelection != null) {
            AmbientSelection last = selection.last();
            last.subSelection = soundSelection;
            this.aimedVolume = selection;
            this.cachedAimedConditionVolume = (float)selection.conditionVolume();
            this.cachedAimedOutputVolume = (float)(this.aimedVolume.volume() * this.volumeSetting * env.dimension.volumeSetting * AmbientSounds.CONFIG.volume);
            this.currentPropertries = selection.getProperties();
            last.subSelection = null;
            this.aimedPitch = Mth.clamp(this.currentPropertries.getPitch(env), 0.5F, 2.0F);
         } else {
            this.aimedVolume = AmbientVolume.SILENT;
            this.cachedAimedConditionVolume = this.cachedAimedOutputVolume = 0.0F;
         }
      } else {
         this.aimedVolume = AmbientVolume.SILENT;
         this.cachedAimedConditionVolume = this.cachedAimedOutputVolume = 0.0F;
      }

      return this.isAudible();
   }

   protected AmbientSound.SoundStream play(int index, AmbientEnvironment env) {
      AmbientSound.SoundStream stream = new AmbientSound.SoundStream(index);
      stream.pitch = this.aimedPitch;
      if (this.currentPropertries.length != null) {
         stream.duration = (int)this.currentPropertries.length.randomValue();
      }

      this.engine.soundEngine.play(stream);
      return stream;
   }

   protected AmbientSound.SoundStream playTransition(int index, AmbientEnvironment env) {
      AmbientSound.SoundStream stream = new AmbientSound.SoundStream(index);
      stream.pitch = this.aimedPitch;
      if (this.currentPropertries.length != null) {
         stream.duration = (int)this.currentPropertries.length.randomValue();
      }

      stream.transitionVolume = 0.0;
      stream.effectiveVolume = (float)stream.combinedVolume();
      this.engine.soundEngine.play(stream);
      return stream;
   }

   public boolean isPlaying() {
      return this.stream1 != null;
   }

   public boolean inTransition() {
      return this.stream1 != null && this.stream2 != null;
   }

   public boolean isActive() {
      return this.active;
   }

   public void activate() {
      this.active = true;
   }

   public void deactivate() {
      this.active = false;
      if (this.stream1 != null) {
         this.engine.soundEngine.stop(this.stream1);
         this.stream1 = null;
      }

      if (this.stream2 != null) {
         this.engine.soundEngine.stop(this.stream2);
         this.stream2 = null;
      }
   }

   public void onSoundFinished() {
      if (this.stream1 != null && this.stream1.finished) {
         this.stream1 = null;
         this.pauseTimer = -1;
      } else {
         this.stream2 = null;
      }
   }

   public boolean loop() {
      return this.currentPropertries.length != null || this.currentPropertries.pause == null && this.files.length == 1;
   }

   @Override
   public String toString() {
      StringBuilder builder = new StringBuilder(this.name);
      if (this.stream1 != null) {
         builder.append("[" + this.stream1 + "]");
      }

      if (this.stream2 != null) {
         builder.append("[" + this.stream2 + "]");
      }

      if (this.inTransition()) {
         builder.append("t: " + this.transition + "/" + this.transitionTime);
      }

      return builder.toString();
   }

   public AmbientSound copy() {
      AmbientSound copy = new AmbientSound();

      for (Field field : COPYFIELDS) {
         try {
            field.set(copy, field.get(this));
         } catch (IllegalArgumentException | IllegalAccessException e) {
            e.printStackTrace();
         }
      }

      return copy;
   }

   public class SoundStream implements TickableSoundInstance, SpecialSoundInstance {
      private static final RandomSource rand = RandomSource.createThreadLocalInstance();
      public final int index;
      public final Identifier identifier;
      public float effectiveVolume;
      public double transitionVolume = 1.0;
      public Sound sound;
      public double pitch;
      public int duration = -1;
      public int ticksPlayed = 0;
      private boolean finished = false;
      private boolean playedOnce;
      public final SoundSource category;

      public SoundStream(int index) {
         this.index = index;
         this.identifier = AmbientSound.this.files[index];
         this.category = AmbientSound.getSoundSource(AmbientSound.this.currentPropertries.channel);
         this.effectiveVolume = (float)this.combinedVolume();
      }

      public boolean loop() {
         return AmbientSound.this.loop();
      }

      public int remaining() {
         return this.duration - this.ticksPlayed;
      }

      public double conditionVolume() {
         return AmbientSound.this.currentConditionVolume;
      }

      public double combinedVolume() {
         return AmbientSound.this.currentOutputVolume * this.transitionVolume;
      }

      public double mute() {
         return AmbientSound.this.currentPropertries.mute == null ? 0.0 : AmbientSound.this.currentPropertries.mute * this.conditionVolume();
      }

      public double mutePriority() {
         return AmbientSound.this.currentPropertries.mutePriority != null ? AmbientSound.this.currentPropertries.mutePriority : 0.0;
      }

      public void onStart() {
         this.finished = false;
         this.playedOnce = false;
      }

      public void onFinished() {
         this.finished = true;
         AmbientSound.this.onSoundFinished();
      }

      public boolean hasPlayedOnce() {
         return this.playedOnce;
      }

      public void setPlayedOnce() {
         this.playedOnce = true;
      }

      public boolean hasFinished() {
         return this.finished;
      }

      @Override
      public String toString() {
         return "l:"
            + this.identifier
            + ",v:"
            + DebugTextRenderer.DECIMAL_FORMAT.format(AmbientSound.this.volume)
            + "("
            + DebugTextRenderer.DECIMAL_FORMAT.format(this.conditionVolume())
            + "),i:"
            + this.index
            + ",p:"
            + this.pitch
            + ",t:"
            + this.ticksPlayed
            + ",d:"
            + this.duration;
      }

      public boolean isLooping() {
         return this.loop();
      }

      public WeighedSoundEvents resolve(SoundManager soundManager) {
         if (this.identifier.equals(SoundManager.INTENTIONALLY_EMPTY_SOUND_LOCATION)) {
            this.sound = SoundManager.INTENTIONALLY_EMPTY_SOUND;
            return SoundManager.INTENTIONALLY_EMPTY_SOUND_EVENT;
         }

         WeighedSoundEvents weighedSoundEvents = soundManager.getSoundEvent(this.identifier);
         if (weighedSoundEvents == null) {
            this.sound = SoundManager.EMPTY_SOUND;
         } else {
            this.sound = weighedSoundEvents.getSound(rand);
         }

         return weighedSoundEvents;
      }

      public Attenuation getAttenuation() {
         return Attenuation.NONE;
      }

      public SoundSource getSource() {
         return this.category;
      }

      public float getPitch() {
         return (float)this.pitch;
      }

      public int getDelay() {
         return 0;
      }

      public Sound getSound() {
         return this.sound;
      }

      public Identifier getIdentifier() {
         return this.identifier;
      }

      public float getVolume() {
         return this.effectiveVolume;
      }

      public double getX() {
         return 0.0;
      }

      public double getY() {
         return 0.0;
      }

      public double getZ() {
         return 0.0;
      }

      public boolean isStopped() {
         return false;
      }

      public void tick() {
      }

      public boolean isRelative() {
         return true;
      }

      public boolean canStartSilent() {
         return true;
      }

      public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean looping) {
         return CompletableFuture.supplyAsync(
            () -> {
               try {
                  final Resource resource = ((SoundBufferLibraryAccessor)loader).getResourceManager().getResourceOrThrow(id);
                  InputStream inputstream = resource.open();
                  return (AudioStream)(looping
                     ? new LoopingAudioStream(
                        new AudioStreamProvider() {
                           boolean first = true;

                           public AudioStream create(InputStream inputstream) throws IOException {
                              try {
                                 JOrbisAudioStream stream = new JOrbisAudioStream(inputstream);
                                 if (this.first
                                    && AmbientSound.this.currentPropertries.randomOffset
                                    && AmbientSounds.CONFIG.playSoundWithOffset
                                    && !((OggAudioStreamExtended)stream).setPositionRandomly(ResourceUtils.length(PackType.CLIENT_RESOURCES, resource, id), id)
                                    )
                                  {
                                    inputstream.reset();
                                    stream = new JOrbisAudioStream(inputstream);
                                 }

                                 this.first = false;
                                 return stream;
                              } catch (Exception e2) {
                                 inputstream.reset();
                                 return new JOrbisAudioStream(inputstream);
                              }
                           }
                        },
                        inputstream
                     )
                     : new JOrbisAudioStream(inputstream));
               } catch (IOException ioexception) {
                  AmbientSounds.LOGGER.error(ioexception);
                  throw new CompletionException(ioexception);
               }
            },
            Util.nonCriticalIoPool()
         );
      }

      public void collectDetails(DebugTextRenderer text) {
         text.text("[");
         text.detail("n", this.identifier);
         text.detail("v", this.effectiveVolume);
         text.detail("cv", this.conditionVolume());
         text.detail("i", this.index);
         text.detail("p", this.pitch);
         text.detail("t", this.ticksPlayed);
         text.detail("d", this.duration);
         text.text("]");
      }
   }
}
