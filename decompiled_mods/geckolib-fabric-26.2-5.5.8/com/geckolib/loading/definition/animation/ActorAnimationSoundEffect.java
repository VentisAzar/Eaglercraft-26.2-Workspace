package com.geckolib.loading.definition.animation;

import com.geckolib.cache.animation.keyframeevent.SoundKeyframeData;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record ActorAnimationSoundEffect(String effect, @Nullable String locator, @Nullable String preEffectScript, @Nullable Boolean bindToActor) {
   public static JsonDeserializer<ActorAnimationSoundEffect> gsonDeserializer() throws JsonParseException {
      return (json, var1, var2) -> {
         JsonObject obj = json.getAsJsonObject();
         String effect = GsonHelper.getAsString(obj, "effect");
         String locator = GsonHelper.getAsString(obj, "locator", null);
         String preEffect = GsonHelper.getAsString(obj, "pre_effect_script", null);
         Boolean bindToActor = JsonUtil.getOptionalBoolean(obj, "bind_to_actor");
         return new ActorAnimationSoundEffect(effect, locator, preEffect, bindToActor);
      };
   }

   public SoundKeyframeData bake(double timestamp) {
      return new SoundKeyframeData(timestamp, this.effect, this.locator);
   }
}
