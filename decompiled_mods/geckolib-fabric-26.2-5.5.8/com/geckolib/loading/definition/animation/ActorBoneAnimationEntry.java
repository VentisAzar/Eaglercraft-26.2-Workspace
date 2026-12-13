package com.geckolib.loading.definition.animation;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animation.state.AnimationPoint;
import com.geckolib.cache.animation.Keyframe;
import com.geckolib.cache.animation.KeyframeStack;
import com.geckolib.loading.definition.animation.object.KeyframeTriplet;
import com.geckolib.loading.math.MathParser;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.doubles.Double2ObjectArrayMap;
import it.unimi.dsi.fastutil.doubles.Double2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record ActorBoneAnimationEntry(Either<ActorBoneAnimationKeyframe, Double2ObjectArrayMap<ActorBoneAnimationKeyframe>> keyframes) {
   public boolean isSingleKeyframe() {
      return this.keyframes.left().isPresent();
   }

   public double getAnimationLength() {
      return (Double)this.keyframes.map(var0 -> 0.0, map -> {
         double lastTimestamp = 0.0;
         Iterator i$ = map.double2ObjectEntrySet().iterator();

         while (i$.hasNext()) {
            Entry<ActorBoneAnimationKeyframe> entry = (Entry<ActorBoneAnimationKeyframe>)i$.next();
            double keyframeTime = entry.getDoubleKey();
            if (keyframeTime >= lastTimestamp) {
               lastTimestamp = keyframeTime;
            }
         }

         return lastTimestamp;
      });
   }

   public int size() {
      return (Integer)this.keyframes.map(var0 -> 1, Double2ObjectArrayMap::size);
   }

   public static JsonDeserializer<ActorBoneAnimationEntry> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         if (json.isJsonPrimitive()) {
            return new ActorBoneAnimationEntry(Either.left((ActorBoneAnimationKeyframe)context.deserialize(json, ActorBoneAnimationKeyframe.class)));
         }

         if (json.isJsonArray()) {
            JsonArray jsonArray = json.getAsJsonArray();
            if (jsonArray.isEmpty()) {
               throw new JsonParseException("ActorBoneAnimationEntry has an empty keyframes list. This is an invalid animation json");
            } else {
               return new ActorBoneAnimationEntry(Either.left((ActorBoneAnimationKeyframe)context.deserialize(jsonArray, ActorBoneAnimationKeyframe.class)));
            }
         } else {
            if (!json.isJsonObject()) {
               throw new JsonParseException("ActorBoneAnimationEntry has an unknown keyframe type: " + json);
            }

            JsonObject obj = json.getAsJsonObject();
            if (obj.isEmpty()) {
               throw new JsonParseException("ActorBoneAnimationEntry has an empty keyframes map. This is an invalid animation json");
            }

            if (obj.has("vector")) {
               return new ActorBoneAnimationEntry(Either.left((ActorBoneAnimationKeyframe)context.deserialize(obj, ActorBoneAnimationKeyframe.class)));
            }

            Double2ObjectArrayMap<ActorBoneAnimationKeyframe> keyframes = new Double2ObjectArrayMap(obj.size());
            boolean needsSort = false;
            double lastTime = 0.0;

            for (java.util.Map.Entry<String, JsonElement> entry : obj.entrySet()) {
               try {
                  double timestamp = Double.parseDouble(entry.getKey());
                  if (timestamp < lastTime) {
                     GeckoLibConstants.LOGGER.warn("Animation timestamp {} is out of order! Previous timestamp: {}", timestamp, lastTime);
                     needsSort = true;
                  }

                  if (keyframes.put(timestamp, (ActorBoneAnimationKeyframe)context.deserialize(entry.getValue(), ActorBoneAnimationKeyframe.class)) != null) {
                     GeckoLibConstants.LOGGER.warn("Animation has a duplicate timestamp! '{}'", timestamp);
                  }

                  lastTime = timestamp;
               } catch (NumberFormatException ex) {
                  throw new JsonParseException("Invalid timestamp, must be a numerical value: " + entry);
               }
            }

            if (needsSort) {
               Double2ObjectArrayMap<ActorBoneAnimationKeyframe> sortedKeyframes = new Double2ObjectArrayMap(keyframes.size());
               double[] timestamps = keyframes.keySet().toDoubleArray();
               Arrays.sort(timestamps);

               for (double timestamp : timestamps) {
                  sortedKeyframes.put(timestamp, (ActorBoneAnimationKeyframe)keyframes.get(timestamp));
               }

               keyframes = sortedKeyframes;
            }

            return new ActorBoneAnimationEntry(Either.right(keyframes));
         }
      };
   }

   public KeyframeStack bake(AnimationPoint.Transform transformType, MathParser mathParser) {
      if (this.keyframes.right().map(Map::isEmpty).orElse(false)) {
         return KeyframeStack.EMPTY;
      }

      KeyframeTriplet[] keyframes = this.bakeKeyframes(transformType, mathParser);
      Keyframe[] xKeyframes = this.extractAxisKeyframes(keyframes, KeyframeTriplet::x);
      Keyframe[] yKeyframes = this.extractAxisKeyframes(keyframes, KeyframeTriplet::y);
      Keyframe[] zKeyframes = this.extractAxisKeyframes(keyframes, KeyframeTriplet::z);
      if (keyframes.length == 0) {
         return KeyframeStack.EMPTY;
      }

      this.addEasingArgs(xKeyframes, mathParser);
      this.addEasingArgs(yKeyframes, mathParser);
      this.addEasingArgs(zKeyframes, mathParser);
      return new KeyframeStack(xKeyframes, yKeyframes, zKeyframes);
   }

   private KeyframeTriplet[] bakeKeyframes(AnimationPoint.Transform transformType, MathParser mathParser) {
      return (KeyframeTriplet[])this.keyframes
         .map(
            keyframe -> keyframe.bake(0.0, transformType, true, null, mathParser),
            map -> {
               List<KeyframeTriplet> triplets = new ObjectArrayList(map.size());
               boolean forceLinearInterpolation = map.size() == 1;
               KeyframeTriplet lastTriplet = null;
               Iterator i$ = map.double2ObjectEntrySet().iterator();

               while (i$.hasNext()) {
                  Entry<ActorBoneAnimationKeyframe> entry = (Entry<ActorBoneAnimationKeyframe>)i$.next();
                  KeyframeTriplet[] keyframeTriplets = ((ActorBoneAnimationKeyframe)entry.getValue())
                     .bake(entry.getDoubleKey(), transformType, forceLinearInterpolation, lastTriplet, mathParser);
                  if (keyframeTriplets.length > 0) {
                     triplets.addAll(ObjectArrayList.of(keyframeTriplets));
                     lastTriplet = triplets.getLast();
                  }
               }

               return triplets.toArray(new KeyframeTriplet[0]);
            }
         );
   }

   private Keyframe[] extractAxisKeyframes(KeyframeTriplet[] triplets, Function<KeyframeTriplet, Keyframe> extractor) {
      Keyframe[] keyframes = new Keyframe[triplets.length];

      for (int i = 0; i < triplets.length; i++) {
         keyframes[i] = extractor.apply(triplets[i]);
      }

      return keyframes;
   }

   private void addEasingArgs(Keyframe[] keyframes, MathParser mathParser) {
      for (int i = 0; i < keyframes.length; i++) {
         keyframes[i].easingType().modifyKeyframes(keyframes, i, mathParser);
      }
   }
}
