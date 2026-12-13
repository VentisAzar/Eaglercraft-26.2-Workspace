package com.geckolib.loading.definition.animation;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animation.object.EasingType;
import com.geckolib.animation.state.AnimationPoint;
import com.geckolib.loading.definition.animation.object.KeyframeTriplet;
import com.geckolib.loading.math.MathParser;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.misc.ToRadFunction;
import com.geckolib.loading.math.value.Negative;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record ActorBoneAnimationKeyframe(
   @Nullable ActorBoneAnimationKeyframeValues values,
   @Nullable String interpolationType,
   DoubleOrString @Nullable [] easingArgs,
   @Nullable ActorBoneAnimationKeyframe preKeyframe,
   @Nullable ActorBoneAnimationKeyframe postKeyframe
) {
   public ActorBoneAnimationKeyframe {
      preKeyframe = inheritParentEasings(interpolationType, easingArgs, preKeyframe);
      postKeyframe = inheritParentEasings(interpolationType, easingArgs, postKeyframe);
   }

   public static JsonDeserializer<ActorBoneAnimationKeyframe> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         if (json.isJsonObject()) {
            JsonObject obj = json.getAsJsonObject();
            ActorBoneAnimationKeyframeValues values = (ActorBoneAnimationKeyframeValues)GsonHelper.getAsObject(
               obj, "vector", null, context, ActorBoneAnimationKeyframeValues.class
            );
            String interpolationType = obj.has("lerp_mode") ? obj.get("lerp_mode").getAsString() : (obj.has("easing") ? obj.get("easing").getAsString() : null);
            DoubleOrString[] easingArgs = JsonUtil.jsonArrayToObjectArray(GsonHelper.getAsJsonArray(obj, "easingArgs", null), context, DoubleOrString.class);
            ActorBoneAnimationKeyframe preKeyframe = (ActorBoneAnimationKeyframe)GsonHelper.getAsObject(
               obj, "pre", null, context, ActorBoneAnimationKeyframe.class
            );
            ActorBoneAnimationKeyframe postKeyframe = (ActorBoneAnimationKeyframe)GsonHelper.getAsObject(
               obj, "post", null, context, ActorBoneAnimationKeyframe.class
            );
            return new ActorBoneAnimationKeyframe(values, interpolationType, easingArgs, preKeyframe, postKeyframe);
         } else if (!json.isJsonPrimitive() && !json.isJsonArray()) {
            throw new JsonParseException("ActorBoneAnimationKeyframe has invalid format, expected either String, Array or JsonObject: " + json);
         } else {
            return new ActorBoneAnimationKeyframe(
               (ActorBoneAnimationKeyframeValues)context.deserialize(json, ActorBoneAnimationKeyframeValues.class), null, null, null, null
            );
         }
      };
   }

   public KeyframeTriplet[] bake(
      double timestamp, AnimationPoint.Transform transformType, boolean forceLinearInterpolation, @Nullable KeyframeTriplet lastTriplet, MathParser mathParser
   ) {
      if (this.values == null && this.preKeyframe == null && this.postKeyframe == null) {
         GeckoLibConstants.LOGGER.warn("ActorBoneAnimationKeyframe has no values, pre, or post keyframes!");
         return new KeyframeTriplet[0];
      }

      List<KeyframeTriplet> triplets = new ObjectArrayList(3);
      if (this.preKeyframe != null) {
         KeyframeTriplet[] preKeyframeTriplets = this.preKeyframe.bake(timestamp - 1.0E-5F, transformType, forceLinearInterpolation, lastTriplet, mathParser);
         if (preKeyframeTriplets.length > 0) {
            triplets.addAll(ObjectArrayList.of(preKeyframeTriplets));
            lastTriplet = triplets.getLast();
         }
      }

      if (this.values != null) {
         triplets.add(this.bakeTriplet(timestamp, this.values, transformType, forceLinearInterpolation, lastTriplet, mathParser));
         lastTriplet = triplets.getLast();
      }

      if (this.postKeyframe != null) {
         KeyframeTriplet[] postKeyframeTriplets = this.postKeyframe.bake(timestamp + 1.0E-5F, transformType, forceLinearInterpolation, lastTriplet, mathParser);
         if (postKeyframeTriplets.length > 0) {
            triplets.addAll(ObjectArrayList.of(postKeyframeTriplets));
         }
      }

      return triplets.toArray(new KeyframeTriplet[0]);
   }

   private KeyframeTriplet bakeTriplet(
      double timestamp,
      ActorBoneAnimationKeyframeValues values,
      AnimationPoint.Transform transformType,
      boolean forceLinearInterpolation,
      @Nullable KeyframeTriplet lastTriplet,
      MathParser mathParser
   ) {
      EasingType easingType = this.interpolationType != null && !forceLinearInterpolation ? EasingType.fromString(this.interpolationType) : EasingType.LINEAR;
      MathValue[] easingArgs = this.easingArgs == null ? new MathValue[0] : new MathValue[this.easingArgs.length];
      double prevTime = lastTriplet == null ? 0.0 : lastTriplet.x().startTime();
      double keyframeLength = timestamp - prevTime;
      MathValue xValue = mathParser.compileDoubleOrString(values.xValue());
      MathValue yValue = mathParser.compileDoubleOrString(values.yValue());
      MathValue zValue = mathParser.compileDoubleOrString(values.zValue());
      if (transformType == AnimationPoint.Transform.ROTATION) {
         xValue = mathParser.wrap(xValue, Negative::new, xva$0 -> new ToRadFunction(xva$0));
         yValue = mathParser.wrap(yValue, Negative::new, xva$0 -> new ToRadFunction(xva$0));
         zValue = mathParser.wrap(zValue, xva$0 -> new ToRadFunction(xva$0));
      }

      for (int i = 0; i < easingArgs.length; i++) {
         easingArgs[i] = mathParser.compileDoubleOrString(this.easingArgs[i]);
      }

      return new KeyframeTriplet(timestamp, keyframeLength, lastTriplet, xValue, yValue, zValue, easingType, easingArgs);
   }

   @Contract("_,_,null->null")
   private static @Nullable ActorBoneAnimationKeyframe inheritParentEasings(
      @Nullable String parentInterpolation, DoubleOrString @Nullable [] parentEasingArgs, @Nullable ActorBoneAnimationKeyframe self
   ) {
      return self != null && parentInterpolation != null && self.interpolationType == null
         ? new ActorBoneAnimationKeyframe(self.values, parentInterpolation, parentEasingArgs, self.preKeyframe, self.postKeyframe)
         : self;
   }
}
