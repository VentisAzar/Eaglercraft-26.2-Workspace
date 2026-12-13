package com.geckolib.loading.definition.animation;

import com.geckolib.animation.state.AnimationPoint;
import com.geckolib.cache.animation.BoneAnimation;
import com.geckolib.cache.animation.KeyframeStack;
import com.geckolib.loading.math.MathParser;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record ActorBoneAnimation(
   @Nullable String relativeTo,
   @Nullable ActorBoneAnimationEntry positionKeyframes,
   @Nullable ActorBoneAnimationEntry rotationKeyframes,
   @Nullable ActorBoneAnimationEntry scaleKeyframes
) {
   public double getAnimationLength() {
      double positionKeyframesLength = this.positionKeyframes == null ? 0.0 : this.positionKeyframes.getAnimationLength();
      double rotationKeyframesLength = this.rotationKeyframes == null ? 0.0 : this.rotationKeyframes.getAnimationLength();
      double scaleKeyframesLength = this.scaleKeyframes == null ? 0.0 : this.scaleKeyframes.getAnimationLength();
      return Math.max(positionKeyframesLength, Math.max(rotationKeyframesLength, scaleKeyframesLength));
   }

   public static JsonDeserializer<ActorBoneAnimation> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         String relativeTo = GsonHelper.getAsString(obj, "relative_to", null);
         ActorBoneAnimationEntry positionKeyframes = (ActorBoneAnimationEntry)GsonHelper.getAsObject(
            obj, "position", null, context, ActorBoneAnimationEntry.class
         );
         ActorBoneAnimationEntry rotationKeyframes = (ActorBoneAnimationEntry)GsonHelper.getAsObject(
            obj, "rotation", null, context, ActorBoneAnimationEntry.class
         );
         ActorBoneAnimationEntry scaleKeyframes = (ActorBoneAnimationEntry)GsonHelper.getAsObject(obj, "scale", null, context, ActorBoneAnimationEntry.class);
         return new ActorBoneAnimation(relativeTo, positionKeyframes, rotationKeyframes, scaleKeyframes);
      };
   }

   public BoneAnimation bake(String boneName, MathParser mathParser) {
      KeyframeStack rotationFrames = this.rotationKeyframes == null
         ? KeyframeStack.EMPTY
         : this.rotationKeyframes.bake(AnimationPoint.Transform.ROTATION, mathParser);
      KeyframeStack positionFrames = this.positionKeyframes == null
         ? KeyframeStack.EMPTY
         : this.positionKeyframes.bake(AnimationPoint.Transform.TRANSLATION, mathParser);
      KeyframeStack scaleFrames = this.scaleKeyframes == null ? KeyframeStack.EMPTY : this.scaleKeyframes.bake(AnimationPoint.Transform.SCALE, mathParser);
      return new BoneAnimation(boneName, rotationFrames, positionFrames, scaleFrames);
   }
}
