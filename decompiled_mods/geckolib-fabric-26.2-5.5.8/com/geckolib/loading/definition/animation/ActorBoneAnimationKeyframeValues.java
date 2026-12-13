package com.geckolib.loading.definition.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record ActorBoneAnimationKeyframeValues(DoubleOrString xValue, DoubleOrString yValue, DoubleOrString zValue) {
   public static JsonDeserializer<ActorBoneAnimationKeyframeValues> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         if (json instanceof JsonArray array) {
            if (array.isEmpty()) {
               throw new JsonParseException("ActorBoneAnimationKeyframeValues has an empty keyframe, must contain some value!");
            } else if (array.size() == 1) {
               DoubleOrString value = (DoubleOrString)context.deserialize(array.get(0), DoubleOrString.class);
               return new ActorBoneAnimationKeyframeValues(value, value, value);
            } else if (array.size() == 3) {
               DoubleOrString xValue = (DoubleOrString)context.deserialize(array.get(0), DoubleOrString.class);
               DoubleOrString yValue = (DoubleOrString)context.deserialize(array.get(1), DoubleOrString.class);
               DoubleOrString zValue = (DoubleOrString)context.deserialize(array.get(2), DoubleOrString.class);
               return new ActorBoneAnimationKeyframeValues(xValue, yValue, zValue);
            } else {
               throw new JsonParseException("ActorBoneAnimationKeyframeValues has " + array.size() + " values, must be either 1 or 3: " + array);
            }
         } else {
            DoubleOrString value = (DoubleOrString)context.deserialize(json, DoubleOrString.class);
            return new ActorBoneAnimationKeyframeValues(value, value, value);
         }
      };
   }
}
