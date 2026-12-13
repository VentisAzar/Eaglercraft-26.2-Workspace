package com.geckolib.loading.definition.animation;

import com.geckolib.GeckoLibServices;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.loading.math.MathParser;
import com.geckolib.object.CompoundException;
import com.geckolib.util.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record ActorAnimations(String formatVersion, Map<String, ActorAnimation> animations) {
   public static final Gson GSON = new GsonBuilder()
      .setStrictness(Strictness.LENIENT)
      .registerTypeAdapter(ActorAnimations.class, gsonDeserializer())
      .registerTypeAdapter(ActorAnimation.class, ActorAnimation.gsonDeserializer())
      .registerTypeAdapter(ActorAnimationParticleEffect.class, ActorAnimationParticleEffect.gsonDeserializer())
      .registerTypeAdapter(ActorAnimationSoundEffect.class, ActorAnimationSoundEffect.gsonDeserializer())
      .registerTypeAdapter(ActorBoneAnimation.class, ActorBoneAnimation.gsonDeserializer())
      .registerTypeAdapter(ActorBoneAnimationEntry.class, ActorBoneAnimationEntry.gsonDeserializer())
      .registerTypeAdapter(ActorBoneAnimationKeyframe.class, ActorBoneAnimationKeyframe.gsonDeserializer())
      .registerTypeAdapter(ActorBoneAnimationKeyframeValues.class, ActorBoneAnimationKeyframeValues.gsonDeserializer())
      .registerTypeAdapter(DoubleOrString.class, DoubleOrString.gsonDeserializer())
      .create();

   public static JsonDeserializer<ActorAnimations> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         String formatVersion = GsonHelper.getAsString(obj, "format_version");
         Map<String, ActorAnimation> animations = JsonUtil.jsonObjToMap(GsonHelper.getAsJsonObject(obj, "animations"), context, ActorAnimation.class);
         if (animations == null) {
            throw new JsonParseException("Animations map missing from animations json!");
         } else if (animations.isEmpty() && GeckoLibServices.PLATFORM.isDevelopmentEnvironment()) {
            throw new JsonParseException("No animation definitions found in animation file!");
         } else {
            return new ActorAnimations(formatVersion, animations);
         }
      };
   }

   public BakedAnimations bake(Identifier resourcePath, MathParser mathParser) throws RuntimeException {
      Map<String, Animation> animations = new Object2ObjectOpenHashMap(this.animations.size());

      for (Entry<String, ActorAnimation> entry : this.animations.entrySet()) {
         String animationName = entry.getKey();

         try {
            animations.put(animationName, entry.getValue().bake(animationName, mathParser));
         } catch (Exception ex) {
            Exception exception;
            if (ex instanceof CompoundException compoundEx) {
               exception = compoundEx.withMessage("Unable to bake ActorAnimation '" + animationName + "' in animation json: " + resourcePath);
            } else {
               exception = new CompoundException("Unable to bake Actor Animation '" + animationName + "' in animation json: " + resourcePath, ex);
            }

            exception.printStackTrace();
         }
      }

      return new BakedAnimations(animations);
   }
}
