package com.geckolib.loading.definition.animation;

import com.geckolib.animation.object.LoopType;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BoneAnimation;
import com.geckolib.cache.animation.keyframeevent.CustomInstructionKeyframeData;
import com.geckolib.cache.animation.keyframeevent.KeyFrameData;
import com.geckolib.cache.animation.keyframeevent.ParticleKeyframeData;
import com.geckolib.cache.animation.keyframeevent.SoundKeyframeData;
import com.geckolib.loading.math.MathParser;
import com.geckolib.object.CompoundException;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record ActorAnimation(
   @Nullable Float animLength,
   @Nullable Either<Boolean, String> loop,
   @Nullable String startDelay,
   @Nullable String loopDelay,
   @Nullable String animTimeUpdate,
   @Nullable String blendWeight,
   @Nullable Boolean overridePrevAnimation,
   @Nullable Map<String, ActorBoneAnimation> boneAnimations,
   @Nullable Map<String, ActorAnimationParticleEffect> particleEffects,
   @Nullable Map<String, ActorAnimationSoundEffect> soundEffects,
   @Nullable Map<String, String> timeline
) {
   public static JsonDeserializer<ActorAnimation> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         Float animLength = JsonUtil.getOptionalFloat(obj, "animation_length");
         Either<Boolean, String> loop = obj.has("loop") && obj.get("loop") instanceof JsonPrimitive primitive
            ? (primitive.isBoolean() ? Either.left(primitive.getAsBoolean()) : Either.right(primitive.getAsString()))
            : null;
         String startDelay = GsonHelper.getAsString(obj, "start_delay", null);
         String loopDelay = GsonHelper.getAsString(obj, "loop_delay", null);
         String animTimeUpdate = GsonHelper.getAsString(obj, "anim_time_update", null);
         String blendWeight = GsonHelper.getAsString(obj, "blend_weight", null);
         Boolean overridePrevAnimation = JsonUtil.getOptionalBoolean(obj, "override_previous_animation");
         Map<String, ActorBoneAnimation> boneAnimations = JsonUtil.jsonObjToMap(
            GsonHelper.getAsJsonObject(obj, "bones", null), context, ActorBoneAnimation.class
         );
         Map<String, ActorAnimationParticleEffect> particleEffects = JsonUtil.jsonObjToMap(
            GsonHelper.getAsJsonObject(obj, "particle_effects", null), context, ActorAnimationParticleEffect.class
         );
         Map<String, ActorAnimationSoundEffect> soundEffects = JsonUtil.jsonObjToMap(
            GsonHelper.getAsJsonObject(obj, "sound_effects", null), context, ActorAnimationSoundEffect.class
         );
         Map<String, String> timeline = JsonUtil.jsonObjToPrimitiveMap(GsonHelper.getAsJsonObject(obj, "timeline", null), context, JsonElement::getAsString);
         return new ActorAnimation(
            animLength,
            loop,
            startDelay,
            loopDelay,
            animTimeUpdate,
            blendWeight,
            overridePrevAnimation,
            boneAnimations,
            particleEffects,
            soundEffects,
            timeline
         );
      };
   }

   public Animation bake(String name, MathParser mathParser) {
      double length = this.animLength != null ? this.animLength.floatValue() : this.calculateUnknownAnimationLength();
      LoopType loopType = this.determineLoopType();
      BoneAnimation[] boneAnimations = this.bakeBoneAnimations(mathParser);
      Animation.KeyframeMarkers keyframeMarkers = this.bakeKeyframeMarkers();
      return Animation.create(name, length, loopType, boneAnimations, keyframeMarkers);
   }

   private BoneAnimation[] bakeBoneAnimations(MathParser mathParser) {
      if (this.boneAnimations == null) {
         return new BoneAnimation[0];
      }

      BoneAnimation[] animations = new BoneAnimation[this.boneAnimations.size()];
      int index = 0;

      for (Entry<String, ActorBoneAnimation> entry : this.boneAnimations.entrySet()) {
         animations[index++] = entry.getValue().bake(entry.getKey(), mathParser);
      }

      return animations;
   }

   private Animation.KeyframeMarkers bakeKeyframeMarkers() {
      if (this.particleEffects == null && this.soundEffects == null && this.timeline == null) {
         return Animation.KeyframeMarkers.EMPTY;
      }

      SoundKeyframeData[] soundKeyframes = this.bakeKeyframeMap(this.soundEffects, SoundKeyframeData[]::new, ActorAnimationSoundEffect::bake);
      ParticleKeyframeData[] particleKeyframes = this.bakeKeyframeMap(this.particleEffects, ParticleKeyframeData[]::new, ActorAnimationParticleEffect::bake);
      CustomInstructionKeyframeData[] timelineKeyframes = this.bakeKeyframeMap(
         this.timeline, CustomInstructionKeyframeData[]::new, (instructions, timestamp) -> new CustomInstructionKeyframeData(timestamp, instructions)
      );
      return new Animation.KeyframeMarkers(soundKeyframes, particleKeyframes, timelineKeyframes);
   }

   private <R, T extends KeyFrameData> T[] bakeKeyframeMap(@Nullable Map<String, R> map, Int2ObjectFunction<T[]> arrayFactory, BiFunction<R, Double, T> bakery) {
      if (map == null) {
         return (T[])((KeyFrameData[])arrayFactory.apply(0));
      }

      T[] array = (T[])arrayFactory.apply(map.size());
      int index = 0;

      for (Entry<String, R> entry : map.entrySet()) {
         array[index++] = (T)bakery.apply(entry.getValue(), this.parseTimestamp(entry.getKey()));
      }

      Arrays.sort(array, Comparator.comparingDouble(KeyFrameData::getTime));
      return array;
   }

   private LoopType determineLoopType() {
      return this.loop == null ? LoopType.PLAY_ONCE : (LoopType)this.loop.map(loop -> loop ? LoopType.LOOP : LoopType.PLAY_ONCE, name -> {
         LoopType loopType = LoopType.fromString(name);
         return loopType == LoopType.DEFAULT ? LoopType.PLAY_ONCE : loopType;
      });
   }

   private double calculateUnknownAnimationLength() {
      double length = 0.0;
      if (this.boneAnimations != null) {
         for (ActorBoneAnimation boneAnimation : this.boneAnimations.values()) {
            length = Math.max(length, boneAnimation.getAnimationLength());
         }
      }

      return length == 0.0 ? Double.MAX_VALUE : length;
   }

   private double parseTimestamp(String timestamp) throws RuntimeException {
      try {
         return Double.parseDouble(timestamp);
      } catch (NumberFormatException ex) {
         throw new CompoundException("Invalid timestamp, must be a numerical value: " + timestamp);
      }
   }
}
